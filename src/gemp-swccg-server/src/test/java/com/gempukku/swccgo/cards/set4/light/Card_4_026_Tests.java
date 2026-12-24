package com.gempukku.swccgo.cards.set4.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_4_026_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("maneuver", "4_26");
                    put("field", "4_81");
                    put("xwing", "1_146");
                    put("anoat", "4_80");
                }},
                new HashMap<>() {{
                    put("effect", "1_210");
                    put("immune", "4_129");
                    put("utinni", "1_220");
                    put("jawa", "1_182");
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
    public void IneffectiveManeuverStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("maneuver").getBlueprint();

        assertEquals("Ineffective Maneuver", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.DAGOBAH, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DAGOBAH);
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        assertTrue(card.isImmuneToCardTitle(Title.Alter));
    }

    @Test
    public void IneffectiveManeuverDeploysOnEffectOrUtinniEffectNotImmuneToAlter() {
        var scn = GetScenario();
        var maneuver = scn.GetLSCard("maneuver");
        var effect = scn.GetDSCard("effect");
        var immune = scn.GetDSCard("immune");
        var utinni = scn.GetDSCard("utinni");
        var jawa = scn.GetDSCard("jawa");

        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(effect, immune);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), jawa);
        scn.AttachCardsTo(jawa, utinni);
        scn.MoveCardsToLSHand(maneuver);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(maneuver);
        assertTrue(scn.LSHasCardChoicesAvailable(effect, utinni));
        assertTrue(scn.LSHasCardChoiceNotAvailable(immune));
    }

    /** Dark Side's draw phase with Ineffective Maneuver on its Effect. */
    private void DrawPhase(VirtualTableScenario scn, boolean occupyAsteroidSector) {
        var maneuver = scn.GetLSCard("maneuver");
        var field = scn.GetLSCard("field");
        var xwing = scn.GetLSCard("xwing");
        var anoat = scn.GetLSCard("anoat");
        var effect = scn.GetDSCard("effect");
        scn.StartGame();
        scn.MoveLocationToTable(anoat);
        scn.MoveLocationToTable(field);
        scn.MoveCardsToDSSideOfTable(effect);
        scn.AttachCardsTo(effect, maneuver);
        scn.MoveCardsToLocation(occupyAsteroidSector ? field : anoat, xwing);
        scn.SkipToPhase(Phase.MOVE);
        assertFalse(scn.LSAnyDecisionsAvailable());
        scn.PassMoveActions();
        scn.PassAllResponses();
        assertTrue(scn.AwaitingDSDrawPhaseActions());
        scn.DSPass();
    }

    @Test
    public void IneffectiveManeuverMakesOwnerLoseOneForceOrCancelEffectDuringTheirDrawPhaseOwnerCancels() {
        var scn = GetScenario();
        var maneuver = scn.GetLSCard("maneuver");
        var effect = scn.GetDSCard("effect");
        //test1: once per draw phase
        DrawPhase(scn, true);
        scn.LSUseCardAction(maneuver);
        scn.PassAllResponses();
        scn.DSChoose("Cancel");
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, effect);
        assertInZone(Zone.LOST_PILE, maneuver);
    }

    @Test
    public void IneffectiveManeuverMakesOwnerLoseOneForceOrCancelEffectDuringTheirDrawPhaseOwnerLosesForce() {
        var scn = GetScenario();
        var maneuver = scn.GetLSCard("maneuver");
        var effect = scn.GetDSCard("effect");
        //test1: 1 Force, the Effect stays
        //test2: once per draw phase
        DrawPhase(scn, true);
        int lost = scn.GetDSLostPileCount();
        scn.LSUseCardAction(maneuver);
        scn.PassAllResponses();
        scn.DSChoose("Lose 1 Force");
        scn.PassAllResponses();
        scn.DSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(lost + 1, scn.GetDSLostPileCount()); //test1
        assertInZone(Zone.SIDE_OF_TABLE, effect);
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(maneuver)); //test2
    }

    @Test
    public void IneffectiveManeuverDoesNothingWhenYouDoNotOccupyAsteroidSector() {
        var scn = GetScenario();
        var maneuver = scn.GetLSCard("maneuver");

        DrawPhase(scn, false);
        assertTrue(scn.AwaitingLSDrawPhaseActions());
        assertFalse(scn.LSCardActionAvailable(maneuver));
    }
}
