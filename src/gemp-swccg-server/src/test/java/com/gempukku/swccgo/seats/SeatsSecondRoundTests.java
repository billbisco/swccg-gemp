package com.gempukku.swccgo.seats;

import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.common.GameEndReason;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.TargetId;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.seats.SeatPlan;
import com.gempukku.swccgo.game.seats.SeatsInPlay;
import com.gempukku.swccgo.logic.effects.LoseCardFromTableEffect;
import com.gempukku.swccgo.logic.modifiers.DestinyDrawForActionSourceModifier;
import com.gempukku.swccgo.logic.modifiers.ImmuneToAttritionModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;
import com.gempukku.swccgo.logic.modifiers.PowerModifier;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Bill's second round of rulings: docs/multiplayer-special-cards.md. */
public class SeatsSecondRoundTests extends SeatsCardScenario {
    private static final String VADER = "1_168", HAN = "1_11", REBEL = "1_28", VISAGE = "4_135";

    private SeatsInPlay seats() {
        return table.state().getSeatsInPlay();
    }

    private int[] lost() {
        return table.plan.getPlayers().stream().mapToInt(player -> table.state().getLostPile(player).size()).toArray();
    }

    /** What everybody loses until p1's next Control phase; p1 names these players when asked "whom?", one after the other. */
    private int[] lossesInARound(String... chosen) throws Exception {
        int[] before = lost();
        List<String> names = new ArrayList<>(Arrays.asList(chosen));
        boolean[] left = {false};
        while (!table.playUntil(() -> {
            left[0] |= !table.state().getCurrentPlayerId().equals("p1");
            return asked("p1", ": whom?") || left[0] && table.state().getCurrentPlayerId().equals("p1") && table.state().getCurrentPhase() == Phase.CONTROL;
        }, 3000) || asked("p1", ": whom?")) {
            assertTrue(table.pending(), asked("p1", ": whom?") && !names.isEmpty());
            says("p1", names.remove(0));
        }
        assertEquals(Collections.emptyList(), names);
        int[] after = lost();
        for (int i = 0; i < after.length; i++)
            after[i] -= before[i];
        return after;
    }

    private static void assertLosses(int[] actual, int... expected) {
        assertEquals(Arrays.toString(expected), Arrays.toString(actual));
    }

    /** A card in play on this site or card, as if it had been deployed there. */
    private PhysicalCard put(String player, String blueprintId, PhysicalCard on) {
        PhysicalCard card = table.take(player, blueprintId);
        table.state().attachCard(card, on);
        return card;
    }

    private PhysicalCard onSideOf(String side, String owner, String blueprintId) {
        PhysicalCard card = table.take(owner, blueprintId);
        table.state().addCardToZone(card, Zone.SIDE_OF_TABLE, side);
        return card;
    }

    // Row 2

    @Test
    public void VisageHurtsItsOwnerAndOneOpponentTwiceARound() throws Exception {
        //test1: Visage Of The Emperor: at the end of p1's and of p2's turn p1 loses 1 and names an opponent who does; nothing after p3's turn
        for (String[] chosen : new String[][]{{"p3", "p3"}, {"p2", "p3"}, {"p2", "p2"}}) {
            freeForAll(new Side[]{D, L, L}, "p1", VISAGE);
            put("p1", VISAGE, table.site());
            int second = Collections.frequency(Arrays.asList(chosen), "p2");
            assertLosses(lossesInARound(chosen), 2, second, 2 - second);
        }
    }

    @Test
    public void VisageCountsEveryTurnWithTheTableOption() throws Exception {
        //test2: Visage Of The Emperor as printed: everybody loses 1 at the end of every turn, and nobody is asked
        freeForAll(new Side[]{D, L, L}, "p1", VISAGE);
        seats().setEveryTurnCounted(true);
        put("p1", VISAGE, table.site());
        assertLosses(lossesInARound(), 3, 3, 3);
    }

