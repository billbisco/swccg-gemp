package com.gempukku.swccgo.cards.set601.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.effects.LoseCardFromTableEffect;
import com.gempukku.swccgo.logic.effects.RetrieveForceEffect;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.function.BooleanSupplier;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_601_200_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("proficiency", "5_35"); // Blaster Proficiency
                    put("sense", "1_109"); // Sense
                    put("trooper", "1_28");
                    put("blaster", "1_152");
                    put("han", "1_11");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("combo", "601_200");
                    put("storm", "1_194");
                    put("vader", "1_168"); // (ability 6)
                    put("bossk", "110_5"); // Bossk With Mortar Gun ([Permanent Weapon])
                    put("fett", "13_59"); // Boba Fett, Bounty Hunter ([Maintenance])
                    put("tarkin", "1_179"); // (ability 4)
                    put("bast", "1_165");
                    put("gun", "1_317");
                    put("sense2", "1_267"); // (Interrupt)
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void ImbalanceKintanStriderStatsAreCorrect() {
        /**
         * Title: Imbalance & Kintan Strider
         * Side: Dark
         * Type: Interrupt
         * Subtype: USED
         * Uniqueness: UNIQUE
         * Destiny: 4
         * Icons: Interrupt, Dagobah, Legacy Block 6
         * Set: Virtual Block 6
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("combo").getBlueprint();

        assertEquals("Imbalance & Kintan Strider", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(ExpansionSet.LEGACY, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.DAGOBAH);
            add(Icon.LEGACY_BLOCK_6);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    @Test
    public void ImbalanceAndKintanStriderCancelsBlasterProficiencyImmuneToSense() {
        //test1: Sense may not cancel it; test2: Blaster Proficiency canceled
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("trooper"), scn.GetDSCard("storm"));
        scn.AttachCardsTo(scn.GetLSCard("trooper"), scn.GetLSCard("blaster"));
        scn.MoveCardsToHand(scn.GetLSCard("proficiency"), scn.GetLSCard("sense"), scn.GetDSCard("combo"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("luke"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSActivateForceCheat(4);
        scn.SkipToPhase(Phase.BATTLE);
        scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.LSUseCardAction(scn.GetLSCard("blaster"), "Fire");
        Pick(scn, VirtualTableScenario.LS, scn.GetDSCard("storm"));
        PassUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("proficiency"), "");
        scn.LSPlayCard(scn.GetLSCard("proficiency"));
        PassUntil(scn, VirtualTableScenario.DS, scn.GetDSCard("combo"), "Cancel");
        scn.DSPlayCard(scn.GetDSCard("combo"), "Cancel");
        assertFalse(OfferedUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("sense"), "", scn::AwaitingDSWeaponsSegmentActions)); //test1
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("proficiency")); //test2
        assertInZone(Zone.USED_PILE, scn.GetDSCard("combo"));
    }

    private VirtualTableScenario Retrieve(String player, int amount) {
        var scn = Start();
        scn.MoveCardsToHand(scn.GetDSCard("combo"));
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSFillerRange(6));
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSFillerRange(6).toArray(new PhysicalCardImpl[0]));
        scn.SkipToPhase(Phase.CONTROL);
        PhysicalCardImpl source = player.equals(VirtualTableScenario.LS) ? scn.GetLSCard("han") : scn.GetDSCard("bast");
        scn.DSExecuteAdHocEffect(source, new RetrieveForceEffect(new TopLevelGameTextAction(source, 1), player, amount));
        return scn;
    }

    @Test
    public void ImbalanceAndKintanStriderMakesOpponentLoseHalfOfForceJustRetrievedWithMinimumOfOne() {
        for (int[] pair : new int[][]{{1, 1}, {2, 1}, {3, 1}, {4, 2}, {5, 2}}) {
            var scn = Retrieve(VirtualTableScenario.LS, pair[0]);
            for (int i = 0; i < 40 && !(scn.GetLSLostPileCount() == 6 - pair[0] && Offered(scn, VirtualTableScenario.DS, scn.GetDSCard("combo"), "Make opponent lose")); i++) Step(scn);
            int lost = scn.GetLSLostPileCount();
            scn.DSPlayCard(scn.GetDSCard("combo"), "Make opponent lose");
            Settle(scn);
            assertEquals(lost + pair[1], scn.GetLSLostPileCount());
        }
    }

    @Test
    public void ImbalanceAndKintanStriderDoesNotRespondToYourOwnRetrieval() {
        var scn = Retrieve(VirtualTableScenario.DS, 4);
        assertFalse(OfferedUntil(scn, VirtualTableScenario.DS, scn.GetDSCard("combo"), "", scn::AwaitingLSControlPhaseActions));
    }

    private VirtualTableScenario Forfeited(String player) {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("trooper"), scn.GetLSCard("han"), scn.GetDSCard("storm"), scn.GetDSCard("vader"));
        scn.MoveCardsToHand(scn.GetDSCard("combo"));
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSCard("bast"), scn.GetDSCard("tarkin"), scn.GetDSCard("fett"), scn.GetDSCard("bossk"), scn.GetDSCard("sense2"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("gun"));
        PhysicalCardImpl lost = player.equals(VirtualTableScenario.LS) ? scn.GetLSCard("trooper") : scn.GetDSCard("storm");
        scn.DSExecuteAdHocEffect(lost, new LoseCardFromTableEffect(new TopLevelGameTextAction(lost, 1), lost));
        return scn;
    }

    @Test
    public void ImbalanceAndKintanStriderRetrievesTopmostCharacterOfAbilityLessThanSixIntoHandIfOpponentsCharacterJustLost() {
        //test1: 1 Force lost; test2: not the [Permanent Weapon] or [Maintenance] card on top, but the next character; test3: no other one
        var scn = Forfeited(VirtualTableScenario.LS);
        PassUntil(scn, VirtualTableScenario.DS, scn.GetDSCard("combo"), "Regenerate");
        scn.DSPlayCard(scn.GetDSCard("combo"), "Regenerate");
        Settle(scn);
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("gun")); //test1
        assertInHand(scn.GetDSCard("tarkin")); //test2
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("bast"), scn.GetDSCard("fett"), scn.GetDSCard("bossk")); //test3
        assertInZone(Zone.USED_PILE, scn.GetDSCard("combo"));
    }

    @Test
    public void ImbalanceAndKintanStriderDoesNotRetrieveCharacterOfAbilitySix() {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("trooper"), scn.GetDSCard("storm"));
        scn.MoveCardsToHand(scn.GetDSCard("combo"));
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSCard("tarkin"), scn.GetDSCard("vader"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("gun"));
        scn.DSExecuteAdHocEffect(scn.GetLSCard("trooper"), new LoseCardFromTableEffect(new TopLevelGameTextAction(scn.GetLSCard("trooper"), 1), scn.GetLSCard("trooper")));
        PassUntil(scn, VirtualTableScenario.DS, scn.GetDSCard("combo"), "Regenerate");
        scn.DSPlayCard(scn.GetDSCard("combo"), "Regenerate");
        Settle(scn);
        assertInHand(scn.GetDSCard("tarkin"));
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("vader"));
    }

    @Test
    public void ImbalanceAndKintanStriderDoesNotRespondToLossOfYourOwnCharacter() {
        var scn = Forfeited(VirtualTableScenario.DS);
        assertFalse(OfferedUntil(scn, VirtualTableScenario.DS, scn.GetDSCard("combo"), "", scn::AwaitingLSControlPhaseActions));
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
