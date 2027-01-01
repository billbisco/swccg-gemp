package com.gempukku.swccgo.cards.set209.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.function.BooleanSupplier;

import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_209_046_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146"); // X-wing
                }},
                new HashMap<>() {{
                    put("apology", "209_46");
                    put("tyrant", "3_153"); // Tyrant, permanent pilot of ability 1
                    put("piett", "9_98"); // Admiral Piett, a leader
                    put("sarkli", "9_102"); // Captain Sarkli, no leader
                    put("vader", "1_168");
                    put("boba", "5_91"); // Boba Fett, not an Imperial
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSSpaceSystem,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void ApologyAcceptedStatsAreCorrect() {
        /**
         * Title: Apology Accepted
         * Side: Dark
         * Type: Interrupt
         * Destiny: 6
         * Uniqueness: UNIQUE
         * Icons: Interrupt, Dagobah, Virtual Set 9
         * Keywords: none
         * Set: Virtual Set 9
         * Lore: 'I shall assume full responsibility for losing them and apologize to Lord Vader.' Needa discovered that Vader was only slightly more forgiving than the Emperor.
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("apology").getBlueprint();

        assertEquals("Apology Accepted", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(6, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        assertEquals("'I shall assume full responsibility for losing them and apologize to Lord Vader.' Needa discovered that Vader was only slightly more forgiving than the Emperor.", card.getLore());
        assertEquals(ExpansionSet.SET_9, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>(List.of(CardType.INTERRUPT)));
        scn.BlueprintIconCheck(card, new ArrayList<>(List.of(Icon.INTERRUPT, Icon.DAGOBAH, Icon.VIRTUAL_SET_9)));
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Battle(boolean passenger, String... aboard) {
        var scn = GetScenario();
        scn.StartGame();
        var system = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(system, scn.GetDSCard("tyrant"), scn.GetLSCard("xwing"));
        for (String pilot : aboard) {
            if (passenger) scn.BoardAsPassenger(scn.GetDSCard("tyrant"), scn.GetDSCard(pilot));
            else scn.BoardAsPilot(scn.GetDSCard("tyrant"), scn.GetDSCard(pilot));
        }
        scn.MoveCardsToDSHand(scn.GetDSCard("apology"));
        scn.SkipToPhase(Phase.BATTLE);
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("apology")));
        scn.DSInitiateBattle(system);
        return scn;
    }

    private boolean MayPlay(boolean passenger, String... aboard) {
        var scn = Battle(passenger, aboard);
        return OfferedUntil(scn, VirtualTableScenario.DS, scn.GetDSCard("apology"), "", scn::IsReachedPowerSegment);
    }

    @Test
    public void ApologyAcceptedNeedsImperialLeaderPilotingYourStarDestroyerInBattle() {
        assertTrue(MayPlay(false, "piett"));
        assertFalse(MayPlay(false, "sarkli"));
        assertFalse(MayPlay(true, "piett"));
        assertFalse(MayPlay(false));
    }

    private VirtualTableScenario Play(String... aboard) {
        var scn = Battle(false, aboard);
        PassUntil(scn, VirtualTableScenario.DS, scn.GetDSCard("apology"), "");
        scn.DSPlayCard(scn.GetDSCard("apology"));
        if (mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard("piett"))) scn.DSChooseCard(scn.GetDSCard("piett"));
        StepUntil(scn, () -> scn.IsImmuneToAttrition(scn.GetDSCard("tyrant")));
        return scn;
    }

    @Test
    public void ApologyAcceptedLosesLeaderAndMakesStarDestroyerDrawTwoBattleDestinyIfUnableToOtherwise() {
        //test1: the leader and the Interrupt are lost; test2: ability 3 remains, two battle destiny
        var scn = Play("piett", "sarkli");
        Settle(scn);
        assertEquals(2, scn.GetDSLostPileCount()); //test1
        assertTrue(scn.gameState().getLostPile(VirtualTableScenario.DS).containsAll(List.of(scn.GetDSCard("piett"), scn.GetDSCard("apology"))));
        assertEquals(2, scn.GetDSBattleDestinyCount()); //test2
    }

    @Test
    public void ApologyAcceptedKeepsImperialPilotsExceptVaderFromAddingPowerForRemainderOfTurn() {
        //test1: before; test2: an Imperial adds nothing; test3: after the turn; test4: Vader does; test5: a non-Imperial does
        var before = Battle(false, "sarkli");
        assertEquals(8 + 2, before.GetPower(before.GetDSCard("tyrant"))); //test1
        var scn = Play("piett", "sarkli");
        assertEquals(8, scn.GetPower(scn.GetDSCard("tyrant"))); //test2
        scn.PassAllResponses();
        StepUntil(scn, () -> !scn.IsActiveBattle());
        assertEquals(VirtualTableScenario.DS, scn.GetCurrentPlayer());
        assertEquals(8, scn.GetPower(scn.GetDSCard("tyrant")));
        assertTrue(scn.IsImmuneToAttrition(scn.GetDSCard("tyrant")));
        scn.SkipToLSTurn();
        assertEquals(8 + 2, scn.GetPower(scn.GetDSCard("tyrant"))); //test3
        assertFalse(scn.IsImmuneToAttrition(scn.GetDSCard("tyrant")));
        var vader = Play("piett", "vader");
        assertEquals(8 + 3, vader.GetPower(vader.GetDSCard("tyrant"))); //test4
        var boba = Play("piett", "boba");
        assertEquals(8 + 3, boba.GetPower(boba.GetDSCard("tyrant"))); //test5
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

    private void PassUntil(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        for (int i = 0; i < 100 && !Offered(scn, player, card, text); i++) Step(scn);
        assertTrue(Offered(scn, player, card, text));
    }

    private boolean Offered(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        var decision = scn.GetAwaitingDecision(player);
        return decision != null && decision.getDecisionParameters().containsKey("actionId") && scn.ActionAvailable(player, card, text);
    }

    private void StepUntil(VirtualTableScenario scn, BooleanSupplier reached) {
        for (int i = 0; i < 300 && !reached.getAsBoolean(); i++) Step(scn);
        assertTrue(reached.getAsBoolean());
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
