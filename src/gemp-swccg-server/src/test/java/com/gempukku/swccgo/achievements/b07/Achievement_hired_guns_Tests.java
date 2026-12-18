package com.gempukku.swccgo.achievements.b07;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Hired Guns (hired-guns), People, 3 points, Dark Side.
 * Catalog wording: "You have 3 or more mercenaries on table."
 * <p>
 * Two Abyssin wait at Tatooine: Marketplace; the third is deployed there.
 * Near misses: Dark's third card is Wooof (a smuggler, no mercenary); and Light's three mercenaries (Doallyn, Rakes
 * Jevorik, Jaxxon) do not earn it, because it is a Dark Side row.
 */
public class Achievement_hired_guns_Tests {
    private static final String ID = "hired-guns";

    private static VirtualTableScenario table() {
        return B07Table.open(
                new HashMap<>() {{
                    put("rakes", "15_12");     // Rakes Jevorik
                    put("jaxxon", "224_17");     // Jaxxon
                    put("doallyn", "6_38");     // Doallyn
                }},
                new HashMap<>() {{
                    put("abyssin1", "6_91");     // Abyssin
                    put("abyssin2", "6_91");
                    put("abyssin3", "6_91");
                    put("wooof", "6_136");     // Wooof: a smuggler
                }});
    }

    @Test
    public void HiredGunsCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Hired Guns", row.name());
        assertEquals("You have 3 or more mercenaries on table.", row.description());
        assertEquals(3, row.points());
        assertEquals("People", row.group());
        assertEquals("Dark Side", row.side());
    }

    @Test
    public void ThirdAbyssinDeployedEarnsItForDarkOnly() {
        var scn = table();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetDSCard("abyssin1"), scn.GetDSCard("abyssin2"));

        B07Table.darkDeploys(scn, scn.GetDSCard("abyssin3"), site, 6);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void TwoMercenariesAndASmugglerDoNotEarnIt() {
        var scn = table();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetDSCard("abyssin1"), scn.GetDSCard("abyssin2"));

        B07Table.darkDeploys(scn, scn.GetDSCard("wooof"), site, 6);

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void LightsThreeMercenariesDoNotEarnIt() {
        var scn = table();
        var site = scn.GetLSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetLSCard("rakes"), scn.GetLSCard("jaxxon"));

        B07Table.lightDeploys(scn, scn.GetLSCard("doallyn"), site, 6);

        awards.AssertNobodyEarned(ID);
    }
}
