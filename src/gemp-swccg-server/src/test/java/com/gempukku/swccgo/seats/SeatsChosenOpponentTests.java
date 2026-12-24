package com.gempukku.swccgo.seats;

import com.gempukku.swccgo.common.GameEndReason;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.seats.SeatPlan;
import com.gempukku.swccgo.logic.decisions.AwaitingDecision;
import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

/**
 * Bill's rule (24 December 2026): with several opponents the player first chooses who is meant by a Force drain or a card
 * like Fear. p1 is Dark; in 2 against 2 the opponents are p2 and p4.
 */
public class SeatsChosenOpponentTests {
    private static final Side D = Side.DARK, L = Side.LIGHT;
    private static final String FEAR = "4_141";

    private static SeatsTable table(SeatPlan.Mode mode) {
        Map<String, String> cards = Collections.singletonMap("p1", FEAR);
        SeatsTable table = mode.isTeams() ? SeatsTable.withCards(mode, "wc96", cards, D, L, D, L) : SeatsTable.withCards(mode, "wc96", cards, D, L, L);
        table.game.startGame();
        table.playTo("p1", Phase.ACTIVATE);
        return table;
    }

    private static String last(SeatPlan.Mode mode) {
        return mode.isTeams() ? "p4" : "p3";
    }

    private static Map<String, Integer> lifeForce(SeatsTable table) {
        Map<String, Integer> amounts = new HashMap<>();
        for (String player : table.plan.getPlayers())
            amounts.put(player, table.state().getPlayerLifeForce(player));
        return amounts;
    }

    private static void assertOnlyLoses(SeatsTable table, Map<String, Integer> before, String loser, int amount) {
        for (String player : table.plan.getPlayers()) {
            if (table.state().getSeatsInPlay().isIn(player))
                assertEquals(player, before.get(player) - (player.equals(loser) ? amount : 0), table.state().getPlayerLifeForce(player));
        }
    }

    private static void assertAskedForOpponent(SeatsTable table, String... opponents) {
        assertEquals(Collections.singleton("p1"), new java.util.HashSet<>(table.feedback.getUsersPendingDecision()));
        AwaitingDecision question = table.feedback.getAwaitingDecision("p1");
        assertTrue(question.getText(), question.getText().startsWith("Choose an opponent"));
        assertEquals(Arrays.asList(opponents), Arrays.asList(question.getDecisionParameters().get("results")));
    }

    /** Plays until this player decides between the two losses of Fear, and nobody else is asked to. */
    private static void chooses(SeatsTable table, String player, String loss) throws Exception {
        assertTrue(table.pending(), table.playUntil(() -> optionsOfFear(table, player) != null, 40));
        for (String other : table.plan.getPlayers()) {
            if (!other.equals(player))
                assertEquals(other, null, optionsOfFear(table, other));
        }
        String[] options = optionsOfFear(table, player);
        assertEquals(2, options.length);
        for (int i = 0; i < options.length; i++) {
            if (options[i].contains(loss)) {
                table.answers(player, String.valueOf(i));
                return;
            }
        }
        throw new AssertionError(loss + " is not one of " + Arrays.asList(options));
    }

    private static String[] optionsOfFear(SeatsTable table, String player) {
        AwaitingDecision decision = table.feedback.getAwaitingDecision(player);
        String[] results = decision == null ? null : decision.getDecisionParameters().get("results");
        return results != null && String.join(" ", results).contains("Reserve Deck") ? results : null;
    }

    private static PhysicalCard fearInHand(SeatsTable table) {
        PhysicalCard fear = table.inHand("p1", FEAR);
        table.playTo("p1", Phase.CONTROL);
        return fear;
    }

