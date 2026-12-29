package com.gempukku.swccgo.hall;

import com.gempukku.swccgo.db.DeckDAO;
import com.gempukku.swccgo.db.PlayerTournamentDAO;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.GameRecorder;
import com.gempukku.swccgo.game.Player;
import com.gempukku.swccgo.game.SwccgGameMediator;
import com.gempukku.swccgo.game.SwccgoServer;
import com.gempukku.swccgo.game.save.GameSaveCodec;
import com.gempukku.swccgo.game.save.InMemoryGameSaveDAO;
import com.gempukku.swccgo.game.save.SaveBuild;
import com.gempukku.swccgo.game.setup.CardPool;
import com.gempukku.swccgo.logic.vo.SwccgDeck;
import com.gempukku.swccgo.tournament.PlayerConstructedTournament;
import com.gempukku.swccgo.tournament.PlayerMadeQueue;
import com.gempukku.swccgo.tournament.Tournament;
import com.gempukku.swccgo.tournament.TournamentGameScore;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.time.Clock;
import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/** A tournament does not deal an unfinished pairing again while its save is kept. */
public class PairSaveTournamentTests {
    private static final GameSaveCodec CODEC = new GameSaveCodec(VirtualTableScenario._cardLibrary,
            VirtualTableScenario._formatLibrary, SaveBuild.current());
    private static final CardPool POOL = CardPool.of(List.of(1), null, List.of("1_12"));
    private static final String[] NAMES = {"Ackbar", "Bossk", "Chewie", "Dengar"};

    private static class Table implements PlayerTournamentDAO {
        final Map<String, String> rows = new LinkedHashMap<>();

        @Override public boolean isAvailable() { return true; }
        @Override public void save(String id, String state) { rows.put(id, state); }
        @Override public void delete(String id) { rows.remove(id); }
        @Override public Map<String, String> loadAll() {
            Map<String, String> running = new LinkedHashMap<>(rows);
            running.keySet().removeIf(id -> id.startsWith("done:"));
            return running;
        }
    }

    private final Table _table = new Table();
    private final InMemoryGameSaveDAO _saves = new InMemoryGameSaveDAO();

    private static SwccgDeck deck(String name, String location, String droid) {
        SwccgDeck deck = new SwccgDeck(name);
        deck.addCard(location);
        while (deck.getCards().size() < 60)
            deck.addCard(droid);
        return deck;
    }

    private PlayNowTestServer server() throws Exception {
        var s = new PlayNowTestServer();
        var dao = (DeckDAO) get(SwccgoServer.class, s.swccgoServer, "_deckDao");
        when(dao.getDeckForPlayer(any(Player.class), eq("dark"))).thenReturn(deck("dark", "1_281", "1_193"));
        when(dao.getDeckForPlayer(any(Player.class), eq("light"))).thenReturn(deck("light", "1_127", "1_25"));
        GameRecorder.GameRecordingInProgress recording = mock(GameRecorder.GameRecordingInProgress.class);
        when(s.gameRecorder.recordGame(any(), anyString(), anyString(), anyMap())).thenReturn(recording);
        when(s.gameRecorder.recordGame(any(), anyString(), anyString(), anyMap(), anyMap())).thenReturn(recording);
        for (int i = 0; i < NAMES.length; i++)
            s.member(100 + i, NAMES[i]);
        s.hallServer.setPlayerTournamentDAO(_table);
        s.hallServer.enablePairSaves(_saves, CODEC, Clock.systemUTC(), Duration.ofDays(15));
        s.hallServer.setOperational();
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

    private static void step(PlayNowTestServer s) throws Exception {
        PlayerConstructedTournament t = tournament(s);
        Object task = t == null ? null : get(PlayerConstructedTournament.class, t, "_nextTask");
        if (task != null)
            set(task.getClass(), task, "_taskStart", 0L);
        s.hallServer.cleanup();
    }

    @Test
    public void AnUnfinishedPairingIsNotDealtAgainAfterARestart() throws Exception {
        var before = server();
        before.hallServer.createPlayerMadeQueue(before.playerDAO.getPlayer(NAMES[0]), "Test", "open", "swiss", 4, 4, 0,
                false, "light", false, "dark", false, null, null, "constructed", null, null, 0, Map.of("fourTwenty", "true"), POOL);
        String queueId = ((PlayerMadeQueue) ((Map<?, ?>) get(HallServer.class, before.hallServer, "_tournamentQueues")).values().iterator().next()).getQueueId();
        for (int i = 1; i < NAMES.length; i++)
            assertTrue(before.hallServer.joinPlayerMadeQueue(queueId,
                    before.playerDAO.getPlayer(NAMES[i]), "light", false, "dark", false, null, null));
        before.hallServer.cleanup();
        step(before);
        step(before);
        assertEquals(2, games(before).size());
        SwccgGameMediator finished = games(before).get(0);
        SwccgGameMediator unfinished = games(before).get(1);
        String dark = unfinished.getGameState().getDarkPlayer();
        String light = unfinished.getGameState().getLightPlayer();
        tournament(before).reportGameFinished(
                finished.getGameState().getDarkPlayer(), finished.getGameState().getLightPlayer(),
                "Dark", "Light", TournamentGameScore.fromPiles(20, 3, 5, 2, 30, "Life Force depleted"));
        before.hallServer.cleanup();
        before.hallServer.savePairGames();
        assertFalse(before.hallServer.unfinishedGames(before.playerDAO.getPlayer(dark)).isEmpty());

        var after = server();
        after.hallServer.cleanup();
        step(after);
        assertEquals(0, games(after).size(), "the unfinished pairing waits for both players");
        assertEquals(1, tournament(after).getCurrentRound());
        assertFalse(after.hallServer.unfinishedGames(after.playerDAO.getPlayer(dark)).isEmpty());
        assertFalse(after.hallServer.unfinishedGames(after.playerDAO.getPlayer(light)).isEmpty());
        String gameId = (String) after.hallServer.unfinishedGames(after.playerDAO.getPlayer(dark)).get(0).get("gameId");
        String tableId = after.hallServer.putUpSavedGame(after.playerDAO.getPlayer(dark), gameId);
        after.hallServer.joinTableAsPlayer(tableId, after.playerDAO.getPlayer(light),
                after.playerDAO.getPlayer(light).getName().equals(light) ? "light" : "dark", false, null);
        assertEquals(1, games(after).size());
        assertFalse(games(after).get(0).isFinished());
    }
}
