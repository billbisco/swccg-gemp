package com.gempukku.swccgo.decks;

import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.db.DbAccess;
import com.gempukku.swccgo.db.DeckDAO;
import com.gempukku.swccgo.db.DeckSerialization;
import com.gempukku.swccgo.db.PlayerDAO;
import com.gempukku.swccgo.db.PublicDeckDAO;
import com.gempukku.swccgo.db.PublicDeckDAO.PublicDeck;
import com.gempukku.swccgo.decks.DeckFinder.Answer;
import com.gempukku.swccgo.decks.DeckFinder.Found;
import com.gempukku.swccgo.decks.DeckFinder.Question;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.Player;
import com.gempukku.swccgo.game.SwccgCardBlueprintLibrary;
import com.gempukku.swccgo.logic.vo.SwccgDeck;
import org.apache.commons.dbcp2.BasicDataSource;
import org.junit.After;
import org.junit.Assume;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;
import java.util.stream.Collectors;
import java.util.zip.GZIPOutputStream;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.*;

/** The deck catalogue in a real MariaDB. Only with -Dgemp.test.dbUrl of a database that may be emptied: its catalogue is dropped and made again. */
public class DeckCatalogTests {
    private static final SwccgCardBlueprintLibrary LIBRARY = VirtualTableScenario._cardLibrary;
    private static final String VADER = "1_168", LUKE = "1_19", TROOPER = "1_194", HUNT_DOWN = "7_297", SHIELD = "13_54";
    private static final Question ALL = new Question(null, null, null, null, null, null, null, null, null);
    private static final Supplier<List<String>> CARDS = () -> List.of(VADER, LUKE, "1101_5", "200_20", HUNT_DOWN, "11_8", "3_62");
    private static final UnaryOperator<String> CODE = code -> code.equals("old") ? "new" : code;
    private final PublicDeckDAO _public = mock(PublicDeckDAO.class);
    private final DeckDAO _decks = mock(DeckDAO.class);
    private final PlayerDAO _players = mock(PlayerDAO.class);
    private BasicDataSource _source;
    private DbDeckCatalogDAO _dao;
    private long _now = 1_000_000_000;
    @Rule
    public TemporaryFolder _folder = new TemporaryFolder();

    private void run(String... all) throws Exception {
        try (Connection connection = _source.getConnection(); Statement statement = connection.createStatement()) {
            for (String sql : all)
                if (!sql.isBlank())
                    statement.execute(sql);
        }
    }

    private String one(String sql) throws Exception {
        try (Connection connection = _source.getConnection(); Statement statement = connection.createStatement(); ResultSet rs = statement.executeQuery(sql)) {
            return rs.next() ? rs.getString(1) : null;
        }
    }

    private void drop() throws Exception {
        run("DROP TABLE IF EXISTS deck_catalog_card", "DROP TABLE IF EXISTS deck_catalog_title", "DROP TABLE IF EXISTS deck_catalog");
    }

    private void script() throws Exception {
        script("update_add_deck_catalog.sql");
        script("update_deck_catalog_event_type.sql");
    }

    private void script(String name) throws Exception {
        Path script = Path.of("db-scripts", name);
        if (!Files.exists(script))
            script = Path.of("..").resolve(script);
        run(Files.readAllLines(script).stream().filter(line -> !line.startsWith("--")).collect(Collectors.joining("\n")).split(";"));
    }

    private static long day(String date) {
        return Instant.parse(date + "T12:00:00Z").toEpochMilli();
    }

    private static PublicDeck tournament(String id, String player, String event, String format, String date, String contents) {
        return new PublicDeck(id, false, "Deck " + id, player, event, "Event " + event, format, day(date), contents, 2);
    }

    private static PublicDeck league(String id, String date) {
        return new PublicDeck(id, true, "League deck", "Han", "lr1", "Season 1", "open", day(date), VADER + "|", null);
    }

