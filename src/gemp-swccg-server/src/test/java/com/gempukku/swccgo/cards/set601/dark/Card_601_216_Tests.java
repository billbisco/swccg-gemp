package com.gempukku.swccgo.cards.set601.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import com.gempukku.swccgo.logic.modifiers.ModifierType;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_601_216_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("dunes", "1_130"); // Tatooine: Dune Sea
                    put("obiwan", "1_21"); // Obi-Wan Kenobi (ability 6)
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("saber", "601_216");
                    put("dooku", "200_76"); // Count Dooku
                    put("grievous", "203_27"); // General Grievous ([Separatist], ability 4)
                    put("vader", "1_168");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void DookusLightsaberStatsAreCorrect() {
        /**
         * Title: Dooku's Lightsaber
         * Side: Dark
         * Type: Weapon
         * Subtype: CHARACTER
         * Uniqueness: UNIQUE
         * Destiny: 1
         * Icons: Weapon, Episode I, Legacy Block 9
         * Keywords: Lightsaber
         * Persona: Dookus Lightsaber
         * Set: Virtual Block 9
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("saber").getBlueprint();

        assertEquals("Dooku's Lightsaber", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(CardSubtype.CHARACTER, card.getCardSubtype());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertTrue(card.hasPersona(Persona.DOOKUS_LIGHTSABER));
        assertEquals(ExpansionSet.LEGACY, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.WEAPON);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.WEAPON);
            add(Icon.EPISODE_I);
            add(Icon.LEGACY_BLOCK_9);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.LIGHTSABER);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("dunes"));
        return scn;
    }

    @Test
    public void DookusLightsaberDeploysOnDookuOrSeparatistOfAbilityMoreThanFour() {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetLSCard("dunes"), scn.GetDSCard("dooku"), scn.GetDSCard("grievous"), scn.GetDSCard("vader"));
        scn.MoveCardsToDSHand(scn.GetDSCard("saber"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(scn.GetDSCard("saber"));
        assertTrue(scn.DSHasCardChoiceAvailable(scn.GetDSCard("dooku")));
        assertTrue(scn.DSHasCardChoicesNotAvailable(scn.GetDSCard("grievous"), scn.GetDSCard("vader")));
        scn.DSChooseCard(scn.GetDSCard("dooku"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("dooku"), scn.GetDSCard("saber")));
    }

    private int LightForceLost(boolean add) {
        var scn = Start();
        var dunes = scn.GetLSCard("dunes");
        scn.MoveCardsToLocation(dunes, scn.GetDSCard("dooku"));
        scn.AttachCardsTo(scn.GetDSCard("dooku"), scn.GetDSCard("saber"));
        scn.SkipToPhase(Phase.CONTROL);
        int before = scn.GetLSLifeForceRemaining();
        scn.DSForceDrainAt(dunes);
        PassUntil(scn, VirtualTableScenario.DS, scn.GetDSCard("saber"), "Add 1 to Force drain");
        if (add) scn.DSUseCardAction(scn.GetDSCard("saber"), "Add 1 to Force drain");
        for (int i = 0; i < 20 && !scn.AwaitingLSControlPhaseActions(); i++) Step(scn);
        return before - scn.GetLSLifeForceRemaining();
    }

    @Test
    public void DookusLightsaberMayAddOneToForceDrain() {
        assertEquals(LightForceLost(false) + 1, LightForceLost(true));
    }

    private boolean Hit(int first, int second) {
        var scn = Start();
        var dunes = scn.GetLSCard("dunes");
        scn.MoveCardsToLocation(dunes, scn.GetDSCard("dooku"), scn.GetLSCard("obiwan"), scn.GetLSCard("luke"));
        scn.AttachCardsTo(scn.GetDSCard("dooku"), scn.GetDSCard("saber"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(dunes);
        PassUntil(scn, VirtualTableScenario.DS, scn.GetDSCard("saber"), "Fire");
        scn.PrepareDSDestiny(second);
        scn.PrepareDSDestiny(first);
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(scn.GetDSCard("saber"), "Fire");
        scn.DSChooseCard(scn.GetLSCard("obiwan"));
        scn.PassAllResponses();
        assertEquals(6, scn.GetDefense(scn.GetLSCard("obiwan")));
        assertEquals(force, scn.GetDSForcePileCount());
        if (scn.GetLSCard("obiwan").isHit()) assertEquals(0, scn.GetForfeit(scn.GetLSCard("obiwan")));
        return scn.GetLSCard("obiwan").isHit();
    }

    @Test
    public void DookusLightsaberHitsForFreeWhenTwoDestinyAreMoreThanDefenseValue() {
        assertTrue(Hit(4, 3));
        assertFalse(Hit(3, 3));
    }

    @Test
    public void DookusLightsaberAddsOneToDuelAndLightsaberCombatTotals() {
        var scn = Start();
        var dooku = scn.GetDSCard("dooku");
        var querying = scn.game().getModifiersQuerying();
        scn.MoveCardsToLocation(scn.GetLSCard("dunes"), dooku);
        for (var type : List.of(ModifierType.DUEL_TOTAL, ModifierType.LIGHTSABER_COMBAT_TOTAL))
            assertTrue(querying.getModifiersAffectingCard(scn.gameState(), type, dooku).isEmpty());
        scn.AttachCardsTo(dooku, scn.GetDSCard("saber"));
        for (var type : List.of(ModifierType.DUEL_TOTAL, ModifierType.LIGHTSABER_COMBAT_TOTAL)) {
            var bonus = querying.getModifiersAffectingCard(scn.gameState(), type, dooku);
            assertEquals(1, bonus.size());
            assertEquals(1, bonus.getFirst().getValue(scn.gameState(), querying, dooku), scn.epsilon);
        }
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

    private void PassUntil(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        for (int i = 0; i < 40 && !Offered(scn, player, card, text); i++) {
            Step(scn);
        }
        assertTrue(Offered(scn, player, card, text));
    }
}
