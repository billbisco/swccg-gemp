package com.gempukku.swccgo.cards.set6.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_6_129_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("vizam", "6_129");
                    put("advosze", "2_82");
                    put("cannon", "6_174");
                    put("blaster", "1_317");
                    put("ubrikkian", "1_310");
                    put("ubrikkian2", "1_310");
                    put("bib", "6_98");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void VizamStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("vizam").getBlueprint();

        assertEquals("Vizam", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.JABBAS_PALACE, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertEquals(1, card.getLandspeed(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        assertEquals(Species.NIKTO, card.getSpecies());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.JABBAS_PALACE);
            add(Icon.ALIEN);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void VizamDeploysOnlyOnTatooine() {
        var scn = GetScenario();
        var vizam = scn.GetDSCard("vizam");

        scn.StartGame();
        scn.MoveCardsToDSHand(vizam);
        scn.EnsureDSForcePile(3);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(vizam);
        assertTrue(scn.DSHasCardChoiceAvailable(scn.GetDSStartingLocation()));
        assertFalse(scn.DSHasCardChoiceAvailable(scn.GetLSStartingLocation()));
    }

    @Test
    public void VizamPowerIsPlusThreeWhenDefendingBattle() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var vizam = scn.GetDSCard("vizam");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), vizam, luke);
        assertEquals(2, scn.GetPower(vizam));
        scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        assertEquals(5, scn.GetPower(vizam));
    }

    @Test
    public void VizamPowerIsNotIncreasedWhenAttacking() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var vizam = scn.GetDSCard("vizam");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), vizam, luke);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        assertEquals(2, scn.GetPower(vizam));
    }

    @Test
    public void VizamTakesVehicleWeaponIntoHandDuringYourControlPhaseWhileWithYourAdvosze() {
        var scn = GetScenario();
        //test1: a vehicle weapon, not a character weapon
        //test2: once per control phase
        var vizam = scn.GetDSCard("vizam");
        var advosze = scn.GetDSCard("advosze");
        var cannon = scn.GetDSCard("cannon");
        var blaster = scn.GetDSCard("blaster");

        scn.StartGame();
        scn.MoveCardsToBottomOfDSReserveDeck(cannon, blaster);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), vizam, advosze);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSUseCardAction(vizam, "Take card into hand from Reserve Deck");
        assertEquals(1, scn.DSGetSelectableCount()); //test1
        scn.DSChooseCard(cannon);
        scn.PassAllResponses();
        assertInHand(cannon);
        scn.LSPass();
        assertTrue(scn.AwaitingDSControlPhaseActions());
        assertFalse(scn.DSCardActionAvailable(vizam)); //test2
    }

    @Test
    public void VizamCannotTakeVehicleWeaponIntoHandWithoutAdvosze() {
        var scn = GetScenario();
        var vizam = scn.GetDSCard("vizam");
        var advosze = scn.GetDSCard("advosze");
        var cannon = scn.GetDSCard("cannon");
        var bib = scn.GetDSCard("bib");

        scn.StartGame();
        scn.MoveCardsToBottomOfDSReserveDeck(cannon);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), vizam, bib);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), advosze);
        scn.SkipToPhase(Phase.CONTROL);
        assertTrue(scn.AwaitingDSControlPhaseActions());
        assertFalse(scn.DSCardActionAvailable(vizam));
    }

    /** Antipersonnel Laser Cannon ("Use 3 Force to deploy") deploys on the given vehicle. Returns the Force used. */
    private int DeployCannonOn(VirtualTableScenario scn, String vehicle) {
        var cannon = scn.GetDSCard("cannon");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vizam"), scn.GetDSCard("ubrikkian"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("ubrikkian2"));
        scn.MoveCardsToDSHand(cannon);
        scn.EnsureDSForcePile(5);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(cannon);
        scn.DSChooseCard(scn.GetDSCard(vehicle));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetDSCard(vehicle), cannon));
        return force - scn.GetDSForcePileCount();
    }

    @Test
    public void VizamLetsYourVehicleWeaponDeployFreeAtSameSite() {
        var scn = GetScenario();

        assertEquals(0, DeployCannonOn(scn, "ubrikkian"));
    }

    @Test
    public void VizamDoesNotLetVehicleWeaponDeployFreeAtAnotherSite() {
        var scn = GetScenario();

        assertEquals(3, DeployCannonOn(scn, "ubrikkian2"));
    }
}
