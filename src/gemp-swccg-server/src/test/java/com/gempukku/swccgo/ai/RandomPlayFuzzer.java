package com.gempukku.swccgo.ai;

import com.gempukku.swccgo.common.CardCategory;
import com.gempukku.swccgo.common.GameEndReason;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.logic.GameUtils;
import com.gempukku.swccgo.logic.modifiers.querying.ModifiersLogic;
import com.gempukku.swccgo.logic.timing.DefaultSwccgGame;
import com.gempukku.swccgo.logic.timing.DefaultUserFeedback;
import com.gempukku.swccgo.game.CardInfoRecordingAccess;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgCardBlueprint;
import com.gempukku.swccgo.game.SwccgCardBlueprintLibrary;
import com.gempukku.swccgo.communication.GameStateListener;
import com.gempukku.swccgo.game.save.GameSaveCodec;
import com.gempukku.swccgo.game.save.GameStateHash;
import com.gempukku.swccgo.game.save.QuietPoint;
import com.gempukku.swccgo.game.save.ClasspathSaveBuild;
import com.gempukku.swccgo.game.save.SaveRoot;
import com.gempukku.swccgo.game.seats.SeatPlan;
import com.gempukku.swccgo.game.seats.SeatsInPlay;
import com.gempukku.swccgo.game.seats.SidePayments;
import com.gempukku.swccgo.game.state.GameCommunicationChannel;
import com.gempukku.swccgo.logic.timing.GameResultListener;
import com.gempukku.swccgo.logic.timing.GameSnapshot;
import com.gempukku.swccgo.logic.decisions.AwaitingDecision;
import com.gempukku.swccgo.logic.decisions.AwaitingDecisionType;
import com.gempukku.swccgo.logic.decisions.DecisionResultInvalidException;
import com.gempukku.swccgo.logic.vo.SwccgDeck;
import com.gempukku.swccgo.game.formats.OccupancyRewriter;
import com.gempukku.swccgo.game.formats.SwccgoFormatLibrary;

import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.lang.reflect.Field;
import java.lang.reflect.Proxy;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Plays whole random games with random decks to find cards that crash, freeze or lose track of cards.
 * It proves nothing about rules; it finds what no player should ever see. tools/selfplay.sh runs it.
 *
 * Usage: RandomPlayFuzzer &lt;pool&gt; &lt;first seed&gt; &lt;games&gt; &lt;output folder&gt; [max minutes] [threads]
 * The pool is a file with one blueprint id per line, or "all": every card, half of each deck drawn from the text states of
 * textStates.txt, every third game with two decks of one side, and every third deck with an Objective and cards it names.
 * "short": the same with decks of 24 to 40 cards (20 to 30 for "seats"), players who like Force drains and battles, and now and then one who
 * concedes, so that nearly every game is played to its end.
 * "seats": like "short", for three to six players in teams or each alone, with random table rules.
 * A file with one deck per line plays those decks, Light against Dark in Anything Goes: a name, a tab, "Light" or "Dark" (or L, D), a tab and
 * the cards as in the deck catalogue ("1_168:2,7_297|13_54", those outside the deck last). As many seeds in a row as the side with more decks has
 * play every deck; the next seeds put them together differently. cards.tsv then has every card of the decks and in how many games it was
 * in a deck, drawn (in a hand or on table) and used (on table, or an action of it chosen). With -Dgemp.selfplay.wanted=<that file> the cards that
 * were never used come to the top of the Reserve Decks when the first turn begins.
 * A game depends only on the pool and its seed, so a failure is replayed by running its seed alone.
 * With -Dgemp.fuzz.companions=&lt;file of blueprint ids&gt; every deck starts with an Objective, together with the cards of
 * that file that the Objective's text names, so that it can really start.
 * With -Dgemp.selfplay.measure=true games are measured instead of checked (docs/large-games.md), with
 * -Dgemp.selfplay.deck=&lt;cards&gt;, -Dgemp.selfplay.mode=&lt;ffa4, 4v4, ...&gt; and -Dgemp.selfplay.answers=&lt;most answers&gt; as wanted.
 * Results: failures.tsv (one row per failed game), groups.txt (failures with the same cause together), &lt;seed&gt;.txt (decks,
 * the last events, the table and the stack of a failed game) and played.tsv (times each card was used).
 */
public final class RandomPlayFuzzer {
    private static final String DS = "alpha";
    private static final String LS = "bravo";
    private static final List<String> PLAYERS = List.of(DS, LS, "charlie", "delta", "echo", "foxtrot", "golf", "hotel");
    private static final List<SeatPlan.Mode> MODES = List.of(SeatPlan.Mode.FREE_FOR_ALL_3, SeatPlan.Mode.TWO_ON_TWO, SeatPlan.Mode.FREE_FOR_ALL_4,
            SeatPlan.Mode.THREE_ON_THREE, SeatPlan.Mode.FREE_FOR_ALL_5, SeatPlan.Mode.THREE_TEAMS_OF_TWO, SeatPlan.Mode.FREE_FOR_ALL_6);
    private static final int MAX_DECISIONS = 3500;
    /** In a short game somebody concedes about once in so many decisions. */
    private static final int CONCEDE_EVERY = 4000;
    private static final int STUCK_REPEATS = 400;
    /** A game is saved and loaded about every so many decisions. */
    private static final int SAVE_EVERY = 300;
    /** Decisions in one turn after which players pass whenever they may, as two free repeatable moves can go on for ever and the game would not reach its end. */
    private static final int PASS_AFTER = 60;
    /** Decisions in one turn after which the game counts as stuck: it does not go on although the players pass. */
    private static final int MAX_DECISIONS_PER_TURN = 1200;

    private final SwccgCardBlueprintLibrary library = new SwccgCardBlueprintLibrary();
    private final SwccgoFormatLibrary formats = new SwccgoFormatLibrary(library);
    private GameSaveCodec codec;
    private final Map<Side, List<String>> locations = new HashMap<>();
    private final Map<Side, List<String>> objectives = new HashMap<>();
    private final Map<Side, List<String>> shields = new HashMap<>();
    private final Map<Side, List<String>> others = new HashMap<>();
    /** Cards an Objective may name, by title without its system ("Citadel Tower" for "Scarif: Citadel Tower"). */
    private final Map<Side, Map<String, List<String>>> companions = new HashMap<>();
    /** The text states of each group, half of the picks of the pool "all"; empty for a pool file. */
    private final Map<String, List<String>> textStates = new HashMap<>();
    private boolean everyCard;
    /** The decks of a list of decks, by side; empty for all other pools. */
    private final Map<Side, List<ListedDeck>> listedDecks = new HashMap<>();
    private final Collection<String> wanted = wanted(System.getProperty("gemp.selfplay.wanted"));
    /** For a list of decks: in how many games each card was in a deck, drawn and used. */
    private final Map<String, int[]> cardUse = new TreeMap<>();
    private boolean shortGames, seats;
    /** With -Dgemp.selfplay.measure=true games are measured (GameMeter, docs/large-games.md) and not checked. */
    private final boolean measure = Boolean.getBoolean("gemp.selfplay.measure");
    /** -Dgemp.selfplay.deck: cards in each deck. */
    private final int deckSize = Integer.getInteger("gemp.selfplay.deck", 0);
    /** -Dgemp.selfplay.mode: how many players and teams, as in the hall ("ffa7", "4v4"). */
    private final SeatPlan.Mode mode = SeatPlan.Mode.of(System.getProperty("gemp.selfplay.mode", ""));
    /** How often games ended in which way. */
    private final Map<String, Integer> endings = new ConcurrentHashMap<>();
    /** The longest a single answer may take before the game counts as hanging. */
    private static final long HANG_MILLIS = 240_000L;
    private volatile long answeredAt = Long.MAX_VALUE;
    private int maxDecisions = MAX_DECISIONS;
    /** For tests: what to do with a game before it starts, and each question with the places of all cards at that moment. */
    java.util.function.Consumer<DefaultSwccgGame> beforeStart = game -> { };
    List<String> course;
    private Path detailFolder;
    /** With -Dgemp.fuzz.noop=true, top-level actions after which nothing changed are listed in noop.tsv. */
    private PrintWriter noop;
    private final Map<String, Integer> played = new ConcurrentHashMap<>();
    private final AtomicInteger unfinished = new AtomicInteger();
    private final AtomicInteger undone = new AtomicInteger();
    private final AtomicInteger saved = new AtomicInteger();

