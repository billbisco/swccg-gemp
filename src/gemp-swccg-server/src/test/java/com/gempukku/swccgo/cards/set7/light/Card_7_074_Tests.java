package com.gempukku.swccgo.cards.set7.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_7_074_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("corridor", "5_84");
                    put("scrambled", "7_74");
                    put("shocking", "5_68");
                    put("barriers", "12_59");
                }},
                new HashMap<>() {{
                    put("danger", "4_136");
                    put("sense", "1_267");
                    put("alter", "1_234");
                    put("vader", "1_168");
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
    public void ScrambledTransmissionStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("scrambled").getBlueprint();

        assertEquals("Scrambled Transmission", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SPECIAL_EDITION);
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void ScrambledTransmissionDeploysOnYourSideOfTable() {
        var scn = GetScenario();
        var scrambled = scn.GetLSCard("scrambled");

        scn.StartGame();
        scn.MoveCardsToLSHand(scrambled);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSPlayCard(scrambled);
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, scrambled);
    }

    @Test
    public void ScrambledTransmissionTakesShockingInformationIntoHandOnceDuringEachOfYourControlPhases() {
        var scn = GetScenario();
        //test1: not during opponent's control phase
        //test2: takes it, once this phase
        //test3: again next turn
        var scrambled = scn.GetLSCard("scrambled");
        var shocking = scn.GetLSCard("shocking");

        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scrambled);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(scrambled)); //test1
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSUseCardAction(scrambled);
        scn.LSChooseCard(shocking);
        scn.PassAllResponses();
        assertInHand(shocking); //test2
        scn.MoveCardsToTopOfLSReserveDeck(shocking);
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(scrambled));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfLSReserveDeck(shocking);
        assertTrue(scn.LSCardActionAvailable(scrambled)); //test3
    }

    /** Opponent examines and reorders your two cards of Force Pile. */
    private void ExamineForcePile(VirtualTableScenario scn) {
        var danger = scn.GetDSCard("danger");
        scn.MoveCardsToDSHand(danger);
        scn.LSActivateForceCheat(2);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPlayUsedInterrupt(danger);
        scn.PassAllResponses();
        scn.DSChooseCard(scn.GetTopOfLSForcePile());
        scn.PassAllResponses();
    }

    @Test
    public void ScrambledTransmissionMakesOpponentsInterruptThatExaminesYourForcePileLost() {
        var scn = GetScenario();
        var scrambled = scn.GetLSCard("scrambled");
        var danger = scn.GetDSCard("danger");

        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scrambled);
        ExamineForcePile(scn);
        assertInZone(Zone.LOST_PILE, danger);
    }

    @Test
    public void ScrambledTransmissionOpponentsInterruptThatExaminesYourForcePileIsUsedWithoutIt() {
        var scn = GetScenario();
        var danger = scn.GetDSCard("danger");

        scn.StartGame();
        ExamineForcePile(scn);
        assertInZone(Zone.USED_PILE, danger);
    }

    @Test
    public void ScrambledTransmissionMakesYourInterruptThatExaminesYourForcePileLost() {
        var scn = GetScenario();
        var scrambled = scn.GetLSCard("scrambled");
        var barriers = scn.GetLSCard("barriers");

        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scrambled);
        scn.MoveCardsToLSHand(barriers);
        scn.LSActivateForceCheat(2);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayCard(barriers);
        scn.PassAllResponses();
        scn.LSDismissRevealedCards();
        scn.PassAllResponses();
        scn.LSChoose("Place it under Force Pile");
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, barriers);
    }

    /** Light Side plays Shocking Information while Dark Side holds Sense. */
    private void PlayShockingInformation(VirtualTableScenario scn) {
        var corridor = scn.GetLSCard("corridor");
        var shocking = scn.GetLSCard("shocking");
        var sense = scn.GetDSCard("sense");
        var vader = scn.GetDSCard("vader");
        var dsLocation = scn.GetDSStartingLocation();
        scn.MoveLocationToTable(corridor);
        scn.MoveCardsToDSHand(sense);
        scn.MoveCardsToLSHand(shocking);
        scn.MoveCardsToLocation(dsLocation, vader);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayCard(shocking);
        scn.LSChooseCard(corridor);
    }

    @Test
    public void ScrambledTransmissionShockingInformationIsImmuneToSense() {
        var scn = GetScenario();
        var scrambled = scn.GetLSCard("scrambled");
        var sense = scn.GetDSCard("sense");

        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scrambled);
        PlayShockingInformation(scn);
        assertFalse(scn.DSCardPlayAvailable(sense));
    }

    @Test
    public void ScrambledTransmissionShockingInformationMayBeSensedWithoutIt() {
        var scn = GetScenario();
        var sense = scn.GetDSCard("sense");

        scn.StartGame();
        PlayShockingInformation(scn);
        assertTrue(scn.DSCardPlayAvailable(sense));
    }

    @Test
    public void ScrambledTransmissionIsImmuneToAlter() {
        var scn = GetScenario();
        var scrambled = scn.GetLSCard("scrambled");
        var alter = scn.GetDSCard("alter");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        var dsLocation = scn.GetDSStartingLocation();
        scn.MoveCardsToLSSideOfTable(scrambled);
        scn.MoveCardsToDSHand(alter);
        scn.MoveCardsToLocation(dsLocation, vader);
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.DSCardPlayAvailable(alter));
    }
}
