package com.gempukku.swccgo.hall;

import com.gempukku.swccgo.ai.AiRegistry;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.db.DeckDAO;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.Player;
import com.gempukku.swccgo.game.SwccgFormat;
import com.gempukku.swccgo.game.SwccgGameMediator;
import com.gempukku.swccgo.game.SwccgGameParticipant;
import com.gempukku.swccgo.game.SwccgoServer;
import com.gempukku.swccgo.game.seats.Multiplayer;
import com.gempukku.swccgo.game.seats.SeatPlan;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.guest.GuestDecks;
import com.gempukku.swccgo.guest.PlayNowSide;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

/** Waiting tables for more than two players (swccg-guild/work#18, #25, #36; docs/multiplayer.md). */
public class SeatsHallTests {
    private static final String NOT_STARTED = "The game could not be started because of an error. Please report it.";

    /** The hall as it is, and the same hall with a stand-in for the engine half. */
    private static class Hall extends PlayNowTestServer {
        static SeatPlan started;
        static HallGameTimer timer;
        static SwccgGameMediator game;

        Hall(boolean engineReady) throws Exception {
            super(engineReady ? Hall::create : null);
            started = null;
            game = mock(SwccgGameMediator.class);
            hallServer.setOperational();
            var field = SwccgoServer.class.getDeclaredField("_deckDao");
            field.setAccessible(true);
            var dao = (DeckDAO) field.get(swccgoServer);
            when(dao.getDeckForPlayer(any(Player.class), eq("dark"))).thenReturn(GuestDecks.deck(PlayNowSide.DARK));
            when(dao.getDeckForPlayer(any(Player.class), eq("light"))).thenReturn(GuestDecks.deck(PlayNowSide.LIGHT));
        }

        private static SwccgGameMediator create(SeatPlan plan, SwccgGameParticipant[] participants, SwccgFormat format, HallGameTimer gameTimer) {
            started = plan;
            timer = gameTimer;
            List<SwccgGameParticipant> shuffled = new ArrayList<>(Arrays.asList(participants));
            java.util.Collections.reverse(shuffled);
            when(game.getGameId()).thenReturn("game1");
            when(game.getGameState()).thenReturn(mock(GameState.class));
            when(game.getGameSetup()).thenReturn(com.gempukku.swccgo.game.setup.GameSetup.defaults("open"));
            when(game.getFormat()).thenReturn(format);
            when(game.getPlayersPlaying()).thenAnswer(i -> new ArrayList<>(shuffled));
            when(game.isPlayerPlaying(any())).thenAnswer(i -> plan.getPlayers().contains(i.getArgument(0, String.class)));
            when(game.isPlayerStillIn(any())).thenAnswer(i -> plan.getPlayers().contains(i.getArgument(0, String.class)));
            return game;
        }

        AwaitingTable open(Player host, String deck, String players, String... more) throws HallException {
            return hallServer.createNewTable("open", host, deck, false, "", false, null, false, null, null, false,
                    false, options(players, more));
        }

        void join(AwaitingTable table, Player player, String deck, Integer seat) throws HallException {
            hallServer.joinTableAsPlayer(table.getTableId(), player, deck, false, null, seat);
        }

        void bot(AwaitingTable table, Player host, int seat, String skill, String deck) throws HallException {
            hallServer.addBotToSeat(table.getTableId(), host, seat, skill, deck, false, null);
        }

        /** What the hall page gets for its only table: the row's attributes. */
        Map<String, String> row(Player viewer) {
            Map<String, Map<String, String>> rows = new HashMap<>();
            HallChannelVisitor visitor = mock(HallChannelVisitor.class);
            doAnswer(i -> rows.put(i.getArgument(0), i.getArgument(1))).when(visitor).addTable(any(), any());
            hallServer.signupUserForHall(viewer, visitor);
            return rows.isEmpty() ? null : rows.values().iterator().next();
        }

        JsonObject seats(Player viewer) {
            return JsonParser.parseString(row(viewer).get("seats")).getAsJsonObject();
        }
    }

    private static Map<String, String> options(String players, String... more) {
        Map<String, String> options = new LinkedHashMap<>();
        if (players != null)
            options.put("players", players);
        for (int i = 0; i < more.length; i += 2)
            options.put(more[i], more[i + 1]);
        return options;
    }

