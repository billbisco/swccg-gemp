package com.gempukku.swccgo.decks;

import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.db.DeckDAO;
import com.gempukku.swccgo.db.DeckSerialization;
import com.gempukku.swccgo.db.PlayerDAO;
import com.gempukku.swccgo.db.PublicDeckDAO;
import com.gempukku.swccgo.db.PublicDeckDAO.PublicDeck;
import com.gempukku.swccgo.decks.DeckFinder.Choice;
import com.gempukku.swccgo.decks.DeckFinder.Found;
import com.gempukku.swccgo.decks.DeckFinder.Question;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.Player;
import com.gempukku.swccgo.game.SwccgCardBlueprintLibrary;
import com.gempukku.swccgo.logic.vo.SwccgDeck;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.FileTime;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.zip.GZIPOutputStream;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.*;

/** Finding a deck by what is known about it and by its cards. */
public class DeckFinderTests {
    private static final SwccgCardBlueprintLibrary LIBRARY = VirtualTableScenario._cardLibrary;
    private static final String VADER = "1_168", LUKE = "1_19", TROOPER = "1_194", HUNT_DOWN = "7_297", SHIELD = "13_54";
    private static final Question ALL = new Question(null, null, null, null, null, null, null, null, null);
    private final PublicDeckDAO _public = mock(PublicDeckDAO.class);
    private final DeckDAO _decks = mock(DeckDAO.class);
    private final PlayerDAO _players = mock(PlayerDAO.class);
    private long _now = 1_000_000_000;
    private DeckFinder _finder;
    @Rule
    public TemporaryFolder _folder = new TemporaryFolder();
    private Path _file;

    private static long day(String date) {
        return Instant.parse(date + "T12:00:00Z").toEpochMilli();
    }

    private static PublicDeck tournament(String id, String player, String event, String format, String date, String contents, int wins) {
        return new PublicDeck(id, false, "Deck " + id, player, event, "Event " + event, format, day(date), contents, wins);
    }

    private static SwccgDeck saved(String name, String contents) {
        return DeckSerialization.buildDeckFromContents(name, contents, LIBRARY);
    }

    @Before
    public void setUp() {
        when(_public.tournamentDecks(anyInt())).thenReturn(List.of(
                tournament("t1", "Bill", "a", "open", "2024-12-31", VADER + "," + HUNT_DOWN + "," + TROOPER + "|" + SHIELD, 3),
                tournament("t2", "Leia", "a", "open", "2024-12-31", LUKE, 1),
                tournament("t3", "Bill", "b", "old", "2026-03-01", HUNT_DOWN + "," + TROOPER, 0),
                tournament("t4", "Han", "b", "old", "2026-03-01", "9999_1", 0)));
        PublicDeck game = new PublicDeck("g7d", true, "League deck", "Han", "lr1", "Season 1", "open", day("2025-05-02"), VADER + "|", null);
        when(_public.leagueDecks(anyInt())).thenReturn(List.of(game, new PublicDeck("g5d", true, "League deck", "Han", "lr1", "Season 1", "open", day("2025-04-02"), VADER + "|", null)));
        Player librarian = new Player(1, "Librarian", "x", "u", null, null, null, null);
        when(_players.getPlayer("Librarian")).thenReturn(librarian);
        when(_decks.getAllDecksForPlayer(librarian)).thenReturn(List.of(saved("Zebra", LUKE + "," + VADER), saved("a sample", TROOPER)));
        _file = _folder.getRoot().toPath().resolve("decks.jsonl.gz");
        _finder = new DeckFinder(_public, _decks, _players, LIBRARY, _file, () -> List.of(VADER, LUKE, "1101_5", "200_20", HUNT_DOWN, "11_8", "3_62"), code -> code.equals("old") ? "new" : code, () -> _now, Runnable::run);
    }

    private static List<String> ids(DeckFinder.Answer answer) {
        return answer.decks().stream().map(Found::id).toList();
    }

    private List<String> find(Question question) {
        return ids(_finder.find(question, List.of(), deck -> false));
    }

    private static String choices(DeckFinder.Answer answer, String name) {
        List<String> all = new ArrayList<>();
        for (Choice choice : answer.choices().get(name))
            all.add(choice.label() + " " + choice.count());
        return String.join(", ", all);
    }

