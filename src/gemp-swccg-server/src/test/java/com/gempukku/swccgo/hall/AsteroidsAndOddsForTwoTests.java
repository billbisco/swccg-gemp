package com.gempukku.swccgo.hall;

import com.gempukku.swccgo.ai.SwccgAiController;
import com.gempukku.swccgo.ai.asteroid.AsteroidAi;
import com.gempukku.swccgo.ai.odds.OddsAi;
import com.gempukku.swccgo.asteroid.AsteroidShips;
import com.gempukku.swccgo.asteroid.AsteroidView;
import com.gempukku.swccgo.common.GameEndReason;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.game.GameRecorder;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.Player;
import com.gempukku.swccgo.game.SwccgGameMediator;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.asteroid.AsteroidEvent;
import com.gempukku.swccgo.logic.asteroid.Dogfighter;
import com.gempukku.swccgo.odds.OddsView;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.BiFunction;
import java.util.function.Supplier;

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

/** Asteroid Dogfight and Never Tell Me The Odds between two people (#1989), and that neither sees what is the other's own. */
@SuppressWarnings("unchecked")
public class AsteroidsAndOddsForTwoTests {
    private final PlayNowTestServer _server = new PlayNowTestServer();
    private final Player _host = _server.member(61, "Host"), _guest = _server.member(62, "Guest");
    private final BiFunction<SwccgGameMediator, String, Map<String, Object>> _asteroids = (game, viewer) -> AsteroidView.build(game, viewer, VirtualTableScenario._cardLibrary);

    private SwccgGameMediator game(String gameId) {
        return _server.swccgoServer.getGameById(gameId);
    }

    private void recorder() {
        when(_server.gameRecorder.recordGame(any(), any(), any(), any())).thenReturn(mock(GameRecorder.GameRecordingInProgress.class));
        when(_server.gameRecorder.recordGame(any(), any(), any(), any(), any())).thenReturn(mock(GameRecorder.GameRecordingInProgress.class));
    }

    private SwccgGameMediator dogfight(String hosts, String guests) throws Exception {
        recorder();
        return game(_server.hallServer.createAsteroidDogfightForTwo(_host, hosts, _guest, guests, true));
    }

    private SwccgGameMediator odds(String hosts) throws Exception {
        recorder();
        return game(_server.hallServer.createOddsGameForTwo(_host, hosts, _guest, true));
    }

    /** Every card id in a part of a view. A card gets a new id whenever it goes to another pile, so an id names it where it is now. */
    private static void cardIds(Object part, Set<Object> found) {
        if (part instanceof Map<?, ?> map)
            map.forEach((key, value) -> {
                if ("cardId".equals(key))
                    found.add(value);
                else
                    cardIds(value, found);
            });
        else if (part instanceof List<?> list)
            list.forEach(each -> cardIds(each, found));
    }

    /** What only this player may know of their own cards now. */
    private static List<PhysicalCard> secrets(SwccgGameMediator game, String seat) {
        GameState state = game.getSwccgGame().getGameState();
        List<PhysicalCard> secrets = new ArrayList<>(state.getHand(seat));
        if (game.getAsteroidTable() != null) {
            Dogfighter fighter = game.getAsteroidTable().getFighter(seat);
            for (List<PhysicalCard> pile : List.of(state.getReserveDeck(seat), state.getForcePile(seat), state.getUsedPile(seat)))
                for (PhysicalCard card : pile)
                    if (!fighter.isKnown(card, true))
                        secrets.add(card);
        }
        return secrets;
    }

