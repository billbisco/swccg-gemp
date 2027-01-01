package com.gempukku.swccgo.cards.set214.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_214_008_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("saber", "1_155");
                    put("jedi", "1_21");
                    put("han", "1_11");
                }},
                new HashMap<>() {{
                    put("palpatine", "214_8");
                    put("landing", "204_52"); // Jakku: Landing Site ([Episode VII], no Light Side icon)
                    put("village", "204_53"); // Jakku: Tuanul Village ([Episode VII], one Light Side icon)
                    put("throne", "214_4"); // Exegol: Sith Throne ([Episode VII], no Light Side icon)
                    put("ridge", "3_149"); // Hoth: North Ridge (no Light Side icon, no [Episode VII])
                    put("floater", "2_157"); // Mobquet A-1 Deluxe Floater
                    put("driver", "1_194");
                    put("trooper", "1_194");
                    put("card1", "1_194");
                    put("card2", "1_194");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void PalpatineEmperorReturnedStatsAreCorrect() {
        /**
         * Title: Palpatine, Emperor Returned
         * Side: Dark
         * Type: Dark Jedi Master, First Order
         * Uniqueness: UNIQUE
         * Destiny: 4
         * Deploy: 4
         * Power: 2
         * Ability: 7
         * Forfeit: 9
         * Icons: Dark Jedi Master, First Order, Episode Vii, Virtual Set 14
         * Keywords: Leader
         * Persona: Sidious
         * Set: Virtual Set 14
         * Lore: Leader.
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("palpatine").getBlueprint();

        assertEquals("Palpatine, Emperor Returned", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(7, card.getAbility(), scn.epsilon);
        assertEquals(9, card.getForfeit(), scn.epsilon);
        assertEquals("Leader.", card.getLore());
        assertTrue(card.hasPersona(Persona.SIDIOUS));
        assertEquals(ExpansionSet.SET_14, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DARK_JEDI_MASTER);
            add(CardType.FIRST_ORDER);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DARK_JEDI_MASTER);
            add(Icon.FIRST_ORDER);
            add(Icon.EPISODE_VII);
            add(Icon.VIRTUAL_SET_14);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.LEADER);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    private void AddLocations(VirtualTableScenario scn) {
        for (String site : new String[]{"landing", "village", "throne", "ridge"}) scn.MoveLocationToTable(scn.GetDSCard(site));
    }

    @Test
    public void PalpatineEmperorReturnedDeploysOnlyToEpisodeVIILocationWithoutLightSideIcon() {
        //test1: allowed; test2: with a Light Side icon; test3: not [Episode VII]; test4: other characters may deploy there
        var scn = Start();
        AddLocations(scn);
        scn.MoveCardsToDSHand(scn.GetDSCard("palpatine"), scn.GetDSCard("trooper"));
        scn.DSActivateForceCheat(6);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(scn.GetDSCard("trooper"));
        assertTrue(scn.DSHasCardChoicesAvailable(scn.GetDSCard("village"), scn.GetDSCard("ridge"))); //test4
        scn.DSChooseCard(scn.GetDSCard("village"));
        scn.PassAllResponses();
        scn.LSPass();
        scn.DSDeployCard(scn.GetDSCard("palpatine"));
        assertTrue(scn.DSHasCardChoicesAvailable(scn.GetDSCard("landing"), scn.GetDSCard("throne"))); //test1
        assertTrue(scn.DSHasCardChoiceNotAvailable(scn.GetDSCard("village"))); //test2
        assertTrue(scn.DSHasCardChoiceNotAvailable(scn.GetDSCard("ridge"))); //test3
    }

    @Test
    public void PalpatineEmperorReturnedMayNotMoveToLocationWithLightSideIcon() {
        //test1: he may not move to the adjacent site with a Light Side icon; test2: a trooper may
        var scn = Start();
        AddLocations(scn);
        scn.MoveCardsToLocation(scn.GetDSCard("landing"), scn.GetDSCard("palpatine"), scn.GetDSCard("trooper"));
        assertTrue(scn.IsAdjacentTo(scn.GetDSCard("landing"), scn.GetDSCard("village")));
        scn.SkipToPhase(Phase.MOVE);
        assertFalse(scn.DSMoveAvailable(scn.GetDSCard("palpatine"))); //test1
        assertTrue(scn.DSMoveAvailable(scn.GetDSCard("trooper"))); //test2
    }

    @Test
    public void PalpatineEmperorReturnedMayNotBeCarriedToLocationWithLightSideIcon() {
        //test1: vehicle with him aboard may not move there; test2: without him it may
        for (boolean aboard : new boolean[]{true, false}) {
            var scn = Start();
            AddLocations(scn);
            scn.MoveCardsToLocation(scn.GetDSCard("landing"), scn.GetDSCard("floater"));
            scn.BoardAsPilot(scn.GetDSCard("floater"), scn.GetDSCard("driver"));
            if (aboard) scn.BoardAsPassenger(scn.GetDSCard("floater"), scn.GetDSCard("palpatine"));
            scn.SkipToPhase(Phase.MOVE);
            assertEquals(!aboard, scn.DSMoveAvailable(scn.GetDSCard("floater")));
        }
    }

    @Test
    public void PalpatineEmperorReturnedDrawsBottomCardOfForcePileOncePerTurn() {
        //test1: bottom card, not the top one; test2: once per turn; test3: again next turn
        var scn = Start();
        AddLocations(scn);
        var palpatine = scn.GetDSCard("palpatine");
        scn.MoveCardsToLocation(scn.GetDSCard("landing"), palpatine);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DrainDSForcePileTo(0);
        scn.MoveCardsToTopOfDSForcePile(scn.GetDSCard("card1"));
        scn.MoveCardsToTopOfDSForcePile(scn.GetDSCard("card2"));
        scn.DSUseCardAction(palpatine, "Draw bottom card");
        scn.PassAllResponses();
        assertInHand(scn.GetDSCard("card1")); //test1
        assertEquals(1, scn.GetDSForcePileCount());
        scn.LSPass();
        assertTrue(scn.AwaitingDSControlPhaseActions());
        assertFalse(scn.DSCardActionAvailable(palpatine, "Draw bottom card")); //test2
        scn.SkipToLSTurn();
        scn.SkipToDSTurn(Phase.CONTROL);
        assertTrue(scn.DSCardActionAvailable(palpatine, "Draw bottom card")); //test3
    }

    private VirtualTableScenario LoseBattleAtLanding(VirtualTableScenario scn) {
        scn.MoveCardsToLocation(scn.GetDSCard("landing"), scn.GetDSCard("palpatine"), scn.GetLSCard("jedi"), scn.GetLSCard("luke"), scn.GetLSCard("han"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(scn.GetDSCard("landing"));
        for (int i = 0; i < 40 && !scn.AwaitingDSBattleDamagePayment(); i++) Step(scn);
        scn.DSChooseCard(scn.GetDSCard("palpatine"));
        return scn;
    }

    @Test
    public void PalpatineEmperorReturnedMayReturnToHandInsteadOfBeingLostOncePerGame() {
        //test1: returned to hand; test2: only once per game
        var scn = Start();
        AddLocations(scn);
        LoseBattleAtLanding(scn);
        PassUntil(scn, VirtualTableScenario.DS, scn.GetDSCard("palpatine"), "Return to hand");
        scn.DSUseCardAction(scn.GetDSCard("palpatine"), "Return to hand");
        scn.PassAllResponses();
        assertInHand(scn.GetDSCard("palpatine")); //test1
        StepTo(scn, VirtualTableScenario.DS, Phase.CONTROL);
        LoseBattleAtLanding(scn);
        for (int i = 0; i < 20 && scn.IsActiveBattle(); i++) {
            assertFalse(Offered(scn, VirtualTableScenario.DS, scn.GetDSCard("palpatine"), "Return to hand")); //test2
            Step(scn);
        }
        assertFalse(scn.CardsAtLocation(scn.GetDSCard("landing"), scn.GetDSCard("palpatine")));
    }

    @Test
    public void PalpatineEmperorReturnedIsLostIfReturnIsDeclined() {
        var scn = Start();
        AddLocations(scn);
        LoseBattleAtLanding(scn);
        PassUntil(scn, VirtualTableScenario.DS, scn.GetDSCard("palpatine"), "Return to hand");
        scn.DSPass();
        scn.PassAllResponses();
        assertEquals(Zone.TOP_OF_LOST_PILE, scn.GetDSCard("palpatine").getZone());
    }

    @Test
    public void PalpatineEmperorReturnedIsImmuneToAttrition() {
        var scn = Start();
        AddLocations(scn);
        scn.MoveCardsToLocation(scn.GetDSCard("landing"), scn.GetDSCard("palpatine"));
        assertEquals(Float.MAX_VALUE, AttritionImmunity(scn, scn.GetDSCard("palpatine")), scn.epsilon);
    }

    private float AttritionImmunity(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), card);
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
