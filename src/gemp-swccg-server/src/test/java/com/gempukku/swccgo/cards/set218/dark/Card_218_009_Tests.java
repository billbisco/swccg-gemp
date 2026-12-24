package com.gempukku.swccgo.cards.set218.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.effects.CancelGameTextUntilEndOfTurnEffect;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_218_009_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("trooper", "1_28");
                    put("alter", "1_71");
                }},
                new HashMap<>() {{
                    put("crush", "218_9");
                    put("gate", "216_18"); // Shield Gate
                    put("scarif", "216_13"); // Scarif
                    put("yavin4", "1_296");
                    put("deathStar", "2_143"); // Death Star
                    put("devastator", "1_301");
                    put("destroyer", "1_302"); // Imperial-Class Star Destroyer
                    put("chief", "4_94"); // Comm Chief
                    put("praji", "1_167"); // Commander Praji
                    put("vader", "1_168");
                    put("st1", "1_194");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void CrushTheRebellionStatsAreCorrect() {
        /**
         * Title: Crush The Rebellion
         * Side: Dark
         * Type: Effect
         * Subtype: NORMAL
         * Uniqueness: UNIQUE
         * Destiny: 4
         * Icons: Effect, Premium, Virtual Set 18
         * Set: Virtual Set 18
         * Lore: After dueling his son and seizing control of a city in the clouds, Vader resumed his quest to destroy the Alliance.
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("crush").getBlueprint();

        assertEquals("Crush The Rebellion", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals("After dueling his son and seizing control of a city in the clouds, Vader resumed his quest to destroy the Alliance.", card.getLore());
        assertEquals(ExpansionSet.SET_18, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.PREMIUM);
            add(Icon.VIRTUAL_SET_18);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("scarif"));
        return scn;
    }

    private VirtualTableScenario StartWithEffect() {
        var scn = Start();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("crush"));
        return scn;
    }

    @Test
    public void CrushTheRebellionDeploysOnlyWithShieldGateOnTable() {
        for (boolean gate : new boolean[]{false, true}) {
            var scn = Start();
            if (gate) scn.AttachCardsTo(scn.GetDSCard("scarif"), scn.GetDSCard("gate"));
            scn.MoveCardsToDSHand(scn.GetDSCard("crush"));
            scn.SkipToPhase(Phase.DEPLOY);
            assertEquals(gate, scn.DSCardPlayAvailable(scn.GetDSCard("crush")));
            if (gate) {
                scn.DSDeployCard(scn.GetDSCard("crush"));
                scn.PassAllResponses();
                assertInZone(Zone.SIDE_OF_TABLE, scn.GetDSCard("crush"));
            }
        }
    }

    @Test
    public void CrushTheRebellionTakesDevastatorOncePerGame() {
        var scn = StartWithEffect();
        var crush = scn.GetDSCard("crush");
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSUseCardAction(crush, "Take Devastator into hand");
        assertTrue(mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard("devastator")));
        assertFalse(mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard("destroyer")));
        scn.DSChooseCard(scn.GetDSCard("devastator"));
        scn.PassAllResponses();
        assertInHand(scn.GetDSCard("devastator"));
        StepTo(scn, VirtualTableScenario.LS, Phase.CONTROL);
        StepTo(scn, VirtualTableScenario.DS, Phase.CONTROL);
        assertFalse(scn.DSCardActionAvailable(crush, "Take Devastator into hand"));
    }

    @Test
    public void CrushTheRebellionDeploysCommChiefOrPrajiToScarifSystem() {
        //test1: aboard a starship at Scarif only; test2: more than once
        var scn = StartWithEffect();
        var crush = scn.GetDSCard("crush");
        scn.MoveLocationToTable(scn.GetDSCard("yavin4"));
        scn.MoveCardsToLocation(scn.GetDSCard("scarif"), scn.GetDSCard("devastator"));
        scn.MoveCardsToLocation(scn.GetDSCard("yavin4"), scn.GetDSCard("destroyer"));
        scn.SkipToPhase(Phase.DEPLOY);
        for (String name : List.of("chief", "praji")) {
            scn.DSActivateForceCheat(3);
            scn.DSUseCardAction(crush, "Deploy Comm Chief or Praji");
            System.out.println("DBG LX" + scn.DSGetDecision().getDecisionParameters().entrySet().stream().map(e -> e.getKey() + "=" + String.join(",", e.getValue())).toList());
            assertTrue(mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard(name)));
            assertFalse(mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard("st1")));
            scn.DSChooseCard(scn.GetDSCard(name));
            for (int i = 0; i < 4 && !scn.AwaitingLSDeployPhaseActions(); i++) {
                if (scn.DSHasCardChoiceAvailable(scn.GetDSCard("devastator"))) {
                    assertTrue(scn.DSHasCardChoiceNotAvailable(scn.GetDSCard("destroyer")));
                    scn.DSChooseCard(scn.GetDSCard("devastator"));
                } else if (scn.DSDecisionAvailable("Pilot")) scn.DSChoose("Pilot");
                scn.PassAllResponses();
            }
            assertTrue(scn.IsAboard(scn.GetDSCard("devastator"), scn.GetDSCard(name))); //test1
            scn.LSPass(); //test2
        }
    }

    @Test
    public void CrushTheRebellionDeploysNoOneWithoutScarif() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("crush"));
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("crush"), "Deploy"));
    }

    @Test
    public void CrushTheRebellionMakesVaderPowerPlusTwoAndProtectsHisGameText() {
        for (boolean effect : new boolean[]{true, false}) {
            var scn = effect ? StartWithEffect() : Start();
            var site = scn.GetDSStartingLocation();
            scn.MoveCardsToLocation(site, scn.GetDSCard("vader"), scn.GetDSCard("st1"));
            assertEquals(effect ? 8 : 6, scn.GetPower(scn.GetDSCard("vader")));
            assertEquals(1, scn.GetPower(scn.GetDSCard("st1")));
            scn.SkipToPhase(Phase.CONTROL);
            var action = new TopLevelGameTextAction(scn.GetLSCard("luke"), 1);
            scn.DSExecuteAdHocEffect(scn.GetLSCard("luke"), new CancelGameTextUntilEndOfTurnEffect(action, scn.GetDSCard("vader")));
            scn.PassAllResponses();
            assertEquals(!effect, scn.GetDSCard("vader").isGameTextCanceled());
        }
    }

    private int LostAfterBattle(boolean darkWins) {
        var scn = StartWithEffect();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, darkWins ? scn.GetDSCard("vader") : scn.GetDSCard("st1"), darkWins ? scn.GetLSCard("trooper") : scn.GetLSCard("luke"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        int amount = 0;
        for (int i = 0; i < 60 && scn.IsActiveBattle(); i++) {
            if (scn.LSDecisionAvailable("Choose Force to lose") && !scn.LSDecisionAvailable("battle")) amount++;
            assertFalse(scn.DSDecisionAvailable("Choose Force to lose") && !scn.DSDecisionAvailable("battle"));
            Step(scn);
        }
        assertFalse(scn.IsActiveBattle());
        return amount;
    }

    @Test
    public void CrushTheRebellionMakesOpponentLoseForceWhenTheyLoseBattle() {
        assertEquals(1, LostAfterBattle(true));
        assertEquals(0, LostAfterBattle(false));
    }

    private int CostToMoveDeathStar(boolean effect) {
        var scn = effect ? StartWithEffect() : Start();
        scn.MoveLocationToTable(scn.GetDSCard("deathStar"));
        StepTo(scn, VirtualTableScenario.DS, Phase.MOVE);
        int before = scn.GetDSForcePileCount();
        scn.DSUseCardAction(scn.GetDSCard("deathStar"), "Move");
        for (int i = 0; i < 6 && !scn.AwaitingLSMovePhaseActions(); i++) {
            if (scn.DSDecisionAvailable("parsec")) scn.DSDecided("0");
            scn.PassAllResponses();
        }
        return before - scn.GetDSForcePileCount();
    }

    @Test
    public void CrushTheRebellionMovesDeathStarForFree() {
        assertEquals(0, CostToMoveDeathStar(true));
        assertEquals(1, CostToMoveDeathStar(false));
    }

    @Test
    public void CrushTheRebellionIsImmuneToAlter() {
        var scn = StartWithEffect();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("luke"));
        scn.MoveCardsToLSHand(scn.GetLSCard("alter"));
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("alter")));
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
        else if (MustChooseCard(scn, decider)) scn.PlayerDecided(decider, scn.GetADParamAsList(decider, "cardId").getFirst());
        else scn.PlayerPass(decider);
    }

    private boolean MustChooseCard(VirtualTableScenario scn, String decider) {
        var parameters = scn.GetAwaitingDecision(decider).getDecisionParameters();
        return parameters.containsKey("cardId") && parameters.containsKey("min") && !parameters.get("min")[0].equals("0");
    }
}
