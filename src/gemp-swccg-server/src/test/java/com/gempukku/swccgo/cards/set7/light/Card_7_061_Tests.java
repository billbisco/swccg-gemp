package com.gempukku.swccgo.cards.set7.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.function.BooleanSupplier;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_7_061_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("entrenchment", "7_61");
                    put("trooper", "1_28");
                    put("trooper2", "1_28");
                    put("luke", "1_19");
                    put("elom", "6_12");
                }},
                new HashMap<>() {{
                    put("warrior", "1_194");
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
    public void EntrenchmentStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("entrenchment").getBlueprint();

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
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    /** Passes responses until the condition holds. */
    private void PassResponsesUntil(VirtualTableScenario scn, BooleanSupplier condition) {
        for (int i = 0; i < 40 && !condition.getAsBoolean(); i++) {
            assertTrue(scn.GetCurrentDecision().getText().contains("esponses"));
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        assertTrue(condition.getAsBoolean());
    }

    @Test
    public void EntrenchmentDeploysOnYourSideOfTable() {
        var scn = GetScenario();
        var entrenchment = scn.GetLSCard("entrenchment");

        scn.StartGame();
        scn.MoveCardsToLSHand(entrenchment);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(entrenchment);
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, entrenchment);
        assertEquals(scn.LS, entrenchment.getZoneOwner());
    }

    private void DSDrainsAtMarketplace(VirtualTableScenario scn) {
        var entrenchment = scn.GetLSCard("entrenchment");
        var warrior = scn.GetDSCard("warrior");
        scn.MoveCardsToLSSideOfTable(entrenchment);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), warrior);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSForceDrainAt(scn.GetDSStartingLocation());
    }

    @Test
    public void EntrenchmentCancelsForceDrainByPlacingNonUniqueRebelHereFromHand() {
        var scn = GetScenario();
        //test1: only a non-unique Rebel may be placed
        //test2: the Force drain is canceled and the Rebel is here face up
        var entrenchment = scn.GetLSCard("entrenchment");
        var trooper = scn.GetLSCard("trooper");
        var trooper2 = scn.GetLSCard("trooper2");
        var luke = scn.GetLSCard("luke");
        var elom = scn.GetLSCard("elom");

        scn.StartGame();
        scn.MoveCardsToLSHand(trooper, trooper2, luke, elom);
        DSDrainsAtMarketplace(scn);
        PassResponsesUntil(scn, () -> scn.LSAnyDecisionsAvailable() && scn.LSCardActionAvailable(entrenchment));
        scn.LSUseCardAction(entrenchment, "Cancel Force drain");
        assertTrue(scn.LSHasCardChoicesAvailable(trooper, trooper2)); //test1
        assertFalse(scn.LSHasCardChoiceAvailable(luke));
        assertFalse(scn.LSHasCardChoiceAvailable(elom));
        scn.LSChooseCard(trooper);
        scn.PassAllResponses();
        assertFalse(scn.IsActiveForceDrain()); //test2
        assertEquals(0, scn.GetLSLostPileCount());
        assertTrue(scn.IsStackedOn(entrenchment, trooper));
        assertEquals(Zone.STACKED, trooper.getZone());
    }

    @Test
    public void EntrenchmentMayDeclineToCancelForceDrain() {
        var scn = GetScenario();
        var entrenchment = scn.GetLSCard("entrenchment");
        var trooper = scn.GetLSCard("trooper");

        scn.StartGame();
        scn.MoveCardsToLSHand(trooper);
        DSDrainsAtMarketplace(scn);
        PassResponsesUntil(scn, () -> scn.LSAnyDecisionsAvailable() && scn.LSCardActionAvailable(entrenchment));
        scn.PassAllResponses();
        scn.LSExpectDecision("Choose Force to lose");
        assertInHand(trooper);
    }

    @Test
    public void EntrenchmentCannotCancelForceDrainWithoutNonUniqueRebelInHand() {
        var scn = GetScenario();
        var entrenchment = scn.GetLSCard("entrenchment");
        var luke = scn.GetLSCard("luke");
        var elom = scn.GetLSCard("elom");

        scn.StartGame();
        scn.MoveCardsToLSHand(luke, elom);
        DSDrainsAtMarketplace(scn);
        PassResponsesUntil(scn, () -> scn.LSDecisionAvailable("FORCE_DRAIN_INITIATED"));
        assertFalse(scn.LSCardActionAvailable(entrenchment));
    }

    @Test
    public void EntrenchmentCancelsOnlyOneForceDrainPerTurn() {
        var scn = GetScenario();
        //test1: not a second one this turn
        var entrenchment = scn.GetLSCard("entrenchment");
        var trooper = scn.GetLSCard("trooper");
        var trooper2 = scn.GetLSCard("trooper2");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        scn.MoveCardsToLSHand(trooper, trooper2);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), vader);
        DSDrainsAtMarketplace(scn);
        PassResponsesUntil(scn, () -> scn.LSAnyDecisionsAvailable() && scn.LSCardActionAvailable(entrenchment));
        scn.LSUseCardAction(entrenchment, "Cancel Force drain");
        scn.LSChooseCard(trooper);
        scn.PassAllResponses();
        scn.LSPass();
        scn.DSForceDrainAt(scn.GetLSStartingLocation());
        PassResponsesUntil(scn, () -> scn.LSDecisionAvailable("FORCE_DRAIN_INITIATED"));
        assertFalse(scn.LSCardActionAvailable(entrenchment)); //test1
    }

    @Test
    public void EntrenchmentLetsRebelDeployFromHereAsIfFromHand() {
        var scn = GetScenario();
        //test1: for its deploy cost, in your deploy phase
        var entrenchment = scn.GetLSCard("entrenchment");
        var trooper = scn.GetLSCard("trooper");

        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(entrenchment);
        scn.StackCardsOn(entrenchment, trooper);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(trooper);
        scn.LSChooseCard(scn.GetLSStartingLocation());
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSStartingLocation(), trooper);
        assertEquals(force - 1, scn.GetLSForcePileCount()); //test1
    }

    private void OpponentAltersFleet(VirtualTableScenario scn) {
        var entrenchment = scn.GetLSCard("entrenchment");
        var trooper = scn.GetLSCard("trooper");
        var trooper2 = scn.GetLSCard("trooper2");
        var alter = scn.GetDSCard("alter");
        var vader = scn.GetDSCard("vader");
        scn.MoveCardsToLSSideOfTable(entrenchment);
        scn.StackCardsOn(entrenchment, trooper, trooper2);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), vader);
        scn.MoveCardsToDSHand(alter);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DrainLSForcePileTo(0);
        scn.PrepareDSDestiny(1);
        scn.DSPlayCard(alter);
        scn.DSChooseCard(entrenchment);
    }

    @Test
    public void EntrenchmentLetsRebelsHereDeployFreeWhenOpponentCancelsIt() {
        var scn = GetScenario();
        //test1: with no Force, during the opponent's turn
        var entrenchment = scn.GetLSCard("entrenchment");
        var trooper = scn.GetLSCard("trooper");
        var trooper2 = scn.GetLSCard("trooper2");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        OpponentAltersFleet(scn);
        scn.DSChooseCard(vader);
        PassResponsesUntil(scn, () -> scn.LSAnyDecisionsAvailable() && scn.LSCardActionAvailable(entrenchment));
        scn.LSUseCardAction(entrenchment, "Deploy stacked Rebels for free");
        scn.PassAllResponses();
        scn.LSChooseCard(trooper);
        scn.LSChooseCard(scn.GetLSStartingLocation());
        scn.PassAllResponses();
        scn.LSChooseCard(trooper2);
        scn.LSChooseCard(scn.GetLSStartingLocation());
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSStartingLocation(), trooper, trooper2);
        assertInZone(Zone.LOST_PILE, entrenchment);
    }

    @Test
    public void EntrenchmentLosesRebelsHereWhenOpponentCancelsItAndYouDecline() {
        var scn = GetScenario();
        var entrenchment = scn.GetLSCard("entrenchment");
        var trooper = scn.GetLSCard("trooper");
        var trooper2 = scn.GetLSCard("trooper2");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        OpponentAltersFleet(scn);
        scn.DSChooseCard(vader);
        scn.PassAllResponses();
        scn.LSChooseCard(entrenchment);
        scn.PassAllResponses();
        scn.LSChooseCard(trooper);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, entrenchment, trooper, trooper2);
    }
}
