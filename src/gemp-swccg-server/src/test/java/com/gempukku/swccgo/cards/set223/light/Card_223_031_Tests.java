package com.gempukku.swccgo.cards.set223.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import com.gempukku.swccgo.game.state.WhileInPlayData;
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

public class Card_223_031_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("focus", "223_31");
                    put("family", "217_50"); // The Force Is Strong In My Family
                    put("luke", "1_19"); // (ability 4)
                    put("trooper", "1_28");
                    put("han", "1_11");
                    put("figrin", "1_9");
                    put("momaw", "1_20");
                }},
                new HashMap<>() {{
                    put("vader", "1_168"); // (ability 6)
                    put("storm", "1_194");
                    put("bast", "1_165");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void AJedisFocusStatsAreCorrect() {
        /**
         * Title: A Jedi's Focus
         * Side: Light
         * Type: Interrupt
         * Subtype: LOST
         * Uniqueness: UNIQUE
         * Destiny: 4
         * Icons: Interrupt, Tatooine, Virtual Set 23
         * Set: Virtual Set 23
         * Lore: Vader was surprised at how far the 'young apprentice' had come in his training.
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("focus").getBlueprint();

        assertEquals("A Jedi's Focus", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals("Vader was surprised at how far the 'young apprentice' had come in his training.", card.getLore());
        assertEquals(ExpansionSet.SET_23, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.TATOOINE);
            add(Icon.VIRTUAL_SET_23);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    private VirtualTableScenario Table(String choice) {
        var scn = Start();
        scn.MoveCardsToSideOfTable(scn.GetLSCard("family"));
        scn.GetLSCard("family").setWhileInPlayData(new WhileInPlayData(choice));
        scn.MoveCardsToHand(scn.GetLSCard("focus"));
        return scn;
    }

    @Test
    public void AJedisFocusTakesCardIntoHandFromForcePile() {
        var scn = Table("I Have It");
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfLSForcePile(scn.GetLSCard("han"), scn.GetLSCard("figrin"));
        scn.LSPlayCard(scn.GetLSCard("focus"), "Take a card");
        for (int i = 0; i < 10 && !LSMayChoose(scn, "han"); i++) Step(scn);
        assertTrue(LSMayChoose(scn, "figrin"));
        scn.LSChooseCard(scn.GetLSCard("han"));
        Settle(scn);
        assertInHand(scn.GetLSCard("han"));
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("focus"));
    }

    @Test
    public void AJedisFocusNeedsIHaveItOnYourSkywalkerEpicEvent() {
        for (String choice : List.of("My Father Has It", "I Have It")) {
            var scn = Table(choice);
            scn.SkipToLSTurn(Phase.CONTROL);
            scn.LSActivateForceCheat(2);
            assertEquals(choice.equals("I Have It"), scn.LSCardPlayAvailable(scn.GetLSCard("focus")));
        }
    }

    private VirtualTableScenario Battle(int force, String opponent, boolean luke) {
        var scn = Table("I Have It");
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("trooper"), scn.GetDSCard(opponent), scn.GetDSCard("bast"));
        scn.MoveCardsToLocation(luke ? scn.GetDSStartingLocation() : scn.GetLSStartingLocation(), scn.GetLSCard("luke"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DrainLSForcePileTo(0);
        scn.LSActivateForceCheat(force);
        scn.DSInitiateBattle(scn.GetDSStartingLocation());
        for (int i = 0; i < 20 && !scn.AwaitingDSWeaponsSegmentActions(); i++) Step(scn);
        scn.DSPass();
        return scn;
    }

    @Test
    public void AJedisFocusExcludesLukeAndOpponentsCharacterOfEqualOrLesserAbilityFromBattle() {
        //test1: not a character of higher ability; test2: both excluded for 2 Force, the others stay
        var scn = Battle(3, "vader", true);
        scn.LSPlayCard(scn.GetLSCard("focus"), "Exclude");
        for (int i = 0; i < 6 && scn.IsParticipatingInBattle(scn.GetLSCard("luke")); i++) {
            assertFalse(mayChoose(scn, VirtualTableScenario.LS, scn.GetDSCard("vader"))); //test1
            if (mayChoose(scn, VirtualTableScenario.LS, scn.GetDSCard("bast"))) scn.LSChooseCard(scn.GetDSCard("bast"));
            else Step(scn);
        }
        Settle(scn);
        assertFalse(scn.IsParticipatingInBattle(scn.GetLSCard("luke"))); //test2
        assertFalse(scn.IsParticipatingInBattle(scn.GetDSCard("bast")));
        assertTrue(scn.IsParticipatingInBattle(scn.GetLSCard("trooper"), scn.GetDSCard("vader")));
        assertEquals(1, scn.GetLSForcePileCount());
    }

    @Test
    public void AJedisFocusNeedsTwoForceAndLukePresentToExclude() {
        for (boolean luke : new boolean[]{true, false}) {
            var scn = Battle(luke ? 1 : 3, "storm", luke);
            assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("focus"), "Exclude"));
        }
    }

    @Test
    public void AJedisFocusExcludesOnlyOncePerGame() {
        var scn = Battle(3, "storm", true);
        scn.LSPlayCard(scn.GetLSCard("focus"), "Exclude");
        Pick(scn, VirtualTableScenario.LS, scn.GetDSCard("bast"));
        Settle(scn);
        for (int i = 0; i < 60 && scn.IsActiveBattle(); i++) Step(scn);
        scn.MoveCardsToHand(scn.GetLSCard("focus"));
        StepTo(scn, VirtualTableScenario.LS, Phase.CONTROL);
        scn.LSActivateForceCheat(4);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"), scn.GetLSCard("momaw"), scn.GetDSCard("bast"), scn.GetDSCard("vader"));
        StepTo(scn, VirtualTableScenario.LS, Phase.BATTLE);
        scn.LSInitiateBattle(scn.GetDSStartingLocation());
        for (int i = 0; i < 20 && !scn.AwaitingLSWeaponsSegmentActions(); i++) Step(scn);
        assertTrue(scn.LSCardActionAvailable(scn.GetLSCard("focus"), "Take a card"));
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("focus"), "Exclude"));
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