    @Test
    public void EachFilterAndTwoTogether() {
        //test1: everything, the latest first, the samples last by name; a deck without a known card is not there; a list played twice is there once
        assertEquals(List.of("t3", "g7d", "t1", "t2", "sample:a sample", "sample:Zebra"), find(ALL));
        assertEquals(List.of("t1", "t2"), find(new Question(null, 2024, null, null, null, null, null, null, null)));
        assertEquals(List.of("t3"), find(new Question(null, null, "b", null, null, null, null, null, null)));
        assertEquals(List.of("t3", "t1"), find(new Question(null, null, null, "Bill", null, null, null, null, null)));
        assertEquals(List.of("t2"), find(new Question(null, null, null, null, Side.LIGHT, null, null, null, null)));
        assertEquals(List.of("g7d"), find(new Question(DeckFinder.LEAGUE, null, null, null, null, null, null, null, null)));
        assertEquals(List.of("t3"), find(new Question(null, null, null, null, null, null, "new", null, null)));
        assertEquals(List.of("g7d"), find(new Question(null, null, null, null, null, null, null, null, "SEASON han")));
        assertEquals(List.of("t1"), find(new Question(null, 2024, null, "Bill", null, null, null, null, null)));
        assertEquals(List.of(), find(new Question(null, 2025, null, "Bill", null, null, null, null, null)));
        //test2: the Objective, by the title that the answer gave
        String objective = _finder.find(ALL, List.of(), deck -> false).choices().get("start").get(0).value();
        assertEquals(List.of("t3", "t1"), find(new Question(null, null, null, null, null, objective, null, null, null)));
    }

    @Test
    public void ADeckThatCantBeReadIsLeftOutAndTheOthersAreFound() {
        when(_public.tournamentDecks(anyInt())).thenReturn(List.of(
                tournament("good1", "Bill", "a", "open", "2024-12-31", VADER, 3),
                tournament("noNumber", "Leia", "a", "open", "2024-12-31", LUKE + ",Luke Skywalker," + "12", 1),
                tournament("noContents", "Han", "a", "open", "2024-12-31", null, 1),
                tournament("good2", "Bill", "b", "old", "2026-03-01", TROOPER, 0)));
        when(_public.leagueDecks(anyInt())).thenReturn(List.of());
        //an entry that is no card number is skipped like an unknown card; a deck without contents is left out
        assertEquals(List.of("good2", "good1", "noNumber", "sample:a sample", "sample:Zebra"), find(ALL));
    }

    @Test
    public void ByCard() {
        //test1: a whole title is that card in any version; cards outside the deck count
        DeckFinder.Answer vader = _finder.find(new Question(null, null, null, null, null, null, null, "Darth Vader", null), List.of(), deck -> false);
        assertEquals(List.of("g7d", "t1", "sample:Zebra"), ids(vader));
        assertEquals(List.of(new Choice("Darth Vader", "Darth Vader", 3)), vader.cards());
        String shield = LIBRARY.getSwccgoCardBlueprint(SHIELD).getTitle();
        assertEquals(List.of("t1"), find(new Question(null, null, null, null, null, null, null, shield, null)));
        //test2: parts of a title find every card with them, and the answer says which
        DeckFinder.Answer parts = _finder.find(new Question(null, null, null, null, null, null, null, "sky luke", null), List.of(), deck -> false);
        assertEquals(List.of("t2", "sample:Zebra"), ids(parts));
        assertEquals("Luke Skywalker", parts.cards().get(0).label());
        assertEquals(List.of(), find(new Question(null, null, null, null, null, null, null, "no such card", null)));
        assertEquals(List.of("g7d", "t1", "sample:Zebra"), find(new Question(null, null, null, null, null, null, null, "darth", null)));
        assertEquals(List.of("t1"), find(new Question(null, 2024, null, null, Side.DARK, null, null, "vader", null)));
    }

