package com.gempukku.swccgo.cards.set13.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_13_097_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("droidekas", "13_97");
                    put("droid", "12_104");
                    put("droid2", "12_104");
                    put("battledroid", "14_80");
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
    public void WhereAreThoseDroidekasStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("droidekas").getBlueprint();

        assertEquals("Where Are Those Droidekas?!", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.REFLECTIONS_III, card.getExpansionSet());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.REFLECTIONS_III);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    private void DrainWithDroidsInReserve(VirtualTableScenario scn) {
        var luke = scn.GetLSCard("luke");
        var droidekas = scn.GetDSCard("droidekas");
        var droid = scn.GetDSCard("droid");
        var droid2 = scn.GetDSCard("droid2");
        var battledroid = scn.GetDSCard("battledroid");
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(droidekas);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), luke);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToBottomOfDSReserveDeck(droid, droid2, battledroid);
    }

    private void StackDroid(VirtualTableScenario scn, int force) {
        var droidekas = scn.GetDSCard("droidekas");
        var droid = scn.GetDSCard("droid");
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(droidekas);
        scn.StackCardsOn(droidekas, droid);
        scn.DSActivateForceCheat(8);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DrainDSForcePileTo(force);
        scn.SkipToPhase(Phase.DEPLOY);
    }

    @Test
    public void WhereAreThoseDroidekasDeploysOnTable() {
        var scn = GetScenario();
        var droidekas = scn.GetDSCard("droidekas");

        scn.StartGame();
        scn.MoveCardsToDSHand(droidekas);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(droidekas);
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, droidekas);
    }

    @Test
    public void WhereAreThoseDroidekasCancelsForceDrainByStackingDestroyerDroidFromReserveDeck() {
        var scn = GetScenario();
        //test1: only a destroyer droid
        //test2: it is placed here, the Force drain is canceled
        var droidekas = scn.GetDSCard("droidekas");
        var droid = scn.GetDSCard("droid");

        DrainWithDroidsInReserve(scn);
        scn.LSForceDrainAt(scn.GetLSStartingLocation());
        scn.DSUseCardAction(droidekas, "Cancel Force drain");
        scn.PassAllResponses();
        assertEquals(2, scn.DSGetSelectableCount()); //test1
        scn.DSChooseCard(droid);
        scn.PassAllResponses();
        assertTrue(scn.IsStackedOn(droidekas, droid)); //test2
        assertFalse(scn.IsActiveForceDrain());
    }

    @Test
    public void WhereAreThoseDroidekasCannotCancelForceDrainWhileCardIsHere() {
        var scn = GetScenario();
        var droidekas = scn.GetDSCard("droidekas");
        var droid = scn.GetDSCard("droid");

        DrainWithDroidsInReserve(scn);
        scn.StackCardsOn(droidekas, droid);
        scn.LSForceDrainAt(scn.GetLSStartingLocation());
        assertFalse(scn.DSAnyDecisionsAvailable() && scn.DSCardActionAvailable(droidekas));
    }

    @Test
    public void WhereAreThoseDroidekasDeploysDestroyerDroidFromHereForFiveForce() {
        var scn = GetScenario();
        var droidekas = scn.GetDSCard("droidekas");
        var droid = scn.GetDSCard("droid");

        StackDroid(scn, 6);
        scn.DSUseCardAction(droidekas, "Deploy a destroyer droid");
        scn.PassAllResponses();
        scn.DSChooseCard(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSStartingLocation(), droid);
        assertEquals(1, scn.GetDSForcePileCount());
    }

    @Test
    public void WhereAreThoseDroidekasCannotDeployDestroyerDroidForFourForce() {
        var scn = GetScenario();
        var droidekas = scn.GetDSCard("droidekas");

        StackDroid(scn, 4);
        assertTrue(scn.AwaitingDSDeployPhaseActions());
        assertFalse(scn.DSCardActionAvailable(droidekas));
    }
}
