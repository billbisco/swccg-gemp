package com.gempukku.swccgo.cards.set601.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.function.BooleanSupplier;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_601_096_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("han", "1_11");
                    put("dodge", "5_45"); // Dodge
                    put("tauntaun", "3_70"); // Tauntaun (may 'react' from a battle)
                    put("wolfman", "1_30"); // Shistavanen Wolfman (may 'react' to an adjacent site)
                    put("trooper", "1_28");
                    put("thrown", "12_49"); // Thrown Back (removes cards at random)
                    put("grimtaash", "2_49"); // Grimtaash
                    put("pile", "4_39"); // Stone Pile (removes cards at random)
                    put("swamp", "4_87"); // Dagobah: Swamp
                    put("trench", "3_63"); // Hoth: Snow Trench
                    put("perimeter", "3_56"); // Hoth: Defensive Perimeter
                }},
                new HashMap<>() {{
                    put("stop", "601_96");
                    put("feet", "3_117"); // Cold Feet
                    put("back", "3_126"); // He Hasn't Come Back Yet
                    put("storm", "3_104"); // Ice Storm
                    put("guard", "1_194");
                    put("vader", "1_168");
                    put("walker", "3_156");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void StopMotionStatsAreCorrect() {
        /**
         * Title: Stop Motion
         * Side: Dark
         * Type: Interrupt
         * Subtype: USED
         * Uniqueness: UNRESTRICTED
         * Destiny: 6
         * Icons: Interrupt, Hoth, Legacy Block 2
         * Set: Virtual Block 2
         * Lore: 'Your tauntaun'll freeze before you reach the first marker.'
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("stop").getBlueprint();

        assertEquals("Stop Motion", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        assertEquals(6, card.getDestiny(), scn.epsilon);
        assertEquals("'Your tauntaun'll freeze before you reach the first marker.'", card.getLore());
        assertEquals(ExpansionSet.LEGACY, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.HOTH);
            add(Icon.LEGACY_BLOCK_2);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    @Test
    public void StopMotionTakesColdFeetHeHasntComeBackYetOrIceStormIntoHand() {
        for (String card : List.of("feet", "back", "storm")) {
            var scn = Start();
            scn.MoveCardsToHand(scn.GetDSCard("stop"));
            scn.SkipToPhase(Phase.CONTROL);
            scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("feet"), scn.GetDSCard("back"), scn.GetDSCard("storm"), scn.GetDSCard("vader"));
            scn.DSPlayCard(scn.GetDSCard("stop"), "Take a card");
            for (int i = 0; i < 10 && !mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard(card)); i++) Step(scn);
            assertTrue(DSOnlySees(scn, "vader"));
            scn.DSChooseCard(scn.GetDSCard(card));
            Settle(scn);
            assertInHand(scn.GetDSCard(card));
            assertInZone(Zone.USED_PILE, scn.GetDSCard("stop"));
        }
    }

    @Test
    public void StopMotionCancelsDodge() {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("trench"));
        scn.MoveLocationToTable(scn.GetLSCard("perimeter"));
        scn.MoveCardsToLocation(scn.GetLSCard("perimeter"), scn.GetLSCard("han"), scn.GetDSCard("vader"));
        scn.MoveCardsToHand(scn.GetDSCard("stop"), scn.GetLSCard("dodge"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.LSActivateForceCheat(3);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(scn.GetLSCard("perimeter"));
        PassUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("dodge"), "");
        scn.LSPlayCard(scn.GetLSCard("dodge"));
        Pick(scn, VirtualTableScenario.LS, scn.GetLSCard("han"));
        PassUntil(scn, VirtualTableScenario.DS, scn.GetDSCard("stop"), "Cancel");
        scn.DSPlayCard(scn.GetDSCard("stop"), "Cancel");
        for (int i = 0; i < 20 && !scn.AwaitingDSWeaponsSegmentActions(); i++) Step(scn);
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("dodge"));
        assertTrue(scn.IsParticipatingInBattle(scn.GetLSCard("han")));
    }

    private VirtualTableScenario HothBattle(String... reacting) {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("trench"));
        scn.MoveLocationToTable(scn.GetLSCard("perimeter"));
        scn.MoveCardsToLocation(scn.GetLSCard("perimeter"), scn.GetLSCard("trooper"), scn.GetDSCard("vader"));
        scn.MoveCardsToHand(scn.GetDSCard("stop"));
        for (String card : reacting) scn.MoveCardsToLocation(card.equals("tauntaun") ? scn.GetLSCard("perimeter") : scn.GetLSCard("trench"), scn.GetLSCard(card));
        if (reacting[0].equals("tauntaun")) scn.BoardAsPassenger(scn.GetLSCard("tauntaun"), scn.GetLSCard("han"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.LSActivateForceCheat(4);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(scn.GetLSCard("perimeter"));
        PassUntil(scn, VirtualTableScenario.LS, scn.GetLSCard(reacting[0]), "react");
        scn.LSUseCardAction(scn.GetLSCard(reacting[0]), "react");
        String to = reacting[0].equals("tauntaun") ? "trench" : "perimeter";
        for (int i = 0; i < 4 && LSMayChoose(scn, to); i++) scn.LSChooseCard(scn.GetLSCard(to));
        return scn;
    }

    @Test
    public void StopMotionCancelsOpponentsReactAwayFromBattle() {
        for (boolean cancel : new boolean[]{true, false}) {
            var scn = HothBattle("tauntaun");
            PassUntil(scn, VirtualTableScenario.DS, scn.GetDSCard("stop"), "Cancel 'react'");
            if (cancel) scn.DSPlayCard(scn.GetDSCard("stop"), "Cancel 'react'");
            else scn.DSPass();
            for (int i = 0; i < 20 && !scn.AwaitingDSWeaponsSegmentActions(); i++) Step(scn);
            assertAtLocation(cancel ? scn.GetLSCard("perimeter") : scn.GetLSCard("trench"), scn.GetLSCard("tauntaun"));
        }
    }

    @Test
    public void StopMotionDoesNotCancelReactToBattle() {
        var scn = HothBattle("wolfman");
        assertFalse(OfferedUntil(scn, VirtualTableScenario.DS, scn.GetDSCard("stop"), "Cancel", scn::AwaitingDSWeaponsSegmentActions));
        assertAtLocation(scn.GetLSCard("perimeter"), scn.GetLSCard("wolfman"));
    }

    private VirtualTableScenario BigHand() {
        var scn = Start();
        scn.MoveCardsToHand(scn.GetDSCard("stop"));
        scn.DrawCardsFromReserve(VirtualTableScenario.DS, 14 - scn.GetDSHandCount());
        return scn;
    }

    @Test
    public void StopMotionCancelsRandomRemovalOfCardsFromYourHand() {
        for (boolean cancel : new boolean[]{true, false}) {
            var scn = BigHand();
            scn.MoveCardsToSideOfTable(scn.GetLSCard("thrown"));
            scn.SkipToLSTurn(Phase.CONTROL);
            scn.LSActivateForceCheat(5);
            scn.SkipToPhase(Phase.MOVE);
            scn.LSUseCardAction(scn.GetLSCard("thrown"), "opponent's hand");
            PassUntil(scn, VirtualTableScenario.DS, scn.GetDSCard("stop"), "random removal");
            if (cancel) scn.DSPlayCard(scn.GetDSCard("stop"), "random removal");
            else scn.DSPass();
            Settle(scn);
            assertEquals(cancel ? 13 : 8, scn.GetDSHandCount());
        }
    }

    @Test
    public void StopMotionStopsStonePileTakingCardsFromYourHand() {
        for (boolean cancel : new boolean[]{true, false}) {
            var scn = BigHand();
            scn.MoveLocationToTable(scn.GetLSCard("swamp"));
            scn.MoveCardsToHand(scn.GetLSCard("pile"));
            LSReady(scn, 5);
            scn.LSDeployCard(scn.GetLSCard("pile"));
            for (int i = 0; i < 3 && LSMayChoose(scn, "swamp"); i++) scn.LSChooseCard(scn.GetLSCard("swamp"));
            PassUntil(scn, VirtualTableScenario.DS, scn.GetDSCard("stop"), "random removal");
            if (cancel) scn.DSPlayCard(scn.GetDSCard("stop"), "random removal");
            else scn.DSPass();
            Settle(scn);
            assertEquals(cancel ? 0 : 2, scn.GetStackedCards(scn.GetLSCard("pile")).size());
        }
    }

    @Test
    public void StopMotionDoesNotCancelRandomRemovalWithGrimtaash() {
        var scn = BigHand();
        scn.MoveCardsToHand(scn.GetLSCard("grimtaash"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSUseCardAction(scn.GetLSCard("grimtaash"), "Place random cards");
        assertFalse(OfferedUntil(scn, VirtualTableScenario.DS, scn.GetDSCard("stop"), "random removal", scn::AwaitingDSControlPhaseActions));
        assertEquals(8, scn.GetDSHandCount());
    }

    private boolean DSOnlySees(VirtualTableScenario scn, String card) {
        return !mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard(card))
                && scn.GetADParamAsList(VirtualTableScenario.DS, "blueprintId").contains(scn.GetDSCard(card).getBlueprintId(true));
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

    private boolean OfferedUntil(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text, BooleanSupplier end) {
        for (int i = 0; i < 100 && !end.getAsBoolean(); i++) {
            if (Offered(scn, player, card, text)) return true;
            Step(scn);
        }
        assertTrue(end.getAsBoolean());
        return false;
    }

    private void LSReady(VirtualTableScenario scn, int force) {
        scn.SkipToLSTurn();
        scn.SkipToPhase(Phase.CONTROL);
        scn.LSActivateForceCheat(force);
        scn.SkipToPhase(Phase.DEPLOY);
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
