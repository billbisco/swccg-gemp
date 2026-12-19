package com.gempukku.swccgo.achievements.b25;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Muftak And Kabe (muftak-and-kabe), People, 1 points, Light Side.
 * Catalog wording: "You have a Talz and a Chadra-Fan on table."
 * <p>
 * The first cards wait at Dark's Tatooine: Marketplace (put there before the moment); the last one is deployed there
 * from hand, which is when the board is checked.
 */
public class Achievement_muftak_and_kabe_Tests {
    private static final String ID = "muftak-and-kabe";

    private static VirtualTableScenario table() {
        return B25Table.open(
                new HashMap<>() {{
                    put("talz", "1_31"); // Talz
                    put("caldera", "11_1"); // Caldera Righim (Talz)
                    put("kabe", "1_14"); // Kabe (Chadra-Fan)
                    put("chadrafan", "6_9"); // Chadra-Fan
                    put("rebel", "1_28"); // Rebel Trooper (Alderaanian)
                }},
                new HashMap<>() {{
                    put("trooper", "1_194"); // Stormtrooper
                }});
    }

    @Test
    public void MuftakAndKabeCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Muftak And Kabe", row.name());
        assertEquals("You have a Talz and a Chadra-Fan on table.", row.description());
        assertEquals(1, row.points());
        assertEquals("Species", row.group());
        assertEquals("Light Side", row.side());
    }

    @Test
    public void KabeDeployedWithATalzOnTableEarnsItForLightOnly() {
        var scn = table();
        var marketplace = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(marketplace, scn.GetLSCard("talz"));
        awards.AssertNobodyEarned(ID);

        // A Talz on table; Kabe is a Chadra-Fan.
        B25Table.lightDeploys(scn, scn.GetLSCard("kabe"), marketplace, 8);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
        assertEquals(1, awards.Count(scn.LS, ID));
    }

    @Test
    public void ChadraFanDeployedWithCalderaRighimOnTableEarnsIt() {
        var scn = table();
        var marketplace = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(marketplace, scn.GetLSCard("caldera"));
        awards.AssertNobodyEarned(ID);

        // Caldera Righim is a Talz; the non-unique Chadra-Fan counts as well as Kabe.
        B25Table.lightDeploys(scn, scn.GetLSCard("chadrafan"), marketplace, 8);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
        assertEquals(1, awards.Count(scn.LS, ID));
    }

    @Test
    public void TwoTalzWithoutAChadraFanDoNotEarnIt() {
        var scn = table();
        var marketplace = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(marketplace, scn.GetLSCard("talz"), scn.GetLSCard("rebel"));
        awards.AssertNobodyEarned(ID);

        // 2 Talz and a Rebel Trooper: no Chadra-Fan.
        B25Table.lightDeploys(scn, scn.GetLSCard("caldera"), marketplace, 8);

        awards.AssertNobodyEarned(ID);
    }
}
