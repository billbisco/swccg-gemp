package com.gempukku.swccgo.seats;

import com.gempukku.swccgo.cards.effects.PaySimultaneousDeployCostEffect;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.seats.SeatPlan;
import com.gempukku.swccgo.logic.effects.BreakCoverEffect;
import com.gempukku.swccgo.logic.effects.UseForceEffect;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Bill's rulings on special cards: docs/multiplayer-special-cards.md. */
public class SeatsSpecialCardTests extends SeatsCardScenario {
    private static final String JAWA = "1_182", BEGGAR = "1_44", U3PO = "2_107", MOS_EISLEY = "1_295";

    // "Force from each player's Force Pile"

    @Test
    public void OneOtherPlayerPaysForAJawa() throws Exception {
        //test1: p1 deploys a Jawa for 1 Force and chooses p3 for the other
        freeForAll(new Side[]{D, L, L}, "p1", JAWA + "," + MOS_EISLEY);
        deployJawa(2, 2);
        assertEquals(Arrays.asList("p2", "p3"), choices("p1"));
        says("p1", "p3");
        assertPaid(2, 1);
    }

    @Test
    public void OnlyWhoHasTheForceCanBeChosen() throws Exception {
        //test2: p2 has no Force: p3 pays and nobody is asked; when nobody has any, the Jawa cannot be deployed
        freeForAll(new Side[]{D, L, L}, "p1", JAWA + "," + MOS_EISLEY);
        deployJawa(0, 2);
        assertPaid(0, 1);
        freeForAll(new Side[]{D, L, L}, "p1", JAWA + "," + MOS_EISLEY);
        assertFalse(canDeployJawa(0, 0));
    }

    @Test
    public void ATeammateMayPay() throws Exception {
        //test3: 2 against 2: partner p3 can be chosen
        setUp(SeatPlan.Mode.TWO_ON_TWO, new Side[]{D, L, D, L}, "p1", JAWA + "," + MOS_EISLEY);
        deployJawa(1, 1);
        assertTrue(choices("p1").contains("p3"));
        says("p1", "p3");
        assertPaid(1, 0);
    }

    private PhysicalCard _jawa;

    private boolean canDeployJawa(int forceOfP2, int forceOfP3) {
        location("p1", MOS_EISLEY);
        _jawa = table.inHand("p1", JAWA);
        setCards("p1", Zone.FORCE_PILE, 3);
        setCards("p2", Zone.FORCE_PILE, forceOfP2);
        setCards("p3", Zone.FORCE_PILE, forceOfP3);
        table.playTo("p1", Phase.DEPLOY);
        String[] cards = table.feedback.getAwaitingDecision("p1") == null ? null : table.feedback.getAwaitingDecision("p1").getDecisionParameters().get("cardId");
        return cards != null && Arrays.asList(cards).contains(String.valueOf(_jawa.getCardId()));
    }

    private void deployJawa(int forceOfP2, int forceOfP3) throws Exception {
        assertTrue(table.pending(), canDeployJawa(forceOfP2, forceOfP3));
        table.picksCard("p1", _jawa);
        for (int i = 0; i < 5 && !asked("p1", "whose Force") && !Filters.in_play.accepts(table.game, _jawa); i++) {
            if (asked("p1", "Choose where"))
                table.answers("p1", ids(location("p1", MOS_EISLEY)));
            else if (!table.playUntil(() -> asked("p1", "whose Force") || Filters.in_play.accepts(table.game, _jawa), 5))
                break;
        }
    }

    private void assertPaid(int forceOfP2, int forceOfP3) {
        assertTrue(table.pending(), table.playUntil(() -> Filters.in_play.accepts(table.game, _jawa), 30));
        assertEquals(Arrays.asList(2, forceOfP2, forceOfP3), Arrays.asList(table.state().getForcePile("p1").size(),
                table.state().getForcePile("p2").size(), table.state().getForcePile("p3").size()));
    }

    // Brainiac

    @Test
    public void BrainiacTakesTheBestHand() throws Exception {
        //test4: the first Brainiac: the opponent with the most cards (forfeit); the virtual ones: the one with the fewest (power)
        freeForAll(new Side[]{L, D, L}, "p1", "2_2,1210_90,1115_8");
        takeBrainiacs("p1");
        hands(4, 2, 7);
        assertBrainiac("p1", 4, 7, 2);
        hands(4, 9, 3);
        assertBrainiac("p1", 4, 9, 3);
    }

