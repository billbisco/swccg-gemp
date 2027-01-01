package com.gempukku.swccgo.cards.set6.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.function.BooleanSupplier;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_6_143_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("trooper", "1_28");
                    put("alter", "1_71");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("den", "6_143");
                    put("ugnaught", "5_105");
                    put("ugnaught2", "5_105");
                    put("dengar", "4_100");
                    put("stormtrooper", "1_194");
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
    public void DenOfThievesStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("den").getBlueprint();

        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.JABBAS_PALACE, card.getExpansionSet());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.JABBAS_PALACE);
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
    public void DenOfThievesDeploysOnYourSideOfTable() {
        var scn = GetScenario();
        var den = scn.GetDSCard("den");

        scn.StartGame();
        scn.MoveCardsToDSHand(den);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(den);
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, den);
        assertEquals(scn.DS, den.getZoneOwner());
    }

    private void LSDrainsAtTheirLocation(VirtualTableScenario scn) {
        var den = scn.GetDSCard("den");
        var trooper = scn.GetLSCard("trooper");
        scn.MoveCardsToDSSideOfTable(den);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), trooper);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(scn.GetLSStartingLocation());
    }

    @Test
    public void DenOfThievesCancelsForceDrainByPlacingNonUniqueAlienHereFromHand() {
        var scn = GetScenario();
        //test1: only a non-unique alien may be placed
        //test2: the Force drain is canceled and the alien is here face up
        var den = scn.GetDSCard("den");
        var ugnaught = scn.GetDSCard("ugnaught");
        var ugnaught2 = scn.GetDSCard("ugnaught2");
        var dengar = scn.GetDSCard("dengar");
        var stormtrooper = scn.GetDSCard("stormtrooper");

        scn.StartGame();
        scn.MoveCardsToDSHand(ugnaught, ugnaught2, dengar, stormtrooper);
        LSDrainsAtTheirLocation(scn);
        PassResponsesUntil(scn, () -> scn.DSAnyDecisionsAvailable() && scn.DSCardActionAvailable(den));
        scn.DSUseCardAction(den, "Cancel Force drain");
        assertTrue(scn.DSHasCardChoicesAvailable(ugnaught, ugnaught2)); //test1
        assertFalse(scn.DSHasCardChoiceAvailable(dengar));
        assertFalse(scn.DSHasCardChoiceAvailable(stormtrooper));
        scn.DSChooseCard(ugnaught);
        scn.PassAllResponses();
        assertFalse(scn.IsActiveForceDrain()); //test2
        assertEquals(0, scn.GetDSLostPileCount());
        assertTrue(scn.IsStackedOn(den, ugnaught));
        assertEquals(Zone.STACKED, ugnaught.getZone());
    }

    @Test
    public void DenOfThievesMayDeclineToCancelForceDrain() {
        var scn = GetScenario();
        var den = scn.GetDSCard("den");
        var ugnaught = scn.GetDSCard("ugnaught");

        scn.StartGame();
        scn.MoveCardsToDSHand(ugnaught);
        LSDrainsAtTheirLocation(scn);
        PassResponsesUntil(scn, () -> scn.DSAnyDecisionsAvailable() && scn.DSCardActionAvailable(den));
        scn.PassAllResponses();
        scn.DSExpectDecision("Choose Force to lose");
        assertInHand(ugnaught);
    }

    @Test
    public void DenOfThievesCannotCancelForceDrainWithoutNonUniqueAlienInHand() {
        var scn = GetScenario();
        var den = scn.GetDSCard("den");
        var dengar = scn.GetDSCard("dengar");
        var stormtrooper = scn.GetDSCard("stormtrooper");

        scn.StartGame();
        scn.MoveCardsToDSHand(dengar, stormtrooper);
        LSDrainsAtTheirLocation(scn);
        PassResponsesUntil(scn, () -> scn.DSDecisionAvailable("FORCE_DRAIN_INITIATED"));
        assertFalse(scn.DSCardActionAvailable(den));
    }

    @Test
    public void DenOfThievesCancelsOnlyOneForceDrainPerTurn() {
        var scn = GetScenario();
        //test1: not a second one this turn
        var den = scn.GetDSCard("den");
        var ugnaught = scn.GetDSCard("ugnaught");
        var ugnaught2 = scn.GetDSCard("ugnaught2");
        var luke = scn.GetLSCard("luke");

        scn.StartGame();
        scn.MoveCardsToDSHand(ugnaught, ugnaught2);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), luke);
        LSDrainsAtTheirLocation(scn);
        PassResponsesUntil(scn, () -> scn.DSAnyDecisionsAvailable() && scn.DSCardActionAvailable(den));
        scn.DSUseCardAction(den, "Cancel Force drain");
        scn.DSChooseCard(ugnaught);
        scn.PassAllResponses();
        scn.DSPass();
        scn.LSForceDrainAt(scn.GetDSStartingLocation());
        PassResponsesUntil(scn, () -> scn.DSDecisionAvailable("FORCE_DRAIN_INITIATED"));
        assertFalse(scn.DSCardActionAvailable(den)); //test1
    }

    @Test
    public void DenOfThievesLetsAlienDeployFromHereAsIfFromHand() {
        var scn = GetScenario();
        //test1: for its deploy cost, in your deploy phase
        var den = scn.GetDSCard("den");
        var ugnaught = scn.GetDSCard("ugnaught");

        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(den);
        scn.StackCardsOn(den, ugnaught);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(ugnaught);
        scn.DSChooseCard(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSStartingLocation(), ugnaught);
        assertEquals(force - 2, scn.GetDSForcePileCount()); //test1
    }

    private void OpponentAltersFleet(VirtualTableScenario scn) {
        var den = scn.GetDSCard("den");
        var ugnaught = scn.GetDSCard("ugnaught");
        var ugnaught2 = scn.GetDSCard("ugnaught2");
        var alter = scn.GetLSCard("alter");
        var luke = scn.GetLSCard("luke");
        scn.MoveCardsToDSSideOfTable(den);
        scn.StackCardsOn(den, ugnaught, ugnaught2);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), luke);
        scn.MoveCardsToLSHand(alter);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.DrainDSForcePileTo(0);
        scn.PrepareLSDestiny(1);
        scn.LSPlayCard(alter);
        scn.LSChooseCard(den);
    }

    @Test
    public void DenOfThievesLetsAliensHereDeployFreeWhenOpponentCancelsIt() {
        var scn = GetScenario();
        //test1: with no Force, during the opponent's turn
        var den = scn.GetDSCard("den");
        var ugnaught = scn.GetDSCard("ugnaught");
        var ugnaught2 = scn.GetDSCard("ugnaught2");
        var luke = scn.GetLSCard("luke");

        scn.StartGame();
        OpponentAltersFleet(scn);
        scn.LSChooseCard(luke);
        PassResponsesUntil(scn, () -> scn.DSAnyDecisionsAvailable() && scn.DSCardActionAvailable(den));
        scn.DSUseCardAction(den, "Deploy stacked aliens for free");
        scn.PassAllResponses();
        scn.DSChooseCard(ugnaught);
        scn.DSChooseCard(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        scn.DSChooseCard(ugnaught2);
        scn.DSChooseCard(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSStartingLocation(), ugnaught, ugnaught2);
        assertInZone(Zone.LOST_PILE, den);
    }

    @Test
    public void DenOfThievesLosesAliensHereWhenOpponentCancelsItAndYouDecline() {
        var scn = GetScenario();
        var den = scn.GetDSCard("den");
        var ugnaught = scn.GetDSCard("ugnaught");
        var ugnaught2 = scn.GetDSCard("ugnaught2");
        var luke = scn.GetLSCard("luke");

        scn.StartGame();
        OpponentAltersFleet(scn);
        scn.LSChooseCard(luke);
        scn.PassAllResponses();
        scn.DSChooseCard(den);
        scn.PassAllResponses();
        scn.DSChooseCard(ugnaught);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, den, ugnaught, ugnaught2);
    }
}
