package com.gempukku.swccgo.seats;

import com.gempukku.swccgo.common.GameEndReason;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.PlayCardOptionId;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.TargetId;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.logic.modifiers.MayNotApplyAbilityForBattleDestinyModifier;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.TreeSet;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** A card on one player's card, pile or side of the table, or that targets one player, means that player by "opponent". */
public class SeatsOneOpponentMeantTests extends SeatsCardScenario {
    private static final String VADER = "1_168", HAN = "1_11";

    /** Everything that goes to a Lost Pile during the rest of this turn and the next round: "turn: player amount". */
    private List<String> lossesInARound() {
        List<String> losses = new ArrayList<>();
        int[] before = {lost("p1"), lost("p2"), lost("p3")}, turns = {0};
        String[] turn = {table.state().getCurrentPlayerId()};
        table.playUntil(() -> {
            for (int i = 0; i < 3; i++) {
                int now = lost("p" + (i + 1));
                if (now != before[i])
                    add(losses, turn[0] + ": p" + (i + 1), now - before[i]);
                before[i] = now;
            }
            if (!turn[0].equals(table.state().getCurrentPlayerId())) {
                turn[0] = table.state().getCurrentPlayerId();
                turns[0]++;
            }
            return turns[0] == 4;
        }, 3000);
        return losses;
    }

    private static void add(List<String> losses, String who, int amount) {
        String last = losses.isEmpty() ? "" : losses.get(losses.size() - 1);
        if (last.startsWith(who + " "))
            losses.set(losses.size() - 1, who + " " + (Integer.parseInt(last.substring(who.length() + 1)) + amount));
        else
            losses.add(who + " " + amount);
    }

    private int lost(String player) {
        return table.state().getLostPile(player).size();
    }

    /** Puts p1's card on a card of p2 at a site. */
    private PhysicalCard on(PhysicalCard site, String blueprintId, String host) {
        PhysicalCard hostCard = table.at(site, "p2", host);
        table.state().attachCard(table.take("p1", blueprintId), hostCard);
        return hostCard;
    }

    @Test
    public void MuchAngerCountsInOnePlayersTurn() throws Exception {
        //test1: Much Anger In Him on p2's Luke, "at the end of each of opponent's battle phases": 4 Force in p2's turn, none in p3's
        freeForAll(new Side[]{D, L, L}, "p1", "4_128," + TROOPER, "p2", LUKE);
        PhysicalCard site = table.site();
        table.at(site, "p1", TROOPER);
        on(site, "4_128", LUKE);
        assertEquals(Collections.singletonList("p2: p2 4"), lossesInARound());
    }

    @Test
    public void UncontrollableFuryCountsInOnePlayersTurn() throws Exception {
        //test2: Uncontrollable Fury on p2's Vader, "at end of each of opponent's turns": 2 Force in p2's turn. The loss shows when the next turn starts
        freeForAll(new Side[]{L, D, D}, "p1", "5_29," + LUKE, "p2", VADER);
        table.at(table.site(), "p1", LUKE);
        on(table.site(), "5_29", VADER);
        List<String> losses = lossesInARound();
        assertEquals(losses.toString(), 1, losses.size());
        assertTrue(losses.toString(), losses.get(0).endsWith("p2 2"));
    }

    @Test
    public void MournfulRoarCountsTheTurnsOfTwoPlayers() throws Exception {
        //test3: Mournful Roar on p2's Chewie, "at end of every player's turn": after the turns of p1 and p2, not of p3
        freeForAll(new Side[]{D, L, L}, "p1", "3_108", "p2", "2_3");
        on(table.site(), "3_108", "2_3");
        int before = lost("p2");
        table.playTo("p1", Phase.DRAW);
        table.playTo("p1", Phase.CONTROL);
        assertEquals(2, lost("p2") - before);
    }

    @Test
    public void TheBaitIsOfferedInOnePlayersTurn() throws Exception {
        //test4: We're The Bait on p2's captive Han, "during each of opponent's draw phases": p1 is offered it in p2's turn only
        freeForAll(new Side[]{D, L, L}, "p1", "5_128," + TROOPER, "p2", HAN + "," + LUKE);
        PhysicalCard site = table.site(), other = table.site();
        PhysicalCard han = on(site, "5_128", HAN), luke = table.at(other, "p2", LUKE);
        table.state().seizeCharacter(table.game, han, table.at(site, "p1", TROOPER));
        table.state().getAttachedCards(han).get(0).setTargetedCard(TargetId.UTINNI_EFFECT_TARGET_1, 0, luke, Filters.any);
        List<String> offered = new ArrayList<>();
        table.playUntil(() -> {
            if (table.feedback.getAwaitingDecision("p1") != null && table.actions("p1").stream().anyMatch(action -> action.contains("lose 2 Force"))
                    && !offered.contains(table.state().getCurrentPlayerId()))
                offered.add(table.state().getCurrentPlayerId());
            return !offered.isEmpty() && table.state().getCurrentPlayerId().equals("p1");
        }, 1000);
        assertEquals(Collections.singletonList("p2"), offered);
    }

