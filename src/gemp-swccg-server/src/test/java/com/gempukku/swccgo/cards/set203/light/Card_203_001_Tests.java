package com.gempukku.swccgo.cards.set203.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Card_203_001_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("ackbar", "203_1");
                    put("home", "9_74"); // Home One (Star Cruiser)
                    put("frigate", "9_80"); // Nebulon-B Frigate
                    put("xwing", "1_146");
                    put("falcon", "1_143");
                    put("tibrin", "6_87");
                }},
                new HashMap<>() {{
                    put("tie", "1_304");
                    put("destroyer", "1_302");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void AdmiralAckbarStatsAreCorrect() {
        /**
         * Title: Admiral Ackbar
         * Side: Light
         * Type: Rebel
         * Uniqueness: UNIQUE
         * Destiny: 1
         * Deploy: 4
         * Power: 3
         * Ability: 3
         * Forfeit: 7
         * Icons: Rebel, Pilot, Death Star Ii, Virtual Set 3
         * Keywords: Admiral, Leader
         * Species: Mon Calamari
         * Persona: Ackbar
         * Set: Virtual Set 3
         * Lore: Mon Calamari leader of Rebel fleet. Master military strategist. Early prisoner of Grand Moff Tarkin. Convinced his people to join the Alliance.
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("ackbar").getBlueprint();

        assertEquals("Admiral Ackbar", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(3, card.getAbility(), scn.epsilon);
        assertEquals(7, card.getForfeit(), scn.epsilon);
        assertEquals("Mon Calamari leader of Rebel fleet. Master military strategist. Early prisoner of Grand Moff Tarkin. Convinced his people to join the Alliance.", card.getLore());
        assertEquals(Species.MON_CALAMARI, card.getSpecies());
        assertTrue(card.hasPersona(Persona.ACKBAR));
        assertEquals(ExpansionSet.SET_3, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REBEL);
            add(Icon.PILOT);
            add(Icon.DEATH_STAR_II);
            add(Icon.VIRTUAL_SET_3);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.ADMIRAL);
            add(Keyword.LEADER);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    private VirtualTableScenario Piloting(String ship) {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("tibrin"));
        scn.MoveCardsToLocation(scn.GetLSCard("tibrin"), scn.GetLSCard(ship));
        scn.BoardAsPilot(scn.GetLSCard(ship), scn.GetLSCard("ackbar"));
        return scn;
    }

    @Test
    public void AdmiralAckbarAddsThreeToPowerOfCapitalStarshipOnly() {
        var scn = Piloting("frigate");
        assertEquals(4 + 3, scn.GetPower(scn.GetLSCard("frigate")));
        scn = Piloting("falcon");
        assertEquals(3, scn.GetPower(scn.GetLSCard("falcon")));
    }

    private int CostAboard(String ship) {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("tibrin"));
        scn.MoveCardsToLocation(scn.GetLSCard("tibrin"), scn.GetLSCard(ship));
        scn.MoveCardsToLSHand(scn.GetLSCard("ackbar"));
        LSReady(scn, 6);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(scn.GetLSCard("ackbar"));
        scn.LSChooseCard(scn.GetLSCard(ship));
        Settle(scn);
        assertTrue(scn.IsAboard(scn.GetLSCard(ship), scn.GetLSCard("ackbar")));
        return force - scn.GetLSForcePileCount();
    }

    @Test
    public void AdmiralAckbarDeploysFreeAboardHomeOne() {
        assertEquals(0, CostAboard("home"));
        assertEquals(4, CostAboard("frigate"));
    }

    private int BattleDestinies(String ship) {
        var scn = Piloting(ship);
        scn.MoveCardsToLocation(scn.GetLSCard("tibrin"), scn.GetDSCard("tie"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(scn.GetLSCard("tibrin"));
        return scn.game().getModifiersQuerying().getNumBattleDestinyDraws(scn.gameState(), VirtualTableScenario.LS, false, false);
    }

    @Test
    public void AdmiralAckbarAddsOneBattleDestinyWhilePilotingStarCruiser() {
        assertEquals(2, BattleDestinies("home"));
        assertEquals(1, BattleDestinies("frigate"));
    }

    private int[] Attrition(boolean ackbar, String second) {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("tibrin"));
        scn.MoveCardsToLocation(scn.GetLSCard("tibrin"), scn.GetLSCard("home"), scn.GetLSCard(second), scn.GetDSCard("destroyer"));
        if (ackbar) scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("ackbar"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(scn.GetLSCard("tibrin"));
        scn.PrepareLSDestiny(3);
        scn.PrepareDSDestiny(3);
        int[] attrition = new int[2];
        for (int i = 0; i < 100 && scn.IsActiveBattle(); i++) {
            if (scn.IsAttritionCalculated()) {
                attrition[0] = Math.max(attrition[0], scn.GetUnpaidDSAttrition());
                attrition[1] = Math.max(attrition[1], scn.GetUnpaidLSAttrition());
            }
            Step(scn);
        }
        return attrition;
    }

    @Test
    public void AdmiralAckbarAddsTwoToAttritionAgainstOpponentWhereYouHaveTwoRebelCapitalStarships() {
        //test1: two, also when he is elsewhere; test2: one; test3: not against you
        int[] without = Attrition(false, "frigate");
        int[] two = Attrition(true, "frigate");
        assertEquals(without[0] + 2, two[0]); //test1
        assertEquals(without[1], two[1]); //test3
        assertEquals(Attrition(false, "xwing")[0], Attrition(true, "xwing")[0]); //test2
    }

    private void Settle(VirtualTableScenario scn) {
        for (int i = 0; i < 60 && !scn.GetAwaitingDecision(scn.GetDecidingPlayer()).getText().contains("ction or Pass")
                && !scn.GetAwaitingDecision(scn.GetDecidingPlayer()).getText().contains("segment action"); i++) Step(scn);
    }

    private void LSReady(VirtualTableScenario scn, int force) {
        scn.SkipToLSTurn();
        scn.SkipToPhase(Phase.CONTROL);
        scn.LSActivateForceCheat(force);
        scn.SkipToPhase(Phase.DEPLOY);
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
        else if (scn.GetAwaitingDecisionParams(decider).containsKey("cardId") && scn.GetAwaitingDecisionParams(decider).containsKey("min")
                && !scn.GetADParam(decider, "min")[0].equals("0")) {
            var selectable = scn.GetAwaitingDecisionParams(decider).get("selectable");
            int first = selectable == null ? 0 : List.of(selectable).indexOf("true");
            scn.PlayerDecided(decider, scn.GetADParam(decider, "cardId")[first]);
        } else scn.PlayerPass(decider);
    }
}
