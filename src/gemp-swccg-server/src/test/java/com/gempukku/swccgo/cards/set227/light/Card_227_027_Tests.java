package com.gempukku.swccgo.cards.set227.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.function.BooleanSupplier;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_227_027_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("crossfire", "227_27");
                    put("rogue", "3_66"); // Rogue 1 (T-47)
                    put("crawler", "1_150"); // Sandcrawler
                    put("luke", "1_19");
                    put("perimeter", "3_56"); // Hoth: Defensive Perimeter (3rd Marker)
                    put("ridge", "3_62"); // Hoth: North Ridge (4th Marker)
                    put("trooper", "1_28");
                    put("trooper2", "1_28");
                }},
                new HashMap<>() {{
                    put("storm", "1_194");
                    put("gun", "1_317"); // Imperial Blaster
                    put("eisley", "1_290"); // Tatooine: Cantina (two Light Side icons)
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void WatchThatCrossfireBoysStatsAreCorrect() {
        /**
         * Title: Watch That Crossfire, Boys
         * Side: Light
         * Type: Interrupt
         * Subtype: USED
         * Uniqueness: UNRESTRICTED
         * Destiny: 6
         * Icons: Interrupt, Virtual Set 27
         * Set: Virtual Set 27
         * Lore: Many pilots for the Rebellion learned their skills using modified T-47s and other airspeeders. Being able to weave in and out of combat has become second nature to them.
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("crossfire").getBlueprint();

        assertEquals("Watch That Crossfire, Boys", card.getTitle());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        assertEquals(6, card.getDestiny(), scn.epsilon);
        assertEquals("Many pilots for the Rebellion learned their skills using modified T-47s and other airspeeders. Being able to weave in and out of combat has become second nature to them.", card.getLore());
        assertEquals(ExpansionSet.SET_27, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.HOTH);
            add(Icon.VIRTUAL_SET_27);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    @Test
    public void WatchThatCrossfireBoysAddsTwoToPowerAndManeuverOfYourT47UntilEndOfTurn() {
        //test1: only your T-47; test2: +2 each; test3: only this turn
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("rogue"), scn.GetLSCard("crawler"));
        scn.BoardAsPilot(scn.GetLSCard("rogue"), scn.GetLSCard("luke"));
        scn.MoveCardsToLSHand(scn.GetLSCard("crossfire"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPass();
        int power = scn.GetPower(scn.GetLSCard("rogue"));
        scn.LSPlayCard(scn.GetLSCard("crossfire"));
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetLSCard("crawler"))); //test1
        Pick(scn, VirtualTableScenario.LS, scn.GetLSCard("rogue"));
        Settle(scn);
        assertEquals(power + 2, scn.GetPower(scn.GetLSCard("rogue"))); //test2
        assertEquals(4 + 2, scn.GetManeuver(scn.GetLSCard("rogue")));
        assertInZone(Zone.USED_PILE, scn.GetLSCard("crossfire"));
        StepTo(scn, VirtualTableScenario.LS, Phase.CONTROL);
        assertEquals(power, scn.GetPower(scn.GetLSCard("rogue"))); //test3
        assertEquals(4, scn.GetManeuver(scn.GetLSCard("rogue")));
    }

    @Test
    public void WatchThatCrossfireBoysMayAffectResultOfDestinyTargetingManeuver() {
        for (boolean play : new boolean[]{true, false}) {
            var scn = Start();
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("rogue"), scn.GetDSCard("storm"));
            scn.BoardAsPilot(scn.GetLSCard("rogue"), scn.GetLSCard("luke"));
            scn.AttachCardsTo(scn.GetDSCard("storm"), scn.GetDSCard("gun"));
            scn.MoveCardsToLSHand(scn.GetLSCard("crossfire"));
            scn.SkipToPhase(Phase.CONTROL);
            scn.DSActivateForceCheat(3);
            scn.SkipToPhase(Phase.BATTLE);
            scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
            scn.PrepareDSDestiny(5);
            scn.DSUseCardAction(scn.GetDSCard("gun"), "Fire");
            Pick(scn, VirtualTableScenario.DS, scn.GetLSCard("rogue"));
            PassUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("crossfire"), "Add 2");
            if (play) {
                scn.LSPlayCard(scn.GetLSCard("crossfire"), "Add 2");
                Pick(scn, VirtualTableScenario.LS, scn.GetLSCard("rogue"));
            }
            Settle(scn);
            assertEquals(!play, scn.GetLSCard("rogue").isHit());
        }
    }

    private VirtualTableScenario Drained(int markers) {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("perimeter"));
        scn.MoveLocationToTable(scn.GetLSCard("ridge"));
        scn.MoveLocationToTable(scn.GetDSCard("eisley"));
        if (markers > 0) scn.MoveCardsToLocation(scn.GetLSCard("perimeter"), scn.GetLSCard("trooper"));
        if (markers > 1) scn.MoveCardsToLocation(scn.GetLSCard("ridge"), scn.GetLSCard("trooper2"));
        scn.MoveCardsToLocation(scn.GetDSCard("eisley"), scn.GetDSCard("storm"));
        scn.MoveCardsToLSHand(scn.GetLSCard("crossfire"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSForceDrainAt(scn.GetDSCard("eisley"));
        return scn;
    }

    private int LostWithInterrupt(int markers) {
        var scn = Drained(markers);
        int lost = scn.GetLSLostPileCount();
        PassUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("crossfire"), "Reduce");
        scn.LSPlayCard(scn.GetLSCard("crossfire"), "Reduce");
        Settle(scn);
        return scn.GetLSLostPileCount() - lost;
    }

    @Test
    public void WatchThatCrossfireBoysReducesForceLossByOneForEachMarkerSiteYouOccupy() {
        //test1: one marker site; test2: two; test3: none
        assertEquals(2 - 1, LostWithInterrupt(1)); //test1
        assertEquals(0, LostWithInterrupt(2)); //test2
        assertFalse(OfferedUntil(Drained(0), "Reduce")); //test3
    }

    private boolean OfferedUntil(VirtualTableScenario scn, String text) {
        return OfferedUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("crossfire"), text, scn::AwaitingLSControlPhaseActions);
    }

    @Test
    public void WatchThatCrossfireBoysReducesForceLossOncePerGame() {
        var scn = Drained(1);
        PassUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("crossfire"), "Reduce");
        scn.LSPlayCard(scn.GetLSCard("crossfire"), "Reduce");
        Settle(scn);
        StepTo(scn, VirtualTableScenario.LS, Phase.CONTROL);
        scn.MoveCardsToLSHand(scn.GetLSCard("crossfire"));
        StepTo(scn, VirtualTableScenario.DS, Phase.CONTROL);
        scn.DSForceDrainAt(scn.GetDSCard("eisley"));
        assertFalse(OfferedUntil(scn, "Reduce"));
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
