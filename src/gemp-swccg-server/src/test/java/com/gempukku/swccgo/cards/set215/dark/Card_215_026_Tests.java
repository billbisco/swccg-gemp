package com.gempukku.swccgo.cards.set215.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import com.gempukku.swccgo.logic.effects.FlipCardEffect;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.function.BooleanSupplier;

import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_215_026_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("trooper", "1_28"); // Rebel Trooper
                    put("dodonna", "1_10"); // General Dodonna, a leader
                }},
                new HashMap<>() {{
                    put("rukh", "215_26");
                    put("piett", "9_98"); // Admiral Piett, a leader
                    put("other", "9_109"); // Emperor Palpatine, a leader
                    put("storm", "1_194"); // Stormtrooper Garrison trooper
                    put("blaster", "1_317"); // Imperial Blaster
                    put("saber", "1_314"); // Dark Jedi Lightsaber
                    put("boba", "5_91");
                    put("myo", "1_189");
                    put("collective", "213_32"); // Shadow Collective
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void RukhStatsAreCorrect() {
        /**
         * Title: Rukh
         * Side: Dark
         * Type: Alien
         * Destiny: 2
         * Deploy: 3
         * Power: 4
         * Ability: 2
         * Forfeit: 4
         * Uniqueness: UNIQUE
         * Icons: Alien, Warrior, Virtual Set 15
         * Keywords: Assassin, Bodyguard
         * Set: Virtual Set 15
         * Lore: Noghri assassin and bodyguard.
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("rukh").getBlueprint();

        assertEquals("Rukh", card.getTitle());
        assertFalse(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        assertEquals("Noghri assassin and bodyguard.", card.getLore());
        assertEquals(Species.NOGHRI, card.getSpecies());
        scn.BlueprintPersonaCheck(card, new ArrayList<>(List.of(Persona.RUKH)));
        assertEquals(ExpansionSet.SET_15, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>(List.of(CardType.ALIEN)));
        scn.BlueprintIconCheck(card, new ArrayList<>(List.of(Icon.ALIEN, Icon.WARRIOR, Icon.VIRTUAL_SET_15)));
        scn.BlueprintKeywordCheck(card, new ArrayList<>(List.of(Keyword.ASSASSIN, Keyword.BODYGUARD)));
    }

    private VirtualTableScenario Table(String weapon) {
        var scn = GetScenario();
        scn.MoveOutOfPlay(scn.GetDSCard("collective"));
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("rukh"), scn.GetDSCard("piett"), scn.GetDSCard("storm"), scn.GetLSCard("dodonna"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("other"), scn.GetLSCard("trooper"));
        if (weapon != null) scn.AttachCardsTo(scn.GetDSCard("rukh"), scn.GetDSCard(weapon));
        return scn;
    }

    @Test
    public void RukhArmedWithBlasterMakesYourAssassinsAndLeadersHereImmuneToBlasterProficiencyAndClashOfSabers() {
        //test1: an assassin and a leader; test2: neither; test3: a leader elsewhere; test4: opponent's leader
        var scn = Table("blaster");
        for (String title : List.of(Title.Blaster_Proficiency, Title.Clash_Of_Sabers)) {
            assertTrue(ImmuneTo(scn, scn.GetDSCard("rukh"), title)); //test1
            assertTrue(ImmuneTo(scn, scn.GetDSCard("piett"), title));
            assertFalse(ImmuneTo(scn, scn.GetDSCard("storm"), title)); //test2
            assertFalse(ImmuneTo(scn, scn.GetDSCard("other"), title)); //test3
            assertFalse(ImmuneTo(scn, scn.GetLSCard("dodonna"), title)); //test4
        }
        assertFalse(ImmuneTo(scn, scn.GetDSCard("rukh"), Title.Sniper));
    }

    @Test
    public void RukhGrantsNoImmunityUnlessArmedWithBlaster() {
        for (String weapon : new String[]{null, "saber"}) {
            var scn = Table(weapon);
            for (String title : List.of(Title.Blaster_Proficiency, Title.Clash_Of_Sabers)) {
                assertFalse(ImmuneTo(scn, scn.GetDSCard("rukh"), title));
                assertFalse(ImmuneTo(scn, scn.GetDSCard("piett"), title));
            }
        }
    }

    private VirtualTableScenario Flip(String weapon) {
        var scn = Table(weapon);
        var collective = scn.GetDSCard("collective");
        collective.setObjectiveDeploymentComplete(true);
        scn.MoveCardsToSideOfTable(collective);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSExecuteAdHocEffect(collective, new FlipCardEffect(null, collective));
        return scn;
    }

    @Test
    public void RukhPeeksAtTopTwoCardsAndTakesOneIntoHandWhenShadowCollectiveJustFlipped() {
        //test1: only the top two cards are seen; test2: one taken, the other stays
        var scn = Flip("blaster");
        var top = scn.GetDSCard("boba");
        var second = scn.GetDSCard("myo");
        scn.MoveCardsToTopOfDSReserveDeck(second);
        scn.MoveCardsToTopOfDSReserveDeck(top);
        int hand = scn.GetDSHandCount();
        int reserve = scn.GetDSReserveDeckCount();
        PassUntil(scn, VirtualTableScenario.DS, scn.GetDSCard("rukh"), "Peek");
        scn.DSUseCardAction(scn.GetDSCard("rukh"), "Peek");
        StepUntil(scn, () -> scn.DSDecisionAvailable("Choose card"));
        assertEquals(2, scn.DSGetCardChoiceCount()); //test1
        assertTrue(mayChoose(scn, VirtualTableScenario.DS, top));
        scn.DSChooseCard(second);
        StepUntil(scn, () -> second.getZone() == Zone.HAND); //test2
        assertEquals(hand + 1, scn.GetDSHandCount());
        assertEquals(reserve - 1, scn.GetDSReserveDeckCount());
        Settle(scn);
        assertEquals(top, scn.gameState().getReserveDeck(VirtualTableScenario.DS).get(0));
    }

    @Test
    public void RukhMayDeclineToPeek() {
        var scn = Flip("blaster");
        int hand = scn.GetDSHandCount();
        PassUntil(scn, VirtualTableScenario.DS, scn.GetDSCard("rukh"), "Peek");
        scn.DSDecline();
        Settle(scn);
        assertEquals(hand, scn.GetDSHandCount());
    }

    @Test
    public void RukhMayNotPeekWhenShadowCollectiveFlipsUnlessArmedWithBlaster() {
        for (String weapon : new String[]{null, "saber"}) {
            var scn = Flip(weapon);
            assertFalse(OfferedUntil(scn, VirtualTableScenario.DS, scn.GetDSCard("rukh"), "Peek", () -> scn.AwaitingLSDeployPhaseActions() || scn.AwaitingDSDeployPhaseActions() || scn.GetCurrentPhase() != Phase.DEPLOY));
        }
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

    private boolean ImmuneTo(VirtualTableScenario scn, PhysicalCardImpl card, String title) {
        return scn.game().getModifiersQuerying().isImmuneToCardTitle(scn.gameState(), card, title);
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