    private static String message(org.junit.function.ThrowingRunnable what) {
        return assertThrows(HallException.class, what).getMessage();
    }

    private static List<String> names(TableSeats seats) {
        List<String> names = new ArrayList<>();
        for (int i = 0; i < seats.size(); i++)
            names.add(seats.get(i).isOpen() ? "-" : seats.get(i).getPlayerId());
        return names;
    }

    @Before
    public void on() {
        Multiplayer.setForTests(true);
    }

    @After
    public void readTheConfigurationAgain() {
        Multiplayer.setForTests(null);
    }

    @Test
    public void OffRefusesTheTable() throws Exception {
        //test1: with multiplayer off, a request for more seats is refused and no table is made
        Multiplayer.setForTests(false);
        Hall hall = new Hall(false);
        Player bill = hall.member(1, "Bill");
        assertEquals(Multiplayer.OFF_MESSAGE, message(() -> hall.open(bill, "dark", "2v2")));
        assertNull(hall.row(bill));
    }

    @Test
    public void ATableForTwoHasNoSeatsAndStartsAsBefore() throws Exception {
        //test1: a table for two has no seats, its row says nothing about them, and the second player starts it
        Hall hall = new Hall(false);
        Player bill = hall.member(1, "Bill"), leia = hall.member(2, "Leia");
        AwaitingTable table = hall.open(bill, "dark", "1v1");
        assertNull(table.getSeats());
        assertFalse(hall.row(bill).containsKey("seats"));
        String[] id = new String[1];
        HallInfoVisitor visitor = mock(HallInfoVisitor.class);
        doAnswer(i -> id[0] = i.getArgument(0)).when(visitor).visitTable(any(), any(), anyBoolean(), any(), any(), any(), any(), any(),
                any(), any(), any(), any(), anyBoolean(), any(), anyBoolean(), any(), anyBoolean(), anyBoolean(), anyBoolean(), anyLong(), any(), anyBoolean(), anyBoolean());
        hall.hallServer.processHall(leia, visitor);
        verify(visitor, never()).visitTableSeats(any(), any());
        assertTrue(hall.hallServer.joinTableAsPlayer(id[0], leia, "light", false, null, 4));
        assertNotNull(table.getStartedGameId());
        assertNull(Hall.started);
        assertFalse(hall.row(bill).containsKey("seats"));
        //test2: the seat requests refuse a table for two
        AwaitingTable second = hall.open(bill, "dark", null);
        assertNull(second.getTableId());
    }

    @Test
    public void TwoAgainstTwoSeatsDarkInOneAndThree() throws Exception {
        Hall hall = new Hall(true);
        Player bill = hall.member(1, "Bill"), leia = hall.member(2, "Leia"), han = hall.member(3, "Han Solo"), luke = hall.member(4, "Luke");
        //test1: a host with a Light deck gets seat 2, the first Light seat
        AwaitingTable table = hall.open(bill, "light", "2v2");
        assertEquals(List.of("-", "Bill", "-", "-"), names(table.getSeats()));
        //test2: a seat takes only its side's deck, and a taken seat can't be taken
        assertTrue(message(() -> hall.join(table, leia, "light", 1)).contains("Seat 1 needs a Dark Side deck"));
        assertTrue(message(() -> hall.join(table, leia, "light", 2)).contains("Seat 2 is taken"));
        assertTrue(message(() -> hall.join(table, leia, "light", 5)).contains("seats 1 to 4"));
        //test3: a player picks a seat; without a pick the first that fits
        hall.join(table, leia, "dark", 3);
        hall.join(table, han, "dark", null);
        assertEquals(List.of("Han Solo", "Bill", "Leia", "-"), names(table.getSeats()));
        assertTrue(message(() -> hall.join(table, luke, "dark", null)).contains("No open seat at this table takes a Dark Side deck"));
        //test4: with only people, the last one to sit down starts the game, in seat order, teams alternating
        assertNull(Hall.started);
        hall.join(table, luke, "light", 4);
        assertEquals(List.of("Han Solo", "Bill", "Leia", "Luke"), Hall.started.getPlayers());
        assertEquals(List.of("Leia"), Hall.started.getTeammates("Han Solo"));
        assertEquals(Side.DARK, Hall.started.getSeat("Leia").getDeckSide());
        assertEquals("game1", table.getStartedGameId());
        verify(Hall.game).startGame();
        //test5: the hall lists the game with every name in seat order
        Map<String, String> row = hall.row(bill);
        assertEquals("PLAYING", row.get("status"));
        assertEquals("Han Solo (DARK),Bill (LIGHT),Leia (DARK),Luke (LIGHT)", row.get("players"));
        assertEquals("true", row.get("playing"));
        assertEquals(4, hall.seats(bill).getAsJsonArray("seats").size());
        assertTrue(hall.hallServer.isAtTable("Luke"));
    }