    @Test
    public void ByTheNameOfAVersion() {
        //test1: as the wiki, a deck and the lists of cards write it: every version of the card, as with its title
        List<String> vader = List.of("g7d", "t1", "sample:Zebra");
        for (String name : List.of("Darth Vader (V)", "darth vader (v)", "Darth Vader (Premiere)", "Darth Vader (V) (Virtual Block 4) (PC Errata 2013 card)", "Darth Vader (V) (Virtual Set 6: City In The Clouds (Revised))"))
            assertEquals(name, vader, find(card(name)));
        //test2: a card with two sides by both names
        String front = LIBRARY.getSwccgoCardBlueprint(HUNT_DOWN).getTitle();
        assertEquals(find(card(front)), find(card(front + " / Their Fire Has Gone Out Of The Universe (V)")));
        assertFalse(find(card(front)).isEmpty());
        //test3: a name that is no card finds nothing, and brackets alone neither
        assertEquals(List.of(), find(card("No Such Card (V)")));
        assertEquals(List.of(), find(card("(V)")));
        //test4: the spellings of one title are one card; three dots make another
        assertEquals(DeckFinder.spelling("Romas 'Lock' Navander"), DeckFinder.spelling("Romas \"Lock\" Navander"));
        assertEquals(DeckFinder.spelling("Where Are You Taking This...Thing?"), DeckFinder.spelling("Where Are You Taking This ... Thing?"));
        assertEquals(DeckFinder.spelling("Padm\u00e9 Naberrie"), DeckFinder.spelling("Padme Naberrie"));
        assertNotEquals(DeckFinder.spelling("Han Solo"), DeckFinder.spelling("Han... Solo"));
    }

    @Test
    public void TwoCardsWithOneTitleAreToldApart() {
        //test1: Alter of Premiere and of Coruscant, each with a Virtual version
        when(_public.tournamentDecks(anyInt())).thenReturn(List.of(
                tournament("premiere", "Bill", "a", "open", "2024-12-05", "1_234," + TROOPER, 0),
                tournament("virtual", "Bill", "a", "open", "2024-12-04", "200_115", 0),
                tournament("coruscant", "Bill", "a", "open", "2024-12-03", "12_145*", 0),
                tournament("light", "Bill", "a", "open", "2024-12-02", "12_54", 0)));
        when(_public.leagueDecks(anyInt())).thenReturn(List.of());
        assertEquals(List.of("premiere", "virtual"), find(card("Alter (Premiere)")));
        assertEquals(List.of("coruscant", "light"), find(card("Alter (Coruscant)")));
        //test2: the title finds both, and the list of cards offers each
        DeckFinder.Answer both = _finder.find(card("Alter"), List.of(), deck -> false);
        assertEquals(List.of("premiere", "virtual", "coruscant", "light"), ids(both));
        assertEquals(List.of("Alter (Coruscant)", "Alter (Premiere)"), both.cards().stream().map(Choice::label).toList());
        //test3: the names of the wiki's pages lead to the one card
        assertEquals(List.of("premiere", "virtual"), find(card("Alter (Dark) (Premiere)")));
        assertEquals(List.of("coruscant", "light"), find(card("Alter (V) (Dark) (Coruscant) (Virtual Block 7)")));
    }

    private static Question card(String card) {
        return new Question(null, null, null, null, null, null, null, card, null);
    }

    @Test
    public void AListOffersWhatTheOthersLeave() {
        DeckFinder.Answer answer = _finder.find(new Question(null, 2024, null, "Bill", null, null, null, null, null), List.of(), deck -> false);
        assertEquals("the other years of this player", "2026 1, 2024 1", choices(answer, "year"));
        assertEquals("the other players of this year", "Bill 1, Leia 1", choices(answer, "player"));
        assertEquals("Event a 1", choices(answer, "event"));
        assertEquals("tournament 1", choices(answer, "kind"));
        assertEquals("Event b 1, Season 1 1, Event a 2", choices(_finder.find(ALL, List.of(), deck -> false), "event"));
    }

    @Test
    public void OwnDecksComeWithTheQuestionAndOnlyThen() {
        List<Found> own = _finder.own(List.of(saved("Mine", VADER), saved("My second", LUKE)), DeckFinder.MINE);
        assertEquals(List.of("mine:Mine", "g7d", "t1", "sample:Zebra"), ids(_finder.find(new Question(null, null, null, null, null, null, null, "Darth Vader", null), own, deck -> false)));
        assertNull(_finder.byId("mine:Mine"));
        assertFalse(find(ALL).contains("mine:Mine"));
        //test2: a deck that was not played in an event fits a format when it is legal there now
        assertEquals(List.of("mine:Mine", "t3"), ids(_finder.find(new Question(null, null, null, null, null, null, "new", null, null), own, deck -> deck.name().equals("Mine"))));
        assertEquals("Deck t1", _finder.byId("t1").name());
        assertNull(_finder.byId("t99"));
    }

