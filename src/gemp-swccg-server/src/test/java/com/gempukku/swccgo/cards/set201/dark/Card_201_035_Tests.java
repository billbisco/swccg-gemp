package com.gempukku.swccgo.cards.set201.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_201_035_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("savrip", "1_55"); // Mantellian Savrip
                    put("assault", "1_113"); // Surprise Assault
                    put("wheresHan", "211_50"); // Where's Han? (takes a just lost gambler into hand)
                    put("han", "1_11");
                    put("sense", "1_109");
                    put("obiwan", "1_21");
                }},
                new HashMap<>() {{
                    put("feet", "201_35");
                    put("feet2", "201_35");
                    put("knowledge", "200_110"); // Knowledge And Defense (Starting Effect)
                    put("order", "13_54"); // Battle Order (Defensive Shield)
                    put("trooper", "1_194");
                    put("vader", "1_168");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void ColdFeetStatsAreCorrect() {
        /**
         * Title: Cold Feet
         * Side: Dark
         * Type: Interrupt
         * Subtype: USED
         * Uniqueness: UNRESTRICTED
         * Destiny: 5
         * Icons: Interrupt, Hoth, Virtual Set 1
         * Set: Virtual Set 1
         * Lore: Wampas pack snow around the appendages of captured prey, making use of Hoth's cold environment to immobilize them.
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("feet").getBlueprint();

        assertEquals("Cold Feet", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals("Wampas pack snow around the appendages of captured prey, making use of Hoth's cold environment to immobilize them.", card.getLore());
        assertEquals(ExpansionSet.SET_1, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.HOTH);
            add(Icon.VIRTUAL_SET_1);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    @Test
    public void ColdFeetPlaysDefensiveShieldFromUnderStartingEffect() {
        //test1: the shield is on table; test2: Used Interrupt; test3: Sense may not cancel it
        var scn = Start();
        scn.MoveCardsToSideOfTable(scn.GetDSCard("knowledge"));
        scn.StackCardsFaceDownOn(scn.GetDSCard("knowledge"), scn.GetDSCard("order"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("obiwan"));
        scn.MoveCardsToHand(scn.GetDSCard("feet"), scn.GetLSCard("sense"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPlayCard(scn.GetDSCard("feet"), "Play a Defensive Shield");
        scn.DSChooseCard(scn.GetDSCard("order"));
        for (int i = 0; i < 10 && !scn.AwaitingLSControlPhaseActions(); i++) {
            assertFalse(Offered(scn, VirtualTableScenario.LS, scn.GetLSCard("sense"), "")); //test3
            Step(scn);
        }
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetDSCard("order")); //test1
        assertEquals(Zone.TOP_OF_USED_PILE, scn.GetDSCard("feet").getZone()); //test2
    }

    @Test
    public void ColdFeetNeedsDefensiveShieldUnderYourStartingEffect() {
        var scn = Start();
        scn.MoveCardsToSideOfTable(scn.GetDSCard("knowledge"));
        scn.MoveCardsToDSHand(scn.GetDSCard("feet"));
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("feet")));
    }

    @Test
    public void ColdFeetCancelsMantellianSavripOnTable() {
        var scn = Start();
        scn.MoveCardsToSideOfTable(scn.GetLSCard("savrip"));
        scn.MoveCardsToDSHand(scn.GetDSCard("feet"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPlayCard(scn.GetDSCard("feet"));
        scn.DSChooseCard(scn.GetLSCard("savrip"));
        scn.PassAllResponses();
        assertEquals(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("savrip").getZone());
    }

    @Test
    public void ColdFeetCancelsMantellianSavripBeingDeployed() {
        var scn = Start();
        scn.MoveCardsToHand(scn.GetDSCard("feet"), scn.GetLSCard("savrip"));
        scn.SkipToLSTurn();
        scn.LSActivateForceCheat(3);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.LSDeployCard(scn.GetLSCard("savrip"));
        PassUntil(scn, VirtualTableScenario.DS, scn.GetDSCard("feet"), "Cancel");
        scn.DSPlayCard(scn.GetDSCard("feet"));
        scn.PassAllResponses();
        assertEquals(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("savrip").getZone());
    }

    @Test
    public void ColdFeetCancelsSurpriseAssault() {
        var scn = Start();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetDSCard("trooper"));
        scn.MoveCardsToHand(scn.GetDSCard("feet"), scn.GetLSCard("assault"));
        scn.LSActivateForceCheat(3);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSForceDrainAt(site);
        PassUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("assault"), "");
        scn.LSPlayCard(scn.GetLSCard("assault"));
        PassUntil(scn, VirtualTableScenario.DS, scn.GetDSCard("feet"), "Cancel");
        scn.DSPlayCard(scn.GetDSCard("feet"));
        scn.PassAllResponses();
        assertEquals(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("assault").getZone());
        assertTrue(scn.IsActiveForceDrain());
        assertAtLocation(site, scn.GetDSCard("trooper"));
    }

    private VirtualTableScenario HanForfeitedAndTakenBack() {
        var scn = Start();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard("han"), scn.GetDSCard("vader"));
        scn.MoveCardsToHand(scn.GetDSCard("feet"), scn.GetLSCard("wheresHan"));
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        for (int i = 0; i < 40 && !scn.AwaitingLSBattleDamagePayment(); i++) Step(scn);
        scn.LSChooseCard(scn.GetLSCard("han"));
        PassUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("wheresHan"), "Take Han");
        scn.LSPlayCard(scn.GetLSCard("wheresHan"), "Take Han");
        return scn;
    }

    @Test
    public void ColdFeetCancelsAttemptToRemoveJustLostCharacterFromOpponentsLostPile() {
        var scn = HanForfeitedAndTakenBack();
        PassUntil(scn, VirtualTableScenario.DS, scn.GetDSCard("feet"), "Cancel attempt");
        scn.DSPlayCard(scn.GetDSCard("feet"), "Cancel attempt");
        scn.PassAllResponses();
        assertEquals(Zone.LOST_PILE, scn.GetLSCard("han").getZone());
    }

    @Test
    public void ColdFeetDeclinedLetsOpponentTakeJustLostCharacter() {
        var scn = HanForfeitedAndTakenBack();
        for (int i = 0; i < 20 && scn.GetLSCard("han").getZone() != Zone.HAND; i++) Step(scn);
        assertInHand(scn.GetLSCard("han"));
    }

    private void Step(VirtualTableScenario scn) {
        String decider = scn.GetDecidingPlayer();
        String prompt = scn.GetAwaitingDecision(decider).getText();
        boolean dark = decider.equals(VirtualTableScenario.DS);
        if (prompt.contains("battle destiny?")) scn.PlayerChooseYes(decider);
        else if (prompt.startsWith("Choose Activate action") && dark) scn.DSActivateMaxForceAndPass();
        else if (prompt.startsWith("Choose Activate action")) scn.LSActivateMaxForceAndPass();
        else if (prompt.contains("Required responses")) scn.PlayerDecided(decider, "0");
        else if (prompt.startsWith("Choose Force to lose or a card from battle") && dark) scn.DSPayBattleDamageFromReserveDeck();
        else if (prompt.startsWith("Choose Force to lose or a card from battle")) scn.LSPayBattleDamageFromReserveDeck();
        else if (prompt.startsWith("Choose Force to lose") && dark) scn.DSPayForceLossFromReserveDeck();
        else if (prompt.startsWith("Choose Force to lose")) scn.LSPayForceLossFromReserveDeck();
        else if (prompt.startsWith("Choose a card from battle to forfeit") && !prompt.contains("if desired"))
            scn.PlayerDecided(decider, scn.GetADParamAsList(decider, "cardId").getFirst());
        else if (prompt.startsWith("Choose card to put on Lost Pile")) scn.PlayerDecided(decider, scn.GetADParamAsList(decider, "cardId").getFirst());
        else if (scn.GetAwaitingDecisionParams(decider).containsKey("results")) scn.PlayerDecided(decider, "0");
        else scn.PlayerPass(decider);
    }

    private boolean Offered(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        var decision = scn.GetAwaitingDecision(player);
        return decision != null && decision.getDecisionParameters().containsKey("actionId") && scn.ActionAvailable(player, card, text);
    }

    private void PassUntil(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        for (int i = 0; i < 40 && !Offered(scn, player, card, text); i++) {
            Step(scn);
        }
        assertTrue(Offered(scn, player, card, text));
    }
}
