package com.gempukku.swccgo.cards.set225.light;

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

public class Card_225_056_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("orrimaarko", "225_56");
                    put("solo", "8_15"); // General Solo (scout general)
                    put("madine", "8_14"); // General Crix Madine (general, no scout)
                    put("luke", "1_19");
                    put("trooper", "1_28");
                    put("dense", "8_72"); // Endor: Dense Forest
                    put("backdoor", "8_69"); // Endor: Back Door
                    put("bunker", "8_70"); // Endor: Bunker
                    put("hut", "8_71"); // Endor: Chief Chirpa's Hut
                    put("generator", "8_43"); // Deactivate The Shield Generator
                }},
                new HashMap<>() {{
                    put("st1", "1_194");
                    put("vader", "1_168");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void OrrimaarkoStatsAreCorrect() {
        /**
         * Title: Orrimaarko
         * Side: Light
         * Type: Rebel
         * Uniqueness: UNIQUE
         * Destiny: 1
         * Deploy: 4
         * Power: 4
         * Ability: 4
         * Forfeit: 6
         * Icons: Rebel, Endor, Warrior, Virtual Set 25
         * Keywords: Scout, Leader
         * Species: Dresselian
         * Set: Virtual Set 25
         * Lore: Dresselian scout and resistance leader. Worked tirelessly to combat the subjugation of his homeworld before Bothans brought him into contact with the Alliance.
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("orrimaarko").getBlueprint();

        assertEquals("Orrimaarko", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getPower(), scn.epsilon);
        assertEquals(4, card.getAbility(), scn.epsilon);
        assertEquals(6, card.getForfeit(), scn.epsilon);
        assertEquals("Dresselian scout and resistance leader. Worked tirelessly to combat the subjugation of his homeworld before Bothans brought him into contact with the Alliance.", card.getLore());
        assertEquals(Species.DRESSELIAN, card.getSpecies());
        assertEquals(ExpansionSet.SET_25, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REBEL);
            add(Icon.ENDOR);
            add(Icon.WARRIOR);
            add(Icon.VIRTUAL_SET_25);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SCOUT);
            add(Keyword.LEADER);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        for (String site : List.of("dense", "backdoor", "bunker", "hut")) scn.MoveLocationToTable(scn.GetLSCard(site));
        return scn;
    }

    private int LostAfterWinning(String orrimaarkoSite, String winner, String loser) {
        var scn = Start();
        var dense = scn.GetLSCard("dense");
        scn.MoveCardsToLocation(scn.GetLSCard(orrimaarkoSite), scn.GetLSCard("orrimaarko"));
        scn.MoveCardsToLocation(dense, scn.GetLSCard(winner), scn.GetDSCard(loser));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(dense);
        int amount = 0;
        for (int i = 0; i < 60 && scn.IsActiveBattle(); i++) {
            amount += scn.DSDecisionAvailable("Choose Force to lose") && !scn.DSDecisionAvailable("battle") ? 1 : 0;
            Step(scn);
        }
        assertFalse(scn.IsActiveBattle());
        return amount;
    }

    @Test
    public void OrrimaarkoMakesOpponentLoseForceWhenYouWinBattleHereOrWithScoutGeneral() {
        //test1: here; test2: elsewhere with your scout general; test3: elsewhere with a general who is no scout; test4: elsewhere without; test5: a lost battle
        assertEquals(1, LostAfterWinning("dense", "luke", "st1")); //test1
        assertEquals(1, LostAfterWinning("backdoor", "solo", "st1")); //test2
        assertEquals(0, LostAfterWinning("backdoor", "madine", "st1")); //test3
        assertEquals(0, LostAfterWinning("backdoor", "luke", "st1")); //test4
        assertEquals(0, LostAfterWinning("backdoor", "solo", "vader")); //test5
    }

    private float EpicEventBonus(boolean onEndor) {
        var scn = Start();
        scn.AttachCardsTo(scn.GetLSCard("bunker"), scn.GetLSCard("generator"));
        scn.MoveCardsToLocation(scn.GetLSCard("dense"), scn.GetLSCard("trooper"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("luke"));
        scn.MoveCardsToLocation(onEndor ? scn.GetLSCard("backdoor") : scn.GetLSStartingLocation(), scn.GetLSCard("orrimaarko"));
        return scn.game().getModifiersQuerying().getEpicEventCalculationTotal(scn.gameState(), scn.GetLSCard("generator"), 0);
    }

    @Test
    public void OrrimaarkoAddsOneToEndorEpicEventForEachEndorLocationYouOccupy() {
        assertEquals(2, EpicEventBonus(true), 0.001f);
        assertEquals(0, EpicEventBonus(false), 0.001f);
    }

    private VirtualTableScenario DrainNear(String orrimaarkoSite, String drainSite) {
        var scn = Start();
        scn.MoveCardsToLocation(orrimaarkoSite == null ? scn.GetLSStartingLocation() : scn.GetLSCard(orrimaarkoSite), scn.GetLSCard("orrimaarko"));
        scn.MoveCardsToLocation(scn.GetLSCard(drainSite), scn.GetDSCard("st1"));
        StepTo(scn, VirtualTableScenario.DS, Phase.CONTROL);
        scn.DSForceDrainAt(scn.GetLSCard(drainSite));
        return scn;
    }

    private boolean CancelOffered(VirtualTableScenario scn) {
        for (int i = 0; i < 20 && !scn.AwaitingLSControlPhaseActions(); i++) {
            if (Offered(scn, VirtualTableScenario.LS, scn.GetLSCard("orrimaarko"), "Cancel Force drain")) return true;
            Step(scn);
        }
        return false;
    }

    @Test
    public void OrrimaarkoMayCancelForceDrainAtRelatedBattlegroundOncePerGame() {
        //test1: canceled; test2: once per game
        var scn = DrainNear("backdoor", "dense");
        int before = scn.GetLSLifeForceRemaining();
        assertTrue(CancelOffered(scn));
        scn.LSUseCardAction(scn.GetLSCard("orrimaarko"), "Cancel Force drain");
        for (int i = 0; i < 20 && !scn.AwaitingLSControlPhaseActions(); i++) Step(scn);
        assertEquals(before, scn.GetLSLifeForceRemaining()); //test1
        StepTo(scn, VirtualTableScenario.LS, Phase.CONTROL);
        StepTo(scn, VirtualTableScenario.DS, Phase.CONTROL);
        scn.DSForceDrainAt(scn.GetLSCard("dense"));
        assertFalse(CancelOffered(scn)); //test2
    }

    @Test
    public void OrrimaarkoDoesNotCancelOtherForceDrains() {
        assertFalse(CancelOffered(DrainNear(null, "dense")));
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
        if (prompt.contains("battle destiny?") || prompt.contains("still want to forfeit")) scn.PlayerChooseYes(decider);
        else if (prompt.startsWith("Choose Activate action") && dark) scn.DSActivateMaxForceAndPass();
        else if (prompt.startsWith("Choose Activate action")) scn.LSActivateMaxForceAndPass();
        else if (prompt.contains("Required responses")) scn.PlayerDecided(decider, "0");
        else if (prompt.startsWith("Choose Force to lose or a card from battle") && dark) scn.DSPayBattleDamageFromReserveDeck();
        else if (prompt.startsWith("Choose Force to lose or a card from battle")) scn.LSPayBattleDamageFromReserveDeck();
        else if (prompt.startsWith("Choose Force to lose") && dark) scn.DSPayForceLossFromReserveDeck();
        else if (prompt.startsWith("Choose Force to lose")) scn.LSPayForceLossFromReserveDeck();
        else if (prompt.startsWith("Choose a card from battle to forfeit") && !prompt.contains("if desired"))
            scn.PlayerDecided(decider, scn.GetADParamAsList(decider, "cardId").getFirst());
        else if (MustChooseCard(scn, decider)) scn.PlayerDecided(decider, scn.GetADParamAsList(decider, "cardId").getFirst());
        else if (scn.GetAwaitingDecision(decider).getDecisionParameters().containsKey("results")) scn.PlayerDecided(decider, "0");
        else scn.PlayerPass(decider);
    }

    private boolean MustChooseCard(VirtualTableScenario scn, String decider) {
        var parameters = scn.GetAwaitingDecision(decider).getDecisionParameters();
        return parameters.containsKey("cardId") && parameters.containsKey("min") && !parameters.get("min")[0].equals("0");
    }

    private boolean Offered(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        var decision = scn.GetAwaitingDecision(player);
        return decision != null && decision.getDecisionParameters().containsKey("actionId") && scn.ActionAvailable(player, card, text);
    }
}