    @Test
    public void WhatDecksWithTheSameObjectivePlayed() {
        String objective = _finder.byId("t1").start();
        List<Found> decks = _finder.startingWith(objective, null);
        assertEquals(2, decks.size());
        List<DeckFinder.Played> played = _finder.played(decks, 2);
        assertEquals(2, played.size());
        assertEquals(List.of(2, 2), played.stream().map(DeckFinder.Played::decks).toList());
        assertTrue(_finder.played(decks, 9).contains(new DeckFinder.Played("Darth Vader", VADER, 1)));
        assertEquals(List.of(), _finder.startingWith("Nothing", null));
        //test2: the years around one
        assertEquals(List.of("t1"), _finder.startingWith(objective, 2023).stream().map(Found::id).toList());
        assertEquals(2, _finder.startingWith(objective, 2025).size());
    }

    @Test
    public void TheDecksAreReadAgainAfterAWhileAndOneBadKindHidesNoOther() {
        find(ALL);
        _now += DeckFinder.KEEP_MILLIS;
        find(ALL);
        verify(_public, times(1)).tournamentDecks(anyInt());
        when(_public.leagueDecks(anyInt())).thenThrow(new RuntimeException("no such table"));
        when(_public.tournamentDecks(anyInt())).thenReturn(List.of(tournament("t9", "Bill", "c", null, "2026-12-01", LUKE, 0)));
        _now++;
        find(ALL); // still the old ones: they are read beside it
        assertEquals(List.of("t9", "sample:a sample", "sample:Zebra"), find(ALL));
        verify(_decks, times(2)).getAllDecksForPlayer(any());
    }

    private void wiki(String... decks) throws IOException {
        try (OutputStream out = new GZIPOutputStream(Files.newOutputStream(_file))) {
            out.write(String.join("\n", decks).getBytes(StandardCharsets.UTF_8));
        }
        Files.setLastModifiedTime(_file, FileTime.fromMillis(_now += DeckFinder.KEEP_MILLIS + 1));
        _finder.all();
    }

    /** As the wiki's index has them, with things that GEMP does not read. */
    private static final String HUNTER = """
            {"id":71,"page":"2001 Worlds Hunter","revid":5,"players":[{"name":"Brian Hunter","page":"Brian Hunter (player)"}],"event":{"name":"2001 World Championship","page":null},"date":"2001-07","year":2001,
            "format":{"name":"DSII","page":"old"},"side":"Dark","stage":"Day 2","finish":"1st","rank":1,"starting":{"page":"Hunt Down And Destroy The Jedi / Their Fire Has Gone Out Of The Universe","label":"Hunt Down"},
            "strategy":"Hunt Down","title":null,"cards":[["Darth Vader (Premiere)",2,"Character",null],["Hunt Down And Destroy The Jedi / Their Fire Has Gone Out Of The Universe",1,"Objective","Hunt Down"],[null,3,"Not identified","Vadr"]],
            "outside":[["Rare Card (Set 99)",1,"Defensive Shield",null]],"total":6,"complete":true,"gemp":null,"flags":["count"]}""".replace("\n", " ");
    private static final String BILLS = """
            {"id":72,"page":"Bill's list","players":[{"name":"Bill","page":null},{"name":"Brian Hunter","page":null}],"event":null,"date":"1999-02-03","year":1999,"format":{"name":"Paper only","page":null},"side":null,
            "stage":null,"finish":null,"starting":null,"strategy":null,"title":null,"cards":[["Luke Skywalker (V)",1,"Character",null]],"outside":[],"complete":false,"gemp":null}""".replace("\n", " ");

