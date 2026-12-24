package com.gempukku.swccgo.seats;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.seats.SeatPlan;
import org.junit.Test;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Unchanged cards in battles at a table for more than two: docs/multiplayer-study/battle-study.md. */
public class SeatsBattleCardTests {
    private static final Side D = Side.DARK, L = Side.LIGHT;

    private static SeatsTable table(SeatPlan.Mode mode, Side[] sides, String... playersAndCards) {
        Map<String, String> cards = new HashMap<>();
        for (int i = 0; i < playersAndCards.length; i += 2)
            cards.put(playersAndCards[i], playersAndCards[i + 1]);
        SeatsTable table = SeatsTable.withCards(mode, "wc96", cards, sides);
        table.game.startGame();
        table.playTo("p1", Phase.CONTROL);
        return table;
    }

    /** p1 attacks p2, the only one of their opponents who can be battled or the one with this name in the question. */
    private static void attack(SeatsTable table, PhysicalCard site, String defender) throws Exception {
        table.giveForce("p1", 5);
        table.playTo("p1", Phase.BATTLE);
        table.picks("p1", "Initiate battle");
        String[] choices = table.feedback.getAwaitingDecision("p1") == null ? null : table.feedback.getAwaitingDecision("p1").getDecisionParameters().get("results");
        if (choices != null && Arrays.asList(choices).contains(defender))
            table.answers("p1", String.valueOf(Arrays.asList(choices).indexOf(defender)));
        assertTrue(table.pending(), table.playUntil(() -> table.state().isDuringBattle(), 50));
        assertTrue(table.state().getBattleLocation() == site);
    }

    @Test
    public void NoOpponentMayCancelProtectedBattleDestiny() throws Exception {
        //test1: Vicrul, "opponent may not cancel your battle destiny draws", holds against each opponent, and only for his player
        SeatsTable table = table(SeatPlan.Mode.FREE_FOR_ALL_3, new Side[]{D, L, L}, "p1", "225_35");
        PhysicalCard site = table.site();
        table.at(site, "p1", "225_35");
        table.characterAt("p2", site);
        attack(table, site, "p2");
        List<Boolean> protectedFrom = Arrays.asList(protectedFrom(table, "p1", "p2"), protectedFrom(table, "p1", "p3"));
        assertEquals(Arrays.asList(true, true), protectedFrom);
        assertFalse(protectedFrom(table, "p1", "p1"));
        assertFalse(protectedFrom(table, "p2", "p3"));
    }

    private static boolean protectedFrom(SeatsTable table, String drawing, String canceling) {
        return table.game.getModifiersQuerying().mayNotCancelBattleDestinyDraws(table.state(), drawing, canceling, false);
    }

    @Test
    public void OnlyWhoIsInTheBattleReacts() throws Exception {
        //test2: Dash Rendar "may move as a 'react'": p2 is attacked and may, p3, who has somebody at the
        // site too but is not in the battle, may not
        SeatsTable table = table(SeatPlan.Mode.FREE_FOR_ALL_3, new Side[]{D, L, L}, "p1", "1_295,1_294", "p2", "210_12", "p3", "210_12");
        PhysicalCard[] sites = adjacentSites(table);
        table.characterAt("p1", sites[0]);
        table.characterAt("p2", sites[0]);
        table.characterAt("p3", sites[0]);
        PhysicalCard attacked = table.at(sites[1], "p2", "210_12"), outside = table.at(sites[1], "p3", "210_12");
        table.giveForce("p2", 5);
        table.giveForce("p3", 5);
        assertEquals(Arrays.asList(true, false), reactsOffered(table, sites[0], attacked, outside));
    }

    @Test
    public void ADefendingPartnerWithoutCardsThereReacts() throws Exception {
        //test3: 2 against 2: p4 has nobody at the site where partner p2 is attacked, and may react like p2
        SeatsTable table = table(SeatPlan.Mode.TWO_ON_TWO, new Side[]{D, L, D, L}, "p1", "1_295,1_294", "p2", "210_12", "p4", "210_12");
        PhysicalCard[] sites = adjacentSites(table);
        table.characterAt("p1", sites[0]);
        table.characterAt("p2", sites[0]);
        PhysicalCard attacked = table.at(sites[1], "p2", "210_12"), partner = table.at(sites[1], "p4", "210_12");
        table.giveForce("p2", 5);
        table.giveForce("p4", 5);
        assertEquals(Arrays.asList(true, true), reactsOffered(table, sites[0], attacked, partner));
        assertFalse(table.state().getBattleState().getSides().isIn("p4"));
    }

    @Test
    public void ACardThatLetsOthersReactIsForWhoIsInTheBattle() throws Exception {
        //test6: Help Me Obi-Wan Kenobi, "one Rebel may move as a 'react' to an adjacent battle site": p2 is attacked, p3 is not
        SeatsTable table = table(SeatPlan.Mode.FREE_FOR_ALL_3, new Side[]{D, L, L}, "p1", "1_295,1_294", "p2", "1_86,1_19", "p3", "1_86,1_19");
        PhysicalCard[] sites = adjacentSites(table);
        table.characterAt("p1", sites[0]);
        table.characterAt("p2", sites[0]);
        table.characterAt("p3", sites[0]);
        table.at(sites[1], "p2", "1_19");
        table.at(sites[1], "p3", "1_19");
        PhysicalCard attacked = table.inHand("p2", "1_86"), outside = table.inHand("p3", "1_86");
        table.giveForce("p2", 5);
        table.giveForce("p3", 5);
        assertEquals(Arrays.asList(true, false), reactsOffered(table, sites[0], attacked, outside));
    }