    @Test
    public void VisageNeverHurtsAPartner() throws Exception {
        //test3: Visage Of The Emperor in 2 against 2: p1 can name p2 or p4, not the partner p3
        setUp(SeatPlan.Mode.TWO_ON_TWO, new Side[]{D, L, D, L}, "p1", VISAGE);
        put("p1", VISAGE, table.site());
        waitForLong("p1", ": whom?");
        assertEquals(Arrays.asList("p2", "p4"), choices("p1"));
        assertLosses(lossesInARound("p4", "p2"), 2, 1, 0, 1);
    }

    @Test
    public void VisageGoesOnWhenTheNextPlayerIsOut() throws Exception {
        //test4: p2 goes out: p3 is the next player and the only opponent, so nobody is asked
        freeForAll(new Side[]{D, L, L}, "p1", VISAGE);
        put("p1", VISAGE, table.site());
        table.game.playerLost("p2", GameEndReason.LOSS__CONCEDED);
        table.game.carryOutPendingActionsUntilDecisionNeeded();
        assertTrue(table.pending(), table.playUntil(() -> !seats().isLeaving("p2"), 100));
        int[] losses = lossesInARound();
        assertEquals(2, losses[0]);
        assertEquals(2, losses[2]);
    }

    @Test
    public void EachPlayerMayHaveAVisage() throws Exception {
        //test5: p1 and p2 each have one: p1's works after the turns of p1 and p2, p2's after those of p2 and p3
        freeForAll(new Side[]{D, D, L}, "p1", VISAGE, "p2", VISAGE);
        put("p1", VISAGE, table.site());
        put("p2", VISAGE, table.site());
        int[] losses = lossesInARound("p3", "p3");
        // p2 names somebody with the simplest answer: 2 more for p1 or p3
        assertEquals(Arrays.toString(losses), 2, losses[1]);
        assertEquals(Arrays.toString(losses), 6, losses[0] + losses[2]);
    }

    private void waitForLong(String player, String text) {
        assertTrue(table.pending(), table.playUntil(() -> asked(player, text), 1000));
    }

    // Row 3

    @Test
    public void MournfulRoarCountsEveryTurnWithTheTableOption() throws Exception {
        //test6: Mournful Roar on p2's Chewie: 2 Force a round, 3 with the table option
        for (boolean everyTurn : new boolean[]{false, true}) {
            freeForAll(new Side[]{D, L, L}, "p1", "3_108", "p2", "2_3");
            seats().setEveryTurnCounted(everyTurn);
            put("p1", "3_108", table.at(table.site(), "p2", "2_3"));
            assertLosses(lossesInARound(), 0, everyTurn ? 3 : 2, 0);
        }
    }

    // Row 4

    @Test
    public void TheLoserOfTheBattlePaysForAdvantage() throws Exception {
        //test7: Advantage: p3's Vader is lost in a battle against p2 and p3, so p3 pays in their own move phase, 1 or 2 Force
        freeForAll(new Side[]{L, D, D}, "p1", "5_16," + LUKE, "p2", TROOPER, "p3", VADER);
        PhysicalCard site = table.site();
        table.at(site, "p2", TROOPER);
        assertPaysOnly("5_16", table.at(site, "p1", LUKE), table.at(site, "p3", VADER), 2);
    }