    @Test
    public void FearIsAgainstTheOpponentChosen() throws Exception {
        //test1: p1 is asked for the opponent before anything else; that player picks a loss from hand, and only they lose
        for (SeatPlan.Mode mode : new SeatPlan.Mode[]{SeatPlan.Mode.FREE_FOR_ALL_3, SeatPlan.Mode.TWO_ON_TWO}) {
            SeatsTable table = table(mode);
            PhysicalCard fear = fearInHand(table);
            Map<String, Integer> before = lifeForce(table);
            int hand = table.state().getHand(last(mode)).size();
            table.picksCard("p1", fear);
            assertAskedForOpponent(table, "p2", last(mode));
            assertEquals(before, lifeForce(table));
            assertTrue(table.state().getHand("p1").contains(fear));
            table.answers("p1", "1");
            chooses(table, last(mode), "hand");
            assertTrue(table.pending(), table.playUntil(() -> table.state().getHand(last(mode)).size() == hand - 2, 40));
            // Cards in hand are not Life Force
            assertOnlyLoses(table, before, last(mode), 0);
        }
    }

    @Test
    public void TheChosenOpponentMayLoseFromReserveDeck() throws Exception {
        //test2: the first opponent chooses 1 Force from the top of the Reserve Deck
        for (SeatPlan.Mode mode : new SeatPlan.Mode[]{SeatPlan.Mode.FREE_FOR_ALL_3, SeatPlan.Mode.TWO_ON_TWO}) {
            SeatsTable table = table(mode);
            PhysicalCard fear = fearInHand(table);
            Map<String, Integer> before = lifeForce(table);
            int hand = table.state().getHand("p2").size();
            table.picksCard("p1", fear);
            table.answers("p1", "0");
            chooses(table, "p2", "Reserve Deck");
            assertTrue(table.pending(), table.playUntil(() -> table.state().getPlayerLifeForce("p2") < before.get("p2"), 40));
            assertOnlyLoses(table, before, "p2", 1);
            assertEquals(hand, table.state().getHand("p2").size());
        }
    }

    @Test
    public void NobodyIsAskedWhenOneOpponentIsLeft() throws Exception {
        //test3: p2 gave up; Fear and a Force drain go straight against the other opponent
        for (SeatPlan.Mode mode : new SeatPlan.Mode[]{SeatPlan.Mode.FREE_FOR_ALL_3, SeatPlan.Mode.TWO_ON_TWO}) {
            SeatsTable table = table(mode);
            PhysicalCard site = table.site();
            table.characterAt("p1", site);
            table.game.playerLost("p2", GameEndReason.LOSS__CONCEDED);
            table.game.carryOutPendingActionsUntilDecisionNeeded();
            assertTrue(table.playUntil(() -> !table.state().getSeatsInPlay().isLeaving("p2"), 100));
            PhysicalCard fear = fearInHand(table);
            table.picksCard("p1", fear);
            assertFalse(table.pending(), table.pending().contains("Choose an opponent"));
            chooses(table, last(mode), "Reserve Deck");
            table.playTo("p1", Phase.CONTROL);
            Map<String, Integer> before = lifeForce(table);
            table.picks("p1", "Force drain");
            assertFalse(table.pending(), table.pending().contains("Choose an opponent"));
            assertTrue(table.playUntil(() -> table.state().getPlayerLifeForce(last(mode)) < before.get(last(mode)) && !table.state().isDuringForceDrain(), 60));
            assertEquals(before.get("p1").intValue(), table.state().getPlayerLifeForce("p1"));
        }
    }

    @Test
    public void AForceDrainIsAgainstTheOpponentChosen() throws Exception {
        //test4: the question comes before the drain starts, a partner is not offered, and only the chosen player loses
        for (SeatPlan.Mode mode : new SeatPlan.Mode[]{SeatPlan.Mode.FREE_FOR_ALL_3, SeatPlan.Mode.TWO_ON_TWO}) {
            SeatsTable table = table(mode);
            PhysicalCard site = table.site();
            assertNotNull(table.characterAt("p1", site));
            table.playTo("p1", Phase.CONTROL);
            Map<String, Integer> before = lifeForce(table);
            table.picks("p1", "Force drain");
            assertAskedForOpponent(table, "p2", last(mode));
            assertFalse(table.state().isDuringForceDrain());
            table.answers("p1", "1");
            assertTrue(table.playUntil(() -> !table.state().isDuringForceDrain() && table.state().getPlayerLifeForce(last(mode)) < before.get(last(mode)), 60));
            assertOnlyLoses(table, before, last(mode), before.get(last(mode)) - table.state().getPlayerLifeForce(last(mode)));
        }
    }

