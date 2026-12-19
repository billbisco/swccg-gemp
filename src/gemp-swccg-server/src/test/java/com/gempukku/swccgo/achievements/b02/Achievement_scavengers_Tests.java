package com.gempukku.swccgo.achievements.b02;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Scavengers (scavengers), People, 3 points, Generic.
 * Catalog wording: "You have 4 or more Jawas on table."
 * <p>
 * 3 Jawas wait at Dark's Tatooine: Marketplace; the 4th (Kalit for Light, Wittin for Dark, both "Deploys only on
 * Tatooine") is deployed there.
 */
public class Achievement_scavengers_Tests {
    private static final String ID = "scavengers";

    private static VirtualTableScenario table() {
        return B02Table.open(
                new HashMap<>() {{
                    put("jawa1", "1_012");
                    put("jawa2", "1_012");
                    put("jawa3", "1_012");
                    put("kalit", "6_022");
                    put("rebel", "1_028");
                }},
                new HashMap<>() {{
                    put("jawa1", "1_182");
                    put("jawa2", "1_182");
                    put("jawa3", "1_182");
                    put("wittin", "6_135");
                }});
    }

    @Test
    public void ScavengersCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Scavengers", row.name());
        assertEquals("You have 4 or more Jawas on table.", row.description());
        assertEquals(3, row.points());
        assertEquals("Species", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void KalitAsTheFourthJawaEarnsItForLightOnly() {
        var scn = table();
        var marketplace = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(marketplace, scn.GetLSCard("jawa1"), scn.GetLSCard("jawa2"), scn.GetLSCard("jawa3"));
        awards.AssertNobodyEarned(ID);

        B02Table.lightDeploys(scn, scn.GetLSCard("kalit"), marketplace, 6);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
        assertEquals(1, awards.Count(scn.LS, ID));
    }

    @Test
    public void WittinAsTheFourthJawaEarnsItForDarkOnly() {
        var scn = table();
        var marketplace = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(marketplace, scn.GetDSCard("jawa1"), scn.GetDSCard("jawa2"), scn.GetDSCard("jawa3"));

        B02Table.darkDeploys(scn, scn.GetDSCard("wittin"), marketplace, 6);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void ThreeJawasAndARebelTrooperDoNotEarnIt() {
        var scn = table();
        var marketplace = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(marketplace, scn.GetLSCard("jawa1"), scn.GetLSCard("jawa2"), scn.GetLSCard("kalit"));

        // 3 Jawas (2 Jawas and Kalit); the 4th character is a Rebel Trooper.
        B02Table.lightDeploys(scn, scn.GetLSCard("rebel"), marketplace, 6);

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void ThreeJawasAndAnOpponentsJawaDoNotEarnIt() {
        var scn = table();
        var marketplace = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(marketplace, scn.GetLSCard("jawa1"), scn.GetLSCard("jawa2"), scn.GetDSCard("jawa1"));

        // Light's 3rd Jawa: Kalit. Dark's Jawa on the same site is not Light's.
        B02Table.lightDeploys(scn, scn.GetLSCard("kalit"), marketplace, 6);

        awards.AssertNobodyEarned(ID);
    }
}