    @Test
    public void TheLoserOfTheBattlePaysForAStarfighter() throws Exception {
        //test8: Legendary Starfighter on the Falcon and Pride Of The Empire on a TIE/ln: 2 Force from p3, who lost the starship
        for (String[] each : new String[][]{{"7_68", "1_143", "1_304"}, {"7_236", "1_304", "1_146"}}) {
            boolean light = each[0].equals("7_68");
            freeForAll(light ? new Side[]{L, D, D} : new Side[]{D, L, L}, "p1", each[0] + "," + each[1] + (light ? ",1_126," + HAN : ""), "p2", each[2] + (light ? "" : ",1_126," + HAN), "p3", each[2] + (light ? "" : "," + HAN));
            PhysicalCard system = location(light ? "p1" : "p2", "1_126");
            PhysicalCard second = table.at(system, "p2", each[2]), third = table.at(system, "p3", each[2]), mine = table.at(system, "p1", each[1]);
            // These starships need a pilot
            for (PhysicalCard ship : light ? new PhysicalCard[]{mine} : new PhysicalCard[]{second, third})
                table.state().attachCardInPilotCapacitySlot(table.take(ship.getOwner(), HAN), ship);
            assertPaysOnly(each[0], mine, third, 2);
        }
    }

    /** p1 beats p2 and p3; p3's card is lost, p1 deploys the Effect, and a round costs p3 this much and p2 nothing. */
    private void assertPaysOnly(String effect, PhysicalCard mine, PhysicalCard lost, int amount) throws Exception {
        PhysicalCard card = table.inHand("p1", effect);
        table.game.getModifiersEnvironment().addUntilEndOfTurnModifier(new PowerModifier(mine, mine, 12));
        table.game.getModifiersEnvironment().addUntilEndOfTurnModifier(new ImmuneToAttritionModifier(mine));
        attack("p2 and p3");
        assertTrue(table.pending(), table.playUntil(() -> GameConditions.isDuringBattleWonBy(table.game, "p1"), 300));
        if (lost.getZone().isInPlay())
            table.willPerform("p1", mine, action -> new LoseCardFromTableEffect(action, lost));
        while (!table.state().getLostPile("p3").contains(lost) || !canUse("p1", card)) {
            assertTrue(table.pending() + table.messages(), table.state().isDuringBattle());
            table.playUntil(() -> false, 1);
        }
        table.picksCard("p1", card);
        table.answers("p1", ids(mine));
        assertTrue(table.pending(), table.playUntil(() -> card.getZone() == Zone.ATTACHED, 20));
        assertEquals("p3", card.getWhileInPlayData().getOpponentMeant());
        assertTrue(table.pending(), table.playUntil(() -> !table.state().isDuringBattle(), 300));
        assertEquals(Zone.ATTACHED, card.getZone());
        assertLosses(lossesInARound(), 0, 0, amount);
        // Nobody else pays when p3 is out
        table.game.playerLost("p3", GameEndReason.LOSS__CONCEDED);
        table.game.carryOutPendingActionsUntilDecisionNeeded();
        assertTrue(table.pending(), table.playUntil(() -> !seats().isLeaving("p3"), 100));
        assertEquals(0, lossesInARound()[1]);
        assertEquals(Zone.ATTACHED, card.getZone());
    }

    private boolean canUse(String player, PhysicalCard card) {
        if (table.feedback.getAwaitingDecision(player) == null)
            return false;
        String[] cards = table.feedback.getAwaitingDecision(player).getDecisionParameters().get("cardId");
        return cards != null && !table.actions(player).isEmpty() && Arrays.asList(cards).contains(String.valueOf(card.getCardId()));
    }

    // Row 5

    @Test
    public void CivilDisorderComparesYouWithOneOpponent() throws Exception {
        //test9: Civil Disorder and Ability, Ability, Ability on p2's side: p2 pays 2 for not deploying, p3 nothing; p3's cards never count
        for (String[] each : new String[][]{{"5_20", LUKE, VADER}, {"5_110", VADER, LUKE}}) {
            for (boolean option : new boolean[]{false, true}) {
                Side side = each[0].equals("5_20") ? L : D, other = side == D ? L : D;
                String extra = other == D ? "9_109" : "1_17";
                freeForAll(new Side[]{side, other, other}, "p1", each[0] + "," + each[1], "p2", each[2] + "," + extra, "p3", each[2] + "," + extra);
                seats().setSideCardForEachOpponent(option);
                PhysicalCard site = table.site();
                table.at(site, "p1", each[1]);
                table.at(site, "p2", each[2]);
                table.at(site, "p3", each[2]);
                table.at(site, "p3", extra);
                PhysicalCard card = onSideOf("p2", "p1", each[0]);
                assertLosses(lossesInARound(), 0, 2, 0);
                assertEquals(each[0], Zone.SIDE_OF_TABLE, card.getZone());
                table.at(site, "p2", extra);
                table.playTo("p1", Phase.DRAW);
                assertTrue(table.playUntil(() -> table.state().getLostPile("p1").contains(card), 100));
            }
        }
    }

