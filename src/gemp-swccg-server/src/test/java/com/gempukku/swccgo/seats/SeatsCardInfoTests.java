package com.gempukku.swccgo.seats;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.game.CardInfoRecordingAccess;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.seats.SeatPlan;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.assertTrue;

/** The card info at a table for more than two. */
public class SeatsCardInfoTests {
    @Test
    public void ABattleCostForEverybodyNamesNoSide() throws Exception {
        // Feltipern Trevagg: "to initiate battles at same location as Trevagg, player must use X Force"
        SeatsTable table = SeatsTable.withCards(SeatPlan.Mode.FREE_FOR_ALL_3, "wc96", Map.of("p1", "1_176"), Side.DARK, Side.LIGHT, Side.DARK);
        table.game.startGame();
        table.playTo("p1", Phase.CONTROL);
        PhysicalCard site = table.site();
        table.at(site, "p1", "1_176");
        CardInfoRecordingAccess inspector = new CardInfoRecordingAccess(table.game, table.plan.getPlayers());
        for (String player : table.plan.getPlayers()) {
            String info = inspector.live(player, site.getCardId());
            assertTrue(info, info.contains("Each player initiates battle for "));
        }
    }
}
