package com.gempukku.swccgo.seats;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.seats.SeatPlan;
import com.gempukku.swccgo.logic.modifiers.Modifier;
import com.gempukku.swccgo.logic.modifiers.ModifierType;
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

/** What the third player can do in a battle of the two others (docs/multiplayer-rules-for-players.md). p1 battles p2. */
public class SeatsBystanderTests {
    private static final Side D = Side.DARK, L = Side.LIGHT;
    private static final String TARKIN = "1_179", LUKE = "1_19", TARKINS_INTERRUPT = "1_236", CANCEL_ANY_BATTLE = "15_131";

    private static SeatsTable table(Side third, String... cardsOfPlayers) {
        Map<String, String> cards = new HashMap<>();
        for (int i = 0; i < 3; i++)
            cards.put("p" + (i + 1), cardsOfPlayers[i]);
        SeatsTable table = SeatsTable.withCards(SeatPlan.Mode.FREE_FOR_ALL_3, "wc96", cards, D, L, third);
        table.game.startGame();
        table.playTo("p1", Phase.CONTROL);
        return table;
    }

    private static void startBattle(SeatsTable table) throws Exception {
        table.giveForce("p1", 4);
        table.playTo("p1", Phase.BATTLE);
        table.picks("p1", "Initiate battle");
        AwaitingDecision question = table.feedback.getAwaitingDecision("p1");
        if (question != null && question.getText().endsWith("whom?"))
            table.answers("p1", "0");
    }

    private static boolean isAskedAbout(SeatsTable table, String player, String action) {
        return table.feedback.getAwaitingDecision(player) != null && table.actions(player).contains(action);
    }

    @Test
    public void ABystanderMayCancelAnyBattle() throws Exception {
        //test1: an Interrupt about "any battle just initiated" works for the third player; their own character there is left alone
        SeatsTable table = table(L, TARKIN, LUKE, CANCEL_ANY_BATTLE);
        PhysicalCard site = table.site();
        table.at(site, "p1", TARKIN);
        table.at(site, "p2", LUKE);
        PhysicalCard third = table.characterAt("p3", site);
        table.inHand("p3", CANCEL_ANY_BATTLE);
        table.giveForce("p3", 4);
        startBattle(table);
        List<String> asked = new ArrayList<>();
        boolean offered = table.playUntil(() -> {
            asked.add(table.pending());
            return isAskedAbout(table, "p3", "Cancel battle");
        }, 60);
        assertTrue(asked.toString(), offered);
        assertFalse(Filters.participatingInBattle.accepts(table.game, third));
        table.picks("p3", "Cancel battle");
        assertTrue(table.playUntil(() -> !table.state().isDuringBattle(), 60));
        assertEquals(site, third.getAtLocation());
        assertTrue(table.messages().stream().noneMatch(message -> message.contains("battle destiny")));
    }

    @Test
    public void ABystanderCannotAddBattleDestiny() throws Exception {
        //test2: "if Tarkin and a Rebel are in the same battle, you may add one battle destiny" is for a player in that battle
        SeatsTable table = table(D, TARKIN + "," + TARKINS_INTERRUPT, LUKE, TARKINS_INTERRUPT);
        PhysicalCard site = table.site();
        table.at(site, "p1", TARKIN);
        table.at(site, "p2", LUKE);
        table.inHand("p1", TARKINS_INTERRUPT);
        PhysicalCard interrupt = table.inHand("p3", TARKINS_INTERRUPT);
        startBattle(table);
        List<String> offeredTo = new ArrayList<>();
        table.playUntil(() -> {
            for (String player : table.feedback.getUsersPendingDecision()) {
                if (table.state().isDuringBattle() && isAskedAbout(table, player, "Add one battle destiny"))
                    offeredTo.add(player);
            }
            return offeredTo.contains("p1") && !table.state().isDuringBattle();
        }, 200);
        assertTrue(offeredTo.contains("p1"));
        assertFalse(offeredTo.contains("p3"));
        assertEquals(Zone.HAND, interrupt.getZone());
    }

    @Test
    public void ALastingEffectOfABystanderReachesTheBattle() throws Exception {
        //test3: an Effect of p3 with "opponent's battle destiny draws are -X" counts for both players in the battle
        SeatsTable table = table(D, TARKIN, LUKE + ",9_90", "11_78");
        PhysicalCard site = table.site();
        table.at(site, "p1", TARKIN);
        PhysicalCard luke = table.at(site, "p2", LUKE);
        table.state().attachCard(table.take("p2", "9_90"), luke);
        PhysicalCard effect = table.take("p3", "11_78");
        table.state().addCardToZone(effect, Zone.SIDE_OF_TABLE, "p3");
        PhysicalCard stacked = table.state().getReserveDeck("p3").get(0);
        table.state().removeCardsFromZone(Collections.singleton(stacked));
        table.state().stackCard(stacked, effect, false, false, false);
        startBattle(table);
        assertTrue(table.playUntil(() -> table.state().isDuringBattle(), 40));
        List<String> affected = new ArrayList<>();
        for (Modifier modifier : table.game.getModifiersQuerying().getModifiersAffectingCard(table.state(), ModifierType.EACH_BATTLE_DESTINY_AT_LOCATION, site)) {
            if (modifier.getSource(table.state()) == effect)
                affected.add(modifier.getForPlayer());
        }
        Collections.sort(affected);
        assertEquals(Arrays.asList("p1", "p2"), affected);
    }
}
