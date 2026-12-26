package com.gempukku.swccgo.game;

import com.gempukku.swccgo.ai.AiRegistry;
import com.gempukku.swccgo.ai.HeadlessBotVsBotRunner;
import com.gempukku.swccgo.ai.SwccgAiController;
import com.gempukku.swccgo.ai.models.AdvancedAi;
import com.gempukku.swccgo.ai.models.BeginnerAi;
import com.gempukku.swccgo.ai.seats.MultiSeatAi;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.db.DeckSerialization;
import com.gempukku.swccgo.game.formats.SwccgoFormatLibrary;
import com.gempukku.swccgo.game.seats.SeatPlan;
import com.gempukku.swccgo.game.state.GameEvent;
import com.gempukku.swccgo.logic.decisions.AwaitingDecision;
import com.gempukku.swccgo.logic.timing.DefaultUserFeedback;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/**
 * How long a round takes, in real time, at a table with two people and bots, through the server's own turn taking
 * (docs/multiplayer-bots.md). Settings: pace.modes (default ffa4), pace.rounds (2), pace.decks (open40), pace.before
 * (true: people are asked questions without a choice, as it was; needs pace.strict=false), pace.think (how long a
 * person takes to answer, ms, default 20), pace.nothing (how long the page takes to pass when there is
 * nothing to choose, ms, default 5; the real page takes 250 and the way to the server).
 */
public class SeatsPaceTests {
    @Test
    public void howLongARoundTakes() throws Exception {
        //test1: people and bots play some rounds; the time is written out, and no person is asked a question without a choice
        SwccgCardBlueprintLibrary library = new SwccgCardBlueprintLibrary();
        SwccgoFormatLibrary formats = new SwccgoFormatLibrary(library);
        for (String mode : System.getProperty("pace.modes", "ffa4").split(","))
            play(SeatPlan.Mode.of(mode), library, formats);
    }

    private static void play(SeatPlan.Mode mode, SwccgCardBlueprintLibrary library, SwccgoFormatLibrary formats) throws Exception {
        boolean large = "wc96".equals(System.getProperty("pace.decks", "open40"));
        long think = Long.getLong("pace.think", 20), nothing = Long.getLong("pace.nothing", 5);
        String gameId = "pace-" + mode.getId();
        List<String> players = new ArrayList<>();
        List<Side> sides = new ArrayList<>();
        SwccgGameParticipant[] participants = new SwccgGameParticipant[mode.getSeats()];
        for (int seat = 0; seat < participants.length; seat++) {
            boolean dark = seat % 2 == 0;
            players.add(seat == 0 ? "Ann" : seat == 3 ? "Ben" : BotIds.nextId(seat % 2 == 0 ? BotIds.ADVANCED : BotIds.BEGINNER, players));
            sides.add(dark ? Side.DARK : Side.LIGHT);
            participants[seat] = new SwccgGameParticipant(players.get(seat), DeckSerialization.buildDeckFromContents("Deck",
                    dark ? large ? HeadlessBotVsBotRunner.WC96_ANH_DARK : HeadlessBotVsBotRunner.OPEN40_BEGINNER_DARK
                            : large ? HeadlessBotVsBotRunner.WC96_ANH_LIGHT : HeadlessBotVsBotRunner.OPEN40_BEGINNER_LIGHT, library));
        }
        SwccgGameMediator mediator = new SwccgGameMediator(gameId, formats.getFormat(large ? "premiere_anh" : "open"), SeatPlan.of(mode, players, sides),
                null, participants, library, 36000, true, false, true, false, 3000, false, false);
        if (Boolean.getBoolean("pace.before"))
            mediator.stopAtEveryPhase();   // also asks people who have no choice, as before
        mediator.setRandomSeed(Long.getLong("pace.seed", 1));
        for (String player : players)
            if (Player.isBot(player))
                AiRegistry.register(gameId, player, BotIds.ADVANCED.equals(BotIds.skillOf(player)) ? new AdvancedAi() : new BeginnerAi());
        Map<String, Integer> asked = new TreeMap<>();
        mediator.startGame();
        List<Thread> people = new ArrayList<>();
        int rounds = Integer.getInteger("pace.rounds", 2);
        int[] unasked = new int[1];
        List<Throwable> failed = Collections.synchronizedList(new ArrayList<>());
        for (String name : new String[]{"Ann", "Ben"}) {
            Thread person = new Thread(() -> {
                try {
                    person(mediator, name, rounds, think, nothing, asked, unasked);
                } catch (RuntimeException | Error e) {
                    failed.add(new IllegalStateException(name + " can't go on", e));
                }
            }, "pace-" + name);
            person.setDaemon(true);
            person.start();
            people.add(person);
        }
        long started = System.nanoTime();
        int round = 0;
        StringBuilder starts = new StringBuilder();
        long limit = Long.getLong("pace.limit", Math.max(240, 120 * rounds));
        while (people.stream().anyMatch(Thread::isAlive)) {
            // one person less at the table, and the others would wait for ever
            if (!failed.isEmpty())
                throw new AssertionError(whereItStands(mediator, players, asked), failed.get(0));
            if (System.nanoTime() - started > limit * 1_000_000_000L)
                fail("not over after " + limit + " s: " + whereItStands(mediator, players, asked));
            int now = mediator.readSabaccTable(() -> mediator.getGameState().getSeatsInPlay().getRound());
            if (now != round)
                starts.append(String.format(java.util.Locale.ROOT, " round %d at %.1f s;", round = now, (System.nanoTime() - started) / 1e9));
            Thread.sleep(20);
        }
        System.out.println("[pace] " + mode.getId() + (Boolean.getBoolean("pace.before") ? " as before:" : ":") + starts);
        System.out.println("[pace] " + mode.getId() + ": " + mediator.getPace());
        asked.entrySet().stream().sorted((one, other) -> other.getValue() - one.getValue()).limit(14)
                .forEach(entry -> System.out.println("[pace]    asked " + entry.getValue() + " times: " + entry.getKey()));
        if (!failed.isEmpty())
            throw new AssertionError(failed.get(0));
        assertTrue(mediator.isFinished() || mediator.getGameState().getSeatsInPlay().getRound() > rounds);
        if (Boolean.parseBoolean(System.getProperty("pace.strict", "true")))
            assertTrue("questions without a choice that reached a person: " + unasked[0], unasked[0] == 0);
        mediator.destroy();
        AiRegistry.unregisterGame(gameId);
    }

