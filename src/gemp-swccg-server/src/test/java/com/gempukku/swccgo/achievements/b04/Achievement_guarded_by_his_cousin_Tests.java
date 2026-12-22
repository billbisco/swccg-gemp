package com.gempukku.swccgo.achievements.b04;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Guarded By His Cousin (guarded-by-his-cousin), Species, 3 points, Light Side.
 * Catalog wording: "You deploy Sai'torr Kal Fas on your Saurin."
 * <p>
 * Changed by Bill 21 Dec 2026: deploying Sai'torr Kal Fas on a Saurin is enough (no battle).
 * Sai'torr Kal Fas (Premiere, an Effect): "Deploy on your non-warrior character (except droids) to give that character
 * [Warrior] skill. OR Deploy on your warrior. That character is power +1." Light deploys it in its deploy phase.
 */
public class Achievement_guarded_by_his_cousin_Tests {
    private static final String ID = "guarded-by-his-cousin";

    private static VirtualTableScenario table() {
        return B04Table.open(
                new HashMap<>() {{
                    put("saurin", "2_020");     // Saurin (A New Hope), power 2, a warrior
                    put("saitorr", "1_064");     // Sai'torr Kal Fas (Premiere): on a warrior, power +1
                    put("rebel", "1_028");     // Rebel Trooper (Premiere): not a Saurin
                }},
                new HashMap<>() {{
                }});
    }

    @Test
    public void GuardedByHisCousinCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Guarded By His Cousin", row.name());
        assertEquals("You deploy Sai'torr Kal Fas on your Saurin.", row.description());
        assertEquals(3, row.points());
        assertEquals("Species", row.group());
        assertEquals("Light Side", row.side());
    }

    @Test
    public void SaitorrKalFasDeployedOnASaurinEarnsItForLightOnly() {
        var scn = table();
        var saurin = scn.GetLSCard("saurin");
        var saitorr = scn.GetLSCard("saitorr");
        B04Table.start(scn);
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(B04Table.marketplace(scn), saurin);

        // Sai'torr Kal Fas (no deploy cost) deploys on the Saurin in Light's deploy phase.
        B04Table.lightDeploys(scn, saitorr, saurin, 0);
        assertEquals(saurin, saitorr.getAttachedTo());

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void SaitorrKalFasDeployedOnARebelTrooperDoesNotEarnIt() {
        var scn = table();
        var rebel = scn.GetLSCard("rebel");
        var saitorr = scn.GetLSCard("saitorr");
        B04Table.start(scn);
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(B04Table.marketplace(scn), rebel);

        // Sai'torr Kal Fas deploys on the Rebel Trooper (a non-warrior character), not on a Saurin.
        B04Table.lightDeploys(scn, saitorr, rebel, 0);
        assertEquals(rebel, saitorr.getAttachedTo());

        awards.AssertNobodyEarned(ID);
    }
}