    @Test
    public void APartnerWhoReactsIsInTheBattle() throws Exception {
        //test5: 2 against 2: p4 'reacts' and is on the defenders' side with that character
        SeatsTable table = table(SeatPlan.Mode.TWO_ON_TWO, new Side[]{D, L, D, L}, "p1", "1_295,1_294", "p4", "210_12");
        PhysicalCard[] sites = adjacentSites(table);
        table.characterAt("p1", sites[0]);
        table.characterAt("p2", sites[0]);
        PhysicalCard partner = table.at(sites[1], "p4", "210_12");
        table.giveForce("p4", 5);
        attack(table, sites[0], "p2");
        assertTrue(table.pending(), table.playUntil(() -> isOffered(table, partner), 20));
        table.picksCard("p4", partner);
        // Where to? There is only the site of the battle, but it can be declined
        if (isOffered(table, "p4", sites[0]))
            table.answers("p4", String.valueOf(sites[0].getCardId()));
        assertTrue(table.pending(), table.playUntil(() -> table.pending().contains("weapons segment"), 50));
        assertTrue(String.join("; ", table.messages()), Filters.at(sites[0]).accepts(table.game, partner));
        assertEquals(Arrays.asList("p2", "p4"), table.state().getBattleState().getSides().getDefenders());
        assertTrue(Filters.participatingInBattle.accepts(table.game, partner));
        assertTrue(table.playUntil(() -> !table.state().isDuringBattle(), 300));
    }

    private static PhysicalCard[] adjacentSites(SeatsTable table) {
        PhysicalCard first = table.location("p1", "1_295"), second = table.location("p1", "1_294");
        assertTrue(Filters.adjacentSite(first).accepts(table.game, second));
        return new PhysicalCard[]{first, second};
    }

    /** Starts the battle and passes through the responses to its start: which of these two cards were offered to their players? */
    private static List<Boolean> reactsOffered(SeatsTable table, PhysicalCard site, PhysicalCard first, PhysicalCard second) throws Exception {
        boolean[] offered = new boolean[2];
        attack(table, site, "p2");
        assertTrue(table.pending(), table.playUntil(() -> {
            offered[0] |= isOffered(table, first);
            offered[1] |= isOffered(table, second);
            return table.pending().contains("weapons segment");
        }, 50));
        return Arrays.asList(offered[0], offered[1]);
    }

    private static boolean isOffered(SeatsTable table, PhysicalCard card) {
        return isOffered(table, card.getOwner(), card);
    }

    private static boolean isOffered(SeatsTable table, String player, PhysicalCard card) {
        if (table.feedback.getAwaitingDecision(player) == null)
            return false;
        String[] cards = table.feedback.getAwaitingDecision(player).getDecisionParameters().get("cardId");
        return cards != null && Arrays.asList(cards).contains(String.valueOf(card.getCardId()));
    }

    @Test
    public void ACardThatMayNotBeExcludedIsLeftOutWithItsPlayer() throws Exception {
        //test4: Coruscant: Night Club, "your characters here may not be excluded from battle", does not bring a third player in
        SeatsTable table = table(SeatPlan.Mode.FREE_FOR_ALL_3, new Side[]{D, L, L}, "p2", "200_57");
        PhysicalCard club = table.location("p2", "200_57");
        PhysicalCard attacker = table.characterAt("p1", club), defender = table.characterAt("p2", club), outside = table.characterAt("p3", club);
        attack(table, club, "p2");
        assertTrue(table.pending(), table.playUntil(() -> table.pending().contains("weapons segment"), 50));
        for (PhysicalCard inBattle : Arrays.asList(attacker, defender)) {
            assertTrue(Filters.participatingInBattle.accepts(table.game, inBattle));
            assertTrue(table.state().isCardInPlayActive(inBattle));
        }
        assertFalse(Filters.participatingInBattle.accepts(table.game, outside));
        assertFalse(table.state().isCardInPlayActive(outside));
        assertTrue(table.playUntil(() -> !table.state().isDuringBattle(), 200));
        assertTrue(table.state().isCardInPlayActive(outside));
    }

    @Test
    public void WhatEachPlayerMayDoIsForTeammatesToo() throws Exception {
        //test7: 2 against 2: M-HYD "any player may use 1 Force to turn off" is offered to its owner, both opponents and the teammate
        SeatsTable table = table(SeatPlan.Mode.TWO_ON_TWO, new Side[]{L, D, L, D}, "p1", "2_12");
        table.at(table.site(), "p1", "2_12");
        for (String player : table.plan.getPlayers())
            table.giveForce(player, 3);
        table.playTo("p1", Phase.DEPLOY);
        for (String player : table.plan.getPlayers()) {
            assertTrue(player, table.playUntil(() -> table.feedback.getAwaitingDecision(player) != null
                    && table.feedback.getAwaitingDecision(player).getText().contains(" action or Pass"), 20));
            assertTrue(player, table.actions(player).contains("Turn off"));
        }
        table.picks("p4", "Turn off");
    }
}
