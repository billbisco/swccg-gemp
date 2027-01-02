package com.gempukku.swccgo.looks;

import com.gempukku.swccgo.collection.CollectionSerializer;
import com.gempukku.swccgo.db.DbAccess;
import com.gempukku.swccgo.db.DbCollectionDAO;
import org.apache.commons.dbcp2.BasicDataSource;
import org.junit.Assume;
import org.junit.Test;

import java.sql.Connection;
import java.sql.Statement;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

/** The looks in a real MariaDB. Only with -Dgemp.test.dbUrl, as DbCreditRewardDAOTests. */
public class DbLookDAOTests {
    /** The statements with which the server makes the tables, for the tests of closing and merging accounts. */
    public static String[] tables() {
        return DbLookDAO.CREATE.clone();
    }

    private static final int REY = 1900000041, FINN = 1900000042;

    @Test
    public void BoughtOnceWornOneOfAKindMergedAndErased() throws Exception {
        String url = System.getProperty("gemp.test.dbUrl");
        Assume.assumeTrue("no database given", url != null && !url.isEmpty());
        try (BasicDataSource source = new BasicDataSource()) {
            source.setUrl(url);
            source.setUsername(System.getProperty("gemp.test.dbUser", "root"));
            source.setPassword(System.getProperty("gemp.test.dbPassword", ""));
            DbAccess access = new DbAccess(source);
            try (Connection connection = source.getConnection(); Statement statement = connection.createStatement()) {
                statement.execute("DROP TABLE IF EXISTS player_look, player_look_choice, player_gift_refusal");
                //test1: closing and merging accounts works before anybody has bought anything
                DbLookDAO.erase(connection, REY);
                DbLookDAO.merge(connection, FINN, REY);
                LookDAO dao = new DbLookDAO(access);
                assertEquals(Set.of(), dao.owned(REY));
                //test2: once per account
                assertTrue(dao.add(REY, "title-moff", 250, 1));
                assertFalse(dao.add(REY, "title-moff", 250, 2));
                assertTrue(dao.add(FINN, "title-moff", 250, 1));
                assertTrue(dao.add(FINN, "light-hoth", 500, 1));
                //test3: a purchase that fails leaves nothing behind
                try {
                    new DbCollectionDAO(access, new CollectionSerializer()).runInTransaction(() -> {
                        assertTrue(dao.add(REY, "dark-trench", 500, 1));
                        throw new IllegalStateException("the collection could not be saved");
                    });
                    fail();
                } catch (IllegalStateException expected) {
                    assertEquals(Set.of("title-moff"), dao.owned(REY));
                }
                //test4: one of each kind
                dao.wear(REY, "title", "title-smuggler");
                dao.wear(REY, "title", "title-moff");
                dao.wear(FINN, "title", "title-nerf-herder");
                dao.wear(FINN, "back-light", "light-hoth");
                assertEquals(Map.of("title", "title-moff"), dao.worn(REY));
                //test4b: from whom no gifts are taken
                dao.refuse(FINN, 77, true);
                dao.refuse(FINN, 77, true);
                dao.refuse(FINN, LookDAO.ANYBODY, true);
                dao.refuse(77, FINN, true);
                assertTrue(dao.refuses(FINN, 77) && dao.refuses(FINN, LookDAO.ANYBODY) && !dao.refuses(REY, 77));
                dao.refuse(FINN, LookDAO.ANYBODY, false);
                assertFalse(dao.refuses(FINN, LookDAO.ANYBODY));
                //test5: two accounts become one, which has everything and keeps its own choice
                DbLookDAO.merge(connection, FINN, REY);
                assertEquals(Set.of("title-moff", "light-hoth"), dao.owned(REY));
                assertEquals(Map.of("title", "title-moff", "back-light", "light-hoth"), dao.worn(REY));
                assertTrue("muted by either, and muted still", dao.refuses(REY, 77) && dao.refuses(77, REY) && !dao.refuses(FINN, 77));
                dao.wear(REY, "title", null);
                assertEquals(Map.of("back-light", "light-hoth"), dao.worn(REY));
                //test6: nothing is left behind closed accounts
                DbLookDAO.erase(connection, REY);
                DbLookDAO.erase(connection, FINN);
                assertEquals(Set.of(), dao.owned(REY));
                assertEquals(Map.of(), dao.worn(FINN));
                assertFalse(dao.refuses(REY, 77) || dao.refuses(77, REY));
            }
        }
    }
}
