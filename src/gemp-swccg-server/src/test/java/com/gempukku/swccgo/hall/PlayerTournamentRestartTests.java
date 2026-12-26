package com.gempukku.swccgo.hall;

import com.gempukku.swccgo.db.DeckDAO;
import com.gempukku.swccgo.db.PlayerTournamentDAO;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.Player;
import com.gempukku.swccgo.game.SwccgGameMediator;
import com.gempukku.swccgo.game.SwccgoServer;
import com.gempukku.swccgo.game.formats.SwccgoFormatLibrary;
import com.gempukku.swccgo.game.setup.CardPool;
import com.gempukku.swccgo.game.setup.GameSetup;
import com.gempukku.swccgo.logic.vo.SwccgDeck;
import com.gempukku.swccgo.tournament.PlayerConstructedTournament;
import com.gempukku.swccgo.tournament.PlayerMadeQueue;
import com.gempukku.swccgo.tournament.Tournament;
import com.gempukku.swccgo.tournament.TournamentGameScore;
import com.gempukku.swccgo.tournament.TournamentQueue;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

/**
 * Player-made tournaments through the hall: a round starts its games with the event's rules, and queues and tournaments go
 * on after a restart. A restart here is a new hall on the same (in-memory) table.
 */
public class PlayerTournamentRestartTests {
    private static final SwccgoFormatLibrary FORMATS = VirtualTableScenario._formatLibrary;
    private static final CardPool POOL = CardPool.of(List.of(1), null, List.of("1_12"));
    private static final String[] NAMES = {"Ackbar", "Bossk", "Chewie", "Dengar"};

    /** The table; it can be missing or broken. */
    private static class Table implements PlayerTournamentDAO {
        final Map<String, String> rows = new LinkedHashMap<>();
        boolean available = true;
        boolean broken;
        int writes;

        @Override public boolean isAvailable() { return available; }
        @Override public void save(String id, String state) {
            if (broken)
                throw new RuntimeException("broken on purpose");
            writes++;
            rows.put(id, state);
        }
        @Override public void delete(String id) { rows.remove(id); }
        @Override public Map<String, String> loadAll() {
            Map<String, String> running = new LinkedHashMap<>(rows);
            running.keySet().removeIf(id -> id.startsWith("done:"));
            return running;
        }
    }

    private final Table _table = new Table();

    private static SwccgDeck deck(String name, String location, String droid) {
        SwccgDeck deck = new SwccgDeck(name);
        deck.addCard(location);
        while (deck.getCards().size() < 60)
            deck.addCard(droid);
        return deck;
    }

    /** A new server on the table, with these players' accounts. */
    private PlayNowTestServer server(String... names) throws Exception {
        var s = new PlayNowTestServer();
        var dao = (DeckDAO) get(SwccgoServer.class, s.swccgoServer, "_deckDao");
        when(dao.getDeckForPlayer(any(Player.class), eq("dark"))).thenReturn(deck("dark \u2022 \uD83D\uDE00", "1_281", "1_193"));
        when(dao.getDeckForPlayer(any(Player.class), eq("light"))).thenReturn(deck("light", "1_127", "1_25"));
        for (String name : names)
            s.member(100 + List.of(NAMES).indexOf(name), name);
        s.hallServer.setPlayerTournamentDAO(_table);
        s.hallServer.doAfterStartup();
        return s;
    }

    private static Object get(Class<?> type, Object object, String field) throws Exception {
        Field f = type.getDeclaredField(field);
        f.setAccessible(true);
        return f.get(object);
    }

    private static void set(Class<?> type, Object object, String field, Object value) throws Exception {
        Field f = type.getDeclaredField(field);
        f.setAccessible(true);
        f.set(object, value);
    }

    @SuppressWarnings("unchecked")
    private static PlayerMadeQueue queue(PlayNowTestServer s) throws Exception {
        for (TournamentQueue queue : ((Map<String, TournamentQueue>) get(HallServer.class, s.hallServer, "_tournamentQueues")).values())
            return (PlayerMadeQueue) queue;
        return null;
    }

    @SuppressWarnings("unchecked")
    private static PlayerConstructedTournament tournament(PlayNowTestServer s) throws Exception {
        for (Tournament tournament : ((Map<String, Tournament>) get(HallServer.class, s.hallServer, "_runningTournaments")).values())
            return (PlayerConstructedTournament) tournament;
        return null;
    }