    @Test
    public void BrainiacLeavesOutATeammate() throws Exception {
        //test5: 2 against 2: the hand of partner p3 does not count
        setUp(SeatPlan.Mode.TWO_ON_TWO, new Side[]{L, D, L, D}, "p1", "2_2,1210_90,1115_8");
        takeBrainiacs("p1");
        hands(4, 5, 9, 6);
        assertBrainiac("p1", 4, 6, 5);
        hands(4, 5, 1, 6);
        assertBrainiac("p1", 4, 6, 5);
    }

    @Test
    public void BrainiacBetweenTwoLightSidePlayers() throws Exception {
        //test6: two Light Side players: "Light Side" is the player of the card, whichever seat they got
        for (String player : Arrays.asList("p1", "p2")) {
            setUp(SeatPlan.Mode.ONE_ON_ONE, new Side[]{L, L}, player, "2_2,1210_90,1115_8");
            takeBrainiacs(player);
            hands(player.equals("p1") ? 4 : 6, player.equals("p1") ? 6 : 4);
            assertBrainiac(player, 4, 6, 6);
        }
    }

    @Test
    public void EachBenefitOfTheVirtualBrainiacNeedsOneOpponent() throws Exception {
        //test10: p1 has 4 cards: more Force from an opponent with more cards, a battle destiny from one with as many
        for (String id : Arrays.asList("1210_90", "1115_8")) {
            freeForAll(new Side[]{L, D, L}, "p1", id);
            PhysicalCard site = table.site();
            table.at(site, "p1", id);
            table.characterAt("p2", site);
            hands(4, 3, 3);
            float generation = table.game.getModifiersQuerying().getTotalForceGeneration(table.state(), "p1");
            hands(4, 3, 5);
            assertEquals(generation + 1, table.game.getModifiersQuerying().getTotalForceGeneration(table.state(), "p1"), 0);
            attack("p2");
            hands(4, 3, 5);
            int draws = table.game.getModifiersQuerying().getNumBattleDestinyDraws(table.state(), "p1", false, false);
            hands(4, 5, 4);
            assertEquals(draws + 1, table.game.getModifiersQuerying().getNumBattleDestinyDraws(table.state(), "p1", false, false));
        }
    }

    private PhysicalCard[] _brainiacs;

    /** Out of the deck, so that they do not count in a hand. */
    private void takeBrainiacs(String player) {
        _brainiacs = new PhysicalCard[]{table.take(player, "2_2"), table.take(player, "1210_90"), table.take(player, "1115_8")};
    }

    private void hands(int... sizes) {
        for (int i = 0; i < sizes.length; i++)
            setCards("p" + (i + 1), Zone.HAND, sizes[i]);
    }

    /** @param best the opponent's hand for the first Brainiac, and for the virtual ones */
    private void assertBrainiac(String player, int own, int best, int bestForVirtual) {
        List<Float> found = new ArrayList<>();
        for (PhysicalCard brainiac : _brainiacs) {
            table.state().playCardToLocation(brainiac, table.state().getTopLocations().get(0), player);
            if (brainiac == _brainiacs[0]) {
                found.add(table.game.getModifiersQuerying().getForfeit(table.state(), brainiac));
                found.add(table.game.getModifiersQuerying().getDeployCost(table.state(), brainiac));
            }
            else
                found.add(table.game.getModifiersQuerying().getPower(table.state(), brainiac));
            table.state().removeCardsFromZone(Collections.singleton(brainiac));
        }
        float power = Math.max(0, own - bestForVirtual);
        assertEquals(Arrays.asList((float) best, (float) own, power, power), found);
    }

    // Beggar

    @Test
    public void BeggarUsesTheForceOfOneOpponent() throws Exception {
        //test7: p1 has no Force and pays 2 with Force of p3, whom they choose; after that Beggar has only p3. The combo card too
        for (String card : Arrays.asList(BEGGAR, "15_24")) {
            freeForAll(new Side[]{L, D, D}, "p1", card, "p2", MOS_EISLEY);
            PhysicalCard beggar = beggarAt(card);
            setCards("p2", Zone.FORCE_PILE, 5);
            setCards("p3", Zone.FORCE_PILE, 3);
            assertEquals(5, getOpponentsForce("p1"));
            uses("p1", beggar, 2);
            assertTrue(card + " " + table.pending(), table.playUntil(() -> asked("p1", "whom?"), 20));
            assertEquals(Arrays.asList("p2", "p3"), choices("p1"));
            says("p1", "p3");
            waitFor("p1", "Choose amount of opponent's Force");
            table.answers("p1", "2");
            assertTrue(table.pending(), table.playUntil(() -> table.state().getForcePile("p3").size() == 1, 20));
            assertEquals(5, table.state().getForcePile("p2").size());
            assertEquals(1, getOpponentsForce("p1"));
        }
    }