    @Before
    public void setUp() throws Exception {
        String url = System.getProperty("gemp.test.dbUrl");
        Assume.assumeTrue("no database given", url != null && !url.isEmpty());
        _source = new BasicDataSource();
        _source.setUrl(url);
        _source.setUsername(System.getProperty("gemp.test.dbUser", "root"));
        _source.setPassword(System.getProperty("gemp.test.dbPassword", ""));
        drop();
        script();
        script(); // it can be run again
        _dao = new DbDeckCatalogDAO(new DbAccess(_source));
        when(_public.tournamentDecks(anyInt())).thenReturn(List.of(
                tournament("t1", "Bill", "a", "open", "2024-12-30", VADER + "," + HUNT_DOWN + "," + TROOPER + "," + TROOPER + "|" + SHIELD), tournament("t2", "Leia", "a", "open", "2024-12-30", LUKE),
                tournament("t3", "Bill", "b", "old", "2026-03-01", HUNT_DOWN + "," + TROOPER), tournament("t4", "Han", "b", "old", "2026-03-01", "9999_1")));
        when(_public.leagueDecks(anyInt())).thenReturn(List.of(league("g7d", "2025-05-02"), league("g5d", "2025-04-02")));
        Player librarian = new Player(1, "Librarian", "x", "u", null, null, null, null);
        when(_players.getPlayer("Librarian")).thenReturn(librarian);
        when(_decks.getAllDecksForPlayer(librarian)).thenReturn(List.of(saved("Zebra", LUKE + "," + VADER), saved("a sample", TROOPER)));
    }

    @After
    public void tearDown() throws Exception {
        if (_source != null) {
            drop();
            _source.close();
        }
    }

    private static SwccgDeck saved(String name, String contents) {
        return DeckSerialization.buildDeckFromContents(name, contents, LIBRARY);
    }

    private Path file(String... decks) throws IOException {
        Path file = _folder.newFile().toPath();
        try (OutputStream out = new GZIPOutputStream(Files.newOutputStream(file))) {
            out.write(String.join("\n", decks).getBytes(StandardCharsets.UTF_8));
        }
        return file;
    }

    private DeckCatalogImport.Result load(String... decks) throws IOException {
        return new DeckCatalogImport(_dao, LIBRARY, CARDS, CODE, code -> "open".equals(code)).run(file(decks), true, false);
    }

    private static final String HUNTER = """
            {"id":71,"page":"2001 Worlds Hunter","revid":5,"players":[{"name":"Brian Hunter","page":null}],"event":{"name":"2001 World Championship","page":null},"event_type":"world","date":"2001-07","year":2001,
            "format":{"name":"DSII","page":"old"},"side":"Dark","stage":"Day 2","finish":"1st","starting":{"page":"Hunt Down And Destroy The Jedi / Their Fire Has Gone Out Of The Universe","label":"Hunt Down"},
            "strategy":"Hunt Down","title":null,"cards":[["Darth Vader (Premiere)",2,"Character",null],["Hunt Down And Destroy The Jedi / Their Fire Has Gone Out Of The Universe",1,"Objective","Hunt Down"],[null,3,"Not identified","Vadr"]],
            "outside":[["Rare Card (Set 99)",1,"Defensive Shield",null]],"complete":true,"gemp":null,
            "deck_file":"<deck><!-- deck: PDSII HD Hunter DS 2001 Worlds --><!-- missing: 1x Rare Card (Set 99) --><!-- not identified: 3x Vadr --><!-- Darth Vader (Premiere) played: GEMP has no card with its text; 1_168 (Darth Vader) stands in --><card blueprintId='1_168'/><card blueprintId='1_168'/><card blueprintId='7_297'/><cardOutsideDeck blueprintId='13_54'/></deck>"}""".replace("\n", " ");
    private static final String PART = """
            {"id":72,"page":"Bill's 100% list_1","players":[{"name":"Bill","page":null},{"name":"Brian Hunter","page":null}],"event":null,"event_type":"strategy","date":"1999-02-03","year":1999,"format":{"name":"Paper only","page":null},"side":null,
            "stage":null,"finish":null,"starting":null,"strategy":null,"title":null,"cards":[["Luke Skywalker (V)",1,"Character",null],[null,2,"x","Padm\u00e9?"]],"outside":[],"complete":false,"gemp":null,"deck_file":null}""".replace("\n", " ");

    private DeckFinder finder(DeckCatalogDAO dao, Path file) {
        return new DeckFinder(_public, _decks, _players, LIBRARY, file, CARDS, CODE, dao, () -> _now, Runnable::run);
    }