    @Test
    public void DecksOfTheWikiAreAmongTheOthers() throws Exception {
        find(ALL);
        wiki(HUNTER, BILLS, "{\"id\":73,\"page\":\"No cards\",\"cards\":[]}");
        assertEquals("by their dates, before the samples", List.of("t3", "g7d", "t1", "t2", "wiki:71", "wiki:72", "sample:a sample", "sample:Zebra"), find(ALL));
        Found deck = _finder.byId("wiki:71");
        assertEquals("Hunt Down Brian Hunter 2001 World Championship Day 2 new old 2001-07 2001 1st DARK 6 true",
                String.join(" ", deck.name(), deck.player(), deck.event(), deck.stage(), deck.format(), deck.formatName(), deck.date(), "" + deck.year(), deck.finish(), "" + deck.side(), "" + deck.size(), "" + deck.whole()));
        assertEquals("the same Objective as in GEMP's own decks", _finder.byId("t1").start(), deck.start());
        //test2: every filter works on them; a card outside the deck and one that GEMP lacks are found by their titles
        assertEquals(List.of("wiki:71"), find(new Question(DeckFinder.WIKI, 2001, "2001 World Championship", "Brian Hunter", Side.DARK, deck.start(), "new", "rare card", "worlds day")));
        assertEquals(List.of("t2", "wiki:72", "sample:Zebra"), find(new Question(null, null, null, null, null, null, null, "Luke Skywalker", null)));
        assertEquals(List.of("wiki:72"), find(new Question(null, null, null, null, null, null, "Paper only", null, null)));
        assertEquals(List.of("t3", "t1", "wiki:71"), _finder.startingWith(deck.start(), null).stream().map(Found::id).toList());
        //test3: what the page lists
        assertEquals("[Line[title=Darth Vader (Premiere), page=Darth Vader (Premiere), count=2, outside=false], Line[title=Hunt Down And Destroy The Jedi / Their Fire Has Gone Out Of The Universe, page=Hunt Down And Destroy The Jedi / Their Fire Has Gone Out Of The Universe, count=1, outside=false], "
                + "Line[title=Vadr, page=null, count=3, outside=false], Line[title=Rare Card (Set 99), page=Rare Card (Set 99), count=1, outside=true]]", deck.source().lines().toString());
        assertEquals("2001 Worlds Hunter", deck.source().page());
        assertEquals("for counting", List.of(VADER, VADER, HUNT_DOWN), deck.deck().getCards());
        assertTrue(deck.source().lines().size() == 4 && _finder.byId("t1").source().lines().isEmpty());
        //test4: without a name, with two players; and a Virtual card is looked for among the Virtual ones
        Found list = _finder.byId("wiki:72");
        assertEquals("Bill's list Bill & Brian Hunter null null false", String.join(" ", list.name(), list.player(), list.event(), "" + list.side(), "" + list.whole()));
        assertTrue(LIBRARY.getSwccgoCardBlueprint(list.deck().getCards().get(0)).hasVirtualSuffix());
    }

    @Test
    public void ACardOfTheWikiIsFoundInGemp() throws Exception {
        String[][] cards = {{"Luke Skywalker", LUKE}, {"Luke Skywalker (V)", "200_20"}, {"Luke Skywalker (V) (Virtual Block 6)", "200_20"}, {"Padm\u00e9 Naberrie (ALT)", "11_8"},
                {"Padm\u00e9 Naberrie (V)", "11_8"}, {"Hoth: North Ridge (4th Marker)", "3_62"}, {"Hoth: North Ridge (4th Marker) (V) (Virtual Block 6)", "3_62"}, {"Darth Vader", null}};
        for (String[] card : cards) {
            wiki("{\"id\":1,\"page\":\"x\",\"side\":\"Light\",\"cards\":[[\"" + card[0] + "\",1,\"x\",null]]}");
            assertEquals(card[0], card[1] == null ? List.of() : List.of(card[1]), _finder.byId("wiki:1").deck().getCards());
        }
    }

    @Test
    public void TheFileThatADeckOfTheWikiOpensFrom() throws Exception {
        wiki(HUNTER, HUNTER.replace("71", "74").replace("\"gemp\":null", "\"gemp\":\"PTDS HD Hunter DS 2001 Worlds.txt\""), BILLS);
        assertEquals("made each night from the page", "deck-71.txt", _finder.byId("wiki:71").source().file());
        assertEquals("uploaded", "PTDS HD Hunter DS 2001 Worlds.txt", _finder.byId("wiki:74").source().file());
        assertNull("only a part of its cards is known", _finder.byId("wiki:72").source().file());
        assertNull(_finder.byId("t1").source().file());
    }

    @Test
    public void TheFileOfTheWikiComesChangesBreaksAndGoes() throws Exception {
        assertEquals(6, find(ALL).size());
        wiki(HUNTER, BILLS);
        assertEquals(8, find(ALL).size());
        //test1: broken, or of another kind: the decks from before stay
        for (String broken : List.of("{\"id\":1,\"page\":\"x\",\"cards\":[[\"Luke\"", "{\"decks\":[]}", "[]", BILLS.replace("1999-02-03", "yesterday"))) {
            wiki(HUNTER, broken);
            assertEquals(broken, 8, find(ALL).size());
        }
        Files.writeString(_file, "no gzip");
        _now += DeckFinder.KEEP_MILLIS + 1;
        find(ALL);
        assertEquals(8, find(ALL).size());
        //test2: a newer one, and none
        wiki(BILLS);
        assertEquals(7, find(ALL).size());
        Files.delete(_file);
        _now += DeckFinder.KEEP_MILLIS + 1;
        find(ALL);
        assertEquals(6, find(ALL).size());
    }

