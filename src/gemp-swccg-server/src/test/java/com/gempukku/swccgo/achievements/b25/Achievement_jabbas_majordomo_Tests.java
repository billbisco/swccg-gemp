package com.gempukku.swccgo.achievements.b25;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Jabba's Majordomo (jabbas-majordomo), People, 1 point, Dark Side.
 * Catalog wording: "You deploy Bib Fortuna or another alien leader to the site where your Jabba is, or deploy your
 * Jabba to the site where your alien leader is."
 * <p>
 * Bib Fortuna (Jabba's Palace) is an alien leader; Bib Fortuna (Reflections III) has no leader keyword but is named in
 * the row; Ephant Mon is an alien leader. Jabba The Hutt is Jabba. Everything happens at Dark's Tatooine: Marketplace
 * (Bib "deploys only on Tatooine"); the near miss uses a second Tatooine site, Mos Eisley.
 */
public class Achievement_jabbas_majordomo_Tests {
    private static final String ID = "jabbas-majordomo";

    private static VirtualTableScenario table() {
        return B25Table.open(
                new HashMap<>() {{
                    put("rebel", "1_28");       // Rebel Trooper
                }},
                new HashMap<>() {{
                    put("jabba", "6_109");      // Jabba The Hutt
                    put("bib", "6_98");         // Bib Fortuna (Jabba's Palace), alien leader
                    put("bib3", "13_55");       // Bib Fortuna (Reflections III), no leader keyword
                    put("ephant", "6_101");     // Ephant Mon, alien leader
                    put("rodian", "2_104");     // Rodian, not a leader
                    put("mosEisley", "1_295");  // Tatooine: Mos Eisley
                }});
    }

    @Test
    public void JabbasMajordomoCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Jabba's Majordomo", row.name());
        assertEquals("You deploy Bib Fortuna or another alien leader to the site where your Jabba is, or deploy your Jabba to the site where your alien leader is.", row.description());
        assertEquals(1, row.points());
        assertEquals("Jabba's Palace", row.group());
        assertEquals("Dark Side", row.side());
    }

    @Test
    public void BibFortunaDeployedToJabbasSiteEarnsItForDarkOnly() {
        var scn = table();
        var marketplace = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(marketplace, scn.GetDSCard("jabba"));

        // Jabba The Hutt is at the Marketplace; Bib Fortuna (an alien leader) deploys there.
        B25Table.darkDeploys(scn, scn.GetDSCard("bib"), marketplace, 8);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
        assertEquals(1, awards.Count(scn.DS, ID));
    }

    @Test
    public void ReflectionsBibWithoutTheLeaderKeywordStillEarnsIt() {
        var scn = table();
        var marketplace = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(marketplace, scn.GetDSCard("jabba"));

        // The Reflections III Bib is not a leader in GEMP, but the row names Bib Fortuna.
        B25Table.darkDeploys(scn, scn.GetDSCard("bib3"), marketplace, 8);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void JabbaDeployedToEphantMonsSiteEarnsIt() {
        var scn = table();
        var marketplace = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(marketplace, scn.GetDSCard("ephant"));

        // The other way round: Ephant Mon (an alien leader) waits at the Marketplace and Jabba deploys there.
        B25Table.darkDeploys(scn, scn.GetDSCard("jabba"), marketplace, 10);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void BibDeployedToAnotherTatooineSiteDoesNotEarnIt() {
        var scn = table();
        var marketplace = scn.GetDSStartingLocation();
        var mosEisley = scn.GetDSCard("mosEisley");
        scn.StartGame();
        scn.MoveLocationToTable(mosEisley);
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(marketplace, scn.GetDSCard("jabba"));

        // Jabba is at the Marketplace; Bib goes to Mos Eisley instead.
        B25Table.darkDeploys(scn, scn.GetDSCard("bib"), mosEisley, 8);

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void ARodianDeployedToJabbasSiteDoesNotEarnIt() {
        var scn = table();
        var marketplace = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(marketplace, scn.GetDSCard("jabba"));

        // A Rodian is an alien but not a leader.
        B25Table.darkDeploys(scn, scn.GetDSCard("rodian"), marketplace, 8);

        awards.AssertNobodyEarned(ID);
    }
}
