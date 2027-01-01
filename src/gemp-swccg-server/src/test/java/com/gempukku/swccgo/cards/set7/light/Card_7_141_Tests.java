package com.gempukku.swccgo.cards.set7.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.function.BooleanSupplier;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_7_141_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("gold3", "7_141");
                    put("gold4", "7_142");
                    put("ryle", "7_40");
                    put("biggs", "1_3");
                    put("luke", "1_19");
                    put("torpedoes", "1_158");
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("tie", "1_304");
                }},
                20, 20,
                StartingSetup.DefaultLSSpaceSystem,
                StartingSetup.DefaultDSSpaceSystem,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void Gold3StatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("gold3").getBlueprint();

        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(1, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(3, card.getManeuver(), scn.epsilon);
        assertEquals(4, card.getHyperspeed(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.STARFIGHTER, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintModelTypeCheck(card, new ArrayList<>() {{
            add(ModelType.Y_WING);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SPECIAL_EDITION);
            add(Icon.STARSHIP);
            add(Icon.NAV_COMPUTER);
            add(Icon.SCOMP_LINK);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.GOLD_SQUADRON);
        }});
    }

    /** Light Side deploys Gold 3 with Ryle Torsyn to the system; a trooper is in its Lost Pile. */
    private void LSDeploysGold3To(VirtualTableScenario scn, PhysicalCardImpl system) {
        var gold3 = scn.GetLSCard("gold3");
        var ryle = scn.GetLSCard("ryle");
        var trooper = scn.GetLSCard("trooper");
        scn.MoveCardsToLSHand(gold3, ryle);
        scn.MoveCardsToTopOfLSLostPile(trooper);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(5);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.LSDeployCard(gold3);
        scn.LSChooseCard(ryle);
        scn.LSChooseCard(system);
    }

    @Test
    public void Gold3MayRetrieveOneForceIfDeployedToDantooine() {
        var scn = GetScenario();
        var gold3 = scn.GetLSCard("gold3");
        var trooper = scn.GetLSCard("trooper");
        scn.StartGame();
        LSDeploysGold3To(scn, scn.GetDSStartingLocation());
        PassResponsesUntil(scn, () -> scn.LSAnyDecisionsAvailable() && scn.LSCardActionAvailable(gold3, "Retrieve 1 Force"));
        scn.LSUseCardAction(gold3, "Retrieve 1 Force");
        scn.PassAllResponses();
        assertEquals(0, scn.GetLSLostPileCount());
        assertInZone(Zone.USED_PILE, trooper);
    }

    @Test
    public void Gold3MayDeclineToRetrieveForce() {
        var scn = GetScenario();
        var gold3 = scn.GetLSCard("gold3");
        var trooper = scn.GetLSCard("trooper");
        scn.StartGame();
        LSDeploysGold3To(scn, scn.GetDSStartingLocation());
        PassResponsesUntil(scn, () -> scn.LSAnyDecisionsAvailable() && scn.LSCardActionAvailable(gold3, "Retrieve 1 Force"));
        scn.LSPass();
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, trooper);
    }

    @Test
    public void Gold3RetrievesNoForceIfDeployedToAnotherSystem() {
        var scn = GetScenario();
        var gold3 = scn.GetLSCard("gold3");
        scn.StartGame();
        LSDeploysGold3To(scn, scn.GetLSStartingLocation());
        PassResponsesUntil(scn, () -> {
            assertFalse(scn.LSDecisionAvailable("responses") && scn.LSCardActionAvailable(gold3));
            return scn.DSDecisionAvailable("Choose Deploy action");
        });
        assertAtLocation(scn.GetLSStartingLocation(), gold3);
    }

    @Test
    public void Gold3HoldsTwoPilotsOrPassengers() {
        var scn = GetScenario();
        var gold3 = scn.GetLSCard("gold3");
        var ryle = scn.GetLSCard("ryle");
        var biggs = scn.GetLSCard("biggs");
        var luke = scn.GetLSCard("luke");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), gold3);
        scn.BoardAsPilot(gold3, ryle);
        scn.MoveCardsToLSHand(biggs, luke);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(6);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.LSDeployCard(biggs);
        scn.LSChooseCard(gold3);
        scn.LSChoose("Passenger");
        scn.PassAllResponses();
        assertTrue(scn.IsAboardAsPassenger(gold3, biggs));
        scn.DSPass();
        assertFalse(scn.LSDeployAvailable(luke));
    }

    @Test
    public void Gold3LetsProtonTorpedoesDeployFreeAboard() {
        var scn = GetScenario();
        //test1: without Force they may deploy on Gold 3, not on Gold 4
        var gold3 = scn.GetLSCard("gold3");
        var gold4 = scn.GetLSCard("gold4");
        var ryle = scn.GetLSCard("ryle");
        var biggs = scn.GetLSCard("biggs");
        var torpedoes = scn.GetLSCard("torpedoes");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), gold3, gold4);
        scn.BoardAsPilot(gold3, ryle);
        scn.BoardAsPilot(gold4, biggs);
        scn.MoveCardsToLSHand(torpedoes);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.DrainLSForcePileTo(0);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.LSDeployCard(torpedoes);
        assertTrue(scn.LSHasCardChoiceNotAvailable(gold4)); //test1
        scn.LSChooseCard(gold3);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(gold3, torpedoes));
    }

    /** The Y-wing, piloted by Ryle Torsyn and with Proton Torpedoes, battles a TIE after spending the last Force. */
    private void LSBattlesWithoutForce(VirtualTableScenario scn, PhysicalCardImpl ywing) {
        var ryle = scn.GetLSCard("ryle");
        var torpedoes = scn.GetLSCard("torpedoes");
        var tie = scn.GetDSCard("tie");
        var system = scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(system, ywing, tie);
        scn.BoardAsPilot(ywing, ryle);
        scn.AttachCardsTo(ywing, torpedoes);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.EnsureLSForcePile(1);
        scn.DrainLSForcePileTo(1);
        scn.SkipToPhase(Phase.BATTLE);
        scn.LSInitiateBattle(system);
        scn.PassAllResponses();
        assertEquals(0, scn.GetLSForcePileCount());
    }

    @Test
    public void Gold3FiresProtonTorpedoesForFree() {
        var scn = GetScenario();
        var gold3 = scn.GetLSCard("gold3");
        var torpedoes = scn.GetLSCard("torpedoes");
        var tie = scn.GetDSCard("tie");
        scn.StartGame();
        LSBattlesWithoutForce(scn, gold3);
        scn.PrepareLSDestiny(6);
        scn.LSUseCardAction(torpedoes);
        scn.LSChooseCard(tie);
        scn.PassAllResponses();
        assertTrue(tie.isHit());
    }

    @Test
    public void Gold3IsWhatMakesProtonTorpedoesFireForFree() {
        var scn = GetScenario();
        var gold4 = scn.GetLSCard("gold4");
        var torpedoes = scn.GetLSCard("torpedoes");
        scn.StartGame();
        LSBattlesWithoutForce(scn, gold4);
        assertFalse(scn.LSCardActionAvailable(torpedoes));
    }

    @Test
    public void Gold3IsImmuneToAttritionLessThanFourWhenMatchingPilotAboard() {
        var scn = GetScenario();
        //test1: with Ryle Torsyn, its pilot
        //test2: not with Biggs
        var gold3 = scn.GetLSCard("gold3");
        var ryle = scn.GetLSCard("ryle");
        var biggs = scn.GetLSCard("biggs");
        scn.StartGame();
        var query = scn.game().getModifiersQuerying();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), gold3);
        scn.BoardAsPilot(gold3, ryle);
        assertEquals(4, query.getImmunityToAttritionLessThan(scn.gameState(), gold3), scn.epsilon); //test1
        scn.MoveCardsToLSHand(ryle);
        scn.BoardAsPilot(gold3, biggs);
        assertEquals(0, query.getImmunityToAttritionLessThan(scn.gameState(), gold3), scn.epsilon); //test2
    }

    /** Passes responses until the condition holds. */
    private void PassResponsesUntil(VirtualTableScenario scn, BooleanSupplier condition) {
        for (int i = 0; i < 40 && !condition.getAsBoolean(); i++) {
            assertTrue(scn.GetCurrentDecision().getText().contains("esponses"));
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        assertTrue(condition.getAsBoolean());
    }
}
