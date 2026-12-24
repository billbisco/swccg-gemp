package com.gempukku.swccgo.seats;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.logic.effects.LoseCardFromTableEffect;
import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Cards that look at a side of a battle or at one of several opponents, in a free-for-all. */
public class SeatsBattleSideCardTests extends SeatsCardScenario {
    private static final String C3PO = "1_5";

    @Test
    public void OutflankComparesTheSides() throws Exception {
        //test1: Luke (power 3) attacks p2 and p3 together. With Vader on their side p2 has no use for Outflank, with two troopers they are weaker
        assertFalse(isOutflankOffered("1_168"));
        assertTrue(isOutflankOffered(TROOPER));
    }

    private boolean isOutflankOffered(String ally) throws Exception {
        freeForAll(new Side[]{L, D, D}, "p1", LUKE, "p2", "1230_46,1_295,1_294," + TROOPER + "," + TROOPER, "p3", ally);
        PhysicalCard site = location("p2", "1_295"), next = location("p2", "1_294");
        table.at(site, "p1", LUKE);
        table.at(site, "p2", TROOPER);
        table.at(next, "p2", TROOPER);
        table.at(site, "p3", ally);
        table.inHand("p2", "1230_46");
        table.giveForce("p2", 3);
        attack("p2 and p3");
        boolean[] offered = {false};
        table.playUntil(() -> {
            offered[0] |= isOffered("p2", "Relocate character or vehicle to battle");
            return table.pending().contains("weapons segment");
        }, 50);
        return offered[0];
    }

    @Test
    public void EChuTaIsAgainstTheOneWithTheDroid() throws Exception {
        //test2: E Chu Ta: p2 and p3 have a droid at the site, p1 battles p3; both sides add one battle destiny
        freeForAll(new Side[]{D, L, L}, "p1", "5_138,1_188", "p2", C3PO, "p3", C3PO);
        PhysicalCard site = table.site();
        table.at(site, "p1", "1_188");
        table.at(site, "p2", C3PO);
        table.at(site, "p3", C3PO);
        table.inHand("p1", "5_138");
        table.giveForce("p1", 5);
        table.playTo("p1", Phase.BATTLE);
        table.picks("p1", "Initiate battle");
        for (int i = 0; i < 3 && !table.state().isDuringBattle(); i++) {
            if (asked("p1", "whom?"))
                says("p1", "p3");
            else if (asked("p1", "Choose a location"))
                table.answers("p1", ids(site));
        }
        assertTrue(table.pending(), table.playUntil(() -> table.state().isDuringBattle(), 50));
        assertEquals(Collections.singletonList("p3"), sides().getDefenders());
        for (String player : Arrays.asList("p1", "p3"))
            assertEquals(player, 1, getDestinyDraws(player));
    }

    private int getDestinyDraws(String player) {
        return table.game.getModifiersQuerying().getNumBattleDestinyDraws(table.state(), player, false, false);
    }

    @Test
    public void CaptiveFuryIsAgainstTheCaptor() throws Exception {
        //test3: Captive Fury: p1's captive Luke battles p3, whose trooper escorts him, not p2 who is at the site too
        freeForAll(new Side[]{L, D, D}, "p1", "5_36," + LUKE, "p2", TROOPER, "p3", TROOPER);
        PhysicalCard site = table.site();
        PhysicalCard captive = table.at(site, "p1", LUKE);
        table.at(site, "p2", TROOPER);
        table.state().seizeCharacter(table.game, captive, table.at(site, "p3", TROOPER));
        table.inHand("p1", "5_36");
        table.giveForce("p1", 5);
        table.playTo("p1", Phase.BATTLE);
        table.picks("p1", "LOST: Initiate battle with escorted captives");
        if (asked("p1", "Choose location"))
            table.answers("p1", ids(site));
        if (asked("p1", "Choose escorted captives"))
            table.answers("p1", ids(captive));
        assertTrue(table.pending(), table.playUntil(() -> table.state().isDuringBattle(), 50));
        assertEquals(Collections.singletonList("p1"), sides().getAttackers());
        assertEquals(Collections.singletonList("p3"), sides().getDefenders());
        assertTrue(Filters.participatingInBattle.accepts(table.game, captive));
    }