    // Row 6

    @Test
    public void ReinforcementsCompareYouWithEachOpponentAlone() throws Exception {
        //test10: all versions: 2 cards of each of two opponents are not more than your 2; 3 of one of them are
        String lights = REBEL + "," + REBEL + "," + REBEL, darks = TROOPER + "," + TROOPER + "," + TROOPER;
        // With ability, for the later versions
        String able = "1_19,1_17,1_11", ableDark = "1_168,9_109,1_179";
        for (String each : new String[]{"1_106:L", "1_251:D", "1210_160:L", "1102_18:L", "1210_61:D", "1102_37:D", "1261_92:L", "2210_160:L", "2210_1160:L", "2210_2160:L"}) {
            boolean light = each.endsWith("L"), ability = !each.startsWith("1_");
            String id = each.split(":")[0], mine = light ? ability ? able : lights : ability ? ableDark : darks, theirs = light ? ability ? ableDark : darks : ability ? able : lights;
            Side side = light ? L : D, other = light ? D : L;
            freeForAll(new Side[]{side, other, other}, "p1", id + "," + mine, "p2", theirs, "p3", theirs);
            PhysicalCard card = table.inHand("p1", id), site = table.site();
            table.giveForce("p1", 3);
            PhysicalCard inLostPile = table.state().getReserveDeck("p1").get(0);
            table.state().removeCardsFromZone(Collections.singleton(inLostPile));
            table.state().addCardToTopOfZone(inLostPile, Zone.LOST_PILE, "p1");
            for (int i = 0; i < 2; i++) {
                table.at(site, "p1", mine.split(",")[i]);
                table.at(site, "p2", theirs.split(",")[i]);
                table.at(site, "p3", theirs.split(",")[i]);
            }
            table.playTo("p1", Phase.DEPLOY);
            assertFalse(each, canUse("p1", card));
            table.at(site, "p3", theirs.split(",")[2]);
            table.playTo("p1", Phase.MOVE);
            assertTrue(each + " " + table.pending(), canUse("p1", card));
        }
    }

    // Row 7

    @Test
    public void ForceInOpponentsTurnsOnceBetweenYourTurns() throws Exception {
        //test11: Another Pathetic Lifeform and others: in p2's or in p3's turn, not in both; again after p1's next turn. Option: in both
        for (String id : new String[]{"12_143", "12_39", "211_8", "221_27"}) {
            forceInOpponentsTurn(id);
            assertEquals(id, Arrays.asList("p2", "p2"), forceUsed(3, true));
            forceInOpponentsTurn(id);
            assertEquals(id, Arrays.asList("p3", "p3"), forceUsed(3, false));
            forceInOpponentsTurn(id);
            seats().setForceEachOpponentsTurn(true);
            assertEquals(id, Arrays.asList("p2", "p3", "p2", "p3"), forceUsed(3, true));
        }
    }

