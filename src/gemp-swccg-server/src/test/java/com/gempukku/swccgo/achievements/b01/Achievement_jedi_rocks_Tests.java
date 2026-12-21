package com.gempukku.swccgo.achievements.b01;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Jedi Rocks (jedi-rocks), Professions & Droids, 3 points, Generic.
 * Catalog wording: "You have 5 or more musicians on table."
 * <p>
 * Changed by Bill 21 Dec 2026: any 5 musicians anywhere on table (was Max Rebo or Greeata and 4 other musicians at
 * the Audience Chamber), 3 points (was 5).
 * Light: Oola, Jess and two Kitonaks wait at Cloud City: Chasm Walkway and Tatooine: Marketplace; a third Kitonak is
 * deployed. Dark: Tech Mo'r, Lyn Me, Umpass-stay and Greeata wait; Rappertunie is deployed.
 */
public class Achievement_jedi_rocks_Tests {
    private static final String ID = "jedi-rocks";

    private static VirtualTableScenario table() {
        return B01Table.open(
                new HashMap<>() {{
                    put("oola", "6_029");
                    put("jess", "6_021");
                    put("kitonak1", "6_023");
                    put("kitonak2", "6_023");
                    put("kitonak3", "6_023");
                    put("rebel", "1_028");      // Rebel Trooper: not a musician
                }},
                new HashMap<>() {{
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
        assertEquals("You have 5 or more musicians on table.", row.description());
        assertEquals(3, row.points());
        assertEquals("Professions & Droids", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void FifthMusicianDeployedWithNoBandLeaderEarnsItForLightOnly() {
        var scn = table();
        var site = scn.GetLSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        // Oola and a Kitonak at Cloud City: Chasm Walkway; Jess and a Kitonak at Tatooine: Marketplace.
        scn.MoveCardsToLocation(site, scn.GetLSCard("oola"), scn.GetLSCard("kitonak1"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("jess"), scn.GetLSCard("kitonak2"));
        awards.AssertNobodyEarned(ID);

        // Kitonak deploys for 2: 5 musicians on table, neither Max Rebo nor Greeata among them.
        B01Table.lightDeploys(scn, scn.GetLSCard("kitonak3"), site, 2);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void FifthDarkMusicianDeployedEarnsItForDarkOnly() {
        var scn = table();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetDSCard("greeata"), scn.GetDSCard("techmor"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("lynme"), scn.GetDSCard("umpass"));

        // Rappertunie deploys for 2 to Tatooine: Marketplace: 5 musicians on table.
        B01Table.darkDeploys(scn, scn.GetDSCard("rappertunie"), site, 2);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void FourMusiciansAndARebelTrooperDoNotEarnIt() {
        var scn = table();
        var site = scn.GetLSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetLSCard("oola"), scn.GetLSCard("jess"), scn.GetLSCard("kitonak1"), scn.GetLSCard("kitonak2"));

        // Rebel Trooper deploys for 1: still 4 musicians.
        B01Table.lightDeploys(scn, scn.GetLSCard("rebel"), site, 1);

        awards.AssertNobodyEarned(ID);
    }
}
