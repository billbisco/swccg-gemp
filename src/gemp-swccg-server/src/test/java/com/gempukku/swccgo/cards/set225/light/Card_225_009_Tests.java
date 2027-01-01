package com.gempukku.swccgo.cards.set225.light;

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

public class Card_225_009_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("sister", "225_9");
                    put("cunning", "224_8"); // A Cunning Warrior ([Skywalker] Effect)
                    put("hut", "8_71"); // Endor: Chief Chirpa's Hut
                    put("quarters", "5_80"); // Cloud City: Guest Quarters
                    put("chasm", "6_87"); // Tibrin
                    put("leia", "1_17");
                    put("luke", "1_19"); // (immune to attrition < 3)
                    put("han", "1_11");
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("lord", "7_175"); // Darth Vader, Dark Lord Of The Sith (chokes, immune to attrition < 5)
                    put("emperor", "9_109");
                    put("lightning", "9_136"); // Force Lightning
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void MySisterHasItStatsAreCorrect() {
        /**
         * Title: My Sister Has It
         * Side: Light
         * Type: Interrupt
         * Subtype: USED_OR_LOST
         * Uniqueness: UNIQUE
         * Destiny: 5
         * Icons: Interrupt, Skywalker, Virtual Set 25
         * Set: Virtual Set 25
         * Lore: 'He's my brother.'
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("sister").getBlueprint();

        assertEquals("My Sister Has It", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(CardSubtype.USED_OR_LOST, card.getCardSubtype());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals("'He's my brother.'", card.getLore());
        assertEquals(ExpansionSet.SET_25, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.SKYWALKER);
            add(Icon.VIRTUAL_SET_25);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    private VirtualTableScenario VaderChokes(String target) {
        var scn = Start();
        scn.MoveCardsToLSHand(scn.GetLSCard("sister"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("lord"), scn.GetLSCard(target));
        scn.EnsureDSForcePile(4);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.PrepareDSDestiny(4);
        scn.DSUseCardAction(scn.GetDSCard("lord"));
        scn.DSChooseCard(scn.GetLSCard(target));
        for (int i = 0; i < 12 && !Offered(scn, VirtualTableScenario.LS, scn.GetLSCard("sister"), "Subtract 1") && !scn.AwaitingLSWeaponsSegmentActions(); i++) Step(scn);
        return scn;
    }

    @Test
    public void MySisterHasItSubtractsOneFromChokeDestiny() {
        //test1: destiny 4 - 1 no longer exceeds ability 3; test2: the Interrupt is Used
        var scn = VaderChokes("han");
        scn.LSPlayCard(scn.GetLSCard("sister"), "Subtract 1");
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetLSCard("han")); //test1
        assertInZone(Zone.USED_PILE, scn.GetLSCard("sister")); //test2
    }

    @Test
    public void MySisterHasItMayStayInHandWhenChoked() {
        var scn = VaderChokes("han");
        assertTrue(Offered(scn, VirtualTableScenario.LS, scn.GetLSCard("sister"), "Subtract 1"));
        scn.LSPass();
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("han"));
        assertInHand(scn.GetLSCard("sister"));
    }

    @Test
    public void MySisterHasItSubtractsOneFromForceLightningDestiny() {
        var scn = Start();
        scn.MoveCardsToLSHand(scn.GetLSCard("sister"));
        scn.MoveCardsToDSHand(scn.GetDSCard("lightning"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("emperor"), scn.GetLSCard("han"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(3);
        scn.PrepareDSDestiny(3);
        scn.DSPlayLostInterrupt(scn.GetDSCard("lightning"));
        scn.DSChooseCard(scn.GetDSCard("emperor"));
        scn.DSChooseCard(scn.GetLSCard("han"));
        PassUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("sister"), "Subtract 1");
        scn.LSPlayCard(scn.GetLSCard("sister"), "Subtract 1");
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetLSCard("han"));
    }

    @Test
    public void MySisterHasItDoesNotSubtractFromBattleDestiny() {
        var scn = Start();
        scn.MoveCardsToLSHand(scn.GetLSCard("sister"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("emperor"), scn.GetLSCard("han"));
        scn.EnsureDSForcePile(4);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        for (int i = 0; i < 25 && !scn.IsReachedDamageSegment(); i++) {
            assertFalse(Offered(scn, VirtualTableScenario.LS, scn.GetLSCard("sister"), "Subtract 1"));
            Step(scn);
        }
        assertTrue(scn.IsReachedDamageSegment());
    }

    private VirtualTableScenario Upload(boolean effectOnTable) {
        var scn = Start();
        if (effectOnTable) scn.MoveCardsToLSSideOfTable(scn.GetLSCard("cunning"));
        scn.MoveCardsToLSHand(scn.GetLSCard("sister"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("hut"), scn.GetLSCard("quarters"), scn.GetLSCard("chasm"));
        return scn;
    }

    @Test
    public void MySisterHasItTakesHutOrGuestQuartersIntoHandWithSkywalkerEffectOnTable() {
        for (String site : List.of("hut", "quarters")) {
            var scn = Upload(true);
            scn.LSPlayCard(scn.GetLSCard("sister"), "Take site");
            scn.PassAllResponses();
            assertTrue(LSMayChoose(scn, "hut"));
            assertTrue(LSMayChoose(scn, "quarters"));
            assertTrue(LSOnlySees(scn, "chasm"));
            scn.LSChooseCard(scn.GetLSCard(site));
            scn.PassAllResponses();
            assertInHand(scn.GetLSCard(site));
            assertInZone(Zone.USED_PILE, scn.GetLSCard("sister"));
        }
    }

    @Test
    public void MySisterHasItNeedsSkywalkerEffectToTakeSite() {
        var scn = Upload(false);
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("sister")));
    }

    private VirtualTableScenario Battle(String companion) {
        var scn = Start();
        scn.MoveCardsToLSHand(scn.GetLSCard("sister"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("lord"), scn.GetLSCard("luke"), scn.GetLSCard(companion));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("emperor"));
        scn.EnsureDSForcePile(4);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.DSPass();
        return scn;
    }

    @Test
    public void MySisterHasItCancelsAllImmunityToAttritionWhereLeiaIsInBattle() {
        //test1: your own and opponent's; test2: not elsewhere; test3: lost Interrupt
        var scn = Battle("leia");
        assertEquals(5, AttritionImmunity(scn, scn.GetDSCard("lord")), scn.epsilon);
        assertEquals(3, AttritionImmunity(scn, scn.GetLSCard("luke")), scn.epsilon);
        scn.LSPlayCard(scn.GetLSCard("sister"), "Cancel all immunity");
        scn.PassAllResponses();
        assertEquals(0, AttritionImmunity(scn, scn.GetDSCard("lord")), scn.epsilon); //test1
        assertEquals(0, AttritionImmunity(scn, scn.GetLSCard("luke")), scn.epsilon);
        assertTrue(scn.IsImmuneToAttrition(scn.GetDSCard("emperor")) || AttritionImmunity(scn, scn.GetDSCard("emperor")) > 0); //test2
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("sister")); //test3
    }

    @Test
    public void MySisterHasItNeedsLeiaInBattleToCancelImmunity() {
        var scn = Battle("trooper");
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("sister")));
    }

    private boolean LSOnlySees(VirtualTableScenario scn, String card) {
        return !mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard(card))
                && scn.GetADParamAsList(VirtualTableScenario.LS, "blueprintId").contains(scn.GetLSCard(card).getBlueprintId(true));
    }

    private float AttritionImmunity(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), card);
    }

    private boolean LSMayChoose(VirtualTableScenario scn, String card) {
        return mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard(card));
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
        else if (prompt.startsWith("Choose card to p")) scn.PlayerDecided(decider, scn.GetADParamAsList(decider, "cardId").getFirst());
        else if (scn.GetAwaitingDecisionParams(decider).containsKey("results")) scn.PlayerDecided(decider, "0");
        else scn.PlayerPass(decider);
    }

    private boolean Offered(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        var decision = scn.GetAwaitingDecision(player);
        return decision != null && decision.getDecisionParameters().containsKey("actionId") && scn.ActionAvailable(player, card, text);
    }

    private void PassUntil(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        for (int i = 0; i < 40 && !Offered(scn, player, card, text); i++) {
            Step(scn);
        }
        assertTrue(Offered(scn, player, card, text));
    }
}
