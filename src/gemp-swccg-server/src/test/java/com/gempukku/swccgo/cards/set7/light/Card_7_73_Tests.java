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

public class Card_7_73_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("fleet", "7_73");
                    put("xwing", "1_146");
                    put("xwing2", "1_146");
                    put("red5", "2_71");
                    put("system", "1_127");
                    put("corvette", "1_140");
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
    public void RebelFleetStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("fleet").getBlueprint();

        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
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
    public void RebelFleetDeploysOnYourSideOfTable() {
        var scn = GetScenario();
        var fleet = scn.GetLSCard("fleet");

        scn.StartGame();
        scn.MoveCardsToLSHand(fleet);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(fleet);
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, fleet);
        assertEquals(scn.LS, fleet.getZoneOwner());
    }

    private void DSDrainsAtMarketplace(VirtualTableScenario scn) {
        var fleet = scn.GetLSCard("fleet");
        var warrior = scn.GetDSCard("warrior");
        scn.MoveCardsToLSSideOfTable(fleet);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), warrior);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSForceDrainAt(scn.GetDSStartingLocation());
    }

    @Test
    public void RebelFleetCancelsForceDrainByPlacingNonUniqueStarfighterHereFromHand() {
        var scn = GetScenario();
        //test1: only a non-unique starfighter may be placed
        //test2: the Force drain is canceled and the starfighter is here face up
        var fleet = scn.GetLSCard("fleet");
        var xwing = scn.GetLSCard("xwing");
        var xwing2 = scn.GetLSCard("xwing2");
        var red5 = scn.GetLSCard("red5");
        var corvette = scn.GetLSCard("corvette");

        scn.StartGame();
        scn.MoveCardsToLSHand(xwing, xwing2, red5, corvette);
        DSDrainsAtMarketplace(scn);
        PassResponsesUntil(scn, () -> scn.LSAnyDecisionsAvailable() && scn.LSCardActionAvailable(fleet));
        scn.LSUseCardAction(fleet, "Cancel Force drain");
        assertTrue(scn.LSHasCardChoicesAvailable(xwing, xwing2)); //test1
        assertFalse(scn.LSHasCardChoiceAvailable(red5));
        assertFalse(scn.LSHasCardChoiceAvailable(corvette));
        scn.LSChooseCard(xwing);
        scn.PassAllResponses();
        assertFalse(scn.IsActiveForceDrain()); //test2
        assertEquals(0, scn.GetLSLostPileCount());
        assertTrue(scn.IsStackedOn(fleet, xwing));
        assertEquals(Zone.STACKED, xwing.getZone());
    }

    @Test
    public void RebelFleetMayDeclineToCancelForceDrain() {
        var scn = GetScenario();
        var fleet = scn.GetLSCard("fleet");
        var xwing = scn.GetLSCard("xwing");

        scn.StartGame();
        scn.MoveCardsToLSHand(xwing);
        DSDrainsAtMarketplace(scn);
        PassResponsesUntil(scn, () -> scn.LSAnyDecisionsAvailable() && scn.LSCardActionAvailable(fleet));
        scn.PassAllResponses();
        scn.LSExpectDecision("Choose Force to lose");
        assertInHand(xwing);
    }

    @Test
    public void RebelFleetCannotCancelForceDrainWithoutNonUniqueStarfighterInHand() {
        var scn = GetScenario();
        var fleet = scn.GetLSCard("fleet");
        var red5 = scn.GetLSCard("red5");
        var corvette = scn.GetLSCard("corvette");

        scn.StartGame();
        scn.MoveCardsToLSHand(red5, corvette);
        DSDrainsAtMarketplace(scn);
        PassResponsesUntil(scn, () -> scn.LSDecisionAvailable("FORCE_DRAIN_INITIATED"));
        assertFalse(scn.LSCardActionAvailable(fleet));
    }

    @Test
    public void RebelFleetCancelsOnlyOneForceDrainPerTurn() {
        var scn = GetScenario();
        //test1: not a second one this turn
        var fleet = scn.GetLSCard("fleet");
        var xwing = scn.GetLSCard("xwing");
        var xwing2 = scn.GetLSCard("xwing2");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        scn.MoveCardsToLSHand(xwing, xwing2);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), vader);
        DSDrainsAtMarketplace(scn);
        PassResponsesUntil(scn, () -> scn.LSAnyDecisionsAvailable() && scn.LSCardActionAvailable(fleet));
        scn.LSUseCardAction(fleet, "Cancel Force drain");
        scn.LSChooseCard(xwing);
        scn.PassAllResponses();
        scn.LSPass();
        scn.DSForceDrainAt(scn.GetLSStartingLocation());
        PassResponsesUntil(scn, () -> scn.LSDecisionAvailable("FORCE_DRAIN_INITIATED"));
        assertFalse(scn.LSCardActionAvailable(fleet)); //test1
    }

    @Test
    public void RebelFleetLetsStarfighterDeployFromHereAsIfFromHand() {
        var scn = GetScenario();
        //test1: for its deploy cost, in your deploy phase
        var fleet = scn.GetLSCard("fleet");
        var xwing = scn.GetLSCard("xwing");
        var system = scn.GetLSCard("system");

        scn.StartGame();
        scn.MoveLocationToTable(system);
        scn.MoveCardsToLSSideOfTable(fleet);
        scn.StackCardsOn(fleet, xwing);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(xwing);
        scn.LSChooseCard(system);
        scn.PassAllResponses();
        assertAtLocation(system, xwing);
        assertEquals(force - 2, scn.GetLSForcePileCount()); //test1
    }

    private void OpponentAltersFleet(VirtualTableScenario scn) {
        var fleet = scn.GetLSCard("fleet");
        var xwing = scn.GetLSCard("xwing");
        var xwing2 = scn.GetLSCard("xwing2");
        var system = scn.GetLSCard("system");
        var alter = scn.GetDSCard("alter");
        var vader = scn.GetDSCard("vader");
        scn.MoveLocationToTable(system);
        scn.MoveCardsToLSSideOfTable(fleet);
        scn.StackCardsOn(fleet, xwing, xwing2);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), vader);
        scn.MoveCardsToDSHand(alter);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DrainLSForcePileTo(0);
        scn.PrepareDSDestiny(1);
        scn.DSPlayCard(alter);
        scn.DSChooseCard(fleet);
    }

    @Test
    public void RebelFleetLetsStarfightersHereDeployFreeWhenOpponentCancelsIt() {
        var scn = GetScenario();
        //test1: with no Force, during the opponent's turn
        var fleet = scn.GetLSCard("fleet");
        var xwing = scn.GetLSCard("xwing");
        var xwing2 = scn.GetLSCard("xwing2");
        var system = scn.GetLSCard("system");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        OpponentAltersFleet(scn);
        scn.DSChooseCard(vader);
        PassResponsesUntil(scn, () -> scn.LSAnyDecisionsAvailable() && scn.LSCardActionAvailable(fleet));
        scn.LSUseCardAction(fleet, "Deploy stacked starfighters for free");
        scn.PassAllResponses();
        scn.LSChooseCard(xwing);
        scn.PassAllResponses();
        scn.LSChooseCard(xwing2);
        scn.PassAllResponses();
        assertAtLocation(system, xwing, xwing2);
        assertInZone(Zone.LOST_PILE, fleet);
    }

    @Test
    public void RebelFleetLosesStarfightersHereWhenOpponentCancelsItAndYouDecline() {
        var scn = GetScenario();
        var fleet = scn.GetLSCard("fleet");
        var xwing = scn.GetLSCard("xwing");
        var xwing2 = scn.GetLSCard("xwing2");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        OpponentAltersFleet(scn);
        scn.DSChooseCard(vader);
        scn.PassAllResponses();
        scn.LSChooseCard(fleet);
        scn.PassAllResponses();
        scn.LSChooseCard(xwing);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, fleet, xwing, xwing2);
    }
}