    private void look(SwccgGameMediator game, Player viewer, Player other, BiFunction<SwccgGameMediator, String, Map<String, Object>> see) {
        Map<String, Object> view = see.apply(game, viewer.getName());
        List<Map<String, Object>> sides = (List<Map<String, Object>>) view.get("sides");
        Map<String, Object> mine = sides.get(0), theirs = sides.get(1);
        assertEquals(viewer.getName(), mine.get("seat"), "your own side comes first");
        assertEquals(false, view.get("tutorial"));
        assertNotNull(mine.get("hand"));
        for (Map<String, Object> side : sides)
            assertEquals(false, side.get("ai"));
        assertNull(theirs.get("hand"), "nobody sees the other's hand");
        assertFalse(theirs.containsKey("warning"), "nor how near their own insert is");
        Map<String, Object> info = (Map<String, Object>) view.get("info");
        assertEquals(true, info.get("people"));
        assertEquals(300, info.get("seconds"));
        if (!game.isFinished())
            assertEquals(game.getAwaitingDecision(viewer.getName()) != null, view.containsKey("decision"), "only who is asked sees the question");

        Set<Object> seen = new HashSet<>();
        cardIds(theirs, seen);
        cardIds(view.get("events"), seen);
        for (PhysicalCard secret : secrets(game, other.getName()))
            assertFalse(seen.contains(secret.getCardId()), () -> viewer.getName() + " can tell where " + secret.getBlueprint().getTitle() + " is");
        for (Map<String, Object> card : (List<Map<String, Object>>) theirs.getOrDefault("next", List.of()))
            if (card.get("title") == null)
                assertTrue(card.get("destiny") == null && card.get("blueprintId") == null && Boolean.FALSE.equals(card.get("sector")));
        if (game.getAsteroidTable() != null) {
            Map<Object, AsteroidEvent> events = new HashMap<>();
            game.getAsteroidTable().getEvents().forEach(event -> events.put(event.getId(), event));
            for (Map<String, Object> shown : (List<Map<String, Object>>) view.get("events")) {
                AsteroidEvent event = events.get(shown.get("id"));
                if (!event.isOnlyForSeat())
                    continue;
                assertEquals(viewer.getName().equals(event.getSeat()) ? event.getOwnText() : event.getText(), shown.get("text"));
                assertTrue(viewer.getName().equals(event.getSeat()) || !shown.containsKey("card"));
                assertNotEquals(event.getOwnText(), event.getText());
            }
        }
        // the log of the game is one for both: after its greeting it speaks to nobody, so nothing meant for one of them is in it
        for (String line : game.getSwccgGame().getGameState().getLastMessages())
            assertFalse(!line.startsWith("You're starting a game of ") && line.replace("With Your Stomach", "").matches("(?i).*\\byou(r)?\\b.*"), line);
    }

    /** Plays to the end as two people, looking at what each of them sees on the way. Returns the winner. */
    private String play(SwccgGameMediator game, Supplier<SwccgAiController> mind, BiFunction<SwccgGameMediator, String, Map<String, Object>> see) {
        assertFalse(game.isBotGame());
        SwccgAiController hosts = mind.get(), guests = mind.get();
        for (int i = 0; i < 5000 && !game.isFinished(); i++)
            for (Player player : new Player[]{_host, _guest}) {
                if (i % 3 == 0) {
                    look(game, _host, _guest, see);
                    look(game, _guest, _host, see);
                }
                game.answerWithAi(player, player == _host ? hosts : guests, decision -> true);
            }
        assertTrue(game.isFinished());
        look(game, _host, _guest, see);
        look(game, _guest, _host, see);
        Map<String, Object> end = see.apply(game, "Host");
        assertNull(end.get("left"));
        assertNotNull(end.get("summary"));
        return (String) end.get("winner");
    }

    @Test
    public void everyDogfightEnds() throws Exception {
        Set<String> winners = new HashSet<>();
        boolean turned = false;
        for (AsteroidShips.Entry one : AsteroidShips.get().all())
            if (one.getSide() == Side.LIGHT)
                for (AsteroidShips.Entry two : AsteroidShips.get().opponentsOf(one)) {
                    turned = !turned;
                    winners.add(play(turned ? dogfight(two.getId(), one.getId()) : dogfight(one.getId(), two.getId()), AsteroidAi::new, _asteroids));
                }
        assertEquals(Set.of("Host", "Guest"), winners);
    }

