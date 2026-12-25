package com.gempukku.swccgo.ai.seats;

import com.gempukku.swccgo.ai.common.DrawLimit;
import com.gempukku.swccgo.communication.GameStateListener;
import com.gempukku.swccgo.game.BotIds;
import com.gempukku.swccgo.game.SwccgCardBlueprintLibrary;
import com.gempukku.swccgo.game.formats.SwccgoFormatLibrary;
import com.gempukku.swccgo.game.seats.SeatPlan;
import com.gempukku.swccgo.game.seats.SeatsInPlay;
import com.gempukku.swccgo.game.state.BattleState;
import com.gempukku.swccgo.game.state.ForceLossState;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.decisions.AwaitingDecision;
import com.gempukku.swccgo.logic.timing.DefaultSwccgGame;
import com.gempukku.swccgo.logic.vo.SwccgDeck;
import org.junit.Assume;
import org.junit.Test;

import java.io.PrintWriter;
import java.lang.reflect.Proxy;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * How big games go with bots of one strength: when players go out, what they lose Force to, who wins
 * (docs/multiplayer-study/balance.md). Does nothing without balance.modes. Settings: balance.modes (such as ffa3,2v2),
 * balance.games (first-last of each mode), balance.pass, balance.decks (a pattern for deck names), balance.csv (gets one
 * line for each player of each game; the file with .losses at the end gets one for each Force lost).
 */
public class SeatsBalanceTests {
    private static final Pattern LOSES = Pattern.compile("^(\\S+(?: \\d+)?) loses a Force\\b.* from (Hand|Reserve Deck|Force Pile|Used Pile|[A-Z][a-z ]+)", Pattern.CASE_INSENSITIVE);

    private static final Map<String, Integer> CARDS = new LinkedHashMap<>();

    /** What happened to one player. The Life Force they had when they last drew a card counts as drawn out when it was 1. */
    private static final class Seat {
        int lifeAtStart, drain, battle, card, fromHand, choices, worstRound, outInRound;
        int lifeAtRound, lostInRound, drainInRound, battleInRound;
        final Set<String> attackersInRound = new HashSet<>();
        String out = "";
        boolean drewLast;
    }

    private static final class Measure implements MultiSeatBotRunner.Watcher {
        final Map<String, Seat> seats = new LinkedHashMap<>();
        /** One line for each Force lost: round, who (seat), life before, from the hand, cause, by whom (seats) or which card. */
        final List<String> losses = new ArrayList<>();
        BattleState lastBattle;
        int battles;
        DefaultSwccgGame game;
        int round;

        private String place(String player) {
            return String.valueOf(new ArrayList<>(seats.keySet()).indexOf(player));
        }

        private void note(String loser, boolean fromHand, String cause, String by) {
            losses.add(String.join(",", String.valueOf(round), place(loser), String.valueOf(game.getGameState().getPlayerLifeForce(loser)), fromHand ? "1" : "0", cause, by.replace(',', ' ')));
        }

        @Override
        public void start(DefaultSwccgGame started) {
            game = started;
            for (String player : started.getGameState().getSeatsInPlay() != null ? started.getGameState().getSeatedPlayers() : List.of(started.getDarkPlayer(), started.getLightPlayer()))
                seats.put(player, new Seat());
            started.addGameStateListener("measure", (GameStateListener) Proxy.newProxyInstance(getClass().getClassLoader(), new Class<?>[]{GameStateListener.class}, (proxy, method, args) -> {
                if (method.getName().equals("sendMessage"))
                    said(((String) args[0]).replaceAll("<[^>]*>", ""));
                if (method.getName().equals("getPlayerId"))
                    return "measure";
                if (method.getName().equals("hashCode"))
                    return System.identityHashCode(proxy);
                if (method.getName().equals("equals"))
                    return proxy == args[0];
                return method.getReturnType() == boolean.class ? false : method.getReturnType() == int.class ? (Object) 0 : null;
            }));
        }

