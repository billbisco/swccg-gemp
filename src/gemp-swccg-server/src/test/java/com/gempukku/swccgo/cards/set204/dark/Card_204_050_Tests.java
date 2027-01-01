package com.gempukku.swccgo.cards.set204.dark;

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
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_204_050_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("trooper", "1_28");
                    put("sense", "1_109");
                    put("obiwan", "1_21");
                }},
                new HashMap<>() {{
                    put("party", "204_50");
                    put("bossk", "4_92"); // Bossk (bounty hunter)
                    put("trandoshan", "6_126"); // Trandoshan (not a bounty hunter)
                    put("storm", "1_194");
                    put("ig88", "109_11"); // IG-88 With Riot Gun
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void HuntingPartyStatsAreCorrect() {
        /**
         * Title: Hunting Party
         * Side: Dark
         * Type: Interrupt
         * Subtype: USED
         * Uniqueness: UNIQUE
         * Destiny: 7
         * Icons: Interrupt, Special Edition, Virtual Set 4
         * Set: Virtual Set 4
         * Lore: Sometimes a missing person is found by the wrong search party.
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("party").getBlueprint();

        assertEquals("Hunting Party", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        assertEquals(7, card.getDestiny(), scn.epsilon);
        assertEquals("Sometimes a missing person is found by the wrong search party.", card.getLore());
        assertEquals(ExpansionSet.SET_4, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.SPECIAL_EDITION);
            add(Icon.VIRTUAL_SET_4);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    private VirtualTableScenario Escorted(String escort, boolean frozen, boolean control) {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard(escort), scn.GetLSCard("luke"));
        scn.CaptureCardWith(scn.GetDSCard(escort), scn.GetLSCard("luke"));
        if (frozen) scn.FreezeCard(scn.GetLSCard("luke"));
        if (!control) scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("trooper"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("obiwan"));
        scn.MoveCardsToHand(scn.GetDSCard("party"), scn.GetLSCard("sense"));
        scn.SkipToPhase(Phase.CONTROL);
        return scn;
    }

    @Test
    public void HuntingPartyMakesOpponentLoseOneForceWhileYourBountyHunterOrTrandoshanEscortsCaptive() {
        //test1: 1 Force; test2: immune to Sense; test3: Used Interrupt
        for (String escort : List.of("bossk", "trandoshan")) {
            var scn = Escorted(escort, false, true);
            int lost = scn.GetLSLostPileCount();
            scn.DSPlayCard(scn.GetDSCard("party"));
            assertFalse(OfferedUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("sense"), "", scn::AwaitingLSControlPhaseActions)); //test2
            assertEquals(lost + 1, scn.GetLSLostPileCount()); //test1
            assertInZone(Zone.USED_PILE, scn.GetDSCard("party")); //test3
        }
    }

    @Test
    public void HuntingPartyNeedsBountyHunterOrTrandoshanNonFrozenCaptiveControlAndYourControlPhase() {
        //test1: another escort; test2: a frozen captive; test3: no control; test4: another phase; test5: the opponent's control phase
        var scn = Escorted("storm", false, true);
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("party"))); //test1
        scn = Escorted("bossk", true, true);
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("party"))); //test2
        scn = Escorted("bossk", false, false);
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("party"))); //test3
        scn = Escorted("bossk", false, true);
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("party"))); //test4
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPass();
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("party"))); //test5
    }

    @Test
    public void HuntingPartyMakesOpponentLoseOneForceWhenYourBountyHunterJustCapturedCharacter() {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("ig88"), scn.GetLSCard("trooper"), scn.GetLSCard("obiwan"));
        scn.MoveCardsToDSHand(scn.GetDSCard("party"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.PrepareDSDestiny(5);
        scn.DSUseCardAction(scn.GetDSCard("ig88"), "Fire");
        scn.DSChooseCard(scn.GetLSCard("trooper"));
        for (int i = 0; i < 20 && !scn.DSCaptureDecisionAvailable(); i++) Step(scn);
        scn.DSChooseSeizeCaptive();
        PassUntil(scn, VirtualTableScenario.DS, scn.GetDSCard("party"), "");
        int lost = scn.GetLSLostPileCount();
        scn.DSPlayCard(scn.GetDSCard("party"));
        Settle(scn);
        assertEquals(lost + 1, scn.GetLSLostPileCount());
        assertTrue(scn.GetLSCard("trooper").isCaptive());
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