    /** The cards of a cards.tsv that were never used. */
    private static Collection<String> wanted(String file) {
        if (file == null)
            return List.of();
        try (java.util.stream.Stream<String> lines = Files.lines(Path.of(file))) {
            return lines.map(line -> line.split("\t")).filter(columns -> columns[columns.length - 1].equals("0")).map(columns -> columns[0]).collect(java.util.stream.Collectors.toSet());
        } catch (java.io.IOException exp) {
            throw new java.io.UncheckedIOException(exp);
        }
    }

    private void wantedToTheTop(DefaultSwccgGame game) {
        for (String player : game.getGameState().getSeatedPlayers())
            for (PhysicalCard card : List.copyOf(game.getGameState().getReserveDeck(player)))
                if (wanted.contains(plainId(card))) {
                    game.getGameState().removeCardsFromZone(Collections.singleton(card));
                    game.getGameState().addCardToTopOfZone(card, Zone.RESERVE_DECK, player);
                }
    }

    private record ListedDeck(String name, List<String> cards, List<String> outside) {
    }

    public static void main(String[] args) throws Exception {
        RandomPlayFuzzer fuzzer = List.of("all", "short", "seats").contains(args[0]) ? everyCard(args[0]) : ofFile(Files.readAllLines(Path.of(args[0])));
        long first = Long.parseLong(args[1]);
        int games = Integer.parseInt(args[2]);
        Path out = Path.of(args[3]);
        long deadline = System.currentTimeMillis() + 60_000L * (args.length > 4 ? Integer.parseInt(args[4]) : 60);
        Files.createDirectories(out);
        fuzzer.detailFolder = out;
        if (Boolean.getBoolean("gemp.fuzz.noop"))
            fuzzer.noop = new PrintWriter(Files.newBufferedWriter(out.resolve("noop.tsv")), true);
        int threads = args.length > 5 ? Integer.parseInt(args[5]) : 1;
        AtomicLong next = new AtomicLong(first);
        AtomicInteger done = new AtomicInteger(), failed = new AtomicInteger();
        Map<String, List<Long>> groups = new ConcurrentHashMap<>();
        try (PrintWriter failures = new PrintWriter(Files.newBufferedWriter(out.resolve("failures.tsv")), true)) {
            List<Thread> workers = new ArrayList<>();
            for (int i = 0; i < threads; i++) {
                Thread worker = new Thread(() -> {
                    long seed;
                    while ((seed = next.getAndIncrement()) < first + games && System.currentTimeMillis() < deadline) {
                        String failure = fuzzer.play(seed);
                        if (done.incrementAndGet() % 25 == 0)
                            fuzzer.saveCardUse(out);
                        fuzzer.answeredAt = Long.MAX_VALUE;
                        if (failure != null) {
                            failed.incrementAndGet();
                            groups.computeIfAbsent(cause(failure), cause -> Collections.synchronizedList(new ArrayList<>())).add(seed);
                            synchronized (failures) {
                                failures.println(seed + "\t" + failure);
                            }
                        }
                    }
                });
                worker.start();
                workers.add(worker);
            }
            if (threads == 1)
                fuzzer.watch(workers.get(0), next, failures);
            for (Thread worker : workers)
                worker.join();
        }
        List<String> causes = new ArrayList<>();
        new TreeMap<>(groups).forEach((cause, seeds) -> causes.add(seeds.size() + " games, seeds " + seeds + "\n    " + cause));
        Files.write(out.resolve("groups.txt"), causes);
        fuzzer.writePlayed(out);
        fuzzer.writeCardUse(out);
        System.out.println("END seeds from " + first + ": " + done + " games, " + failed + " failed, " + fuzzer.unfinished + " cut off after " + fuzzer.maxDecisions + " decisions, "
                + fuzzer.undone + " undone, " + fuzzer.saved + " saved and loaded, " + fuzzer.played.size() + " cards used, next seed " + (first + done.get())
                + (fuzzer.endings.isEmpty() ? "" : "\nEndings: " + new TreeMap<>(fuzzer.endings)));
        System.exit(failed.get() == 0 ? 0 : 1);
    }

    /** A game that hangs cannot be stopped: its stack is written and the program ends with status 3. */
    private void watch(Thread worker, AtomicLong next, PrintWriter failures) {
        Thread watcher = new Thread(() -> {
            while (worker.isAlive()) {
                if (System.currentTimeMillis() - HANG_MILLIS > answeredAt) {
                    StringBuilder stack = new StringBuilder();
                    for (StackTraceElement frame : worker.getStackTrace())
                        stack.append(frame).append(" < ");
                    failures.println(next.get() - 1 + "\tHANG\t" + stack);
                    Runtime.getRuntime().halt(3);
                }
                try {
                    Thread.sleep(5000);
                } catch (InterruptedException exp) {
                    return;
                }
            }
        });
        watcher.setDaemon(true);
        watcher.start();
    }

    /** What failures have in common: the kind, the place in the code and the message without numbers. */
    private static String cause(String failure) {
        String[] columns = failure.split("\t", -1);
        return (columns[0] + " " + columns[1] + " " + columns[2] + (columns[1].isEmpty() ? columns[3] : "")).replaceAll("<[^>]*>", "").replaceAll("\\b\\d+\\b", "#");
    }

    /** A list of cards, or a list of decks if its lines have tabs. */
    static RandomPlayFuzzer ofFile(List<String> lines) {
        if (lines.stream().noneMatch(line -> line.contains("\t")))
            return new RandomPlayFuzzer(lines);
        RandomPlayFuzzer fuzzer = new RandomPlayFuzzer(List.of());
        java.util.Set<String> unknown = new java.util.TreeSet<>();
        for (String line : lines) {
            if (line.isBlank() || line.startsWith("#"))
                continue;
            String[] columns = line.split("\t");
            if (columns.length != 3 || !columns[1].matches("(?i)L|D|Light|Dark"))
                throw new IllegalArgumentException("Not a deck (name, tab, Light or Dark, tab, cards): " + line);
            String[] parts = columns[2].split("\\|", -1);
            fuzzer.listedDecks.computeIfAbsent(columns[1].toUpperCase().startsWith("L") ? Side.LIGHT : Side.DARK, side -> new ArrayList<>())
                    .add(new ListedDeck(columns[0], fuzzer.listed(parts[0], unknown), parts.length > 1 ? fuzzer.listed(parts[1], unknown) : List.of()));
        }
        unknown.forEach(id -> System.out.println("UNLOADABLE " + id));
        // checked and played like short games: to the end, with battles and Force drains; but nobody concedes, so that more cards are drawn
        fuzzer.shortGames = true;
        return fuzzer;
    }

    private List<String> listed(String text, Collection<String> unknown) {
        List<String> cards = new ArrayList<>();
        for (String entry : text.split(",")) {
            if (entry.isBlank())
                continue;
            String[] idAndCount = entry.trim().split(":");
            SwccgCardBlueprint blueprint = null;
            try {
                blueprint = library.getSwccgoCardBlueprint(idAndCount[0]);
            } catch (RuntimeException exp) {
                // the same as an unknown card
            }
            // a card that has another number now, as when the decks of the wiki are opened
            String id = blueprint == null ? OccupancyRewriter.currentIdOf(idAndCount[0]) : idAndCount[0];
            if (id == null)
                unknown.add(idAndCount[0]);
            else
                cards.addAll(Collections.nCopies(idAndCount.length > 1 ? Integer.parseInt(idAndCount[1]) : 1, id));
        }
        return cards;
    }

    private SwccgDeck listedDeck(Side side, String player, long seed) {
        int most = listedDecks.values().stream().mapToInt(List::size).max().getAsInt();
        // a list with decks of one side only is played against itself
        List<ListedDeck> decks = listedDecks.getOrDefault(side, listedDecks.values().iterator().next());
        long shift = side == Side.LIGHT ? 37 * Math.floorDiv(seed, (long) most) : 0;
        ListedDeck listed = decks.get((int) Math.floorMod(seed + shift, (long) decks.size()));
        SwccgDeck deck = new SwccgDeck(listed.name());
        listed.cards().forEach(deck::addCard);
        listed.outside().forEach(deck::addCardOutsideDeck);
        return deck;
    }

