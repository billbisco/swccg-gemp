package com.gempukku.swccgo.cards.set221.dark;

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

public class Card_221_007_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("bikeL", "8_83"); // Speeder Bike
                    put("luke", "1_19");
                    put("gun", "1_152"); // Blaster
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("accelerate", "221_7");
                    put("bike", "8_169"); // Speeder Bike
                    put("bike2", "8_169");
                    put("scout", "8_92"); // Biker Scout Trooper
                    put("storm", "1_194");
                    put("crawler", "1_309"); // Sandcrawler
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void AccelerateStatsAreCorrect() {
        /**
         * Title: Accelerate
         * Side: Dark
         * Type: Interrupt
         * Subtype: USED
         * Uniqueness: UNRESTRICTED
         * Destiny: 6
         * Icons: Interrupt, Endor, Virtual Set 21
         * Set: Virtual Set 21
         * Lore: The Empire trains its personnel to operate a variety of specialized equipment in demanding environments. This training allows troops to take seemingly risky actions.
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("accelerate").getBlueprint();

        assertEquals("Accelerate", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        assertEquals(6, card.getDestiny(), scn.epsilon);
        assertEquals("The Empire trains its personnel to operate a variety of specialized equipment in demanding environments. This training allows troops to take seemingly risky actions.", card.getLore());
        assertEquals(ExpansionSet.SET_21, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.ENDOR);
            add(Icon.VIRTUAL_SET_21);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    @Test
    public void AccelerateMakesYourSpeederBikesPowerAndForfeitPlusOneForRemainderOfTurn() {
        //test1: yours, also one deployed later; test2: not another vehicle or the opponent's; test3: only this turn; test4: Used Interrupt
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("bike"), scn.GetDSCard("crawler"), scn.GetLSCard("bikeL"));
        scn.BoardAsPilot(scn.GetDSCard("bike"), scn.GetDSCard("scout"));
        scn.BoardAsPilot(scn.GetLSCard("bikeL"), scn.GetLSCard("luke"));
        scn.MoveCardsToDSHand(scn.GetDSCard("accelerate"));
        scn.SkipToPhase(Phase.CONTROL);
        int power = scn.GetPower(scn.GetDSCard("bike"));
        int opponents = scn.GetPower(scn.GetLSCard("bikeL"));
        scn.DSPlayCard(scn.GetDSCard("accelerate"));
        Settle(scn);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("bike2"));
        assertEquals(power + 1, scn.GetPower(scn.GetDSCard("bike"))); //test1
        assertEquals(3 + 1, scn.GetForfeit(scn.GetDSCard("bike")));
        assertEquals(3 + 1, scn.GetForfeit(scn.GetDSCard("bike2")));
        assertEquals(5, scn.GetForfeit(scn.GetDSCard("crawler"))); //test2
        assertEquals(opponents, scn.GetPower(scn.GetLSCard("bikeL")));
        assertEquals(3, scn.GetForfeit(scn.GetLSCard("bikeL")));
        assertInZone(Zone.USED_PILE, scn.GetDSCard("accelerate")); //test4
        StepTo(scn, VirtualTableScenario.LS, Phase.CONTROL);
        assertEquals(power, scn.GetPower(scn.GetDSCard("bike"))); //test3
        assertEquals(3, scn.GetForfeit(scn.GetDSCard("bike")));
    }

    private VirtualTableScenario Shoot(boolean aboard, String target, int destiny) {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("bike"), scn.GetLSCard("luke"));
        if (aboard) scn.BoardAsPilot(scn.GetDSCard("bike"), scn.GetDSCard("scout"));
        else scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("scout"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("storm"));
        scn.AttachCardsTo(scn.GetLSCard("luke"), scn.GetLSCard("gun"));
        scn.MoveCardsToDSHand(scn.GetDSCard("accelerate"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSActivateForceCheat(3);
        scn.SkipToPhase(Phase.BATTLE);
        scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.PrepareLSDestiny(destiny);
        scn.LSUseCardAction(scn.GetLSCard("gun"), "Fire");
        Pick(scn, VirtualTableScenario.LS, scn.GetDSCard(target));
        return scn;
    }

    @Test
    public void AccelerateSubtractsTwoFromDestinyTargetingBikerScoutPilotingSpeederBike() {
        for (boolean play : new boolean[]{true, false}) {
            var scn = Shoot(true, "scout", 3);
            PassUntil(scn, VirtualTableScenario.DS, scn.GetDSCard("accelerate"), "Subtract 2");
            if (play) scn.DSPlayCard(scn.GetDSCard("accelerate"), "Subtract 2");
            Settle(scn);
            assertEquals(!play, scn.GetDSCard("scout").isHit());
        }
    }

    @Test
    public void AccelerateDoesNotSubtractFromDestinyTargetingAnotherTarget() {
        //test1: a biker scout who is not piloting; test2: a stormtrooper
        var scn = Shoot(false, "scout", 3);
        assertFalse(OfferedUntil(scn, VirtualTableScenario.DS, scn.GetDSCard("accelerate"), "Subtract 2", scn::AwaitingDSWeaponsSegmentActions)); //test1
        scn = Shoot(true, "storm", 3);
        assertFalse(OfferedUntil(scn, VirtualTableScenario.DS, scn.GetDSCard("accelerate"), "Subtract 2", scn::AwaitingDSWeaponsSegmentActions)); //test2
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
