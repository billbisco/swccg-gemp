package com.gempukku.swccgo.cards.set12.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_12_015_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("mas", "12_15");
                    put("valorum", "12_31");
                    put("trooper", "1_28");
                    put("xwing", "1_146");
                }},
                new HashMap<>() {{
                    put("dantooine", "1_282");
                    put("tarkin", "1_194");
                }},
                30, 30, StartingSetup.LSStartingLocation("12_75"), StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void MasAmeddaStatsAreCorrect() {
        /**
         * Title: Mas Amedda
         * Side: Light
         * Type: Republic
         * Uniqueness: UNIQUE
         * Destiny: 2
         * Deploy: 2
         * Power: 3
         * Ability: 2
         * Forfeit: 5
         * Icons: Republic, Coruscant, Episode I
         * Species: Chagrian
         * Set: Coruscant
         * Lore: Chancellor's Chagrian advisor who maintains order in the Senate. Although Senator Palpatine suggested he may be on the Trade Federation's payroll, nothing has been proven yet.
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("mas").getBlueprint();

        assertEquals("Mas Amedda", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        assertEquals("Chancellor's Chagrian advisor who maintains order in the Senate. Although Senator Palpatine suggested he may be on the Trade Federation's payroll, nothing has been proven yet.", card.getLore());
        assertEquals(3, card.getPolitics(), scn.epsilon);
        assertEquals(Species.CHAGRIAN, card.getSpecies());
        assertEquals(ExpansionSet.CORUSCANT, card.getExpansionSet());
        assertEquals(Rarity.U, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REPUBLIC);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REPUBLIC);
            add(Icon.CORUSCANT);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    private float Generation(VirtualTableScenario scn) {
        return scn.game().getModifiersQuerying().getForceGenerationFromLocation(scn.gameState(), scn.GetLSStartingLocation(), VirtualTableScenario.LS);
    }

    @Test
    public void MasAmeddaAddsOneToYourForceGenerationHereWithValorum() {
        //test1: alone; test2: Valorum elsewhere; test3: Valorum here
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("mas"));
        float alone = Generation(scn); //test1
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("valorum"));
        assertEquals(alone, Generation(scn), scn.epsilon); //test2
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("valorum"));
        assertEquals(alone + 1, Generation(scn), scn.epsilon); //test3
    }

    private VirtualTableScenario ControlPhase(boolean majority, boolean system) {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetDSCard("dantooine"));
        scn.MoveCardsToLocation(majority ? scn.GetLSStartingLocation() : scn.GetDSStartingLocation(), scn.GetLSCard("mas"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("trooper"));
        if (system) scn.MoveCardsToLocation(scn.GetDSCard("dantooine"), scn.GetLSCard("xwing"));
        StepTo(scn, VirtualTableScenario.LS, Phase.CONTROL);
        return scn;
    }

    @Test
    public void MasAmeddaMakesOpponentLoseTwoForceOnceDuringYourControlPhase() {
        //test1: 2 Force; test2: once
        var scn = ControlPhase(true, true);
        int lost = scn.GetDSLostPileCount();
        scn.LSUseCardAction(scn.GetLSCard("mas"), "Make opponent lose 2 Force");
        Settle(scn);
        assertEquals(lost + 2, scn.GetDSLostPileCount()); //test1
        scn.DSPass();
        assertTrue(scn.AwaitingLSControlPhaseActions());
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("mas"))); //test2
        StepTo(scn, VirtualTableScenario.LS, Phase.DEPLOY);
        assertEquals(lost + 2, scn.GetDSLostPileCount());
    }

    @Test
    public void MasAmeddaNeedsSenateMajorityAndBattlegroundSiteAndSystem() {
        assertFalse(ControlPhase(false, true).LSActionAvailable("Make opponent lose 2 Force"));
        assertFalse(ControlPhase(true, false).LSActionAvailable("Make opponent lose 2 Force"));
    }

    private void Settle(VirtualTableScenario scn) {
        for (int i = 0; i < 60 && !scn.GetAwaitingDecision(scn.GetDecidingPlayer()).getText().contains("ction or Pass")
                && !scn.GetAwaitingDecision(scn.GetDecidingPlayer()).getText().contains("segment action"); i++) Step(scn);
    }

    private void StepTo(VirtualTableScenario scn, String player, Phase phase) {
        for (int i = 0; i < 300 && !(scn.GetCurrentPlayer().equals(player) && scn.GetCurrentPhase() == phase
                && player.equals(scn.GetDecidingPlayer()) && scn.DecisionAvailable(player, " action or Pass")); i++) Step(scn);
        assertEquals(player, scn.GetCurrentPlayer());
        assertEquals(phase, scn.GetCurrentPhase());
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
