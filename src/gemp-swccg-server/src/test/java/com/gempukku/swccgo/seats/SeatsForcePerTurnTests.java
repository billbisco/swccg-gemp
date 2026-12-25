package com.gempukku.swccgo.seats;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.asking.AskingSettings;
import com.gempukku.swccgo.logic.effects.HitCardEffect;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/** "Once per turn" with Force: once in the own turn, once between two own turns (docs/multiplayer-special-cards.md). */
public class SeatsForcePerTurnTests extends SeatsCardScenario {

    /** p1's card in play and ready to give Force. */
    private void ready(String id, boolean eachTurn) throws Exception {
        Side side = id.equals("223_10") ? D : L, other = side == D ? L : D;
        freeForAll(new Side[]{side, other, other}, "p1", id);
        table.state().getSeatsInPlay().setForceEachOpponentsTurn(eachTurn);
        if (id.equals("14_52")) {
            PhysicalCard objective = table.takeFromAnywhere("p1", id);
            objective.setObjectiveDeploymentComplete(true);
            table.state().addCardToZone(objective, Zone.SIDE_OF_TABLE, "p1");
        }
        else
            table.at(table.site(), "p1", id);
    }

    /** In whose turns p1 activates in two rounds, taking each chance except in these players' turns. */
    private List<String> used(String action, String... notIn) throws Exception {
        List<String> used = new ArrayList<>();
        table.playTo("p1", Phase.DEPLOY);
        int turns = 0;
        String turn = "p1";
        while (turns < 2) {
            String now = table.state().getCurrentPlayerId();
            if (!now.equals(turn) && now.equals("p1"))
                turns++;
            turn = now;
            if (turns < 2 && isOffered("p1", action) && !Arrays.asList(notIn).contains(now)) {
                used.add(now);
                table.picks("p1", action);
            }
            else
                table.playUntil(() -> false, 1);
        }
        return used;
    }

    @Test
    public void ActivatesInTheOwnTurnAndOnceInTheTurnsOfOthers() throws Exception {
        //test1: We Have A Plan and C-3PO (215_3), "once per turn ... activate 1 Force"
        for (String[] each : new String[][]{{"14_52", "Activate 1 Force"}, {"215_3", "Activate 1 force"}}) {
            ready(each[0], false);
            assertEquals(each[0], Arrays.asList("p1", "p2", "p1", "p2"), used(each[1]));
            ready(each[0], false);
            assertEquals(each[0], Arrays.asList("p1", "p3", "p1", "p3"), used(each[1], "p2"));
            ready(each[0], false);
            assertEquals(each[0], Arrays.asList("p2", "p2"), used(each[1], "p1"));
            ready(each[0], true);
            assertEquals(each[0], Arrays.asList("p1", "p2", "p3", "p1", "p2", "p3"), used(each[1]));
        }
    }

    @Test
    public void AHitCostsForceOnceBetweenTwoOwnTurns() throws Exception {
        //test2: Sabine, "once per turn, if Sabine just 'hit' a character, opponent loses 2 Force": in the turns of p1, p2 and p3 she hits; p3's hit costs nothing more
        for (boolean eachTurn : new boolean[]{false, true}) {
            freeForAll(new Side[]{L, D, D}, "p1", "223_46", "p2", TROOPER, "p3", TROOPER + "," + TROOPER);
            table.state().getSeatsInPlay().setForceEachOpponentsTurn(eachTurn);
            PhysicalCard site = table.site(), sabine = table.at(site, "p1", "223_46");
            PhysicalCard second = table.at(site, "p2", TROOPER), third = table.at(site, "p3", TROOPER), another = table.at(site, "p3", TROOPER);
            int[] losses = new int[3];
            for (int i = 0; i < 3; i++) {
                table.playTo("p" + (i + 1), Phase.DEPLOY);
                PhysicalCard hit = i == 0 ? another : i == 1 ? second : third;
                int before = lost();
                table.willPerform("p1", sabine, action -> new HitCardEffect(action, hit, sabine));
                String turn = "p" + (i + 1);
                table.playUntil(() -> table.state().getCurrentPhase() == Phase.MOVE && table.state().getCurrentPlayerId().equals(turn), 200);
                assertTrue(hit.isHit() || !hit.getZone().isInPlay());
                losses[i] = lost() - before;
            }
            // The character itself and 2 Force
            assertEquals(Arrays.toString(new int[]{3, 3, eachTurn ? 3 : 1}), Arrays.toString(losses));
        }
    }

    private int lost() {
        return table.state().getLostPile("p2").size() + table.state().getLostPile("p3").size();
    }

    @Test
    public void AskedOnceInTheTurnsOfOthers() throws Exception {
        //test3: We Have A Plan with "When it concerns me": a "no" in the own turn does not silence it, a "no" in p2's turn does until p1's next turn
        ready("14_52", false);
        AskingSettings settings = table.feedback.getAsking("p1");
        settings.setPreset(AskingSettings.Preset.CONCERNS_ME);
        table.playTo("p1", Phase.DEPLOY);
        assertEquals(1, askedIn("p2"));
        assertEquals(0, askedIn("p3"));
    }

    /** How often p1 is really asked with this option in this player's turn. */
    private int askedIn(String player) {
        assertTrue(table.playUntil(() -> table.state().getCurrentPlayerId().equals(player), 1000));
        int[] asked = {0};
        table.playUntil(() -> {
            if (table.state().getCurrentPlayerId().equals(player) && isOffered("p1", "Activate 1 Force") && !table.feedback.isToBePassed("p1"))
                asked[0]++;
            return !table.state().getCurrentPlayerId().equals(player);
        }, 1000);
        return asked[0];
    }
}
