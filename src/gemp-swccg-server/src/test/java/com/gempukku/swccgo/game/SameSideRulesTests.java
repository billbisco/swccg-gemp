package com.gempukku.swccgo.game;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.SameSideGameTests.Game;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.decisions.AwaitingDecision;
import com.gempukku.swccgo.logic.effects.EscapeDeathStarIIEffect;
import com.gempukku.swccgo.logic.timing.Action;
import com.gempukku.swccgo.logic.timing.PassthruEffect;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static com.gempukku.swccgo.game.SameSideGameTests.A;
import static com.gempukku.swccgo.game.SameSideGameTests.ALICE_DARK;
import static com.gempukku.swccgo.game.SameSideGameTests.B;
import static com.gempukku.swccgo.game.SameSideGameTests.deck;
import static com.gempukku.swccgo.game.SameSideGameTests.place;
import static com.gempukku.swccgo.game.SameSideGameTests.start;
import static com.gempukku.swccgo.game.SameSideGameTests.toFirstTurn;
import static com.gempukku.swccgo.game.SameSideNamedPlayerTests.attach;
import static com.gempukku.swccgo.game.SameSideNamedPlayerTests.card;
import static com.gempukku.swccgo.game.SameSideNamedPlayerTests.dark;
import static com.gempukku.swccgo.game.SameSideNamedPlayerTests.light;
import static com.gempukku.swccgo.game.SameSideNamedPlayerTests.putOnTable;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Same-side games: Attack Run, the rules of the Death Star II sectors, the 'escape' from Death Star II and the Hoth Energy
 * Shield go by the player, not by the seat. Every check is made for both players and with both seatings.
 */
public class SameSideRulesTests {
    /** Plays the action to its end with the first choice each time; returns who was asked what. */
    private static List<String> play(Game g, Action action) {
        for (String p : List.of(A, B))
            if (g.feedback.getAwaitingDecision(p) != null)
                g.feedback.participantDecided(p);
        boolean[] done = {false};
        action.appendAfterEffect(new PassthruEffect(action) {
            @Override
            protected void doPlayEffect(SwccgGame game) {
                done[0] = true;
            }
        });
        g.game.getActionsEnvironment().addActionToStack(action);
        g.game.carryOutPendingActionsUntilDecisionNeeded();
        List<String> asked = new ArrayList<>();
        for (int i = 0; i < 300 && !done[0]; i++)
            for (String p : List.of(A, B)) {
                AwaitingDecision d = g.feedback.getAwaitingDecision(p);
                if (d == null || done[0])
                    continue;
                asked.add(p + ": " + d.getText());
                g.feedback.participantDecided(p);
                try {
                    d.decisionMade(d.getText().contains("ptional") || d.getText().contains("or Pass") ? "" : SameSideGameTests.answer(d));
                } catch (Exception e) {
                    throw new RuntimeException(d.getText(), e);
                }
                g.game.carryOutPendingActionsUntilDecisionNeeded();
            }
        assertTrue("the action did not end: " + asked, done[0]);
        return asked;
    }

    /** Puts Endor and Death Star II, orbiting it, on the table. */
    private static PhysicalCard deathStarII(Game g, String player) {
        putOnTable(g, player, "8_157");
        PhysicalCard deathStarII = g.state().createPhysicalCard(player, VirtualTableScenario._cardLibrary, "9_142");
        deathStarII.setSystemOrbited(Title.Endor);
        g.state().addLocationToTable(g.game, deathStarII, g.state().getLocationPlacement(g.game, deathStarII, null, null).get(0));
        g.state().reapplyAffectingForCard(g.game, deathStarII);
        return deathStarII;
    }

    private static void turn(Game g, String player, Phase phase) {
        g.state().startPlayerTurn(player);
        g.state().setCurrentPhase(phase);
    }

    private static String asked(List<String> asked, String text) {
        for (String each : asked)
            if (each.contains(text))
                return each.substring(0, each.indexOf(':'));
        return null;
    }

    // ---- Attack Run ----

