package com.gempukku.swccgo.cards.set208.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_208_008_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "208_8");
                    put("blaster", "1_152");
                    put("rifle", "1_153"); // Blaster Rifle
                    put("saber", "9_90"); // Luke's Lightsaber
                    put("red5", "2_71"); // Red 5
                    put("xwing", "1_143"); // Millennium Falcon
                    put("run", "101_3"); // Run Luke, Run!
                    put("trooper", "1_28");
                    put("tibrin", "6_87");
                    put("corridor", "5_82"); // Cloud City: Lower Corridor
                    put("other", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("storm", "1_194");
                    put("tie", "1_304");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void LukeSkywalkerTheRebellionsHopeStatsAreCorrect() {
        /**
         * Title: Luke Skywalker, The Rebellion's Hope
         * Side: Light
         * Type: Rebel
         * Uniqueness: UNIQUE
         * Destiny: 1
         * Deploy: 3
         * Power: 3
         * Ability: 4
         * Forfeit: 7
         * Icons: Rebel, Pilot, Warrior, Virtual Set 8
         * Keywords: Red Squadron
         * Persona: Luke
         * Set: Virtual Set 8
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("luke").getBlueprint();

        assertEquals("Luke Skywalker, The Rebellion's Hope", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(4, card.getAbility(), scn.epsilon);
        assertEquals(7, card.getForfeit(), scn.epsilon);
        assertTrue(card.hasPersona(Persona.LUKE));
        assertEquals(ExpansionSet.SET_8, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REBEL);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.VIRTUAL_SET_8);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.RED_SQUADRON);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    private VirtualTableScenario Armed(String weapon) {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"), scn.GetDSCard("storm"));
        if (weapon != null) scn.AttachCardsTo(scn.GetLSCard("luke"), scn.GetLSCard(weapon));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        return scn;
    }

    private VirtualTableScenario Piloting(String ship) {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("tibrin"));
        scn.MoveCardsToLocation(scn.GetLSCard("tibrin"), scn.GetLSCard(ship), scn.GetDSCard("tie"));
        scn.BoardAsPilot(scn.GetLSCard(ship), scn.GetLSCard("luke"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetLSCard("tibrin"));
        return scn;
    }

    @Test
    public void LukeSkywalkerTheRebellionsHopeMayAddDestinyIfArmedWithBlasterOrRifleOrPilotingRed5() {
        //test1: blaster, rifle, Red 5; test2: a lightsaber, no weapon, another starship
        var scn = Armed("blaster");
        assertTrue(scn.LSCardActionAvailable(scn.GetLSCard("luke"), "destiny to total power")); //test1
        scn = Armed("rifle");
        assertTrue(scn.LSCardActionAvailable(scn.GetLSCard("luke"), "destiny to attrition"));
        scn = Piloting("red5");
        assertTrue(scn.LSCardActionAvailable(scn.GetLSCard("luke"), "destiny to total power"));
        scn = Armed("saber");
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("luke"), "Add one destiny")); //test2
        scn = Armed(null);
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("luke"), "Add one destiny"));
        scn = Piloting("xwing");
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("luke"), "Add one destiny"));
    }

    private int[] PowerAndAttrition(String choice) {
        var scn = Armed("blaster");
        scn.LSUseCardAction(scn.GetLSCard("luke"), choice);
        Settle(scn);
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("luke"), "Add one destiny"));
        scn.PrepareLSDestiny(5);
        scn.PrepareLSDestiny(5);
        int power = scn.GetLSTotalPower();
        scn.LSPass();
        int best = 0;
        int attrition = 0;
        for (int i = 0; i < 40 && scn.IsActiveBattle(); i++) {
            best = Math.max(best, scn.GetLSTotalPower());
            if (scn.IsAttritionCalculated()) attrition = Math.max(attrition, scn.GetUnpaidDSAttrition());
            DBG(scn);
            if (scn.LSDecisionAvailable("battle destiny?")) scn.LSChooseNo();
            else Step(scn);
        }
        return new int[]{best - power, attrition};
    }

    @Test
    public void LukeSkywalkerTheRebellionsHopeAddsDestinyToTotalPowerOrAttritionOncePerBattle() {
        assertArrayEquals(new int[]{5, 0}, PowerAndAttrition("destiny to total power"));
        assertArrayEquals(new int[]{0, 5}, PowerAndAttrition("destiny to attrition"));
    }

    private Zone RunLukeRunPlayedFor(String name) {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("corridor"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("storm"), scn.GetLSCard("trooper"));
        scn.MoveCardsToLocation(scn.GetLSCard("corridor"), scn.GetLSCard(name));
        scn.MoveCardsToLSHand(scn.GetLSCard("run"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(scn.GetLSStartingLocation());
        PassUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("run"), "");
        scn.LSPlayCard(scn.GetLSCard("run"));
        for (int i = 0; i < 20 && scn.GetLSCard("run").getZone() == Zone.HAND || scn.GetLSCard("run").getZone() == Zone.VOID; i++) {
            if (mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard(name))) scn.LSChooseCard(scn.GetLSCard(name));
            else Step(scn);
        }
        Settle(scn);
        assertAtLocation(scn.GetLSStartingLocation(), scn.GetLSCard(name));
        return scn.GetLSCard("run").getZone();
    }

    @Test
    public void LukeSkywalkerTheRebellionsHopeMakesRunLukeRunUsedInterrupt() {
        assertEquals(Zone.TOP_OF_USED_PILE, RunLukeRunPlayedFor("luke"));
        assertEquals(Zone.TOP_OF_LOST_PILE, RunLukeRunPlayedFor("other"));
    }

    @Test
    public void LukeSkywalkerTheRebellionsHopeAddsThreeToPowerOfAnythingHePilots() {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("tibrin"));
        scn.MoveCardsToLocation(scn.GetLSCard("tibrin"), scn.GetLSCard("xwing"));
        scn.BoardAsPilot(scn.GetLSCard("xwing"), scn.GetLSCard("luke"));
        assertEquals(3 + 3, scn.GetPower(scn.GetLSCard("xwing")));
    }

    @Test
    public void LukeSkywalkerTheRebellionsHopeImmuneToAttritionLessThanFour() {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"));
        assertEquals(4, AttritionImmunity(scn, scn.GetLSCard("luke")), scn.epsilon);
    }

    private float AttritionImmunity(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), card);
    }

    private void Settle(VirtualTableScenario scn) {
        for (int i = 0; i < 60 && !scn.GetAwaitingDecision(scn.GetDecidingPlayer()).getText().contains("ction or Pass")
                && !scn.GetAwaitingDecision(scn.GetDecidingPlayer()).getText().contains("segment action"); i++) Step(scn);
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

    private static void DBG(VirtualTableScenario scn) {
        var m = scn.gameState().getLastMessages().stream().filter(x -> !x.contains("activated 1 Force")).toList();
        System.out.println("DBG L" + new Throwable().getStackTrace()[1].getLineNumber() + " LS:" + scn.DescribeDecision(VirtualTableScenario.LS) + scn.GetLSAvailableActions() + " DS:" + scn.DescribeDecision(VirtualTableScenario.DS) + scn.GetDSAvailableActions() + " MSG:" + m.subList(Math.max(0, m.size() - 3), m.size()));
    }
}