    private void forceInOpponentsTurn(String id) throws Exception {
        Side side = id.equals("12_39") ? L : D, other = side == D ? L : D;
        freeForAll(new Side[]{side, other, other}, "p1", id + "," + (side == D ? TROOPER + ",6_162,6_168,6_103,6_110" : REBEL), "p2", side == D ? HAN : TROOPER);
        PhysicalCard site = table.site();
        table.at(site, "p1", side == D ? TROOPER : REBEL);
        PhysicalCard card = table.take("p1", id);
        if (id.equals("211_8")) {
            PhysicalCard han = table.at(site, "p2", HAN);
            table.state().seizeCharacter(table.game, han, table.state().getCardsAtLocation(site).stream().filter(c -> c.getBlueprintId(true).equals(TROOPER)).findFirst().get());
            han.setFrozen(true);
            table.state().attachCard(card, site);
        }
        else {
            if (id.equals("221_27")) {
                PhysicalCard chamber = location("p1", "6_162");
                location("p1", nalHutta());
                PhysicalCard alien = table.create("p1", "6_103");
                table.state().playCardToLocation(alien, chamber, "p1");
            }
            table.state().addCardToZone(card, Zone.SIDE_OF_TABLE, "p1");
        }
    }

    private String nalHutta() {
        return "6_168";
    }

    /** In whose turns p1 takes the Force in the rounds until p1's turn this many times; early: as soon as it is offered, else only in p3's turn. */
    private List<String> forceUsed(int p1Turns, boolean early) throws Exception {
        List<String> used = new ArrayList<>();
        int turns = 1;
        String turn = "p1";
        while (turns < p1Turns) {
            String now = table.state().getCurrentPlayerId();
            if (!now.equals(turn) && now.equals("p1"))
                turns++;
            turn = now;
            if (turns < p1Turns && isOffered("p1", "Activate 1 Force") && !now.equals("p1") && (early || now.equals("p3"))) {
                used.add(now);
                table.picks("p1", "Activate 1 Force");
            }
            else
                table.playUntil(() -> false, 1);
        }
        return used;
    }

    // Row 9

    @Test
    public void OrderToEngageIsAboutYouAndOneOpponent() throws Exception {
        //test12: Order To Engage on p2's side: no battle where p1 and p2 are: p2 loses 3. p3 at the same site loses nothing; two copies cost 6
        for (boolean option : new boolean[]{false, true}) {
            freeForAll(new Side[]{L, D, L}, "p1", "4_30," + REBEL, "p2", TROOPER, "p3", "4_30," + REBEL);
            seats().setSideCardForEachOpponent(option);
            PhysicalCard site = table.site();
            table.at(site, "p1", REBEL);
            table.at(site, "p3", REBEL);
            onSideOf("p2", "p1", "4_30");
            assertLosses(lossesInARound(), 0, 0, 0);
            table.at(site, "p2", TROOPER);
            assertLosses(lossesInARound(), 0, 3, 0);
            onSideOf("p2", "p3", "4_30");
            assertLosses(lossesInARound(), 0, 6, 0);
        }
    }

    // Row 10

    @Test
    public void OnlyAnOpponentsJediStopsHuntDown() throws Exception {
        //test13: Hunt Down And Destroy The Jedi, all versions, in 2 against 2: the partner's Luke does not count, an opponent's does
        for (String id : new String[]{"7_297", "213_31", "601_87", "1117_17", "2240_58", "2240_1058"}) {
            huntDown(id, "p3");
            assertTrue(id, table.playUntil(() -> objective.isFlipped(), 200));
            // It stays, until p2's Luke comes
            table.playTo("p2", Phase.CONTROL);
            assertTrue(id, objective.isFlipped());
            table.at(table.site(), "p2", LUKE);
            assertTrue(id, table.playUntil(() -> !objective.isFlipped(), 300));
            huntDown(id, "p4");
            table.playTo("p2", Phase.CONTROL);
            assertFalse(id, objective.isFlipped());
        }
    }

    private PhysicalCard objective;

    private void huntDown(String id, String lukesPlayer) throws Exception {
        setUp(SeatPlan.Mode.TWO_ON_TWO, new Side[]{D, L, L, L}, "p1", id + "," + VADER, "p2", LUKE, lukesPlayer, LUKE);
        objective = table.takeFromAnywhere("p1", id);
        table.state().addCardToZone(objective, Zone.SIDE_OF_TABLE, "p1");
        objective.setObjectiveDeploymentComplete(true);
        table.at(table.site(), "p1", VADER);
        table.at(table.site(), lukesPlayer, LUKE);
    }