        private void said(String message) {
            GameState state = game.getGameState();
            Matcher loses = LOSES.matcher(message);
            if (loses.find() && seats.containsKey(loses.group(1))) {
                Seat seat = seats.get(loses.group(1));
                ForceLossState loss = state.getTopForceLossState();
                BattleState battle = state.getBattleState();
                boolean fromHand = loses.group(2).equalsIgnoreCase("Hand");
                if (battle != null && battle != lastBattle) {
                    lastBattle = battle;
                    battles++;
                }
                boolean drained = loss != null && loss.getLoseForceEffect().isForceDrain();
                if (drained) {
                    seat.drain++;
                    seat.drainInRound++;
                    note(loses.group(1), fromHand, "drain", state.getForceDrainState() == null ? "?" : place(state.getForceDrainState().getPlayerId()));
                    seat.attackersInRound.add(state.getForceDrainState() == null ? "?" : state.getForceDrainState().getPlayerId());
                } else if (loss == null && battle != null && battle.isReachedDamageSegment()) {
                    seat.battle++;
                    seat.battleInRound++;
                    note(loses.group(1), fromHand, "battle", battles + " by " + (battle.getSides() == null ? 1 : battle.getSides().enemiesOf(loses.group(1)).size()) + (loses.group(1).equals(battle.getPlayerInitiatedBattle()) ? " own" : ""));
                    if (battle.getSides() != null)
                        seat.attackersInRound.addAll(battle.getSides().enemiesOf(loses.group(1)));
                } else {
                    seat.card++;
                    // Which cards, for the list at the end
                    com.gempukku.swccgo.game.PhysicalCard source = loss == null || loss.getLoseForceEffect().getAction() == null ? null
                            : loss.getLoseForceEffect().getAction().getActionSource() != null ? loss.getLoseForceEffect().getAction().getActionSource() : loss.getLoseForceEffect().getAction().getActionAttachedToCard();
                    note(loses.group(1), fromHand, "card", source == null ? "no card" : source.getTitle() + (loses.group(1).equals(source.getOwner()) ? " (own)" : ""));
                    CARDS.merge(source == null ? "no card" : source.getTitle() + (loses.group(1).equals(source.getOwner()) ? " (own)" : ""), 1, Integer::sum);
                }
                if (fromHand)
                    seat.fromHand++;
                seat.lostInRound++;
                seat.worstRound = Math.max(seat.worstRound, seat.lostInRound);
            }
            int out = message.indexOf(" is out of the game due to");
            if (out > 0 && seats.containsKey(message.substring(0, out))) {
                Seat seat = seats.get(message.substring(0, out));
                seat.outInRound = state.getSeatsInPlay().getRound();
                seat.out = message.substring(message.lastIndexOf(':') + 2);
            }
        }

        @Override
        public void atQuestion(String asked, AwaitingDecision decision) {
            GameState state = game.getGameState();
            SeatsInPlay table = state.getSeatsInPlay();
            // A game for two has no rounds: the turn number of the player whose turn it is
            int now = table != null ? table.getRound() : state.getCurrentPlayerId() == null ? 0 : state.getPlayersLatestTurnNumber(state.getCurrentPlayerId());
            if (now > round) {
                round = now;
                for (Map.Entry<String, Seat> entry : seats.entrySet()) {
                    Seat seat = entry.getValue();
                    int life = game.getGameState().getPlayerLifeForce(entry.getKey());
                    if (round == 1)
                        seat.lifeAtStart = life;
                    if (seat.outInRound > 0)
                        continue;
                    seat.lifeAtRound = life;
                    seat.lostInRound = seat.drainInRound = seat.battleInRound = 0;
                    seat.attackersInRound.clear();
                }
            }
            // A person would have to think: more than one thing to do, passing included
            String[] actions = decision.getDecisionParameters().get("actionId"), cards = decision.getDecisionParameters().get("cardId");
            boolean choice = actions != null ? actions.length > 0 : cards == null || cards.length > 1;
            if (choice)
                seats.get(asked).choices++;
        }

        @Override
        public void answered(String player, AwaitingDecision decision, String answer) {
            String[] texts = decision.getDecisionParameters().get("actionText");
            if (texts != null && answer != null && answer.matches("\\d+") && Integer.parseInt(answer) < texts.length
                    && DrawLimit.isDraw(texts[Integer.parseInt(answer)]) && game.getGameState().getPlayerLifeForce(player) <= 1)
                seats.get(player).drewLast = true;
        }
    }

    @Test
    public void howBigGamesGo() throws Exception {
        //test1: a measurement, not a check: one line in the table for each player of each game
        String modes = System.getProperty("balance.modes");
        Assume.assumeTrue("set balance.modes", modes != null);
        SwccgCardBlueprintLibrary library = new SwccgCardBlueprintLibrary();
        SwccgoFormatLibrary formats = new SwccgoFormatLibrary(library);
        List<SwccgDeck> decks = SeatsFaultHuntTests.library(library);
        Pattern wanted = Pattern.compile(System.getProperty("balance.decks", ""));
        decks.removeIf(deck -> !wanted.matcher(deck.getDeckName()).find());
        String[] range = System.getProperty("balance.games", "1-10").split("-");
        long pass = Long.getLong("balance.pass", 1L);
        Path csv = Paths.get(System.getProperty("balance.csv", "target/balance.csv"));
        try (PrintWriter out = new PrintWriter(Files.newBufferedWriter(csv, StandardOpenOption.CREATE, StandardOpenOption.APPEND))) {
            for (String mode : modes.split(","))
                for (int number = Integer.parseInt(range[0]); number <= Integer.parseInt(range[range.length - 1]); number++) {
                    play(mode, number, pass, decks, library, formats, out);
                    out.flush();
                }
        }
        printCards();
    }

