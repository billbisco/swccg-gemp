package com.gempukku.swccgo.cards.set225.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_225_034_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("corvette", "1_140"); // Corellian Corvette
                    put("han", "1_11");
                    put("luke", "1_19");
                    put("leia", "1_17");
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("fleet", "225_34");
                    put("dqar", "211_19"); // D'Qar (parsec 5)
                    put("jakku", "204_51"); // Jakku (parsec 4)
                    put("kijimi", "214_6"); // Kijimi (parsec 6)
                    put("starkiller", "208_51"); // Starkiller Base (parsec 1)
                    put("yavin4", "1_296"); // Yavin 4 (parsec 4, not Episode VII)
                    put("supremacy", "225_27"); // Supremacy
                    put("destroyer", "1_302"); // Imperial-Class Star Destroyer
                    put("piett", "9_98"); // Admiral Piett
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void TrackedFleetStatsAreCorrect() {
        /**
         * Title: Tracked Fleet
         * Side: Dark
         * Type: Epic Event
         * Uniqueness: UNIQUE
         * Destiny: 0
         * Icons: Epic Event, Episode Vii, Virtual Set 25
         * Set: Virtual Set 25
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("fleet").getBlueprint();

        assertEquals("Tracked Fleet", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(ExpansionSet.SET_25, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EPIC_EVENT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EPIC_EVENT);
            add(Icon.EPISODE_VII);
            add(Icon.VIRTUAL_SET_25);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        for (String system : new String[]{"dqar", "jakku", "kijimi", "starkiller", "yavin4"}) scn.MoveLocationToTable(scn.GetDSCard(system));
        scn.AttachCardsTo(scn.GetDSCard("dqar"), scn.GetDSCard("fleet"));
        return scn;
    }

    @Test
    public void TrackedFleetMayNotDeployAfterStartOfGame() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("dqar"));
        scn.MoveCardsToDSHand(scn.GetDSCard("fleet"));
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("fleet")));
    }

    @Test
    public void TrackedFleetKeepsYouFromDeployingStarshipsHere() {
        var scn = Start();
        scn.MoveCardsToDSHand(scn.GetDSCard("destroyer"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSActivateForceCheat(12);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(scn.GetDSCard("destroyer"));
        assertTrue(scn.DSHasCardChoiceAvailable(scn.GetDSCard("jakku")));
        assertTrue(scn.DSHasCardChoiceNotAvailable(scn.GetDSCard("dqar")));
    }

    @Test
    public void TrackedFleetDoesNotKeepOpponentFromDeployingStarshipsHere() {
        var scn = Start();
        scn.MoveCardsToLSHand(scn.GetLSCard("corvette"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSActivateForceCheat(6);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.LSDeployCard(scn.GetLSCard("corvette"));
        assertTrue(scn.LSHasCardChoiceAvailable(scn.GetDSCard("dqar")));
    }

    private int CostToMove(String starship, String to) {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSCard("kijimi"), scn.GetDSCard(starship));
        if (starship.equals("supremacy")) scn.BoardAsPilot(scn.GetDSCard("supremacy"), scn.GetDSCard("piett"));
        scn.SkipToPhase(Phase.MOVE);
        int force = scn.GetDSForcePileCount();
        scn.DSMoveCard(scn.GetDSCard(starship), scn.GetDSCard(to));
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSCard(to), scn.GetDSCard(starship));
        return force - scn.GetDSForcePileCount();
    }

    @Test
    public void TrackedFleetLetsSupremacyMoveHereForFree() {
        assertEquals(0, CostToMove("supremacy", "dqar"));
        assertEquals(1, CostToMove("supremacy", "yavin4"));
        assertEquals(1, CostToMove("destroyer", "dqar"));
    }

    private void Relocate(VirtualTableScenario scn, String text, String from, String to) {
        StepTo(scn, VirtualTableScenario.LS, Phase.BATTLE);
        scn.LSPass();
        scn.DSPass();
        PassUntil(scn, VirtualTableScenario.LS, scn.GetDSCard("fleet"), text);
        scn.LSUseCardAction(scn.GetDSCard("fleet"), text);
        assertTrue(scn.LSHasCardChoiceNotAvailable(scn.GetDSCard(from)));
        assertEquals(from.equals("dqar"), scn.LSHasCardChoiceNotAvailable(scn.GetDSCard("starkiller"))); //4 parsecs from D'Qar, 3 from Jakku
        assertTrue(scn.LSHasCardChoiceNotAvailable(scn.GetDSCard("yavin4")));
        scn.LSChooseCard(scn.GetDSCard(to));
    }

    @Test
    public void TrackedFleetLetsOpponentStackThreeCardsToRelocateIt() {
        //test1: a card from hand; test2: the top card of Lost Pile; test3: once per move phase; test4: three times per game
        var scn = Start();
        var fleet = scn.GetDSCard("fleet");
        scn.MoveCardsToLSHand(scn.GetLSCard("han"), scn.GetLSCard("luke"));
        Relocate(scn, "Stack card from hand", "dqar", "jakku");
        scn.LSChooseCard(scn.GetLSCard("han"));
        scn.PassAllResponses();
        assertTrue(scn.IsStackedOn(fleet, scn.GetLSCard("han"))); //test1
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("jakku"), fleet));
        assertFalse(Offered(scn, VirtualTableScenario.LS, fleet, "Stack")); //test3
        StepTo(scn, VirtualTableScenario.DS, Phase.CONTROL);
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("trooper"), scn.GetLSCard("leia"));
        var top = scn.GetTopOfLSLostPile();
        Relocate(scn, "Stack card from Lost Pile", "jakku", "dqar");
        scn.PassAllResponses();
        assertTrue(scn.IsStackedOn(fleet, top)); //test2
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("dqar"), fleet));
        StepTo(scn, VirtualTableScenario.DS, Phase.CONTROL);
        Relocate(scn, "Stack card from hand", "dqar", "kijimi");
        scn.PassAllResponses();
        assertTrue(scn.IsStackedOn(fleet, scn.GetLSCard("luke")));
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("kijimi"), fleet));
        StepTo(scn, VirtualTableScenario.LS, Phase.CONTROL);
        for (int i = 0; i < 60 && scn.GetCurrentPhase() != Phase.DRAW; i++) {
            assertFalse(Offered(scn, VirtualTableScenario.LS, fleet, "Stack")); //test4
            Step(scn);
        }
        assertEquals(Phase.DRAW, scn.GetCurrentPhase());
    }

    private boolean AnnihilatedAfterOneRound(boolean lightThere) {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSCard("dqar"), scn.GetDSCard("destroyer"));
        if (lightThere) scn.MoveCardsToLocation(scn.GetDSCard("dqar"), scn.GetLSCard("corvette"));
        StepTo(scn, VirtualTableScenario.LS, Phase.DRAW);
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("dqar"), scn.GetDSCard("fleet")));
        StepTo(scn, VirtualTableScenario.DS, Phase.CONTROL);
        return scn.GetDSCard("fleet").getZone() == Zone.OUT_OF_PLAY;
    }

    @Test
    public void TrackedFleetIsAnnihilatedAtStartOfYourTurnIfYouControlThisSystem() {
        assertTrue(AnnihilatedAfterOneRound(false));
        assertFalse(AnnihilatedAfterOneRound(true));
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
