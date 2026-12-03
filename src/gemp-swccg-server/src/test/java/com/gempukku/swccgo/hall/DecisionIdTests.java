package com.gempukku.swccgo.hall;

import com.gempukku.swccgo.ai.models.BeginnerAi;
import com.gempukku.swccgo.game.GameRecorder;
import com.gempukku.swccgo.game.ParticipantCommunicationVisitor;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.Player;
import com.gempukku.swccgo.game.SwccgGameMediator;
import com.gempukku.swccgo.game.save.GameStateHash;
import com.gempukku.swccgo.game.state.GameCommunicationChannel;
import com.gempukku.swccgo.game.state.GameEvent;
import com.gempukku.swccgo.guest.PlayNowBot;
import com.gempukku.swccgo.guest.PlayNowSide;
import com.gempukku.swccgo.logic.decisions.ArbitraryCardsSelectionDecision;
import com.gempukku.swccgo.logic.decisions.AwaitingDecision;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * swccg-guild/work#1485: every decision has its own id, an answer for an earlier decision is ignored, and a poll and
 * an answer cannot consume one channel's events at the same time.
 */
public class DecisionIdTests {

    private static AwaitingDecision pick(String text) {
        return new ArbitraryCardsSelectionDecision(text, Collections.<PhysicalCard>emptyList(), 0, 0) {
            @Override
            public void decisionMade(String result) {
            }
        };
    }

    @Test
    public void EveryDecisionGetsItsOwnId() {
        AwaitingDecision first = pick("first");
        AwaitingDecision second = pick("second");
        assertNotEquals(first.getAwaitingDecisionId(), second.getAwaitingDecisionId());
        assertTrue(second.getAwaitingDecisionId() > first.getAwaitingDecisionId(), "ids increase");
    }

    @Test
    public void AnAnswerForAnEarlierDecisionIsIgnored() throws Exception {
        PlayNowTestServer server = new PlayNowTestServer();
        GameRecorder.GameRecordingInProgress recording = mock(GameRecorder.GameRecordingInProgress.class);
        when(server.gameRecorder.recordGame(any(), anyString(), anyString(), anyMap())).thenReturn(recording);
        when(server.gameRecorder.recordGame(any(), anyString(), anyString(), anyMap(), anyMap())).thenReturn(recording);
        String gameId = server.hallServer.startPlayNowGame("guest-1485", null, PlayNowSide.LIGHT, PlayNowBot.OZZEL, "10.0.0.1");
        SwccgGameMediator m = server.swccgoServer.getGameById(gameId);
        String seat = "Light Side";
        Player player = PlayNowTestServer.seat(seat);
        int[] channel = new int[1];
        m.signupUserForGame(player, new ParticipantCommunicationVisitor() {
            @Override
            public void visitChannelNumber(int channelNumber) {
                channel[0] = channelNumber;
            }

            @Override
            public void visitClock(Map<String, Integer> secondsLeft) {
            }

            @Override
            public void visitGameEvent(GameEvent gameEvent) {
            }
        });
        BeginnerAi ai = new BeginnerAi();

        // Answer the first decision properly; the game moves on to the player's next decision.
        AwaitingDecision first = m.getSaveRoot().feedback().getAwaitingDecision(seat);
        assertNotNull(first);
        ai.setGame(m.getSaveRoot().game());
        m.playerAnswered(player, channel[0], first.getAwaitingDecisionId(), ai.decide(seat, first, m.getGameState()));
        AwaitingDecision second = m.getSaveRoot().feedback().getAwaitingDecision(seat);
        assertNotNull(second);
        assertNotEquals(first.getAwaitingDecisionId(), second.getAwaitingDecisionId());

        // A late answer carrying the first decision's id (a repeated auto-pass, a double click) changes nothing.
        String before = GameStateHash.of(m.getSaveRoot().game());
        m.playerAnswered(player, channel[0], first.getAwaitingDecisionId(), ai.decide(seat, second, m.getGameState()));
        assertSame(second, m.getSaveRoot().feedback().getAwaitingDecision(seat), "the next decision is still pending");
        assertEquals(before, GameStateHash.of(m.getSaveRoot().game()), "the game did not move");
    }

    @Test
    public void ConcurrentConsumersNeverReceiveTheSameEventTwice() throws Exception {
        for (int round = 0; round < 20; round++) {
            GameCommunicationChannel channel = new GameCommunicationChannel("Light Side", 1);
            int produced = 20000;
            ConcurrentLinkedQueue<GameEvent> received = new ConcurrentLinkedQueue<>();
            AtomicBoolean done = new AtomicBoolean();
            CountDownLatch start = new CountDownLatch(1);
            Thread[] consumers = new Thread[4];
            for (int i = 0; i < consumers.length; i++) {
                consumers[i] = new Thread(() -> {
                    try {
                        start.await();
                    } catch (InterruptedException e) {
                        return;
                    }
                    while (!done.get()) {
                        received.addAll(channel.consumeGameEvents());
                    }
                });
                consumers[i].start();
            }
            AwaitingDecision decision = pick("race");
            start.countDown();
            for (int i = 0; i < produced; i++)
                channel.decisionRequired("Light Side", decision);
            done.set(true);
            for (Thread t : consumers)
                t.join(TimeUnit.SECONDS.toMillis(30));
            received.addAll(channel.consumeGameEvents());

            Map<GameEvent, Boolean> seen = new IdentityHashMap<>();
            for (GameEvent e : received)
                assertTrue(seen.put(e, Boolean.TRUE) == null, "an event was consumed twice");
            assertEquals(produced, seen.size(), "every event was consumed exactly once");
        }
    }
}