    @SuppressWarnings("unchecked")
    private static List<SwccgGameMediator> games(PlayNowTestServer s) throws Exception {
        List<SwccgGameMediator> games = new ArrayList<>();
        for (RunningTable table : ((Map<String, RunningTable>) get(HallServer.class, s.hallServer, "_runningTables")).values())
            games.add(table.getSwccgoGameMediator());
        return games;
    }

    /** One tick of the hall, after the wait before the tournament's next step is over. */
    private static void step(PlayNowTestServer s) throws Exception {
        PlayerConstructedTournament t = tournament(s);
        Object task = t == null ? null : get(PlayerConstructedTournament.class, t, "_nextTask");
        if (task != null)
            set(task.getClass(), task, "_taskStart", 0L);
        s.hallServer.cleanup();
    }

    private void create(PlayNowTestServer s, String pairing, int games, int players, int readySeconds) throws Exception {
        s.hallServer.createPlayerMadeQueue(s.playerDAO.getPlayer(NAMES[0]), "Test", "open", pairing, games, players, readySeconds,
                false, "light", false, "dark", false, null, null, "constructed", null, null, 0, Map.of("fourTwenty", "true"), POOL);
        for (int i = 1; i < players; i++)
            if (s.playerDAO.getPlayer(NAMES[i]) != null)
                join(s, NAMES[i]);
    }

    private static void join(PlayNowTestServer s, String name) throws Exception {
        assertTrue(s.hallServer.joinPlayerMadeQueue(queue(s).getQueueId(), s.playerDAO.getPlayer(name), "light", false,
                "dark", false, null, null));
    }

    private static void win(PlayerConstructedTournament t, SwccgGameMediator game, boolean dark) {
        String d = game.getGameState().getDarkPlayer(), l = game.getGameState().getLightPlayer();
        t.reportGameFinished(dark ? d : l, dark ? l : d, dark ? "Dark" : "Light", dark ? "Light" : "Dark",
                TournamentGameScore.fromPiles(20, 3, 5, 2, 30, "Life Force depleted"));
    }

    private static void assertRules(GameSetup setup) {
        assertEquals("open", setup.getFormatCode());
        assertEquals("true", setup.getChosen("fourTwenty"));
        assertEquals(POOL, setup.getPool());
    }

    @Test
    public void ARoundStartsItsGamesWithThePoolAnd420() throws Exception {
        var s = server(NAMES);
        create(s, "swiss", 4, 4, 0);
        s.hallServer.cleanup(); // full: the queue becomes a tournament
        assertNull(queue(s));
        s.hallServer.cleanup();
        assertEquals("the round waits for its minute", 0, games(s).size());
        step(s);
        assertEquals(2, games(s).size());
        for (SwccgGameMediator game : games(s)) {
            assertRules(game.getGameSetup());
            // the format that the game is played in has both rules too
            assertThrows(Exception.class, () -> game.getFormat().validateDeck(deck("banned", "1_127", "1_12")));
            SwccgDeck odd = deck("destiny 3", "1_127", "1_25");
            odd.addCard("1_18"); // LIN-V8K, destiny 3
            Exception refused = assertThrows(Exception.class, () -> game.getFormat().validateDeck(odd));
            assertTrue(refused.getMessage(), refused.getMessage().contains("destiny 3"));
            game.getFormat().validateDeck(deck("good", "1_127", "1_25"));
        }
        // the rules are locked in the running tournament too
        assertThrows(IllegalStateException.class, () -> tournament(s).setGameSetup(GameSetup.defaults("open")));
        assertThrows(IllegalStateException.class, () -> tournament(s).setGameSetup(null));
    }

    @Test
    public void AWaitingQueueGoesOnAfterARestart() throws Exception {
        var before = server("Ackbar", "Bossk");
        create(before, "swiss", 4, 4, 0);
        before.hallServer.cleanup();
        PlayerMadeQueue old = queue(before);
        int writes = _table.writes;
        before.hallServer.cleanup();
        assertEquals("nothing changed, so nothing is written", writes, _table.writes);

        var after = server(NAMES);
        PlayerMadeQueue queue = queue(after);
        assertEquals(old.getQueueId(), queue.getQueueId());
        assertEquals(List.of("Ackbar", "Bossk"), queue.getSignedUpPlayers());
        assertEquals(old.getTournamentQueueName(), queue.getTournamentQueueName());
        assertEquals(old.getCreatedAt(), queue.getCreatedAt());
        assertTrue(queue.isHost("Ackbar") && queue.isJoinable() && queue.isStartable("Ackbar"));
        assertRules(queue.getGameSetup(FORMATS));
        for (String player : queue.getSignedUpPlayers()) {
            assertEquals(old.getDarkDecks().get(player).toString(), queue.getDarkDecks().get(player).toString());
            assertEquals("dark \u2022 \uD83D\uDE00", queue.getDarkDecks().get(player).getDeckName());
            assertEquals(old.getLightDecks().get(player).toString(), queue.getLightDecks().get(player).toString());
        }
        assertTrue("the table can't hold every character", _table.rows.values().iterator().next().chars().allMatch(c -> c < 128));

        // others can still join, and it starts
        join(after, "Chewie");
        join(after, "Dengar");
        after.hallServer.cleanup();
        step(after);
        step(after);
        assertEquals(2, games(after).size());
    }

