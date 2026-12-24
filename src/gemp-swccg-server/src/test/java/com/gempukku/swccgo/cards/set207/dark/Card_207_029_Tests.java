package com.gempukku.swccgo.cards.set207.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Card_207_029_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("lsorder", "9_1"); // Capital Support (Admiral's Order)
                    put("xwing", "1_146");
                }},
                new HashMap<>() {{
                    put("punishing", "207_29");
                    put("dengar", "4_100"); // Dengar (Corellian)
                    put("corellian", "9_99"); // Baron Soontir Fel (Corellian)
                    put("piett", "9_98"); // Admiral Piett (not a Corellian)
                    put("naboo", "12_169"); // Naboo
                    put("order", "9_92"); // Battle Deployment (Admiral's Order)
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void PunishingOneStatsAreCorrect() {
        /**
         * Title: Punishing One
         * Side: Dark
         * Type: Starship
         * Subtype: STARFIGHTER
         * Uniqueness: UNIQUE
         * Destiny: 3
         * Deploy: 2
         * Power: 2
         * Maneuver: 5
         * Hyperspeed: 3
         * Forfeit: 4
         * Icons: Starship, Dagobah, Independent, Nav Computer, Virtual Set 7
         * Persona: Punishing One
         * Set: Virtual Set 7
         * Lore: Old Corellian Engineering Corporation starfighter. Has outdated Class Three hyperdrive, but high sublight speed capability. Easy to maintain. Owned by Dengar.
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("punishing").getBlueprint();

        assertEquals("Punishing One", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(CardSubtype.STARFIGHTER, card.getCardSubtype());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(5, card.getManeuver(), scn.epsilon);
        assertEquals(3, card.getHyperspeed(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        assertEquals("Old Corellian Engineering Corporation starfighter. Has outdated Class Three hyperdrive, but high sublight speed capability. Easy to maintain. Owned by Dengar.", card.getLore());
        assertTrue(card.hasPersona(Persona.PUNISHING_ONE));
        assertEquals(ExpansionSet.SET_7, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.STARSHIP);
            add(Icon.DAGOBAH);
            add(Icon.INDEPENDENT);
            add(Icon.NAV_COMPUTER);
            add(Icon.VIRTUAL_SET_7);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    @Test
    public void PunishingOneMayAddOnePilot() {
        var scn = GetScenario();
        assertEquals(1, scn.GetDSCard("punishing").getBlueprint().getPilotCapacity());
        assertEquals(0, scn.GetDSCard("punishing").getBlueprint().getPassengerCapacity());
        scn.BlueprintModelTypeCheck(scn.GetDSCard("punishing").getBlueprint(), new ArrayList<>() {{
            add(ModelType.CORELLIAN_JM_5000);
        }});
    }

    private int CostAboard(String pilot) {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetDSCard("naboo"));
        scn.MoveCardsToLocation(scn.GetDSCard("naboo"), scn.GetDSCard("punishing"));
        scn.MoveCardsToDSHand(scn.GetDSCard(pilot));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSActivateForceCheat(6);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(scn.GetDSCard(pilot));
        scn.DSChooseCard(scn.GetDSCard("punishing"));
        scn.PassAllResponses();
        assertTrue(scn.IsAboardAsPilot(scn.GetDSCard("punishing"), scn.GetDSCard(pilot)));
        return force - scn.GetDSForcePileCount();
    }

    @Test
    public void PunishingOneCorelliansDeployMinusTwoAboard() {
        assertEquals(4 - 2, CostAboard("dengar"));
        assertEquals(4, CostAboard("piett"));
    }

    private VirtualTableScenario Deployed(String order) {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetDSCard("naboo"));
        if (order.equals("order")) scn.MoveCardsToSideOfTable(scn.GetDSCard("order"));
        else scn.MoveCardsToSideOfTable(scn.GetLSCard("lsorder"));
        scn.MoveCardsToDSHand(scn.GetDSCard("punishing"), scn.GetDSCard("dengar"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSActivateForceCheat(6);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(scn.GetDSCard("punishing"));
        scn.DSChooseCard(scn.GetDSCard("dengar"));
        ChooseWhenAsked(scn, VirtualTableScenario.DS, scn.GetDSCard("naboo"));
        PassUntil(scn, VirtualTableScenario.DS, scn.GetDSCard("punishing"), "Admiral's Order");
        return scn;
    }

    @Test
    public void PunishingOneWhenDeployedMayPlaceAnyAdmiralsOrderInOwnersUsedPile() {
        for (String order : new String[]{"order", "lsorder"}) {
            var scn = Deployed(order);
            var card = order.equals("order") ? scn.GetDSCard("order") : scn.GetLSCard("lsorder");
            scn.DSUseCardAction(scn.GetDSCard("punishing"));
            scn.DSChooseCard(card);
            scn.PassAllResponses();
            assertEquals(Zone.TOP_OF_USED_PILE, card.getZone());
        }
    }

    @Test
    public void PunishingOneWhenDeployedMayLeaveAdmiralsOrderOnTable() {
        var scn = Deployed("lsorder");
        scn.DSPass();
        scn.PassAllResponses();
        assertEquals(Zone.SIDE_OF_TABLE, scn.GetLSCard("lsorder").getZone());
    }

    private void PilotedBy(String pilot, int power, int immunity) {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetDSCard("naboo"));
        var punishing = scn.GetDSCard("punishing");
        scn.MoveCardsToLocation(scn.GetDSCard("naboo"), punishing);
        scn.BoardAsPilot(punishing, scn.GetDSCard(pilot));
        assertEquals(power, scn.GetPower(punishing));
        assertEquals(immunity, AttritionImmunity(scn, punishing), scn.epsilon);
    }

    @Test
    public void PunishingOneWithCorellianPilotingIsPowerPlusTwoAndImmuneToAttrition() {
        //test1: Dengar (adds 2 himself): immune to attrition < 5; test2: another Corellian (adds 3): < 3; test3: not a Corellian (adds 2): neither
        PilotedBy("dengar", 2 + 2 + 2, 5); //test1
        PilotedBy("corellian", 2 + 2 + 3, 3); //test2
        PilotedBy("piett", 2 + 2, 0); //test3
    }

    private float AttritionImmunity(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), card);
    }

    private void ChooseWhenAsked(VirtualTableScenario scn, String player, PhysicalCardImpl card) {
        for (int i = 0; i < 20 && !scn.HasCardChoiceAvailable(player, card); i++) Step(scn);
        scn.ChooseCards(player, card);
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