    @Test
    public void APlayerMovesAndChangesDeck() throws Exception {
        Hall hall = new Hall(true);
        Player bill = hall.member(1, "Bill");
        AwaitingTable table = hall.open(bill, "dark", "2v2");
        //test1: moving keeps the deck, frees the old seat, and is checked like joining
        hall.join(table, bill, "", 3);
        assertEquals(List.of("-", "-", "Bill", "-"), names(table.getSeats()));
        assertTrue(message(() -> hall.join(table, bill, null, 2)).contains("needs a Light"));
        assertEquals(List.of("-", "-", "Bill", "-"), names(table.getSeats()));
        //test2: another deck in the same seat, or a deck of the other side in another seat
        assertTrue(message(() -> hall.join(table, bill, "light", null)).contains("Seat 3 needs a Dark"));
        hall.join(table, bill, "light", 4);
        assertEquals(List.of("-", "-", "-", "Bill"), names(table.getSeats()));
        assertTrue(table.getSeats().isHost("Bill"));
    }

    @Test
    public void SameSideAllowedOpensEverySeatButKeepsTheUsualOne() throws Exception {
        //test1: where same-side decks are allowed any seat takes any deck; without a pick you get your side's usual seat
        Hall hall = new Hall(true);
        Player bill = hall.member(1, "Bill"), leia = hall.member(2, "Leia"), han = hall.member(3, "Han");
        AwaitingTable table = hall.open(bill, "light", "2v2", "sameSide", "true");
        hall.join(table, leia, "light", null);
        hall.join(table, han, "light", null);
        assertEquals(List.of("Han", "Bill", "-", "Leia"), names(table.getSeats()));
    }

    @Test
    public void BiggerTeamsHaveSidesAndThreeTeamsTakeAnyDeck() throws Exception {
        Hall hall = new Hall(true);
        Player bill = hall.member(1, "Bill"), leia = hall.member(2, "Leia"), han = hall.member(3, "Han");
        //test1: 3 against 3: odd seats are Dark, even seats Light
        AwaitingTable table = hall.open(bill, "light", "3v3");
        hall.join(table, leia, "light", null);
        hall.join(table, han, "dark", null);
        assertEquals(List.of("Han", "Bill", "-", "Leia", "-", "-"), names(table.getSeats()));
        assertTrue(message(() -> hall.bot(table, bill, 5, "BEGINNER", "light")).contains("Dark"));
        //test2: three teams can't be on opposite sides: every seat takes any deck, and none has a usual side
        AwaitingTable teams = hall.open(bill, "dark", "2v2v2", "teamForceDrains", "noLimit");
        hall.join(teams, leia, "dark", 2);
        hall.join(teams, han, "light", 4);
        assertEquals(List.of("Bill", "Leia", "-", "Han", "-", "-"), names(teams.getSeats()));
        assertNull(teams.getSeats().getUsualSide(0));
    }

