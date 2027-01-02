package com.gempukku.swccgo.collection;

import com.gempukku.swccgo.achievements.MemoryAchievementAwardDAO;
import com.gempukku.swccgo.bugreport.PlayerNotices;
import com.gempukku.swccgo.db.DbAccess;
import com.gempukku.swccgo.db.DbCollectionDAO;
import com.gempukku.swccgo.db.DbNoticeDAO;
import com.gempukku.swccgo.db.DbTransferDAO;
import com.gempukku.swccgo.db.PlayerDAO;
import com.gempukku.swccgo.db.vo.CollectionType;
import com.gempukku.swccgo.game.Player;
import com.gempukku.swccgo.looks.DbLookDAO;
import com.gempukku.swccgo.looks.LookCatalog;
import com.gempukku.swccgo.looks.LookDAO;
import com.gempukku.swccgo.looks.Looks;
import org.apache.commons.dbcp2.BasicDataSource;
import org.junit.Assume;
import org.junit.Test;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.*;

/** A gift (#2003) in a real MariaDB: paid, owned, told and written down together or not at all. Only with -Dgemp.test.dbUrl, as DbLookDAOTests. */
public class DbGiftTests {
    private static final String CLEAN = "DELETE t FROM transfer t WHERE t.player LIKE 'Gt%'";
    private final PlayerDAO _players = mock(PlayerDAO.class);

    private Player person(int id, String name) throws Exception {
        Player player = new Player(id, name, "x", "u", null, null, null, null);
        when(_players.findPlayerForLogin(name)).thenReturn(player);
        when(_players.getPlayer(name)).thenReturn(player);
        return player;
    }

    private static List<String> rows(Connection connection, String sql) throws Exception {
        List<String> rows = new ArrayList<>();
        try (Statement statement = connection.createStatement(); ResultSet rs = statement.executeQuery(sql)) {
            while (rs.next())
                rows.add(rs.getString(1));
        }
        return rows;
    }

    @Test
    public void AGiftIsSavedWholeOrNotAtAll() throws Exception {
        String url = System.getProperty("gemp.test.dbUrl");
        Assume.assumeTrue("no database given", url != null && !url.isEmpty());
        try (BasicDataSource source = new BasicDataSource()) {
            source.setUrl(url);
            source.setUsername(System.getProperty("gemp.test.dbUser", "root"));
            source.setPassword(System.getProperty("gemp.test.dbPassword", ""));
            source.setMaxTotal(20);
            DbAccess access = new DbAccess(source);
            CollectionsManager collections = new CollectionsManager(_players, new DbCollectionDAO(access, new CollectionSerializer()), new DbTransferDAO(access));
            LookDAO dao = new DbLookDAO(access);
            dao.prepare();
            Player rey = person(1900000061, "GtRey"), finn = person(1900000062, "GtFinn"), poe = person(1900000063, "GtPoe");
            String people = "(1900000061, 1900000062, 1900000063)";
            String[] clean = {CLEAN, "DELETE FROM player_look WHERE player_id IN " + people, "DELETE FROM player_notice WHERE to_id IN " + people, "DELETE FROM collection WHERE player_id IN " + people};
            try (Connection connection = source.getConnection(); Statement statement = connection.createStatement()) {
                for (String sql : clean)
                    statement.execute(sql);
                try {
                    for (Player player : List.of(rey, poe))
                        collections.addCurrencyToPlayerCollection(false, "test", player, CollectionType.MY_CARDS, 2000);
                    statement.execute(CLEAN);
                    //test1: everything in its place
                    Looks looks = new Looks(LookCatalog.get(), dao, collections, new MemoryAchievementAwardDAO(), _players);
                    looks.setGifts(new PlayerNotices(new DbNoticeDAO(access)), 3);
                    assertEquals(Looks.Gift.SENT, looks.give(rey, "mat-hoth", 1000, "GtFinn", "force"));
                    assertEquals(Set.of("mat-hoth"), dao.owned(finn.getId()));
                    assertEquals(1000, collections.getPlayerCollection(rey, "permanent").getCurrency());
                    String history = "SELECT CONCAT(player, ' ', direction, ' ', currency, ' ', reason) FROM transfer WHERE player LIKE 'Gt%' ORDER BY id";
                    assertEquals(List.of("GtRey from 1000 Gift to GtFinn: Table mat: Hoth", "GtFinn to 0 Gift from GtRey: Table mat: Hoth"), rows(connection, history));
                    String notices = "SELECT words FROM player_notice WHERE to_id = " + finn.getId();
                    assertEquals(List.of("force mat-hoth"), rows(connection, notices));
                    //test2: the notice can't be saved: nothing is paid, owned or written down
                    PlayerNotices broken = spy(new PlayerNotices(new DbNoticeDAO(access)));
                    doReturn(false).when(broken).gift(anyInt(), anyInt(), any(), any());
                    looks.setGifts(broken, 3);
                    assertThrows(RuntimeException.class, () -> looks.give(rey, "title-moff", 250, "GtFinn", "force"));
                    assertEquals(Set.of("mat-hoth"), dao.owned(finn.getId()));
                    assertEquals(1000, collections.getPlayerCollection(rey, "permanent").getCurrency());
                    assertEquals(2, rows(connection, history).size());
                    //test3: two players have the same idea at once: one of them pays
                    looks.setGifts(new PlayerNotices(new DbNoticeDAO(access)), 3);
                    ExecutorService tabs = Executors.newFixedThreadPool(8);
                    try {
                        List<Callable<Looks.Gift>> clicks = new ArrayList<>();
                        for (int i = 0; i < 8; i++) {
                            Player from = i % 2 == 0 ? rey : poe;
                            clicks.add(() -> looks.give(from, "title-moff", 250, "GtFinn", "game"));
                        }
                        int sent = 0;
                        for (Future<Looks.Gift> click : tabs.invokeAll(clicks))
                            sent += click.get() == Looks.Gift.SENT ? 1 : 0;
                        assertEquals(1, sent);
                    } finally {
                        tabs.shutdown();
                    }
                    assertEquals(2750, collections.getPlayerCollection(rey, "permanent").getCurrency() + collections.getPlayerCollection(poe, "permanent").getCurrency());
                    assertEquals(2, rows(connection, notices).size());
                } finally {
                    for (String sql : clean)
                        statement.execute(sql);
                }
            }
        }
    }
}