    /** What a player sees of an answer; ids of the catalogue are its own. */
    private static String seen(Answer answer) {
        return answer.decks().size() + " " + answer.decks().stream().map(deck -> String.join("/", deck.kind(), deck.name(), "" + deck.player(), "" + deck.event(), "" + deck.eventType(), "" + deck.stage(), "" + deck.format(), "" + deck.formatName(),
                "" + deck.time(), "" + deck.date(), "" + deck.year(), "" + deck.wins(), "" + deck.finish(), "" + deck.side(), "" + deck.start(), "" + deck.size(), "" + deck.whole(), "" + deck.source().page())).toList()
                + "\n" + answer.choices() + "\n" + answer.cards();
    }

    @Test
    public void TheCatalogueAnswersAsTheMemoryDoes() throws Exception {
        load(HUNTER, PART);
        DeckFinder memory = finder(null, file(HUNTER, PART)), catalogue = finder(_dao, null);
        List<Found> own = memory.own(List.of(saved("Mine", VADER), saved("My second", LUKE)), DeckFinder.MINE), mine = catalogue.own(List.of(saved("Mine", VADER), saved("My second", LUKE)), DeckFinder.MINE);
        String start = memory.byId("t1").start();
        List<Question> questions = new ArrayList<>(List.of(ALL, new Question(null, 2024, null, null, null, null, null, null, null), new Question(null, null, "b", null, null, null, null, null, null),
                new Question(null, 2024, null, "Bill", null, null, null, null, null), new Question(null, null, null, null, null, null, null, null, null, "world"),
                new Question(null, 2025, null, null, null, null, null, null, null, "online"), new Question(null, null, null, null, Side.LIGHT, null, null, null, null),
                new Question(null, null, null, null, null, start, null, null, null), new Question("league", null, null, null, null, null, null, null, null), new Question("wiki", null, null, null, null, null, null, null, null),
                new Question(null, null, null, null, null, null, "new", null, null), new Question(null, null, null, null, null, null, "Paper only", null, null),
                new Question(null, null, null, null, null, null, null, "Darth Vader", null), new Question(null, null, null, null, null, null, null, "sky luke", null),
                new Question(null, null, null, null, null, null, null, "darth", null), new Question(null, null, null, null, null, null, null, "no such card", null),
                new Question(null, null, null, null, null, null, null, "rare card", null), new Question(null, null, null, null, null, null, null, "vadr", null),
                new Question(null, 2024, null, null, Side.DARK, null, null, "vader", null), new Question(null, null, null, null, null, null, null, null, "SEASON han"),
                new Question(null, null, null, null, null, null, null, null, "100% list_1"), new Question(null, null, null, null, null, null, null, null, "100_"),
                new Question(null, null, null, null, null, null, null, null, "' OR 1=1 --"), new Question("wiki", 2001, "2001 World Championship", "Brian Hunter", Side.DARK, start, "new", "darth", "worlds day")));
        for (Question question : questions)
            for (boolean mineToo : new boolean[]{false, true})
                // Two decks of one day are in another order there; t1 and t2 are
                assertEquals("" + question, sorted(seen(memory.find(question, mineToo ? own : List.of(), deck -> List.of("Zebra", "Mine").contains(deck.name())))),
                        sorted(seen(catalogue.find(question, mineToo ? mine : List.of(), deck -> List.of("Zebra", "Mine").contains(deck.name())))));
        assertEquals(memory.all().stream().map(Found::name).toList().subList(6, 8), catalogue.all().stream().map(Found::name).toList().subList(6, 8));
        assertEquals(memory.startingWith(start, null).size(), catalogue.startingWith(start, null).size());
        assertEquals(1, catalogue.startingWith(start, 2002).size());
        assertEquals("the exact cards", List.of(3, 2), catalogue.played(catalogue.startingWith(start, null), 9).stream().filter(card -> List.of(HUNT_DOWN, VADER).contains(card.id())).map(DeckFinder.Played::decks).toList());
    }

    private static String sorted(String text) {
        return Arrays.stream(text.split("[\\[\\],\n]+")).map(String::strip).sorted().collect(Collectors.joining("\n"));
    }

