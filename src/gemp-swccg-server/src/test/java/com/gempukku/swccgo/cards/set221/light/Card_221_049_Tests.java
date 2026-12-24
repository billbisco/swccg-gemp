package com.gempukku.swccgo.cards.set221.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.effects.RetrieveForceEffect;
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

public class Card_221_049_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("peace", "221_49");
                    put("dagobah", "4_84"); // Dagobah
                    put("training", "4_88"); // Dagobah: Training Area
                    put("bog", "4_85"); // Dagobah: Bog Clearing
                    put("swamp", "4_87"); // Dagobah: Swamp
                    put("son", "4_1"); // Son Of Skywalker ([Dagobah], ability 5)
                    put("obiwan", "1_21"); // Obi-Wan Kenobi (mentor)
                    put("leia", "8_8"); // Daughter Of Skywalker (may deploy to Dagobah, not a [Dagobah] card)
                    put("test1", "4_77"); // Great Warrior
                    put("test2", "4_75"); // A Jedi's Strength
                    put("test4", "4_79"); // Size Matters Not
                    put("wings", "12_61"); // Might Of The Republic
                    put("lost1", "1_72");
                    put("lost2", "1_74");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("alter", "1_234");
                    put("st1", "1_194");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void AtPeaceStatsAreCorrect() {
        /**
         * Title: At Peace
         * Side: Light
         * Type: Effect
         * Subtype: NORMAL
         * Uniqueness: UNIQUE
         * Destiny: 3
         * Icons: Effect, Dagobah, Special Edition, Virtual Set 21
         * Keywords: Deploys On Location
         * Set: Virtual Set 21
         * Lore: To recover from the strenuous Jedi training routine and revitalize the mind and body, an apprentice must rest to be calm and at peace.
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("peace").getBlueprint();

        assertEquals("At Peace", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals("To recover from the strenuous Jedi training routine and revitalize the mind and body, an apprentice must rest to be calm and at peace.", card.getLore());
        assertEquals(ExpansionSet.SET_21, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.DAGOBAH);
            add(Icon.SPECIAL_EDITION);
            add(Icon.VIRTUAL_SET_21);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_LOCATION);
        }});
    }

    private VirtualTableScenario Start(boolean withEffect) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("dagobah"));
        for (String site : List.of("training", "bog", "swamp")) scn.MoveLocationToTable(scn.GetLSCard(site));
        if (withEffect) scn.AttachCardsTo(scn.GetLSCard("dagobah"), scn.GetLSCard("peace"));
        return scn;
    }

    @Test
    public void AtPeaceDeploysOnDagobahSystem() {
        var scn = Start(false);
        scn.MoveCardsToLSHand(scn.GetLSCard("peace"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(scn.GetLSCard("peace"));
        assertTrue(scn.LSHasCardChoicesNotAvailable(scn.GetLSCard("training"), scn.GetLSStartingLocation()));
        scn.LSChooseCard(scn.GetLSCard("dagobah"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("dagobah"), scn.GetLSCard("peace")));
    }

    private int LostPileAfterRetrieval(boolean withEffect, boolean light) {
        var scn = Start(withEffect);
        String player = light ? VirtualTableScenario.LS : VirtualTableScenario.DS;
        if (light) scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("lost1"), scn.GetLSCard("lost2"));
        else scn.MoveCardsToTopOfDSLostPile(scn.GetDSCard("st1"), scn.GetDSCard("vader"));
        StepTo(scn, player, Phase.CONTROL);
        var source = light ? scn.GetLSCard("wings") : scn.GetDSCard("alter");
        scn.ExecuteAdHocEffect(player, source, new RetrieveForceEffect(new TopLevelGameTextAction(source, 1), player, 1));
        for (int i = 0; i < 12 && !(light ? scn.AwaitingDSControlPhaseActions() : scn.AwaitingLSControlPhaseActions()); i++) Step(scn);
        return light ? scn.GetLSLostPileCount() : scn.GetDSLostPileCount();
    }

    @Test
    public void AtPeaceCancelsYourForceRetrieval() {
        //test1: yours; test2: not without this Effect; test3: not opponent's
        assertEquals(2, LostPileAfterRetrieval(true, true)); //test1
        assertEquals(1, LostPileAfterRetrieval(false, true)); //test2
        assertEquals(1, LostPileAfterRetrieval(true, false)); //test3
    }

    private int DeployCost(boolean withEffect, String card, String site) {
        var scn = Start(withEffect);
        scn.MoveCardsToLSHand(scn.GetLSCard(card));
        scn.SkipToLSTurn();
        scn.LSActivateForceCheat(8);
        scn.SkipToPhase(Phase.DEPLOY);
        int before = scn.GetLSForcePileCount();
        scn.LSDeployCard(scn.GetLSCard(card));
        scn.LSChooseCard(site == null ? scn.GetLSStartingLocation() : scn.GetLSCard(site));
        scn.PassAllResponses();
        assertInZone(Zone.AT_LOCATION, scn.GetLSCard(card));
        return before - scn.GetLSForcePileCount();
    }

    @Test
    public void AtPeaceMakesYourDagobahCharactersDeployMinusOneToDagobah() {
        //test1: [Dagobah] character to Dagobah; test2: to another planet; test3: another character
        assertEquals(DeployCost(false, "son", "training") - 1, DeployCost(true, "son", "training")); //test1
        assertEquals(DeployCost(false, "son", null), DeployCost(true, "son", null)); //test2
        assertEquals(DeployCost(false, "leia", "training"), DeployCost(true, "leia", "training")); //test3
    }

    private void Target(VirtualTableScenario scn, String name, String mentor) {
        var test = scn.GetLSCard(name);
        test.setTargetedCard(TargetId.JEDI_TEST_MENTOR, null, scn.GetLSCard(mentor), Filters.sameCardId(scn.GetLSCard(mentor)));
        test.setTargetedCard(TargetId.JEDI_TEST_APPRENTICE, null, scn.GetLSCard("son"), Filters.sameCardId(scn.GetLSCard("son")));
    }

    private boolean CompletesFirstJediTest(boolean withEffect) {
        //destiny 7 and ability 5 are not more than 12
        var scn = Start(withEffect);
        var test1 = scn.GetLSCard("test1");
        scn.MoveCardsToLocation(scn.GetLSCard("training"), scn.GetLSCard("son"), scn.GetLSCard("obiwan"));
        scn.AttachCardsTo(scn.GetLSCard("training"), test1);
        Target(scn, "test1", "obiwan");
        scn.SkipToLSTurn(Phase.ACTIVATE);
        scn.LSActivateMaxForceAndPass();
        PassUntil(scn, VirtualTableScenario.LS, test1, "Attempt Jedi Test #1");
        scn.PrepareLSDestiny(7);
        scn.LSUseCardAction(test1, "Attempt Jedi Test #1");
        for (int i = 0; i < 30 && !scn.AwaitingLSControlPhaseActions(); i++) Step(scn);
        return test1.getJediTestStatus() == JediTestStatus.COMPLETED;
    }

    @Test
    public void AtPeaceAddsOneToYourTrainingDestiny() {
        assertTrue(CompletesFirstJediTest(true));
        assertFalse(CompletesFirstJediTest(false));
    }

    private boolean OpponentMayMoveSecondJediTest(boolean withEffect) {
        var scn = Start(withEffect);
        var test2 = scn.GetLSCard("test2");
        scn.MoveCardsToLocation(scn.GetLSCard("bog"), scn.GetLSCard("son"), scn.GetLSCard("obiwan"));
        scn.AttachCardsTo(scn.GetLSCard("bog"), test2);
        Target(scn, "test2", "obiwan");
        StepTo(scn, VirtualTableScenario.LS, Phase.BATTLE);
        for (int i = 0; i < 12 && !scn.AwaitingLSMovePhaseActions(); i++) {
            if (Offered(scn, VirtualTableScenario.DS, test2, "Relocate")) return true;
            Step(scn);
        }
        assertTrue(scn.AwaitingLSMovePhaseActions());
        return false;
    }

    @Test
    public void AtPeaceKeepsSecondJediTestFromMoving() {
        assertFalse(OpponentMayMoveSecondJediTest(true));
        assertTrue(OpponentMayMoveSecondJediTest(false));
    }

    private int CostOfFourthJediTestSearch(boolean withEffect) {
        var scn = Start(withEffect);
        var test4 = scn.GetLSCard("test4");
        scn.MoveCardsToLocation(scn.GetLSCard("training"), scn.GetLSCard("son"), scn.GetLSCard("obiwan"));
        Target(scn, "test4", "obiwan");
        scn.AttachCardsTo(scn.GetLSCard("son"), test4);
        test4.setJediTestStatus(JediTestStatus.COMPLETED);
        StepTo(scn, VirtualTableScenario.LS, Phase.CONTROL);
        int before = scn.GetLSForcePileCount();
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("lost1"));
        scn.LSUseCardAction(test4, "Take card into hand");
        for (int i = 0; i < 12 && !scn.AwaitingDSControlPhaseActions(); i++) {
            if (mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard("lost1"))) scn.LSChooseCard(scn.GetLSCard("lost1"));
            else Step(scn);
        }
        assertInHand(scn.GetLSCard("lost1"));
        return before - scn.GetLSForcePileCount();
    }

    @Test
    public void AtPeaceLetsFourthJediTestSearchForFree() {
        assertEquals(0, CostOfFourthJediTestSearch(true));
        assertEquals(2, CostOfFourthJediTestSearch(false));
    }

    @Test
    public void AtPeaceIsImmuneToAlter() {
        var scn = Start(true);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"));
        scn.MoveCardsToDSHand(scn.GetDSCard("alter"));
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("alter")));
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

    private void PassUntil(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        for (int i = 0; i < 40 && !Offered(scn, player, card, text); i++) {
            Step(scn);
        }
        assertTrue(Offered(scn, player, card, text));
    }
}