    @Test
    public void NoDisintegrationsIsPaidByTheOwnerOfTheBountyHunter() throws Exception {
        //test4: No Disintegrations!: p1 loses Luke in a battle against p2 and p3; p3 has the bounty hunter Djas Puhr
        freeForAll(new Side[]{L, D, D}, "p1", "4_28," + LUKE, "p2", TROOPER, "p3", "1_171");
        PhysicalCard site = table.site();
        PhysicalCard luke = table.at(site, "p1", LUKE);
        table.characterAt("p1", site);
        table.at(site, "p2", TROOPER);
        table.at(site, "p3", "1_171");
        onSideOfTable("p1", "4_28");
        attack("p2 and p3");
        assertTrue(table.playUntil(() -> table.pending().contains("weapons segment"), 50));
        List<Integer> before = lost();
        table.willPerform("p2", luke, action -> new LoseCardFromTableEffect(action, luke));
        assertTrue(table.pending(), table.playUntil(() -> lost().get(1) == before.get(1) + 3, 60));
        assertEquals(Arrays.asList(before.get(0), before.get(1) + 3), lost());
    }

    private List<Integer> lost() {
        return Arrays.asList(table.state().getLostPile("p2").size(), table.state().getLostPile("p3").size());
    }

    @Test
    public void DesperateTimesCountsTheWholeSide() throws Exception {
        //test5: "opponent has more characters participating than you": two against p2 alone, but not against p2 and p3
        assertTrue(isOfferedToTheDefender("13_13", "Fire a blaster", false));
        assertFalse(isOfferedToTheDefender("13_13", "Fire a blaster", true));
    }

    @Test
    public void MeditationCountsTheWholeSide() throws Exception {
        //test6: the same words
        assertTrue(isOfferedToTheDefender("213_47", "Add one battle destiny", false));
        assertFalse(isOfferedToTheDefender("213_47", "Add one battle destiny", true));
    }

    private boolean isOfferedToTheDefender(String card, String action, boolean withAlly) throws Exception {
        freeForAll(new Side[]{D, L, L}, "p1", TROOPER + "," + TROOPER, "p2", card + ",1_152," + LUKE, "p3", C3PO);
        PhysicalCard site = table.site();
        table.at(site, "p1", TROOPER);
        table.at(site, "p1", TROOPER);
        PhysicalCard luke = table.at(site, "p2", LUKE);
        table.at(site, "p3", C3PO);
        // C-3PO alone could not be battled
        table.characterAt("p3", site);
        if (withAlly)
            table.characterAt("p1", site);
        if (card.equals("213_47"))
            table.state().attachCard(table.take("p2", card), luke);
        else {
            table.state().attachCard(table.take("p2", "1_152"), luke);
            table.inHand("p2", card);
        }
        attack(withAlly ? "p2 and p3" : "p2");
        return isOfferedInBattle("p2", action);
    }

    @Test
    public void BobaCountsTheWholeSide() throws Exception {
        //test7: Boba (ability 3) alone against two adds one battle destiny; with C-3PO of ally p3 it is two against two
        assertEquals(1, getBobasDraws(false));
        assertEquals(0, getBobasDraws(true));
    }

    private int getBobasDraws(boolean withAlly) throws Exception {
        freeForAll(new Side[]{D, L, L}, "p1", TROOPER + "," + TROOPER, "p2", "217_31", "p3", C3PO);
        PhysicalCard site = table.site();
        table.at(site, "p1", TROOPER);
        table.at(site, "p1", TROOPER);
        table.at(site, "p2", "217_31");
        table.at(site, "p3", C3PO);
        table.giveForce("p1", 3);
        table.playTo("p1", Phase.BATTLE);
        table.picks("p1", "Initiate battle");
        if (asked("p1", "whom?"))
            says("p1", "p2");
        waitFor("p3", "join?");
        says("p3", withAlly ? "Help p2" : "Stay out");
        assertTrue(table.pending(), table.playUntil(() -> table.state().isDuringBattle(), 50));
        return getDestinyDraws("p2");
    }

    @Test
    public void CB23HelpsAnAllyToo() throws Exception {
        //test8: CB-23, "each player with two other participating [Episode VII] characters": p2 has CB-23, the ally p3 two of them
        freeForAll(new Side[]{D, L, L}, "p1", TROOPER, "p2", "223_33," + LUKE, "p3", "204_13,204_13");
        PhysicalCard site = table.site();
        table.at(site, "p1", TROOPER);
        table.at(site, "p2", "223_33");
        table.at(site, "p2", LUKE);
        table.at(site, "p3", "204_13");
        table.at(site, "p3", "204_13");
        attack("p2 and p3");
        boolean[] offered = new boolean[3];
        table.playUntil(() -> {
            for (int i = 0; i < 3; i++)
                offered[i] |= isOffered("p" + (i + 1), "Add one destiny to attrition");
            return !table.state().isDuringBattle();
        }, 200);
        assertEquals("[false, false, true]", Arrays.toString(offered));
    }
}