    /** Notes which cards are in a hand or on table. */
    private void see(DefaultSwccgGame game, Map<PhysicalCard, String> deckOf, Collection<String> drawn, Collection<String> used) {
        for (PhysicalCard card : deckOf.keySet()) {
            Zone zone = card.getZone();
            if (zone == null)
                continue;
            if (zone.isInPlay())
                used.add(plainId(card));
            if (zone == Zone.HAND || zone == Zone.VOID || zone.isInPlay())
                drawn.add(plainId(card));
        }
    }

    private String plainId(PhysicalCard card) {
        return library.stripBlueprintModifiers(card.getBlueprintId(true));
    }

    private synchronized void addCardUse(Map<PhysicalCard, String> deckOf, Collection<String> drawn, Collection<String> used) {
        java.util.Set<String> all = new java.util.HashSet<>();
        deckOf.keySet().forEach(card -> all.add(plainId(card)));
        for (String id : all) {
            int[] counts = cardUse.computeIfAbsent(id, key -> new int[3]);
            counts[0]++;
            if (drawn.contains(id) || used.contains(id))
                counts[1]++;
            if (used.contains(id))
                counts[2]++;
        }
    }

    /** Now and then during a run, so that a run that hangs or is stopped has shown something. */
    private void saveCardUse(Path out) {
        try {
            writeCardUse(out);
        } catch (java.io.IOException exp) {
            throw new java.io.UncheckedIOException(exp);
        }
    }

    private synchronized void writeCardUse(Path out) throws java.io.IOException {
        if (listedDecks.isEmpty())
            return;
        List<String> lines = new ArrayList<>(List.of("card\ttitle\tgames\tdrawn\tused"));
        cardUse.forEach((id, counts) -> lines.add(id + "\t" + library.getSwccgoCardBlueprint(id).getTitle() + "\t" + counts[0] + "\t" + counts[1] + "\t" + counts[2]));
        Files.write(out.resolve("cards.tsv"), lines);
        System.out.println("Cards of the decks so far: " + cardUse.size() + ", never drawn " + cardUse.values().stream().filter(counts -> counts[1] == 0).count()
                + ", never used " + cardUse.values().stream().filter(counts -> counts[2] == 0).count());
    }

    /** In how many games a card was in a deck, drawn and used. */
    Map<String, int[]> getCardUse() {
        return cardUse;
    }

    /** Every card of the card database and of the text states. */
    static RandomPlayFuzzer everyCard() throws java.io.IOException {
        List<String> states = new ArrayList<>(), cards = new ArrayList<>();
        for (String line : resource("textStates.txt").split("\n"))
            if (!line.startsWith("#") && !line.isBlank())
                states.add(line.trim());
        java.util.regex.Matcher ids = java.util.regex.Pattern.compile("\"cardId\"\\s*:\\s*\"([^\"]+)\"").matcher(resource("card_blueprint_database.json"));
        while (ids.find())
            if (!states.contains(ids.group(1)))
                cards.add(ids.group(1));
        RandomPlayFuzzer fuzzer = new RandomPlayFuzzer(cards);
        fuzzer.everyCard = true;
        for (String id : states) {
            SwccgCardBlueprint blueprint = fuzzer.library.getSwccgoCardBlueprint(id);
            fuzzer.textStates.computeIfAbsent(group(blueprint) + blueprint.getSide(), key -> new ArrayList<>()).add(id);
        }
        fuzzer.addCompanions(cards);
        return fuzzer;
    }

    /** @param kind "all", "short" or "seats" */
    static RandomPlayFuzzer everyCard(String kind) throws java.io.IOException {
        RandomPlayFuzzer fuzzer = everyCard();
        fuzzer.seats = kind.equals("seats");
        fuzzer.seats |= fuzzer.mode != null && fuzzer.mode.getSeats() > 2;
        fuzzer.maxDecisions = Integer.getInteger("gemp.selfplay.answers", MAX_DECISIONS);
        fuzzer.shortGames = fuzzer.seats || kind.equals("short");
        if (fuzzer.seats && System.getProperty("gemp.selfplay.answers") == null)
            fuzzer.maxDecisions = 2 * MAX_DECISIONS;
        return fuzzer;
    }

    private static String resource(String name) throws java.io.IOException {
        try (java.io.InputStream in = SwccgCardBlueprint.class.getClassLoader().getResourceAsStream(name)) {
            return new String(in.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8);
        }
    }

    private static String group(SwccgCardBlueprint blueprint) {
        return blueprint.getCardCategory() == CardCategory.LOCATION ? "location" : blueprint.getCardCategory() == CardCategory.OBJECTIVE ? "objective"
                : blueprint.getCardCategory() == CardCategory.DEFENSIVE_SHIELD ? "shield" : "other";
    }

    /** For tests: the library whose cards this plays with. */
    SwccgCardBlueprintLibrary getLibrary() {
        return library;
    }

    Map<String, Integer> getEndings() {
        return endings;
    }

    int getUndone() {
        return undone.get();
    }

    int getSaved() {
        return saved.get();
    }

    /** For tests: games are cut off after so many decisions. */
    void setMaxDecisions(int maxDecisions) {
        this.maxDecisions = maxDecisions;
    }

    /** For tests: where the details of failed games go. */
    void setDetailFolder(Path folder) {
        detailFolder = folder;
    }

    Map<String, Integer> getPlayed() {
        return played;
    }

    RandomPlayFuzzer(List<String> pool) {
        for (Side side : new Side[]{Side.DARK, Side.LIGHT}) {
            locations.put(side, new ArrayList<>());
            objectives.put(side, new ArrayList<>());
            shields.put(side, new ArrayList<>());
            others.put(side, new ArrayList<>());
        }
        for (String id : pool) {
            SwccgCardBlueprint blueprint;
            try {
                blueprint = library.getSwccgoCardBlueprint(id);
            } catch (RuntimeException exp) {
                System.out.println("UNLOADABLE " + id + " " + exp);
                continue;
            }
            if (blueprint == null || blueprint.getSide() == null) {
                System.out.println("UNLOADABLE " + id);
                continue;
            }
            Map<Side, List<String>> group = blueprint.getCardCategory() == CardCategory.LOCATION ? locations
                    : blueprint.getCardCategory() == CardCategory.OBJECTIVE ? objectives
                    : blueprint.getCardCategory() == CardCategory.DEFENSIVE_SHIELD ? shields : others;
            group.get(blueprint.getSide()).add(id);
        }
        String companionFile = System.getProperty("gemp.fuzz.companions");
        if (companionFile != null) {
            try {
                addCompanions(Files.readAllLines(Path.of(companionFile)));
            } catch (java.io.IOException exp) {
                throw new java.io.UncheckedIOException(exp);
            }
        }
    }

    private void addCompanions(List<String> cards) {
        for (String id : cards) {
            SwccgCardBlueprint blueprint = library.getSwccgoCardBlueprint(id);
            if (blueprint == null || blueprint.getSide() == null || blueprint.getCardCategory() == CardCategory.OBJECTIVE)
                continue;
            String title = blueprint.getTitle();
            if (blueprint.getCardCategory() == CardCategory.LOCATION && title.contains(": "))
                title = title.substring(title.indexOf(": ") + 2);
            companions.computeIfAbsent(blueprint.getSide(), side -> new TreeMap<>())
                    .computeIfAbsent(title.replaceAll(" \\(.*", ""), name -> new ArrayList<>()).add(id);
        }
    }

    /** One card for each title the Objective's front names. */
    private List<String> named(Side side, String objective, Random random) {
        String text = library.getSwccgoCardBlueprint(objective).getGameText();
        List<String> cards = new ArrayList<>();
        if (text != null)
            companions.getOrDefault(side, Map.of()).forEach((title, ids) -> {
                if (title.length() > 3 && text.contains(title) && cards.size() < 25)
                    cards.addAll(ids.size() <= 3 ? ids : List.of(pick(ids, random), pick(ids, random)));
            });
        return cards;
    }

