package com.gempukku.swccgo.seats;

import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.cards.evaluators.OutOfPlayEvaluator;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.seats.SeatPlan;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Cards that ask who is out of play or 'communing' (docs/multiplayer-study/out-of-play.csv): everybody's cards count, "your" is the owner's. */
public class SeatsAsksOutOfPlayTests {
    private static final Side D = Side.DARK, L = Side.LIGHT;
    private static final String OBI_WAN = "1_21", LUKE = "1_19", COMMUNING = "216_24";

    /** p1 plays Dark, p2 and p3 Light; both have a Communing with Obi-Wan on it. */
    private static SeatsTable table(String cardOfP1) {
        Map<String, String> cards = new HashMap<>();
        cards.put("p1", cardOfP1);
        cards.put("p2", COMMUNING + "," + OBI_WAN + "," + LUKE);
        cards.put("p3", COMMUNING + "," + OBI_WAN);
        SeatsTable table = SeatsTable.withCards(SeatPlan.Mode.FREE_FOR_ALL_3, "wc96", cards, D, L, L);
        table.game.startGame();
        table.playTo("p1", Phase.CONTROL);
        return table;
    }

    private static PhysicalCard communes(SeatsTable table, String player) {
        PhysicalCard communing = table.take(player, COMMUNING);
        table.state().addCardToZone(communing, Zone.SIDE_OF_TABLE, player);
        table.state().stackCard(table.take(player, OBI_WAN), communing, false, false, false);
        return communing;
    }

    private static float outOfPlay(SeatsTable table, PhysicalCard source, com.gempukku.swccgo.common.Filterable filter) {
        return new OutOfPlayEvaluator(source, filter).evaluateExpression(table.state(), table.game.getModifiersQuerying(), source);
    }

    @Test
    public void EverybodysCardsAreAskedAndCommuningCounts() {
        //test1: "for each Jedi out of play" counts a communing one of p2, "your" only for p2
        SeatsTable table = table("225_35");
        assertFalse(GameConditions.isOutOfPlay(table.game, Filters.ObiWan));
        PhysicalCard second = communes(table, "p2");
        assertTrue(GameConditions.isOutOfPlay(table.game, Filters.ObiWan));
        assertTrue(table.game.getModifiersQuerying().isCommuning(table.state(), Filters.ObiWan));
        PhysicalCard third = table.take("p3", COMMUNING);
        table.state().addCardToZone(third, Zone.SIDE_OF_TABLE, "p3");
        assertEquals(1, outOfPlay(table, third, Filters.Jedi), 0);
        assertEquals(0, outOfPlay(table, third, Filters.and(Filters.your(third), Filters.Jedi)), 0);
        assertEquals(1, outOfPlay(table, second, Filters.and(Filters.your(second), Filters.Jedi)), 0);
    }

    @Test
    public void EachOpponentsCardOutOfPlay() {
        //test2: Vicrul, "power +1 for each opponent's card out of play": both opponents' cards, not his player's own
        SeatsTable table = table("225_35,225_35");
        PhysicalCard vicrul = table.at(table.site(), "p1", "225_35");
        float before = table.game.getModifiersQuerying().getPower(table.state(), vicrul);
        table.state().addCardToZone(table.take("p2", LUKE), Zone.OUT_OF_PLAY, "p2");
        communes(table, "p3");
        table.state().addCardToZone(table.take("p1", "225_35"), Zone.OUT_OF_PLAY, "p1");
        assertEquals(before + 2, table.game.getModifiersQuerying().getPower(table.state(), vicrul), 0);
    }

    @Test
    public void ForEachJediCommuning() {
        //test3: Communing, "your total Force generation is +1 for each Jedi 'communing'", whoever's they are
        SeatsTable table = table("225_35");
        float before = table.game.getModifiersQuerying().getTotalForceGeneration(table.state(), "p2");
        communes(table, "p2");
        assertEquals(before + 1, table.game.getModifiersQuerying().getTotalForceGeneration(table.state(), "p2"), 0);
        communes(table, "p3");
        assertEquals(before + 2, table.game.getModifiersQuerying().getTotalForceGeneration(table.state(), "p2"), 0);
    }
}