    @Test
    public void BotsFillSeatsUnderTheirOwnNamesAndTheHostStarts() throws Exception {
        Hall hall = new Hall(true);
        Player bill = hall.member(1, "Bill"), leia = hall.member(2, "Leia"), han = hall.member(3, "Han");
        AwaitingTable table = hall.open(bill, "dark", "ffa5");
        //test1: only the host adds bots, in open seats; a second bot of the same skill gets a number
        assertTrue(message(() -> hall.bot(table, leia, 2, "BEGINNER", "dark")).contains("Only the host"));
        hall.bot(table, bill, 2, "BEGINNER", "dark");
        hall.bot(table, bill, 3, "BEGINNER", "light");
        hall.bot(table, bill, 4, "RANDO", "light");
        assertTrue(message(() -> hall.bot(table, bill, 1, "RANDO", "light")).contains("Seat 1 is taken"));
        assertEquals(List.of("Bill", "~OzzelBot", "~OzzelBot 2", "~Rando_Cal", "-"), names(table.getSeats()));
        for (String id : table.getSeats().getBots().keySet()) {
            assertTrue(Player.isBot(id));
            assertTrue(Player.isDefaultHallBot(id));
        }
        //test2: a bot can be replaced or taken out, and its name is free again
        hall.bot(table, bill, 2, "ADVANCED", "light");
        hall.hallServer.removeBotFromSeat(table.getTableId(), bill, 4);
        hall.bot(table, bill, 4, "nonsense", "light");
        assertEquals(List.of("Bill", "~YodaBot", "~OzzelBot 2", "~OzzelBot", "-"), names(table.getSeats()));
        assertTrue(message(() -> hall.hallServer.removeBotFromSeat(table.getTableId(), bill, 1)).contains("no bot in seat 1"));
        //test3: Start names what is missing, and a full table with a bot waits for it
        assertEquals("One seat is still open.", message(() -> hall.hallServer.startTable(table.getTableId(), bill)));
        hall.join(table, leia, "dark", null);
        assertNull(Hall.started);
        assertEquals("Every seat at this table is taken.", message(() -> hall.join(table, han, "dark", null)));
        assertTrue(message(() -> hall.hallServer.startTable(table.getTableId(), leia)).contains("Only the host"));
        assertFalse(hall.seats(leia).get("canStart").getAsBoolean());
        assertTrue(hall.seats(bill).get("canStart").getAsBoolean());
        hall.hallServer.startTable(table.getTableId(), bill);
        assertEquals(List.of("Bill", "~YodaBot", "~OzzelBot 2", "~OzzelBot", "Leia"), Hall.started.getPlayers());
        //test4: each bot has its own AI in the game, and nobody else has one
        for (String player : Hall.started.getPlayers())
            assertEquals(player, Player.isBot(player), AiRegistry.isAi("game1", player));
        assertNotSame(AiRegistry.get("game1", "~OzzelBot"), AiRegistry.get("game1", "~OzzelBot 2"));
        AiRegistry.unregisterGame("game1");
    }

    @Test
    public void ABotTableForMoreThanTwoStartsWithOneBotAndWaits() throws Exception {
        //test1: "Play against bots" with more seats puts the chosen bot in a seat and waits for the rest
        Hall hall = new Hall(true);
        Player bill = hall.member(1, "Bill");
        AwaitingTable table = hall.hallServer.createNewTable("open", bill, "dark", false, "", false, null, true, "ADVANCED",
                "dark", false, false, options("2v2"));
        assertEquals(List.of("Bill", "-", "~YodaBot", "-"), names(table.getSeats()));
        assertNull(Hall.started);
    }

    @Test
    public void ABotGameForTwoLeavesBotSeatsElsewhereAlone() throws Exception {
        //test1: a game against OzzelBot starting somewhere does not close a waiting table where OzzelBot has a seat
        Hall hall = new Hall(true);
        Player bill = hall.member(1, "Bill"), leia = hall.member(2, "Leia");
        AwaitingTable table = hall.open(bill, "dark", "ffa3");
        hall.bot(table, bill, 2, "BEGINNER", "dark");
        AwaitingTable forTwo = hall.hallServer.createNewTable("open", leia, "dark", false, "", false, null, true, "BEGINNER",
                "light", false, false, options(null));
        assertNotNull(forTwo.getStartedGameId());
        hall.join(table, leia, "dark", 3);
        assertEquals(List.of("Bill", "~OzzelBot", "Leia"), names(table.getSeats()));
    }

    @Test
    public void StartingAGameFreesThatPlayersSeatElsewhere() throws Exception {
        //test1: Leia's game for two starts; the others keep their seats at the table she was also waiting at
        Hall hall = new Hall(true);
        Player bill = hall.member(1, "Bill"), leia = hall.member(2, "Leia");
        AwaitingTable table = hall.open(leia, "dark", "ffa3");
        hall.join(table, bill, "dark", 2);
        hall.hallServer.createNewTable("open", leia, "dark", false, "", false, null, true, "BEGINNER", "light", false, false, options(null));
        assertEquals(List.of("-", "Bill", "-"), names(table.getSeats()));
        assertTrue(table.getSeats().isHost("Bill"));
        assertTrue(hall.hallServer.isAtTable("Bill"));
    }

