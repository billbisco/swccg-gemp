package com.gempukku.swccgo.cards.set215.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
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

public class Card_215_003_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("threepio", "215_3");
                    put("artoo", "2_14"); // [A New Hope] R2-D2
                    put("artoopio", "203_11"); // R2-D2 without the icon
                    put("trooper", "1_28");
                    put("jess", "6_21"); // an alien
                    put("momaw", "1_20");
                    put("stairs", "1_133"); // Tatooine: Mos Eisley (exterior)
                }},
                new HashMap<>() {{
                    put("storm", "1_194");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void C3POSeeThreepioStatsAreCorrect() {
        /**
         * Title: C-3PO (See-Threepio)
         * Side: Light
         * Type: Droid
         * Uniqueness: UNIQUE
         * Destiny: 3
         * Deploy: 2
         * Power: 1
         * Forfeit: 4
         * Icons: Droid, Virtual Set 15
         * Persona: C3Po
         * Set: Virtual Set 15
         * Lore: Cybot Galactica 3PO human-cyborg relations droid. Fluent in over six million forms of communication. 112 years old. Has never been memory-wiped... as far as he knows.
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("threepio").getBlueprint();

        assertEquals("C-3PO (See-Threepio)", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        assertEquals("Cybot Galactica 3PO human-cyborg relations droid. Fluent in over six million forms of communication. 112 years old. Has never been memory-wiped... as far as he knows.", card.getLore());
        assertTrue(card.hasPersona(Persona.C3PO));
        assertEquals(ExpansionSet.SET_15, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DROID);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DROID);
            add(Icon.VIRTUAL_SET_15);
        }});
        scn.BlueprintModelTypeCheck(card, new ArrayList<>() {{
            add(ModelType.PROTOCOL);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    private VirtualTableScenario InHand(boolean card) {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("threepio"));
        if (card) scn.MoveCardsToLSHand(scn.GetLSCard("momaw"), scn.GetLSCard("jess"));
        return scn;
    }

    @Test
    public void C3POPlacesCardFromHandOnUsedPileToActivateOneForceOncePerTurn() {
        //test1: cost and gain; test2: once per turn, for either choice; test3: also during the opponent's turn
        var scn = InHand(true);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPass();
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(scn.GetLSCard("threepio"), "Activate");
        Pick(scn, VirtualTableScenario.LS, scn.GetLSCard("momaw"));
        Settle(scn);
        assertInZone(Zone.USED_PILE, scn.GetLSCard("momaw")); //test1, test3
        assertEquals(force + 1, scn.GetLSForcePileCount());
        scn.DSPass();
        assertTrue(scn.AwaitingLSControlPhaseActions());
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("threepio"), "Activate")); //test2
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("threepio"), "Upload"));
    }

    @Test
    public void C3PONeedsCardInHand() {
        var scn = InHand(false);
        scn.SkipToLSTurn(Phase.CONTROL);
        for (var card : new ArrayList<>(scn.GetLSHand())) scn.MoveCardsToBottomOfLSReserveDeck((PhysicalCardImpl) card);
        scn.LSPass();
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("threepio"), "Activate"));
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("threepio"), "Upload"));
    }

    @Test
    public void C3POTakesOnlyANewHopeR2D2IntoHand() {
        var scn = InHand(true);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("artoo"), scn.GetLSCard("artoopio"));
        scn.LSUseCardAction(scn.GetLSCard("threepio"), "Upload");
        Pick(scn, VirtualTableScenario.LS, scn.GetLSCard("momaw"));
        for (int i = 0; i < 10 && !LSMayChoose(scn, "artoo"); i++) Step(scn);
        assertTrue(LSOnlySees(scn, "artoopio"));
        scn.LSChooseCard(scn.GetLSCard("artoo"));
        Settle(scn);
        assertInHand(scn.GetLSCard("artoo"));
        assertInZone(Zone.USED_PILE, scn.GetLSCard("momaw"));
    }

    private int ForceLost(String companion, boolean interiorMobile, boolean use) {
        var scn = Start();
        var site = interiorMobile ? scn.GetLSStartingLocation() : scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard("threepio"));
        if (companion != null) scn.MoveCardsToLocation(site, scn.GetLSCard(companion));
        scn.SkipToLSTurn(Phase.CONTROL);
        int lost = scn.GetDSLostPileCount();
        if (use) {
            scn.LSUseCardAction(scn.GetLSCard("threepio"), "lose 1");
            Settle(scn);
            assertEquals(lost + 1, scn.GetDSLostPileCount());
        }
        StepTo(scn, VirtualTableScenario.LS, Phase.DEPLOY);
        return scn.GetDSLostPileCount() - lost;
    }

    @Test
    public void C3POMakesOpponentLoseOneForceDuringYourControlPhaseWithRebelAtInteriorMobileBattleground() {
        //test1: used or forgotten, once per control phase; test2: with an alien; test3: alone; test4: not an interior mobile site
        assertEquals(1, ForceLost("trooper", true, true)); //test1
        assertEquals(1, ForceLost("trooper", true, false));
        assertEquals(0, ForceLost("jess", true, false)); //test2
        assertEquals(0, ForceLost(null, true, false)); //test3
        assertEquals(0, ForceLost("trooper", false, false)); //test4
    }

    @Test
    public void C3POMakesOpponentLoseForceOnlyDuringYourOwnControlPhase() {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("threepio"), scn.GetLSCard("trooper"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("threepio"), "lose 1"));
        int lost = scn.GetDSLostPileCount();
        scn.SkipToPhase(Phase.DEPLOY);
        assertEquals(lost, scn.GetDSLostPileCount());
    }

    private boolean LSOnlySees(VirtualTableScenario scn, String card) {
        return !mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard(card))
                && scn.GetADParamAsList(VirtualTableScenario.LS, "blueprintId").contains(scn.GetLSCard(card).getBlueprintId(true));
    }

    private boolean LSMayChoose(VirtualTableScenario scn, String card) {
        return mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard(card));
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
