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
        SwccgGameMediator mediator = table("turns-2", new BeginnerAi(), new BeginnerAi());
        mediator.playBotsOnTheirThreads();
        long started = System.nanoTime();
        mediator.startGame();
        assertFalse("the bots play after the start, not during it", mediator.isFinished());
        int looks = 0;
        long longestWait = 0;
        while (!mediator.isFinished() && System.nanoTime() - started < 120_000_000_000L) {
            long asked = System.nanoTime();
            mediator.readSabaccTable(() -> mediator.getGameState().getCurrentPhase());
            longestWait = Math.max(longestWait, (System.nanoTime() - asked) / 1_000_000);
            looks++;
        }
        long took = (System.nanoTime() - started) / 1_000_000;
        System.out.println("[turns] game " + took + " ms, " + looks + " looks, longest wait " + longestWait + " ms");
        assertTrue("finished", mediator.isFinished());
        assertNotNull(mediator.getWinner());
        assertTrue("looked in while the bots played: " + looks, looks > 20);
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
}