    @Test
    public void LeavingFreesTheSeatAndHandsTheTableOn() throws Exception {
        Hall hall = new Hall(true);
        Player bill = hall.member(1, "Bill"), leia = hall.member(2, "Leia"), han = hall.member(3, "Han");
        AwaitingTable table = hall.open(bill, "dark", "ffa4");
        hall.bot(table, bill, 2, "BEGINNER", "dark");
        hall.join(table, leia, "dark", 4);
        //test1: the host leaves; the next person (not the bot) hosts and may add bots
        hall.hallServer.leaveAwaitingTable(bill, table.getTableId());
        assertEquals(List.of("-", "~OzzelBot", "-", "Leia"), names(table.getSeats()));
        assertEquals("Leia", table.getSeats().getHost());
        hall.bot(table, leia, 1, "BEGINNER", "dark");
        //test2: someone who is not the host leaves; the host stays
        hall.join(table, han, "dark", 3);
        hall.hallServer.leaveAwaitingTable(han, table.getTableId());
        assertEquals("Leia", table.getSeats().getHost());
        //test3: with only bots left the table closes; the same when the player's page goes away
        hall.hallServer.leaveAwaitingTablesForLeavingPlayer(leia);
        assertNull(hall.row(bill));
    }

    @Test
    public void OnlySoManyBigGamesAtOnce() throws Exception {
        //test1: with as many big games as the server takes, the next table is told and waits; a game for two still starts
        Hall hall = new Hall(true);
        List<Player> hosts = new ArrayList<>();
        AwaitingTable last = null;
        int fit = Multiplayer.getMaxSeats() / 3;
        for (int i = 0; i <= fit; i++) {
            Player host = hall.member(i + 1, "Host" + (char) ('A' + i));
            hosts.add(host);
            AwaitingTable table = last = hall.open(host, "dark", "ffa3");
            hall.bot(table, host, 2, "BEGINNER", "dark");
            hall.bot(table, host, 3, "BEGINNER", "dark");
            if (i < fit)
                hall.hallServer.startTable(table.getTableId(), host);
        }
        Player host = hosts.get(hosts.size() - 1);
        String id = last.getTableId();
        assertTrue(message(() -> hall.hallServer.startTable(id, host)).contains("no room"));
        assertNull(last.getStartedGameId());
        assertNotNull(hall.hallServer.createNewTable("open", hall.member(50, "Leia"), "dark", false, "", false, null, true, "BEGINNER",
                "light", false, false, options(null)).getStartedGameId());
        //test2: when a game ends its place is free
        when(Hall.game.isFinished()).thenReturn(true);
        hall.hallServer.startTable(id, host);
        assertNotNull(last.getStartedGameId());
        //test3: a finished game counts until it is removed from memory
        List<String> players = Arrays.asList("P1", "P2", "P3", "P4", "P5", "P6", "P7", "P8");
        List<Side> sides = new ArrayList<>();
        SwccgGameParticipant[] participants = new SwccgGameParticipant[8];
        for (int i = 0; i < 8; i++) {
            sides.add(i % 2 == 0 ? Side.DARK : Side.LIGHT);
            participants[i] = new SwccgGameParticipant(players.get(i), GuestDecks.deck(i % 2 == 0 ? PlayNowSide.DARK : PlayNowSide.LIGHT));
        }
        SwccgGameMediator real = hall.swccgoServer.createGameForSeats(SeatPlan.of(SeatPlan.Mode.FREE_FOR_ALL_8, players, sides),
                last.getSwccgoFormat(), "Casual", participants, false, 300, 3600);
        assertEquals("not finished: the hall's own list counts it", 0, hall.swccgoServer.countSeatsOfFinishedBigGames());
        real.getSwccgGame().performAutoCancelGame();
        assertEquals(8, hall.swccgoServer.countSeatsOfFinishedBigGames());
        hall.swccgoServer.removeGame(real.getGameId());
        assertEquals(0, hall.swccgoServer.countSeatsOfFinishedBigGames());
        AiRegistry.unregisterGame("game1");
    }

