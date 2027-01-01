package com.gempukku.swccgo.seats;

import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.save.GameSaveCodec;
import com.gempukku.swccgo.game.save.SaveBuild;
import com.gempukku.swccgo.game.save.SaveRoot;
import com.gempukku.swccgo.game.seats.SeatPlan;
import com.gempukku.swccgo.logic.decisions.AwaitingDecision;
import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** From one location a team drains the same player at most once a round (docs/multiplayer-battles.md). */
public class SeatsForceDrainTests {
    private static final Side D = Side.DARK, L = Side.LIGHT;

    private PhysicalCard _site;

    /** 2 against 2, both partners of the Dark team at the site, in p1's control phase. */
    private SeatsTable partnersAtASite(boolean noLimit) {
        SeatsTable table = SeatsTable.withStockDecks(SeatPlan.Mode.TWO_ON_TWO, "wc96", D, L, D, L);
        table.game.startGame();
        table.state().getSeatsInPlay().setTeamDrainsAgain(noLimit);
        table.playTo("p1", Phase.ACTIVATE);
        _site = table.site();
        table.characterAt("p1", _site);
        table.characterAt("p3", _site);
        table.playTo("p1", Phase.CONTROL);
        return table;
    }

    /** The player drains at the site, and picks this opponent if there is a choice. */
    private void drain(SeatsTable table, String player, String opponent) throws Exception {
        int before = table.state().getPlayerLifeForce(opponent);
        table.picks(player, "Force drain");
        String[] choice = table.feedback.getAwaitingDecision(player) == null ? null : table.feedback.getAwaitingDecision(player).getDecisionParameters().get("results");
        if (choice != null && Arrays.asList(choice).contains(opponent))
            table.answers(player, String.valueOf(Arrays.asList(choice).indexOf(opponent)));
        assertTrue(table.pending(), table.playUntil(() -> !table.state().isDuringForceDrain() && table.state().getPlayerLifeForce(opponent) < before, 100));
    }

    private boolean canDrain(SeatsTable table, String player) {
        return GameConditions.canInitiateForceDrainAtLocation(table.game, player, _site);
    }

    @Test
    public void APartnerDrainsTheOtherOpponent() throws Exception {
        //test1: p1 drains p2; p3 is not asked whom, because only p4 is left there, and p4 loses the Force
        SeatsTable table = partnersAtASite(false);
        drain(table, "p1", "p2");
        assertFalse("once a turn", canDrain(table, "p1"));
        table.playTo("p3", Phase.CONTROL);
        int second = table.state().getPlayerLifeForce("p2"), fourth = table.state().getPlayerLifeForce("p4");
        table.picks("p3", "Force drain");
        assertTrue(table.playUntil(() -> table.state().getPlayerLifeForce("p4") < fourth, 100));
        assertEquals(second, table.state().getPlayerLifeForce("p2"));
        //test2: in the next round p1 has both to choose from again
        table.playTo("p1", Phase.CONTROL);
        table.picks("p1", "Force drain");
        assertArrayEquals(new String[]{"p2", "p4"}, table.feedback.getAwaitingDecision("p1").getDecisionParameters().get("results"));
    }

    @Test
    public void AnUndoneDrainLeavesThePlayerFacingWhomTheyFacedBefore() throws Exception {
        //test1: before the drain p1 faces p2, the next opponent; while it goes on p4; after the undo p2 again
        SeatsTable table = partnersAtASite(false);
        assertEquals("p2", table.game.getOpponent("p1"));
        table.picks("p1", "Force drain");
        table.answers("p1", String.valueOf(Arrays.asList(table.feedback.getAwaitingDecision("p1").getDecisionParameters().get("results")).indexOf("p4")));
        assertTrue(table.pending(), table.playUntil(() -> !table.state().isDuringForceDrain() && !table.feedback.getUsersPendingDecision().isEmpty()
                && table.feedback.getAwaitingDecision(table.feedback.getUsersPendingDecision().iterator().next()).getText().startsWith("Choose Control action"), 100));
        assertEquals("p4", table.game.getOpponent("p1"));
        var steps = table.game.getSnapshots();
        var drain = steps.stream().filter(step -> step.getDescription().contains("Force drain")).findFirst().orElseThrow();
        table.feedback.participantDecided(table.feedback.getUsersPendingDecision().iterator().next());
        table.game.requestRestoreSnapshot(drain.getId());
        table.game.carryOutPendingActionsUntilDecisionNeeded();
        assertEquals("p2", table.game.getOpponent("p1"));
    }

