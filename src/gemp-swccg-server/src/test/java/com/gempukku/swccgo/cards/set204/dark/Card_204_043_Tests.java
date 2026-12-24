package com.gempukku.swccgo.cards.set204.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_204_043_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("trooper", "1_28");
                    put("honor", "9_33");
                    put("depa", "12_4");
                }},
                new HashMap<>() {{
                    put("kylo", "204_43");
                    put("shuttle", "204_55");
                    put("lambda_", "1_194");
                    put("storm", "1_194");
                    put("diningroom", "5_168");
                    put("tie", "1_304");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void KyloRenStatsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("kylo").getBlueprint();

        assertEquals("Kylo Ren", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(ExpansionSet.SET_4, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertTrue(card.hasPersona(Persona.KYLO));
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(5, card.getDeployCost(), scn.epsilon);
        assertEquals(5, card.getPower(), scn.epsilon);
        assertEquals(5, card.getAbility(), scn.epsilon);
        assertEquals(7, card.getForfeit(), scn.epsilon);
        assertEquals("Leader.", card.getLore());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.FIRST_ORDER);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.FIRST_ORDER);
            add(Icon.WARRIOR);
            add(Icon.EPISODE_VII);
            add(Icon.VIRTUAL_SET_4);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.LEADER);
        }});
    }

    private VirtualTableScenario Table(String... dark) {
        var scn = Start();
        for (String card : dark) scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard(card));
        return scn;
    }

    private int PowerDestinies(String ship) {
        var scn = Table("kylo", ship);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        return scn.game().getModifiersQuerying().getNumDestinyDrawsToTotalPowerOnly(scn.gameState(), VirtualTableScenario.DS, false, false);
    }

    @Test
    public void KyloRenAddsOneDestinyToTotalPowerOnlyWithAFirstOrderShuttle() {
        assertEquals(1, PowerDestinies("shuttle"));
        assertEquals(0, PowerDestinies("tie"));
    }

    @Test
    public void KyloRenSuspendsHonorOfTheJediWhilePresentAtABattleground() {
        //test1: not on table; test2: at a site that is no battleground; test3: at a battleground
        var scn = Table();
        scn.MoveLocationToTable(scn.GetDSCard("diningroom"));
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("honor"));
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.GetLSCard("honor").isSuspended()); //test1
        scn.MoveCardsToLocation(scn.GetDSCard("diningroom"), scn.GetDSCard("kylo"));
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.GetLSCard("honor").isSuspended()); //test2
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("kylo"));
        scn.SkipToPhase(Phase.BATTLE);
        assertTrue(scn.GetLSCard("honor").isSuspended()); //test3
    }

    private int ForceLostAfterBattle(String loser, String dark, String... light) {
        var scn = Table(dark);
        for (String card : light) scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard(card));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        int lost = 0;
        for (int i = 0; i < 100 && scn.IsActiveBattle(); i++) {
            if (scn.GetDecidingPlayer().equals(loser) && scn.GetAwaitingDecision(loser).getText().startsWith("Choose Force to lose")
                    && !scn.GetAwaitingDecision(loser).getText().contains("battle")) lost++;
            Step(scn);
        }
        assertFalse(scn.IsActiveBattle());
        return lost;
    }

    @Test
    public void KyloRenMakesThePlayerWhoLosesABattleHereLoseTwoForce() {
        //test1: the opponent loses the battle; test2: you lose it; test3: without Kylo; test4: the winner loses nothing
        assertEquals(2, ForceLostAfterBattle(VirtualTableScenario.LS, "kylo", "trooper")); //test1
        assertEquals(2, ForceLostAfterBattle(VirtualTableScenario.DS, "kylo", "luke", "depa")); //test2
        assertEquals(0, ForceLostAfterBattle(VirtualTableScenario.DS, "storm", "luke", "depa")); //test3
        assertEquals(0, ForceLostAfterBattle(VirtualTableScenario.LS, "kylo", "luke", "depa")); //test4
    }

    @Test
    public void KyloRenIsImmuneToAttritionLessThanFour() {
        var scn = Table("kylo");
        assertEquals(4, AttritionImmunity(scn, scn.GetDSCard("kylo")), scn.epsilon);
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

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    private float AttritionImmunity(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), card);
    }
}