    @Test
    public void EveryDeckIsOpenedFromItsRow() throws Exception {
        load(HUNTER, PART, HUNTER.replace("71", "74").replace("\"gemp\":null", "\"gemp\":\"PTDS_HD Hunter DS 2001 Worlds.txt\""));
        DeckFinder finder = finder(_dao, null);
        Found event = finder.find(new Question("tournament", 2024, null, "Bill", null, null, null, null, null), List.of(), deck -> false).decks().get(0);
        assertTrue(event.id(), event.id().matches("c\\d+"));
        SwccgDeck deck = finder.byId(event.id()).deck();
        assertEquals(List.of(VADER, HUNT_DOWN, TROOPER, TROOPER), deck.getCards());
        assertEquals(List.of(SHIELD), deck.getCardsOutsideDeck());
        //test2: the ids from before the catalogue
        for (String[] one : new String[][]{{"t1", event.id()}, {"wiki:71", null}, {"sample:Zebra", null}, {"g7d", null}, {"g5d", finder.byId("g7d").id()}})
            assertEquals(one[0], one[1] == null ? finder.byId(one[0]).id() : one[1], finder.byId(finder.byId(one[0]).id()).id());
        for (String none : List.of("c999999", "c", "t99", "g6d", "mine:Mine", "sample:t1", "wiki:x", "71"))
            assertNull(none, finder.byId(none));
        //test3: a deck of the wiki has its exact cards, and what is to be said about them
        Found hunter = finder.byId("wiki:71");
        assertTrue(hunter.source().ready());
        WikiDeckFile file = hunter.source().opened();
        assertEquals(List.of(VADER, VADER, HUNT_DOWN), file.cards);
        assertEquals("PDSII HD Hunter DS 2001 Worlds {Rare Card (Set 99)=1} {Vadr=3} {} {1_168=[Darth Vader (Premiere)]}", String.join(" ", file.name, "" + file.missing, "" + file.notIdentified, "" + file.otherSide, "" + file.standIns));
        //test4: only a part of the cards is known: the lines of the page
        Found part = finder.byId("wiki:72");
        assertFalse(part.source().ready());
        assertNull(part.source().opened());
        assertNull(part.source().file());
        assertEquals("[Line[title=Luke Skywalker (V), page=Luke Skywalker (V), count=1, outside=false], Line[title=Padm\u00e9?, page=null, count=2, outside=false]]", part.source().lines().toString());
        //test5: links on wiki pages, by the page's number and by the uploaded file as anybody may write it
        assertEquals(3, finder.wikiFile("deck-71.txt").cards.size());
        assertEquals(3, finder.wikiFile("pTDS HD_Hunter_DS 2001 Worlds.txt").cards.size());
        assertNull(finder.wikiFile("deck-72.txt"));
        assertNull(finder.wikiFile("deck-99.txt"));
        assertNull(finder.wikiFile("Another.txt"));
    }

    @Test
    public void AnOlderTextIsReadAsTheOneOfTheDay() throws Exception {
        String worlds = """
                {"id":78887,"page":"2026 Worlds ISB","players":[{"name":"P","page":null}],"event":{"name":"2026 World Championship","page":null},"date":"2026-10-25","year":2026,"format":{"name":"Open","page":"open"},
                "side":"Dark","stage":null,"finish":"1","starting":null,"strategy":null,"title":null,"cards":[["Darth Vader",1,"Character",null]],"outside":[],"complete":true,"gemp":null,"deck_file":"%s"}""".replace("\n", " ").formatted(TextInForceTests.file(TextInForceTests.ISB));
        String step = worlds.replace("78887", "78894").replace("\"Dark\"", "\"Light\"").replace(TextInForceTests.file(TextInForceTests.ISB), TextInForceTests.file(TextInForceTests.WATCH_YOUR_STEP));
        String diplo = step.replace("78894", "78896").replace(TextInForceTests.file(TextInForceTests.WATCH_YOUR_STEP), TextInForceTests.file(TextInForceTests.DIPLOMATIC_MISSION));
        assertEquals(3, load(worlds, step, diplo).newerTexts());
        assertEquals("again: nothing to write", 0, load(worlds, step, diplo).changed());
        DeckFinder finder = finder(_dao, null);
        assertEquals("{200_99=Vote Of No Confidence [Printed]}", finder.byId("wiki:78887").source().opened().newerTexts.toString());
        assertEquals("the button on the wiki page", "{200_99=Vote Of No Confidence [Printed]}", finder.wikiFile("deck-78887.txt").newerTexts.toString());
        DeckMatch match = new DeckMatch(finder, VirtualTableScenario._formatLibrary);
        for (String light : List.of("wiki:78894", "wiki:78896"))
            assertEquals("open", match.format(match.look("wiki:78887"), match.look(light)));
        // An older day, and a format of a certain time: as the file has it
        load(worlds.replace("2026-10-25", "2023-10-25"), step.replace("\"page\":\"open\"", "\"page\":\"old\""));
        _now += DeckFinder.KEEP_MILLIS + 1;
        finder.all();
        for (String id : List.of("wiki:78887", "wiki:78894"))
            assertEquals(id, "{}", finder.byId(id).source().opened().newerTexts.toString());
        assertTrue(finder.byId("wiki:78887").deck().getCardsOutsideDeck().contains("200_99o"));
    }