    private static void printCards() {
        CARDS.entrySet().stream().sorted((one, other) -> other.getValue() - one.getValue()).limit(25)
                .forEach(card -> System.out.println("[card] " + card.getValue() + " " + card.getKey()));
    }

    /** The deal with this number; the next deals of the same mode come from a new shuffle. */
    static SeatsFaultHuntTests.Deal deal(String mode, int number, long pass, List<SwccgDeck> decks, SwccgCardBlueprintLibrary library) {
        for (long shuffle = pass * 1000; ; shuffle++) {
            List<SeatsFaultHuntTests.Deal> deals = SeatsFaultHuntTests.deals(decks, shuffle, library, mode);
            if (number <= deals.size())
                return deals.get(number - 1);
            number -= deals.size();
        }
    }

    private static void play(String mode, int number, long pass, List<SwccgDeck> decks, SwccgCardBlueprintLibrary library, SwccgoFormatLibrary formats, PrintWriter out) throws Exception {
        SeatsFaultHuntTests.Deal deal = deal(mode, number, pass, decks, library);
        MultiSeatBotRunner.Config config = new MultiSeatBotRunner.Config();
        config.mode = deal.mode();
        config.seed = deal.seed();
        config.seatDecks = deal.decks();
        // One strength for everybody, so that a seat's wins are the seat's
        config.skills = List.of(BotIds.ADVANCED);
        // Bots can drain for 0 and re-circulate for ever; such games are counted apart
        config.maxDecisions = 8_000 * deal.mode().getSeats();
        config.maxMillis = Long.getLong("balance.maxMillis", 600_000L);
        config.freeDrawers = Integer.getInteger("balance.freeDrawers", 0);
        Measure measure = new Measure();
        config.watcher = measure;
        MultiSeatBotRunner.Result result = MultiSeatBotRunner.play(config, library, formats);
        List<String> winners = List.of(String.valueOf(result.winner).split(" and "));
        int place = 0;
        for (Map.Entry<String, Seat> entry : measure.seats.entrySet()) {
            Seat seat = entry.getValue();
            if (measure.seats.size() == 2 && result.finished && !winners.contains(entry.getKey())) {
                seat.outInRound = measure.round;
                seat.out = "loser, Life Force depleted or not: " + measure.game.getGameState().getPlayerLifeForce(entry.getKey());
            }
            out.println(String.join(",", mode, String.valueOf(deal.seed()), result.stopped.replace(',', ' '), String.valueOf(measure.round), String.valueOf(result.decisions), String.valueOf(result.millis),
                    String.valueOf(place), String.valueOf(measure.game.getGameState().getSide(entry.getKey())), String.valueOf(winners.contains(entry.getKey())),
                    String.valueOf(seat.lifeAtStart), String.valueOf(seat.drain), String.valueOf(seat.battle), String.valueOf(seat.card), String.valueOf(seat.fromHand),
                    String.valueOf(seat.choices), String.valueOf(seat.worstRound), String.valueOf(seat.outInRound), String.valueOf(seat.lifeAtRound), String.valueOf(seat.lostInRound),
                    String.valueOf(seat.drainInRound), String.valueOf(seat.battleInRound), String.valueOf(seat.attackersInRound.size()), (seat.drewLast ? "drew their last card: " : "") + seat.out.replace(',', ' '),
                    deal.decks().get(place).getDeckName().replace(',', ' '), String.valueOf(deal.decks().get(place).getCards().size())));
            place++;
        }
        // Next to the table: every single loss
        Path lossesFile = Paths.get(System.getProperty("balance.csv", "target/balance.csv") + ".losses");
        try (PrintWriter lossesOut = new PrintWriter(Files.newBufferedWriter(lossesFile, StandardOpenOption.CREATE, StandardOpenOption.APPEND))) {
            for (String loss : measure.losses)
                lossesOut.println(mode + "," + deal.seed() + "," + loss);
        }
    }
}
