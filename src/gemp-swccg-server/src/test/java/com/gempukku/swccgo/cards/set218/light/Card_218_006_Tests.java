package com.gempukku.swccgo.cards.set218.light;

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

public class Card_218_006_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("seat", "218_6");
                    put("council", "12_76"); // Coruscant: Jedi Council Chamber
                    put("anakin", "200_2"); // Anakin Skywalker, Padawan Learner
                    put("luke", "1_19");
                    put("momaw", "1_20");
                    put("home", "1_133"); // Tatooine: Mos Eisley
                }},
                new HashMap<>() {{
                    put("storm", "1_194");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void TakeASeatYoungSkywalkerStatsAreCorrect() {
        /**
         * Title: Take A Seat, Young Skywalker
         * Side: Light
         * Type: Interrupt
         * Subtype: USED_OR_LOST
         * Uniqueness: RESTRICTED_2
         * Destiny: 4
         * Icons: Interrupt, Episode I, Virtual Set 18
         * Set: Virtual Set 18
         * Lore: A Jedi seeks nonviolent solutions to problems, but may fight to preserve the existence of life. An apprentice must learn which battles to fight and which to avoid.
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("seat").getBlueprint();

        assertEquals("Take A Seat, Young Skywalker", card.getTitle());
        assertEquals(Uniqueness.RESTRICTED_2, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(CardSubtype.USED_OR_LOST, card.getCardSubtype());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals("A Jedi seeks nonviolent solutions to problems, but may fight to preserve the existence of life. An apprentice must learn which battles to fight and which to avoid.", card.getLore());
        assertEquals(ExpansionSet.SET_18, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.EPISODE_I);
            add(Icon.VIRTUAL_SET_18);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    private VirtualTableScenario Hand(boolean other) {
        var scn = Start();
        scn.SkipToLSTurn();
        for (var card : new ArrayList<>(scn.GetLSHand())) scn.MoveCardsToBottomOfLSReserveDeck((PhysicalCardImpl) card);
        scn.MoveCardsToLSHand(scn.GetLSCard("seat"));
        if (other) scn.MoveCardsToLSHand(scn.GetLSCard("momaw"));
        return scn;
    }

    @Test
    public void TakeASeatYoungSkywalkerDeploysJediCouncilChamberFromReserveDeck() {
        //test1: only in your deploy phase; test2: deploys, Used Interrupt; test3: the revealed card stays in hand
        var scn = Hand(true);
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("seat"), "Deploy")); //test1
        scn.SkipToPhase(Phase.DEPLOY);
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("council"), scn.GetLSCard("home"));
        scn.LSPlayCard(scn.GetLSCard("seat"), "Deploy");
        for (int i = 0; i < 10 && !LSMayChoose(scn, "council"); i++) Step(scn);
        assertTrue(LSOnlySees(scn, "home"));
        scn.LSChooseCard(scn.GetLSCard("council"));
        Settle(scn);
        assertInZone(Zone.LOCATIONS, scn.GetLSCard("council")); //test2
        assertInZone(Zone.USED_PILE, scn.GetLSCard("seat"));
        assertInHand(scn.GetLSCard("momaw")); //test3
    }

    @Test
    public void TakeASeatYoungSkywalkerNeedsAnotherCardInHandToReveal() {
        var scn = Hand(false);
        scn.SkipToPhase(Phase.DEPLOY);
        assertEquals(1, scn.GetLSHandCount());
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("seat"), "Deploy"));
    }

    private boolean MayRelocate(String character, boolean council, Phase phase, String player) {
        var scn = Start();
        if (council) scn.MoveLocationToTable(scn.GetLSCard("council"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard(character));
        scn.MoveCardsToLSHand(scn.GetLSCard("seat"));
        StepTo(scn, player, phase);
        if (player.equals(VirtualTableScenario.DS)) scn.DSPass();
        return scn.LSCardPlayAvailable(scn.GetLSCard("seat"), "Relocate");
    }

    @Test
    public void TakeASeatYoungSkywalkerRelocatesOnlyAnakinDuringYourMovePhase() {
        assertTrue(MayRelocate("anakin", true, Phase.MOVE, VirtualTableScenario.LS));
        assertFalse(MayRelocate("luke", true, Phase.MOVE, VirtualTableScenario.LS));
        assertFalse(MayRelocate("anakin", false, Phase.MOVE, VirtualTableScenario.LS));
        assertFalse(MayRelocate("anakin", true, Phase.CONTROL, VirtualTableScenario.LS));
        assertFalse(MayRelocate("anakin", true, Phase.MOVE, VirtualTableScenario.DS));
    }

    @Test
    public void TakeASeatYoungSkywalkerRelocatesAnakinForFreeAsLostInterrupt() {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("council"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("anakin"));
        scn.MoveCardsToLSHand(scn.GetLSCard("seat"));
        StepTo(scn, VirtualTableScenario.LS, Phase.MOVE);
        int force = scn.GetLSForcePileCount();
        scn.LSPlayCard(scn.GetLSCard("seat"), "Relocate");
        Pick(scn, VirtualTableScenario.LS, scn.GetLSCard("anakin"));
        Pick(scn, VirtualTableScenario.LS, scn.GetLSCard("council"));
        Settle(scn);
        assertAtLocation(scn.GetLSCard("council"), scn.GetLSCard("anakin"));
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("seat"));
        assertEquals(force, scn.GetLSForcePileCount());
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