    /** A real deck file through the real import: its shields are the ones of the day; without them it gets them, for a game and in the deck builder, and the row stays as it was. */
    @Test
    public void ShieldsAreAddedBesideWhatTheListHas() throws Exception {
        String file = new String(DatedShieldsTests.alperstein(), StandardCharsets.UTF_8), line = """
                {"id":%d,"page":"%s","players":[{"name":"P","page":null}],"event":{"name":"2026 World Championship","page":null},"date":"2026-10-24","year":2026,"format":{"name":"Open","page":"open"},
                "side":"Light","stage":null,"finish":"1","starting":null,"strategy":null,"title":null,"cards":[["Luke Skywalker",1,"Character",null]],"outside":[],"complete":true,"gemp":null,"deck_file":%s}""".replace("\n", " ");
        com.google.gson.Gson gson = new com.google.gson.Gson();
        load(line.formatted(78883, "With shields", gson.toJson(file)), line.formatted(78884, "Without", gson.toJson(file.replaceAll("<cardOutsideDeck[^>]*blueprintId=\"(?!13_16)[^>]*/>", ""))));
        DeckFinder finder = finder(_dao, null);
        DeckMatch match = new DeckMatch(finder, VirtualTableScenario._formatLibrary);
        String row = one("SELECT cards FROM deck_catalog WHERE source_key = '78884'");
        DeckMatch.Playable whole = match.look("wiki:78883"), bare = match.look("wiki:78884");
        assertNull(whole.problem(), whole.problem());
        assertEquals("2026-10-24", DatedShields.dateOf(whole.deck()));
        assertEquals("2026-10-24 open", finder.wikiFile("deck-78884.txt").date + " " + finder.wikiFile("deck-78884.txt").format);
        assertEquals(29, whole.cards().getCardsOutsideDeck().size());
        assertEquals(List.of("13_16"), bare.cards().getCardsOutsideDeck());
        List<String> added = DatedShields.of(LIBRARY, VirtualTableScenario._formatLibrary.getFormat("open"), DatedShields.dateOf(bare.deck()), bare.deck().side(), bare.cards().getCardsOutsideDeck()).cards();
        DeckMatch.Playable more = match.with(bare, added);
        assertNull(more.problem(), more.problem());
        assertEquals(new java.util.TreeSet<>(whole.cards().getCardsOutsideDeck()), new java.util.TreeSet<>(more.cards().getCardsOutsideDeck()));
        assertEquals("still in Open", "open", match.format(more, match.with(whole, List.of())));
        assertEquals("the list stays", List.of("13_16"), match.look("wiki:78884").cards().getCardsOutsideDeck());
        assertEquals(row, one("SELECT cards FROM deck_catalog WHERE source_key = '78884'"));
        assertEquals(0, load(line.formatted(78883, "With shields", gson.toJson(file)), line.formatted(78884, "Without", gson.toJson(file.replaceAll("<cardOutsideDeck[^>]*blueprintId=\"(?!13_16)[^>]*/>", "")))).changed());
    }

