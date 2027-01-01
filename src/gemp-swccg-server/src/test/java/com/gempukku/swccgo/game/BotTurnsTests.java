package com.gempukku.swccgo.game;

import com.gempukku.swccgo.ai.AiRegistry;
import com.gempukku.swccgo.ai.HeadlessBotVsBotRunner;
import com.gempukku.swccgo.ai.SwccgAiController;
import com.gempukku.swccgo.ai.models.BeginnerAi;
import com.gempukku.swccgo.ai.seats.BotLoopGuard;
import com.gempukku.swccgo.db.DeckSerialization;
import com.gempukku.swccgo.game.formats.SwccgoFormatLibrary;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.decisions.AwaitingDecision;
import org.junit.AfterClass;
import org.junit.BeforeClass;
import org.junit.Test;

import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.Assert.*;

/** How the server lets bots answer, one after the other (docs/multiplayer-bots.md, #25). */
public class BotTurnsTests {
    private static final String DARK = "~OzzelBot";
    private static final String LIGHT = "~OzzelBot 2";
    private static SwccgCardBlueprintLibrary _library;
    private static SwccgoFormatLibrary _formats;

    @BeforeClass
    public static void load() {
        _library = new SwccgCardBlueprintLibrary();
        _formats = new SwccgoFormatLibrary(_library);
    }

    @AfterClass
    public static void unload() {
        _library = null;
        _formats = null;
    }

    private static SwccgGameMediator table(String gameId, SwccgAiController dark, SwccgAiController light) {
        SwccgGameMediator mediator = new SwccgGameMediator(gameId, _formats.getFormat("open"), null, new SwccgGameParticipant[]{
                new SwccgGameParticipant(DARK, DeckSerialization.buildDeckFromContents("Dark", HeadlessBotVsBotRunner.OPEN40_BEGINNER_DARK, _library)),
                new SwccgGameParticipant(LIGHT, DeckSerialization.buildDeckFromContents("Light", HeadlessBotVsBotRunner.OPEN40_BEGINNER_LIGHT, _library))},
                _library, 3600, true, false, true, false, 300, false, false);
        mediator.setRandomSeed(7);
        AiRegistry.register(gameId, DARK, dark);
        AiRegistry.register(gameId, LIGHT, light);
        return mediator;
    }

    /**
     * Only one game with nobody but bots is played at a time in the whole server. Another test class may have left such a
     * game behind that still plays on, and then a game started here would only wait.
     */
    private static void waitForOtherGamesWithoutPeople() throws InterruptedException {
        java.util.function.BooleanSupplier over = () -> true;
        long until = System.nanoTime() + 200_000_000_000L;
        while (!com.gempukku.swccgo.ai.seats.BotThreads.mayPlayAlone(over)) {
            assertTrue("a game with only bots that another test left behind ends", System.nanoTime() < until);
            System.gc(); // a game nobody holds any more gives up its place
            Thread.sleep(50);
        }
    }

    @Test
    public void twoBotsPlayAWholeGame() {
        //test1: a table with only bots plays to the end; it used to stop for good after 50 answers in a row
        SwccgGameMediator mediator = table("turns-1", new BeginnerAi(), new BeginnerAi());
        mediator.startGame();
        assertTrue(mediator.isFinished());
        assertNotNull(mediator.getWinner());
        AiRegistry.unregisterGame("turns-1");
    }

    @Test
    public void botsOnTheirOwnThreadsLeaveRoomForPeople() throws Exception {
        //test2: with more than two seats the start returns at once, the bots play on, and someone looking at the game is let in between answers
        waitForOtherGamesWithoutPeople();
        SwccgGameMediator mediator = table("turns-2", new BeginnerAi(), new BeginnerAi());
        mediator.playBotsOnTheirThreads();
        long started = System.nanoTime();
        mediator.startGame();
        assertFalse("the bots play after the start, not during it", mediator.isFinished());
        int looks = 0;
        long longestWait = 0;
        java.util.Set<String> seen = new java.util.HashSet<>();
        while (!mediator.isFinished() && System.nanoTime() - started < 120_000_000_000L) {
            long asked = System.nanoTime();
            seen.add(mediator.readSabaccTable(() -> mediator.getGameState().getPlayersLatestTurnNumber(DARK) + " "
                    + mediator.getGameState().getPlayersLatestTurnNumber(LIGHT) + " " + mediator.getGameState().getCurrentPhase()));
            longestWait = Math.max(longestWait, (System.nanoTime() - asked) / 1_000_000);
            looks++;
        }
        long took = (System.nanoTime() - started) / 1_000_000;
        System.out.println("[turns] game " + took + " ms, " + looks + " looks at " + seen.size() + " moments, longest wait " + longestWait + " ms");
        assertTrue("finished", mediator.isFinished());
        assertNotNull(mediator.getWinner());
        // Different moments of the game, not the number of looks: that depends on how fast the machine is (15 looks were the whole game on one)
        assertTrue("looked in while the bots played: " + seen, seen.size() > 2);
        AiRegistry.unregisterGame("turns-2");
    }

