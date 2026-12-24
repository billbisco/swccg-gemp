package com.gempukku.swccgo.cards.set225.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.function.BooleanSupplier;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_225_002_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("trooper", "1_28");
                    put("celebration", "7_55"); // Cloud City Celebration
                    put("celebration2", "7_77"); // Tatooine Celebration
                    put("kanan", "217_38"); // Kanan Jarrus, Jedi Knight (peeks at your Used Pile)
                    put("momaw", "1_20");
                    put("tibrin", "6_87");
                    put("luke", "9_24");
                }},
                new HashMap<>() {{
                    put("points", "225_2");
                    put("ghhhk", "2_132");
                    put("scan", "2_120"); // Hyperwave Scan
                    put("storm", "1_194");
                    put("vader", "1_168");
                    put("motti", "1_164");
                    put("droids", "1_259"); // Look Sir, Droids (you search the opponent's Used Pile)
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void BlastPointsStatsAreCorrect() {
        /**
         * Title: Blast Points
         * Side: Dark
         * Type: Interrupt
         * Subtype: USED
         * Uniqueness: UNIQUE
         * Destiny: 5
         * Icons: Interrupt, Special Edition, Virtual Set 25
         * Set: Virtual Set 25
         * Lore: 'Only Imperial stormtroopers are so precise.'
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("points").getBlueprint();

        assertEquals("Blast Points", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals("'Only Imperial stormtroopers are so precise.'", card.getLore());
        assertEquals(ExpansionSet.SET_25, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.SPECIAL_EDITION);
            add(Icon.VIRTUAL_SET_25);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    @Test
    public void BlastPointsTakesGhhhkOrHyperwaveScanIntoHandFromReserveDeck() {
        var scn = Start();
        scn.MoveCardsToDSHand(scn.GetDSCard("points"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("ghhhk"), scn.GetDSCard("scan"), scn.GetDSCard("storm"));
        scn.DSPlayCard(scn.GetDSCard("points"));
        for (int i = 0; i < 10 && !DSMayChoose(scn, "ghhhk"); i++) Step(scn);
        assertTrue(DSMayChoose(scn, "scan"));
        assertTrue(DSOnlySees(scn, "storm"));
        scn.DSChooseCard(scn.GetDSCard("ghhhk"));
        Settle(scn);
        assertInHand(scn.GetDSCard("ghhhk"));
        assertInZone(Zone.USED_PILE, scn.GetDSCard("points"));
    }

    private VirtualTableScenario AfterBattle(String winner) {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("tibrin"));
        scn.AttachCardsTo(scn.GetLSCard("tibrin"), scn.GetLSCard("celebration"), scn.GetLSCard("celebration2"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), winner.equals("dark") ? scn.GetDSCard("vader") : scn.GetDSCard("storm"), winner.equals("dark") ? scn.GetLSCard("trooper") : scn.GetLSCard("luke"));
        scn.MoveCardsToDSHand(scn.GetDSCard("points"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(scn.GetDSStartingLocation());
        return scn;
    }

    @Test
    public void BlastPointsCancelsCelebrationIfYouJustWonBattle() {
        for (String name : List.of("celebration", "celebration2")) {
            var scn = AfterBattle("dark");
            String title = scn.GetLSCard(name).getTitle();
            PassUntil(scn, VirtualTableScenario.DS, scn.GetDSCard("points"), title);
            scn.DSPlayCard(scn.GetDSCard("points"), title);
            Pick(scn, VirtualTableScenario.DS, scn.GetLSCard(name));
            for (int i = 0; i < 20 && scn.GetLSCard(name).getZone() == Zone.ATTACHED; i++) Step(scn);
            assertInZone(Zone.LOST_PILE, scn.GetLSCard(name));
            assertEquals(Zone.ATTACHED, scn.GetLSCard(name.equals("celebration") ? "celebration2" : "celebration").getZone());
        }
    }

    @Test
    public void BlastPointsDoesNotCancelCelebrationIfYouLostBattle() {
        var scn = AfterBattle("light");
        assertFalse(OfferedUntil(scn, VirtualTableScenario.DS, scn.GetDSCard("points"), "Celebration", scn::AwaitingLSBattlePhaseActions));
    }

    @Test
    public void BlastPointsDoesNotPeekWhenYouLookedAtOpponentsUsedPile() {
        var scn = Start();
        scn.MoveCardsToDSHand(scn.GetDSCard("points"), scn.GetDSCard("droids"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSActivateForceCheat(2);
        scn.MoveCardsToTopOfLSUsedPile(scn.GetLSCard("momaw"), scn.GetLSCard("trooper"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSPlayCard(scn.GetDSCard("droids"), "Used Pile");
        assertFalse(OfferedUntil(scn, VirtualTableScenario.DS, scn.GetDSCard("points"), "Peek", scn::AwaitingLSDeployPhaseActions));
    }

    @Test
    public void BlastPointsPeeksAtTopTwoCardsOfReserveDeckIfOpponentJustLookedAtTheirUsedPile() {
        //test1: the top two cards; test2: one into hand
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("kanan"));
        scn.MoveCardsToDSHand(scn.GetDSCard("points"));
        scn.SkipToLSTurn(Phase.MOVE);
        scn.MoveCardsToTopOfLSUsedPile(scn.GetLSCard("momaw"), scn.GetLSCard("trooper"));
        scn.SkipToPhase(Phase.DRAW);
        scn.LSUseCardAction(scn.GetLSCard("kanan"), "Peek");
        scn.LSDismissRevealedCards();
        PassUntil(scn, VirtualTableScenario.DS, scn.GetDSCard("points"), "Peek");
        var first = scn.GetTopOfDSReserveDeck();
        var second = scn.GetDSReserveDeck().get(1);
        scn.DSPlayCard(scn.GetDSCard("points"), "Peek");
        for (int i = 0; i < 10 && !mayChoose(scn, VirtualTableScenario.DS, first); i++) Step(scn);
        assertEquals(2, scn.DSGetCardChoiceCount()); //test1
        scn.DSChooseCard(first);
        Settle(scn);
        assertInHand(first); //test2
        assertSame(second, scn.GetTopOfDSReserveDeck());
    }

    private boolean DSOnlySees(VirtualTableScenario scn, String card) {
        return !mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard(card))
                && scn.GetADParamAsList(VirtualTableScenario.DS, "blueprintId").contains(scn.GetDSCard(card).getBlueprintId(true));
    }

    private boolean DSMayChoose(VirtualTableScenario scn, String card) {
        return mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard(card));
    }

    private void Pick(VirtualTableScenario scn, String player, PhysicalCardImpl card) {
        for (int i = 0; i < 40 && !mayChoose(scn, player, card); i++) Step(scn);
        if (player.equals(VirtualTableScenario.LS)) scn.LSChooseCard(card);
        else scn.DSChooseCard(card);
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