    @Test
    public void EitherLightPlayerMakesAnAttackRun() {
        light(new String[]{"2_42", "1_144", "1_158", "1_19", "3_43", "3_43"}, (g, player, opponent) -> {
            PhysicalCard deathStar = putOnTable(g, opponent, "7_117");
            PhysicalCard trench = putOnTable(g, player, "2_62");
            PhysicalCard attackRun = attach(g, player, "2_42", trench);
            PhysicalCard red1 = place(g, player, "1_144", deathStar);
            attach(g, player, "1_158", red1);
            PhysicalCard pilot = card(g, player, "1_19");
            g.state().removeCardsFromZone(List.of(pilot));
            g.state().attachCardInPilotCapacitySlot(pilot, red1);
            g.state().reapplyAffectingForCard(g.game, pilot);
            for (PhysicalCard destiny : new ArrayList<>(g.state().getAllPermanentCards()))
                if (destiny.getBlueprintId(true).equals("3_43") && destiny.getOwner().equals(player)) {
                    g.state().removeCardsFromZone(List.of(destiny));
                    g.state().addCardToTopOfZone(destiny, Zone.RESERVE_DECK, player);
                }
            turn(g, player, Phase.MOVE);
            List<Action> actions = attackRun.getBlueprint().getTopLevelActions(player, g.game, attackRun);
            assertEquals("offered to " + player, 1, actions.size());
            List<String> asked = play(g, actions.get(0));
            String log = SameSideGameTests.log(g);
            assertTrue(log, log.contains("is lead starfighter"));
            assertTrue(log, log.contains("Epic Event Total"));
            assertTrue(log, log.contains("Result: Succeeded"));
            assertTrue("the attacker is asked first to provide cover: " + asked, player.equals(asked(asked, "provide cover")));
            assertTrue("a regular move of the attacker", g.game.getModifiersQuerying().hasPerformedRegularMoveThisTurn(red1));
            assertEquals("pulled up", red1.getAtLocation() == null ? null : deathStar, red1.getAtLocation());
        });
    }

    @Test
    public void TheOpponentsStarfightersDoNotMoveIntoTheTrenchAsAttackers() {
        light(new String[]{"1_144"}, (g, player, opponent) -> {
            turn(g, player, Phase.MOVE);
            assertTrue(g.state().isAttackingInAttackRun(player));
            assertFalse(g.state().isAttackingInAttackRun(opponent));
            assertEquals(player, g.state().getAttackingPlayer(player));
            assertEquals(opponent, g.state().getDefendingPlayer(player));
        });
    }

    // ---- Death Star II ----

    @Test
    public void ADarkStarfighterInTheSectorsIsFreeToLeaveOnlyWithoutAStarfighterOfTheOpponent() {
        dark(new String[]{"9_153"}, (g, player, opponent) -> {
            PhysicalCard deathStarII = deathStarII(g, player), shaft = putOnTable(g, player, "9_144"), capacitors = putOnTable(g, player, "9_143");
            PhysicalCard mine = place(g, player, "9_153", capacitors);
            turn(g, player, Phase.MOVE);
            var q = g.game.getModifiersQuerying();
            assertEquals("free toward the system", 0f, q.getMoveUsingSectorMovementCost(g.state(), mine, capacitors, shaft, false, 0), 0.001f);
            place(g, opponent, "9_153", capacitors);
            assertEquals("the opponent has a starfighter there", 1f, q.getMoveUsingSectorMovementCost(g.state(), mine, capacitors, shaft, false, 0), 0.001f);
            assertTrue(deathStarII.getZone().isInPlay());
        });
    }

    @Test
    public void ADarkStarfighterDoesNotGoDeeperWithoutAStarfighterOfTheOpponent() {
        dark(new String[]{"9_153"}, (g, player, opponent) -> {
            deathStarII(g, player);
            PhysicalCard shaft = putOnTable(g, player, "9_144"), capacitors = putOnTable(g, player, "9_143");
            PhysicalCard mine = place(g, player, "9_153", shaft);
            turn(g, player, Phase.MOVE);
            var q = g.game.getModifiersQuerying();
            assertTrue(q.mayNotMoveFromLocationToLocationUsingSectorMovement(g.state(), mine, shaft, capacitors, false));
            place(g, opponent, "9_153", capacitors);
            assertFalse(q.mayNotMoveFromLocationToLocationUsingSectorMovement(g.state(), mine, shaft, capacitors, false));
        });
    }

