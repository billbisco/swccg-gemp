package com.gempukku.swccgo.seats;

import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.framework.ClientTable;
import com.gempukku.swccgo.framework.WholeGame;
import com.gempukku.swccgo.game.CardInfoRecordingAccess;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.seats.SeatPlan;
import com.gempukku.swccgo.game.state.GameCommunicationChannel;
import com.gempukku.swccgo.game.state.GameEvent;
import com.gempukku.swccgo.logic.decisions.AwaitingDecision;
import com.gempukku.swccgo.logic.timing.GameSnapshot;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.BooleanSupplier;

/**
 * A game between two bots from the first card to the last in which battles are undone, and everything that the server records of it for replays.
 */
final class GameWithUndos {
    static final String WATCHING = "somebody watching";

    final SeatsTable table;
    private final CardInfoRecordingAccess _infos;
    private final Map<String, GameCommunicationChannel> _channels = new LinkedHashMap<>();
    private final Map<String, ClientTable> _pages = new LinkedHashMap<>();
    /** The replay of each player. */
    final Map<String, List<GameEvent>> events = new LinkedHashMap<>();
    int undone;
    private final Map<GameSnapshot, Integer> _steps = new LinkedHashMap<>();

    /** Called when an undo is done, with how many answers led to the question that is asked again. */
    interface AfterUndo {
        void look(int moves) throws Exception;
    }

    GameWithUndos(String pack, int seed) throws Exception {
        table = SeatsTable.withStockDecks(SeatPlan.Mode.ONE_ON_ONE, pack, Side.DARK, Side.LIGHT);
        table.state().setRandomSeed(seed);
        _infos = new CardInfoRecordingAccess(table.game, table.plan.getPlayers());
        for (String viewer : List.of("p1", "p2", WATCHING)) {
            _channels.put(viewer, _infos.channelFor(viewer));
            _pages.put(viewer, new ClientTable());
            events.put(viewer, new ArrayList<>());
            table.game.addGameStateListener(viewer, _channels.get(viewer));
        }
        table.game.startGame();
    }

    /** The same answers again. */
    void answer(List<String[]> moves) throws Exception {
        for (String[] move : moves)
            table.answers(move[0], move[1]);
    }

    /**
     * Bots play on. The first battle that is over is undone, back to the first thing done in its weapons segment; the next
     * one is undone while it goes on, back to before it was initiated; and so on in turn.
     */
    void play(int undos, AfterUndo afterUndo) throws Exception {
        table.seatBots();
        while (undone < undos && next(() -> asked("Choose weapons segment action"))) {
            boolean whole = undone % 2 == 0;
            next(() -> _steps.keySet().stream().anyMatch(step -> step.getDescription().contains("(weapons segment)")));
            GameSnapshot to = null;
            for (GameSnapshot step : table.game.getSnapshots())
                if (_steps.containsKey(step) && (whole ? step.getDescription().contains("(weapons segment)") && to == null : step.getDescription().contains("Initiate battle")))
                    to = step;
            // A short battle can be over before it could be undone while it goes on; then a later one is
            if (!next(() -> asked("Choose ") && canUndo() && (!whole || table.state().getBattleState() == null)))
                break;
            if (to != null && whole == (table.state().getBattleState() == null) && undo(to)) {
                undone++;
                afterUndo.look(_steps.get(to));
            }
            _steps.clear();
            // On to the next battle
            next(() -> table.state().getBattleState() == null);
            _steps.clear();
        }
        table.playUntil(() -> false, 6000);
    }

    /** One answer after the other until this is so. Notes which answer each step that can be undone was taken with. */
    private boolean next(BooleanSupplier isSo) {
        for (int i = 0; i < 6000 && !table.game.isFinished(); i++) {
            if (isSo.getAsBoolean())
                return true;
            int moves = table.moves.size();
            GameSnapshot last = last();
            table.playUntil(() -> table.moves.size() > moves, 1);
            if (last() != last && last() != null && !last().getDescription().startsWith("Start of "))
                _steps.put(last(), moves);
        }
        return false;
    }

    private GameSnapshot last() {
        List<GameSnapshot> steps = table.game.getSnapshots();
        return steps.isEmpty() ? null : steps.get(steps.size() - 1);
    }

    private String player() {
        return table.feedback.getUsersPendingDecision().iterator().next();
    }

    private boolean asked(String text) {
        return !table.feedback.getUsersPendingDecision().isEmpty() && table.feedback.getAwaitingDecision(player()).getText().startsWith(text);
    }

    private boolean canUndo() {
        String[] can = table.feedback.getAwaitingDecision(player()).getDecisionParameters().get("revertEligible");
        return can != null && can[0].equals("true");
    }

    private boolean undo(GameSnapshot step) throws Exception {
        List<GameSnapshot> steps = table.game.getSnapshots();
        for (int i = 0; i < steps.size(); i++) {
            if (steps.get(i) != step)
                continue;
            String asks = player(), agrees = asks.equals("p1") ? "p2" : "p1";
            table.answers(asks, "revert");
            table.answers(asks, String.valueOf(i));
            AwaitingDecision question = table.feedback.getAwaitingDecision(agrees);
            table.answers(agrees, String.valueOf(List.of(question.getDecisionParameters().get("results")).indexOf("Yes")));
            return true;
        }
        return false;
    }

    /** What the pages show that heard everything from the start: the replay, played as far as the game is. */
    TreeMap<String, String> pages() {
        TreeMap<String, String> all = new TreeMap<>();
        for (String viewer : _channels.keySet()) {
            List<GameEvent> more = _channels.get(viewer).consumeGameEvents();
            events.get(viewer).addAll(more);
            add(all, viewer, _pages.get(viewer), more);
        }
        return all;
    }

    /** What the pages should show at this moment: what somebody gets who comes to the table only now, and what the inspector says. */
    TreeMap<String, String> newPages() {
        TreeMap<String, String> all = new TreeMap<>();
        for (String viewer : _channels.keySet()) {
            GameCommunicationChannel channel = _infos.channelFor(viewer);
            table.state().sendStateToPlayer(viewer, channel, table.game.getGameStats(), false);
            add(all, viewer, new ClientTable(), channel.consumeGameEvents());
            all.keySet().removeIf(what -> what.startsWith("page of " + viewer + " info "));
            for (String what : _pages.get(viewer).lines().keySet())
                if (what.startsWith("info "))
                    all.put("page of " + viewer + " " + what, _infos.live(viewer, Integer.parseInt(what.substring(5))));
        }
        return all;
    }

    private void add(TreeMap<String, String> all, String viewer, ClientTable page, List<GameEvent> events) {
        page.play(events);
        if (viewer.equals(WATCHING) || table.feedback.getAwaitingDecision(viewer) == null)
            page.answered();
        page.lines().forEach((what, value) -> all.put("page of " + viewer + " " + what, value));
    }

    /** The memory of the game, what the inspector says of every card to everybody, and the pages. */
    TreeMap<String, String> everything() {
        TreeMap<String, String> all = pages();
        WholeGame.of(table.game).forEach((path, value) -> all.put("memory " + path, value));
        for (String viewer : _channels.keySet())
            for (PhysicalCard card : table.state().getAllPermanentCards())
                all.put("details for " + viewer + " " + card.getPermanentCardId(), _infos.live(viewer, card.getCardId()));
        all.keySet().removeIf(what -> what.startsWith("memory _gameState._lastMessages"));
        return all;
    }
}