    @Test
    public void TheHostTakesAPersonOutForGood() throws Exception {
        Hall hall = new Hall(true);
        Player bill = hall.member(1, "Bill"), leia = hall.member(2, "Leia"), han = hall.member(3, "Han");
        AwaitingTable table = hall.open(bill, "dark", "ffa4");
        hall.join(table, leia, "dark", 2);
        hall.bot(table, bill, 3, "BEGINNER", "dark");
        //test1: only the host, only a person, and not themselves
        assertTrue(message(() -> hall.hallServer.removePersonFromSeat(table.getTableId(), leia, 1)).contains("Only the host"));
        assertTrue(message(() -> hall.hallServer.removePersonFromSeat(table.getTableId(), bill, 1)).contains("Leave the table instead"));
        assertTrue(message(() -> hall.hallServer.removePersonFromSeat(table.getTableId(), bill, 3)).contains("Nobody sits in seat 3"));
        hall.hallServer.removePersonFromSeat(table.getTableId(), bill, 2);
        assertEquals(List.of("Bill", "-", "~OzzelBot", "-"), names(table.getSeats()));
        //test2: Leia's page is told who did it, nobody else's is, and she can't sit down again; others can
        assertEquals("Bill", hall.seats(leia).get("removedBy").getAsString());
        assertFalse(hall.seats(bill).has("removedBy"));
        assertTrue(message(() -> hall.join(table, leia, "dark", null)).startsWith("Bill removed you from this table."));
        hall.join(table, han, "dark", 2);
        //test3: a person can be taken out of a table that is full because of a bot, before the start
        hall.bot(table, bill, 4, "BEGINNER", "dark");
        hall.hallServer.removePersonFromSeat(table.getTableId(), bill, 2);
        assertEquals("One seat is still open.", message(() -> hall.hallServer.startTable(table.getTableId(), bill)));
    }

    /** Two seats of one team with these decks: the refusal, or null when they may sit together. */
    private static String together(List<String> first, List<String> second) throws Exception {
        TableSeats seats = new TableSeats(SeatPlan.Mode.TWO_ON_TWO, false, true, VirtualTableScenario._cardLibrary);
        seats.seatPerson(0, "Bill", deckOf(first));
        try {
            seats.seatPerson(2, "Leia", deckOf(second));
            return null;
        } catch (HallException exp) {
            return exp.getMessage();
        }
    }

    private static com.gempukku.swccgo.logic.vo.SwccgDeck deckOf(List<String> cards) {
        var deck = new com.gempukku.swccgo.logic.vo.SwccgDeck("deck");
        cards.forEach(deck::addCard);
        return deck;
    }

    /** The first Dark card in the library for which this holds. */
    private static String darkCard(java.util.function.Predicate<com.gempukku.swccgo.game.SwccgCardBlueprint> which) {
        for (int set = 1; set <= 13; set++)
            for (int number = 1; number < 400; number++) {
                String id = set + "_" + number;
                try {
                    var card = VirtualTableScenario._cardLibrary.getSwccgoCardBlueprint(id);
                    if (card != null && card.getSide() == Side.DARK && which.test(card))
                        return id;
                } catch (RuntimeException noSuchCard) {
                    // numbers have gaps
                }
            }
        throw new AssertionError("no such card");
    }

    @Test
    public void NoDuplicatesCoversWhatBillNamed() throws Exception {
        var unique = com.gempukku.swccgo.common.Uniqueness.UNIQUE;
        //test1: both Darth Vader: the same card, and two different Vader cards
        String vader = darkCard(c -> c.getTitle().equals("Darth Vader"));
        String otherVader = darkCard(c -> c.hasPersona(com.gempukku.swccgo.common.Persona.VADER) && !c.getTitle().equals("Darth Vader"));
        assertNotNull(together(List.of(vader), List.of(vader)));
        String refusal = together(List.of(vader), List.of(otherVader));
        assertNotNull(refusal);
        assertTrue(refusal, refusal.contains("Vader"));
        //test2: the same Objective, starship, vehicle, weapon, device or Effect
        for (var category : List.of(com.gempukku.swccgo.common.CardCategory.OBJECTIVE, com.gempukku.swccgo.common.CardCategory.STARSHIP,
                com.gempukku.swccgo.common.CardCategory.VEHICLE, com.gempukku.swccgo.common.CardCategory.WEAPON,
                com.gempukku.swccgo.common.CardCategory.DEVICE, com.gempukku.swccgo.common.CardCategory.EFFECT)) {
            String card = darkCard(c -> c.getCardCategory() == category && (c.getUniqueness() == unique || category == com.gempukku.swccgo.common.CardCategory.OBJECTIVE));
            assertNotNull(category + " " + card, together(List.of(card), List.of(card)));
        }
        //test3: the same unique location, the same Defensive Shield, and a card that is not unique are fine
        for (String card : List.of(darkCard(c -> c.getCardCategory() == com.gempukku.swccgo.common.CardCategory.LOCATION && c.getUniqueness() == unique),
                darkCard(c -> c.getCardCategory() == com.gempukku.swccgo.common.CardCategory.DEFENSIVE_SHIELD),
                darkCard(c -> c.getCardCategory() == com.gempukku.swccgo.common.CardCategory.CHARACTER && c.getUniqueness() != unique)))
            assertNull(card, together(List.of(card), List.of(card)));
    }