    /** For a game that stands still: whom it waits for, what was asked so far, and what every thread is doing. */
    private static String whereItStands(SwccgGameMediator mediator, List<String> players, Map<String, Integer> asked) throws InterruptedException {
        StringBuilder text = new StringBuilder();
        List<String> last = mediator.getLastMessages(15, 5000);
        if (last == null)
            text.append("the game is busy: its lock is not free for 5 s\n");
        else {
            text.append(mediator.readSabaccTable(() -> {
                StringBuilder table = new StringBuilder("round " + mediator.getGameState().getSeatsInPlay().getRound() + ", " + mediator.getGameState().getCurrentPhase()
                        + " of " + mediator.getGameState().getCurrentPlayerId() + ", still in: " + mediator.getGameState().getSeatsInPlay().getPlayersIn() + "\n");
                for (String player : players) {
                    AwaitingDecision question = mediator.getAwaitingDecision(player);
                    if (question != null)
                        table.append("waits for ").append(player).append(": ").append(question.getText()).append(" (").append(question.getAwaitingDecisionId()).append(")\n");
                }
                int pages = 0;
                for (Object ignored : mediator.getSwccgGame().getAllGameStateListeners())
                    pages++;
                return table.append("pages and others that hear of the game: ").append(pages).append("\n");
            }));
            text.append(mediator.getPace()).append("\n").append(String.join("\n", last)).append("\n");
        }
        synchronized (asked) {
            text.append("asked: ").append(asked).append("\n");
        }
        for (Map.Entry<Thread, StackTraceElement[]> thread : Thread.getAllStackTraces().entrySet()) {
            if (thread.getValue().length == 0)
                continue;
            text.append(thread.getKey().getName()).append(" ").append(thread.getKey().getState()).append("\n");
            for (int i = 0; i < Math.min(25, thread.getValue().length); i++)
                text.append("    at ").append(thread.getValue()[i]).append("\n");
        }
        return text.toString();
    }

    /** A person with a page: reads what happened, thinks, answers. */
    private static void person(SwccgGameMediator mediator, String name, int rounds, long think, long nothing, Map<String, Integer> asked, int[] unasked) {
        try {
            Player player = new Player(name.equals("Ann") ? 1 : 2, name, "3", "", 0, null, "8.8.8.8", "8.8.8.8");
            int[] channel = new int[1];
            AwaitingDecision[] question = new AwaitingDecision[1];
            ParticipantCommunicationVisitor page = new ParticipantCommunicationVisitor() {
                @Override
                public void visitChannelNumber(int channelNumber) { channel[0] = channelNumber; }
                @Override
                public void visitClock(Map<String, Integer> secondsLeft) { }
                @Override
                public void visitGameEvent(GameEvent event) {
                    if (event.getType() == GameEvent.Type.D && name.equals(event.getParticipantId()))
                        question[0] = event.getAwaitingDecision();
                }
            };
            mediator.signupUserForGame(player, page);
            SwccgAiController mind = new MultiSeatAi(new BeginnerAi());
            while (!mediator.isFinished() && mediator.readSabaccTable(() -> mediator.getGameState().getSeatsInPlay().getRound()) <= rounds) {
                mediator.processVisitor(mediator.getCommunicationChannel(player, channel[0]), channel[0], name, page);
                AwaitingDecision now = question[0];
                if (now == null) {
                    Thread.sleep(2);
                    continue;
                }
                question[0] = null;
                boolean empty = DefaultUserFeedback.hasNoChoice(now);
                String what = (empty ? "(nothing to choose) " : "") + now.getText().replaceAll("<[^>]*>", "").replaceAll("\\d+", "#");
                synchronized (asked) {
                    asked.merge(what.length() > 90 ? what.substring(0, 90) : what, 1, Integer::sum);
                    if (empty)
                        unasked[0]++;
                }
                Thread.sleep(empty ? nothing : think);
                String answer = empty ? "" : mediator.readSabaccTable(() -> {
                    mind.setGame(mediator.getSwccgGame());
                    return mind.decide(name, now, mediator.getGameState());
                });
                mediator.playerAnswered(player, channel[0], now.getAwaitingDecisionId(), answer);
            }
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }
}