    @Test
    public void aBrokenBotPassesAndTheGameGoesOn() {
        //test3: a bot whose code fails, or that gives an answer that is not allowed, passes or takes a plain choice; the game still ends
        AtomicInteger asked = new AtomicInteger();
        SwccgGameMediator mediator = table("turns-3", new BeginnerAi(), new SwccgAiController() {
            @Override
            public String decide(String playerId, AwaitingDecision decision, GameState gameState) {
                if (asked.incrementAndGet() % 2 == 0)
                    throw new IllegalStateException("broken on purpose");
                return "no such answer";
            }
        });
        mediator.startGame();
        assertTrue(mediator.isFinished());
        assertNotNull(mediator.getWinner());
        assertEquals("the game ended because someone lost their Life Force, not because a bot was put out", 0,
                Math.min(mediator.getLifeForceRemaining(DARK), mediator.getLifeForceRemaining(LIGHT)));
        assertTrue(asked.get() > 20);
        AiRegistry.unregisterGame("turns-3");
    }

    @Test
    public void loopGuardPassesThenGivesUp() {
        //test4: too many answers in one phase: first pass, then leave; a person's answer or a new phase starts the count again
        BotLoopGuard guard = new BotLoopGuard(8);
        int most = guard.getMost();
        for (int i = 0; i < most; i++)
            assertEquals(BotLoopGuard.Advice.PLAY, guard.next("a"));
        assertEquals(BotLoopGuard.Advice.PASS, guard.next("a"));
        assertEquals(BotLoopGuard.Advice.PLAY, guard.next("b"));
        for (int i = 0; i < most; i++)
            guard.next("b");
        assertEquals(BotLoopGuard.Advice.PASS, guard.next("b"));
        guard.personAnswered();
        assertEquals(BotLoopGuard.Advice.PLAY, guard.next("b"));
        for (int i = 0; i < 2 * most; i++)
            guard.next("b");
        assertEquals(BotLoopGuard.Advice.GIVE_UP, guard.next("b"));
        assertTrue("more seats, more answers", most > new BotLoopGuard(2).getMost());
    }

    @Test
    public void botsAndOnePersonAtATableOfFour() throws Exception {
        //test5: three bots and a person in a real game for four: the bots stop when the person is asked, and go on after the answer
        java.util.List<String> players = java.util.Arrays.asList("Bill", DARK, LIGHT, "~YodaBot");
        java.util.List<com.gempukku.swccgo.common.Side> sides = new java.util.ArrayList<>();
        SwccgGameParticipant[] participants = new SwccgGameParticipant[4];
        for (int i = 0; i < 4; i++) {
            sides.add(i % 2 == 0 ? com.gempukku.swccgo.common.Side.DARK : com.gempukku.swccgo.common.Side.LIGHT);
            participants[i] = new SwccgGameParticipant(players.get(i), DeckSerialization.buildDeckFromContents("Deck",
                    i % 2 == 0 ? HeadlessBotVsBotRunner.OPEN40_BEGINNER_DARK : HeadlessBotVsBotRunner.OPEN40_BEGINNER_LIGHT, _library));
        }
        SwccgGameMediator mediator = new SwccgGameMediator("turns-5", _formats.getFormat("open"),
                com.gempukku.swccgo.game.seats.SeatPlan.of(com.gempukku.swccgo.game.seats.SeatPlan.Mode.FREE_FOR_ALL_4, players, sides),
                null, participants, _library, 3600, true, false, true, false, 300, false, false);
        mediator.setRandomSeed(7);
        for (String bot : players.subList(1, 4))
            AiRegistry.register("turns-5", bot, new BeginnerAi());
        mediator.startGame();
        Player bill = new Player(1, "Bill", "3", "", 0, null, "8.8.8.8", "8.8.8.8");
        int[] channel = new int[1];
        mediator.signupUserForGame(bill, new com.gempukku.swccgo.game.ParticipantCommunicationVisitor() {
            @Override
            public void visitChannelNumber(int channelNumber) { channel[0] = channelNumber; }
            @Override
            public void visitClock(java.util.Map<String, Integer> secondsLeft) { }
            @Override
            public void visitGameEvent(com.gempukku.swccgo.game.state.GameEvent gameEvent) { }
        });
        SwccgAiController person = new BeginnerAi();
        int answers = 0;
        long longestAnswer = 0;
        long until = System.nanoTime() + 60_000_000_000L;
        while (answers < 200 && !mediator.isFinished() && System.nanoTime() < until) {
            AwaitingDecision decision = mediator.readSabaccTable(() -> mediator.getAwaitingDecision("Bill"));
            if (decision == null) {
                Thread.sleep(1);
                continue;
            }
            String answer = mediator.readSabaccTable(() -> person.decide("Bill", decision, mediator.getGameState()));
            long asked = System.nanoTime();
            mediator.playerAnswered(bill, channel[0], decision.getAwaitingDecisionId(), answer);
            longestAnswer = Math.max(longestAnswer, (System.nanoTime() - asked) / 1_000_000);
            answers++;
        }
        System.out.println("[turns] a person gave " + answers + " answers at a table with three bots, the longest took " + longestAnswer + " ms");
        assertTrue("the person was asked again and again: " + answers, answers == 200 || mediator.isFinished());
        mediator.destroy();
        AiRegistry.unregisterGame("turns-5");
    }

