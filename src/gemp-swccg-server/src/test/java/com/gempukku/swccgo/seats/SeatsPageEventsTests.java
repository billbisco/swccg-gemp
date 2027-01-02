package com.gempukku.swccgo.seats;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.seats.SeatPlan;
import com.gempukku.swccgo.game.state.EventSerializer;
import com.gempukku.swccgo.game.state.GameCommunicationChannel;
import com.gempukku.swccgo.game.state.GameEvent;
import com.gempukku.swccgo.logic.timing.GameStats;
import org.junit.Test;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import javax.xml.parsers.DocumentBuilderFactory;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** What the server sends the game page for more than two players (docs/multiplayer.md). */
public class SeatsPageEventsTests {
    private static final Side D = Side.DARK, L = Side.LIGHT;

    @Test
    public void TeamsAndSidesAreSentToEveryPlayerAndWatcher() throws Exception {
        //test1: the P event names each seat's team and deck side, in the order of the players
        SeatsTable table = SeatsTable.withStockDecks(SeatPlan.Mode.TWO_ON_TWO, "wc96", D, L, D, L);
        for (String receiver : new String[]{"p3", "watcher"}) {
            Element seats = first(events(table, receiver, receiver.equals("p3")), "P");
            assertEquals("p1,p2,p3,p4", seats.getAttribute("allParticipantIds"));
            assertEquals("0,1,0,1", seats.getAttribute("teams"));
            assertEquals("DARK,LIGHT,DARK,LIGHT", seats.getAttribute("sides"));
            assertEquals("battlePayments:mostPaid,teamForceDrains:once,partnersJoinAttack:false,trueOutOfPlay:owner,uniqueCards:perPlayer,sideCards:onePlayer,everyTurnLosses:usual,opponentsTurnForce:oncePerRound,insertCards:one,podraces:perGame,podraceLosers:one,presenceAllies:false", seats.getAttribute("tableRules"));
        }
    }

    @Test
    public void OnlyWhoPlaysSabaccHasATotal() throws Exception {
        //test: two of four play; the others have no total, so the page leaves them out
        SeatsTable table = SeatsTable.withStockDecks(SeatPlan.Mode.FREE_FOR_ALL_4, "wc96", D, L, D, L);
        table.game.startGame();
        table.playTo("p1", Phase.DEPLOY);
        PhysicalCard site = table.site(), first = table.characterAt("p1", site), second = table.characterAt("p2", site);
        table.state().beginSabacc(first, first, second);
        table.state().getSabaccState().setInitialCardsDrawn(true);
        GameStats stats = new GameStats();
        stats.updateGameStats(table.game);
        java.util.List<Float> totals = new java.util.ArrayList<>();
        stats.getSeats().values().forEach(seat -> totals.add(seat.sabaccTotal()));
        String playing = table.state().getSabaccState().getDarkPlayer() + table.state().getSabaccState().getLightPlayer();
        for (int i = 0; i < 4; i++)
            assertEquals("p" + (i + 1), playing.contains("p" + (i + 1)), totals.get(i) >= 0);
    }

    @Test
    public void EverySeatHasItsOwnNumbers() throws Exception {
        //test2: power, Force generation and piles are each player's own, and the power is what a two-player game computes
        SeatsTable table = SeatsTable.withStockDecks(SeatPlan.Mode.FREE_FOR_ALL_4, "wc96", D, L, D, L);
        GameCommunicationChannel channel = new GameCommunicationChannel("p2", 0);
        table.game.addGameStateListener("p2", channel);
        table.game.startGame();
        table.playTo("p1", Phase.DEPLOY);
        PhysicalCard site = table.site();
        table.characterAt("p1", site);
        table.characterAt("p3", site);
        table.characterAt("p3", site);
        table.characterAt("p4", site);
        GameStats stats = new GameStats();
        stats.updateGameStats(table.game);
        channel.sendGameStats(stats);
        Element sent = last(serialize(channel.consumeGameEvents()), "GS");
        NodeList zones = sent.getElementsByTagName("playerZones"), powers = sent.getElementsByTagName("powerAtLocations");
        assertEquals(4, zones.getLength());
        assertEquals(4, powers.getLength());
        for (int i = 0; i < 4; i++) {
            Element zone = (Element) zones.item(i);
            String player = zone.getAttribute("name");
            assertFalse(zone.getAttribute("forceGeneration").isEmpty());
            assertEquals("-1", zone.getAttribute("raceTotal"));
            assertEquals("-1", zone.getAttribute("sabaccTotal"));
            assertFalse("no battle", zone.hasAttribute("battlePower"));
            assertFalse(zone.hasAttribute("outOfGame"));
            assertEquals(String.valueOf(table.state().getHand(player).size()), zone.getAttribute(Zone.HAND.name()));
        }
        int somewhere = 0;
        for (int i = 0; i < 4; i++) {
            Element power = (Element) powers.item(i);
            String player = power.getAttribute("name");
            for (PhysicalCard location : table.state().getTopLocations()) {
                boolean there = Filters.canSpot(table.game, null, Filters.and(Filters.owner(player), Filters.at(location), Filters.or(Filters.character, Filters.starship, Filters.vehicle)));
                float expected = there ? table.game.getModifiersQuerying().getTotalPowerAtLocation(table.state(), location, player, false, false) : -1;
                assertEquals(expected, Float.parseFloat(power.getAttribute("locationIndex" + location.getLocationZoneIndex())), 0.11);
                somewhere += there ? 1 : 0;
            }
        }
        assertTrue(somewhere >= 3);
    }

