package com.gempukku.swccgo.game;

import com.gempukku.swccgo.ai.AiRegistry;
import com.gempukku.swccgo.ai.models.BeginnerAi;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.seats.SeatPlan;
import com.gempukku.swccgo.guest.GuestDecks;
import com.gempukku.swccgo.guest.PlayNowSide;
import org.junit.After;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;

/** Clocks and cancelling when people and bots share a game (docs/multiplayer.md). */
public class MixedTableMediatorTests {
    private static SwccgGameMediator game(String... players) {
        SwccgGameParticipant[] participants = new SwccgGameParticipant[players.length];
        for (int i = 0; i < players.length; i++) {
            participants[i] = new SwccgGameParticipant(players[i], GuestDecks.deck(i % 2 == 0 ? PlayNowSide.DARK : PlayNowSide.LIGHT));
            if (Player.isBot(players[i]))
                AiRegistry.register("mixed", players[i], new BeginnerAi());
        }
        var open = VirtualTableScenario._formatLibrary.getFormat("open");
        if (players.length == 2)
            return new SwccgGameMediator("mixed", open, null, participants, VirtualTableScenario._cardLibrary, 60, true, true, true, true, 60, false, false);
        return new SwccgGameMediator("mixed", open, SeatPlan.of(SeatPlan.Mode.FREE_FOR_ALL_3, List.of(players), List.of(Side.DARK, Side.LIGHT, Side.DARK)),
                participants, VirtualTableScenario._cardLibrary, 60, true, 60, false);
    }

    @After
    public void noBotsLeft() {
        AiRegistry.unregisterGame("mixed");
    }

    @Test
    public void ClocksRunWhenTwoPeopleWaitForEachOther() {
        //test1: as before: one person against a bot has no clocks, two people have
        assertTrue(game("Bill", "~OzzelBot").isUntimed());
        AiRegistry.unregisterGame("mixed");
        assertFalse(game("Bill", "Leia").isUntimed());
        //test2: one person with several bots has no clocks; two people and a bot have
        assertTrue(game("Bill", "~OzzelBot", "~OzzelBot 2").isUntimed());
        AiRegistry.unregisterGame("mixed");
        assertFalse(game("Bill", "Leia", "~OzzelBot").isUntimed());
    }

    @Test
    public void EveryPersonMustAgreeToCancelAndBotsAlwaysDo() {
        //test1: one person against a bot cancels alone, as before
        SwccgGameMediator two = game("Bill", "~OzzelBot");
        two.cancel(new Player(1, "Bill", "x", "", null, null, null, null));
        assertTrue(two.isFinished());
        AiRegistry.unregisterGame("mixed");
        //test2: with two people and a bot, both people must ask
        SwccgGameMediator three = game("Bill", "Leia", "~OzzelBot");
        three.cancel(new Player(1, "Bill", "x", "", null, null, null, null));
        assertFalse(three.isFinished());
        three.cancel(new Player(2, "Leia", "x", "", null, null, null, null));
        assertTrue(three.isFinished());
    }
}
