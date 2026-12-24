package com.gempukku.swccgo.game;

import com.gempukku.swccgo.ai.AiRegistry;
import com.gempukku.swccgo.ai.models.BeginnerAi;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.seats.SeatPlan;
import com.gempukku.swccgo.game.state.GameEvent;
import com.gempukku.swccgo.guest.GuestDecks;
import com.gempukku.swccgo.guest.PlayNowSide;
import org.junit.After;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;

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

    /** A page that remembers what it is asked and whom it is told the table waits for. */
    private static class Page implements ParticipantCommunicationVisitor {
        final Player player;
        final List<String> waitsFor = new ArrayList<>();
        int channel, question = -1;
        Map<String, String[]> parameters;

        Page(SwccgGameMediator game, int id, String name) throws Exception {
            player = new Player(id, name, "x", "", null, null, null, null);
            game.signupUserForGame(player, this);
        }

        void look(SwccgGameMediator game) throws Exception {
            game.processVisitor(game.getCommunicationChannel(player, channel), channel, player.getName(), this);
        }

        @Override
        public void visitChannelNumber(int channelNumber) { channel = channelNumber; }
        @Override
        public void visitClock(Map<String, Integer> secondsLeft) { }
        @Override
        public void visitGameEvent(GameEvent event) {
            if (event.getType() == GameEvent.Type.D) {
                question = event.getAwaitingDecision().getAwaitingDecisionId();
                parameters = event.getAwaitingDecision().getDecisionParameters();
            }
            if (event.getType() == GameEvent.Type.WF) {
                assertEquals(event.getAllParticipantIds().size(), event.getSeconds().size());
                waitsFor.add(String.join(",", event.getAllParticipantIds()));
            }
        }
    }

    @Test
    public void EverybodyIsToldWhomTheTableWaitsFor() throws Exception {
        //test1: with three people a question is told to all after half a second, never what it is; an answered one is taken back at once
        SwccgGameMediator game = game("Bill", "Leia", "Han");
        game.startGame();
        Map<String, Page> pages = new HashMap<>();
        for (String name : List.of("Bill", "Leia", "Han"))
            pages.put(name, new Page(game, pages.size() + 1, name));
        game.cleanup();
        TreeSet<String> asked = new TreeSet<>();
        for (Page page : pages.values()) {
            page.look(game);
            assertTrue("too early", page.waitsFor.isEmpty());
            if (page.question >= 0)
                asked.add(page.player.getName());
        }
        assertFalse(asked.isEmpty());
        Thread.sleep(600);
        game.cleanup();
        game.cleanup();
        for (Page page : pages.values()) {
            page.look(game);
            assertEquals("told once", 1, page.waitsFor.size());
            assertEquals(asked, new TreeSet<>(List.of(page.waitsFor.get(0).split(","))));
        }
        //test2: who opens the page later is told too
        Page late = new Page(game, 9, "Watcher");
        assertEquals(pages.get("Bill").waitsFor, late.waitsFor);
        //test3: the answer takes the name back, unless the same player is asked again at once
        Page first = pages.get(asked.first());
        int before = first.question;
        String[] cards = first.parameters.get("cardId");
        game.playerAnswered(first.player, first.channel, before, cards != null && first.parameters.containsKey("min") && !"0".equals(first.parameters.get("min")[0]) ? cards[0] : "");
        late.look(game);
        first.look(game);
        List<String> last = List.of(late.waitsFor.get(late.waitsFor.size() - 1).split(","));
        assertTrue("still waits for " + last, first.question != before || !last.contains(first.player.getName()));
        //test4: a game for two is told nothing
        AiRegistry.unregisterGame("mixed");
        SwccgGameMediator two = game("Bill", "Leia");
        two.startGame();
        Page bill = new Page(two, 1, "Bill");
        Thread.sleep(600);
        two.cleanup();
        bill.look(two);
        assertTrue(bill.waitsFor.isEmpty());
    }
}
