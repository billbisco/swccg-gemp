package com.gempukku.swccgo.cards.set208.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_208_043_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("perimeter", "3_56"); // Hoth: Defensive Perimeter (3rd Marker)
                    put("ridge", "3_62"); // Hoth: North Ridge (4th Marker)
                    put("trench", "3_63"); // Hoth: Snow Trench (2nd Marker)
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("double", "208_43");
                    put("fourlom", "4_91"); // 4-LOM
                    put("danz", "2_85"); // Danz Borin
                    put("dengar", "4_100");
                    put("fettMaintenance", "13_59"); // Boba Fett, Bounty Hunter ([Maintenance])
                    put("bossk", "4_92");
                    put("fett", "5_91"); // Boba Fett
                    put("slave", "5_177"); // Slave I
                    put("houndsTooth", "4_168"); // Hound's Tooth
                    put("piett", "9_98"); // Admiral Piett
                    put("destroyer", "1_302"); // Imperial-Class Star Destroyer
                    put("st1", "1_194");
                    put("kessel", "1_288");
                    put("dantooine", "1_282");
                    put("tatooine", "1_289");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void DoubleBackStatsAreCorrect() {
        /**
         * Title: Double Back
         * Side: Dark
         * Type: Interrupt
         * Subtype: USED_OR_LOST
         * Uniqueness: UNRESTRICTED
         * Destiny: 3
         * Icons: Interrupt, Cloud City, Virtual Set 8
         * Set: Virtual Set 8
         * Lore: Having lost sight of Boba Fett, Luke was surprised by his sudden reappearance.
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("double").getBlueprint();

        assertEquals("Double Back", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(CardSubtype.USED_OR_LOST, card.getCardSubtype());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals("Having lost sight of Boba Fett, Luke was surprised by his sudden reappearance.", card.getLore());
        assertEquals(ExpansionSet.SET_8, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.CLOUD_CITY);
            add(Icon.VIRTUAL_SET_8);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSHand(scn.GetDSCard("double"));
        for (String site : new String[]{"trench", "perimeter", "ridge"}) scn.MoveLocationToTable(scn.GetLSCard(site));
        return scn;
    }

    @Test
    public void DoubleBackTakesNamedBountyHunterIntoHand() {
        var scn = Start();
        scn.SkipToPhase(Phase.CONTROL);
        String[] right = {"fourlom", "danz", "dengar", "fett"};
        for (String card : right) scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard(card));
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("fettMaintenance"), scn.GetDSCard("bossk"));
        scn.DSPlayCard(scn.GetDSCard("double"), "Take card into hand");
        scn.PassAllResponses();
        for (String card : right) assertTrue(mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard(card)));
        assertFalse(mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard("fettMaintenance")));
        assertFalse(mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard("bossk")));
        scn.DSChooseCard(scn.GetDSCard("danz"));
        scn.PassAllResponses();
        assertInHand(scn.GetDSCard("danz"));
        assertInZone(Zone.USED_PILE, scn.GetDSCard("double"));
    }

    @Test
    public void DoubleBackLetsYourBountyHunterMoveAgain() {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetLSCard("trench"), scn.GetDSCard("bossk"), scn.GetDSCard("st1"));
        scn.SkipToPhase(Phase.MOVE);
        scn.DSActivateForceCheat(5);
        scn.DSMoveCard(scn.GetDSCard("bossk"), scn.GetLSCard("perimeter"));
        scn.PassAllResponses();
        scn.LSPass();
        scn.DSPlayCard(scn.GetDSCard("double"), "additional move");
        assertTrue(scn.DSHasCardChoiceNotAvailable(scn.GetDSCard("st1")));
        scn.DSChooseCard(scn.GetDSCard("bossk"));
        scn.PassAllResponses();
        scn.DSChooseCard(scn.GetLSCard("ridge"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSCard("ridge"), scn.GetDSCard("bossk"));
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("double"));
    }

    @Test
    public void DoubleBackLetsIndependentStarshipPilotedByBountyHunterMoveAgain() {
        //only the [Independent] starship with a bounty hunter pilot; not the one with another pilot, nor another starship
        var scn = Start();
        for (String system : new String[]{"kessel", "dantooine", "tatooine"}) scn.MoveLocationToTable(scn.GetDSCard(system));
        scn.MoveCardsToLocation(scn.GetDSCard("kessel"), scn.GetDSCard("slave"), scn.GetDSCard("houndsTooth"), scn.GetDSCard("destroyer"));
        scn.BoardAsPilot(scn.GetDSCard("slave"), scn.GetDSCard("fett"));
        scn.BoardAsPilot(scn.GetDSCard("houndsTooth"), scn.GetDSCard("piett"));
        scn.BoardAsPilot(scn.GetDSCard("destroyer"), scn.GetDSCard("bossk"));
        scn.SkipToPhase(Phase.MOVE);
        scn.DSActivateForceCheat(8);
        scn.DSMoveCard(scn.GetDSCard("slave"), scn.GetDSCard("dantooine"));
        scn.PassAllResponses();
        scn.LSPass();
        scn.DSPlayCard(scn.GetDSCard("double"), "additional move");
        assertTrue(scn.DSHasCardChoiceNotAvailable(scn.GetDSCard("houndsTooth")));
        assertTrue(scn.DSHasCardChoiceNotAvailable(scn.GetDSCard("destroyer")));
        scn.DSChooseCard(scn.GetDSCard("slave"));
        scn.PassAllResponses();
        scn.DSChooseCard(scn.GetDSCard("tatooine"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSCard("tatooine"), scn.GetDSCard("slave"));
    }

    @Test
    public void DoubleBackAdditionalMoveIsOnlyDuringYourMovePhase() {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetLSCard("trench"), scn.GetDSCard("bossk"));
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("double"), "additional move"));
        scn.SkipToLSTurn(Phase.MOVE);
        scn.LSPass();
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("double"), "additional move"));
    }

    @Test
    public void DoubleBackMovesYourBountyHunterAsReact() {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetLSCard("trench"), scn.GetDSCard("bossk"));
        scn.MoveCardsToLocation(scn.GetLSCard("perimeter"), scn.GetDSCard("st1"), scn.GetLSCard("luke"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSActivateForceCheat(3);
        scn.DSActivateForceCheat(5);
        scn.LSInitiateBattle(scn.GetLSCard("perimeter"));
        PassUntil(scn, VirtualTableScenario.DS, scn.GetDSCard("double"), "react");
        scn.DSPlayCard(scn.GetDSCard("double"), "react");
        scn.DSChooseCard(scn.GetDSCard("bossk"));
        for (int i = 0; i < 12 && !scn.IsParticipatingInBattle(scn.GetDSCard("bossk")); i++) Step(scn);
        assertTrue(scn.IsParticipatingInBattle(scn.GetDSCard("bossk")));
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("double"));
    }

    @Test
    public void DoubleBackMayNotMoveNonBountyHunterAsReact() {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetLSCard("trench"), scn.GetDSCard("piett"));
        scn.MoveCardsToLocation(scn.GetLSCard("perimeter"), scn.GetDSCard("st1"), scn.GetLSCard("luke"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSActivateForceCheat(3);
        scn.LSInitiateBattle(scn.GetLSCard("perimeter"));
        for (int i = 0; i < 40 && !scn.IsReachedDamageSegment(); i++) {
            assertFalse(Offered(scn, VirtualTableScenario.DS, scn.GetDSCard("double"), "react"));
            Step(scn);
        }
        assertTrue(scn.IsReachedDamageSegment());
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