    @Test
    public void TheLinkOfADeckStays() throws Exception {
        List<String> links = List.of("t1", "g7d", "sample:Zebra", "wiki:71");
        DeckFinder before = finder(null, file(HUNTER, PART));
        List<String> names = links.stream().map(link -> before.byId(link).name()).toList();
        load(HUNTER, PART);
        DeckFinder finder = finder(_dao, null);
        List<String> ids = links.stream().map(link -> finder.byId(link).id()).toList();
        assertEquals("the same decks as before the catalogue", names, links.stream().map(link -> finder.byId(link).name()).toList());
        for (DeckFinder one : List.of(before, finder)) {
            assertEquals(links, links.stream().map(link -> one.byId(link).link()).toList());
            assertTrue("in the list as in the deck", one.all().stream().allMatch(deck -> deck.link().equals(one.byId(deck.id()).link())));
        }
        //test2: a nightly import with a corrected deck keeps link and id
        load(HUNTER.replace("Brian Hunter", "B. Hunter"), PART);
        _now += DeckFinder.KEEP_MILLIS + 1;
        finder.all();
        assertEquals("B. Hunter", finder.byId("wiki:71").player());
        assertEquals(ids, links.stream().map(link -> finder.byId(link).id()).toList());
        //test3: tables that were made and filled anew give other ids; the links stay
        drop();
        script();
        run("ALTER TABLE deck_catalog AUTO_INCREMENT = 500");
        load(PART, HUNTER);
        DeckFinder again = finder(_dao, null);
        assertEquals(links, links.stream().map(link -> again.byId(link).link()).toList());
        assertEquals(names, links.stream().map(link -> again.byId(link).name()).toList());
        assertNull("the old id is nobody's", again.byId(ids.get(3)));
    }

    @Test
    public void SimilarDecksAreTheSameFromTheCatalogue() throws Exception {
        load(HUNTER, PART);
        List<String> seen = new ArrayList<>();
        for (DeckFinder finder : List.of(finder(null, file(HUNTER, PART)), finder(_dao, null))) {
            Found mine = finder.own(List.of(saved("Mine", VADER + "," + VADER + "," + HUNT_DOWN)), DeckFinder.MINE).get(0);
            List<DeckFinder.Similar> similar = finder.similar(mine, 10);
            assertEquals("copy by copy, also from the names of a wiki page", 3, similar.stream().filter(one -> one.deck().kind().equals("wiki")).findFirst().orElseThrow().shared());
            assertTrue(similar.stream().noneMatch(one -> one.deck().side() == Side.LIGHT));
            seen.add(similar.stream().map(one -> one.deck().kind() + " " + one.deck().player() + " " + one.shared()).toList().toString());
        }
        assertEquals(seen.get(0), seen.get(1));
        // What GEMP lacks is among what the other deck has more; what can't be built is not played
        DeckFinder finder = finder(_dao, null);
        assertTrue(new DeckMatch(finder, VirtualTableScenario._formatLibrary).look("wiki:71").problem().contains("Missing: Rare Card (Set 99)"));
        assertTrue(new DeckMatch(finder, VirtualTableScenario._formatLibrary).look("wiki:72").problem().contains("Only a part"));
    }