    @Test
    public void NoDrainWhenNobodyIsLeftAndTheQuestionSaysWhy() throws Exception {
        //test1: p4 is out, p1 drained p2: p3 has nobody to drain there, and the question tells why
        SeatsTable table = partnersAtASite(false);
        drain(table, "p1", "p2");
        table.game.playerLost("p4", com.gempukku.swccgo.common.GameEndReason.LOSS__CONCEDED);
        table.game.carryOutPendingActionsUntilDecisionNeeded();
        table.playTo("p3", Phase.CONTROL);
        assertFalse(canDrain(table, "p3"));
        assertFalse(GameConditions.canInsteadOfForceDrainingAtLocation(table.game, "p3", _site));
        assertFalse(table.actions("p3").contains("Force drain"));
        String question = table.feedback.getAwaitingDecision("p3").getText();
        assertTrue(question, question.contains("your team already drained every opponent this round at ") && question.contains(_site.getTitle()));
        //test2: a revert or a save made now keeps it
        com.gempukku.swccgo.game.seats.SeatsInPlay copy = new com.gempukku.swccgo.logic.timing.SnapshotData().getDataForSnapshot(table.state().getSeatsInPlay());
        assertTrue(copy.isForceDrainedThisRound(_site, "p3", "p2"));
        assertFalse(copy.isForceDrainedThisRound(_site, "p2", "p2"));
        //test3: a new round, a new drain
        table.playTo("p1", Phase.CONTROL);
        assertTrue(canDrain(table, "p1"));
    }

    @Test
    public void WithoutTheLimitEachPartnerDrainsTheSamePlayer() throws Exception {
        //test1: the table option "no limit": p1 and p3 both drain p2, each in their own turn
        SeatsTable table = partnersAtASite(true);
        drain(table, "p1", "p2");
        table.playTo("p3", Phase.CONTROL);
        table.picks("p3", "Force drain");
        assertArrayEquals(new String[]{"p4", "p2"}, table.feedback.getAwaitingDecision("p3").getDecisionParameters().get("results"));
        int before = table.state().getPlayerLifeForce("p2");
        table.answers("p3", "1");
        assertTrue(table.playUntil(() -> table.state().getPlayerLifeForce("p2") < before, 100));
    }

    @Test
    public void AGameSavedWhileADrainIsOfferedStillAsksWhom() throws Exception {
        //test1: stopped and loaded while p1 may pick the Force drain: after the load p1 is asked whom, as without it
        SeatsTable table = partnersAtASite(false);
        GameSaveCodec codec = new GameSaveCodec(SeatsTable.LIBRARY, SeatsTable.FORMATS, SaveBuild.current());
        SaveRoot loaded = codec.read(codec.write(new SaveRoot(table.game, table.feedback, new HashMap<>())));
        AwaitingDecision offered = loaded.feedback().getAwaitingDecision("p1");
        int drain = Arrays.asList(offered.getDecisionParameters().get("actionText")).indexOf("Force drain");
        loaded.feedback().participantDecided("p1");
        offered.decisionMade(String.valueOf(drain));
        loaded.game().carryOutPendingActionsUntilDecisionNeeded();
        assertArrayEquals(new String[]{"p2", "p4"}, loaded.feedback().getAwaitingDecision("p1").getDecisionParameters().get("results"));
    }

    @Test
    public void AnUndercoverSpyOfAnyOpponentBlocksEveryPartner() {
        //test1: 2 against 2: one spy of p4 stops both partners, also against p2
        SeatsTable table = partnersAtASite(false);
        assertTrue(canDrain(table, "p1"));
        PhysicalCard spy = table.characterAt("p4", _site);
        table.state().putUndercover(spy);
        assertFalse(canDrain(table, "p1"));
        table.playTo("p3", Phase.CONTROL);
        assertFalse(canDrain(table, "p3"));
        //test2: a spy of a partner stops nobody
        table.state().removeCardsFromZone(Collections.singleton(spy));
        table.state().addCardToZone(spy, Zone.HAND, "p4");
        table.state().putUndercover(table.characterAt("p1", _site));
        assertTrue(canDrain(table, "p3"));
    }

    @Test
    public void AloneAnybodyElseThereStopsTheDrain() {
        //test1: free-for-all: the Undercover spy of a player who is not even asked about stops it
        SeatsTable table = SeatsTable.withStockDecks(SeatPlan.Mode.FREE_FOR_ALL_3, "wc96", D, L, D);
        table.game.startGame();
        table.playTo("p1", Phase.CONTROL);
        _site = table.site();
        table.characterAt("p1", _site);
        assertTrue(canDrain(table, "p1"));
        PhysicalCard spy = table.characterAt("p3", _site);
        table.state().putUndercover(spy);
        assertFalse(canDrain(table, "p1"));
        //test2: an opponent with presence stops it too, whoever it is
        spy.setUndercover(false);
        assertFalse(canDrain(table, "p1"));
    }
}