    @Test
    public void ATargetIsTheOpponentToo() throws Exception {
        //test5: Death Mark on a site targets p2's smuggler, "at beginning of opponent's control phase": p2 loses 1 in their own turn, p3 nothing
        freeForAll(new Side[]{D, L, L}, "p1", "3_99", "p2", HAN);
        PhysicalCard site = table.site(), other = table.site(), mark = table.take("p1", "3_99");
        mark.setTargetedCard(TargetId.UTINNI_EFFECT_TARGET_1, 0, table.at(other, "p2", HAN), Filters.any);
        table.state().attachCard(mark, site);
        assertEquals(Collections.singletonList("p2: p2 1"), lossesInARound());
    }

    @Test
    public void FrozenAssetsLastThroughTheTurnOfWhomTheyFreeze() throws Exception {
        //test6: Frozen Assets on p3's Force Pile, "lost at end of opponent's next turn": not in p2's turn, which is before p3's
        freeForAll(new Side[]{L, D, D}, "p1", "5_23");
        PhysicalCard assets = table.inHand("p1", "5_23");
        for (String player : Arrays.asList("p1", "p2", "p3"))
            table.giveForce(player, 4);
        table.playTo("p1", Phase.DEPLOY);
        table.picks("p1", "Deploy on top of opponent's Force Pile");
        says("p1", "p3");
        assertTrue(table.pending(), table.playUntil(() -> assets.getZone() == Zone.TOP_OF_FROZEN_PILE, 20));
        table.playTo("p3", Phase.DRAW);
        assertEquals(Zone.TOP_OF_FROZEN_PILE, assets.getZone());
        table.playTo("p1", Phase.CONTROL);
        assertTrue(table.state().getLostPile("p1").contains(assets));
    }

    @Test
    public void ACardOnASideOfTheTableIsAgainstThatPlayer() throws Exception {
        //test7: Goo Nee Tay on p2's side of the table, "opponent's characters of ability > 2 are deploy +2": p2's Vader, not p3's
        freeForAll(new Side[]{L, D, D}, "p1", "7_62", "p2", VADER, "p3", VADER);
        PhysicalCard second = table.inHand("p2", VADER), third = table.inHand("p3", VADER);
        float cost = deployCost(third);
        assertEquals(cost, deployCost(second), 0);
        table.state().addCardToZone(table.take("p1", "7_62"), Zone.SIDE_OF_TABLE, "p2");
        assertEquals(cost + 2, deployCost(second), 0);
        assertEquals(cost, deployCost(third), 0);
    }

    private float deployCost(PhysicalCard card) {
        return table.game.getModifiersQuerying().getDeployCost(table.state(), card);
    }

    // The other cards on a card of one opponent

    @Test
    public void MostlyArmlessCountsInOnePlayersTurn() throws Exception {
        //test8: Mostly Armless on p2's Luke, "at the end of each opponent's turns": 1 Force a round
        freeForAll(new Side[]{D, L, L}, "p1", "5_121", "p2", LUKE);
        on(table.site(), "5_121", LUKE);
        List<String> losses = lossesInARound();
        assertEquals(losses.toString(), 1, losses.size());
        assertTrue(losses.toString(), losses.get(0).endsWith("p2 1"));
    }

    @Test
    public void HeIsNotReadyAsksInOnePlayersTurn() throws Exception {
        //test9: He Is Not Ready on p3's pilot, "during each of opponent's move phases, opponent must choose": p3 in their own turn
        freeForAll(new Side[]{D, L, L}, "p1", "4_123", "p3", LUKE);
        PhysicalCard pilot = table.at(table.site(), "p3", LUKE), effect = table.take("p1", "4_123");
        effect.setPlayCardOptionId(PlayCardOptionId.PLAY_CARD_OPTION_2);
        table.state().attachCard(effect, pilot);
        List<String> asked = new ArrayList<>();
        table.playUntil(() -> {
            for (String player : table.plan.getPlayers()) {
                if (asked(player, "Choose effect"))
                    asked.add(player + " in the turn of " + table.state().getCurrentPlayerId());
            }
            return !asked.isEmpty() && table.state().getCurrentPlayerId().equals("p1");
        }, 1000);
        assertEquals(Collections.singletonList("p3 in the turn of p3"), asked);
    }