    private void writePlayed(Path out) throws Exception {
        List<String> lines = new ArrayList<>();
        new TreeMap<>(played).forEach((id, times) -> lines.add(id + "\t" + times));
        Files.write(out.resolve("played.tsv"), lines);
    }

    private SwccgDeck deck(Side side, String player, Random random) {
        SwccgDeck deck = new SwccgDeck(player);
        List<String> cards = new ArrayList<>();
        if (!objectives.get(side).isEmpty() && (!companions.isEmpty() && !everyCard || random.nextInt(3) == 0)) {
            String objective = pick("objective", side, random);
            cards.add(objective);
            cards.addAll(named(side, objective, random));
        }
        int size = deckSize > 0 ? deckSize : seats ? 20 + random.nextInt(11) : shortGames ? 24 + random.nextInt(17) : 60;
        for (int i = 0; i < (deckSize > 0 ? size / 7 : shortGames ? size / 4 : 14); i++)
            cards.add(pick("location", side, random));
        while (cards.size() < size)
            cards.add(pick("other", side, random));
        cards.forEach(deck::addCard);
        for (int i = 0; i < 10 && !shields.get(side).isEmpty(); i++)
            deck.addCardOutsideDeck(pick("shield", side, random));
        return deck;
    }

    private String pick(String group, Side side, Random random) {
        List<String> states = textStates.getOrDefault(group + side, List.of());
        if (!states.isEmpty() && random.nextBoolean())
            return pick(states, random);
        return pick((group.equals("location") ? locations : group.equals("objective") ? objectives : group.equals("shield") ? shields : others).get(side), random);
    }

    private static <T> T pick(List<T> list, Random random) {
        return list.get(random.nextInt(list.size()));
    }