    @Test
    public void gamesWithoutPeopleTakeTurns() throws Exception {
        //test6: only one game with nobody but bots is played at a time; the next goes on when it is over
        boolean[] over = new boolean[2];
        waitForOtherGamesWithoutPeople();
        java.util.function.BooleanSupplier one = () -> over[0], other = () -> over[1];
        assertTrue(com.gempukku.swccgo.ai.seats.BotThreads.mayPlayAlone(one));
        assertFalse(com.gempukku.swccgo.ai.seats.BotThreads.mayPlayAlone(other));
        assertTrue("the first keeps its place", com.gempukku.swccgo.ai.seats.BotThreads.mayPlayAlone(one));
        over[0] = true;
        assertTrue(com.gempukku.swccgo.ai.seats.BotThreads.mayPlayAlone(other));
        over[1] = true;
        SwccgGameMediator first = table("turns-6", new BeginnerAi(), new BeginnerAi()), second = table("turns-7", new BeginnerAi(), new BeginnerAi());
        first.playBotsOnTheirThreads();
        second.playBotsOnTheirThreads();
        first.startGame();
        second.startGame();
        long until = System.nanoTime() + 120_000_000_000L;
        boolean both = false;
        while (!second.isFinished() && System.nanoTime() < until) {
            int secondAt = second.readSabaccTable(() -> second.getGameState().getPlayersLatestTurnNumber(DARK));
            both |= !first.isFinished() && secondAt > 0;
        }
        assertTrue(first.isFinished());
        assertTrue(second.isFinished());
        assertFalse("the second waited", both);
        AiRegistry.unregisterGame("turns-6");
        AiRegistry.unregisterGame("turns-7");
    }

    @Test
    public void aGameWithoutPeopleEnds() throws Exception {
        //test7: when nobody but bots is left and the rounds run out, the weakest bots give up until somebody has won
        java.util.List<String> players = java.util.Arrays.asList(DARK, LIGHT, "~OzzelBot 3");
        java.util.List<com.gempukku.swccgo.common.Side> sides = java.util.Arrays.asList(com.gempukku.swccgo.common.Side.DARK,
                com.gempukku.swccgo.common.Side.LIGHT, com.gempukku.swccgo.common.Side.DARK);
        SwccgGameParticipant[] participants = new SwccgGameParticipant[3];
        for (int i = 0; i < 3; i++)
            participants[i] = new SwccgGameParticipant(players.get(i), DeckSerialization.buildDeckFromContents("Deck",
                    i % 2 == 0 ? HeadlessBotVsBotRunner.OPEN40_BEGINNER_DARK : HeadlessBotVsBotRunner.OPEN40_BEGINNER_LIGHT, _library));
        waitForOtherGamesWithoutPeople();
        SwccgGameMediator mediator = new SwccgGameMediator("turns-8", _formats.getFormat("open"),
                com.gempukku.swccgo.game.seats.SeatPlan.of(com.gempukku.swccgo.game.seats.SeatPlan.Mode.FREE_FOR_ALL_3, players, sides),
                participants, _library, 3600, true, 300, false);
        mediator.setRandomSeed(7);
        for (String bot : players)   // these only ever pass, so nobody loses anything
            AiRegistry.register("turns-8", bot, (playerId, decision, state) -> com.gempukku.swccgo.ai.seats.SafeAnswers.of(decision).get(0));
        mediator.startGame();
        long until = System.nanoTime() + 200_000_000_000L;
        while (!mediator.isFinished() && System.nanoTime() < until)
            Thread.sleep(20);
        System.out.println("[turns] a game nobody can win ended in round " + mediator.getGameState().getSeatsInPlay().getRound());
        assertTrue(mediator.isFinished());
        assertNotNull(mediator.getWinner());
        AiRegistry.unregisterGame("turns-8");
    }
}
