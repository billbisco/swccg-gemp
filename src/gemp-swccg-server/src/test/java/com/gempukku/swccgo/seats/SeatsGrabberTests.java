package com.gempukku.swccgo.seats;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.seats.SeatPlan;
import com.gempukku.swccgo.logic.decisions.AwaitingDecision;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Grabbers take the copies of every opponent and stack them all, and never a partner's. Everyone has a Light deck with
 * The Signal; p1 has the grabber.
 */
public class SeatsGrabberTests {
    private static final String THE_SIGNAL = "6_77";
    private static final String A_TRAGEDY_HAS_OCCURRED = "13_3";
    private static final String STRIKEFORCE = "200_46";
    private static final String GRAPPLING_HOOK = "1210_126";

    private static SeatsTable table(SeatPlan.Mode mode, String grabber) {
        Map<String, String> cards = new HashMap<>();
        Side[] sides = new Side[mode.getSeats()];
        for (int i = 0; i < sides.length; i++) {
            sides[i] = Side.LIGHT;
            cards.put("p" + (i + 1), i == 0 ? THE_SIGNAL + "," + grabber : THE_SIGNAL);
        }
        SeatsTable table = SeatsTable.withCards(mode, "wc96", cards, sides);
        table.game.startGame();
        table.playTo("p1", Phase.CONTROL);
        return table;
    }

    private static PhysicalCard onTable(SeatsTable table, String grabber) {
        PhysicalCard card = table.take("p1", grabber);
        table.state().addCardToZone(card, Zone.SIDE_OF_TABLE, "p1");
        table.giveForce("p1", 3);
        return card;
    }

    /** The player plays The Signal on their own turn; true if p1 is offered to grab it. */
    private static boolean isOfferedToGrab(SeatsTable table, String player, PhysicalCard signal) throws Exception {
        table.playTo(player, Phase.CONTROL);
        table.giveForce(player, 8);
        table.playTo(player, Phase.DEPLOY);
        table.picksCard(player, signal);
        table.playUntil(() -> grabAction(table) != null || !isBeingPlayed(table, signal), 100);
        return grabAction(table) != null;
    }

    private static boolean isBeingPlayed(SeatsTable table, PhysicalCard signal) {
        return signal.getZone() == Zone.HAND || signal.getZone() == Zone.VOID;
    }

    private static String grabAction(SeatsTable table) {
        AwaitingDecision decision = table.feedback.getAwaitingDecision("p1");
        if (decision == null || decision.getDecisionParameters().get("actionText") == null)
            return null;
        return table.actions("p1").stream().filter(text -> text.contains("'grab'") || text.contains("'Grab'")).findFirst().orElse(null);
    }

    private static void finishPlaying(SeatsTable table, PhysicalCard signal) {
        assertTrue(table.playUntil(() -> !isBeingPlayed(table, signal), 100));
    }

    private static List<String> ownersOfStacked(SeatsTable table, PhysicalCard grabber) {
        List<String> owners = new ArrayList<>();
        for (PhysicalCard card : table.state().getStackedCards(grabber))
            owners.add(card.getOwner());
        Collections.sort(owners);
        return owners;
    }

    private static int extraCost(SeatsTable table, PhysicalCard signal) {
        return table.game.getModifiersQuerying().getExtraForceRequiredToPlayInterrupt(table.state(), signal);
    }

    private static void everyOpponentsCopyIsStacked(String grabberId, SeatPlan.Mode mode, boolean costsMore) throws Exception {
        SeatsTable table = table(mode, grabberId);
        PhysicalCard grabber = onTable(table, grabberId);
        PhysicalCard second = table.inHand("p2", THE_SIGNAL), third = table.inHand("p3", THE_SIGNAL);
        assertTrue(isOfferedToGrab(table, "p2", second));
        table.picks("p1", grabAction(table));
        finishPlaying(table, second);
        assertEquals(Collections.singletonList("p2"), ownersOfStacked(table, grabber));
        assertEquals(costsMore && !mode.isTeams() ? 2 : 0, extraCost(table, third));
        // From now on the copies of every opponent go there by themselves
        assertFalse(isOfferedToGrab(table, "p3", third));
        finishPlaying(table, third);
        if (!mode.isTeams()) {
            assertEquals(Arrays.asList("p2", "p3"), ownersOfStacked(table, grabber));
            return;
        }
        assertEquals("p3 is a partner", Collections.singletonList("p2"), ownersOfStacked(table, grabber));
        PhysicalCard fourth = table.inHand("p4", THE_SIGNAL);
        assertEquals(costsMore ? 2 : 0, extraCost(table, fourth));
        isOfferedToGrab(table, "p4", fourth);
        finishPlaying(table, fourth);
        assertEquals(Arrays.asList("p2", "p4"), ownersOfStacked(table, grabber));
    }