    @Test
    public void NoDuplicatesInATeamNamesTheCard() throws Exception {
        Hall hall = new Hall(true);
        Player bill = hall.member(1, "Bill"), leia = hall.member(2, "Leia"), han = hall.member(3, "Han");
        //test1: a teammate's deck with the same unique card is refused, naming the card and whose deck has it
        AwaitingTable table = hall.open(bill, "dark", "2v2", "teamNoDuplicates", "true");
        String refusal = message(() -> hall.join(table, leia, "dark", 3));
        assertTrue(refusal, refusal.matches("No duplicates in a team: .+ is also in the deck of Bill\\. Choose another deck\\."));
        assertEquals(List.of("Bill", "-", "-", "-"), names(table.getSeats()));
        //test2: a bot's deck is checked too; an opponent's is not, and moving your own deck is no duplicate
        assertTrue(message(() -> hall.bot(table, bill, 3, "BEGINNER", "dark")).contains("No duplicates"));
        hall.join(table, leia, "light", 2);
        hall.join(table, bill, "", 3);
        //test3: allowed unless the host asked for it
        AwaitingTable allowed = hall.open(han, "dark", "2v2");
        hall.bot(allowed, han, 3, "BEGINNER", "dark");
        assertEquals(2, allowed.getSeats().countTaken());
    }

    @Test
    public void InviteOnlyTakesSeveralNames() throws Exception {
        Hall hall = new Hall(true);
        Player bill = hall.member(1, "Bill"), leia = hall.member(2, "Leia"), han = hall.member(3, "Han Solo"), luke = hall.member(4, "Luke");
        //test1: unknown names, yourself, nobody and more than twenty are refused
        assertTrue(message(() -> invite(hall, bill, "ffa3", "Leia, Nobody Here")).contains("no player named 'Nobody Here'"));
        assertTrue(message(() -> invite(hall, bill, "ffa3", "Leia, bill")).contains("invite yourself"));
        assertTrue(message(() -> invite(hall, bill, "ffa3", " , ")).contains("at least one"));
        assertTrue(message(() -> invite(hall, bill, "ffa3", "Leia" + ", Leia".repeat(40) + String.join("", twentyMore(hall)))).contains("at most 20"));
        //test2: the invited see it, others can't join
        AwaitingTable table = invite(hall, bill, "ffa3", "Leia,  Han Solo");
        assertEquals(List.of("Leia", "Han Solo"), table.getInvitees());
        assertEquals("the description is not for names", "", table.getTableDesc());
        assertEquals("Leia, Han Solo", hall.row(luke).get("invited"));
        assertEquals("true", hall.row(leia).get("invitedYou"));
        assertEquals("true", hall.row(han).get("invitedYou"));
        assertFalse(hall.row(luke).containsKey("invitedYou"));
        assertFalse("the host is already seated", hall.row(bill).containsKey("invitedYou"));
        assertTrue(message(() -> hall.join(table, luke, "dark", null)).contains("invite-only"));
        hall.join(table, leia, "dark", null);
        //test3: a host who leaves can come back
        hall.hallServer.leaveAwaitingTable(bill, table.getTableId());
        hall.join(table, bill, "dark", null);
        assertEquals(2, table.getSeats().countTaken());
    }

    private static List<String> twentyMore(Hall hall) {
        List<String> names = new ArrayList<>();
        for (int i = 0; i < 20; i++) {
            hall.member(100 + i, "Friend" + i);
            names.add(", Friend" + i);
        }
        return names;
    }