    /** Plays one game; returns null, or a tab-separated description of how it failed. */
    String play(long seed) {
        Random random = new Random(seed);
        Map<String, SwccgDeck> decks = new HashMap<>();
        // every third game of the pool "all" has two decks of one side
        boolean sameSide = everyCard && Math.floorMod(seed, 3) == 0;
        Side first = sameSide && random.nextBoolean() ? Side.LIGHT : Side.DARK;
        SeatPlan plan = null;
        List<String> players = List.of(DS, LS);
        if (seats) {
            SeatPlan.Mode mode = this.mode != null ? this.mode : MODES.get((int) Math.floorMod(seed, (long) MODES.size()));
            players = PLAYERS.subList(0, mode.getSeats());
            List<Side> sides = new ArrayList<>();
            for (int seat = 0; seat < mode.getSeats(); seat++)
                sides.add(mode.getTeams() == 2 && !sameSide ? seat % 2 == 0 ? Side.DARK : Side.LIGHT : random.nextBoolean() ? Side.DARK : Side.LIGHT);
            plan = SeatPlan.of(mode, players, sides);
            for (int seat = 0; seat < mode.getSeats(); seat++)
                decks.put(players.get(seat), deck(sides.get(seat), players.get(seat), random));
        } else if (!listedDecks.isEmpty()) {
            decks.put(DS, listedDeck(Side.DARK, DS, seed));
            decks.put(LS, listedDeck(Side.LIGHT, LS, seed));
        } else {
            decks.put(DS, deck(first, DS, random));
            decks.put(LS, deck(sameSide ? first : Side.LIGHT, LS, random));
        }
        Map<String, Integer> clocks = new HashMap<>();
        players.forEach(player -> clocks.put(player, 0));
        DefaultUserFeedback feedback = new DefaultUserFeedback();
        String lastAction = "";
        String step = "setup";
        ArrayDeque<String> recent = new ArrayDeque<>();
        int decisions = 0;
        NoopCheck noopCheck = null;
        List<String> messages = new ArrayList<>();
        DefaultSwccgGame game = null;
        GameMeter meter = null;
        double memoryBefore = measure ? GameMeter.usedMb() : 0;
        Map<PhysicalCard, String> deckOf = Map.of();
        Collection<String> drawn = new java.util.HashSet<>(), used = new java.util.HashSet<>();
        try {
            if (measure)
                meter = new GameMeter(detailFolder, seed);
            game = new DefaultSwccgGame(formats.getFormat(listedDecks.isEmpty() ? "open" : "anything_goes"), plan, decks, feedback, library, clocks, false);
            feedback.setGame(game);
            if (seats)
                tableRules(game.getGameState().getSeatsInPlay(), random);
            Ending ending = new Ending();
            game.addGameResultListener(ending);
            if (detailFolder != null)
                game.addGameStateListener(DS, (GameStateListener) Proxy.newProxyInstance(getClass().getClassLoader(),
                        new Class<?>[]{GameStateListener.class}, (proxy, method, arguments) -> {
                            if (method.getName().equals("sendMessage") && arguments != null) {
                                String message = String.valueOf(arguments[0]).replaceAll("<[^>]*>", "");
                                remember(recent, "    " + message);
                                messages.add(message);
                            }
                            return method.getName().equals("equals") ? proxy == arguments[0]
                                    : method.getName().equals("hashCode") ? 0
                                    : method.getReturnType() == boolean.class ? false : null;
                        }));
            game.getGameState().setRandomSeed(seed);
            // what the game page of each player is sent
            List<GameCommunicationChannel> pages = new ArrayList<>();
            for (String player : meter != null ? List.<String>of() : players) {
                pages.add(new GameCommunicationChannel(player, 0));
                game.addGameStateListener(player, pages.get(pages.size() - 1));
            }
            CardInfoRecordingAccess inspector = new CardInfoRecordingAccess(game, players);
            answeredAt = System.currentTimeMillis();
            if (meter != null) {
                meter.listen(game, players, inspector);
                meter.start();
            }
            beforeStart.accept(game);
            game.startGame();
            if (meter != null)
                meter.stop(game, feedback, players, 0);
            deckOf = deckOf(game);
            Map<String, Integer> cardCounts = countByDeck(deckOf.values());
            String previous = "";
            int repeats = 0;
            boolean objectivesCounted = false;
            int turn = 0, turnStart = 0, savedAt = 0, lifeForceHalfway = 0;
            Undo undo = null;
            Random undoRandom = new Random(seed + 1), concedeRandom = new Random(seed + 2);
            while (!game.isFinished() && !game.isCancelled() && decisions < maxDecisions) {
                if (shortGames && listedDecks.isEmpty() && !measure && concedeRandom.nextInt(CONCEDE_EVERY) == 0) {
                    List<String> stillIn = seats ? new ArrayList<>(game.getGameState().getSeatsInPlay().getPlayersIn()) : players;
                    String gone = stillIn.get(concedeRandom.nextInt(stillIn.size()));
                    remember(recent, "CONCEDES: " + gone);
                    ending.conceded.add(gone);
                    // whoever conceded stays out after an undo, so the position is another one
                    if (undo != null)
                        undo.position = null;
                    game.playerLost(gone, GameEndReason.LOSS__CONCEDED);
                    if (!game.isFinished())
                        game.carryOutPendingActionsUntilDecisionNeeded();
                    decisions++;
                    continue;
                }
                String player = null;
                for (String candidate : players)
                    if (player == null && feedback.getAwaitingDecision(candidate) != null)
                        player = candidate;
                if (player == null)
                    return fail("NO_DECISION", "", lastAction, decisions, details(seed, recent, new IllegalStateException("No decision"), decks, game));
                AwaitingDecision decision = feedback.getAwaitingDecision(player);
                String key = player + decision.getText();
                if (course != null)
                    course.add(key + " " + decision.getDecisionParameters().keySet() + " " + GameStateHash.of(game));
                repeats = key.equals(previous) ? repeats + 1 : 0;
                previous = key;
                if (repeats > STUCK_REPEATS)
                    return fail("STUCK", decision.getText(), lastAction, decisions, details(seed, recent, new IllegalStateException("Stuck"), decks, game));
                step = String.valueOf(decision.getText());
                boolean topLevel = step.contains("action or Pass") || step.contains("action to play or Pass");
                if (topLevel && noopCheck != null) {
                    noopCheck.report(game, seed, messages);
                    noopCheck = null;
                }
                if (topLevel)
                    messages.clear();
                Map<Integer, String> before = noop != null && topLevel ? NoopCheck.state(game) : null;
                if (topLevel && !measure && (seats || shortGames)) {
                    String problem = checkSeats(game, feedback);
                    if (problem != null)
                        return fail("SEATS", problem, lastAction, decisions, details(seed, recent, new IllegalStateException(problem), decks, game));
                }
                if (topLevel && undo != null && undo.isDue(decisions)) {
                    Undo now = undo;
                    undo = null;
                    if (now.canGoBack(game)) {
                        remember(recent, "UNDO of " + (decisions - now.decisions) + " answers, back to: " + now.question);
                        feedback.participantDecided(player);
                        game.requestRestoreSnapshot(now.snapshot.getId());
                        game.carryOutPendingActionsUntilDecisionNeeded();
                        decisions++;
                        String difference = now.position == null ? null : difference(now.position, position(game, feedback, inspector));
                        undone.incrementAndGet();
                        if (difference != null)
                            return fail("UNDO", difference, lastAction, decisions, details(seed, recent, new IllegalStateException(difference), decks, game));
                        continue;
                    }
                }
                if (topLevel && decisions % SAVE_EVERY > SAVE_EVERY - 20 && decisions - savedAt > SAVE_EVERY / 2 && QuietPoint.isQuiet(game, feedback)) {
                    savedAt = decisions;
                    saved.incrementAndGet();
                    if (meter != null)
                        meter.saved(codec == null ? codec = new GameSaveCodec(library, formats, ClasspathSaveBuild.get()) : codec, game, feedback);
                }
                if (savedAt == decisions && decisions > 0 && !measure) {
                    if (codec == null)
                        codec = new GameSaveCodec(library, formats, ClasspathSaveBuild.get());
                    SaveRoot loaded = codec.read(codec.write(new SaveRoot(game, feedback, Map.of())));
                    String difference = difference(position(game, feedback, inspector),
                            position(loaded.game(), loaded.feedback(), new CardInfoRecordingAccess(loaded.game(), players)));
                    if (difference != null)
                        return fail("SAVE", difference, lastAction, decisions, details(seed, recent, new IllegalStateException(difference), decks, game));
                }
                GameSnapshot lastStep = lastStep(game);
                // Whoever conceded while this question was open is taken off the table as soon as it is answered. After an undo
                // that comes first, and then the question again: another position, so it is not compared.
                boolean leaving = seats && !game.getGameState().getSeatsInPlay().getLeaving().isEmpty();
                Undo planned = topLevel && !measure && undo == null && undoRandom.nextInt(40) == 0
                        ? new Undo(decisions, step, leaving ? null : position(game, feedback, inspector), 1 + undoRandom.nextInt(30)) : null;
                boolean accepted = false;
                if (meter != null)
                    meter.start();
                for (int attempt = 0; attempt < 30 && !accepted; attempt++) {
                    Choice choice = attempt < 29 ? choose(decision, random, attempt == 0 && decisions - turnStart > PASS_AFTER, shortGames, listedDecks.isEmpty() ? null : used) : new Choice("", "");
                    feedback.participantDecided(player);
                    try {
                        decision.decisionMade(choice.answer);
                        accepted = true;
                        PhysicalCard source = choice.cardId.matches("\\d+") ? game.getGameState().findCardById(Integer.parseInt(choice.cardId)) : null;
                        if (source != null)
                            used.add(plainId(source));
                        remember(recent, player + ": " + (source == null ? "" : "(" + source.getBlueprintId(true) + ") ") + decision.getText() + " -> " + (choice.description.isEmpty() ? choice.answer : choice.description));
                        if (noop != null && !choice.description.isEmpty()) {
                            if (topLevel)
                                noopCheck = new NoopCheck(before, choice, source, player);
                            else if (noopCheck != null)
                                noopCheck.others++;
                        }
                        if (noopCheck != null && !topLevel) {
                            noopCheck.steps++;
                            if (!step.contains("ptional responses"))
                                messages.add("[" + step.replaceAll("<[^>]*>", "") + " -> " + (choice.description.isEmpty() ? choice.answer : choice.description) + "]");
                            // a target choice left empty takes the action back
                            noopCheck.cancelled |= choice.answer.isEmpty() && (decision.getDecisionType() == AwaitingDecisionType.CARD_SELECTION
                                    || decision.getDecisionType() == AwaitingDecisionType.ARBITRARY_CARDS && messages.size() == 1);
                        }
                        if (!choice.description.isEmpty()) {
                            lastAction = choice.description;
                            count(game, choice.cardId);
                        }
                    } catch (DecisionResultInvalidException exp) {
                        feedback.sendAwaitingDecision(player, decision);
                    }
                }
                if (!accepted)
                    return fail("NO_VALID_ANSWER", decision.getDecisionType() + " " + decision.getText(), lastAction, decisions, details(seed, recent, new IllegalStateException("No valid answer"), decks, game));
                // the step is taken when an action is chosen, so it is the position before the answer
                if (planned != null && lastStep(game) != lastStep && !lastStep(game).getDescription().startsWith("Start of ")) {
                    planned.snapshot = lastStep(game);
                    undo = planned;
                }
                game.carryOutPendingActionsUntilDecisionNeeded();
                decisions++;
                if (meter != null)
                    meter.stop(game, feedback, players, decisions);
                pages.forEach(GameCommunicationChannel::consumeGameEvents);
                if (!listedDecks.isEmpty())
                    see(game, deckOf, drawn, used);
                answeredAt = System.currentTimeMillis();
                int turnNow = 0;
                for (String seated : players)
                    turnNow += game.getGameState().getPlayersLatestTurnNumber(seated);
                if (decisions >= maxDecisions / 2 && lifeForceHalfway == 0)
                    lifeForceHalfway = lifeForce(game, players);
                if (turnNow != turn) {
                    turn = turnNow;
                    turnStart = decisions;
                }
                if (decisions - turnStart > MAX_DECISIONS_PER_TURN) {
                    details(seed, recent, new IllegalStateException("No end of turn"), decks, game);
                    return fail("NO_PROGRESS", decision.getText(), lastAction, decisions, null);
                }
                if (!objectivesCounted && turnNow > 0) {
                    objectivesCounted = true;
                    if (!wanted.isEmpty())
                        wantedToTheTop(game);
                    for (String player2 : players) {
                        PhysicalCard objective = game.getGameState().getObjectivePlayed(player2);
                        if (objective != null)
                            played.merge(objective.getBlueprintId(true), 1, Integer::sum);
                    }
                }
                if (decisions % 20 == 0 && !measure) {
                    String problem = checkCards(game, deckOf, cardCounts);
                    // slow with many players
                    if (problem == null && (!seats || decisions % 100 == 0))
                        problem = checkCardInfo(game, inspector);
                    if (problem != null)
                        return fail("CARDS", problem, lastAction, decisions, details(seed, recent, new IllegalStateException(problem), decks, game));
                }
            }
            if (meter != null) {
                Path rows = detailFolder.resolve("measured.tsv");
                if (!Files.exists(rows))
                    Files.writeString(rows, GameMeter.HEADER + "\n");
                Files.writeString(rows, meter.row(seed, game, players, decks.get(players.get(0)).getCards().size(), memoryBefore) + "\n", java.nio.file.StandardOpenOption.APPEND);
            }
            if (game.isFinished() || game.isCancelled()) {
                String problem = ending.check(game);
                if (problem == null)
                    problem = checkCards(game, deckOf, cardCounts);
                if (problem != null)
                    return fail("ENDING", problem, lastAction, decisions, details(seed, recent, new IllegalStateException(problem), decks, game));
                endings.merge(ending.reason, 1, Integer::sum);
            } else {
                unfinished.incrementAndGet();
                // a long game loses Life Force all the time, one that goes round in circles does not
                System.out.println("CUT OFF seed " + seed + " in turn " + turn + ", Life Force of all players " + lifeForceHalfway + " halfway, " + lifeForce(game, players) + " at the end");
            }
            return null;
        } catch (Throwable exp) {
            details(seed, recent, exp, decks, game);
            return fail(exp.getClass().getSimpleName(), step, lastAction, decisions, exp);
        } finally {
            if (!listedDecks.isEmpty())
                addCardUse(deckOf, drawn, used);
        }
    }