    @Test
    public void BeggarNeverUsesTheForceOfATeammate() throws Exception {
        //test11: 2 against 2: partner p3 has the most Force, and only p2 and p4 can be chosen
        setUp(SeatPlan.Mode.TWO_ON_TWO, new Side[]{L, D, L, D}, "p1", BEGGAR, "p2", MOS_EISLEY);
        PhysicalCard beggar = beggarAt(BEGGAR);
        setCards("p2", Zone.FORCE_PILE, 2);
        setCards("p3", Zone.FORCE_PILE, 9);
        setCards("p4", Zone.FORCE_PILE, 3);
        assertEquals(3, getOpponentsForce("p1"));
        uses("p1", beggar, 1);
        assertTrue(table.pending(), table.playUntil(() -> asked("p1", "whom?"), 20));
        assertEquals(Arrays.asList("p2", "p4"), choices("p1"));
    }

    private PhysicalCard beggarAt(String blueprintId) {
        PhysicalCard site = location("p2", MOS_EISLEY);
        PhysicalCard beggar = table.take("p1", blueprintId);
        table.state().attachCard(beggar, site);
        setCards("p1", Zone.FORCE_PILE, 0);
        return beggar;
    }

    private int getOpponentsForce(String player) {
        return table.game.getModifiersQuerying().getOpponentsForceAvailableToUse(table.state(), player);
    }

    private void uses(String player, PhysicalCard source, int amount) {
        table.willPerform(player, source, action -> new UseForceEffect(action, player, amount));
    }

    @Test
    public void RticUsesOneForceOfTheChosenOpponent() throws Exception {
        //test12: R'tic H'weei, two versions, "you may use 1 Force in opponent's Force Pile": p1 pays 2 in p2's turn and chooses p3
        for (String card : Arrays.asList("200_89", "1281_6")) {
            freeForAll(new Side[]{D, L, L}, "p1", card + "," + MOS_EISLEY);
            PhysicalCard rtic = table.at(location("p1", MOS_EISLEY), "p1", card);
            table.playTo("p2", Phase.CONTROL);
            setForce(5, 5, 5);
            uses("p1", rtic, 2);
            usesForceOf("p3", "Use 1 Force in opponent's Force Pile");
            assertTrue(table.pending(), table.playUntil(() -> table.state().getForcePile("p1").size() == 4, 30));
            assertForce(4, 5, 4);
        }
    }

    @Test
    public void TheTraceUsesTheForceOfTheChosenOpponent() throws Exception {
        //test13: If The Trace Was Correct with Maul escorting Amidala, "up to 3 Force in opponent's Force Pile"
        freeForAll(new Side[]{D, L, L}, "p1", "11_80,11_54", "p2", "11_9");
        PhysicalCard site = table.site();
        PhysicalCard maul = table.at(site, "p1", "11_54"), amidala = table.at(site, "p2", "11_9");
        table.state().seizeCharacter(table.game, amidala, maul);
        onSideOfTable("p1", "11_80");
        setForce(5, 5, 5);
        uses("p1", maul, 4);
        usesForceOf("p3", "Use opponent's Force");
        waitFor("p1", "Choose amount of opponent's Force");
        table.answers("p1", "3");
        assertTrue(table.pending(), table.playUntil(() -> table.state().getForcePile("p1").size() == 4, 30));
        assertForce(4, 5, 2);
    }

    private void usesForceOf(String opponent, String action) throws Exception {
        assertTrue(table.pending(), table.playUntil(() -> isOffered("p1", action), 20));
        table.picks("p1", action);
        assertTrue(asked("p1", "whom?"));
        says("p1", opponent);
    }

    private void setForce(int... sizes) {
        for (int i = 0; i < sizes.length; i++)
            setCards("p" + (i + 1), Zone.FORCE_PILE, sizes[i]);
    }

