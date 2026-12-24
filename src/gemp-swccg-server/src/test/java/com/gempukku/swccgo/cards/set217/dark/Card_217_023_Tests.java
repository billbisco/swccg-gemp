package com.gempukku.swccgo.cards.set217.dark;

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
import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_217_023_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                    put("ben", "1_21"); // Obi-Wan Kenobi
                    put("trooper", "1_28"); // Rebel Trooper
                }},
                new HashMap<>() {{
                    put("card", "217_23");
                    put("revenge", "217_20"); // Revenge Of The Sith
                    put("lord", "208_35"); // Lord Sidious
                    put("lightning", "9_136"); // Force Lightning
                    put("vader", "1_168"); // Darth Vader (a Dark Jedi)
                    put("storm", "1_194"); // Stormtrooper
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void TragedyOfPlagueisStatsAreCorrect() {
        /**
         * Title: Tragedy Of Plagueis
         * Side: Dark
         * Type: Effect
         * Subtype: NORMAL
         * Uniqueness: UNIQUE
         * Destiny: 4
         * Icons: Effect, Episode I, Virtual Set 17
         * Set: Virtual Set 17
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Tragedy Of Plagueis", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(ExpansionSet.SET_17, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.EPISODE_I);
            add(Icon.VIRTUAL_SET_17);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Table(boolean tragedy, boolean revenge) {
        var scn = GetScenario();
        scn.MoveOutOfPlay(scn.GetDSCard("revenge"));
        scn.StartGame();
        if (tragedy) scn.MoveCardsToDSSideOfTable(scn.GetDSCard("card"));
        if (revenge) scn.MoveCardsToDSSideOfTable(scn.GetDSCard("revenge"));
        return scn;
    }

    private boolean MayPlayLightning(boolean tragedy, boolean revenge) {
        var scn = Table(tragedy, revenge);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("lord"), scn.GetLSCard("luke"));
        scn.MoveCardsToDSHand(scn.GetDSCard("lightning"));
        scn.SkipToPhase(Phase.CONTROL);
        return scn.DSCardPlayAvailable(scn.GetDSCard("lightning"));
    }

    @Test
    public void TragedyOfPlagueisLetsForceLightningTargetYourSidiousOnlyWithRevengeOfTheSithOnTable() {
        assertTrue(MayPlayLightning(true, true));
        assertFalse(MayPlayLightning(true, false));
        assertFalse(MayPlayLightning(false, true));
    }

    private boolean MayExclude(boolean tragedy, boolean revenge, boolean alone) {
        var scn = Table(tragedy, revenge);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("lord"), scn.GetLSCard("luke"));
        if (!alone) scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("storm"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(scn.GetDSStartingLocation());
        return OfferedUntil(scn, VirtualTableScenario.DS, scn.GetDSCard("lord"), "Exclude", () -> scn.DecisionAvailable(VirtualTableScenario.LS, "weapons segment action"));
    }

    @Test
    public void TragedyOfPlagueisLetsLordSidiousUseHisGameTextAsIfAloneOnlyWithRevengeOfTheSithOnTable() {
        //test1: not alone, with both cards on table; test2: not without Revenge Of The Sith; test3: not without this Effect; test4: alone he needs neither
        assertTrue(MayExclude(true, true, false)); //test1
        assertFalse(MayExclude(true, false, false)); //test2
        assertFalse(MayExclude(false, true, false)); //test3
        assertTrue(MayExclude(false, false, true)); //test4
    }

    private boolean MayRetrieve(String companion, boolean together) {
        var scn = Table(true, false);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("lord"));
        scn.MoveCardsToLocation(together ? scn.GetDSStartingLocation() : scn.GetLSStartingLocation(), scn.GetDSCard(companion));
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSFiller(1));
        scn.SkipToPhase(Phase.CONTROL);
        return scn.DSCardActionAvailable(scn.GetDSCard("card"), "Retrieve");
    }

    @Test
    public void TragedyOfPlagueisRetrievesOnlyIfSidiousWithDarkJedi() {
        assertTrue(MayRetrieve("vader", true));
        assertFalse(MayRetrieve("vader", false));
        assertFalse(MayRetrieve("storm", true));
    }

    @Test
    public void TragedyOfPlagueisRetrievesCharacterIntoHandOncePerGame() {
        //test1: a character, not another card; test2: into hand; test3: once per game
        var scn = Table(true, false);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("lord"), scn.GetDSCard("vader"));
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSCard("storm"), scn.GetDSCard("lightning"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSUseCardAction(scn.GetDSCard("card"), "Retrieve");
        for (int i = 0; i < 20 && !DSMayChoose(scn, "storm"); i++) Step(scn);
        assertFalse(DSMayChoose(scn, "lightning")); //test1
        scn.DSChooseCard(scn.GetDSCard("storm"));
        Settle(scn);
        assertInHand(scn.GetDSCard("storm")); //test2
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSCard("storm"));
        FreshDSTurn(scn, Phase.CONTROL);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card"), "Retrieve")); //test3
    }

    @Test
    public void TragedyOfPlagueisIsImmuneToAlter() {
        var scn = Table(true, false);
        assertTrue(ImmuneTo(scn, scn.GetDSCard("card"), Title.Alter));
    }

    private boolean DSMayChoose(VirtualTableScenario scn, String card) {
        return mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard(card));
    }

    private boolean ImmuneTo(VirtualTableScenario scn, PhysicalCardImpl card, String title) {
        return scn.game().getModifiersQuerying().isImmuneToCardTitle(scn.gameState(), card, title);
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

    private void FreshDSTurn(VirtualTableScenario scn, Phase phase) {
        StepTo(scn, VirtualTableScenario.LS, phase);
        StepTo(scn, VirtualTableScenario.DS, phase);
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

    private boolean Offered(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        var decision = scn.GetAwaitingDecision(player);
        return decision != null && decision.getDecisionParameters().containsKey("actionId") && scn.ActionAvailable(player, card, text);
    }
}
