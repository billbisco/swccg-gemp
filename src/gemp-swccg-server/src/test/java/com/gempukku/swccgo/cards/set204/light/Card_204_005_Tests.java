package com.gempukku.swccgo.cards.set204.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.function.BooleanSupplier;

import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_204_005_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("crusher", "204_5");
                    put("graveyard", "204_14"); // Graveyard Of Giants
                    put("luke", "1_19");
                    put("xwing", "1_146");
                    put("xwing2", "1_146");
                    put("trooper", "1_28");
                    put("cantina", "1_128"); // Tatooine: Cantina
                    put("camp", "1_131"); // Tatooine: Jawa Camp
                }},
                new HashMap<>() {{
                    put("unkar", "219_25"); // Unkar Plutt
                    put("vader", "1_168");
                    put("tie", "1_304"); // TIE/ln, stacked too
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void CrusherRoodownStatsAreCorrect() {
        /**
         * Title: Crusher Roodown
         * Side: Light
         * Type: Alien
         * Destiny: 2
         * Deploy: 3
         * Power: 5
         * Ability: 1
         * Forfeit: 5
         * Uniqueness: UNIQUE
         * Icons: Alien, Episode Vii, Virtual Set 4
         * Keywords: Scavenger
         * Set: Virtual Set 4
         * Lore: Abednedo scavenger.
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("crusher").getBlueprint();

        assertEquals("Crusher Roodown", card.getTitle());
        assertFalse(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(5, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        assertEquals("Abednedo scavenger.", card.getLore());
        assertEquals(Species.ABEDNEDO, card.getSpecies());
        assertEquals(ExpansionSet.SET_4, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>(List.of(CardType.ALIEN)));
        scn.BlueprintIconCheck(card, new ArrayList<>(List.of(Icon.ALIEN, Icon.EPISODE_VII, Icon.VIRTUAL_SET_4)));
        scn.BlueprintKeywordCheck(card, new ArrayList<>(List.of(Keyword.SCAVENGER)));
    }

    @Test
    public void CrusherRoodownIsPowerMinusThreeWithUnkarPlutt() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("crusher"), scn.GetDSCard("vader"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("unkar"));
        assertEquals(5, scn.GetPower(scn.GetLSCard("crusher")));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("unkar"));
        assertEquals(5 - 3, scn.GetPower(scn.GetLSCard("crusher")));
    }

    private VirtualTableScenario Battle(String where, int force, boolean stacked) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("cantina"));
        scn.MoveLocationToTable(scn.GetLSCard("camp"));
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("graveyard"));
        if (stacked) scn.StackCardsFaceDownOn(scn.GetLSCard("graveyard"), scn.GetLSCard("xwing"), scn.GetDSCard("tie"));
        scn.MoveCardsToLocation(scn.GetLSCard("cantina"), scn.GetLSCard("crusher"));
        var site = where == null ? scn.GetLSStartingLocation() : scn.GetLSCard(where);
        assertEquals("camp".equals(where), scn.IsAdjacentTo(scn.GetLSCard("cantina"), site));
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetDSCard("vader"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DrainLSForcePileTo(0);
        if (force > 0) scn.LSActivateForceCheat(force);
        scn.DSInitiateBattle(site);
        return scn;
    }

    private boolean MayPeek(String where, int force, boolean stacked) {
        var scn = Battle(where, force, stacked);
        return OfferedUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("crusher"), "Peek", scn::IsReachedPowerSegment);
    }

    @Test
    public void CrusherRoodownPeeksAtGraveyardOfGiantsDuringBattleAtSameOrAdjacentSite() {
        //test1: same or adjacent site; test2: another site; test3: no Force; test4: nothing stacked
        assertTrue(MayPeek("cantina", 1, true)); //test1
        assertTrue(MayPeek("camp", 1, true));
        assertFalse(MayPeek(null, 1, true)); //test2
        assertFalse(MayPeek("cantina", 0, true)); //test3
        assertFalse(MayPeek("cantina", 1, false)); //test4
    }

    @Test
    public void CrusherRoodownPlacesOneInOwnersLostPileToAddOneDestinyToTotalPowerOncePerBattle() {
        //test1: into its owner's Lost Pile, the other stays; test2: 1 Force; test3: one destiny; test4: once per battle
        var scn = Battle("cantina", 2, true);
        PassUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("crusher"), "Peek");
        scn.LSUseCardAction(scn.GetLSCard("crusher"), "Peek");
        StepUntil(scn, () -> mayChoose(scn, VirtualTableScenario.LS, scn.GetDSCard("tie")));
        assertTrue(mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard("xwing")));
        scn.LSChooseCard(scn.GetDSCard("tie"));
        StepUntil(scn, () -> scn.GetDSCard("tie").getZone() == Zone.TOP_OF_LOST_PILE);
        assertEquals(1, scn.GetDSLostPileCount()); //test1
        assertTrue(scn.IsStackedOn(scn.GetLSCard("graveyard"), scn.GetLSCard("xwing")));
        assertEquals(1, scn.GetLSForcePileCount()); //test2
        Settle(scn);
        assertEquals(1, scn.game().getModifiersQuerying().getNumDestinyDrawsToTotalPowerOnly(scn.gameState(), VirtualTableScenario.LS, false, false)); //test3
        assertFalse(OfferedUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("crusher"), "Peek", scn::IsReachedPowerSegment)); //test4
    }

    private VirtualTableScenario Draw(String destiny) {
        var scn = Battle("cantina", 0, false);
        StepUntil(scn, () -> scn.LSDecisionAvailable("battle destiny?"));
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard(destiny));
        scn.LSChooseYes();
        return scn;
    }

    private boolean Offers(String destiny) {
        var scn = Draw(destiny);
        return OfferedUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("crusher"), "Take destiny", () -> scn.IsReachedDamageSegment() || !scn.IsActiveBattle());
    }

    @Test
    public void CrusherRoodownTakesYourStarshipJustDrawnForDestinyIntoHand() {
        //test1: a starship; test2: another card; test3: into hand
        assertTrue(Offers("xwing2")); //test1
        assertFalse(Offers("trooper")); //test2
        var scn = Draw("xwing2");
        PassUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("crusher"), "Take destiny");
        scn.LSUseCardAction(scn.GetLSCard("crusher"), "Take destiny");
        StepUntil(scn, () -> scn.GetLSCard("xwing2").getZone() == Zone.HAND); //test3
    }

    @Test
    public void CrusherRoodownDoesNotTakeOpponentsStarshipDrawnForDestiny() {
        var scn = Battle("cantina", 0, false);
        StepUntil(scn, () -> scn.DSDecisionAvailable("battle destiny?"));
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("tie"));
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("trooper"));
        scn.DSChooseYes();
        assertFalse(OfferedUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("crusher"), "Take destiny", () -> scn.IsReachedDamageSegment() || !scn.IsActiveBattle()));
        assertEquals(Zone.TOP_OF_USED_PILE, scn.GetDSCard("tie").getZone());
    }

    private void Settle(VirtualTableScenario scn) {
        for (int i = 0; i < 60 && !scn.GetAwaitingDecision(scn.GetDecidingPlayer()).getText().contains("ction or Pass")
                && !scn.GetAwaitingDecision(scn.GetDecidingPlayer()).getText().contains("segment action"); i++) Step(scn);
    }

    private boolean OfferedUntil(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text, BooleanSupplier end) {
        for (int i = 0; i < 100 && !end.getAsBoolean(); i++) {
            if (Offered(scn, player, card, text)) return true;
            Step(scn);
        }
        assertTrue(end.getAsBoolean());
        return false;
    }

    private void PassUntil(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        for (int i = 0; i < 100 && !Offered(scn, player, card, text); i++) Step(scn);
        assertTrue(Offered(scn, player, card, text));
    }

    private boolean Offered(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        var decision = scn.GetAwaitingDecision(player);
        return decision != null && decision.getDecisionParameters().containsKey("actionId") && scn.ActionAvailable(player, card, text);
    }

    private void StepUntil(VirtualTableScenario scn, BooleanSupplier reached) {
        for (int i = 0; i < 300 && !reached.getAsBoolean(); i++) Step(scn);
        assertTrue(reached.getAsBoolean());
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
