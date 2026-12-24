package com.gempukku.swccgo.seats;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.TargetId;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.assertEquals;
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
}