    @Test
    public void AReadyCheckStartsItsClockAgain() throws Exception {
        var before = server("Ackbar", "Bossk");
        create(before, "swiss", 2, 2, 30);
        before.hallServer.cleanup();
        before.hallServer.confirmPlayerMadeReady(queue(before).getQueueId(), before.playerDAO.getPlayer("Bossk"));
        before.hallServer.cleanup();
        var after = server("Ackbar", "Bossk");
        assertTrue(queue(after).isReadyCheckActive());
        assertTrue(queue(after).getReadyCheckSecsRemaining() > 60);
        assertTrue(queue(after).hasConfirmedReady("Bossk"));
        after.hallServer.confirmPlayerMadeReady(queue(after).getQueueId(), after.playerDAO.getPlayer("Ackbar"));
        after.hallServer.cleanup();
        assertNotNull(tournament(after));
    }

    @Test
    public void PlayersWhoDoNotComeBackLeaveTheQueue() throws Exception {
        var before = server("Ackbar", "Bossk", "Chewie");
        create(before, "swiss", 4, 4, 0);
        before.hallServer.cleanup();
        var after = server("Ackbar", "Bossk", "Chewie");
        after.hallServer.signupUserForHall(after.playerDAO.getPlayer("Ackbar"), org.mockito.Mockito.mock(HallChannelVisitor.class));
        after.hallServer.signupUserForHall(after.playerDAO.getPlayer("Chewie"), org.mockito.Mockito.mock(HallChannelVisitor.class));
        after.hallServer.cleanup();
        assertEquals("they have time to come back", 3, queue(after).getPlayerCount());
        set(HallServer.class, after.hallServer, "_returnDeadline", 0L);
        after.hallServer.cleanup();
        assertEquals(List.of("Ackbar", "Chewie"), queue(after).getSignedUpPlayers());

        // the host does not come back, or the account is gone: the event ends, and its row goes
        var last = server("Bossk", "Chewie");
        last.hallServer.cleanup();
        assertNull(queue(last));
        assertTrue(_table.rows.isEmpty());
    }

    @Test
    public void ARunningRoundGoesOnAfterARestart() throws Exception {
        var before = server(NAMES);
        create(before, "swiss", 4, 4, 0);
        before.hallServer.cleanup();
        step(before);
        step(before);
        SwccgGameMediator finished = games(before).get(0), unfinished = games(before).get(1);
        win(tournament(before), finished, true);
        before.hallServer.cleanup();
        String winner = finished.getGameState().getDarkPlayer();

        var after = server(NAMES);
        PlayerConstructedTournament t = tournament(after);
        assertRules(t.getGameSetup(FORMATS));
        assertEquals(1, t.getCurrentRound());
        assertEquals(4, t.getPlayersInCompetitionCount());
        assertEquals("the result stands", winner, t.getCurrentStandings().get(0).getPlayerName());
        assertEquals(1, t.getCurrentStandings().get(0).getPoints());
        after.hallServer.cleanup();
        assertEquals("players have time to come back", 0, games(after).size());
        step(after);
        assertEquals("only the unfinished game starts again", 1, games(after).size());
        SwccgGameMediator again = games(after).get(0);
        assertEquals("the same sides", unfinished.getGameState().getDarkPlayer(), again.getGameState().getDarkPlayer());
        assertEquals(unfinished.getGameState().getLightPlayer(), again.getGameState().getLightPlayer());
        assertRules(again.getGameSetup());

        // a second restart, between the rounds; then everybody plays the other side
        win(t, again, false);
        after.hallServer.cleanup();
        var third = server(NAMES);
        third.hallServer.cleanup();
        step(third);
        assertEquals(2, tournament(third).getCurrentRound());
        assertEquals(2, games(third).size());
        Set<String> darkBefore = Set.of(finished.getGameState().getDarkPlayer(), again.getGameState().getDarkPlayer());
        for (SwccgGameMediator game : games(third))
            assertFalse("they switch sides", darkBefore.contains(game.getGameState().getDarkPlayer()));
    }

