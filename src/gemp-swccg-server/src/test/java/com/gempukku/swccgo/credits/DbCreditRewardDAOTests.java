package com.gempukku.swccgo.credits;

import com.gempukku.swccgo.collection.CollectionSerializer;
import com.gempukku.swccgo.db.DbAccess;
import com.gempukku.swccgo.db.DbCollectionDAO;
import org.apache.commons.dbcp2.BasicDataSource;
import org.junit.Assume;
import org.junit.Test;

import java.sql.Connection;
import java.sql.Statement;
import java.util.Set;

import static org.junit.Assert.*;

/** The credit rewards in a real MariaDB. Only with -Dgemp.test.dbUrl, as DbGameSaveDAOTests. */
public class DbCreditRewardDAOTests {
    private static final int REY = 1900000031, FINN = 1900000032;

    @Test
    public void EachRewardAndEachGameIsPaidOnceAndOnlyWithItsTransaction() throws Exception {
        String url = System.getProperty("gemp.test.dbUrl");
        Assume.assumeTrue("no database given", url != null && !url.isEmpty());
        try (BasicDataSource source = new BasicDataSource()) {
            source.setUrl(url);
            source.setUsername(System.getProperty("gemp.test.dbUser", "root"));
            source.setPassword(System.getProperty("gemp.test.dbPassword", ""));
            DbAccess access = new DbAccess(source);
            try (Connection connection = source.getConnection(); Statement statement = connection.createStatement()) {
                new DbCreditRewardDAO(access).prepare();
                statement.execute("DELETE FROM credit_reward WHERE player_id IN (" + REY + "," + FINN + ")");
                CreditRewardDAO dao = new DbCreditRewardDAO(access);
                //test1: once per name, once per game, and another player has their own
                assertTrue(dao.claim(REY, "game/20270104/7", "g1", 150, 1));
                assertFalse(dao.claim(REY, "game/20270104/7", "g2", 150, 2));
                assertFalse("the same game, ended again a week later", dao.claim(REY, "game/20270111/7", "g1", 150, 3));
                assertTrue(dao.claim(FINN, "game/20270104/7", "g1", 150, 1));
                //test2: rewards without a game don't get in each other's way
                assertTrue(dao.claim(REY, "tutorial/odds", null, 50, 1));
                assertTrue(dao.claim(REY, "tutorial/asteroids", null, 50, 1));
                //test3: read by the start of the name, by a server that has just started
                assertEquals(Set.of("game/20270104/7"), new DbCreditRewardDAO(access).paid(REY, "game/20270104/"));
                assertEquals(Set.of("tutorial/odds", "tutorial/asteroids"), dao.paid(REY, "tutorial/"));
                assertEquals(Set.of(), dao.paid(REY, "tutorial_"));
                //test4: a payment that fails leaves no note behind
                try {
                    new DbCollectionDAO(access, new CollectionSerializer()).runInTransaction(() -> {
                        assertTrue(dao.claim(REY, "sabacc-campaign/finished", null, 1000, 1));
                        assertTrue("seen inside the transaction", dao.paid(REY, "sabacc-campaign/").size() == 1);
                        throw new IllegalStateException("the collection could not be saved");
                    });
                    fail();
                } catch (IllegalStateException expected) {
                    assertEquals(Set.of(), dao.paid(REY, "sabacc-campaign/"));
                }
                //test5: two accounts become one: nothing is paid again, and nothing is left behind a closed one
                assertTrue(dao.claim(FINN, "tutorial/senate", null, 50, 1));
                DbCreditRewardDAO.merge(connection, FINN, REY);
                assertEquals(Set.of("tutorial/odds", "tutorial/asteroids", "tutorial/senate"), dao.paid(REY, "tutorial/"));
                DbCreditRewardDAO.erase(connection, REY);
                DbCreditRewardDAO.erase(connection, FINN);
                assertEquals(Set.of(), dao.paid(REY, ""));
                assertEquals(Set.of(), dao.paid(FINN, ""));
            }
        }
    }
}
