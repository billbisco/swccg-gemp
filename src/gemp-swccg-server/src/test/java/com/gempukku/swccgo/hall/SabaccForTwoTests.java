package com.gempukku.swccgo.hall;

import com.gempukku.swccgo.ai.sabacc.SabaccAi;
import com.gempukku.swccgo.game.Player;
import com.gempukku.swccgo.game.SwccgGameMediator;
import com.gempukku.swccgo.game.GameRecorder;
import com.gempukku.swccgo.sabacc.SabaccTableView;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/** Sabacc between two people (swccg-guild/work#1989, #91). */
@SuppressWarnings("unchecked")
public class SabaccForTwoTests {
    private final PlayNowTestServer _server = new PlayNowTestServer();
    private final Player _host = _server.member(31, "Host"), _guest = _server.member(32, "Guest");

    private SwccgGameMediator open(String dealer, boolean isPrivate) throws Exception {
        when(_server.gameRecorder.recordGame(any(), any(), any(), any())).thenReturn(mock(GameRecorder.GameRecordingInProgress.class));
        when(_server.gameRecorder.recordGame(any(), any(), any(), any(), any())).thenReturn(mock(GameRecorder.GameRecordingInProgress.class));
        return _server.swccgoServer.getGameById(_server.hallServer.createSabaccTableForTwo(_host, _guest, dealer, isPrivate));
    }

    private static Map<String, Object> view(SwccgGameMediator game, Player viewer) {
        return SabaccTableView.build(game, viewer.getName());
    }

    private static boolean betAsked(SwccgGameMediator game, Player player) {
        return game.getAwaitingDecision(player.getName()) != null && game.getAwaitingDecision(player.getName()).getText().contains("choose your bet");
    }

    /** Both play on until somebody is asked for a bet, or the table closes. */
    private void playHand(SwccgGameMediator game) {
        for (int i = 0; i < 200 && !game.isFinished() && !betAsked(game, _host) && !betAsked(game, _guest); i++)
            for (Player player : new Player[]{_guest, _host})
                game.answerWithAi(player, new SabaccAi(), decision -> !decision.getText().contains("choose your bet"));
    }

    private void bet(SwccgGameMediator game, Player player, int amount) {
        assertEquals(1, game.answerWithAi(player, new SabaccAi(amount), new java.util.function.Predicate<>() {
            private boolean _done;

            @Override
            public boolean test(com.gempukku.swccgo.logic.decisions.AwaitingDecision decision) {
                boolean first = !_done;
                _done = true;
                return first;
            }
        }));
    }

    @Test
    public void twoPeoplePlayHandsAndThePointsGoBetweenThem() throws Exception {
        for (String dealer : new String[]{"rkik", "doallyn", "hollis", "lando-light"}) {
            SwccgGameMediator game = open(dealer, true);
            assertFalse(game.isBotGame());
            playHand(game);
            int hands = 0;
            Map<Float, Integer> drawsLast = new HashMap<>();
            while (!game.isFinished() && hands < 40) {
                Player bettor = hands % 2 == 0 ? _guest : _host, other = bettor == _guest ? _host : _guest;
                assertTrue(betAsked(game, bettor), "hand " + hands + ": " + bettor.getName() + " bets");
                assertNull(game.getAwaitingDecision(other.getName()));
                bet(game, bettor, 7);
                if (!game.isFinished()) {
                    // Nobody sees the other's cards while the hand is on
                    for (Player viewer : new Player[]{_host, _guest}) {
                        Map<String, Object> seen = view(game, viewer);
                        if (Boolean.TRUE.equals(seen.get("handInProgress"))) {
                            assertNull(((Map<String, Object>) seen.get("dealerHand")).get("cards"));
                            assertNotNull(((Map<String, Object>) seen.get("punterHand")).get("cards"));
                        }
                    }
                }
                playHand(game);
                hands++;
                Map<String, Object> hosts = view(game, _host), guests = view(game, _guest);
                assertEquals(200, (int) hosts.get("balance") + (int) guests.get("balance"), "points only change hands");
                assertEquals(hosts.get("balance"), guests.get("theirBalance"));
                Map<String, Object> a = (Map<String, Object>) hosts.get("lastResult"), b = (Map<String, Object>) guests.get("lastResult");
                assertEquals(a.get("dealerTotal"), b.get("punterTotal"));
                assertEquals(a.get("punterCards"), b.get("dealerCards"));
                assertEquals(-(int) a.get("change"), b.get("change"));
                if (!"draw".equals(a.get("winner")))
                    assertNotEquals(a.get("winner"), b.get("winner"));
                assertEquals((int) a.get("change") > 0, "punter".equals(a.get("winner")));
            }
            assertTrue(hands >= 10 || game.isFinished());
        }
    }

