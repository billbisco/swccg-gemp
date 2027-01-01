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

public class Card_7_143_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("gold6", "7_143");
                    put("okand", "7_21");
                    put("salm", "9_9");
                    put("trooper", "1_28");
                    put("kashyyyk", "2_64");
                    put("system", "1_127");
                    put("cannon", "2_81");
                }},
                new HashMap<>() {{
                    put("tie", "1_304");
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
    public void Gold6StatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("gold6").getBlueprint();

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
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SPECIAL_EDITION);
            add(Icon.STARSHIP);
            add(Icon.NAV_COMPUTER);
            add(Icon.SCOMP_LINK);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.GOLD_SQUADRON);
        }});
        scn.BlueprintModelTypeCheck(card, new ArrayList<>() {{
            add(ModelType.Y_WING);
        }});
    }

    /** Passes responses until the condition holds. */
    private void PassResponsesUntil(VirtualTableScenario scn, BooleanSupplier condition) {
        for (int i = 0; i < 40 && !condition.getAsBoolean(); i++) {
            assertTrue(scn.GetCurrentDecision().getText().contains("esponses"));
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        assertTrue(condition.getAsBoolean());
    }

    /** Deploys Gold 6 with Hol Okand aboard. */
    private void DeployTo(VirtualTableScenario scn, PhysicalCardImpl to) {
        var gold6 = scn.GetLSCard("gold6");
        var okand = scn.GetLSCard("okand");
        var kashyyyk = scn.GetLSCard("kashyyyk");
        var system = scn.GetLSCard("system");
        scn.MoveLocationToTable(kashyyyk);
        scn.MoveLocationToTable(system);
        scn.MoveCardsToLSHand(gold6, okand);
        scn.MoveCardsToTopOfOwnLostPile(scn.GetLSFiller(1), scn.GetLSFiller(2));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(5);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.LSDeployCard(gold6);
        scn.LSChooseCard(okand);
        scn.LSChooseCard(to);
    }

    @Test
    public void Gold6MayRetrieveOneForceIfDeployedToKashyyyk() {
        var scn = GetScenario();
        var gold6 = scn.GetLSCard("gold6");
        var kashyyyk = scn.GetLSCard("kashyyyk");

        scn.StartGame();
        DeployTo(scn, kashyyyk);
        PassResponsesUntil(scn, () -> scn.LSAnyDecisionsAvailable() && scn.LSCardActionAvailable(gold6, "Retrieve"));
        scn.LSUseCardAction(gold6, "Retrieve 1 Force");
        scn.PassAllResponses();
        assertAtLocation(kashyyyk, gold6);
        assertEquals(1, scn.GetLSLostPileCount());
    }

    @Test
    public void Gold6MayDeclineToRetrieveForce() {
        var scn = GetScenario();
        var gold6 = scn.GetLSCard("gold6");
        var kashyyyk = scn.GetLSCard("kashyyyk");

        scn.StartGame();
        DeployTo(scn, kashyyyk);
        PassResponsesUntil(scn, () -> scn.LSAnyDecisionsAvailable() && scn.LSCardActionAvailable(gold6, "Retrieve"));
        scn.PassAllResponses();
        assertAtLocation(kashyyyk, gold6);
        assertEquals(2, scn.GetLSLostPileCount());
    }

    @Test
    public void Gold6DoesNotRetrieveForceIfDeployedElsewhere() {
        var scn = GetScenario();
        var gold6 = scn.GetLSCard("gold6");
        var system = scn.GetLSCard("system");

        scn.StartGame();
        DeployTo(scn, system);
        while (!scn.AwaitingDSDeployPhaseActions()) {
            assertFalse(scn.LSAnyDecisionsAvailable() && scn.LSCardActionAvailable(gold6, "Retrieve"));
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        assertAtLocation(system, gold6);
        assertEquals(2, scn.GetLSLostPileCount());
    }

    @Test
    public void Gold6CarriesTwoPilotsOrPassengers() {
        var scn = GetScenario();
        var gold6 = scn.GetLSCard("gold6");
        var okand = scn.GetLSCard("okand");
        var salm = scn.GetLSCard("salm");
        var trooper = scn.GetLSCard("trooper");
        var system = scn.GetLSCard("system");

        scn.StartGame();
        scn.MoveLocationToTable(system);
        scn.MoveCardsToLocation(system, gold6);
        scn.BoardAsPilot(gold6, salm);
        scn.MoveCardsToLSHand(trooper, okand);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.EnsureLSForcePile(4);
        scn.LSDeployCard(trooper);
        assertTrue(scn.LSHasCardChoiceAvailable(gold6));
        scn.LSChooseCard(gold6);
        scn.PassAllResponses();
        assertTrue(scn.IsAboardAsPassenger(gold6, trooper));
        scn.DSPass();
        scn.LSDeployCard(okand);
        assertFalse(scn.LSHasCardChoiceAvailable(gold6));
    }

    @Test
    public void Gold6SW4IonCannonDeploysAndFiresFreeAboard() {
        var scn = GetScenario();
        //test1: with no Force at all; 4 exceeds the TIE Fighter's maneuver of 3
        var gold6 = scn.GetLSCard("gold6");
        var salm = scn.GetLSCard("salm");
        var system = scn.GetLSCard("system");
        var cannon = scn.GetLSCard("cannon");
        var tie = scn.GetDSCard("tie");

        scn.StartGame();
        scn.MoveLocationToTable(system);
        scn.MoveCardsToLocation(system, gold6, tie);
        scn.BoardAsPilot(gold6, salm);
        scn.MoveCardsToLSHand(cannon);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(cannon);
        scn.LSChooseCard(gold6);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(gold6, cannon));
        assertEquals(force, scn.GetLSForcePileCount());
        scn.LSStartBattleAndSkipToWeaponsSegment(system);
        scn.DrainLSForcePileTo(0);
        scn.PrepareLSDestiny(4);
        scn.LSUseCardAction(cannon, "Fire");
        scn.LSChooseCard(tie);
        scn.PassWeaponFireWithDestinyDraw();
        assertTrue(scn.IsIonized(tie)); //test1
    }

    @Test
    public void Gold6ImmuneToAttritionLessThanFourWhenMatchingPilotAboard() {
        var scn = GetScenario();
        //test1: Colonel Salm is no matching pilot
        //test2: Hol Okand is, even as a passenger
        var gold6 = scn.GetLSCard("gold6");
        var okand = scn.GetLSCard("okand");
        var salm = scn.GetLSCard("salm");
        var system = scn.GetLSCard("system");

        scn.StartGame();
        scn.MoveLocationToTable(system);
        scn.MoveCardsToLocation(system, gold6);
        scn.BoardAsPilot(gold6, salm);
        var query = scn.game().getModifiersQuerying();
        assertEquals(0, query.getImmunityToAttritionLessThan(scn.gameState(), gold6), scn.epsilon); //test1
        scn.BoardAsPassenger(gold6, okand);
        assertEquals(4, query.getImmunityToAttritionLessThan(scn.gameState(), gold6), scn.epsilon); //test2
    }
}