    @Test
    public void AnImportWritesOnlyWhatIsDifferent() throws Exception {
        String[] decks = new String[100];
        for (int i = 0; i < 100; i++)
            decks[i] = HUNTER.replace("71", String.valueOf(1000 + i));
        assertEquals(new DeckCatalogImport.Result(100, 100, 0, 0, 0, 0, 0, 0), load(decks));
        assertEquals(new DeckCatalogImport.Result(100, 0, 0, 0, 0, 0, 0, 0), load(decks));
        String id = one("SELECT id FROM deck_catalog WHERE source_key = '1000'");
        //test1: a revision of the page that changes nothing of the deck; another finish; one gone; one new
        decks[1] = decks[1].replace("\"revid\":5", "\"revid\":6");
        decks[0] = decks[0].replace("\"1st\"", "\"2nd\"").replace("<card blueprintId='7_297'/>", "<card blueprintId='1_19'/>");
        decks[99] = HUNTER.replace("71", "2000");
        assertEquals(new DeckCatalogImport.Result(100, 1, 1, 1, 1, 0, 0, 0), load(decks));
        assertEquals("the same id", id, one("SELECT id FROM deck_catalog WHERE source_key = '1000' AND finish = '2nd'"));
        assertEquals("1", one("SELECT COUNT(*) FROM deck_catalog_card c JOIN deck_catalog_title t ON t.id = c.title_id WHERE t.title = 'Luke Skywalker'"));
        assertEquals("no cards of a deck that is gone", "0", one("SELECT COUNT(*) FROM deck_catalog_card WHERE deck_id NOT IN (SELECT id FROM deck_catalog)"));
        //test2: files that are not believed: half of the decks, none, twice the same, cut off, all without their cards
        String before = one("SELECT GROUP_CONCAT(revision ORDER BY id) FROM deck_catalog");
        assertThrows(DeckCatalogImport.RefusedException.class, () -> load(Arrays.copyOf(decks, 50)));
        assertThrows(DeckCatalogImport.RefusedException.class, () -> load("{\"id\":1,\"page\":\"x\",\"cards\":[]}"));
        assertThrows(DeckCatalogImport.RefusedException.class, () -> load(HUNTER, HUNTER));
        assertThrows(DeckCatalogImport.RefusedException.class, () -> load(Arrays.stream(decks).map(deck -> deck.replaceAll("\"deck_file\":.*", "\"deck_file\":null}")).toArray(String[]::new)));
        byte[] whole = Files.readAllBytes(file(decks));
        Path cut = _folder.newFile().toPath();
        Files.write(cut, Arrays.copyOf(whole, whole.length - 20));
        assertThrows(IOException.class, () -> new DeckCatalogImport(_dao, LIBRARY, CARDS, CODE, code -> "open".equals(code)).run(cut, true, false));
        assertEquals(before, one("SELECT GROUP_CONCAT(revision ORDER BY id) FROM deck_catalog"));
        //test3: only looking; and meant
        DeckCatalogImport again = new DeckCatalogImport(_dao, LIBRARY, CARDS, CODE, code -> "open".equals(code));
        assertEquals(50, again.run(file(Arrays.copyOf(decks, 50)), false, true).removed());
        assertEquals("100", one("SELECT COUNT(*) FROM deck_catalog"));
        assertEquals(50, again.run(file(Arrays.copyOf(decks, 50)), true, true).removed());
        assertEquals("50", one("SELECT COUNT(*) FROM deck_catalog"));
    }

    @Test
    public void TheKindOfEventComesWithTheScriptAndTheNextImport() throws Exception {
        // As a server has it now: the tables without the column, filled
        run("ALTER TABLE deck_catalog DROP COLUMN event_type");
        assertFalse(_dao.hasEventTypes());
        assertEquals(2, load(HUNTER, PART).added());
        String before = one("SELECT GROUP_CONCAT(revision ORDER BY id) FROM deck_catalog WHERE source = 'wiki'");
        DeckFinder finder = finder(_dao, null);
        Question worlds = new Question(null, null, null, null, null, null, null, null, null, "world");
        assertEquals(8, finder.find(ALL, List.of(), deck -> false).decks().size());
        assertEquals("no list with only a part of it", List.of(), finder.find(ALL, List.of(), deck -> false).choices().get("type"));
        assertEquals(0, finder.find(worlds, List.of(), deck -> false).decks().size());
        assertEquals("nothing is written again for the lack of it", 0, load(HUNTER, PART).changed());
        //test2: the script, while the server runs; then the import
        String id = finder.byId("wiki:71").id();
        script("update_deck_catalog_event_type.sql");
        script("update_deck_catalog_event_type.sql");
        _now += DeckFinder.KEEP_MILLIS + 1;
        assertEquals(8, finder.find(ALL, List.of(), deck -> false).decks().size());
        assertEquals("the script alone changes no deck", before, one("SELECT GROUP_CONCAT(revision ORDER BY id) FROM deck_catalog WHERE source = 'wiki'"));
        assertEquals(new DeckCatalogImport.Result(2, 0, 2, 0, 0, 1, 0, 0), load(HUNTER, PART));
        assertEquals(0, load(HUNTER, PART).changed());
        _now += DeckFinder.KEEP_MILLIS + 1;
        finder.all();
        assertEquals("[Choice[value=world, label=world, count=1], Choice[value=online, label=online, count=4], Choice[value=strategy, label=strategy, count=1]]", finder.find(worlds, List.of(), deck -> false).choices().get("type").toString());
        assertEquals(List.of(id), finder.find(worlds, List.of(), deck -> false).decks().stream().map(Found::id).toList());
        assertEquals("world", finder.byId("wiki:71").eventType());
        assertEquals("events on GEMP are online anyway", "0", one("SELECT COUNT(*) FROM deck_catalog WHERE source <> 'wiki' AND event_type IS NOT NULL"));
        //test3: taken back
        run("ALTER TABLE deck_catalog DROP COLUMN event_type");
        assertEquals(2, load(HUNTER, PART).changed());
        assertEquals(before, one("SELECT GROUP_CONCAT(revision ORDER BY id) FROM deck_catalog WHERE source = 'wiki'"));
        _now += DeckFinder.KEEP_MILLIS + 1;
        assertEquals(8, finder.find(ALL, List.of(), deck -> false).decks().size());
    }

