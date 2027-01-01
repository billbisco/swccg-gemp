package com.gempukku.swccgo.achievements.b27;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Kickback (kickback), People, 1 point, Dark Side.
 * Catalog wording: "Your Advosze activates 1 Force as a 'kickback' when you deploy a weapon or device from hand to his
 * location."
 * <p>
 * Advosze (2_82, A New Hope): "Whenever you deploy a weapon or device from hand at same location, activate 1 Force as
 * a 'kickback.'" Hook: Advosze reports the card fact advosze-kickback after the Force is activated. Dark deploys a
 * Blaster Rifle (1_312) on a Stormtrooper (1_194) at Advosze's Tatooine: Marketplace; the near miss deploys it on a
 * Stormtrooper at another site.
 */
public class Achievement_kickback_Tests {
    private static final String ID = "kickback";

    private static VirtualTableScenario table() {
        var scn = B27Table.open(
                new HashMap<>() {{
                    put("cantina", "1_128");
                }},
                new HashMap<>() {{
                    put("advosze", "2_82");
                    put("trooper", "1_194");
                    put("rifle", "1_312");
                }});
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("cantina"));
        return scn;
    }

    /** Dark deploys its Blaster Rifle from hand on the Stormtrooper; returns Dark's Force Pile change. */
    private static int darkDeploysTheRifle(VirtualTableScenario scn) {
        var rifle = scn.GetDSCard("rifle");
        scn.MoveCardsToDSHand(rifle);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSActivateForceCheat(4);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(rifle);
        scn.DSChooseCard(scn.GetDSCard("trooper"));
        scn.PassAllResponses();
        assertEquals(scn.GetDSCard("trooper"), rifle.getAttachedTo());
        return scn.GetDSForcePileCount() - force;
    }

    @Test
    public void KickbackCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Kickback", row.name());
        assertEquals("Your Advosze activates 1 Force as a 'kickback' when you deploy a weapon or device from hand to his location.", row.description());
        assertEquals(1, row.points());
        assertEquals("Characters", row.group());
        assertEquals("Dark Side", row.side());
    }

    @Test
    public void ABlasterRifleDeployedAtAdvoszesSiteEarnsItForDarkOnly() {
        var scn = table();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("advosze"), scn.GetDSCard("trooper"));

        int change = darkDeploysTheRifle(scn);
        // Blaster Rifle costs 2; the kickback activates 1 back.
        assertEquals(-1, change);

        awards.AssertEarned(scn.DS, ID);
        assertEquals("Advosze", awards.Detail(scn.DS, ID));
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void ABlasterRifleDeployedAtAnotherSiteEarnsNothing() {
        var scn = table();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("advosze"));
        scn.MoveCardsToLocation(scn.GetLSCard("cantina"), scn.GetDSCard("trooper"));

        int change = darkDeploysTheRifle(scn);
        // No kickback: the full cost of 2.
        assertEquals(-2, change);

        awards.AssertNobodyEarned(ID);
    }
}
