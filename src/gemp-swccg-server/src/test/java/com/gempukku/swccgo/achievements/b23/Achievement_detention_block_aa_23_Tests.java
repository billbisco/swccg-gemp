package com.gempukku.swccgo.achievements.b23;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * Detention Block AA-23 (detention-block-aa-23), Force, 3 points, Dark Side.
 * Catalog wording: "You retrieve Force with Corporal Prescott or Torture."
 * <p>
 * Corporal Prescott (7_172): "When at a prison, instead of Force draining there, may use X Force to retrieve X Force,
 * where X = number of imprisoned Rebels there." Torture (6_158) LOST: "Target a droid at Droid Workshop that you have
 * captured or stolen. Droid is lost. Retrieve Force equal to droid's forfeit (doubled if stolen)." Prescott's prison is
 * Death Star: Detention Block Corridor (1_284); Leia is brought in by a Stormtrooper escort and delivered in Dark's
 * move phase. Torture's droid is R2-D2, stolen with a Caller (see the I'll Take That One tests).
 */
public class Achievement_detention_block_aa_23_Tests {
    private static final String ID = "detention-block-aa-23";

    @Test
    public void DetentionBlockAA23CatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Detention Block AA-23", row.name());
        assertEquals("You retrieve Force with Corporal Prescott or Torture.", row.description());
        assertEquals(3, row.points());
        assertEquals("Force", row.group());
        assertEquals("Dark Side", row.side());
    }

    /** A Stormtrooper escorts Leia at the Detention Block Corridor with Prescott; Dark delivers her to prison. */
    private static void leiaImprisoned(VirtualTableScenario scn) {
        var corridor = scn.GetDSCard("corridor");
        var escort = scn.GetDSCard("stormtrooper");
        scn.MoveLocationToTable(corridor);
        scn.MoveCardsToLocation(corridor, escort, scn.GetDSCard("prescott"));
        scn.CaptureCardWith(escort, scn.GetLSCard("leia"));
        scn.SkipToPhase(Phase.MOVE);
        scn.DSUseCardAction(escort, "Deliver captive to prison");
        scn.PassAllResponses();
        assertTrue(scn.GetLSCard("leia").isImprisoned());
        // Two cards in Dark's Lost Pile to retrieve from.
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSCard("stormtrooper2"), scn.GetDSCard("wuher"));
        scn.SkipToDSTurn(Phase.CONTROL);
    }

    @Test
    public void PrescottRetrievesForTheImprisonedLeiaAndEarnsItForDarkOnly() {
        var scn = DeviceTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        leiaImprisoned(scn);
        scn.EnsureDSForcePile(1);

        // X = 1 imprisoned Rebel: use 1 Force, retrieve 1.
        scn.DSUseCardAction(scn.GetDSCard("prescott"), "Retrieve 1 Force");
        scn.PassAllResponses();
        assertEquals(1, scn.GetDSLostPileCount());

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
        assertEquals(1, awards.Count(scn.DS, ID));
    }

    @Test
    public void TortureOnTheStolenR2EarnsItForDarkOnly() {
        var scn = DeviceTable.table();
        var r2 = scn.GetLSCard("r2");
        var torture = scn.GetDSCard("torture");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        Achievement_ill_take_that_one_Tests.darkCallerTable(scn, true);
        scn.MoveCardsToDSHand(torture);
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSCard("stormtrooper2"), scn.GetDSCard("wuher"), scn.GetDSCard("prescott"));
        Achievement_ill_take_that_one_Tests.darkCallerStealsR2(scn);
        // The opponent passes before Dark's next control action.
        scn.LSPass();

        // R2-D2's forfeit 2, doubled for a stolen droid = 4; three cards wait in the Lost Pile, all come back.
        scn.DSPlayCard(torture, "LOST");
        scn.DSChooseCard(r2);
        scn.PassAllResponses();
        assertEquals(1, scn.GetDSLostPileCount());

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void ForceDrainingAtThePrisonInsteadOfUsingPrescottEarnsNothing() {
        var scn = DeviceTable.table();
        var corridor = scn.GetDSCard("corridor");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        leiaImprisoned(scn);

        // Light has no icons at the corridor: a drain of 0, and Prescott's retrieval is not used.
        scn.DSForceDrainAt(corridor);
        scn.PassAllResponses();
        assertEquals(2, scn.GetDSLostPileCount());

        awards.AssertNobodyEarned(ID);
    }
}