    @Test
    public void eachSeesTheOtherAcrossTheTable() throws Exception {
        SwccgGameMediator game = open("rkik", false);
        playHand(game);
        Map<String, Object> hosts = view(game, _host), guests = view(game, _guest), others = view(game, _server.member(33, "Onlooker"));
        for (Map<String, Object> mine : List.of(hosts, guests))
            assertEquals("punter", mine.get("role"));
        assertEquals("Guest", ((Map<String, Object>) hosts.get("table")).get("dealer"));
        assertEquals("images/sabacc/iasa.png", ((Map<String, Object>) hosts.get("table")).get("portrait"));
        assertEquals("Host", ((Map<String, Object>) guests.get("table")).get("dealer"));
        assertEquals("images/sabacc/rkik.png", ((Map<String, Object>) guests.get("table")).get("portrait"));
        assertEquals("spectator", others.get("role"));
    }

    @Test
    public void whoeverGetsUpGivesAnEvenTableToTheOther() throws Exception {
        List<String> winners = new ArrayList<>();
        SwccgGameMediator game = open("rkik", true);
        game.addGameResultListener(new com.gempukku.swccgo.logic.timing.GameResultListener() {
            @Override
            public void gameFinished(String winner, String reason, Map<String, String> losers, String winnerSide, String loserSide) {
                winners.add(winner);
            }

            @Override
            public void gameCancelled() {
            }
        });
        playHand(game);
        bet(game, _guest, 0);
        assertTrue(game.isFinished());
        assertEquals(List.of("Host"), winners);
        assertEquals("Host", view(game, _host).get("won"));
    }

    @Test
    public void aSeatWaitsForOnePerson() throws Exception {
        AtomicLong now = new AtomicLong(1000);
        SeatInvites invites = new SeatInvites(now::get);
        SeatInvites.Seat closed = invites.open("Host", "sabacc", "rkik", false);
        assertTrue(invites.waiting().isEmpty(), "only the one with the link knows");
        SeatInvites.Seat seat = invites.open("Host", "sabacc", "rkik", true);
        assertNull(invites.find(closed.code, null), "one waiting table a person");
        assertEquals(List.of(seat), invites.waiting());
        SeatInvites.Starter game = s -> "g1";
        assertThrows(HallException.class, () -> invites.sit(seat, "Host", game));

        now.addAndGet(SeatInvites.AWAY_MS);
        assertThrows(HallException.class, () -> invites.sit(seat, "Guest", game), "the host has gone");
        assertTrue(invites.waiting().isEmpty());
        invites.find(seat.code.toLowerCase(), "Host");
        assertEquals("g1", invites.sit(seat, "Guest", game));
        assertEquals("g1", invites.sit(seat, "Guest", s -> "g2"), "a second click leads to the same game");
        assertThrows(HallException.class, () -> invites.sit(seat, "Late", game));
        assertTrue(invites.waiting().isEmpty());

        now.addAndGet(SeatInvites.KEEP_PLAYED_MS + 1);
        assertNull(invites.find(seat.code, "Host"));
    }
}