    @Test
    public void DismantleOnSightWaitsForTheTurnOfTheDroidsPlayer() throws Exception {
        //test10: Dismantle On Sight on p3's IG-88 beside a bounty hunter: lost at the end of p3's turn, not of p2's
        freeForAll(new Side[]{L, D, D}, "p1", "5_22", "p3", "109_11,1_171");
        PhysicalCard site = table.site(), droid = table.at(site, "p3", "109_11");
        table.at(site, "p3", "1_171");
        table.state().attachCard(table.take("p1", "5_22"), droid);
        table.playTo("p3", Phase.DRAW);
        assertTrue(droid.getZone().isInPlay());
        table.playTo("p1", Phase.CONTROL);
        assertTrue(table.state().getLostPile("p3").contains(droid));
    }

    @Test
    public void StrandedLukeMovesInHisPlayersTurn() throws Exception {
        //test11: Stranded on p3's Luke, "may not move except during opponent's move phase"
        freeForAll(new Side[]{D, L, L}, "p1", "225_6", "p3", LUKE);
        PhysicalCard luke = table.at(table.site(), "p3", LUKE);
        table.state().attachCard(table.take("p1", "225_6"), luke);
        table.playTo("p2", Phase.MOVE);
        assertTrue(table.game.getModifiersQuerying().mayNotMove(table.state(), luke));
        table.playTo("p3", Phase.MOVE);
        assertFalse(table.game.getModifiersQuerying().mayNotMove(table.state(), luke));
    }

    // On one opponent's side of the table

    @Test
    public void DeployCostsAreHigherForThatPlayerOnly() throws Exception {
        //test12: Logistical Delay, Astromech Shortage, Restricted Deployment and Wrong Turn on p2's side
        for (String[] pair : new String[][]{{"2_34", "1_304", "L"}, {"2_116", "1_143", "D"}, {"1_61", TROOPER, "L"}, {"1_232", LUKE, "D"}}) {
            Side other = pair[2].equals("L") ? D : L;
            freeForAll(new Side[]{pair[2].equals("L") ? L : D, other, other}, "p1", pair[0], "p2", pair[1], "p3", pair[1]);
            PhysicalCard second = table.inHand("p2", pair[1]), third = table.inHand("p3", pair[1]);
            float cost = deployCost(third);
            table.state().addCardToZone(table.take("p1", pair[0]), Zone.SIDE_OF_TABLE, "p2");
            assertEquals(pair[0], cost + 1, deployCost(second), 0);
            assertEquals(pair[0], cost, deployCost(third), 0);
        }
    }

    @Test
    public void ScrambleIsAboutThePilotsOfThatPlayer() throws Exception {
        //test13: Scramble on p2's side: p2's pilot, not p3's; canceled when p2 has no pilot at a site, though p3 has
        freeForAll(new Side[]{L, D, D}, "p1", "4_37");
        PhysicalCard site = table.site(), scramble = table.take("p1", "4_37");
        PhysicalCard second = pilotAt(site, "p2"), third = pilotAt(site, "p3");
        table.state().addCardToZone(scramble, Zone.SIDE_OF_TABLE, "p2");
        assertTrue(mayNotUseAbility(second));
        assertFalse(mayNotUseAbility(third));
        table.state().removeCardsFromZone(Collections.singleton(second));
        table.state().addCardToTopOfZone(second, Zone.LOST_PILE, "p2");
        table.playTo("p1", Phase.DRAW);
        table.playTo("p2", Phase.CONTROL);
        assertTrue(table.state().getLostPile("p1").contains(scramble));
    }

    private PhysicalCard pilotAt(PhysicalCard site, String player) {
        for (PhysicalCard card : new ArrayList<>(table.state().getReserveDeck(player))) {
            if (Filters.and(Filters.pilot, Filters.character, Filters.not(Filters.Vader)).accepts(table.game, card)) {
                table.state().removeCardsFromZone(Collections.singleton(card));
                table.state().playCardToLocation(card, site, player);
                return card;
            }
        }
        throw new IllegalStateException(player + " has no pilot");
    }