    private static int lifeForce(DefaultSwccgGame game, List<String> players) {
        return players.stream().mapToInt(player -> game.getGameState().getPlayerLifeForce(player)).sum();
    }

    /** Writes what led up to a failure: the decks, the last events, the table and the whole stack. Returns null. */
    private Throwable details(long seed, Iterable<String> recent, Throwable exp, Map<String, SwccgDeck> decks, DefaultSwccgGame game) {
        if (detailFolder == null)
            return null;
        try (PrintWriter writer = new PrintWriter(Files.newBufferedWriter(detailFolder.resolve(seed + ".txt")))) {
            exp.printStackTrace(writer);
            writer.println("\nLast events:");
            recent.forEach(writer::println);
            new TreeMap<>(decks).forEach((player, deck) -> writer.println("\nDeck of " + player + " (" + deck.getDeckName() + "): " + deck.getCards() + "\nOutside the deck: " + deck.getCardsOutsideDeck()));
            if (game == null)
                return null;
            var state = game.getGameState();
            writer.println("\nTurn of " + state.getCurrentPlayerId() + ", " + state.getCurrentPhase());
            for (String player : state.getSeatedPlayers())
                writer.println(player + ": hand " + ids(state.getHand(player)) + ", Reserve Deck " + state.getReserveDeck(player).size() + ", Force Pile " + state.getForcePile(player).size()
                        + ", Used Pile " + state.getUsedPile(player).size() + ", Lost Pile " + ids(state.getLostPile(player)));
            writer.println("On table:");
            for (PhysicalCard card : state.getAllPermanentCards())
                if (card.getZone() != null && (card.getZone().isInPlay() || card.getStackedOn() != null))
                    writer.println("  " + card.getCardId() + " " + card.getBlueprintId(true) + " of " + card.getOwner() + ", " + card.getZone()
                            + (card.getAtLocation() == null ? "" : " at " + card.getAtLocation().getCardId()) + (card.getAttachedTo() == null ? "" : " on " + card.getAttachedTo().getCardId())
                            + (card.getStackedOn() == null ? "" : " stacked on " + card.getStackedOn().getCardId()));
        } catch (java.io.IOException | RuntimeException ignored) {
            // the summary row is still written
        }
        return null;
    }

    private static List<String> ids(List<PhysicalCard> cards) {
        List<String> ids = new ArrayList<>();
        cards.forEach(card -> ids.add(card.getBlueprintId(true)));
        return ids;
    }

    private static void remember(ArrayDeque<String> recent, String line) {
        recent.add(line);
        if (recent.size() > 60)
            recent.remove();
    }

    private void count(DefaultSwccgGame game, String cardId) {
        try {
            PhysicalCard card = cardId.isEmpty() ? null : game.getGameState().findCardById(Integer.parseInt(cardId));
            if (card != null)
                played.merge(card.getBlueprintId(true), 1, Integer::sum);
        } catch (NumberFormatException exp) {
            // temp ids of cards shown from a pile
        }
    }

    /** Whose deck every card is from, before anything can change its owner. */
    static Map<PhysicalCard, String> deckOf(DefaultSwccgGame game) {
        Map<PhysicalCard, String> deckOf = new IdentityHashMap<>();
        for (PhysicalCard card : game.getGameState().getAllPermanentCards())
            deckOf.put(card, card.getOwner());
        return deckOf;
    }

    static Map<String, Integer> countByDeck(Collection<String> owners) {
        Map<String, Integer> counts = new TreeMap<>();
        owners.forEach(owner -> counts.merge(owner, 1, Integer::sum));
        return counts;
    }

    /**
     * No card may vanish or be in two places, and what a card says about its place must be true. Power, forfeit and deploy
     * cost of every card on table must be numbers.
     */
    static String checkCards(DefaultSwccgGame game, Map<PhysicalCard, String> deckOf, Map<String, Integer> expected) {
        var state = game.getGameState();
        List<PhysicalCard> permanent = state.getAllPermanentCards();
        List<String> owners = new ArrayList<>();
        Map<PhysicalCard, Boolean> known = new IdentityHashMap<>();
        for (PhysicalCard card : permanent) {
            if (known.put(card, true) != null)
                return name(card) + " is listed twice";
            if (deckOf.containsKey(card))
                owners.add(deckOf.get(card));
        }
        if (!countByDeck(owners).equals(expected))
            return "cards of each deck " + expected + " -> " + countByDeck(owners);

        for (String player : state.getSeatedPlayers())
            if (state.hasLifeForce(player) != state.getPlayerLifeForce(player) > 0)
                return player + " has " + state.getPlayerLifeForce(player) + " Life Force, but hasLifeForce says " + state.hasLifeForce(player);

        Map<PhysicalCard, String> seen = new IdentityHashMap<>();
        Map<String, List<PhysicalCard>> places = new TreeMap<>();
        for (String player : state.getSeatedPlayers()) {
            places.put("hand of " + player, state.getHand(player));
            places.put("Reserve Deck of " + player, state.getReserveDeck(player));
            places.put("Force Pile of " + player, state.getForcePile(player));
            places.put("Used Pile of " + player, state.getUsedPile(player));
            places.put("Lost Pile of " + player, state.getLostPile(player));
            places.put("Frozen Pile of " + player, state.getFrozenPile(player));
            places.put("out of play pile of " + player, state.getOutOfPlayPile(player));
            places.put("sabacc hand of " + player, state.getSabaccHand(player));
            places.put("destiny draws of " + player, state.getUnresolvedDestinyDraw(player));
            places.put("outside the deck of " + player, state.getOutsideOfDeck(player));
            places.put("void of " + player, state.getVoid(player));
        }
        places.put("play", state.getCardsInPlay());
        places.put("stacked cards", state.getAllStackedCards());
        for (Map.Entry<String, List<PhysicalCard>> place : places.entrySet())
            for (PhysicalCard card : place.getValue()) {
                String other = seen.put(card, place.getKey());
                if (other != null)
                    return name(card) + " is in " + other + " and " + place.getKey();
                if (card.getZone() == null)
                    return name(card) + " in " + place.getKey() + " has no zone";
                if (place.getKey().equals("play") != (card.getZone().isInPlay() || card.getZone() == Zone.CONVERTED_LOCATIONS))
                    return name(card) + " is in " + place.getKey() + " but its zone is " + card.getZone();
                if (place.getKey().equals("stacked cards") != (card.getZone() == Zone.STACKED || card.getZone() == Zone.STACKED_FACE_DOWN))
                    return name(card) + " is in " + place.getKey() + " but its zone is " + card.getZone();
            }

        for (PhysicalCard card : state.getCardsInPlay()) {
            if (card.getZone() == Zone.ATTACHED && card.getAttachedTo() == null)
                return name(card) + " is attached to nothing";
            if (card.getZone() == Zone.AT_LOCATION && (card.getAtLocation() == null || !card.getAtLocation().getZone().isInPlay()))
                return name(card) + " is at a location that is not on table";
            int depth = 0;
            for (PhysicalCard carrier = card.getAttachedTo(); carrier != null; carrier = carrier.getAttachedTo()) {
                // a character keeps its weapons and devices when it is relocated to Weather Vane, but not its captives
                if (!carrier.getZone().isInPlay() && (carrier.getZone() != Zone.STACKED || card.isCaptive()))
                    return name(card) + " is attached to " + name(carrier) + ", which is in " + carrier.getZone();
                if (++depth > 20)
                    return name(card) + " is attached to itself";
            }
            CardCategory category = card.getBlueprint().getCardCategory();
            if (category == CardCategory.CHARACTER || category == CardCategory.STARSHIP || category == CardCategory.VEHICLE) {
                var query = game.getModifiersQuerying();
                float power = query.getPower(state, card), forfeit = query.getForfeit(state, card), cost = query.getDeployCost(state, card);
                if (Float.isNaN(power) || Float.isNaN(forfeit) || Float.isNaN(cost) || power < 0 || forfeit < 0)
                    return name(card) + " has power " + power + ", forfeit " + forfeit + " and deploy cost " + cost;
            }
        }
        for (PhysicalCard card : state.getAllStackedCards())
            if (card.getStackedOn() == null)
                return name(card) + " is stacked on nothing";
        return null;
    }

