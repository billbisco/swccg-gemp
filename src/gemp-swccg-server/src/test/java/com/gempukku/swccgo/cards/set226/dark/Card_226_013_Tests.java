package com.gempukku.swccgo.cards.set226.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import com.gempukku.swccgo.game.state.WhileInPlayData;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_226_013_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("ben", "15_9"); // Old Ben Kenobi
                    put("sense", "1_109"); // Sense
                }},
                new HashMap<>() {{
                    put("home", "226_13");
                    put("revenge", "217_20"); // Revenge Of The Sith
                    put("arena", "227_10"); // Geonosis: Petranaki Arena
                    put("works", "216_4"); // Coruscant: The Works
                    put("other", "1_290");
                    put("dooku", "200_76"); // Count Dooku
                    put("tyranus", "213_3"); // Darth Tyranus (ability 7)
                    put("sidious", "208_35"); // Lord Sidious
                    put("target", "1_266"); // Scanning Crew
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void WelcomeHomeLordTyranusStatsAreCorrect() {
        /**
         * Title: Welcome Home, Lord Tyranus
         * Side: Dark
         * Type: Interrupt
         * Subtype: LOST
         * Uniqueness: UNIQUE
         * Destiny: 6
         * Icons: Interrupt, Episode I, Virtual Set 26
         * Set: Virtual Set 26
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("home").getBlueprint();

        assertEquals("Welcome Home, Lord Tyranus", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        assertEquals(6, card.getDestiny(), scn.epsilon);
        assertEquals(ExpansionSet.SET_26, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.EPISODE_I);
            add(Icon.VIRTUAL_SET_26);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    private VirtualTableScenario Apprentice(String apprentice) {
        var scn = Start();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("revenge"));
        scn.GetDSCard("revenge").setWhileInPlayData(new WhileInPlayData(apprentice));
        scn.MoveCardsToDSHand(scn.GetDSCard("home"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("arena"), scn.GetDSCard("works"), scn.GetDSCard("other"));
        return scn;
    }

    @Test
    public void WelcomeHomeLordTyranusTakesPetranakiArenaOrTheWorksIntoHandIfDookuIsYourApprentice() {
        var scn = Apprentice("Dooku");
        scn.DSPlayCard(scn.GetDSCard("home"), "Take location");
        scn.PassAllResponses();
        assertTrue(DSMayChoose(scn, "arena"));
        assertTrue(DSMayChoose(scn, "works"));
        assertTrue(DSOnlySees(scn, "other"));
        scn.DSChooseCard(scn.GetDSCard("works"));
        scn.PassAllResponses();
        assertInHand(scn.GetDSCard("works"));
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("home"));
        scn = Apprentice("Maul");
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("home"), "Take location"));
    }

    private VirtualTableScenario SensePlayed(String... dark) {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("ben"));
        for (String card : dark) scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard(card));
        scn.MoveCardsToDSHand(scn.GetDSCard("home"), scn.GetDSCard("target"));
        scn.MoveCardsToLSHand(scn.GetLSCard("sense"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(2);
        scn.DSPlayCard(scn.GetDSCard("target"));
        PassUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("sense"), "to cancel");
        scn.LSPlayCard(scn.GetLSCard("sense"), "to cancel");
        for (int i = 0; i < 12 && !Offered(scn, VirtualTableScenario.DS, scn.GetDSCard("home"), "Cancel Sense") && scn.GetLSCard("sense").getZone() != Zone.USED_PILE; i++) {
            if (scn.LSHasCardChoiceAvailable(scn.GetLSCard("ben"))) scn.LSChooseCard(scn.GetLSCard("ben"));
            else Step(scn);
        }
        return scn;
    }

    @Test
    public void WelcomeHomeLordTyranusCancelsSenseWithDookuAndSidiousOnTable() {
        var scn = SensePlayed("dooku", "sidious");
        scn.DSPlayCard(scn.GetDSCard("home"), "Cancel Sense");
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("home"), scn.GetLSCard("sense"));
        scn = SensePlayed("dooku");
        assertFalse(Offered(scn, VirtualTableScenario.DS, scn.GetDSCard("home"), "Cancel Sense"));
        scn = SensePlayed("sidious");
        assertFalse(Offered(scn, VirtualTableScenario.DS, scn.GetDSCard("home"), "Cancel Sense"));
    }

    private VirtualTableScenario BattleDestiny(String character) {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard(character), scn.GetLSCard("ben"));
        scn.MoveCardsToDSHand(scn.GetDSCard("home"));
        scn.EnsureDSForcePile(3);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.SkipToPowerSegment();
        scn.PrepareDSDestiny(1);
        for (int i = 0; i < 60 && !Offered(scn, VirtualTableScenario.DS, scn.GetDSCard("home"), "Substitute") && !scn.IsReachedDamageSegment(); i++) Step(scn);
        return scn;
    }

    @Test
    public void WelcomeHomeLordTyranusUsesAbilityNumberOfTyranusInsteadOfDrawingBattleDestiny() {
        var scn = BattleDestiny("tyranus");
        scn.DSPlayCard(scn.GetDSCard("home"), "Substitute");
        for (int i = 0; i < 60 && !scn.IsReachedDamageSegment(); i++) Step(scn);
        assertEquals(7, scn.GetDSTotalDestiny());
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("home"));
        scn = BattleDestiny("dooku");
        assertFalse(Offered(scn, VirtualTableScenario.DS, scn.GetDSCard("home"), "Substitute"));
    }

    private boolean DSOnlySees(VirtualTableScenario scn, String card) {
        return !mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard(card))
                && scn.GetADParamAsList(VirtualTableScenario.DS, "blueprintId").contains(scn.GetDSCard(card).getBlueprintId(true));
    }

    private boolean DSMayChoose(VirtualTableScenario scn, String card) {
        return mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard(card));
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
        else if (prompt.startsWith("Choose card to put on Lost Pile") || prompt.startsWith("Choose card to be lost")) scn.PlayerDecided(decider, scn.GetADParamAsList(decider, "cardId").getFirst());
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