    @Test
    public void OnlyWhatIsPublicNowIsThere() throws Exception {
        load(HUNTER);
        DeckFinder finder = finder(_dao, null);
        assertEquals(7, finder.find(ALL, List.of(), deck -> false).decks().size());
        String league = finder.byId("g7d").id();
        //test1: an event deck is no longer public; the league list was played again and is the same deck
        when(_public.tournamentDecks(anyInt())).thenReturn(List.of(tournament("t2", "Leia", "a", "open", "2024-12-30", LUKE)));
        when(_public.leagueDecks(anyInt())).thenReturn(List.of(league("g9d", "2025-06-02"), league("g7d", "2025-05-02")));
        _now += DeckFinder.KEEP_MILLIS + 1;
        finder.all();
        assertNull(finder.byId("t1"));
        assertEquals("1", one("SELECT COUNT(*) FROM deck_catalog WHERE source = 'tournament'"));
        assertEquals(league, finder.byId("g9d").id());
        //test2: a kind that can't be read is not shown, though it is in the table
        when(_public.tournamentDecks(anyInt())).thenThrow(new RuntimeException("no such table"));
        _now += DeckFinder.KEEP_MILLIS + 1;
        finder.all();
        assertNull(finder.byId("t2"));
        assertEquals(List.of("league", "sample", "wiki"), finder.find(ALL, List.of(), deck -> false).choices().get("kind").stream().map(DeckFinder.Choice::value).toList());
        //test3: a new name is in the table at once, and not for the player of that name on the wiki
        run("UPDATE deck_catalog SET player = 'Han' WHERE source = 'wiki'");
        try (Connection connection = _source.getConnection()) {
            DbDeckCatalogDAO.renamed(connection, "Han", "Closed account 5");
        }
        assertEquals("Closed account 5", one("SELECT player FROM deck_catalog WHERE source = 'league'"));
        assertEquals("Han", one("SELECT player FROM deck_catalog WHERE source = 'wiki'"));
    }

    @Test
    public void WithoutTheTablesOrTheWikiInThemItIsAsBefore() throws Exception {
        Path file = file(HUNTER, PART);
        DeckFinder finder = finder(_dao, file);
        assertEquals("empty tables", "t3", finder.find(ALL, List.of(), deck -> false).decks().get(0).id());
        assertNull(finder.wikiFile("deck-71.txt"));
        assertEquals("0", one("SELECT COUNT(*) FROM deck_catalog"));
        load(HUNTER, PART);
        _now += DeckFinder.KEEP_MILLIS + 1;
        finder.all();
        assertTrue(finder.find(ALL, List.of(), deck -> false).decks().get(0).id().startsWith("c"));
        assertNotNull(finder.wikiFile("deck-71.txt"));
        //test2: the tables go while the server runs
        drop();
        assertThrows(RuntimeException.class, () -> finder.byId("wiki:71"));
        assertNull(finder.wikiFile("deck-71.txt"));
        _now += DeckFinder.KEEP_MILLIS + 1;
        finder.all();
        assertEquals("t3", finder.find(ALL, List.of(), deck -> false).decks().get(0).id());
        try (Connection connection = _source.getConnection()) {
            DbDeckCatalogDAO.renamed(connection, "Han", "x");
        }
        assertFalse(new DbDeckCatalogDAO(new DbAccess(_source)).isAvailable());
        verify(_decks, atLeastOnce()).getAllDecksForPlayer(any());
    }
}
