package com.gempukku.swccgo.cards.set225.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_225_010_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("wuta", "225_10");
                    put("dense", "8_72"); // Endor: Dense Forest
                    put("backdoor", "8_69"); // Endor: Back Door
                    put("trail", "8_75"); // Endor: Hidden Forest Trail
                    put("beezer", "8_4"); // Corporal Beezer (scout)
                    put("trooper", "1_28");
                    put("hut", "8_71"); // Endor: Chief Chirpa's Hut
                    put("dunes", "1_130"); // Tatooine: Dune Sea
                }},
                new HashMap<>() {{
                    put("st1", "1_194"); // Stormtrooper (Imperial)
                    put("djas", "1_171"); // Djas Puhr (no Imperial)
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void WutaStatsAreCorrect() {
        /**
         * Title: Wuta
         * Side: Light
         * Type: Alien
         * Uniqueness: UNIQUE
         * Destiny: 3
         * Deploy: 2
         * Power: 2
         * Ability: 2
         * Forfeit: 3
         * Icons: Alien, Endor, Virtual Set 25
         * Keywords: Scout
         * Species: Ewok
         * Set: Virtual Set 25
         * Lore: Ewok explorer. Scout. Searches for fallen trees to make tools. Tracks predators. First to notice the Imperial presence on Endor.
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("wuta").getBlueprint();

        assertEquals("Wuta", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        assertEquals("Ewok explorer. Scout. Searches for fallen trees to make tools. Tracks predators. First to notice the Imperial presence on Endor.", card.getLore());
        assertEquals(Species.EWOK, card.getSpecies());
        assertEquals(ExpansionSet.SET_25, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.ENDOR);
            add(Icon.VIRTUAL_SET_25);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SCOUT);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        for (String site : List.of("dense", "backdoor", "trail")) scn.MoveLocationToTable(scn.GetLSCard(site));
        assertTrue(scn.IsAdjacentTo(scn.GetLSCard("backdoor"), scn.GetLSCard("dense")));
        assertTrue(scn.IsAdjacentTo(scn.GetLSCard("backdoor"), scn.GetLSCard("trail")));
        return scn;
    }

    @Test
    public void WutaDeploysOnlyOnEndor() {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("dunes"));
        scn.MoveCardsToLSHand(scn.GetLSCard("wuta"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(scn.GetLSCard("wuta"));
        assertTrue(scn.LSHasCardChoicesAvailable(scn.GetLSCard("dense"), scn.GetLSCard("trail")));
        assertTrue(scn.LSHasCardChoiceNotAvailable(scn.GetLSCard("dunes")));
    }

    @Test
    public void WutaTakesEndorSiteOncePerGame() {
        var scn = Start();
        var wuta = scn.GetLSCard("wuta");
        scn.MoveCardsToLocation(scn.GetLSCard("dense"), wuta);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("hut"), scn.GetLSCard("dunes"));
        scn.LSUseCardAction(wuta, "Take an Endor site");
        assertTrue(mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard("hut")));
        assertFalse(mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard("dunes")));
        scn.LSChooseCard(scn.GetLSCard("hut"));
        scn.PassAllResponses();
        assertInHand(scn.GetLSCard("hut"));
        StepTo(scn, VirtualTableScenario.DS, Phase.CONTROL);
        StepTo(scn, VirtualTableScenario.LS, Phase.CONTROL);
        assertFalse(scn.LSCardActionAvailable(wuta, "Take an Endor site"));
    }

    @Test
    public void WutaKeepsGameTextOfYourOtherScoutsHereFromBeingCanceled() {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetLSCard("dense"), scn.GetLSCard("wuta"), scn.GetLSCard("beezer"), scn.GetLSCard("trooper"));
        var querying = scn.game().getModifiersQuerying();
        assertTrue(querying.isProhibitedFromHavingGameTextCanceled(scn.gameState(), scn.GetLSCard("beezer")));
        assertFalse(querying.isProhibitedFromHavingGameTextCanceled(scn.gameState(), scn.GetLSCard("wuta")));
        assertFalse(querying.isProhibitedFromHavingGameTextCanceled(scn.gameState(), scn.GetLSCard("trooper")));
        scn.MoveCardsToLocation(scn.GetLSCard("backdoor"), scn.GetLSCard("beezer"));
        assertFalse(querying.isProhibitedFromHavingGameTextCanceled(scn.gameState(), scn.GetLSCard("beezer")));
    }

    private boolean MayMove(VirtualTableScenario scn, String turn, String dark, String site) {
        scn.MoveCardsToLocation(scn.GetLSCard("backdoor"), scn.GetLSCard("wuta"));
        scn.MoveCardsToLocation(scn.GetLSCard(site), scn.GetDSCard(dark));
        StepTo(scn, VirtualTableScenario.LS, Phase.DEPLOY);
        if (turn.equals(VirtualTableScenario.DS)) {
            StepTo(scn, turn, Phase.DEPLOY);
            scn.DSPass();
        }
        return scn.LSCardActionAvailable(scn.GetLSCard("wuta"), "Move Wuta");
    }

    @Test
    public void WutaMayMoveToAdjacentImperialInAnyDeployPhaseAsRegularMove() {
        //test1: only to the site with the Imperial; test2: at the usual cost; test3: it is the regular move
        for (String turn : List.of(VirtualTableScenario.LS, VirtualTableScenario.DS)) {
            var scn = Start();
            var wuta = scn.GetLSCard("wuta");
            assertTrue(MayMove(scn, turn, "st1", "dense"));
            int before = scn.GetLSForcePileCount();
            scn.LSUseCardAction(wuta, "Move Wuta");
            assertTrue(scn.LSHasCardChoiceNotAvailable(scn.GetLSCard("trail"))); //test1
            scn.LSChooseCard(scn.GetLSCard("dense"));
            scn.PassAllResponses();
            assertAtLocation(scn.GetLSCard("dense"), wuta);
            assertEquals(before - 1, scn.GetLSForcePileCount()); //test2
            assertTrue(scn.game().getModifiersQuerying().hasPerformedRegularMoveThisTurn(wuta)); //test3
        }
    }

    @Test
    public void WutaDoesNotMoveWithoutImperialNextToHim() {
        assertFalse(MayMove(Start(), VirtualTableScenario.LS, "djas", "dense"));
        assertFalse(MayMove(Start(), VirtualTableScenario.LS, "st1", "backdoor"));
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
}
