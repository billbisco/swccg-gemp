package com.gempukku.swccgo.achievements.b04;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Bo Shuda (bo-shuda), People, 5 points, Dark Side.
 * Catalog wording: "You have Jabba at the Audience Chamber with your aliens of 5 or more different species there."
 * <p>
 * Jabba The Hutt holds court at Jabba's Palace: Audience Chamber with aliens of several species; Dark deploys one
 * more alien there. Jabba himself is not one of the 5 species ("Jabba ... with your aliens of 5 or more different
 * species").
 */
public class Achievement_bo_shuda_Tests {
    private static final String ID = "bo-shuda";

    private static VirtualTableScenario table() {
        return B04Table.open(
                new HashMap<>() {{

                }},
                new HashMap<>() {{
                    put("jabba", "6_109");     // Jabba The Hutt (Jabba's Palace), a Hutt
                    put("rodian", "2_104");     // Rodian (A New Hope)
                    put("aqualish", "6_094");     // Aqualish (Jabba's Palace)
                    put("chevin", "6_099");     // Chevin (Jabba's Palace)
                    put("abyssin", "6_091");     // Abyssin (Jabba's Palace)
                    put("trandoshan", "6_126");     // Trandoshan (Jabba's Palace)
                }});
    }

    @Test
    public void BoShudaCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Bo Shuda", row.name());
        assertEquals("You have Jabba at the Audience Chamber with your aliens of 5 or more different species there.", row.description());
        assertEquals(5, row.points());
        assertEquals("People", row.group());
        assertEquals("Dark Side", row.side());
    }

    @Test
    public void FifthSpeciesDeployedToJabbasAudienceChamberEarnsItForDarkOnly() {
        var scn = table();
        var chamber = B04Table.chamber(scn);
        B04Table.start(scn);
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(chamber, scn.GetDSCard("jabba"), scn.GetDSCard("rodian"), scn.GetDSCard("aqualish"),
                scn.GetDSCard("chevin"), scn.GetDSCard("abyssin"));
        awards.AssertNobodyEarned(ID);

        // A Trandoshan deploys for 3: Rodian, Aqualish, Chevin, Abyssin and Trandoshan with Jabba.
        B04Table.darkDeploys(scn, scn.GetDSCard("trandoshan"), chamber, 3);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void FourSpeciesWithJabbaDoNotEarnIt() {
        var scn = table();
        var chamber = B04Table.chamber(scn);
        B04Table.start(scn);
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(chamber, scn.GetDSCard("jabba"), scn.GetDSCard("rodian"), scn.GetDSCard("aqualish"),
                scn.GetDSCard("chevin"));

        // The Abyssin deploys for 2: 4 species with Jabba (5 counting Jabba the Hutt himself, who does not count).
        B04Table.darkDeploys(scn, scn.GetDSCard("abyssin"), chamber, 2);

        awards.AssertNobodyEarned(ID);
    }
}
