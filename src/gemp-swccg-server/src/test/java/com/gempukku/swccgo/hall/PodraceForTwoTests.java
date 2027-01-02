package com.gempukku.swccgo.hall;

import com.gempukku.swccgo.ai.podrace.PodraceAi;
import com.gempukku.swccgo.game.Player;
import com.gempukku.swccgo.game.GameRecorder;
import com.gempukku.swccgo.game.SwccgGameMediator;
import com.gempukku.swccgo.logic.podrace.PodraceTable;
import com.gempukku.swccgo.common.GameEndReason;
import com.gempukku.swccgo.podrace.PodraceTableView;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/** A Podrace between two people (ticket 1989). */
@SuppressWarnings("unchecked")
public class PodraceForTwoTests {
    private final PlayNowTestServer _server = new PlayNowTestServer();
    private final Player _host = _server.member(41, "Host"), _guest = _server.member(42, "Guest");

    private SwccgGameMediator race(String hosts, String guests, boolean longRace) throws Exception {
        when(_server.gameRecorder.recordGame(any(), any(), any(), any())).thenReturn(mock(GameRecorder.GameRecordingInProgress.class));
        when(_server.gameRecorder.recordGame(any(), any(), any(), any(), any())).thenReturn(mock(GameRecorder.GameRecordingInProgress.class));
        return _server.swccgoServer.getGameById(_server.hallServer.createPodraceForTwo(_host, hosts, _guest, guests, longRace, true));
    }

    private static List<Map<String, Object>> racers(SwccgGameMediator game, String viewer) {
        return (List<Map<String, Object>>) PodraceTableView.build(game, viewer).get("racers");
    }

    /** Every pair of Podracers, both lengths: each races to an end, and nobody sees the other's hand. */
    @Test
    public void twoPeopleRaceToTheEnd() throws Exception {
        String[] all = {"anakin", "sebulba", "teemto", "dud", "ben"};
        Set<String> winners = new HashSet<>();
        for (String hosts : all)
            for (String guests : all) {
                if (hosts.equals(guests))
                    continue;
                SwccgGameMediator game = race(hosts, guests, guests.equals("dud"));
                assertFalse(game.isBotGame());
                assertNotNull(game.getAwaitingDecision("Host"), "both choose at once");
                assertNotNull(game.getAwaitingDecision("Guest"));
                for (int i = 0; i < 600 && !game.isFinished(); i++)
                    for (Player player : new Player[]{_host, _guest}) {
                        for (Player viewer : new Player[]{_host, _guest}) {
                            List<Map<String, Object>> seen = racers(game, viewer.getName());
                            assertEquals(viewer.getName(), seen.get(0).get("seat"), "your own Podracer comes first");
                            assertNotNull(seen.get(0).get("hand"));
                            assertNull(seen.get(1).get("hand"));
                            assertEquals(false, seen.get(1).get("ai"));
                            for (Map<String, Object> event : (List<Map<String, Object>>) PodraceTableView.build(game, viewer.getName()).get("events"))
                                if (List.of("pitCard", "peek").contains(event.get("type")) && !viewer.getName().equals(event.get("seat")))
                                    assertNull(event.get("cards"), "a card only its owner sees");
                        }
                        game.answerWithAi(player, new PodraceAi(), decision -> true);
                    }
                assertTrue(game.isFinished(), hosts + " against " + guests);
                Map<String, Object> end = PodraceTableView.build(game, "Host");
                assertNull(end.get("left"));
                winners.add((String) end.get("winner"));
            }
        assertEquals(Set.of("Host", "Guest"), winners);
    }

    @Test
    public void everybodySeesWhatThePodracersAreWearing() throws Exception {
        //test: a paint (#2003), for both and for who watches; the other one has none
        SwccgGameMediator game = race("anakin", "sebulba", false);
        game.getGameState().setLooks(Map.of("Guest", new com.gempukku.swccgo.game.state.SeatLook("Moff", "", "", "pod-boonta-flames")));
        for (String viewer : new String[]{"Host", "Guest", "Nosy"})
            for (Map<String, Object> racer : racers(game, viewer))
                assertEquals("Guest".equals(racer.get("seat")) ? "pod-boonta-flames" : null, racer.get("paint"));
    }

    @Test
    public void whoeverLeavesGivesTheRaceToTheOther() throws Exception {
        SwccgGameMediator game = race("anakin", "sebulba", false);
        game.getSwccgGame().playerLost("Guest", GameEndReason.LOSS__CONCEDED);
        Map<String, Object> end = PodraceTableView.build(game, "Host");
        assertEquals("Host", end.get("winner"));
        assertEquals("Guest", end.get("left"));
    }

    @Test
    public void eachHasAPodracerOfTheirOwn() {
        assertThrows(HallException.class, () -> race("ben", "ben", false));
        assertThrows(HallException.class, () -> race("ben", "", false));
        assertThrows(HallException.class, () -> race("ben", null, false));
        assertThrows(HallException.class, () -> _server.hallServer.createPodraceForTwo(_host, "ben", _host, "dud", false, true));
    }

    @Test
    public void theSeatSaysWhatIsRaced() throws Exception {
        assertSame(FriendGame.SABACC, FriendGame.byId(null));
        assertNull(FriendGame.byId("chess"));
        FriendGame podrace = FriendGame.byId("podrace");
        assertTrue(podrace.isTable("anakin") && podrace.isTable("anakin-long"));
        assertFalse(podrace.isTable("watto") || podrace.isTable(null) || podrace.isTable("-long"));
        assertEquals(PodraceTable.BOONTA_EVE, podrace.describe("ben").get("over"));
        assertEquals(PodraceTable.LONG_RACE, podrace.describe("ben-long").get("over"));
        assertEquals("ben", podrace.describe("ben-long").get("choice"));
        assertEquals("dud-long", podrace.guestsTable("ben-long", "dud"));
        for (Map.Entry<FriendGame, String> each : Map.of(FriendGame.SABACC, "rkik", podrace, "anakin", FriendGame.LIGHTSABER, "luke", FriendGame.SENATE, "amidala").entrySet())
            assertTrue(each.getKey().describe(each.getValue()).keySet().containsAll(Set.of("name", "waits", "portrait")));
    }

    @Test
    public void theSameTwoOnceMore() throws Exception {
        AtomicLong now = new AtomicLong(1000);
        SeatInvites invites = new SeatInvites(now::get);
        SeatInvites.Seat first = invites.open("Host", "podrace", "anakin-long", true);
        assertNull(invites.again("g1", "Host"));
        invites.sit(first, "Guest", "dud-long", s -> "g1");
        now.addAndGet(SeatInvites.KEEP_MS * 2);
        assertNull(invites.again("g1", "Somebody"));
        assertNull(invites.again(null, "Host"));
        SeatInvites.Seat next = invites.again("g1", "Guest");
        assertEquals("Guest", next.host);
        assertEquals("dud-long", next.table, "with the Podracer they had");
        assertEquals("Host", next.expects);
        assertFalse(next.open);
        assertSame(next, invites.again("g1", "Host"), "the other one is led to the same seat");
        assertSame(next, invites.again("g1", "Guest"));
        now.addAndGet(SeatInvites.AWAY_MS);
        SeatInvites.Seat turned = invites.again("g1", "Host");
        assertNotSame(next, turned, "the one who waited has gone: now the other one waits");
        assertEquals("anakin-long", turned.table);
        invites.sit(turned, "Guest", "ben-long", s -> "g2");
        assertEquals("g2", turned.gameId());
        assertEquals("ben-long", invites.again("g2", "Guest").table);
    }
}
