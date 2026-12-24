package com.gempukku.swccgo.seats;

import com.gempukku.swccgo.common.CaptureOption;
import com.gempukku.swccgo.common.GameEndReason;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.seats.SeatPlan;
import com.gempukku.swccgo.logic.decisions.AwaitingDecision;
import com.gempukku.swccgo.logic.effects.CaptureCharacterOnTableEffect;
import com.gempukku.swccgo.logic.effects.ReleaseCaptiveEffect;
import com.gempukku.swccgo.logic.effects.choose.StealCardToLocationEffect;
import org.junit.Test;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Who owns and controls what after a capture or a theft, with three players: p1 and p3 are Dark, p2 is Light. */
public class SeatsOwnershipTests {
    private static final String BOUNTY_HUNTER = "5_91", SMUGGLER = "2_23";

    private static SeatsTable table() {
        Map<String, String> cards = new HashMap<>();
        cards.put("p1", BOUNTY_HUNTER);
        cards.put("p2", SMUGGLER);
        cards.put("p3", BOUNTY_HUNTER);
        SeatsTable table = SeatsTable.withCards(SeatPlan.Mode.FREE_FOR_ALL_3, "wc96", cards, Side.DARK, Side.LIGHT, Side.DARK);
        table.game.startGame();
        table.playTo("p1", Phase.CONTROL);
        return table;
    }

    /** p1 captures the character; a character of p3 is there as well. */
    private static void capture(SeatsTable table, PhysicalCard captor, PhysicalCard captive) throws Exception {
        table.willPerform("p1", captor, action -> new CaptureCharacterOnTableEffect(action, captive));
        assertTrue(table.playUntil(() -> table.feedback.getAwaitingDecision("p1") != null
                && table.feedback.getAwaitingDecision("p1").getText().startsWith("Choose option for capturing"), 30));
        AwaitingDecision decision = table.feedback.getAwaitingDecision("p1");
        List<String> options = Arrays.asList(decision.getDecisionParameters().get("results"));
        table.answers("p1", String.valueOf(options.indexOf(CaptureOption.SEIZE.getHumanReadable())));
        assertTrue(table.pending(), table.playUntil(() -> captive.isCaptive() && captive.getAttachedTo() != null, 30));
    }

    @Test
    public void ACaptiveIsHeldByTheCaptorAndReturnsToItsOwner() throws Exception {
        //test1: only a character of the captor can be the escort; the captive has no presence for its owner until it is released
        SeatsTable table = table();
        PhysicalCard site = table.site();
        PhysicalCard captor = table.at(site, "p1", BOUNTY_HUNTER), captive = table.at(site, "p2", SMUGGLER), other = table.at(site, "p3", BOUNTY_HUNTER);
        capture(table, captor, captive);
        assertEquals(captor, captive.getAttachedTo());
        assertEquals("p2", captive.getOwner());
        assertFalse(Filters.occupies("p2").accepts(table.game, site));
        assertTrue(Filters.occupies("p1").accepts(table.game, site));
        assertFalse(Filters.controls("p1").accepts(table.game, site));
        assertFalse(Filters.canEscortCaptiveCurrentlyEscortedByPresentWith(captor).accepts(table.game, other));
        table.willPerform("p2", captive, action -> new ReleaseCaptiveEffect(action, captive));
        assertTrue(table.playUntil(() -> !captive.isCaptive(), 50));
        assertEquals("p2", captive.getOwner());
        assertEquals("p2", captive.getZoneOwner());
    }

    @Test
    public void ACaptiveIsFreeWhenTheCaptorLeavesTheGame() throws Exception {
        //test2: p1 gives up while holding p2's character
        SeatsTable table = table();
        PhysicalCard site = table.site();
        PhysicalCard captor = table.at(site, "p1", BOUNTY_HUNTER), captive = table.at(site, "p2", SMUGGLER);
        capture(table, captor, captive);
        table.game.playerLost("p1", GameEndReason.LOSS__CONCEDED);
        table.game.carryOutPendingActionsUntilDecisionNeeded();
        assertTrue(table.playUntil(() -> !table.state().getSeatsInPlay().isLeaving("p1"), 100));
        assertFalse(captive.isCaptive());
        assertEquals("p2", captive.getOwner());
        assertEquals("p2", captive.getZoneOwner());
        assertEquals(Zone.LOST_PILE, com.gempukku.swccgo.logic.GameUtils.getZoneFromZoneTop(captor.getZone()));
    }