    @Test
    public void ATitleAsItIsPrinted() {
        for (String[] one : new String[][]{{"Darth Vader (Premiere)", "Darth Vader"}, {"Sense (V) (Virtual Set 9 (PC Errata))", "Sense"}, {"Tatooine", "Tatooine"}, {"(Premiere)", "(Premiere)"}, {"Dr. Evazan & \u2022Ponda Baba", "Dr. Evazan & Ponda Baba"}})
            assertEquals(one[1], WikiDecks.printedTitle(one[0]));
    }

    private DeckFinder.Similar like(String contents, int place) {
        return _finder.similar(_finder.own(List.of(saved("Mine", contents)), DeckFinder.MINE).get(0), 10).get(place);
    }

    @Test
    public void SimilarDecksAreOfTheSameSideAndRareCardsCountMore() {
        // Everybody has Vader and a trooper; few have the Objective or the Tie
        String tie = "1_304";
        List<PublicDeck> decks = new ArrayList<>();
        for (int i = 0; i < 12; i++)
            decks.add(tournament("t" + (20 + i), "P" + i, "c", "open", "2025-01-01", VADER + "," + TROOPER, 0));
        decks.add(tournament("t50", "Leia", "c", "open", "2025-01-01", VADER + "," + TROOPER + "," + tie + "," + tie + "," + tie, 0));
        decks.add(tournament("t51", "Han", "c", "open", "2025-01-01", HUNT_DOWN + "," + tie, 0));
        decks.add(tournament("t52", "Luke", "c", "open", "2025-01-01", LUKE, 0));
        when(_public.tournamentDecks(anyInt())).thenReturn(decks);
        when(_public.leagueDecks(anyInt())).thenReturn(List.of());

        DeckFinder.Similar first = like(VADER + "," + TROOPER + "," + tie, 0);
        assertEquals("t50", first.deck().id());
        assertEquals("copy by copy", 3, first.shared());
        assertEquals(1, first.more().size());
        assertEquals("the copies beyond mine", 2, first.more().get(0).count());
        //test2: the Objective is worth more than the cards that everybody plays
        assertEquals("t51", like(HUNT_DOWN + "," + VADER + "," + TROOPER, 0).deck().id());
        //test3: nothing of the other side, never the deck itself, and nothing without cards
        Found vader = _finder.byId("t50");
        List<String> close = _finder.similar(vader, 50).stream().map(one -> one.deck().id()).toList();
        assertFalse(close.contains("t52"));
        assertFalse(close.contains("t50"));
        assertTrue(close.contains("t51"));
        assertEquals(List.of(), _finder.similar(_finder.own(List.of(saved("Empty", "|")), DeckFinder.MINE).get(0), 10));
        //test4: my own deck is only looked at
        assertTrue(_finder.all().stream().noneMatch(deck -> deck.kind().equals(DeckFinder.MINE)));
    }

    @Test
    public void TheSameCardsByTheSamePlayerAreThereOnce() {
        when(_public.tournamentDecks(anyInt())).thenReturn(List.of(tournament("t1", "Bill", "a", "open", "2024-12-31", VADER, 0), tournament("t2", "Bill", "b", "open", "2025-12-31", VADER, 0),
                tournament("t3", "Leia", "b", "open", "2025-12-31", VADER, 0), tournament("t4", "Han", "b", "open", "2025-12-31", TROOPER, 0)));
        when(_public.leagueDecks(anyInt())).thenReturn(List.of());
        assertEquals("the latest of them", List.of("t2", "t3"), _finder.similar(_finder.own(List.of(saved("Mine", VADER)), DeckFinder.MINE).get(0), 10).stream().map(one -> one.deck().id()).filter(id -> id.startsWith("t")).toList());
    }

    @Test
    public void ALinkToAListThatWasPlayedAgainStillLeadsToIt() {
        assertEquals("g7d", _finder.byId("g7d").link());
        assertEquals("the game before", "g7d", _finder.byId("g5d").link());
        assertNull(_finder.byId("g6d"));
        assertEquals("sample:Zebra", _finder.byId("sample:Zebra").link());
        assertNull(_finder.own(List.of(saved("Mine", VADER)), DeckFinder.MINE).get(0).link());
    }
}
