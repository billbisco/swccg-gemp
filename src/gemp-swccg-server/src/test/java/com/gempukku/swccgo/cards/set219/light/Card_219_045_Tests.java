package com.gempukku.swccgo.cards.set219.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_219_045_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("ours", "219_45");
                    put("tower", "219_40"); // Lothal: Comm Tower
                    put("tarkintown", "219_42"); // Lothal: Tarkintown
                    put("momaw", "1_20");
                    put("luke", "1_19");
                    put("trooper", "1_28");
                    put("xwing", "1_146");
                    put("tibrin", "6_87");
                }},
                new HashMap<>() {{
                    put("capital", "219_12"); // Lothal: Capital City
                    put("destroyer", "1_302");
                    put("turbolaser", "1_323"); // Turbolaser Battery
                    put("beam", "2_115"); // Tractor Beam
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void ThisIsOurRebellionStatsAreCorrect() {
        /**
         * Title: This Is Our Rebellion
         * Side: Light
         * Type: Interrupt
         * Subtype: USED
         * Uniqueness: UNIQUE
         * Destiny: 5
         * Icons: Interrupt, Virtual Set 19
         * Set: Virtual Set 19
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("ours").getBlueprint();

        assertEquals("This Is Our Rebellion", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(ExpansionSet.SET_19, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.VIRTUAL_SET_19);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    private VirtualTableScenario Sites(int yours) {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetDSCard("capital"));
        if (yours > 0) scn.MoveLocationToTable(scn.GetLSCard("tower"));
        if (yours > 1) scn.MoveLocationToTable(scn.GetLSCard("tarkintown"));
        scn.MoveCardsToLSHand(scn.GetLSCard("ours"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("momaw"), scn.GetLSCard("luke"), scn.GetLSCard("trooper"));
        return scn;
    }

    @Test
    public void ThisIsOurRebellionPeeksAtOneCardForEachOfYourLothalSitesAndTakesOneIntoHand() {
        //test1: up to 2 with two of your sites; test2: only those cards; test3: one into hand; test4: Used Interrupt
        var scn = Sites(2);
        var third = scn.GetLSReserveDeck().get(2);
        var top = (PhysicalCardImpl) scn.GetLSReserveDeck().get(0);
        scn.LSPlayCard(scn.GetLSCard("ours"));
        for (int i = 0; i < 10 && !scn.LSDecisionAvailable("number of cards"); i++) Step(scn);
        assertEquals(2, scn.LSGetChoiceMax()); //test1
        scn.LSDecided(2);
        for (int i = 0; i < 10 && !mayChoose(scn, VirtualTableScenario.LS, top); i++) Step(scn);
        assertFalse(scn.LSGetCardChoices().contains(String.valueOf(third.getCardId()))); //test2
        assertEquals(2, scn.LSGetCardChoiceCount());
        scn.LSChooseCard(top);
        Settle(scn);
        assertInHand(top); //test3
        assertInZone(Zone.USED_PILE, scn.GetLSCard("ours")); //test4
    }

    @Test
    public void ThisIsOurRebellionNeedsYourLothalSite() {
        var scn = Sites(0);
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("ours")));
        scn = Sites(1);
        assertTrue(scn.LSCardPlayAvailable(scn.GetLSCard("ours")));
    }

    private VirtualTableScenario Space(boolean weapon) {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("tibrin"));
        scn.MoveCardsToLocation(scn.GetLSCard("tibrin"), scn.GetLSCard("xwing"), scn.GetDSCard("destroyer"));
        scn.AttachCardsTo(scn.GetDSCard("destroyer"), weapon ? scn.GetDSCard("turbolaser") : scn.GetDSCard("beam"));
        scn.MoveCardsToLSHand(scn.GetLSCard("ours"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSActivateForceCheat(6);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetLSCard("tibrin"));
        return scn;
    }

    @Test
    public void ThisIsOurRebellionCancelsWeaponTargetingYourStarship() {
        var scn = Space(true);
        scn.DSUseCardAction(scn.GetDSCard("turbolaser"), "Fire");
        Pick(scn, VirtualTableScenario.DS, scn.GetLSCard("xwing"));
        PassUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("ours"), "Cancel weapon");
        scn.LSPlayCard(scn.GetLSCard("ours"), "Cancel weapon");
        for (int i = 0; i < 30 && !scn.AwaitingLSWeaponsSegmentActions(); i++) Step(scn);
        assertFalse(scn.GetLSCard("xwing").isHit());
        assertInZone(Zone.USED_PILE, scn.GetLSCard("ours"));
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("turbolaser"), "Fire"));
    }

    @Test
    public void ThisIsOurRebellionCancelsTractorBeamTargetingYourStarship() {
        var scn = Space(false);
        for (int i = 0; i < 60 && !Offered(scn, VirtualTableScenario.LS, scn.GetLSCard("ours"), "Cancel tractor beam"); i++) {
            if (Offered(scn, VirtualTableScenario.DS, scn.GetDSCard("beam"), "")) scn.DSUseCardAction(scn.GetDSCard("beam"));
            else if (mayChoose(scn, VirtualTableScenario.DS, scn.GetLSCard("xwing"))) scn.DSChooseCard(scn.GetLSCard("xwing"));
            else Step(scn);
        }
        scn.LSPlayCard(scn.GetLSCard("ours"), "Cancel tractor beam");
        Settle(scn);
        assertAtLocation(scn.GetLSCard("tibrin"), scn.GetLSCard("xwing"));
        assertInZone(Zone.USED_PILE, scn.GetLSCard("ours"));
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