    /** p1 has this card in hand or at a site, 9 Force, and is about to act in this phase of their own turn. */
    private static PhysicalCard ready(SeatsTable[] tables, String cardId, boolean atSite, Phase phase, Side side) {
        Side other = side == D ? L : D;
        SeatsTable table = tables[0] = SeatsTable.withCards(SeatPlan.Mode.FREE_FOR_ALL_3, "wc96", Collections.singletonMap("p1", cardId), side, other, other);
        table.game.startGame();
        table.playTo("p1", Phase.ACTIVATE);
        table.giveForce("p1", 9);
        PhysicalCard card = atSite ? table.at(table.site(), "p1", cardId) : table.inHand("p1", cardId);
        table.playTo("p1", phase);
        return card;
    }

    @Test
    public void OnlyTheActionAboutAnOpponentAsks() throws Exception {
        //test5: Imperial Command names an opponent only in its other choice; taking a card from the own Reserve Deck asks nobody
        SeatsTable[] tables = new SeatsTable[1];
        PhysicalCard command = ready(tables, "9_137", false, Phase.CONTROL, D);
        tables[0].picksCard("p1", command);
        for (int i = 0; i < 12; i++) {
            assertFalse(tables[0].pending(), tables[0].pending().contains("Choose an opponent"));
            int step = i;
            tables[0].playUntil(() -> step < 0, 1);
        }
    }

    @Test
    public void ACardAboutBothPlayersAsks() throws Exception {
        //test6: Barquin D'an's text says "both players", not "opponent"; the wager is still with one opponent
        SeatsTable[] tables = new SeatsTable[1];
        ready(tables, "7_166", true, Phase.CONTROL, D);
        Map<String, Integer> before = lifeForce(tables[0]);
        tables[0].picks("p1", "Make a 'wager'");
        assertAskedForOpponent(tables[0], "p2", "p3");
        assertEquals(before, lifeForce(tables[0]));
    }

    @Test
    public void ACardThatNeedsTheOpponentLateAsksFirst() throws Exception {
        //test7: Rey needs an opponent only after two cards are chosen; the question still comes first
        SeatsTable[] tables = new SeatsTable[1];
        PhysicalCard rey = ready(tables, "214_22", true, Phase.CONTROL, L);
        SeatsTable table = tables[0];
        for (int i = 0; i < 4; i++) {
            PhysicalCard lost = table.state().getReserveDeck("p1").get(0);
            table.state().removeCardsFromZone(Collections.singleton(lost));
            table.state().addCardToZone(lost, com.gempukku.swccgo.common.Zone.LOST_PILE, "p1");
        }
        assertTrue(table.pending(), table.playUntil(() -> table.feedback.getAwaitingDecision("p1") != null
                && table.actions("p1").contains("Choose cards from Lost Pile"), 400));
        table.picks("p1", "Choose cards from Lost Pile");
        assertAskedForOpponent(table, "p2", "p3");
        assertEquals("214_22", rey.getBlueprintId(true));
    }

    @Test
    public void ACardForEachPlayerAsksNobody() throws Exception {
        //test8: Recoil In Fear: every player draws a new hand, so there is no opponent to choose
        SeatsTable[] tables = new SeatsTable[1];
        PhysicalCard recoil = ready(tables, "4_58", false, Phase.CONTROL, L);
        SeatsTable table = tables[0];
        table.picksCard("p1", recoil);
        assertFalse(table.pending(), table.pending().contains("Choose an opponent"));
        assertTrue(table.playUntil(() -> table.plan.getPlayers().stream().allMatch(player -> table.state().getUsedPile(player).isEmpty()
                && table.state().getHand(player).size() > 0), 60));
    }
}