    @Test
    public void AStolenCardWorksForTheThief() throws Exception {
        //test3: p1 steals p2's character; it has power and presence for p1, and is an opponent's card for p2 and p3
        SeatsTable table = table();
        PhysicalCard site = table.site();
        PhysicalCard thief = table.at(site, "p1", BOUNTY_HUNTER), stolen = table.at(site, "p2", SMUGGLER);
        float before = power(table, site, "p1");
        table.willPerform("p1", thief, action -> new StealCardToLocationEffect(action, "p1", stolen));
        assertTrue(table.playUntil(() -> stolen.getOwner().equals("p1"), 50));
        assertTrue(stolen.isStolen());
        assertEquals("p1", stolen.getZoneOwner());
        assertEquals(site, stolen.getAtLocation());
        assertEquals(before + 2, power(table, site, "p1"), 0);
        assertEquals(0, power(table, site, "p2"), 0);
        assertTrue(Filters.controls("p1").accepts(table.game, site));
        assertTrue(Filters.opponents("p2").accepts(table.game, stolen));
        assertTrue(Filters.opponents("p3").accepts(table.game, stolen));
        assertFalse(Filters.opponents("p1").accepts(table.game, stolen));
    }

    @Test
    public void EachPlayerUsesTheirOwnSideOfALocation() {
        //test4: two Dark players and a Light one: icons, Force generation and side follow the deck, whoever brought the location
        SeatsTable table = table();
        PhysicalCard site = table.site();
        int dark = site.getBlueprint().getIconCount(com.gempukku.swccgo.common.Icon.DARK_FORCE), light = site.getBlueprint().getIconCount(com.gempukku.swccgo.common.Icon.LIGHT_FORCE);
        for (String player : table.plan.getPlayers())
            assertEquals(player, player.equals("p2") ? light : dark, table.game.getModifiersQuerying().getForceGenerationFromLocation(table.state(), site, player), 0);
    }

    @Test
    public void EachDarkPlayersBluffCardsHelpTheirOwnDrains() {
        //test5: Tatooine: Bluffs: a 'bluff card' of p1 adds 1 to p1's Force drain there, not to that of the other Dark player
        Map<String, String> cards = new HashMap<>();
        cards.put("p1", "2_150");
        SeatsTable table = SeatsTable.withCards(SeatPlan.Mode.FREE_FOR_ALL_3, "wc96", cards, Side.DARK, Side.LIGHT, Side.DARK);
        table.game.startGame();
        table.playTo("p1", Phase.CONTROL);
        PhysicalCard bluffs = table.location("p1", "2_150");
        Map<String, Float> before = drains(table, bluffs);
        for (String player : Arrays.asList("p1", "p3", "p3")) {
            PhysicalCard bluff = table.state().getReserveDeck(player).get(0);
            table.state().removeCardsFromZone(java.util.Collections.singleton(bluff));
            table.state().stackCard(bluff, bluffs, true, false, false);
            bluff.setBluffCard(true);
        }
        Map<String, Float> after = drains(table, bluffs);
        assertEquals(before.get("p1") + 1, after.get("p1"), 0);
        assertEquals(before.get("p3") + 2, after.get("p3"), 0);
        assertEquals(before.get("p2"), after.get("p2"));
    }

    private static Map<String, Float> drains(SeatsTable table, PhysicalCard location) {
        Map<String, Float> amounts = new HashMap<>();
        for (String player : table.plan.getPlayers()) {
            float amount = table.game.getModifiersQuerying().getForceDrainAmount(table.state(), location, player);
            amounts.put(player, amount);
        }
        return amounts;
    }

    @Test
    public void AnUnattendedCaptiveStaysWhenAPlayerLeaves() {
        //test6: You Can Either Profit By This starts with Han frozen in the Audience Chamber, on an opponent's side
        Map<String, String> cards = new HashMap<>();
        cards.put("p1", "110_4,1_11,6_81,7_131");
        SeatsTable table = SeatsTable.withCards(SeatPlan.Mode.FREE_FOR_ALL_3, "wc96", cards, Side.LIGHT, Side.DARK, Side.DARK);
        table.game.startGame();
        table.playTo("p1", Phase.CONTROL);
        PhysicalCard han = Filters.findFirstFromAllOnTable(table.game, Filters.and(Filters.Han, Filters.owner("p1")));
        assertTrue(han.isCaptive() && han.isFrozen());
        PhysicalCard location = han.getAtLocation();
        String side = han.getZoneOwner();
        assertTrue(table.state().areOpponents("p1", side));
        assertFalse(Filters.occupies("p1").accepts(table.game, location));
        table.game.playerLost(side, GameEndReason.LOSS__CONCEDED);
        table.game.carryOutPendingActionsUntilDecisionNeeded();
        assertTrue(table.playUntil(() -> !table.state().getSeatsInPlay().isLeaving(side), 100));
        assertTrue(han.isCaptive() && han.isFrozen());
        assertEquals(location, han.getAtLocation());
        assertEquals("p1", han.getOwner());
        assertTrue(table.state().getSeatsInPlay().isIn(han.getZoneOwner()));
    }

    private static float power(SeatsTable table, PhysicalCard site, String player) {
        return table.game.getModifiersQuerying().getTotalPowerAtLocation(table.state(), site, player, false, false);
    }
}
