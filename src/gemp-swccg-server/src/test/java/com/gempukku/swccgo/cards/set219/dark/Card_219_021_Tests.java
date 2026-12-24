package com.gempukku.swccgo.cards.set219.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_219_021_Tests {
    private static final StartingSetup DS_OUTSIDE_DECK = new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() {
            return new HashMap<>() {{
                put("objective", "219_1"); // A Great Tactician Creates Plans / The Result Is Often Resentment
            }};
        }

        @Override
        public void Setup(VirtualTableScenario scn) {

        }
    };

    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146");
                    put("cruiser", "9_79"); // Mon Calamari Star Cruiser
                    put("landspeeder", "1_149"); // Luke's X-34 Landspeeder
                    put("trooper", "1_28");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("pincer", "219_21");
                    put("collection", "219_20"); // Thrawn's Art Collection
                    put("devastator", "1_301"); // Devastator
                    put("avenger", "4_166"); // Avenger
                    put("dreadnaught", "106_13"); // Dreadnaught-Class Heavy Cruiser
                    put("tie", "1_304");
                    put("thrawn", "10_40"); // Grand Admiral Thrawn
                    put("yavin4", "1_296");
                    put("kessel", "1_288");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, DS_OUTSIDE_DECK, VirtualTableScenario.Open);
    }

    @Test
    public void ThrawnPincerStatsAreCorrect() {
        /**
         * Title: Thrawn Pincer
         * Side: Dark
         * Type: Interrupt
         * Subtype: USED_OR_LOST
         * Uniqueness: UNIQUE
         * Destiny: 6
         * Icons: Interrupt, Virtual Set 19
         * Set: Virtual Set 19
         * Lore: The Empire's efficient, fear-driven logistical systems can quickly divert weapons and equipment from one conflict to another, focusing on regions of highest strategic priority.
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("pincer").getBlueprint();

        assertEquals("Thrawn Pincer", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(CardSubtype.USED_OR_LOST, card.getCardSubtype());
        assertEquals(6, card.getDestiny(), scn.epsilon);
        assertEquals("The Empire's efficient, fear-driven logistical systems can quickly divert weapons and equipment from one conflict to another, focusing on regions of highest strategic priority.", card.getLore());
        assertEquals(ExpansionSet.SET_19, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.VIRTUAL_SET_19);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start(String... artwork) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("yavin4"));
        scn.MoveLocationToTable(scn.GetDSCard("kessel"));
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("collection"));
        for (String card : artwork) scn.StackCardsOn(scn.GetDSCard("collection"), scn.GetLSCard(card));
        scn.MoveCardsToDSHand(scn.GetDSCard("pincer"));
        return scn;
    }

    private int Hyperspeed(VirtualTableScenario scn, String ship) {
        return (int) scn.game().getModifiersQuerying().getHyperspeed(scn.gameState(), scn.GetDSCard(ship));
    }

    @Test
    public void ThrawnPincerAddsOneToHyperspeedForEachArtworkCard() {
        //test1: a Star Destroyer or a dreadnaught, of either player, not another starship
        //test2: +1 for each artwork card; test3: for remainder of turn; test4: Used Interrupt
        for (String ship : List.of("devastator", "dreadnaught")) {
            var scn = Start("xwing", "luke");
            scn.MoveCardsToLocation(scn.GetDSCard("yavin4"), scn.GetDSCard("devastator"), scn.GetDSCard("dreadnaught"), scn.GetDSCard("tie"));
            scn.SkipToPhase(Phase.MOVE);
            int before = Hyperspeed(scn, ship);
            scn.DSPlayCard(scn.GetDSCard("pincer"), "Add 2 to hyperspeed");
            assertTrue(scn.DSHasCardChoicesAvailable(scn.GetDSCard("devastator"), scn.GetDSCard("dreadnaught"))); //test1
            assertTrue(scn.DSHasCardChoiceNotAvailable(scn.GetDSCard("tie")));
            scn.DSChooseCard(scn.GetDSCard(ship));
            scn.PassAllResponses();
            assertEquals(before + 2, Hyperspeed(scn, ship)); //test2
            assertInZone(Zone.USED_PILE, scn.GetDSCard("pincer")); //test4
            scn.SkipToLSTurn();
            assertEquals(before, Hyperspeed(scn, ship)); //test3
        }
    }

    @Test
    public void ThrawnPincerNeedsArtworkCard() {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSCard("yavin4"), scn.GetDSCard("devastator"));
        scn.SkipToPhase(Phase.MOVE);
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("pincer")));
    }

    private VirtualTableScenario StudyInBattle(String artwork) {
        var scn = Start(artwork, "trooper");
        var objective = scn.GetDSCard("objective");
        scn.MoveCardsToDSSideOfTable(objective);
        objective.setObjectiveDeploymentComplete(true);
        objective.setFlipped(true);
        scn.MoveCardsToLocation(scn.GetDSCard("yavin4"), scn.GetDSCard("devastator"), scn.GetLSCard("cruiser"));
        scn.BoardAsPilot(scn.GetDSCard("devastator"), scn.GetDSCard("thrawn"));
        scn.MoveCardsToLocation(scn.GetDSCard("kessel"), scn.GetDSCard("avenger"), scn.GetDSCard("dreadnaught"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(scn.GetDSCard("yavin4"));
        PassUntil(scn, VirtualTableScenario.DS, objective, "Study");
        scn.DSUseCardAction(objective, "Study");
        for (int i = 0; i < 10 && !scn.DSHasCardChoiceAvailable(scn.GetLSCard(artwork)); i++) Step(scn);
        scn.DSChooseCard(scn.GetLSCard(artwork));
        for (int i = 0; i < 6 && !Offered(scn, VirtualTableScenario.DS, scn.GetDSCard("pincer"), "Relocate"); i++) {
            Step(scn);
        }
        return scn;
    }

    @Test
    public void ThrawnPincerRelocatesStarDestroyerWhenStarshipOrVehicleStudied() {
        //test1: offered; only a Star Destroyer not already in the battle; test2: it is in the battle; test3: Lost Interrupt; test4: once per game
        for (String artwork : List.of("xwing", "landspeeder")) {
            var scn = StudyInBattle(artwork);
            assertTrue(Offered(scn, VirtualTableScenario.DS, scn.GetDSCard("pincer"), "Relocate")); //test1
            scn.DSPlayCard(scn.GetDSCard("pincer"), "Relocate");
            assertTrue(scn.DSHasCardChoiceNotAvailable(scn.GetDSCard("dreadnaught")));
            assertTrue(scn.DSHasCardChoiceNotAvailable(scn.GetDSCard("devastator")));
            scn.DSChooseCard(scn.GetDSCard("avenger"));
            scn.PassAllResponses();
            assertAtLocation(scn.GetDSCard("yavin4"), scn.GetDSCard("avenger")); //test2
            assertTrue(scn.IsParticipatingInBattle(scn.GetDSCard("avenger")));
            assertInZone(Zone.LOST_PILE, scn.GetDSCard("pincer")); //test3
        }
    }

    @Test
    public void ThrawnPincerDoesNotRelocateWhenAnotherCardStudied() {
        var scn = StudyInBattle("luke");
        assertFalse(Offered(scn, VirtualTableScenario.DS, scn.GetDSCard("pincer"), "Relocate"));
    }

    private void Step(VirtualTableScenario scn) {
        String decider = scn.GetDecidingPlayer();
        String prompt = scn.GetAwaitingDecision(decider).getText();
        boolean dark = decider.equals(VirtualTableScenario.DS);
        if (prompt.contains("battle destiny?") || prompt.contains("still want to forfeit")) scn.PlayerChooseYes(decider);
        else if (prompt.startsWith("Choose Activate action") && dark) scn.DSActivateMaxForceAndPass();
        else if (prompt.startsWith("Choose Activate action")) scn.LSActivateMaxForceAndPass();
        else if (prompt.contains("Required responses")) scn.PlayerDecided(decider, "0");
        else if (prompt.startsWith("Choose Force to lose or a card from battle") && dark) scn.DSPayBattleDamageFromReserveDeck();
        else if (prompt.startsWith("Choose Force to lose or a card from battle")) scn.LSPayBattleDamageFromReserveDeck();
        else if (prompt.startsWith("Choose Force to lose") && dark) scn.DSPayForceLossFromReserveDeck();
        else if (prompt.startsWith("Choose Force to lose")) scn.LSPayForceLossFromReserveDeck();
        else if (prompt.startsWith("Choose a card from battle to forfeit") && !prompt.contains("if desired"))
            scn.PlayerDecided(decider, scn.GetADParamAsList(decider, "cardId").getFirst());
        else if (MustChooseCard(scn, decider)) scn.PlayerDecided(decider, scn.GetADParamAsList(decider, "cardId").getFirst());
        else if (scn.GetAwaitingDecision(decider).getDecisionParameters().containsKey("results")) scn.PlayerDecided(decider, "0");
        else scn.PlayerPass(decider);
    }

    private boolean MustChooseCard(VirtualTableScenario scn, String decider) {
        var parameters = scn.GetAwaitingDecision(decider).getDecisionParameters();
        return parameters.containsKey("cardId") && parameters.containsKey("min") && !parameters.get("min")[0].equals("0");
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
