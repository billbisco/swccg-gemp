package com.gempukku.swccgo.cards.set208.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.function.BooleanSupplier;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_208_035_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // (ability 4)
                    put("obiwan", "1_21"); // (ability 6)
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("sidious", "208_35");
                    put("always", "211_12"); // Always Two There Are
                    put("nute", "12_112"); // Nute Gunray (Neimoidian)
                    put("storm", "1_194");
                    put("storm2", "1_194");
                    put("invasion", "14_113"); // Invasion ([Theed Palace] objective)
                    put("operations", "8_167"); // Endor Operations (objective without that icon)
                    put("vader", "1_168");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void LordSidiousStatsAreCorrect() {
        /**
         * Title: Lord Sidious
         * Side: Dark
         * Type: Dark Jedi Master
         * Uniqueness: UNIQUE
         * Destiny: 1
         * Deploy: 6
         * Power: 5
         * Ability: 7
         * Forfeit: 8
         * Icons: Dark Jedi Master, Episode I, Warrior, Virtual Set 8
         * Keywords: Leader
         * Persona: Sidious
         * Set: Virtual Set 8
         * Lore: Leader. Trade Federation.
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("sidious").getBlueprint();

        assertEquals("Lord Sidious", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(6, card.getDeployCost(), scn.epsilon);
        assertEquals(5, card.getPower(), scn.epsilon);
        assertEquals(7, card.getAbility(), scn.epsilon);
        assertEquals(8, card.getForfeit(), scn.epsilon);
        assertEquals("Leader. Trade Federation.", card.getLore());
        assertTrue(card.hasPersona(Persona.SIDIOUS));
        assertEquals(ExpansionSet.SET_8, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DARK_JEDI_MASTER);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DARK_JEDI_MASTER);
            add(Icon.EPISODE_I);
            add(Icon.WARRIOR);
            add(Icon.VIRTUAL_SET_8);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.LEADER);
        }});
    }

    @Test
    public void LordSidiousTakesAlwaysTwoThereAreOrNeimoidianIntoHandOncePerGame() {
        //test1: only those; test2: taken; test3: once per game
        for (String card : List.of("always", "nute")) {
            var scn = Table();
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("sidious"));
            scn.SkipToPhase(Phase.CONTROL);
            scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("always"), scn.GetDSCard("nute"), scn.GetDSCard("storm"));
            scn.DSUseCardAction(scn.GetDSCard("sidious"), "Take card");
            for (int i = 0; i < 10 && !mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard(card)); i++) Step(scn);
            assertTrue(DSOnlySees(scn, "storm")); //test1
            scn.DSChooseCard(scn.GetDSCard(card));
            Settle(scn);
            assertInHand(scn.GetDSCard(card)); //test2
            scn.LSPass();
            assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("sidious"), "Take card")); //test3
        }
    }

    private VirtualTableScenario Table(String... objectives) {
        var scn = GetScenario();
        scn.MoveOutOfPlay(scn.GetDSCard("invasion"));
        scn.MoveOutOfPlay(scn.GetDSCard("operations"));
        scn.StartGame();
        for (String objective : objectives) scn.MoveCardsToSideOfTable(scn.GetDSCard(objective));
        return scn;
    }

    private VirtualTableScenario Battle(String initiator, boolean here, boolean company, String... objectives) {
        var scn = Table(objectives);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"), scn.GetLSCard("obiwan"));
        scn.MoveCardsToLocation(here ? scn.GetDSStartingLocation() : scn.GetLSStartingLocation(), scn.GetDSCard("sidious"));
        if (company) scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("storm"));
        if (initiator.equals(VirtualTableScenario.LS)) scn.SkipToLSTurn(Phase.BATTLE);
        else scn.SkipToPhase(Phase.BATTLE);
        scn.InitiateBattle(initiator, scn.GetDSStartingLocation());
        return scn;
    }

    private boolean MayExclude(String initiator, boolean here, boolean company, String... objectives) {
        var scn = Battle(initiator, here, company, objectives);
        return OfferedUntil(scn, VirtualTableScenario.DS, scn.GetDSCard("sidious"), "Exclude", () -> scn.DecisionAvailable(initiator, "weapons segment action"));
    }

    @Test
    public void LordSidiousExcludesOneCharacterOfAbilityLessThanSixPresentIfAloneAndOpponentInitiatedBattleHere() {
        //test1: not ability 6; test2: excluded, the other stays
        var scn = Battle(VirtualTableScenario.LS, true, false);
        PassUntil(scn, VirtualTableScenario.DS, scn.GetDSCard("sidious"), "Exclude");
        scn.DSUseCardAction(scn.GetDSCard("sidious"), "Exclude");
        assertFalse(mayChoose(scn, VirtualTableScenario.DS, scn.GetLSCard("obiwan"))); //test1
        scn.DSChooseCard(scn.GetLSCard("luke"));
        for (int i = 0; i < 20 && !scn.AwaitingLSWeaponsSegmentActions(); i++) Step(scn);
        assertFalse(scn.IsParticipatingInBattle(scn.GetLSCard("luke"))); //test2
        assertTrue(scn.IsParticipatingInBattle(scn.GetLSCard("obiwan")));
    }

    @Test
    public void LordSidiousDoesNotExcludeWhenNotAloneUnlessTheedPalaceObjectiveOnTable() {
        assertFalse(MayExclude(VirtualTableScenario.LS, true, true));
        assertTrue(MayExclude(VirtualTableScenario.LS, true, true, "invasion"));
        assertFalse(MayExclude(VirtualTableScenario.LS, true, true, "operations"));
    }

    @Test
    public void LordSidiousDoesNotExcludeWhenYouInitiatedBattleOrBattleElsewhere() {
        assertFalse(MayExclude(VirtualTableScenario.DS, true, false));
        assertFalse(MayExclude(VirtualTableScenario.LS, false, true));
    }

    @Test
    public void LordSidiousIsImmuneToAttrition() {
        var scn = Table();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("sidious"), scn.GetDSCard("vader"));
        assertTrue(scn.IsImmuneToAttrition(scn.GetDSCard("sidious")));
        assertFalse(scn.IsImmuneToAttrition(scn.GetDSCard("vader")));
    }

    private boolean DSOnlySees(VirtualTableScenario scn, String card) {
        return !mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard(card))
                && scn.GetADParamAsList(VirtualTableScenario.DS, "blueprintId").contains(scn.GetDSCard(card).getBlueprintId(true));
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