    @Test
    public void MatchPlayKeepsTheMatchOverARestart() throws Exception {
        var before = server("Ackbar", "Bossk");
        create(before, "matchPlay", 2, 2, 0);
        before.hallServer.cleanup();
        step(before);
        step(before);
        SwccgGameMediator first = games(before).get(0);
        String winner = first.getGameState().getDarkPlayer(), loser = first.getGameState().getLightPlayer();
        win(tournament(before), first, true);
        before.hallServer.cleanup();
        String id = tournament(before).getTournamentId();

        var after = server("Ackbar", "Bossk");
        after.hallServer.cleanup();
        step(after);
        SwccgGameMediator second = games(after).get(0);
        assertEquals("the second game of the match, with the sides switched", loser, second.getGameState().getDarkPlayer());
        assertEquals(winner, second.getGameState().getLightPlayer());
        PlayerConstructedTournament t = tournament(after);
        win(t, second, false);
        after.hallServer.cleanup();
        assertEquals(Tournament.Stage.FINISHED, t.getTournamentStage());
        assertEquals("both games count", 2, t.getCurrentStandings().get(0).getPoints());
        assertEquals(winner, t.getCurrentStandings().get(0).getPlayerName());
        assertFalse("the row of a finished tournament goes", _table.rows.containsKey(id));
    }

    @Test
    public void TheResultStaysWhenItIsOver() throws Exception {
        for (boolean secret : new boolean[]{false, true}) {
            _table.rows.clear();
            var before = server("Ackbar", "Bossk");
            before.hallServer.createPlayerMadeQueue(before.playerDAO.getPlayer("Ackbar"), "Friday", "open", "matchPlay", 2, 2, 0, secret,
                    "light", false, "dark", false, null, null, "constructed", null, null, 0, null, null);
            join(before, "Bossk");
            before.hallServer.cleanup();
            step(before);
            step(before);
            SwccgGameMediator first = games(before).get(0);
            String winner = first.getGameState().getDarkPlayer(), loser = first.getGameState().getLightPlayer();
            win(tournament(before), first, true);
            before.hallServer.cleanup();

            // the first game was before a restart
            var after = server("Ackbar", "Bossk");
            after.hallServer.cleanup();
            step(after);
            PlayerConstructedTournament t = tournament(after);
            win(t, games(after).get(0), true);
            after.hallServer.cleanup();
            after.hallServer.cleanup();
            assertEquals(Tournament.Stage.FINISHED, t.getTournamentStage());
            String kept = _table.rows.get("done:" + t.getTournamentId());
            assertEquals("a private one leaves nothing", secret, kept == null);
            assertEquals(secret ? 0 : 1, _table.rows.size());
            if (secret)
                continue;
            assertFalse("numbers of accounts, no names and no decks: " + kept, kept.contains("Ackbar") || kept.contains("Bossk") || kept.contains("1_281"));
            var result = com.gempukku.swccgo.tournament.MadeEventResult.fromJson(kept, id -> id < 100 ? null : NAMES[id - 100]);
            assertTrue(result.name, result.name.startsWith("Friday"));
            assertTrue(result.over && result.finished >= result.started);
            assertEquals(2, result.games.size());
            assertEquals(winner, result.games.get(0).winner);
            assertEquals("the sides are switched", loser, result.games.get(1).dark);
            assertEquals("Life Force depleted", result.games.get(1).winReason);
            assertEquals(2, result.standings.size());

            // and the next server does not take it for a tournament that goes on
            var last = server("Ackbar", "Bossk");
            assertNull(tournament(last));
        }
    }

    @Test
    public void AMissingAccountLosesItsUnfinishedGame() throws Exception {
        var before = server("Ackbar", "Bossk");
        create(before, "swiss", 2, 2, 0);
        before.hallServer.cleanup();
        step(before);
        step(before);
        var after = server("Ackbar");
        PlayerConstructedTournament t = tournament(after);
        assertEquals(1, t.getPlayersInCompetitionCount());
        assertEquals("Ackbar", t.getCurrentStandings().get(0).getPlayerName());
        assertEquals(1, t.getCurrentStandings().get(0).getPoints());
        after.hallServer.cleanup();
        assertEquals(Tournament.Stage.FINISHED, t.getTournamentStage());
    }