    private static AwaitingTable invite(Hall hall, Player host, String players, String names) throws HallException {
        return hall.hallServer.createNewTable("open", host, "dark", false, names, false, null, false, null, null, false, true, options(players));
    }

    @Test
    public void WhenAGameCannotStartNobodyLosesASeatAndNothingStaysBehind() throws Exception {
        Hall hall = new Hall(true);
        Player bill = hall.member(1, "Bill"), leia = hall.member(2, "Leia"), han = hall.member(3, "Han");
        AwaitingTable table = hall.open(bill, "dark", "ffa3");
        hall.join(table, leia, "dark", null);
        doThrow(new IllegalStateException("broken on purpose")).when(Hall.game).startGame();
        //test1: the last person is told, and the others keep waiting with the seat open again
        assertEquals(NOT_STARTED, message(() -> hall.join(table, han, "dark", null)));
        assertEquals(List.of("Bill", "Leia", "-"), names(table.getSeats()));
        //test2: the host's Start is told the same and the table stays
        hall.bot(table, bill, 3, "BEGINNER", "dark");
        assertEquals(NOT_STARTED, message(() -> hall.hallServer.startTable(table.getTableId(), bill)));
        assertEquals(List.of("Bill", "Leia", "~OzzelBot"), names(table.getSeats()));
        assertEquals("WAITING", hall.row(bill).get("status"));
        assertFalse(AiRegistry.isAi("game1", "~OzzelBot"));
        assertEquals(0, hall.hallServer.getTablesCount());
    }

    @Test
    public void ThePageHearsAboutEverySeat() throws Exception {
        Hall hall = new Hall(true);
        Player bill = hall.member(1, "Bill"), leia = hall.member(2, "Leia"), han = hall.member(3, "Han");
        AwaitingTable table = hall.open(bill, "dark", "2v2");
        hall.bot(table, bill, 2, "ADVANCED", "light");
        hall.join(table, leia, "dark", 3);
        //test1: the counts, the host, the viewer's own seat and what each seat holds or needs
        JsonObject seen = hall.seats(leia);
        assertEquals("2v2", seen.get("mode").getAsString());
        assertEquals(3, seen.get("taken").getAsInt());
        assertEquals(4, seen.get("total").getAsInt());
        assertEquals("Bill", seen.get("host").getAsString());
        assertFalse(seen.get("youAreHost").getAsBoolean());
        assertEquals(3, seen.get("yourSeat").getAsInt());
        JsonArray seats = seen.getAsJsonArray("seats");
        assertEquals("open", seats.get(3).getAsJsonObject().get("state").getAsString());
        assertEquals("LIGHT", seats.get(3).getAsJsonObject().get("needs").getAsString());
        assertEquals(1, seats.get(2).getAsJsonObject().get("team").getAsInt());
        assertEquals("~YodaBot", seats.get(1).getAsJsonObject().get("name").getAsString());
        //test2: deck names stay with their player; a bot's is told to the host only
        assertTrue(seats.get(2).getAsJsonObject().has("deck"));
        assertFalse(seats.get(0).getAsJsonObject().has("deck"));
        assertFalse(seats.get(1).getAsJsonObject().has("deck"));
        assertTrue(hall.seats(bill).getAsJsonArray("seats").get(1).getAsJsonObject().has("deck"));
        assertEquals(0, hall.seats(han).get("yourSeat").getAsInt());
        //test3: the row lists all names in seat order
        assertEquals("Bill (DARK),~YodaBot (LIGHT),Leia (DARK)", hall.row(han).get("players"));
        assertEquals("Players: 2 against 2", hall.row(han).get("options"));
    }

    @Test
    public void TheChosenTimerReachesTheGame() throws Exception {
        //test1: the table's timer is the game's
        Hall hall = new Hall(true);
        Player bill = hall.member(1, "Bill"), leia = hall.member(2, "Leia"), han = hall.member(3, "Han");
        AwaitingTable table = hall.open(bill, "dark", "ffa3", "timer", "blitz");
        hall.join(table, leia, "dark", null);
        hall.join(table, han, "dark", null);
        assertEquals(HallGameTimer.BLITZ, Hall.timer);
    }
}