    @Test
    public void BattleNumbersOnlyForThePlayersInIt() throws Exception {
        //test3: in a whole game only two seats have battle numbers at a time, and a player who is out stays on the page, marked
        SeatsTable table = SeatsTable.withStockDecks(SeatPlan.Mode.FREE_FOR_ALL_3, "wc96", D, L, D);
        table.state().setRandomSeed(1);
        table.seatBots();
        GameCommunicationChannel channel = new GameCommunicationChannel("p1", 0);
        table.game.addGameStateListener("p1", channel);
        table.game.startGame();
        table.playUntil(() -> !table.state().getSeatsInPlay().getLostBecause().isEmpty() && table.state().getSeatsInPlay().getPlayersIn().size() == 2
                && !table.state().getSeatsInPlay().isLeaving("p1") && !table.state().getSeatsInPlay().isLeaving("p2") && !table.state().getSeatsInPlay().isLeaving("p3"), 6000);
        int battles = 0;
        List<Element> all = serialize(channel.consumeGameEvents());
        for (Element event : all) {
            if (!event.getAttribute("type").equals("GS"))
                continue;
            NodeList zones = event.getElementsByTagName("playerZones");
            assertEquals("everybody who sat down", 3, zones.getLength());
            int fighting = 0;
            for (int i = 0; i < 3; i++)
                fighting += ((Element) zones.item(i)).hasAttribute("battlePower") ? 1 : 0;
            assertTrue(fighting == 0 || fighting == 2);
            battles += fighting / 2;
        }
        assertTrue("there was a battle", battles > 0);
        NodeList zones = last(all, "GS").getElementsByTagName("playerZones");
        int out = 0;
        for (int i = 0; i < 3; i++)
            out += ((Element) zones.item(i)).getAttribute("outOfGame").equals("true") ? 1 : 0;
        assertEquals(1, out);
    }

    @Test
    public void WhatPlayersWearIsToldToEverybodyAlsoAfterGoingBack() throws Exception {
        //test: titles and card backs (#2003), in the order of the players; whoever wears nothing has an empty place
        for (SeatPlan.Mode mode : new SeatPlan.Mode[]{SeatPlan.Mode.ONE_ON_ONE, SeatPlan.Mode.FREE_FOR_ALL_4}) {
            boolean two = mode == SeatPlan.Mode.ONE_ON_ONE;
            SeatsTable table = two ? SeatsTable.withStockDecks(mode, "wc96", D, L) : SeatsTable.withStockDecks(mode, "wc96", D, L, D, L);
            table.state().setLooks(java.util.Map.of("p2", new com.gempukku.swccgo.game.state.SeatLook("Nerf Herder", "light-hoth", "mat-endor", "pod-red-five", "shelf-dice", "scene-fortress")));
            for (String receiver : new String[]{"p1", "watcher"}) {
                Element seats = first(events(table, receiver, receiver.equals("p1")), "P");
                assertEquals(two ? ",Nerf Herder" : ",Nerf Herder,,", seats.getAttribute("titles"));
                assertEquals(two ? ",light-hoth" : ",light-hoth,,", seats.getAttribute("backs"));
                assertEquals(two ? ",mat-endor" : ",mat-endor,,", seats.getAttribute("mats"));
                assertEquals(two ? ",shelf-dice" : ",shelf-dice,,", seats.getAttribute("shelves"));
                assertEquals(two ? ",scene-fortress" : ",scene-fortress,,", seats.getAttribute("scenes"));
            }
        }
        // Going back puts a copy of the state in its place, and the table is told anew
        GameWithUndos game = new GameWithUndos("wc96", 1);
        game.table.state().setLooks(java.util.Map.of("p2", new com.gempukku.swccgo.game.state.SeatLook("Nerf Herder", "")));
        game.play(1, moves -> { });
        game.pages();
        List<GameEvent> told = game.events.get("p1").stream().filter(event -> event.getType() == GameEvent.Type.P).toList();
        assertEquals(2, told.size());
        assertEquals("Nerf Herder", told.get(1).getLooks().get("p2").title());
    }

