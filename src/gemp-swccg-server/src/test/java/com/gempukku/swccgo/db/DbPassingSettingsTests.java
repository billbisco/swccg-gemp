package com.gempukku.swccgo.db;

import com.gempukku.swccgo.game.asking.AskingSettings.Mark;
import com.gempukku.swccgo.game.asking.AskingSettings.Preset;
import com.gempukku.swccgo.game.asking.KeptAsking;
import org.apache.commons.dbcp2.BasicDataSource;
import org.junit.Assume;
import org.junit.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.Statement;
import java.util.Map;

import static org.junit.Assert.*;

/** Passing in advance kept with the account, in a real MariaDB. Only with -Dgemp.test.dbUrl, as DbGameSaveDAOTests. */
public class DbPassingSettingsTests {
    private static final int BILL = 1900000001, LEIA = 1900000002;

    @Test
    public void PresetsAndCardsStayWithTheAccount() throws Exception {
        String url = System.getProperty("gemp.test.dbUrl");
        Assume.assumeTrue("no database given", url != null && !url.isEmpty());
        try (BasicDataSource source = new BasicDataSource()) {
            source.setUrl(url);
            source.setUsername(System.getProperty("gemp.test.dbUser", "root"));
            source.setPassword(System.getProperty("gemp.test.dbPassword", ""));
            Path script = Path.of("db-scripts/update_add_passing_settings.sql");
            if (!Files.exists(script))
                script = Path.of("..").resolve(script);
            StringBuilder sql = new StringBuilder();
            for (String line : Files.readAllLines(script))
                if (!line.startsWith("--"))
                    sql.append(line).append('\n');
            try (Connection connection = source.getConnection(); Statement statement = connection.createStatement()) {
                for (int i = 0; i < 2; i++) //the script may run again
                    statement.execute(sql.toString().replace(";", ""));
            }
            DbPlayerGameSettingsDAO table = new DbPlayerGameSettingsDAO(new DbAccess(source));
            KeptAsking kept = new KeptAsking(table, null);
            try {
                //test1: the two presets are apart, and nothing chosen means the usual ones
                assertEquals(Preset.EVERY_TIME, kept.load(BILL).preset(false));
                assertEquals(Preset.CONCERNS_ME, kept.load(BILL).preset(true));
                assertTrue(kept.keepPreset(BILL, true, Preset.QUICK));
                assertEquals(Preset.EVERY_TIME, kept.load(BILL).preset(false));
                assertEquals(Preset.QUICK, kept.load(BILL).preset(true));
                //test2: cards are kept and forgotten one by one, for this account only
                assertTrue(kept.keepCard(BILL, "1_44", Mark.ALWAYS) && kept.keepCard(BILL, "1_12", Mark.NEVER) && kept.keepCard(BILL, "1_44", null));
                assertEquals(Map.of("1_12", Mark.NEVER), kept.load(BILL).cards());
                assertEquals(Map.of(), kept.load(LEIA).cards());
                //test3: as many cards as are allowed fit the column
                for (int i = 0; i < KeptAsking.MOST_CARDS - 1; i++)
                    assertTrue(kept.keepCard(BILL, "1219_" + (100000 + i), Mark.ALWAYS));
                assertFalse(kept.keepCard(BILL, "1_1", Mark.ALWAYS));
                assertEquals(KeptAsking.MOST_CARDS, kept.load(BILL).cards().size());
                //test4: the Play form's saved options are untouched
                table.save(BILL, "play", "open", "{\"deckSize\":\"100\"}");
                assertTrue(kept.keepPreset(BILL, false, Preset.QUICK));
                assertEquals("{\"deckSize\":\"100\"}", table.load(BILL).get("play|open"));
            } finally {
                try (Connection connection = source.getConnection(); Statement statement = connection.createStatement()) {
                    statement.execute("DELETE FROM player_game_settings WHERE player_id IN (" + BILL + "," + LEIA + ")");
                }
            }
        }
    }
}
