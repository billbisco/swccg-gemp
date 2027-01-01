package com.gempukku.swccgo.cards.set601.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_601_054_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("kenobi", "601_54"); // Master Kenobi
                    put("communing", "216_24"); // Communing
                    put("trooper1", "1_28");
                    put("trooper2", "1_28");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("tarkin", "1_179");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void MasterKenobiStatsAreCorrect() {
        /**
         * Title: Master Kenobi
         * Side: Light
         * Type: Rebel
         * Uniqueness: UNIQUE
         * Destiny: 1
         * Deploy: 5
         * Power: 5
         * Ability: 6
         * Forfeit: 9
         * Icons: Rebel, Warrior, Legacy Block 7
         * Persona: Obiwan
         * Set: Virtual Block 7
         * Lore: A user of the Force can alter the environment to affect the minds of others. 'The Force can have a strong influence on the weak-minded.'
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("kenobi").getBlueprint();

        assertEquals("Master Kenobi", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(5, card.getDeployCost(), scn.epsilon);
        assertEquals(5, card.getPower(), scn.epsilon);
        assertEquals(6, card.getAbility(), scn.epsilon);
        assertEquals(9, card.getForfeit(), scn.epsilon);
        assertEquals("A user of the Force can alter the environment to affect the minds of others. 'The Force can have a strong influence on the weak-minded.'", card.getLore());
        assertTrue(card.hasPersona(Persona.OBIWAN));
        assertEquals(ExpansionSet.LEGACY, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REBEL);
            add(Icon.WARRIOR);
            add(Icon.LEGACY_BLOCK_7);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    @Test
    public void MasterKenobiPlacesOnlyOneForfeitedRebelPerTurnInUsedPile() {
        var scn = Start();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("communing"));
        scn.StackCardsOn(scn.GetLSCard("communing"), scn.GetLSCard("kenobi"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("trooper1"), scn.GetLSCard("trooper2"), scn.GetDSCard("vader"), scn.GetDSCard("tarkin"));
        scn.EnsureDSForcePile(3);
        scn.EnsureLSForcePile(8);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        int offers = 0;
        for (int i = 0; i < 120 && scn.IsActiveBattle(); i++) {
            if (Offered(scn, VirtualTableScenario.LS, scn.GetLSCard("kenobi"), "")) {
                offers++;
                scn.LSUseCardAction(scn.GetLSCard("kenobi"));
            }
            else if (scn.AwaitingLSBattleDamagePayment() && scn.GetLSCard("trooper1").getZone().isInPlay()) scn.LSChooseCard(scn.GetLSCard("trooper1"));
            else if (scn.AwaitingLSBattleDamagePayment() && scn.GetLSCard("trooper2").getZone().isInPlay()) scn.LSChooseCard(scn.GetLSCard("trooper2"));
            else if (scn.GetAwaitingDecision(scn.GetDecidingPlayer()).getText().contains("se or lose")) scn.LSDecided("0");
            else Step(scn);
        }
        assertFalse(scn.GetLSCard("trooper2").getZone().isInPlay());
        assertEquals(1, offers);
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
        else if (prompt.startsWith("Choose card to p")) scn.PlayerDecided(decider, scn.GetADParamAsList(decider, "cardId").getFirst());
        else if (scn.GetAwaitingDecisionParams(decider).containsKey("results")) scn.PlayerDecided(decider, "0");
        else scn.PlayerPass(decider);
    }

    private boolean Offered(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        var decision = scn.GetAwaitingDecision(player);
        return decision != null && decision.getDecisionParameters().containsKey("actionId") && scn.ActionAvailable(player, card, text);
    }
}