    private static void aPartnersCardIsNotOffered(String grabberId) throws Exception {
        SeatsTable table = table(SeatPlan.Mode.TWO_ON_TWO, grabberId);
        PhysicalCard grabber = onTable(table, grabberId);
        PhysicalCard partners = table.inHand("p3", THE_SIGNAL), opponents = table.inHand("p4", THE_SIGNAL);
        assertFalse(isOfferedToGrab(table, "p3", partners));
        assertTrue(isOfferedToGrab(table, "p4", opponents));
        table.picks("p1", grabAction(table));
        finishPlaying(table, opponents);
        assertEquals(Collections.singletonList("p4"), ownersOfStacked(table, grabber));
    }

    @Test
    public void AnInterruptJustPlayedInAFreeForAll() throws Exception {
        //test1: A Tragedy Has Occurred, "stack one Interrupt just played here", takes the copies of both opponents
        everyOpponentsCopyIsStacked(A_TRAGEDY_HAS_OCCURRED, SeatPlan.Mode.FREE_FOR_ALL_3, true);
    }

    @Test
    public void AnInterruptJustPlayedInTwoAgainstTwo() throws Exception {
        //test2: the same card takes the copies of both opponents; the partner plays theirs, at no extra cost
        everyOpponentsCopyIsStacked(A_TRAGEDY_HAS_OCCURRED, SeatPlan.Mode.TWO_ON_TWO, true);
        aPartnersCardIsNotOffered(A_TRAGEDY_HAS_OCCURRED);
    }

    @Test
    public void OpponentJustPlayedInAFreeForAll() throws Exception {
        //test3: Strikeforce, "if opponent just played an Interrupt", takes the copies of both opponents
        everyOpponentsCopyIsStacked(STRIKEFORCE, SeatPlan.Mode.FREE_FOR_ALL_3, false);
    }

    @Test
    public void OpponentJustPlayedInTwoAgainstTwo() throws Exception {
        //test4: the same card takes the copies of both opponents and not the partner's
        everyOpponentsCopyIsStacked(STRIKEFORCE, SeatPlan.Mode.TWO_ON_TWO, false);
        aPartnersCardIsNotOffered(STRIKEFORCE);
    }

    @Test
    public void AGrabberDeployedToGrab() throws Exception {
        //test5: Grappling Hook, "if opponent just played an Interrupt, deploy and stack that Interrupt here", against
        // any opponent and never for a partner's card
        for (String player : new String[]{"p2", "p4"}) {
            SeatsTable table = table(SeatPlan.Mode.TWO_ON_TWO, GRAPPLING_HOOK);
            PhysicalCard hook = table.inHand("p1", GRAPPLING_HOOK);
            table.giveForce("p1", 3);
            PhysicalCard signal = table.inHand(player, THE_SIGNAL);
            assertTrue(player, isOfferedToGrab(table, player, signal));
            table.picks("p1", grabAction(table));
            finishPlaying(table, signal);
            assertTrue(table.playUntil(() -> !table.state().getStackedCards(hook).isEmpty(), 50));
            assertEquals(Collections.singletonList(player), ownersOfStacked(table, hook));
        }
        SeatsTable table = table(SeatPlan.Mode.TWO_ON_TWO, GRAPPLING_HOOK);
        table.inHand("p1", GRAPPLING_HOOK);
        table.giveForce("p1", 3);
        assertFalse(isOfferedToGrab(table, "p3", table.inHand("p3", THE_SIGNAL)));
    }
}
