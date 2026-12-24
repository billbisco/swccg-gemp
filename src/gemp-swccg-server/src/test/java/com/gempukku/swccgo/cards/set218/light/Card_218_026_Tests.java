package com.gempukku.swccgo.cards.set218.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_218_026_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("ounee", "218_26");
                    put("luke", "1_19");
                    put("trooper", "1_28");
                    put("compactor", "1_125"); // Death Star: Trash Compactor (no battleground)
                    put("xwing", "1_146");
                    put("tibrin", "6_87");
                }},
                new HashMap<>() {{
                    put("ghhhk", "2_132");
                    put("barrier", "1_249"); // Imperial Barrier
                    put("storm", "1_194");
                    put("wrongturn", "1_232"); // Wrong Turn (your warriors are deploy +1)
                    put("im4", "7_181"); // IM4-099 (Rebels are deploy +2 to same site)
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void OuneeTaStatsAreCorrect() {
        /**
         * Title: Ounee Ta
         * Side: Light
         * Type: Effect
         * Subtype: NORMAL
         * Uniqueness: UNIQUE
         * Destiny: 4
         * Icons: Effect, Premium, Virtual Set 18
         * Keywords: Deploys On Site
         * Set: Virtual Set 18
         * Lore: Jabba's decadent behavior makes him susceptible to deception. Leia and Lando exploited this weakness, posing as Jabba's kind of scum.
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("ounee").getBlueprint();

        assertEquals("Ounee Ta", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals("Jabba's decadent behavior makes him susceptible to deception. Leia and Lando exploited this weakness, posing as Jabba's kind of scum.", card.getLore());
        assertEquals(ExpansionSet.SET_18, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.PREMIUM);
            add(Icon.VIRTUAL_SET_18);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_SITE);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    private VirtualTableScenario Deployed(boolean lostPile) {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("compactor"));
        scn.MoveLocationToTable(scn.GetLSCard("tibrin"));
        if (lostPile) scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("trooper"), scn.GetLSCard("luke"));
        scn.MoveCardsToLSHand(scn.GetLSCard("ounee"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(scn.GetLSCard("ounee"));
        assertTrue(scn.LSHasCardChoicesAvailable(scn.GetDSStartingLocation(), scn.GetLSStartingLocation()));
        assertTrue(scn.LSHasCardChoicesNotAvailable(scn.GetLSCard("compactor"), scn.GetLSCard("tibrin")));
        scn.LSChooseCard(scn.GetDSStartingLocation());
        return scn;
    }

    @Test
    public void OuneeTaDeploysOnBattlegroundSite() {
        var scn = Deployed(false);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetDSStartingLocation(), scn.GetLSCard("ounee")));
    }

    @Test
    public void OuneeTaTakesTopCardOfYourLostPileIntoHandWhenDeployedOrDeclines() {
        for (boolean take : new boolean[]{true, false}) {
            var scn = Deployed(true);
            var top = scn.GetTopOfLSLostPile();
            PassUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("ounee"), "Lost Pile");
            if (take) scn.LSUseCardAction(scn.GetLSCard("ounee"), "Lost Pile");
            Settle(scn);
            assertEquals(take ? Zone.HAND : Zone.TOP_OF_LOST_PILE, top.getZone());
        }
    }

    private VirtualTableScenario Table() {
        var scn = Start();
        scn.AttachCardsTo(scn.GetDSStartingLocation(), scn.GetLSCard("ounee"));
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSCard("ghhhk"), scn.GetDSCard("barrier"), scn.GetDSCard("storm"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPass();
        return scn;
    }

    private int CostOfLukeAtMarketplace(boolean ounee, String modifier) {
        var scn = Start();
        if (ounee) scn.AttachCardsTo(scn.GetDSStartingLocation(), scn.GetLSCard("ounee"));
        if (modifier.equals("wrongturn")) scn.MoveCardsToDSSideOfTable(scn.GetDSCard("wrongturn"));
        else scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("im4"), scn.GetDSCard("storm"));
        scn.MoveCardsToLSHand(scn.GetLSCard("luke"));
        LSReady(scn, 8);
        return LSPays(scn, "luke", scn.GetDSStartingLocation());
    }

    @Test
    public void OuneeTaStopsOpponentFromModifyingDeployCostOfYourCharactersDeployingHere() {
        for (String modifier : List.of("wrongturn", "im4")) {
            assertEquals(modifier.equals("im4") ? 3 + 2 : 3 + 1, CostOfLukeAtMarketplace(false, modifier));
            assertEquals(3, CostOfLukeAtMarketplace(true, modifier));
        }
    }

    @Test
    public void OuneeTaDoesNotProtectCharactersDeployingElsewhere() {
        var scn = Start();
        scn.AttachCardsTo(scn.GetDSStartingLocation(), scn.GetLSCard("ounee"));
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("wrongturn"));
        scn.MoveCardsToLSHand(scn.GetLSCard("luke"));
        LSReady(scn, 8);
        assertEquals(3 + 1, LSPays(scn, "luke", scn.GetLSStartingLocation()));
    }

    @Test
    public void OuneeTaPlacesInterruptExceptGhhhkFromOpponentsLostPileOutOfPlayOncePerGame() {
        //test1: an Interrupt, not Ghhhk; test2: out of play; test3: once per game
        var scn = Table();
        scn.LSUseCardAction(scn.GetLSCard("ounee"), "Place Interrupt");
        for (int i = 0; i < 10 && !mayChoose(scn, VirtualTableScenario.LS, scn.GetDSCard("barrier")); i++) Step(scn);
        assertFalse(mayChoose(scn, VirtualTableScenario.LS, scn.GetDSCard("ghhhk"))); //test1
        assertFalse(mayChoose(scn, VirtualTableScenario.LS, scn.GetDSCard("storm")));
        scn.LSChooseCard(scn.GetDSCard("barrier"));
        Settle(scn);
        assertInZone(Zone.OUT_OF_PLAY, scn.GetDSCard("barrier")); //test2
        StepTo(scn, VirtualTableScenario.LS, Phase.CONTROL);
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("ounee"), "Place Interrupt")); //test3
    }

    @Test
    public void OuneeTaIsImmuneToAlter() {
        var scn = Table();
        assertTrue(ImmuneTo(scn, scn.GetLSCard("ounee"), Title.Alter));
    }

    private boolean ImmuneTo(VirtualTableScenario scn, PhysicalCardImpl card, String title) {
        return scn.game().getModifiersQuerying().isImmuneToCardTitle(scn.gameState(), card, title);
    }

    private void Settle(VirtualTableScenario scn) {
        for (int i = 0; i < 60 && !scn.GetAwaitingDecision(scn.GetDecidingPlayer()).getText().contains("ction or Pass")
                && !scn.GetAwaitingDecision(scn.GetDecidingPlayer()).getText().contains("segment action"); i++) Step(scn);
    }

    private void LSReady(VirtualTableScenario scn, int force) {
        scn.SkipToLSTurn();
        scn.SkipToPhase(Phase.CONTROL);
        scn.LSActivateForceCheat(force);
        scn.SkipToPhase(Phase.DEPLOY);
    }

    private int LSPays(VirtualTableScenario scn, String card, PhysicalCardImpl target) {
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(scn.GetLSCard(card));
        scn.LSChooseCard(target);
        scn.PassAllResponses();
        return force - scn.GetLSForcePileCount();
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

    private void PassUntil(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        for (int i = 0; i < 100 && !Offered(scn, player, card, text); i++) {
            Step(scn);
        }
        assertTrue(Offered(scn, player, card, text));
    }
}