    @Test
    public void ALightStarfighterInTheSectorsIsNeverHeldBack() {
        light(new String[]{"1_144"}, (g, player, opponent) -> {
            deathStarII(g, player);
            PhysicalCard shaft = putOnTable(g, player, "9_144"), capacitors = putOnTable(g, player, "9_143");
            PhysicalCard mine = place(g, player, "1_144", shaft);
            turn(g, player, Phase.MOVE);
            var q = g.game.getModifiersQuerying();
            assertFalse(q.mayNotMoveFromLocationToLocationUsingSectorMovement(g.state(), mine, shaft, capacitors, false));
            assertEquals(1f, q.getMoveUsingSectorMovementCost(g.state(), mine, shaft, capacitors, false, 0), 0.001f);
        });
    }

    @Test
    public void WhoeverBlowsAwayDeathStarIIEscapesFirst() {
        dark(new String[]{"9_153"}, (g, player, opponent) -> {
            deathStarII(g, opponent);
            putOnTable(g, opponent, "9_144");
            putOnTable(g, opponent, "9_143");
            PhysicalCard core = putOnTable(g, opponent, "9_146");
            place(g, player, "9_153", core);
            place(g, opponent, "9_153", core);
            turn(g, opponent, Phase.CONTROL);
            PhysicalCard source = card(g, opponent, "1_194");
            TopLevelGameTextAction action = new TopLevelGameTextAction(source, player, source.getCardId());
            action.setText("Escape");
            action.appendEffect(new EscapeDeathStarIIEffect(action));
            List<String> asked = play(g, action);
            List<String> movers = new ArrayList<>();
            for (String each : asked)
                if (each.contains("Choose starship to move"))
                    movers.add(each.substring(0, each.indexOf(':')));
            assertTrue(String.valueOf(asked), movers.size() >= 2);
            assertEquals(String.valueOf(asked), List.of(player, opponent), movers.subList(0, 2));
        });
    }

    // ---- Hoth Energy Shield ----

    private static void assertShieldStopsOnlyTheOpponent(Game g, String player, String opponent, String generatorsId, String characterId) {
        PhysicalCard generators = putOnTable(g, player, generatorsId);
        var q = g.game.getModifiersQuerying();
        String name = generatorsId + " " + player;
        assertTrue(name, q.isLocationUnderHothEnergyShield(g.state(), generators));
        assertTrue(name, q.isStoppedByHothEnergyShield(g.state(), opponent, generators));
        assertFalse(name, q.isStoppedByHothEnergyShield(g.state(), player, generators));
        assertTrue(name, q.isProhibitedFromDeployingTo(g.state(), card(g, opponent, characterId), generators, null));
        assertFalse(name, q.isProhibitedFromDeployingTo(g.state(), card(g, player, characterId), generators, null));
        assertTrue(name, Filters.underHothEnergyShieldFor(opponent).accepts(g.game, generators));
        assertFalse(name, Filters.underHothEnergyShieldFor(player).accepts(g.game, generators));
    }

    @Test
    public void TheHothEnergyShieldStopsTheOpponentOfThePlayerWhoseCardGivesIt() {
        for (String generators : new String[]{"3_61", "210_15", "1261_112"})
            light(new String[]{}, (g, player, opponent) -> assertShieldStopsOnlyTheOpponent(g, player, opponent, generators, "1_28"));
        for (String generators : new String[]{"222_9", "1282_8"})
            dark(new String[]{}, (g, player, opponent) -> assertShieldStopsOnlyTheOpponent(g, player, opponent, generators, "1_194"));
    }

    @Test
    public void DarkAgainstLightGoesByTheSides() {
        for (String owner : new String[]{A, B}) {
            Game g = start(deck("a", "2_143"), deck("b", "1_138"), ALICE_DARK);
            toFirstTurn(g);
            PhysicalCard generators = putOnTable(g, owner, owner.equals(A) ? "222_9" : "3_61");
            var q = g.game.getModifiersQuerying();
            assertTrue(q.isStoppedByHothEnergyShield(g.state(), A, generators));
            assertFalse(q.isStoppedByHothEnergyShield(g.state(), B, generators));
            assertTrue(Filters.underHothEnergyShieldFor(B).accepts(g.game, generators));
            for (String player : new String[]{A, B}) {
                turn(g, player, Phase.MOVE);
                assertEquals(B, g.state().getAttackingPlayer(player));
                assertEquals(A, g.state().getDefendingPlayer(player));
                assertTrue(g.state().isAttackingInAttackRun(B));
                assertFalse(g.state().isAttackingInAttackRun(A));
                assertEquals(List.of(B), g.state().getLightPlayersAgainst(player));
            }
            assertEquals(Side.DARK, g.state().getSide(A));
        }
    }
}