    /** The options a host can set for a table with more than two seats. */
    private static void tableRules(SeatsInPlay table, Random random) {
        table.setTeamDrainsAgain(random.nextBoolean());
        table.setPaymentOrder(pick(List.of(SidePayments.Order.values()), random));
        table.setTrueOutOfPlay(random.nextBoolean());
        table.setInsertCardFromEachPlayer(random.nextBoolean());
        table.setSideCardForEachOpponent(random.nextBoolean());
        table.setEveryTurnCounted(random.nextBoolean());
        table.setForceEachOpponentsTurn(random.nextBoolean());
        table.setEverybodyElseLosesPodrace(random.nextBoolean());
        table.setUniqueCards(pick(List.of(SeatsInPlay.UniqueCards.values()), random));
        table.setPartnersMayJoinAttack(random.nextBoolean());
        table.setPresenceCountsAllies(random.nextBoolean());
    }

    /** Nobody plays on without Life Force, and nothing is left of a player who is out but their locations and Lost Pile. */
    private static String checkSeats(DefaultSwccgGame game, DefaultUserFeedback feedback) {
        var state = game.getGameState();
        SeatsInPlay table = state.getSeatsInPlay();
        for (String player : state.getSeatedPlayers()) {
            if (table == null || table.isIn(player)) {
                if (state.getPlayerLifeForce(player) <= 0 && game.getPodraceTable() == null && game.getSabaccTable() == null)
                    return player + " plays on without Life Force";
                continue;
            }
            if (feedback.getAwaitingDecision(player) != null)
                return player + " is out and is asked " + feedback.getAwaitingDecision(player).getText();
            if (table.isLeaving(player))
                continue;
            if (player.equals(state.getCurrentPlayerId()))
                return player + " is out and has the turn";
            if (!state.getHand(player).isEmpty() || state.getPlayerLifeForce(player) > 0)
                return player + " is out and has " + state.getHand(player).size() + " cards in hand and " + state.getPlayerLifeForce(player) + " Life Force";
            for (PhysicalCard card : state.getCardsInPlay())
                if (player.equals(card.getOwner()) && card.getBlueprint().getCardCategory() != CardCategory.LOCATION)
                    return player + " is out and " + name(card) + " is still on table, " + card.getZone();
        }
        return null;
    }

    /** What is told about the end of the game, and whether it fits the table. */
    private static final class Ending implements GameResultListener {
        private final Collection<String> conceded = new java.util.HashSet<>();
        private final List<List<String>> winners = new ArrayList<>();
        private String reason = "";
        private boolean cancelled;

        @Override
        public void gameFinished(String winner, String reason, Map<String, String> losers, String winnerSide, String loserSide) {
            winners.add(List.of(winner));
            this.reason = reason;
        }

        @Override
        public void gameFinishedForSeats(SeatPlan plan, List<String> winners, String reason, Map<String, String> losers) {
            this.winners.add(winners);
            this.reason = plan.getMode().getId() + " " + reason;
            if (losers.size() + winners.size() != plan.getSeats().size())
                this.reason = "winners " + winners + " and losers " + losers + " are not everybody";
        }

        @Override
        public void gameCancelled() {
            cancelled = true;
        }

        private String check(DefaultSwccgGame game) {
            if (cancelled || game.isCancelled())
                return "the game was canceled";
            if (winners.size() != 1)
                return "the end was told " + winners.size() + " times";
            if (!winners.get(0).equals(game.getWinners()) || !game.getWinners().contains(game.getWinner()))
                return "told " + winners + " but won by " + game.getWinners();
            if (reason.endsWith("not everybody"))
                return reason;
            var state = game.getGameState();
            SeatsInPlay table = state.getSeatsInPlay();
            for (String player : state.getSeatedPlayers()) {
                boolean won = game.getWinners().contains(player);
                if (table != null && !won && table.isIn(player))
                    return player + " is still in and has not won";
                if (table != null && won != game.getWinners().contains(table.getPlan().getSeats().stream()
                        .filter(seat -> seat.getTeam() == table.getPlan().getSeat(player).getTeam()).findFirst().get().getPlayerId()))
                    return "a part of a team won: " + game.getWinners();
                if (table == null && !won && reason.equals(GameEndReason.WIN__OPPONENT_FORCE_DEPLETED.getHumanReadable()) && state.getPlayerLifeForce(player) > 0)
                    return player + " lost for want of Life Force but has " + state.getPlayerLifeForce(player);
                if (table == null && won && conceded.contains(player))
                    return player + " conceded and won";
            }
            return null;
        }
    }

    /** A position that the game will be taken back to, and what it looked like. */
    private static final class Undo {
        private final int decisions;
        private final String question;
        private Map<String, String> position;
        private final int after;
        private GameSnapshot snapshot;

        private Undo(int decisions, String question, Map<String, String> position, int after) {
            this.decisions = decisions;
            this.question = question;
            this.position = position;
            this.after = after;
        }

        private boolean isDue(int now) {
            return now - decisions >= after;
        }

        private boolean canGoBack(DefaultSwccgGame game) {
            return game.getSnapshots().contains(snapshot);
        }
    }

    private static GameSnapshot lastStep(DefaultSwccgGame game) {
        List<GameSnapshot> steps = game.getSnapshots();
        return steps.isEmpty() ? null : steps.get(steps.size() - 1);
    }

    /** Where every card is, what its card info says, and what the players are asked and may do. */
    static Map<String, String> position(DefaultSwccgGame game, DefaultUserFeedback feedback, CardInfoRecordingAccess inspector) {
        Map<String, String> position = new TreeMap<>();
        position.put("places of the cards", GameStateHash.of(game));
        for (String player : game.getGameState().getSeatedPlayers()) {
            AwaitingDecision decision = feedback.getAwaitingDecision(player);
            position.put("question for " + player, decision == null ? "" : String.valueOf(decision.getText()));
            String[] actions = decision == null ? null : decision.getDecisionParameters().get("actionText");
            position.put("actions of " + player, actions == null ? "" : sorted(String.join("\n", actions), "\n"));
        }
        for (PhysicalCard card : List.copyOf(game.getGameState().getCardsInPlay()))
            position.put("card info of " + name(card) + " (" + card.getPermanentCardId() + ")", sorted(inspector.live(game.getGameState().getSeatedPlayers().get(0), card.getCardId()), "(?=<div)"));
        return position;
    }

    private static String sorted(String text, String separator) {
        String[] parts = text.split(separator);
        java.util.Arrays.sort(parts);
        return String.join("\n", parts);
    }

    static String difference(Map<String, String> before, Map<String, String> after) {
        for (Map.Entry<String, String> entry : before.entrySet())
            if (!entry.getValue().equals(after.get(entry.getKey())))
                return entry.getKey() + " was [" + entry.getValue() + "] and is [" + after.get(entry.getKey()) + "]";
        return before.size() == after.size() ? null : "more cards on table";
    }

    /** Each player looks at every card on table. That may not crash, and it may not lose a modifier for the rest of the game. */
    private static String checkCardInfo(DefaultSwccgGame game, CardInfoRecordingAccess inspector) throws ReflectiveOperationException {
        var state = game.getGameState();
        for (String player : state.getSeatedPlayers())
            for (List<PhysicalCard> cards : List.of(state.getCardsInPlay(), state.getAllStackedCards(), state.getHand(player)))
                for (PhysicalCard card : List.copyOf(cards)) {
                    String info = inspector.live(player, card.getCardId());
                    if (info.contains("NaN") || info.contains("null"))
                        return "card info of " + name(card) + ": " + info;
                }
        Field skipSet = ModifiersLogic.class.getDeclaredField("_skipSet");
        skipSet.setAccessible(true);
        Collection<?> lost = (Collection<?>) skipSet.get(game.getModifiersQuerying());
        return lost.isEmpty() ? null : "modifiers lost for the rest of the game: " + lost;
    }

    private static String name(PhysicalCard card) {
        return card.getBlueprintId(true) + " " + card.getTitle();
    }

