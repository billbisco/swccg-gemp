package com.gempukku.swccgo.hall;

import com.gempukku.swccgo.ai.AiRegistry;
import com.gempukku.swccgo.db.DbAccess;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.save.DbGameSaveDAO;
import com.gempukku.swccgo.game.save.GameSave;
import com.gempukku.swccgo.game.save.GameSaveCodec;
import com.gempukku.swccgo.game.save.SaveBuild;
import org.apache.commons.dbcp2.BasicDataSource;
import org.junit.Assume;
import org.junit.Test;

import java.time.Clock;
import java.time.Duration;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

/**
 * A game for eight saved to and loaded from a real MariaDB. Only with -Dgemp.test.dbUrl, as DbGameSaveDAOTests; the Docker
 * integration CI job runs it.
 */
public class DbSeatsSaveTests extends SeatsHallGame {
    private static final GameSaveCodec CODEC = new GameSaveCodec(VirtualTableScenario._cardLibrary, VirtualTableScenario._formatLibrary, SaveBuild.current());

    @Test
    public void AGameForEightGoesOnFromTheDatabase() throws Exception {
        String url = System.getProperty("gemp.test.dbUrl");
        Assume.assumeTrue("no database given", url != null && !url.isEmpty());
        try (BasicDataSource source = new BasicDataSource()) {
            source.setUrl(url);
            source.setUsername(System.getProperty("gemp.test.dbUser", "root"));
            source.setPassword(System.getProperty("gemp.test.dbPassword", ""));
            DbGameSaveDAO database = new DbGameSaveDAO(new DbAccess(source));
            //test1: the save fits the table's columns and brings the game back, once from the snapshot and once from the log
            save(database);
            start("ffa8", "Bill:dark", "Leia:light", "BEGINNER:dark", "BEGINNER:light", "ADVANCED:dark", "RANDO:light", "BEGINNER:dark", "ADVANCED:light");
            try {
                for (boolean snapshot : new boolean[]{true, false}) {
                    int next = turns() + 6;
                    playUntil(() -> turns() >= next);
                    _server.hallServer.saveSeatGames();
                    GameSave saved = database.load(_gameId);
                    assertNotNull(saved);
                    assertNotNull("the game has a snapshot", saved.getSnapshot());
                    if (!snapshot)
                        database.save(_gameId, SeatSaves.OWNER, new GameSave(saved.getHeader(), saved.getLog(), null, 0, null));
                    AiRegistry.unregisterGame(_gameId);
                    openServer();
                    for (Person person : _people.values())
                        _server.member(person.player.getId(), person.player.getName());
                    save(database);
                    _server.hallServer.resumeSeatGames();
                    _game = _server.swccgoServer.getGameById(_gameId);
                    assertNotNull(snapshot ? "back from the snapshot" : "back from the log", _game);
                    assertEquals(8, _game.getPlayersPlaying().size());
                    for (Person person : _people.values())
                        person.openThePage();
                }
                playToTheEnd("ffa8 from a database");
                //test2: a finished game leaves nothing behind
                assertNull(database.load(_gameId));
            } finally {
                database.delete(_gameId);
            }
        }
    }

    private void save(DbGameSaveDAO database) {
        _server.hallServer.enableSeatSaves(database, CODEC, Clock.systemUTC(), Duration.ofDays(15));
    }
}
