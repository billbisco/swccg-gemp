package com.gempukku.swccgo.cards.set210.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_210_031_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("path", "210_31");
                    put("path2", "210_31");
                    put("vader", "1_168");
                    put("tarkin", "1_179");
                    put("cantina", "1_290"); // Tatooine: Cantina
                    put("storm", "1_194");
                    put("wasteland", "1_293"); // Tatooine: Jundland Wastes
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void TheDarkPathStatsAreCorrect() {
        /**
         * Title: The Dark Path
         * Side: Dark
         * Type: Effect
         * Subtype: NORMAL
         * Uniqueness: UNRESTRICTED
         * Destiny: 5
         * Icons: Effect, Dagobah, Virtual Set 10
         * Set: Virtual Set 10
         * Lore: 'If once you start down the dark path, forever will it dominate your destiny. Consume you it will, as it did Obi-Wan's apprentice.'
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("path").getBlueprint();

        assertEquals("The Dark Path", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals("'If once you start down the dark path, forever will it dominate your destiny. Consume you it will, as it did Obi-Wan's apprentice.'", card.getLore());
        assertEquals(ExpansionSet.SET_10, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.DAGOBAH);
            add(Icon.VIRTUAL_SET_10);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    private VirtualTableScenario Occupying(boolean both) {
        var scn = Start();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("path"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"));
        if (both) scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("tarkin"));
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSCard("storm"), scn.GetDSCard("cantina"), scn.GetDSCard("wasteland"));
        scn.SkipToPhase(Phase.CONTROL);
        return scn;
    }

    private void Stack(VirtualTableScenario scn) {
        scn.DSUseCardAction(scn.GetDSCard("path"), "Lost Pile");
        for (int i = 0; i < 10 && scn.DSGetCardChoiceCount() == 0; i++) Step(scn);
        scn.DSChooseCards(scn.GetDSStartingLocation(), scn.GetLSStartingLocation());
        Settle(scn);
    }

    @Test
    public void TheDarkPathDeploysOnTable() {
        var scn = Start();
        scn.MoveCardsToDSHand(scn.GetDSCard("path"));
        DSReady(scn, 3);
        scn.DSDeployCard(scn.GetDSCard("path"));
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetDSCard("path"));
    }

    @Test
    public void TheDarkPathStacksTopTwoCardsOfLostPileFaceDownAsHatredCards() {
        //test1: one card at each; test2: the top two; test3: face down 'Hatred' cards; test4: one more Dark Side icon at each
        var scn = Occupying(true);
        int here = scn.GetIconCount(scn.GetDSStartingLocation(), Icon.DARK_FORCE);
        int there = scn.GetIconCount(scn.GetLSStartingLocation(), Icon.DARK_FORCE);
        var top = scn.GetDSLostPile().get(0);
        var second = scn.GetDSLostPile().get(1);
        Stack(scn);
        assertEquals(1, scn.GetStackedCards(scn.GetDSStartingLocation()).size()); //test1
        assertEquals(1, scn.GetStackedCards(scn.GetLSStartingLocation()).size());
        assertEquals(1, scn.GetDSLostPileCount()); //test2
        assertEquals(Zone.STACKED_FACE_DOWN, top.getZone()); //test3
        assertEquals(Zone.STACKED_FACE_DOWN, second.getZone());
        assertTrue(top.isHatredCard());
        assertTrue(second.isHatredCard());
        assertEquals(here + 1, scn.GetIconCount(scn.GetDSStartingLocation(), Icon.DARK_FORCE)); //test4
        assertEquals(there + 1, scn.GetIconCount(scn.GetLSStartingLocation(), Icon.DARK_FORCE));
    }

    @Test
    public void TheDarkPathStacksOncePerGameEvenWithSecondCopy() {
        var scn = Occupying(true);
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("path2"));
        Stack(scn);
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSCard("storm"), scn.GetDSCard("cantina"), scn.GetDSCard("wasteland"));
        StepTo(scn, VirtualTableScenario.LS, Phase.CONTROL);
        StepTo(scn, VirtualTableScenario.DS, Phase.CONTROL);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("path"), "Lost Pile"));
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("path2"), "Lost Pile"));
    }

    @Test
    public void TheDarkPathNeedsTwoBattlegroundSitesYouOccupy() {
        var scn = Occupying(true);
        assertTrue(scn.DSCardActionAvailable(scn.GetDSCard("path"), "Lost Pile"));
        scn = Occupying(false);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("path"), "Lost Pile"));
    }

    @Test
    public void TheDarkPathAddsOneIconHoweverManyHatredCardsAreAtSite() {
        //test1: two cards, one icon; test2: a card that is not a 'Hatred' card adds none
        var scn = Start();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("path"));
        int before = scn.GetIconCount(scn.GetDSStartingLocation(), Icon.DARK_FORCE);
        scn.StackCardsFaceDownOn(scn.GetDSStartingLocation(), scn.GetDSCard("storm"), scn.GetDSCard("cantina"));
        assertEquals(before, scn.GetIconCount(scn.GetDSStartingLocation(), Icon.DARK_FORCE)); //test2
        scn.GetDSCard("storm").setHatredCard(true);
        scn.GetDSCard("cantina").setHatredCard(true);
        assertEquals(before + 1, scn.GetIconCount(scn.GetDSStartingLocation(), Icon.DARK_FORCE)); //test1
    }

    @Test
    public void TheDarkPathIsImmuneToAlter() {
        var scn = Start();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("path"));
        assertTrue(ImmuneTo(scn, scn.GetDSCard("path"), Title.Alter));
    }

    private boolean ImmuneTo(VirtualTableScenario scn, PhysicalCardImpl card, String title) {
        return scn.game().getModifiersQuerying().isImmuneToCardTitle(scn.gameState(), card, title);
    }

    private void Settle(VirtualTableScenario scn) {
        for (int i = 0; i < 60 && !scn.GetAwaitingDecision(scn.GetDecidingPlayer()).getText().contains("ction or Pass")
                && !scn.GetAwaitingDecision(scn.GetDecidingPlayer()).getText().contains("segment action"); i++) Step(scn);
    }

    private void DSReady(VirtualTableScenario scn, int force) {
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSActivateForceCheat(force);
        scn.SkipToPhase(Phase.DEPLOY);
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