    private void assertForce(int... sizes) {
        for (int i = 0; i < sizes.length; i++)
            assertEquals("p" + (i + 1), sizes[i], table.state().getForcePile("p" + (i + 1)).size());
    }

    @Test
    public void AJawaWithAnotherCardIsPaidByOneOtherPlayer() throws Exception {
        //test14: a Jawa deployed at the same time as his Sandcrawler: p1 pays, and p3, whom p1 chooses, as much
        freeForAll(new Side[]{D, L, L}, "p1", JAWA + ",1_309," + MOS_EISLEY);
        PhysicalCard site = location("p1", MOS_EISLEY), jawa = table.inHand("p1", JAWA), crawler = table.inHand("p1", "1_309");
        setForce(9, 9, 9);
        table.willPerform("p1", site, action -> new PaySimultaneousDeployCostEffect(action, crawler, false, 0, jawa, false, 0, site, null));
        waitFor("p1", "whose Force");
        says("p1", "p3");
        assertTrue(table.pending(), table.playUntil(() -> table.state().getForcePile("p1").size() < 9, 30));
        int left = table.state().getForcePile("p1").size();
        assertForce(left, 9, left);
    }

    @Test
    public void TheVirtualBrainiacsPiNeedsOneOpponentWithFewerCards() throws Exception {
        //test15: p1 has 5 cards. One opponent with fewer is enough, though the other has more; with none it is not offered
        for (String id : Arrays.asList("1210_90", "1115_8")) {
            assertTrue(id, isPiOffered(id, 9, 3));
            assertFalse(id, isPiOffered(id, 9, 7));
        }
    }

    private boolean isPiOffered(String id, int handOfP2, int handOfP3) throws Exception {
        freeForAll(new Side[]{L, D, D}, "p1", id + "," + LUKE, "p2", TROOPER);
        PhysicalCard site = table.site();
        table.at(site, "p1", id);
        table.at(site, "p1", LUKE);
        table.at(site, "p2", TROOPER);
        attack("p2");
        hands(5, handOfP2, handOfP3);
        boolean[] offered = {false};
        table.playUntil(() -> {
            offered[0] |= table.feedback.getAwaitingDecision("p1") != null && table.actions("p1").stream().anyMatch(action -> action.contains("Reset destiny"));
            return offered[0] || !table.state().isDuringBattle();
        }, 200);
        return offered[0];
    }

    // U-3PO

    @Test
    public void U3POHelpsWhoFightsHisPlayer() throws Exception {
        //test8: p1 has U-3PO Undercover and attacks p2; the power goes to p2, not to p1
        freeForAll(new Side[]{D, D, L}, "p1", U3PO + "," + TROOPER, "p2", TROOPER);
        PhysicalCard spy = undercoverAt(table.site());
        attack("p2");
        assertU3POHelps("p2", "p1", spy);
        assertStealing("p2", spy);
    }

    @Test
    public void U3POBetweenTwoDarkSidePlayers() throws Exception {
        //test9: two Dark Side players
        setUp(SeatPlan.Mode.ONE_ON_ONE, new Side[]{D, D}, "p1", U3PO + "," + TROOPER, "p2", TROOPER);
        PhysicalCard spy = undercoverAt(table.site());
        attack("p2");
        assertU3POHelps("p2", "p1", spy);
        assertStealing("p2", spy);
    }

    private PhysicalCard undercoverAt(PhysicalCard site) {
        table.at(site, "p1", TROOPER);
        table.at(site, "p2", TROOPER);
        PhysicalCard spy = table.at(site, "p1", U3PO);
        table.state().putUndercover(spy);
        assertTrue(spy.isUndercover());
        return spy;
    }

    private void assertU3POHelps(String helped, String other, PhysicalCard spy) {
        assertTrue(table.pending(), table.playUntil(() -> table.pending().contains("weapons segment"), 50));
        float power = table.game.getModifiersQuerying().getPower(table.state(), spy);
        assertTrue(power > 0);
        assertEquals(1 + power, table.state().getBattleState().getTotalPower(table.game, helped), 0);
        assertEquals(1, table.state().getBattleState().getTotalPower(table.game, other), 0);
    }

    private void assertStealing(String thief, PhysicalCard spy) throws Exception {
        table.willPerform(thief, spy, action -> new BreakCoverEffect(action, spy));
        waitFor(thief, "'steal'");
        says(thief, "Yes");
        assertTrue(table.pending(), table.playUntil(() -> spy.getOwner().equals(thief), 30));
    }
}