    @Test
    public void SenseIsHarderForEverybody() throws Exception {
        //test14: Hunt Down And Destroy The Jedi: 4 is added to the destiny for Sense and Alter of every player, the owner and the partner too
        setUp(SeatPlan.Mode.TWO_ON_TWO, new Side[]{D, L, D, L}, "p1", "7_297,1_267,1_234", "p2", "1_109,1_71", "p3", "1_267,1_234", "p4", "1_109,1_71");
        objective = table.takeFromAnywhere("p1", "7_297");
        for (String player : table.plan.getPlayers()) {
            boolean dark = seats().getSide(player) == D;
            for (String id : dark ? new String[]{"1_267", "1_234"} : new String[]{"1_109", "1_71"}) {
                PhysicalCard source = table.inHand(player, id);
                assertTrue(id + " is " + source.getTitle(), Filters.or(Filters.Sense, Filters.Alter).accepts(table.game, source));
                objective.setObjectiveDeploymentComplete(true);
                table.state().addCardToZone(objective, Zone.SIDE_OF_TABLE, "p1");
                float added = 0;
                for (Modifier modifier : table.game.getModifiersQuerying().getModifiersAffecting(table.state(), source)) {
                    if (modifier instanceof DestinyDrawForActionSourceModifier)
                        added += modifier.getDestinyDrawFromSourceCardModifier(player, table.state(), table.game.getModifiersQuerying(), source);
                }
                assertEquals(player + " " + source.getTitle(), 4, added, 0);
                table.state().removeCardsFromZone(Collections.singleton(objective));
            }
        }
    }

    // Row 1

    @Test
    public void TheBaitMayTargetAnotherPlayersLuke() throws Exception {
        //test15: We're The Bait on p2's captive Han, target p3's Luke: may be deployed, p2 pays 2 in their draw phase, and p3's Luke cancels it by coming there
        freeForAll(new Side[]{D, L, L}, "p1", "5_128," + TROOPER, "p2", HAN, "p3", LUKE);
        PhysicalCard site = table.site(), other = table.site();
        PhysicalCard han = table.at(site, "p2", HAN), luke = table.at(other, "p3", LUKE);
        table.state().seizeCharacter(table.game, han, table.at(site, "p1", TROOPER));
        PhysicalCard bait = table.inHand("p1", "5_128");
        table.giveForce("p1", 8);
        table.playTo("p1", Phase.DEPLOY);
        assertTrue(table.pending(), canUse("p1", bait));
        table.picksCard("p1", bait);
        table.answers("p1", ids(han));
        table.answers("p1", ids(luke));
        assertTrue(table.pending(), table.playUntil(() -> bait.getZone() == Zone.ATTACHED, 30));
        assertEquals(han, bait.getAttachedTo());
        assertEquals(luke, bait.getTargetedCard(table.state(), TargetId.UTINNI_EFFECT_TARGET_1));
        assertLosses(lossesInARound(), 0, 2, 0);
        table.state().moveCardToLocation(luke, site);
        table.playTo("p2", Phase.CONTROL);
        assertTrue("" + bait.getZone(), table.state().getLostPile("p1").contains(bait));
    }

    // Rows 11 and 12

