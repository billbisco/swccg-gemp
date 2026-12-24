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
        int channel, question = -1, answered = -1;
        com.gempukku.swccgo.logic.decisions.AwaitingDecision decision;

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
                decision = event.getAwaitingDecision();
            }
            if (event.getType() == GameEvent.Type.WF) {
                assertEquals(event.getAllParticipantIds().size(), event.getSeconds().size());
                waitsFor.add(String.join(",", event.getAllParticipantIds()));
            }
        }
    }

    /** The names in the last thing the page was told. */
    private static TreeSet<String> namesTold(SwccgGameMediator game, Page page) throws Exception {
        page.look(game);
        TreeSet<String> names = new TreeSet<>(List.of(page.waitsFor.get(page.waitsFor.size() - 1).split(",")));
        names.remove("");
        return names;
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
        //test3: a refused answer changes nothing, the same question is still open
        Page first = pages.get(asked.first());
        int before = first.question;
        game.playerAnswered(first.player, first.channel, before, "no such answer");
        assertFalse(game.isFinished());
        assertEquals(asked, namesTold(game, late));
        //test4: an accepted answer takes the name back at once; it only stays for somebody who has a new question by then
        for (int answers = 0; answers < 12; answers++) {
            // Passes that the server makes for people happen on another thread
            Page asking = null;
            for (int looks = 0; asking == null && looks < 1000; looks++) {
                if (looks > 0)
                    Thread.sleep(10);
                for (Page page : pages.values()) {
                    page.look(game);
                    if (page.question != page.answered && (asking == null || namesTold(game, late).contains(page.player.getName())))
                        asking = page;
                }
            }
            assertNotNull("nobody is asked", asking);
            asking.answered = asking.question;
            game.playerAnswered(asking.player, asking.channel, asking.question, com.gempukku.swccgo.game.seats.ForcedAnswers.answers(asking.decision).get(0));
            asking.look(game);
            if (asking.question == asking.answered)
                assertFalse("answered, but told " + late.waitsFor, namesTold(game, late).contains(asking.player.getName()));
            if (answers % 4 == 3) {
                Thread.sleep(600);
                game.cleanup();
            }
        }
        assertFalse(game.isFinished());
        //test5: a game for two is told nothing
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