    @Test
    public void TwoPlayersGetNothingNew() throws Exception {
        //test4: a game for two sends the events it always sent
        SeatsTable table = SeatsTable.withStockDecks(SeatPlan.Mode.ONE_ON_ONE, "wc96", D, L);
        List<Element> events = events(table, "p1", true);
        assertFalse(first(events, "P").hasAttribute("teams"));
        assertFalse("nobody wears anything", first(events, "P").hasAttribute("titles"));
        Element stats = last(events, "GS");
        assertEquals(0, stats.getElementsByTagName("powerAtLocations").getLength());
        assertFalse(((Element) stats.getElementsByTagName("playerZones").item(0)).hasAttribute("forceGeneration"));
    }

    @Test
    public void CardsSayWhatHappenedToThem() throws Exception {
        //test: a missing character is "Missing", not "Suspended"; a hit and disarmed one says both; nothing about others
        SeatsTable table = SeatsTable.withStockDecks(SeatPlan.Mode.FREE_FOR_ALL_3, "wc96", D, L, D);
        GameCommunicationChannel channel = new GameCommunicationChannel("p2", 0);
        table.game.addGameStateListener("p2", channel);
        table.game.startGame();
        table.playTo("p1", Phase.DEPLOY);
        PhysicalCard site = table.site(), missing = table.characterAt("p1", site), hit = table.characterAt("p2", site), well = table.characterAt("p3", site);
        table.state().makeGoMissing(table.game, missing);
        hit.setHit(true);
        hit.setDisarmed(true);
        hit.setUndercover(true);
        GameStats stats = new GameStats();
        assertTrue(stats.updateGameStats(table.game));
        channel.sendGameStats(stats);
        List<String> states = java.util.Arrays.asList(last(serialize(channel.consumeGameEvents()), "GS").getAttribute("cardStates").split(" "));
        assertTrue(states.toString(), states.contains(missing.getCardId() + ":Missing"));
        assertTrue("at most two words", states.contains(hit.getCardId() + ":Hit,Undercover"));
        assertFalse(states.stream().anyMatch(state -> state.startsWith(well.getCardId() + ":")));
        hit.setHit(false);
        stats.updateGameStats(table.game);
        assertEquals("a state that ends is gone", "Undercover,Disarmed", stats.getCardStates().get(hit.getCardId()));
    }

    @Test
    public void TheLogNamesPlayersInsteadOfSides() {
        //test: "opponent" becomes the one chosen for the action; links to cards keep their words
        SeatsTable table = SeatsTable.withStockDecks(SeatPlan.Mode.FREE_FOR_ALL_3, "wc96", D, L, D);
        table.game.startGame();
        table.playTo("p1", Phase.DEPLOY);
        assertEquals("p3", table.state().getSideOrPlayer("p3"));
        assertEquals("nobody acts: nobody is named", "p1 makes opponent lose 1 Force", table.state().getSeatsInPlay().nameOpponent(table.state(), "p1 makes opponent lose 1 Force"));
        com.gempukku.swccgo.logic.actions.SystemQueueAction action = new com.gempukku.swccgo.logic.actions.SystemQueueAction() {
            @Override
            public String getPerformingPlayer() {
                return "p1";
            }
        };
        action.setChosenOpponent("p3");
        table.game.getActionsEnvironment().addActionToStack(action);
        String link = "<div class='cardHint' value='1_1'>Our opponent</div>";
        assertEquals("p1 makes p3 lose 1 Force from p3's hand using " + link, table.state().getSeatsInPlay().nameOpponent(table.state(), "p1 makes opponent lose 1 Force from opponent's hand using " + link));
        assertEquals("somebody else's sentence", "p2 makes opponent lose 1 Force", table.state().getSeatsInPlay().nameOpponent(table.state(), "p2 makes opponent lose 1 Force"));
    }

    /** What this receiver gets while the game starts, or when joining a game that has started. */
    private static List<Element> events(SeatsTable table, String receiver, boolean starts) throws Exception {
        GameCommunicationChannel channel = new GameCommunicationChannel(receiver, 0);
        table.game.addGameStateListener(receiver, channel);
        if (starts)
            table.game.startGame();
        return serialize(channel.consumeGameEvents());
    }

    private static List<Element> serialize(List<GameEvent> events) throws Exception {
        Document document = DocumentBuilderFactory.newInstance().newDocumentBuilder().newDocument();
        List<Element> elements = new ArrayList<>();
        for (GameEvent event : events)
            elements.add((Element) new EventSerializer().serializeEvent(document, event));
        return elements;
    }

    private static Element first(List<Element> events, String type) {
        return events.stream().filter(event -> event.getAttribute("type").equals(type)).findFirst().orElseThrow();
    }

    private static Element last(List<Element> events, String type) {
        return events.stream().filter(event -> event.getAttribute("type").equals(type)).reduce((a, b) -> b).orElseThrow();
    }
}