    @Test
    public void EveryPlayerMeansEveryPlayer() throws Exception {
        //test16: Beru Stew: all three activate 2 Force. Recoil In Fear and Uncertain Is The Future: the Used Piles and hands of all three go into the Reserve Decks
        freeForAll(new Side[]{L, D, D}, "p1", "1_72");
        PhysicalCard stew = table.inHand("p1", "1_72");
        int[] before = force();
        table.playUntil(() -> canUse("p1", stew), 300);
        table.picksCard("p1", stew);
        assertFalse(table.pending(), table.pending().contains("whom?"));
        assertTrue(table.pending() + Arrays.toString(force()), table.playUntil(() -> force()[0] >= before[0] + 2 && force()[1] >= before[1] + 2 && force()[2] >= before[2] + 2, 40));

        for (String id : new String[]{"4_58", "4_151"}) {
            Side side = id.equals("4_58") ? L : D, other = side == D ? L : D;
            freeForAll(new Side[]{side, other, other}, "p1", id);
            PhysicalCard card = table.inHand("p1", id);
            table.giveForce("p1", 4);
            for (String player : table.plan.getPlayers()) {
                PhysicalCard used = table.state().getReserveDeck(player).get(0);
                table.state().removeCardsFromZone(Collections.singleton(used));
                table.state().addCardToTopOfZone(used, Zone.USED_PILE, player);
            }
            table.playUntil(() -> canUse("p1", card), 300);
            table.picksCard("p1", card);
            assertFalse(table.pending(), table.pending().contains("whom?"));
            assertTrue(id + " " + table.pending(), table.playUntil(() -> table.plan.getPlayers().stream().allMatch(player -> table.state().getUsedPile(player).isEmpty()), 200));
        }
    }

    private int[] force() {
        return table.plan.getPlayers().stream().mapToInt(player -> table.state().getForcePile(player).size()).toArray();
    }

    // Row 13

    @Test
    public void SideCardsReachEachOpponentWithTheTableOption() throws Exception {
        //test17: the cards on p2's side of the table work against p3 too
        for (String[] each : new String[][]{{"7_62", VADER, "L", "2"}, {"2_34", "1_304", "L", "1"}, {"2_116", "1_143", "D", "1"}, {"1_61", TROOPER, "L", "1"}, {"1_232", LUKE, "D", "1"}}) {
            Side other = each[2].equals("L") ? D : L;
            freeForAll(new Side[]{each[2].equals("L") ? L : D, other, other}, "p1", each[0], "p2", each[1], "p3", each[1]);
            seats().setSideCardForEachOpponent(true);
            PhysicalCard second = table.inHand("p2", each[1]), third = table.inHand("p3", each[1]);
            float cost = deployCost(third);
            onSideOf("p2", "p1", each[0]);
            assertEquals(each[0], cost + Integer.parseInt(each[3]), deployCost(second), 0);
            assertEquals(each[0], cost + Integer.parseInt(each[3]), deployCost(third), 0);
        }
        // Bad Feeling Have I: both may not play the cards; Luke costs 2 more, not 4
        freeForAll(new Side[]{D, L, L}, "p1", "4_116", "p2", "6_60," + LUKE, "p3", "6_60");
        seats().setSideCardForEachOpponent(true);
        PhysicalCard second = table.inHand("p2", "6_60"), third = table.inHand("p3", "6_60"), luke = table.inHand("p2", LUKE);
        float cost = deployCost(luke);
        onSideOf("p2", "p1", "4_116");
        assertTrue(table.game.getModifiersQuerying().isPlayingCardProhibited(table.state(), second, false));
        assertTrue(table.game.getModifiersQuerying().isPlayingCardProhibited(table.state(), third, false));
        assertEquals(cost + 2, deployCost(luke), 0);
        // Macroscan: p1 chooses whose deck
        freeForAll(new Side[]{D, L, L}, "p1", "1_224");
        seats().setSideCardForEachOpponent(true);
        onSideOf("p3", "p1", "1_224");
        table.giveForce("p1", 3);
        table.playTo("p1", Phase.DEPLOY);
        table.picks("p1", "Peek at top of opponent's Reserve Deck");
        assertTrue(table.pending(), asked("p1", "whom?"));
        assertEquals(Arrays.asList("p2", "p3"), choices("p1"));
    }

    private float deployCost(PhysicalCard card) {
        return table.game.getModifiersQuerying().getDeployCost(table.state(), card);
    }
}