    @Test
    public void ShutdownModeKeepsPlayerMadeEvents() throws Exception {
        var s = server(NAMES);
        create(s, "swiss", 4, 4, 0);
        s.hallServer.setShutdown();
        s.hallServer.cleanup();
        assertEquals("a full queue waits for the restart", 4, queue(s).getPlayerCount());
        assertEquals(1, _table.rows.size());
        s.hallServer.setOperational();
        s.hallServer.cleanup();
        s.hallServer.setShutdown();
        step(s);
        assertEquals("no round starts", 0, games(s).size());
        s.hallServer.setOperational();
        step(s);
        assertEquals(2, games(s).size());

        // a game that is cancelled in shutdown mode starts again when games may be started
        PlayerConstructedTournament t = tournament(s);
        SwccgGameMediator cancelled = games(s).get(0);
        s.hallServer.setShutdown();
        t.gameNotStarted(cancelled.getGameState().getDarkPlayer(), cancelled.getGameState().getLightPlayer());
        step(s);
        step(s);
        assertEquals(2, games(s).size());
        s.hallServer.setOperational();
        step(s);
        step(s);
        assertEquals(3, games(s).size());
    }

    @Test
    public void SealedDeckBuildingAndADraftGoOn() throws Exception {
        for (String[] event : new String[][]{{"sealed", "jp_sealed"}, {"draft", "jp_draft"}}) {
            _table.rows.clear();
            var before = server("Ackbar", "Bossk");
            String code = com.gempukku.swccgo.tournament.TournamentProduct.get(event[1]) != null ? event[1]
                    : com.gempukku.swccgo.league.SealedLeagueType.JP_SEALED.getSealedCode();
            before.hallServer.createPlayerMadeQueue(before.playerDAO.getPlayer("Ackbar"), "Test", code, "swiss", 2, 2, 0, false,
                    null, false, null, false, null, null, event[0], "live", code, 0, null, null);
            before.hallServer.cleanup();
            assertNotNull(queue(server("Ackbar", "Bossk"))); // the queue itself
            join2(before, "Bossk");
            before.hallServer.cleanup();
            PlayerConstructedTournament old = tournament(before);
            if (event[0].equals("sealed")) {
                set(PlayerConstructedTournament.class, old, "_deckBuildStart", System.currentTimeMillis() - 29 * 60 * 1000L);
                old.lockDecks("Bossk", deck("light", "1_127", "1_25"), deck("dark", "1_281", "1_193"));
                before.hallServer.cleanup();
            }

            var after = server("Ackbar", "Bossk");
            PlayerConstructedTournament t = tournament(after);
            assertEquals(old.getTournamentStage(), t.getTournamentStage());
            assertEquals(old.getCollectionType(), t.getCollectionType());
            assertEquals(2, t.getPlayersInCompetitionCount());
            assertEquals("the players still see their cards", List.of(t.getCollectionType()),
                    after.hallServer.getTournamentCollectionsForPlayer("Bossk"));
            if (event[0].equals("sealed")) {
                assertTrue(t.hasLockedDecks("Bossk"));
                assertFalse(t.hasLockedDecks("Ackbar"));
                assertTrue("at least five minutes to build", t.getDeckBuildEndsAt() > System.currentTimeMillis() + 4 * 60 * 1000L);
            } else {
                assertEquals(Tournament.Stage.DRAFT, t.getTournamentStage());
                assertNotNull("a new draft", t.getDraft());
                after.hallServer.cleanup();
                assertFalse(t.getDraft().isFinished());
            }
        }
    }

    private static void join2(PlayNowTestServer s, String name) throws Exception {
        assertTrue(s.hallServer.joinPlayerMadeQueue(queue(s).getQueueId(), s.playerDAO.getPlayer(name), null, false, null, false, null, null));
    }

    @Test
    public void TheHallWorksWithoutTheTableAndWithABrokenOne() throws Exception {
        _table.available = false;
        var s = server(NAMES);
        create(s, "swiss", 4, 4, 0);
        s.hallServer.cleanup();
        assertTrue(_table.rows.isEmpty());
        step(s);
        step(s);
        assertEquals(2, games(s).size());

        _table.available = true;
        _table.broken = true;
        var broken = server("Ackbar", "Bossk");
        create(broken, "swiss", 4, 4, 0);
        broken.hallServer.cleanup();
        assertNotNull(queue(broken));

        // a row that can't be read stays, and stops nothing
        _table.broken = false;
        _table.rows.put("ptq-other", "{\"v\":99}");
        _table.rows.put("ptq-text", "not JSON");
        var after = server("Ackbar", "Bossk");
        create(after, "swiss", 4, 4, 0);
        after.hallServer.cleanup();
        assertEquals(3, _table.rows.size());
    }
}