    /**
     * Compares the game before a top-level action and at the next top-level decision. Paid Force (Force Pile to Used
     * Pile) and the card of the action itself do not count as a change. Findings need a look: an unsuccessful search of a
     * card pile, for example, is legal play.
     */
    private final class NoopCheck {
        private final Map<Integer, String> before;
        private final Choice choice;
        private final String blueprintId, player;
        private int others, steps;
        private boolean cancelled;

        NoopCheck(Map<Integer, String> before, Choice choice, PhysicalCard used, String player) {
            this.before = before;
            this.choice = choice;
            this.blueprintId = used == null ? "" : used.getBlueprintId(true);
            this.player = player;
        }

        static Map<Integer, String> state(DefaultSwccgGame game) {
            Map<Integer, String> state = new HashMap<>();
            for (PhysicalCard card : game.getGameState().getAllPermanentCards())
                state.put(card.getPermanentCardId(), GameUtils.getZoneFromZoneTop(card.getZone()) + "|" + card.getZoneOwner() + "|" + id(card.getAttachedTo())
                        + "|" + id(card.getStackedOn()) + "|" + id(card.getAtLocation()) + "|" + card.isFlipped() + card.isHit() + card.isCrossedOver()
                        + card.isInverted() + card.isCaptive() + card.isUndercover() + card.isSuspended() + card.isDamaged());
            int modifiers = 0;
            for (Field field : ModifiersLogic.class.getDeclaredFields())
                if (!java.lang.reflect.Modifier.isStatic(field.getModifiers()) && !field.getName().matches(".*(Counters|skipSet|Searches.*)"))
                    try {
                        field.setAccessible(true);
                        modifiers += size(field.get(game.getModifiersQuerying()));
                    } catch (ReflectiveOperationException exp) {
                        throw new IllegalStateException(exp);
                    }
            state.put(-1, modifiers + "|" + game.getGameState().getCurrentPhase() + "|" + game.getGameState().getCurrentPlayerId());
            return state;
        }

        private static Integer id(PhysicalCard card) {
            return card == null ? null : card.getPermanentCardId();
        }

        private static int size(Object value) {
            if (value instanceof Map<?, ?> map)
                return map.values().stream().mapToInt(entry -> 1 + size(entry)).sum();
            return value instanceof Collection<?> collection ? collection.size() : value instanceof Number number ? number.intValue() : 0;
        }

        void report(DefaultSwccgGame game, long seed, List<String> messages) {
            Map<Integer, String> after = state(game);
            PhysicalCard used = choice.cardId.matches("\\d+") ? game.getGameState().findCardById(Integer.parseInt(choice.cardId)) : null;
            int paid = 0;
            for (Map.Entry<Integer, String> entry : after.entrySet()) {
                String old = before.get(entry.getKey());
                if (entry.getValue().equals(old) || used != null && entry.getKey() == used.getPermanentCardId()
                        && entry.getValue().matches("(USED|LOST)_PILE.*"))
                    continue;
                if (old == null || !old.startsWith("FORCE_PILE") || !entry.getValue().startsWith("USED_PILE"))
                    return;
                paid++;
            }
            if (cancelled || choice.description.matches("(Move to (pilot|passenger|vehicle|starfighter|capital).*|Draw card into hand.*|Activate Force.*|Ship-dock.*)"))
                return;
            noop.println((blueprintId + "\t" + choice.description + "\t" + seed + "\t" + player + "\tpaid " + paid + "\tothers " + others + "\tsteps " + steps + "\t" + String.join(" / ", messages)).replaceAll("[\\r\\n]+", " "));
        }
    }

    private static final class Choice {
        final String answer, description, cardId;
        Choice(String answer, String description) { this(answer, description, ""); }
        Choice(String answer, String description, String cardId) {
            this.answer = answer;
            this.description = description;
            this.cardId = cardId;
        }
    }

    /** @param used if not null, cards that are not in it are preferred, so that a game shows more of its cards */
    private static Choice choose(AwaitingDecision decision, Random random, boolean pass, boolean eager, Collection<String> used) {
        Map<String, String[]> params = decision.getDecisionParameters();
        switch (decision.getDecisionType()) {
            case INTEGER: {
                int min = params.get("min") == null ? 0 : (int) Float.parseFloat(params.get("min")[0]);
                int max = params.get("max") == null ? min + 5 : (int) Float.parseFloat(params.get("max")[0]);
                int value = random.nextInt(4) != 0 ? max : min + random.nextInt(Math.max(1, max - min + 1));
                return new Choice(String.valueOf(value), "");
            }
            case MULTIPLE_CHOICE:
                return new Choice(String.valueOf(random.nextInt(params.get("results").length)), "");
            case ACTION_CHOICE:
            case CARD_ACTION_CHOICE: {
                String[] ids = params.get("actionId");
                boolean mayPass = decision.getDecisionType().name().equals("CARD_ACTION_CHOICE");
                if (ids == null || ids.length == 0 || mayPass && (pass || random.nextInt(12) == 0))
                    return new Choice("", "");
                int index = random.nextInt(ids.length);
                List<Integer> fights = new ArrayList<>();
                for (int i = 0; eager && params.get("actionText") != null && i < ids.length; i++)
                    if (String.valueOf(params.get("actionText")[i]).matches("(?i).*(force drain|initiate battle).*"))
                        fights.add(i);
                if (!fights.isEmpty() && random.nextBoolean())
                    index = pick(fights, random);
                List<Integer> fresh = new ArrayList<>();
                for (int i = 0; used != null && params.get("blueprintId") != null && i < ids.length; i++)
                    if (params.get("blueprintId")[i] != null && params.get("blueprintId")[i].contains("_") && !used.contains(params.get("blueprintId")[i].replaceAll("[*^]", "")))
                        fresh.add(i);
                if (!fresh.isEmpty() && random.nextBoolean())
                    index = pick(fresh, random);
                String card = params.get("cardId") == null ? "" : params.get("cardId")[index];
                String blueprint = params.get("blueprintId") == null ? "" : params.get("blueprintId")[index];
                String[] texts = params.get("actionText");
                if (texts != null && texts[index] == null)
                    throw new IllegalStateException("Action without a text offered by card " + card + " " + blueprint);
                String text = texts == null ? "" : texts[index].replaceAll("<[^>]*>", "");
                return new Choice(ids[index], text + " [" + card + " " + blueprint + "]", card);
            }
            case ARBITRARY_CARDS:
            case CARD_SELECTION: {
                List<String> ids = new ArrayList<>();
                String[] all = params.get("cardId"), selectable = params.get("selectable");
                for (int i = 0; all != null && i < all.length; i++)
                    if (selectable == null || i >= selectable.length || "true".equals(selectable[i]))
                        ids.add(all[i]);
                int min = Integer.parseInt(params.get("min")[0]);
                int max = Math.min(ids.size(), Integer.parseInt(params.get("max")[0]));
                int number = max <= min ? min : random.nextInt(4) == 0 ? min : Math.max(min, 1) + random.nextInt(max - Math.max(min, 1) + 1);
                Collections.shuffle(ids, random);
                return new Choice(String.join(",", ids.subList(0, Math.min(number, ids.size()))), "");
            }
            default:
                return new Choice("", "");
        }
    }

    private static String fail(String kind, String detail, String lastAction, int decisions, Throwable exp) {
        StringBuilder where = new StringBuilder();
        String message = "";
        if (exp != null) {
            Throwable root = exp;
            while (root.getCause() != null && root.getCause() != root)
                root = root.getCause();
            kind = root.getClass().getSimpleName();
            message = String.valueOf(root.getMessage());
            int frames = 0;
            String card = "";
            for (StackTraceElement frame : root.getStackTrace()) {
                if (!frame.getClassName().startsWith("com.gempukku"))
                    continue;
                String name = frame.getClassName().substring(frame.getClassName().lastIndexOf('.') + 1) + "." + frame.getMethodName() + ":" + frame.getLineNumber();
                if (frames++ < 5)
                    where.append(name).append(" < ");
                if (card.isEmpty() && name.matches("Card\\d+_\\d+.*"))
                    card = name;
            }
            where.insert(0, card + " | ");
        }
        return (kind + "\t" + where + "\t" + message + "\t" + detail + "\t" + lastAction + "\t" + decisions).replaceAll("[\\r\\n]+", " ");
    }
}
