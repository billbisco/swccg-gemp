package com.gempukku.swccgo.achievements.b01;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Jedi Rocks (jedi-rocks), People, 5 points, Generic.
 * Catalog wording: "You have Max Rebo or Greeata and 4 or more other musicians at the Audience Chamber."
 * <p>
 * Light: Max Rebo, Oola and Kitonaks at Light's Jabba's Palace: Audience Chamber; the last musician is deployed there.
 * Dark: Greeata, Tech Mo'r, Lyn Me and Umpass-stay at Dark's Audience Chamber; Rappertunie is deployed there.
 */
public class Achievement_jedi_rocks_Tests {
    private static final String ID = "jedi-rocks";

    private static VirtualTableScenario table() {
        return B01Table.open(
                new HashMap<>() {{
                    put("chamber", "6_081");    // Jabba's Palace: Audience Chamber (Light)
                    put("max", "6_028");
                    put("oola", "6_029");
                    put("jess", "6_021");
                    put("kitonak1", "6_023");
                    put("kitonak2", "6_023");
                    put("kitonak3", "6_023");
                }},
                new HashMap<>() {{
                    put("chamber", "6_162");    // Jabba's Palace: Audience Chamber (Dark)
                    put("greeata", "7_179");
                    put("techmor", "2_105");
                    put("lynme", "7_188");
                    put("umpass", "7_209");
                    put("rappertunie", "7_198");
                }});
    }

    @Test
    public void JediRocksCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Jedi Rocks", row.name());
        assertEquals("You have Max Rebo or Greeata and 4 or more other musicians at the Audience Chamber.", row.description());
        assertEquals(5, row.points());
        assertEquals("Jabba's Palace", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void MaxReboAndFourOtherMusiciansAtTheAudienceChamberEarnItForLightOnly() {
        var scn = table();
        var chamber = scn.GetLSCard("chamber");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveLocationToTable(chamber);
        scn.MoveCardsToLocation(chamber, scn.GetLSCard("max"), scn.GetLSCard("oola"), scn.GetLSCard("kitonak1"), scn.GetLSCard("kitonak2"));

        // Max Rebo + Oola + 2 Kitonaks; the 3rd Kitonak makes 4 others. Max: musicians deploy -1 here.
        B01Table.lightDeploys(scn, scn.GetLSCard("kitonak3"), chamber, 2);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void GreeataAndFourOtherMusiciansAtTheAudienceChamberEarnItForDarkOnly() {
        var scn = table();
        var chamber = scn.GetDSCard("chamber");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveLocationToTable(chamber);
        scn.MoveCardsToLocation(chamber, scn.GetDSCard("greeata"), scn.GetDSCard("techmor"), scn.GetDSCard("lynme"), scn.GetDSCard("umpass"));

        B01Table.darkDeploys(scn, scn.GetDSCard("rappertunie"), chamber, 2);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void MaxReboAndOnlyThreeOtherMusiciansDoNotEarnIt() {
        var scn = table();
        var chamber = scn.GetLSCard("chamber");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveLocationToTable(chamber);
        scn.MoveCardsToLocation(chamber, scn.GetLSCard("max"), scn.GetLSCard("kitonak1"), scn.GetLSCard("kitonak2"));

        // Max Rebo + 3 others: one short.
        B01Table.lightDeploys(scn, scn.GetLSCard("kitonak3"), chamber, 2);

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void FiveMusiciansWithoutMaxReboOrGreeataDoNotEarnIt() {
        var scn = table();
        var chamber = scn.GetLSCard("chamber");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveLocationToTable(chamber);
        scn.MoveCardsToLocation(chamber, scn.GetLSCard("oola"), scn.GetLSCard("kitonak1"), scn.GetLSCard("kitonak2"), scn.GetLSCard("kitonak3"));

        // Five musicians, but no band leader.
        B01Table.lightDeploys(scn, scn.GetLSCard("jess"), chamber, 3);

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void MaxReboAndFourOtherMusiciansAwayFromTheAudienceChamberDoNotEarnIt() {
        var scn = table();
        var site = scn.GetLSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetLSCard("max"), scn.GetLSCard("oola"), scn.GetLSCard("kitonak1"), scn.GetLSCard("kitonak2"));

        // The same band at Cloud City: Chasm Walkway.
        B01Table.lightDeploys(scn, scn.GetLSCard("kitonak3"), site, 2);

        awards.AssertNobodyEarned(ID);
    }
}
