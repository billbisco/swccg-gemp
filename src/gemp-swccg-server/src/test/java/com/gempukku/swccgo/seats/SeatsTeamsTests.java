package com.gempukku.swccgo.seats;

import com.gempukku.swccgo.common.CardCategory;
import com.gempukku.swccgo.common.GameEndReason;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.seats.SeatPlan;
import com.gempukku.swccgo.game.state.BattleState;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** 3 against 3, 4 against 4 and 2 against 2 against 2: teams with more players, and more teams. */
public class SeatsTeamsTests {
    private static final Side D = Side.DARK, L = Side.LIGHT;

    private SeatsTable table;
    private PhysicalCard site;

    /** Everybody named has a character at one site; p1 is about to do something in this phase. */
    private void setUp(SeatPlan.Mode mode, Phase phase, String... there) {
        Side[] sides = new Side[mode.getSeats()];
        for (int i = 0; i < sides.length; i++)
            sides[i] = i % 2 == 0 ? D : L;
        table = SeatsTable.withStockDecks(mode, "wc96", sides);
        table.game.startGame();
        table.playTo("p1", Phase.ACTIVATE);
        site = table.site();
        for (String player : there)
            table.characterAt(player, site);
        table.giveForce("p1", 5);
        table.playTo("p1", phase);
    }

    private BattleState battle() {
        assertTrue(table.pending(), table.playUntil(() -> table.state().isDuringBattle(), 80));
        return table.state().getBattleState();
    }

    private List<String> results(String player) {
        return Arrays.asList(table.feedback.getAwaitingDecision(player).getDecisionParameters().get("results"));
    }

    private void concedes(String player) {
        table.game.playerLost(player, GameEndReason.LOSS__CONCEDED);
        table.game.carryOutPendingActionsUntilDecisionNeeded();
        assertTrue(table.playUntil(() -> !table.state().getSeatsInPlay().isLeaving(player), 100));
    }

    @Test
    public void ThreeDefendersFightTogether() throws Exception {
        //test1: 3 against 3: the attacker's two partners there stay out, all three defenders are in it, and it is played to the end
        setUp(SeatPlan.Mode.THREE_ON_THREE, Phase.BATTLE, "p1", "p2", "p3", "p4", "p5", "p6");
        table.picks("p1", "Initiate battle");
        BattleState battle = battle();
        assertEquals(List.of("p1"), battle.getSides().getAttackers());
        assertEquals(new HashSet<>(List.of("p2", "p4", "p6")), new HashSet<>(battle.getSides().getDefenders()));
        assertTrue(table.state().isBystanderOfBattle("p3") && table.state().isBystanderOfBattle("p5"));
        assertEquals(4, battle.getAllCardsParticipating().size());
        assertTrue(table.pending(), table.playUntil(() -> !table.state().isDuringBattle(), 800));
        table.playTo("p2", Phase.ACTIVATE);
    }

    @Test
    public void FourAgainstFour() throws Exception {
        //test2: only the defenders with somebody there are in it; p3 is asked with the option that partners may join
        setUp(SeatPlan.Mode.FOUR_ON_FOUR, Phase.BATTLE, "p1", "p3", "p2", "p6", "p8");
        table.state().getSeatsInPlay().setPartnersMayJoinAttack(true);
        table.picks("p1", "Initiate battle");
        assertTrue(table.pending(), table.playUntil(() -> table.pending().startsWith("p3: ") && table.pending().contains("join?"), 40));
        assertEquals(List.of("Stay out", "Help p1"), results("p3"));
        table.answers("p3", "1");
        BattleState battle = battle();
        assertEquals(List.of("p1", "p3"), battle.getSides().getAttackers());
        assertEquals(new HashSet<>(List.of("p2", "p6", "p8")), new HashSet<>(battle.getSides().getDefenders()));
        assertTrue(table.state().isBystanderOfBattle("p4"));
        assertTrue(table.pending(), table.playUntil(() -> !table.state().isDuringBattle(), 1000));
        table.playTo("p2", Phase.ACTIVATE);
    }

