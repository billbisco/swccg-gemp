package com.gempukku.swccgo.achievements.b04;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * His High Exaltedness (bo-shuda, id kept from the old name Bo Shuda), People, 5 points, Dark Side.
 * Catalog wording: "You have Jabba at the Audience Chamber with your aliens of 4 or more other species there."
 * <p>
 * Jabba The Hutt holds court at Jabba's Palace: Audience Chamber with aliens of several species; Dark deploys one
 * more alien there. Jabba's own species (Hutt) is not one of the 4 (Bill, 18 Dec 2026), so Gardulla The Hutt (12_106)
 * beside him adds nothing.
 */
public class Achievement_bo_shuda_Tests {
    private static final String ID = "bo-shuda";

    private static VirtualTableScenario table() {
        return B04Table.open(
                new HashMap<>() {{

                }},
                new HashMap<>() {{
                    put("jabba", "6_109");     // Jabba The Hutt (Jabba's Palace), a Hutt
                    put("gardulla", "12_106");     // Gardulla The Hutt (Coruscant), a Hutt
                    put("rodian", "2_104");     // Rodian (A New Hope)
                    put("aqualish", "6_094");     // Aqualish (Jabba's Palace)
                    put("chevin", "6_099");     // Chevin (Jabba's Palace)
                    put("abyssin", "6_091");     // Abyssin (Jabba's Palace)
                }});
    }

    @Test
    public void HisHighExaltednessCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("His High Exaltedness", row.name());
        assertEquals("You have Jabba at the Audience Chamber with your aliens of 4 or more other species there.", row.description());
        assertEquals(5, row.points());
        assertEquals("Jabba's Palace", row.group());
        assertEquals("Dark Side", row.side());
    }

    @Test
    public void FourthOtherSpeciesDeployedToJabbasAudienceChamberEarnsItForDarkOnly() {
        var scn = table();
        var chamber = B04Table.chamber(scn);
        B04Table.start(scn);
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(chamber, scn.GetDSCard("jabba"), scn.GetDSCard("rodian"), scn.GetDSCard("aqualish"),
                scn.GetDSCard("chevin"));
        awards.AssertNobodyEarned(ID);

        // The Abyssin deploys for 2: Rodian, Aqualish, Chevin and Abyssin with Jabba.
        B04Table.darkDeploys(scn, scn.GetDSCard("abyssin"), chamber, 2);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void ThreeOtherSpeciesWithJabbaDoNotEarnIt() {
        var scn = table();
        var chamber = B04Table.chamber(scn);
        B04Table.start(scn);
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(chamber, scn.GetDSCard("jabba"), scn.GetDSCard("rodian"), scn.GetDSCard("aqualish"));

        // The Chevin deploys for 3: 3 other species with Jabba (4 counting Jabba the Hutt himself, who does not count).
        B04Table.darkDeploys(scn, scn.GetDSCard("chevin"), chamber, 3);

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void ASecondHuttDoesNotCountAsAnotherSpecies() {
        var scn = table();
        var chamber = B04Table.chamber(scn);
        B04Table.start(scn);
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(chamber, scn.GetDSCard("jabba"), scn.GetDSCard("rodian"), scn.GetDSCard("aqualish"),
                scn.GetDSCard("gardulla"));

        // The Chevin deploys for 3: Rodian, Aqualish and Chevin, plus Gardulla, a Hutt like Jabba: still 3 other species.
        B04Table.darkDeploys(scn, scn.GetDSCard("chevin"), chamber, 3);

        awards.AssertNobodyEarned(ID);
    }
}