    private boolean mayNotUseAbility(PhysicalCard card) {
        return table.game.getModifiersQuerying().getModifiersAffecting(table.state(), card).stream().anyMatch(modifier -> modifier instanceof MayNotApplyAbilityForBattleDestinyModifier);
    }

    @Test
    public void BadFeelingHaveIStopsTheCardsOfThatPlayer() throws Exception {
        //test14: Bad Feeling Have I on p2's side: p2 may not play "bad feeling" cards, p3 may; Luke costs 2 more for both
        freeForAll(new Side[]{D, L, L}, "p1", "4_116", "p2", "6_60," + LUKE, "p3", "6_60," + LUKE);
        PhysicalCard second = table.inHand("p2", "6_60"), third = table.inHand("p3", "6_60");
        PhysicalCard luke = table.inHand("p2", LUKE), otherLuke = table.inHand("p3", LUKE);
        float cost = deployCost(luke);
        table.state().addCardToZone(table.take("p1", "4_116"), Zone.SIDE_OF_TABLE, "p2");
        assertTrue(table.game.getModifiersQuerying().isPlayingCardProhibited(table.state(), second, false));
        assertFalse(table.game.getModifiersQuerying().isPlayingCardProhibited(table.state(), third, false));
        assertEquals(cost + 2, deployCost(luke), 0);
        assertEquals(cost + 2, deployCost(otherLuke), 0);
    }

    @Test
    public void MacroscanLooksAtThatPlayersDeck() throws Exception {
        //test15: Macroscan near p3's Reserve Deck: nobody asks p1 whose deck, and p1 sees p3's top card
        freeForAll(new Side[]{D, L, L}, "p1", "1_224");
        table.state().addCardToZone(table.take("p1", "1_224"), Zone.SIDE_OF_TABLE, "p3");
        table.giveForce("p1", 3);
        table.playTo("p1", Phase.DEPLOY);
        String top = table.state().getReserveDeck("p3").get(0).getBlueprintId(true);
        table.picks("p1", "Peek at top of opponent's Reserve Deck");
        assertFalse(asked("p1", "whom?"));
        assertTrue(table.pending(), table.playUntil(() -> table.feedback.getAwaitingDecision("p1") != null
                && Arrays.asList(top).equals(Arrays.asList(blueprintsShown("p1"))), 10));
    }

    private String[] blueprintsShown(String player) {
        String[] shown = table.feedback.getAwaitingDecision(player).getDecisionParameters().get("blueprintId");
        return shown == null ? new String[0] : shown;
    }

    // Targeting a card of one opponent

    /** p1's Utinni Effect on (or at) this card, targeting this one. */
    private PhysicalCard targeting(String blueprintId, PhysicalCard on, PhysicalCard target) {
        PhysicalCard effect = table.take("p1", blueprintId);
        effect.setTargetedCard(TargetId.UTINNI_EFFECT_TARGET_1, 0, target, Filters.any);
        table.state().attachCard(effect, on);
        return effect;
    }

    @Test
    public void ResponsibilityOfCommandStopsTheTargetsPlayer() throws Exception {
        //test16: Responsibility Of Command targets p2's leader: p2 may not start a battle where the leader is, p3 may
        freeForAll(new Side[]{D, L, L}, "p1", "3_109", "p2", LUKE);
        PhysicalCard site = table.site(), other = table.site();
        targeting("3_109", site, table.at(other, "p2", LUKE));
        assertTrue(table.game.getModifiersQuerying().mayNotInitiateBattleAtLocation(table.state(), other, "p2"));
        assertFalse(table.game.getModifiersQuerying().mayNotInitiateBattleAtLocation(table.state(), other, "p3"));
    }

    @Test
    public void YerkaMigWeakensTheTargetsPlayer() throws Exception {
        //test17: Yerka Mig targets p2's trooper elsewhere: p2's total power is 1 less in a battle beside Mig, p3's is not
        for (String defender : Arrays.asList("p2", "p3")) {
            freeForAll(new Side[]{L, D, D}, "p1", "1_69," + LUKE, "p2", TROOPER + "," + TROOPER, "p3", TROOPER);
            PhysicalCard site = table.site(), other = table.site(), mig = table.take("p1", "1_69");
            mig.setTargetedCard(TargetId.UTINNI_EFFECT_TARGET_1, 0, table.at(other, "p2", TROOPER), Filters.any);
            table.state().playCardToLocation(mig, site, "p1");
            table.at(site, "p1", LUKE);
            table.at(site, "p2", TROOPER);
            table.at(site, "p3", TROOPER);
            attack(defender);
            assertEquals(defender, defender.equals("p2") ? 0 : 1, table.state().getBattleState().getTotalPower(table.game, defender), 0);
        }
    }

