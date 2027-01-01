package com.gempukku.swccgo.cards.set205.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import java.util.HashSet;
import java.util.Set;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_205_012_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("trooper", "1_28");
                    put("trench", "3_63"); // Hoth: Snow Trench
                    put("perimeter", "3_56"); // Hoth: Defensive Perimeter
                }},
                new HashMap<>() {{
                    put("emperor", "205_12");
                    put("vader", "1_168");
                    put("storm", "1_194");
                    put("bast", "1_165");
                    put("motti", "1_164");
                    put("speeder", "1_310"); // Ubrikkian 9000 Z001 (landspeed 3)
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void EmperorPalpatineForeseerStatsAreCorrect() {
        /**
         * Title: Emperor Palpatine, Foreseer
         * Side: Dark
         * Type: Dark Jedi Master, Imperial
         * Uniqueness: UNIQUE
         * Destiny: 1
         * Deploy: 5
         * Power: 4
         * Ability: 7
         * Forfeit: 9
         * Icons: Dark Jedi Master, Imperial, Death Star Ii, Virtual Set 5
         * Keywords: Leader
         * Persona: Sidious
         * Set: Virtual Set 5
         * Lore: From his throne room aboard the second Death Star, Emperor Palpatine monitors activity throughout the galaxy. Leader.
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("emperor").getBlueprint();

        assertEquals("Emperor Palpatine, Foreseer", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(5, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getPower(), scn.epsilon);
        assertEquals(7, card.getAbility(), scn.epsilon);
        assertEquals(9, card.getForfeit(), scn.epsilon);
        assertEquals("From his throne room aboard the second Death Star, Emperor Palpatine monitors activity throughout the galaxy. Leader.", card.getLore());
        assertTrue(card.hasPersona(Persona.SIDIOUS));
        assertEquals(ExpansionSet.SET_5, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DARK_JEDI_MASTER);
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DARK_JEDI_MASTER);
            add(Icon.IMPERIAL);
            add(Icon.DEATH_STAR_II);
            add(Icon.VIRTUAL_SET_5);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.LEADER);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    @Test
    public void EmperorPalpatineForeseerNeverDeploysToSiteOpponentOccupies() {
        for (boolean occupied : new boolean[]{true, false}) {
            var scn = Start();
            if (occupied) scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("trooper"));
            scn.MoveCardsToHand(scn.GetDSCard("emperor"));
            DSReady(scn, 10);
            scn.DSDeployCard(scn.GetDSCard("emperor"));
            assertTrue(mayChoose(scn, VirtualTableScenario.DS, scn.GetLSStartingLocation()));
            assertEquals(!occupied, mayChoose(scn, VirtualTableScenario.DS, scn.GetDSStartingLocation()));
        }
    }

    private VirtualTableScenario Hoth(boolean occupied) {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("trench"));
        scn.MoveLocationToTable(scn.GetLSCard("perimeter"));
        if (occupied) scn.MoveCardsToLocation(scn.GetLSCard("perimeter"), scn.GetLSCard("trooper"));
        return scn;
    }

    @Test
    public void EmperorPalpatineForeseerNeverMovesToSiteOpponentOccupies() {
        for (boolean occupied : new boolean[]{true, false}) {
            var scn = Hoth(occupied);
            scn.MoveCardsToLocation(scn.GetLSCard("trench"), scn.GetDSCard("emperor"), scn.GetDSCard("storm"));
            scn.SkipToPhase(Phase.MOVE);
            scn.DSActivateForceCheat(4);
            assertTrue(scn.DSMoveAvailable(scn.GetDSCard("storm")));
            assertEquals(!occupied, scn.DSMoveAvailable(scn.GetDSCard("emperor")));
        }
    }

    @Test
    public void EmperorPalpatineForeseerIsNotCarriedToSiteOpponentOccupies() {
        for (boolean occupied : new boolean[]{true, false}) {
            var scn = Hoth(occupied);
            scn.MoveCardsToLocation(scn.GetLSCard("trench"), scn.GetDSCard("speeder"));
            scn.BoardAsPilot(scn.GetDSCard("speeder"), scn.GetDSCard("bast"));
            scn.BoardAsPassenger(scn.GetDSCard("speeder"), scn.GetDSCard("emperor"));
            scn.SkipToPhase(Phase.MOVE);
            assertEquals(!occupied, scn.DSMoveAvailable(scn.GetDSCard("speeder")));
        }
    }

    @Test
    public void EmperorPalpatineForeseerSortsTopThreeCardsOfReserveDeckOnceDuringYourTurn() {
        //test1: one card to each of Used Pile, Lost Pile and hand; test2: once per turn; test3: not in opponent's turn
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("emperor"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("motti"), scn.GetDSCard("storm"), scn.GetDSCard("bast"));
        scn.DSUseCardAction(scn.GetDSCard("emperor"), "Peek");
        Settle(scn);
        var zones = new HashSet<>(List.of(scn.GetDSCard("motti").getZone(), scn.GetDSCard("storm").getZone(), scn.GetDSCard("bast").getZone()));
        assertEquals(Set.of(Zone.HAND, Zone.USED_PILE, Zone.LOST_PILE), new HashSet<>(zones.stream().map(z -> z == Zone.TOP_OF_USED_PILE ? Zone.USED_PILE : z == Zone.TOP_OF_LOST_PILE ? Zone.LOST_PILE : z).toList())); //test1
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("emperor"), "Peek")); //test2
        StepTo(scn, VirtualTableScenario.LS, Phase.CONTROL);
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("emperor"), "Peek")); //test3
        StepTo(scn, VirtualTableScenario.DS, Phase.CONTROL);
        assertTrue(scn.DSCardActionAvailable(scn.GetDSCard("emperor"), "Peek"));
    }

    @Test
    public void EmperorPalpatineForeseerIsImmuneToAttrition() {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("emperor"), scn.GetDSCard("vader"));
        assertTrue(scn.IsImmuneToAttrition(scn.GetDSCard("emperor")));
        assertFalse(scn.IsImmuneToAttrition(scn.GetDSCard("vader")));
    }

    private void Settle(VirtualTableScenario scn) {
        for (int i = 0; i < 60 && !scn.GetAwaitingDecision(scn.GetDecidingPlayer()).getText().contains("ction or Pass")
                && !scn.GetAwaitingDecision(scn.GetDecidingPlayer()).getText().contains("segment action"); i++) Step(scn);
    }

    private void DSReady(VirtualTableScenario scn, int force) {
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSActivateForceCheat(force);
        scn.SkipToPhase(Phase.DEPLOY);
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
