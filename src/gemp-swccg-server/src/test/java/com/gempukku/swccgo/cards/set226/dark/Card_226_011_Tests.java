package com.gempukku.swccgo.cards.set226.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Card_226_011_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("han", "1_11");
                    put("blaster", "1_152"); // Blaster
                    put("bothan", "1_17"); // Leia Organa (a spy)
                }},
                new HashMap<>() {{
                    put("crumb", "226_11");
                    put("vader", "1_168"); // Darth Vader (a leader)
                    put("garindan", "1_177"); // Garindan (a spy)
                    put("trooper", "1_194"); // Stormtrooper (not a leader)
                    put("top", "1_304");
                    put("second", "1_302");
                    put("jabba", "6_109"); // Jabba The Hutt (a leader)
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void SalaciousCrumbStatsAreCorrect() {
        /**
         * Title: Salacious Crumb
         * Side: Dark
         * Type: Alien
         * Uniqueness: UNIQUE
         * Destiny: 3
         * Deploy: 1
         * Power: 1
         * Ability: 1
         * Forfeit: 3
         * Icons: Alien, Jabbas Palace, Virtual Set 26
         * Species: Kowakian
         * Set: Virtual Set 26
         * Lore: Male Kowakian. Prankster. Humiliates others for Jabba's amusement. His life depends on making Jabba laugh at least once per day.
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("crumb").getBlueprint();

        assertEquals("Salacious Crumb", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(1, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        assertEquals("Male Kowakian. Prankster. Humiliates others for Jabba's amusement. His life depends on making Jabba laugh at least once per day.", card.getLore());
        assertEquals(Species.KOWAKIAN, card.getSpecies());
        assertEquals(ExpansionSet.SET_26, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.JABBAS_PALACE);
            add(Icon.VIRTUAL_SET_26);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    private VirtualTableScenario Deploying() {
        var scn = Start();
        scn.MoveCardsToDSHand(scn.GetDSCard("crumb"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("second"), scn.GetDSCard("top"));
        scn.DSDeployCard(scn.GetDSCard("crumb"));
        scn.DSChooseCard(scn.GetDSStartingLocation());
        PassUntil(scn, VirtualTableScenario.DS, scn.GetDSCard("crumb"), "Reveal");
        return scn;
    }

    @Test
    public void SalaciousCrumbWhenDeployedRevealsTopTwoCardsTakingOneIntoHandAndPlacingOtherInUsedPile() {
        var scn = Deploying();
        scn.DSUseCardAction(scn.GetDSCard("crumb"), "Reveal");
        for (int i = 0; i < 12 && !DSMayChoose(scn, "second"); i++) Step(scn);
        assertTrue(DSMayChoose(scn, "second"));
        assertTrue(DSMayChoose(scn, "top"));
        scn.DSChooseCard(scn.GetDSCard("second"));
        scn.PassAllResponses();
        assertInHand(scn.GetDSCard("second"));
        assertInZone(Zone.USED_PILE, scn.GetDSCard("top"));
    }

    @Test
    public void SalaciousCrumbRevealingMayBeDeclined() {
        var scn = Deploying();
        scn.DSPass();
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetDSCard("crumb"));
        assertInZone(Zone.RESERVE_DECK, scn.GetDSCard("second"), scn.GetDSCard("top"));
    }

    private VirtualTableScenario HanFires(boolean here, boolean hit) {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("jabba"), scn.GetDSCard("trooper"), scn.GetLSCard("han"));
        scn.MoveCardsToLocation(here ? scn.GetDSStartingLocation() : scn.GetLSStartingLocation(), scn.GetDSCard("crumb"));
        scn.AttachCardsTo(scn.GetLSCard("han"), scn.GetLSCard("blaster"));
        if (hit) scn.GetDSCard("crumb").setHit(true);
        scn.EnsureDSForcePile(3);
        scn.EnsureLSForcePile(4);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.DSPass();
        scn.LSUseCardAction(scn.GetLSCard("blaster"));
        return scn;
    }

    @Test
    public void SalaciousCrumbProtectsYourLeadersHereFromWeaponsUnlessHit() {
        //test1: your leaders only; test2: not when elsewhere; test3: not when Crumb is 'hit'
        var scn = HanFires(true, false);
        assertTrue(scn.LSHasCardChoiceNotAvailable(scn.GetDSCard("jabba"))); //test1
        assertTrue(scn.LSHasCardChoicesAvailable(scn.GetDSCard("trooper"), scn.GetDSCard("crumb")));
        scn = HanFires(false, false);
        assertTrue(scn.LSHasCardChoiceAvailable(scn.GetDSCard("jabba"))); //test2
        scn = HanFires(true, true);
        assertTrue(scn.LSHasCardChoiceAvailable(scn.GetDSCard("jabba"))); //test3
    }

    @Test
    public void SalaciousCrumbMakesUndercoverSpiesHereLost() {
        //test1: undercover spies here of either player; test2: a spy that is not Undercover stays; test3: elsewhere stays
        for (boolean here : new boolean[]{true, false}) {
            var scn = Start();
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("garindan"), scn.GetLSCard("bothan"));
            scn.MakeCardGoUndercover(scn.GetDSCard("garindan"));
            scn.MakeCardGoUndercover(scn.GetLSCard("bothan"));
            scn.MoveCardsToLocation(here ? scn.GetDSStartingLocation() : scn.GetLSStartingLocation(), scn.GetDSCard("crumb"));
            StepTo(scn, VirtualTableScenario.DS, Phase.CONTROL);
            for (var spy : List.of(scn.GetDSCard("garindan"), scn.GetLSCard("bothan"))) {
                if (here) assertInZone(Zone.LOST_PILE, spy); //test1
                else assertAtLocation(scn.GetDSStartingLocation(), spy); //test3
            }
        }
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("garindan"), scn.GetDSCard("crumb"));
        scn.SkipToPhase(Phase.CONTROL);
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetDSCard("garindan")); //test2
    }

    private boolean DSMayChoose(VirtualTableScenario scn, String card) {
        return mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard(card));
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
        else if (prompt.startsWith("Choose card to put on Lost Pile") || prompt.startsWith("Choose card to be lost")) scn.PlayerDecided(decider, scn.GetADParamAsList(decider, "cardId").getFirst());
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