    @Test
    public void ATeamIsBattledAsAWhole() throws Exception {
        //test3: 2 against 2 against 2: p1 chooses teams, not players; the players of the third team are asked to join
        setUp(SeatPlan.Mode.THREE_TEAMS_OF_TWO, Phase.BATTLE, "p1", "p2", "p3", "p4", "p5", "p6");
        table.picks("p1", "Initiate battle");
        List<String> choices = results("p1");
        assertEquals(choices.toString(), 4, choices.size());
        assertTrue(choices.toString(), choices.contains("p2 and p5") && choices.contains("p3 and p6") && choices.contains("Cancel"));
        table.answers("p1", String.valueOf(choices.indexOf("p2 and p5")));
        for (String player : new String[]{"p3", "p6"}) {
            assertTrue(table.pending(), table.playUntil(() -> table.pending().startsWith(player + ": ") && table.pending().contains("join?"), 40));
            table.answers(player, player.equals("p3") ? "2" : "0");
        }
        BattleState battle = battle();
        assertEquals(List.of("p1"), battle.getSides().getAttackers());
        assertEquals(new HashSet<>(List.of("p2", "p5", "p3")), new HashSet<>(battle.getSides().getDefenders()));
        assertTrue(table.state().isBystanderOfBattle("p4") && table.state().isBystanderOfBattle("p6"));
        assertTrue(table.pending(), table.playUntil(() -> !table.state().isDuringBattle(), 1000));
        table.playTo("p2", Phase.ACTIVATE);
    }

    @Test
    public void SitesWhenTheDecksHaveNoneLeft() throws Exception {
        //test6: the tests can put more sites on table than the decks hold
        setUp(SeatPlan.Mode.FOUR_ON_FOUR, Phase.CONTROL, "p1", "p2");
        for (int i = 0; i < 4; i++)
            table.site();
        for (String player : table.plan.getPlayers()) {
            for (PhysicalCard card : new ArrayList<>(table.state().getReserveDeck(player))) {
                if (card.getBlueprint().getCardCategory() == CardCategory.LOCATION)
                    table.state().removeCardsFromZone(Collections.singleton(card));
            }
            for (PhysicalCard card : new ArrayList<>(table.state().getHand(player))) {
                if (card.getBlueprint().getCardCategory() == CardCategory.LOCATION)
                    table.state().removeCardsFromZone(Collections.singleton(card));
            }
        }
        int before = table.state().getTopLocations().size();
        PhysicalCard first = table.site(), second = table.site();
        assertEquals(before + 2, table.state().getTopLocations().size());
        assertTrue(Filters.exterior_site.accepts(table.game, first) && Filters.exterior_site.accepts(table.game, second));
        table.characterAt("p1", first);
        table.characterAt("p2", first);
        table.playTo("p1", Phase.BATTLE);
        table.picks("p1", "Initiate battle");
        assertTrue(battle().getSides().isIn("p2"));
    }

    @Test
    public void ThreePartnersDrainThreeOpponents() throws Exception {
        //test4: 3 against 3, all partners control one site: each round each of the opponents is drained there once
        setUp(SeatPlan.Mode.THREE_ON_THREE, Phase.CONTROL, "p1", "p3", "p5");
        drain("p1", List.of("p2", "p4", "p6"), "p4");
        table.playTo("p3", Phase.CONTROL);
        drain("p3", List.of("p6", "p2"), "p2");
        table.playTo("p5", Phase.CONTROL);
        drain("p5", List.of(), "p6");
        table.playTo("p1", Phase.CONTROL);
        assertTrue(table.actions("p1").contains("Force drain"));
    }

    private void drain(String player, List<String> choice, String opponent) throws Exception {
        int before = table.state().getPlayerLifeForce(opponent);
        table.picks(player, "Force drain");
        if (!choice.isEmpty()) {
            assertEquals(new HashSet<>(choice), new HashSet<>(results(player)));
            table.answers(player, String.valueOf(results(player).indexOf(opponent)));
        }
        assertTrue(table.pending(), table.playUntil(() -> !table.state().isDuringForceDrain() && table.state().getPlayerLifeForce(opponent) < before, 150));
    }

    @Test
    public void TheOtherTeamsPlayOnWhenOneIsOut() {
        //test5: 2 against 2 against 2: the second team is out, the first and the third go on; then the first wins, also its player who is out
        setUp(SeatPlan.Mode.THREE_TEAMS_OF_TWO, Phase.CONTROL);
        concedes("p2");
        concedes("p5");
        assertFalse(table.game.isFinished());
        table.playTo("p3", Phase.ACTIVATE);
        assertEquals(new HashSet<>(List.of("p3", "p6")), new HashSet<>(table.state().getOpponents("p1")));
        table.playTo("p1", Phase.ACTIVATE);
        concedes("p4");
        assertFalse(table.game.isFinished());
        concedes("p3");
        table.game.playerLost("p6", GameEndReason.LOSS__CONCEDED);
        table.game.carryOutPendingActionsUntilDecisionNeeded();
        assertTrue(table.playUntil(() -> table.game.isFinished(), 100));
        assertEquals(new HashSet<>(List.of("p1", "p4")), new HashSet<>(table.game.getWinners()));
    }
}
