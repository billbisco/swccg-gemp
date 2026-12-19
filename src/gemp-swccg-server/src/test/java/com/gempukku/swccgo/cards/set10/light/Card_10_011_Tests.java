package com.gempukku.swccgo.cards.set10.light;

import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.*;

/**
 * Mercenary Armor (Reflections II): "Use 2 Force (free on Leia) to deploy on a Rebel without armor. Character gains
 * spy skill, power +3, armor = 4, and immunity to attrition < 3. Imperial Barrier is canceled. Blasters deploy for
 * free and fire for free on this character."
 */
public class Card_10_011_Tests {

    private VirtualTableScenario Started() {
        var scn = new VirtualTableScenario(new HashMap<>(Map.of(
                "armor", "10_11", "leia", "1_17", "luke", "1_19", "tk422", "7_48",
                "sporting", "1_156", "obiwan", "1_21")),
                new HashMap<>(Map.of("vader", "1_168", "barrier", "1_249")),
                45, 45, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
        scn.StartGame();
        return scn;
    }

    private float Power(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().getPower(scn.gameState(), card);
    }

    private float Armor(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().getArmor(scn.gameState(), card);
    }

    private float Immunity(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), card);
    }

    private boolean IsSpy(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().hasKeyword(scn.gameState(), card, Keyword.SPY);
    }

    private boolean HasArmorAttached(VirtualTableScenario scn, PhysicalCardImpl card) {
        return Filters.hasAttached(scn.GetLSCard("armor")).accepts(scn.gameState(), scn.game().getModifiersQuerying(), card);
    }

    /** Leia, Luke and TK-422 at Light's site; Light in its deploy phase with the given Force in its Force Pile. */
    private VirtualTableScenario LightDeployPhase(int force) {
        var scn = Started();
        var site = scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard("leia"), scn.GetLSCard("luke"), scn.GetLSCard("tk422"));
        scn.MoveCardsToLSHand(scn.GetLSCard("armor"), scn.GetLSCard("sporting"), scn.GetLSCard("obiwan"));
        // Fill the Force Pile before the deploy phase starts, so Light's first deploy decision already counts it.
        scn.EnsureLSForcePile(force);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.EnsureLSForcePile(force);
        scn.DrainLSForcePileTo(force);
        return scn;
    }

    /** As above, then Light starts deploying the armor; returns at the target choice. */
    private VirtualTableScenario StartArmorDeploy(int force) {
        var scn = LightDeployPhase(force);
        scn.LSDeployCard(scn.GetLSCard("armor"));
        return scn;
    }

    private void ChooseBearer(VirtualTableScenario scn, String name) {
        var bearer = scn.GetLSCard(name);
        scn.LSChooseCard(bearer);
        scn.PassAllResponses();
        if (scn.GetAwaitingDecision(scn.DS) != null && scn.DSDecisionAvailable("action or Pass")) scn.DSPass();
        assertInZone(Zone.ATTACHED, scn.GetLSCard("armor"));
        assertEquals(bearer, scn.GetLSCard("armor").getAttachedTo());
    }

    @Test
    public void TargetsAreRebelsWithoutArmorOnlySoArmoredTk422IsNotAChoice() {
        var scn = StartArmorDeploy(2);
        assertTrue(scn.LSHasCardChoiceAvailable(scn.GetLSCard("leia")));
        assertTrue(scn.LSHasCardChoiceAvailable(scn.GetLSCard("luke")));
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetLSCard("tk422")));
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetDSCard("vader")));
    }

    @Test
    public void OnLeiaItIsFreeAndGivesSpyPowerPlusThreeArmorFourAndImmunityThree() {
        var scn = StartArmorDeploy(0);
        var leia = scn.GetLSCard("leia");
        assertEquals(3, Power(scn, leia), scn.epsilon);
        ChooseBearer(scn, "leia");
        assertEquals(0, scn.GetLSForcePileCount());
        assertTrue(HasArmorAttached(scn, leia));
        assertEquals(6, Power(scn, leia), scn.epsilon);
        assertEquals(4, Armor(scn, leia), scn.epsilon);
        assertTrue(IsSpy(scn, leia)); // Leia is already a spy; Luke's test checks the gained skill.
        // Leia's own 'diplomatic' immunity is < 2; the armor's immunity < 3 is the higher one.
        assertEquals(3, Immunity(scn, leia), scn.epsilon);
        // Luke is not wearing it.
        assertEquals(3, Power(scn, scn.GetLSCard("luke")), scn.epsilon);
        assertFalse(HasArmorAttached(scn, scn.GetLSCard("luke")));
    }

    @Test
    public void OnAnotherRebelItCostsTwoAndStillGivesItsBonuses() {
        var scn = StartArmorDeploy(2);
        ChooseBearer(scn, "luke");
        var luke = scn.GetLSCard("luke");
        assertEquals(0, scn.GetLSForcePileCount());
        assertTrue(HasArmorAttached(scn, luke));
        assertEquals(6, Power(scn, luke), scn.epsilon);
        assertEquals(4, Armor(scn, luke), scn.epsilon);
        assertTrue(IsSpy(scn, luke));
        assertEquals(3, Power(scn, scn.GetLSCard("leia")), scn.epsilon);
        scn.MoveCardsToLSHand(scn.GetLSCard("armor"));
        assertFalse(IsSpy(scn, luke));
        assertEquals(3, Power(scn, luke), scn.epsilon);
    }

    @Test
    public void BonusesEndWhenTheArmorLeaves() {
        var scn = StartArmorDeploy(0);
        ChooseBearer(scn, "leia");
        var leia = scn.GetLSCard("leia");
        scn.MoveCardsToLSHand(scn.GetLSCard("armor"));
        assertEquals(3, Power(scn, leia), scn.epsilon);
        assertFalse(HasArmorAttached(scn, leia));
        assertEquals(0, Armor(scn, leia), scn.epsilon);
    }

    @Test
    public void BlastersDeployForFreeOnTheWearer() {
        var scn = StartArmorDeploy(0);
        ChooseBearer(scn, "leia");
        // Leia's Sporting Blaster normally uses 1 Force to deploy on Leia; Light has none.
        assertEquals(0, scn.GetLSForcePileCount());
        assertTrue(scn.LSDeployAvailable(scn.GetLSCard("sporting")));
    }

    /** Dark plays Imperial Barrier on Obi-Wan just after he deploys; Leia wears the armor only when asked. */
    private void ImperialBarrierOnObiWan(boolean armorOnTable) {
        var scn = armorOnTable ? StartArmorDeploy(6) : LightDeployPhase(6);
        if (armorOnTable) ChooseBearer(scn, "leia");
        scn.EnsureDSForcePile(2);
        var barrier = scn.GetDSCard("barrier");
        var obiwan = scn.GetLSCard("obiwan");
        scn.MoveCardsToDSHand(barrier);
        scn.LSDeployCard(obiwan);
        if (scn.LSDecisionAvailable("Choose where")) scn.LSChooseCard(scn.GetLSStartingLocation());
        // Pass the responses to deploying until Obi-Wan has 'just deployed' and Dark may respond with the Barrier.
        for (int i = 0; i < 10 && !scn.DSCardPlayAvailable(barrier); i++) scn.PassResponses();
        assertInZone(Zone.AT_LOCATION, obiwan);
        assertTrue(scn.DSCardPlayAvailable(barrier));
        scn.DSPlayCard(barrier);
        scn.PassAllResponses();
        var mayNotMove = scn.game().getModifiersQuerying().mayNotMove(scn.gameState(), obiwan);
        if (armorOnTable) {
            // Mercenary Armor cancels Imperial Barrier, so Obi-Wan stays free to move.
            assertInZone(Zone.LOST_PILE, barrier);
            assertFalse(mayNotMove);
        } else {
            assertNotEquals(Zone.LOST_PILE, barrier.getZone());
            assertTrue(mayNotMove);
        }
    }

    @Test public void ImperialBarrierIsCanceledWhileTheArmorIsOnTable() { ImperialBarrierOnObiWan(true); }
    @Test public void ImperialBarrierWorksWithoutTheArmor() { ImperialBarrierOnObiWan(false); }
}
