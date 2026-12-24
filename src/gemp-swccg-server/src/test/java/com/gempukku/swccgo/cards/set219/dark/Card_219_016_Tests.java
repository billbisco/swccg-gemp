package com.gempukku.swccgo.cards.set219.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.decisions.AwaitingDecisionType;
import com.gempukku.swccgo.logic.effects.LoseCardFromTableEffect;
import java.util.function.BooleanSupplier;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_219_016_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("claw", "4_11"); // Landing Claw
                    put("xwing", "1_146");
                    put("tibrin", "6_87");
                    put("nabrun1", "1_97");
                    put("luke", "1_19");
                    put("alterLS", "1_71");
                    put("obiwan", "1_21");
                }},
                new HashMap<>() {{
                    put("escape", "219_16");
                    put("lost1", "1_304");
                    put("lost2", "1_308");
                    put("elis", "1_243"); // Elis Helrot
                    put("barrier", "1_249");
                    put("st1", "1_194");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void NoEscapeStatsAreCorrect() {
        /**
         * Title: No Escape
         * Side: Dark
         * Type: Effect
         * Subtype: NORMAL
         * Uniqueness: UNIQUE
         * Destiny: 4
         * Icons: Effect, Premium, Virtual Set 19
         * Set: Virtual Set 19
         * Lore: Jabba's influence is not easily ignored. Neither are his voracious and vile appetites. Even Jedi soon learn this lesson.
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("escape").getBlueprint();

        assertEquals("No Escape", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals("Jabba's influence is not easily ignored. Neither are his voracious and vile appetites. Even Jedi soon learn this lesson.", card.getLore());
        assertEquals(ExpansionSet.SET_19, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.PREMIUM);
            add(Icon.VIRTUAL_SET_19);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start(boolean effectOnTable) {
        var scn = GetScenario();
        scn.StartGame();
        if (effectOnTable) scn.MoveCardsToDSSideOfTable(scn.GetDSCard("escape"));
        return scn;
    }

    private VirtualTableScenario Deploy(boolean lostPile) {
        var scn = Start(false);
        scn.MoveCardsToDSHand(scn.GetDSCard("escape"));
        if (lostPile) scn.MoveCardsToTopOfDSLostPile(scn.GetDSCard("lost1"), scn.GetDSCard("lost2"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(scn.GetDSCard("escape"));
        return scn;
    }

    @Test
    public void NoEscapeMayTakeTopCardOfLostPileIntoHandWhenDeployed() {
        //test1: the top card, if you want it; test2: declined; test3: nothing with an empty Lost Pile
        var scn = Deploy(true);
        var top = scn.GetTopOfDSLostPile();
        PassUntil(scn, VirtualTableScenario.DS, scn.GetDSCard("escape"), "Lost Pile");
        scn.DSUseCardAction(scn.GetDSCard("escape"), "Lost Pile");
        scn.PassAllResponses();
        assertInHand(top); //test1
        assertEquals(1, scn.GetDSLostPileCount());
        scn = Deploy(true);
        scn.PassAllResponses();
        assertEquals(2, scn.GetDSLostPileCount()); //test2
        scn = Deploy(false);
        assertFalse(OfferedUntil(scn, VirtualTableScenario.DS, scn.GetDSCard("escape"), "Lost Pile", scn::AwaitingLSDeployPhaseActions)); //test3
    }

    private void PlaceClawOutOfPlay(VirtualTableScenario scn) {
        var claw = scn.GetLSCard("claw");
        for (int i = 0; i < 10 && !(scn.GetLSLostPile().contains(claw) && mayChoose(scn, VirtualTableScenario.DS, claw)); i++) Step(scn);
        assertEquals(1, scn.DSGetChoiceMin());
        scn.DSChooseCard(claw);
        scn.PassAllResponses();
    }

    private VirtualTableScenario StartWithClaw() {
        var scn = Start(true);
        scn.MoveLocationToTable(scn.GetLSCard("tibrin"));
        scn.MoveCardsToLocation(scn.GetLSCard("tibrin"), scn.GetLSCard("xwing"));
        scn.AttachCardsTo(scn.GetLSCard("xwing"), scn.GetLSCard("claw"));
        return scn;
    }

    @Test
    public void NoEscapeMayCancelLandingClawDuringYourMovePhase() {
        //test1: only in your move phase; test2: canceled and placed out of play
        var scn = StartWithClaw();
        var escape = scn.GetDSCard("escape");
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.DSCardActionAvailable(escape)); //test1
        scn.SkipToPhase(Phase.MOVE);
        scn.DSUseCardAction(escape, "Cancel Landing Claw");
        if (mayChoose(scn, VirtualTableScenario.DS, scn.GetLSCard("claw"))) scn.DSChooseCard(scn.GetLSCard("claw"));
        PlaceClawOutOfPlay(scn);
        assertInZone(Zone.OUT_OF_PLAY, scn.GetLSCard("claw")); //test2
        assertAtLocation(scn.GetLSCard("tibrin"), scn.GetLSCard("xwing"));
    }

    @Test
    public void NoEscapeMayNotCancelLandingClawDuringOpponentsMovePhase() {
        var scn = StartWithClaw();
        scn.SkipToLSTurn(Phase.MOVE);
        scn.LSPass();
        assertFalse(Offered(scn, VirtualTableScenario.DS, scn.GetDSCard("escape"), ""));
    }

    @Test
    public void NoEscapePlacesJustLostLandingClawOutOfPlay() {
        //test1: lost for another reason; test2: another lost card stays in Lost Pile
        var scn = StartWithClaw();
        scn.SkipToPhase(Phase.CONTROL);
        MakeLost(scn, scn.GetLSCard("claw"));
        PlaceClawOutOfPlay(scn);
        scn.PassAllResponses();
        assertInZone(Zone.OUT_OF_PLAY, scn.GetLSCard("claw")); //test1
        scn = StartWithClaw();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"));
        scn.SkipToPhase(Phase.CONTROL);
        MakeLost(scn, scn.GetLSCard("luke"));
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("luke")); //test2
    }

    private void PlayTransport(VirtualTableScenario scn, String player, PhysicalCardImpl card, PhysicalCardImpl passenger, PhysicalCardImpl from, PhysicalCardImpl to) {
        if (player.equals(VirtualTableScenario.LS)) scn.LSPlayCard(card); else scn.DSPlayCard(card);
        for (int i = 0; i < 40 && scn.GetCurrentDecision() != null && !scn.DescribeDecision(scn.GetDecidingPlayer()).contains("action or Pass"); i++) {
            if (mayChoose(scn, player, passenger)) scn.ChooseCards(player, passenger);
            else if (mayChoose(scn, player, to)) scn.ChooseCards(player, to);
            else if (mayChoose(scn, player, from)) scn.ChooseCards(player, from);
            else Step(scn);
        }
    }

    private String PileAfterTransport(boolean effectOnTable, boolean light) {
        var scn = Start(effectOnTable);
        var from = scn.GetDSStartingLocation();
        var to = scn.GetLSStartingLocation();
        PhysicalCardImpl card = light ? scn.GetLSCard("nabrun1") : scn.GetDSCard("elis");
        PhysicalCardImpl rider = light ? scn.GetLSCard("luke") : scn.GetDSCard("st1");
        scn.MoveCardsToLocation(from, rider);
        scn.MoveCardsToHand(card);
        if (light) scn.SkipToLSTurn();
        scn.LSActivateForceCheat(8);
        scn.DSActivateForceCheat(8);
        scn.SkipToPhase(Phase.MOVE);
        PlayTransport(scn, light ? VirtualTableScenario.LS : VirtualTableScenario.DS, card, rider, from, to);
        return card.getZone().getHumanReadable();
    }

    @Test
    public void NoEscapeMakesNabrunLeidsAndElisHelrotLostInterrupts() {
        for (boolean light : new boolean[]{true, false}) {
            assertTrue(PileAfterTransport(false, light).contains("Used Pile"));
            assertTrue(PileAfterTransport(true, light).contains("Lost Pile"));
        }
    }

    @Test
    public void NoEscapeMakesNabrunLeidsAndElisHelrotUnique() {
        var scn = Start(false);
        var query = scn.game().getModifiersQuerying();
        assertEquals(Uniqueness.UNRESTRICTED, query.getUniqueness(scn.gameState(), scn.GetLSCard("nabrun1")));
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("escape"));
        assertEquals(Uniqueness.UNIQUE, query.getUniqueness(scn.gameState(), scn.GetLSCard("nabrun1")));
        assertEquals(Uniqueness.UNIQUE, query.getUniqueness(scn.gameState(), scn.GetDSCard("elis")));
        assertEquals(Uniqueness.UNRESTRICTED, query.getUniqueness(scn.gameState(), scn.GetDSCard("barrier")));
    }

    @Test
    public void NoEscapeIsImmuneToAlter() {
        var scn = Start(true);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("obiwan"));
        scn.MoveCardsToLSHand(scn.GetLSCard("alterLS"));
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("alterLS")));
    }

    private void MakeLost(VirtualTableScenario scn, PhysicalCardImpl card) {
        String decider = scn.GetDecidingPlayer();
        scn.ExecuteAdHocEffect(decider, card, new LoseCardFromTableEffect(new TopLevelGameTextAction(card, decider, card.getCardId()), card));
    }

    private boolean OfferedUntil(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text, BooleanSupplier end) {
        for (int i = 0; i < 40 && !end.getAsBoolean(); i++) {
            if (Offered(scn, player, card, text)) return true;
            Step(scn);
        }
        assertTrue(end.getAsBoolean());
        return false;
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
        else if (scn.GetAwaitingDecision(decider).getDecisionType() == AwaitingDecisionType.MULTIPLE_CHOICE) scn.PlayerDecided(decider, "0");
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