    @Test
    public void everyInsertGameEnds() throws Exception {
        Set<String> winners = new HashSet<>();
        for (int i = 0; i < 20; i++) {
            SwccgGameMediator game = odds(i % 2 == 0 ? "light" : "dark");
            winners.add(play(game, OddsAi::new, OddsView::build));
            String summary = (String) OddsView.build(game, "Host").get("summary");
            assertTrue(summary.startsWith(OddsView.build(game, "Host").get("winner") + " wins: "), summary);
        }
        assertEquals(Set.of("Host", "Guest"), winners);
    }

    @Test
    public void whoeverLeavesGivesItToTheOther() throws Exception {
        SwccgGameMediator dogfight = dogfight("han", "fett"), odds = odds("dark");
        assertNull(AsteroidView.build(dogfight, "Guest", VirtualTableScenario._cardLibrary).get("left"));
        assertNull(OddsView.build(odds, "Guest").get("left"));
        dogfight.getSwccgGame().playerLost("Host", GameEndReason.LOSS__CONCEDED);
        odds.getSwccgGame().playerLost("Guest", GameEndReason.LOSS__CONCEDED);
        assertEquals("Host", AsteroidView.build(dogfight, "Guest", VirtualTableScenario._cardLibrary).get("left"));
        assertEquals("Guest", AsteroidView.build(dogfight, "Guest", VirtualTableScenario._cardLibrary).get("winner"));
        assertEquals("Guest", OddsView.build(odds, "Host").get("left"));
        assertEquals("Host", OddsView.build(odds, "Guest").get("winner"));
    }

    @Test
    public void lightAgainstDark() {
        assertThrows(HallException.class, () -> dogfight("han", "luke"));
        assertThrows(HallException.class, () -> dogfight("han", "han"));
        assertThrows(HallException.class, () -> dogfight("han", "random"));
        assertThrows(HallException.class, () -> dogfight("han", null));
        assertThrows(HallException.class, () -> odds("both"));
        assertThrows(HallException.class, () -> odds(null));
        assertThrows(HallException.class, () -> _server.hallServer.createOddsGameForTwo(_host, "light", _host, true));
    }

    @Test
    public void whatTheSeatsSay() throws Exception {
        assertEquals(FriendGame.ASTEROIDS, FriendGame.byId("asteroids"));
        assertEquals(FriendGame.ODDS, FriendGame.byId("odds"));
        // one length of game in both
        for (String no : new String[]{"nobody", "han-long", "light-long", "", null})
            assertFalse(FriendGame.ASTEROIDS.isTable(no) || FriendGame.ODDS.isTable(no));
        for (AsteroidShips.Entry ship : AsteroidShips.get().all()) {
            assertTrue(FriendGame.ASTEROIDS.isTable(ship.getId()));
            assertEquals(ship.getId(), FriendGame.ASTEROIDS.describe(ship.getId()).get("choice"));
        }
        assertEquals(3, FriendGame.ASTEROIDS.describe("han").get("over"));
        assertEquals(10, FriendGame.ODDS.describe("light").get("over"));
        // for another game with the roles turned, each keeps what they had
        assertEquals("fett", FriendGame.ASTEROIDS.guestsTable("han", "fett"));
        assertEquals("dark", FriendGame.ODDS.guestsTable("light", ""));
        assertEquals("light", FriendGame.ODDS.guestsTable("dark", null));

        recorder();
        SeatInvites seats = new SeatInvites(System::currentTimeMillis);
        SeatInvites.Seat seat = seats.open("Host", "odds", "light", false);
        SwccgGameMediator game = game(seats.sit(seat, "Guest", FriendGame.ODDS.guestsTable("light", ""), s -> FriendGame.ODDS.start(_server.hallServer, _host, _guest, s, "")));
        assertEquals("DARK", ((List<Map<String, Object>>) OddsView.build(game, "Guest").get("sides")).get(0).get("side"));
        assertEquals("dark", seats.again(seat.gameId(), "Guest").table);
    }
}