    @Test
    public void TheEmperorsPrizeCountsInTheTargetsTurn() throws Exception {
        //test18: The Emperor's Prize on p1's Vader targets p3's Luke, "during opponent's move phase": p3 loses 1 in their own turn
        freeForAll(new Side[]{D, L, L}, "p1", "1106_47," + VADER, "p3", LUKE);
        PhysicalCard site = table.site(), other = table.site();
        targeting("1106_47", table.at(site, "p1", VADER), table.at(other, "p3", LUKE));
        assertEquals(Collections.singletonList("p3: p3 1"), lossesInARound());
    }

    @Test
    public void OnlyTheTargetsPlayerDrawsForFailureAtTheCave() throws Exception {
        //test19: Failure At The Cave, "opponent draws destiny": the player of the apprentice, p3, not p2
        freeForAll(new Side[]{D, L, L}, "p1", "4_120,4_158", "p3", LUKE);
        PhysicalCard cave = location("p1", "4_158");
        targeting("4_120", cave, table.at(cave, "p3", LUKE));
        table.playTo("p1", Phase.CONTROL);
        TreeSet<String> offered = new TreeSet<>();
        table.playUntil(() -> {
            for (String player : table.plan.getPlayers()) {
                if (isOffered(player, "Draw destiny"))
                    offered.add(player);
            }
            return table.state().getCurrentPhase() == Phase.MOVE;
        }, 200);
        assertEquals("[p3]", offered.toString());
    }

    // The player goes out

    @Test
    public void TheCardLeavesWithThePlayer() throws Exception {
        //test20: p2 gives up: what p1 has on p2's card, side of the table or Force Pile, or aimed at p2's card, goes to p1's Lost Pile; the others play on
        String[][] cards = {{"on", "4_128"}, {"on", "3_108"}, {"on", "5_121"}, {"on", "4_123"}, {"on", "225_6"}, {"side", "2_116"}, {"side", "1_232"}, {"side", "4_116"}, {"side", "1_224"},
                {"target", "3_99"}, {"target", "3_109"}, {"target", "1106_47"}, {"target", "4_120"}, {"pile", "5_23"}};
        List<String> wrong = new ArrayList<>();
        for (String[] each : cards) {
            boolean pile = each[0].equals("pile");
            freeForAll(pile ? new Side[]{L, D, D} : new Side[]{D, L, L}, "p1", each[1] + (pile ? "" : "," + VADER), "p2", pile ? VADER : LUKE, "p3", pile ? VADER : LUKE);
            PhysicalCard site = table.site(), other = table.site(), card = table.take("p1", each[1]);
            PhysicalCard theirs = table.at(other, "p2", pile ? VADER : LUKE);
            if (each[0].equals("on"))
                table.state().attachCard(card, theirs);
            else if (each[0].equals("side"))
                table.state().addCardToZone(card, Zone.SIDE_OF_TABLE, "p2");
            else if (each[0].equals("target")) {
                card.setTargetedCard(TargetId.UTINNI_EFFECT_TARGET_1, 0, theirs, Filters.any);
                table.state().attachCard(card, each[1].equals("1106_47") ? table.at(site, "p1", VADER) : site);
            }
            else {
                table.state().addCardToZone(card, Zone.HAND, "p1");
                for (String player : table.plan.getPlayers())
                    table.giveForce(player, 4);
                table.playTo("p1", Phase.DEPLOY);
                table.picks("p1", "Deploy on top of opponent's Force Pile");
                says("p1", "p2");
                assertTrue(table.playUntil(() -> card.getZone() == Zone.TOP_OF_FROZEN_PILE, 20));
            }
            table.game.playerLost("p2", GameEndReason.LOSS__CONCEDED);
            table.game.carryOutPendingActionsUntilDecisionNeeded();
            assertTrue(table.playUntil(() -> !table.state().getSeatsInPlay().isLeaving("p2"), 100));
            table.playTo("p3", Phase.CONTROL);
            if (!table.state().getLostPile("p1").contains(card) && !table.state().getUsedPile("p1").contains(card))
                wrong.add(each[1] + " is in " + card.getZone());
            table.playTo("p1", Phase.CONTROL);
        }
        assertEquals(Collections.emptyList(), wrong);
    }
}
