package com.gempukku.swccgo.cards.set12.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

/** Daultay Dofine */
public class Card_12_103_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("trooper", "1_28"); // Rebel Trooper
                }},
                new HashMap<>() {{
                    put("daultayDofine", "12_103");
                    put("droid", "14_80"); // Infantry Battle Droid
                    put("motti", "1_164"); // Admiral Motti
                    put("storm", "1_194"); // Stormtrooper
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
    public void DaultayDofineStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("daultayDofine").getBlueprint();
        
        assertEquals("Daultay Dofine", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.CORUSCANT, card.getExpansionSet());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(3, card.getAbility(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        assertEquals(Species.NEIMOIDIAN, card.getSpecies());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REPUBLIC);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CORUSCANT);
            add(Icon.REPUBLIC);
            add(Icon.PILOT);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.CAPTAIN);
        }});
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{
            add(Persona.DOFINE);
        }});
    }

    @Test
    public void DaultayDofineMayActivateUpToTwoForceAtStartOfDrawPhaseWithNoCardsInForcePile() {
        var scn = GetScenario();
        var daultayDofine = scn.GetDSCard("daultayDofine");
        var dstart = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(dstart, daultayDofine);
        scn.SkipToPhase(Phase.MOVE);
        scn.DrainDSForcePileTo(0);
        scn.PassMoveActions();
        while (!scn.DSDecisionAvailable("Optional responses") || !scn.DSCardActionAvailable(daultayDofine)) {
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        scn.DSUseCardAction(daultayDofine);
        scn.DSExpectDecision("Choose amount of Force to activate");
        assertEquals("2", scn.DSGetFirstADParam("max"));
        scn.DSDecided(2);
        scn.PassAllResponses();
        assertEquals(2, scn.GetDSForcePileCount());
    }

    @Test
    public void DaultayDofineMayNotActivateForceWithACardInForcePile() {
        var scn = GetScenario();
        var daultayDofine = scn.GetDSCard("daultayDofine");
        var dstart = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(dstart, daultayDofine);
        scn.SkipToPhase(Phase.MOVE);
        scn.EnsureDSForcePile(1);
        scn.DrainDSForcePileTo(1);
        scn.PassMoveActions();
        while (!(scn.AwaitingDSDrawPhaseActions())) {
            assertFalse(scn.DSDecisionAvailable("Optional responses") && scn.DSCardActionAvailable(daultayDofine));
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
    }

    /** Dark Side draws the card as battle destiny, with a destiny of 5 below it. */
    private void DrawsBattleDestiny(VirtualTableScenario scn, PhysicalCardImpl destiny) {
        var trooper = scn.GetLSCard("trooper");
        var daultayDofine = scn.GetDSCard("daultayDofine");
        var motti = scn.GetDSCard("motti");
        var dstart = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(dstart, daultayDofine, motti, trooper);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(dstart);
        scn.SkipToPowerSegment();
        scn.PrepareDSDestiny(5);
        scn.MoveCardsToTopOfDSReserveDeck(destiny);
        scn.PassPowerSegmentActions();
        scn.PassAllResponsesUntil("Do you want to draw");
        scn.DSChooseYes();
    }

    @Test
    public void DaultayDofineTakesAJustDrawnBattleDroidIntoHandToCancelAndRedrawDestiny() {
        var scn = GetScenario();
        var daultayDofine = scn.GetDSCard("daultayDofine");
        var droid = scn.GetDSCard("droid");
        scn.StartGame();
        DrawsBattleDestiny(scn, droid);
        while (!scn.DSDecisionAvailable("Optional responses") || !scn.DSCardActionAvailable(daultayDofine)) {
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        scn.DSUseCardAction(daultayDofine);
        while (!(scn.AwaitingLSAttritionPayment() || scn.AwaitingLSBattleDamagePayment())) {
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        assertInHand(droid);
        assertEquals(5, scn.GetDSTotalDestiny());
    }

    @Test
    public void DaultayDofineMayNotRedrawAnotherDestiny() {
        var scn = GetScenario();
        var daultayDofine = scn.GetDSCard("daultayDofine");
        var storm = scn.GetDSCard("storm");
        scn.StartGame();
        DrawsBattleDestiny(scn, storm);
        while (!(scn.AwaitingLSAttritionPayment() || scn.AwaitingLSBattleDamagePayment())) {
            assertFalse(scn.DSDecisionAvailable("Optional responses") && scn.DSCardActionAvailable(daultayDofine));
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        assertEquals(1, scn.GetDSTotalDestiny());
    }
}
