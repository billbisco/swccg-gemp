package com.gempukku.swccgo.ai;

import com.gempukku.swccgo.common.CardCategory;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.logic.GameUtils;
import com.gempukku.swccgo.logic.modifiers.querying.ModifiersLogic;
import com.gempukku.swccgo.logic.timing.DefaultSwccgGame;
import com.gempukku.swccgo.logic.timing.DefaultUserFeedback;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgCardBlueprint;
import com.gempukku.swccgo.game.SwccgCardBlueprintLibrary;
import com.gempukku.swccgo.communication.GameStateListener;
import com.gempukku.swccgo.logic.decisions.AwaitingDecision;
import com.gempukku.swccgo.logic.decisions.AwaitingDecisionType;
import com.gempukku.swccgo.logic.decisions.DecisionResultInvalidException;
import com.gempukku.swccgo.logic.vo.SwccgDeck;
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
 * Plays random games with random decks to find cards that crash, freeze or lose track of cards.
 * It proves nothing about rules; it finds what no player should ever see.
 *
 * Usage: RandomPlayFuzzer &lt;pool file: one blueprint id per line&gt; &lt;first seed&gt; &lt;games&gt; &lt;output folder&gt; [max minutes] [threads]
 * A game depends only on the pool file and its seed (run with -Dgemp.shuffleSeed set), so a failure can be replayed
 * by running its seed alone. With -Dgemp.fuzz.companions=&lt;file of blueprint ids&gt; every deck starts with an Objective,
 * together with the cards of that file that the Objective's text names, so that it can really start. Results: failures.tsv (one row per failed game) and played.tsv (times each card was used).
 */
public final class RandomPlayFuzzer {
    private static final String DS = "darkPlayer";
    private static final String LS = "lightPlayer";
    private static final int MAX_DECISIONS = 3500;
    private static final int STUCK_REPEATS = 400;
    /** Decisions in one turn after which players pass whenever they may, as two free repeatable moves can go on for ever. */
    private static final int PASS_AFTER = 600;
    /** Decisions in one turn after which the game counts as stuck: it does not go on although the players pass. */
    private static final int MAX_DECISIONS_PER_TURN = 1200;

    private final SwccgCardBlueprintLibrary library = new SwccgCardBlueprintLibrary();
    private final SwccgoFormatLibrary formats = new SwccgoFormatLibrary(library);
    private final Map<Side, List<String>> locations = new HashMap<>();
    private final Map<Side, List<String>> objectives = new HashMap<>();
    private final Map<Side, List<String>> shields = new HashMap<>();
    private final Map<Side, List<String>> others = new HashMap<>();
    /** Cards an Objective may name, by title without its system ("Citadel Tower" for "Scarif: Citadel Tower"). */
    private final Map<Side, Map<String, List<String>>> companions = new HashMap<>();
    private Path detailFolder;
    /** With -Dgemp.fuzz.noop=true, top-level actions after which nothing changed are listed in noop.tsv. */
    private PrintWriter noop;
    private final Map<String, Integer> played = new ConcurrentHashMap<>();
    private final AtomicInteger unfinished = new AtomicInteger();

    public static void main(String[] args) throws Exception {
        RandomPlayFuzzer fuzzer = new RandomPlayFuzzer(Files.readAllLines(Path.of(args[0])));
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
        try (PrintWriter failures = new PrintWriter(Files.newBufferedWriter(out.resolve("failures.tsv")), true)) {
            List<Thread> workers = new ArrayList<>();
            for (int i = 0; i < threads; i++) {
                Thread worker = new Thread(() -> {
                    long seed;
                    while ((seed = next.getAndIncrement()) < first + games && System.currentTimeMillis() < deadline) {
                        String failure = fuzzer.play(seed);
                        done.incrementAndGet();
                        if (failure != null) {
                            failed.incrementAndGet();
                            synchronized (failures) {
                                failures.println(seed + "\t" + failure);
                            }
                        }
                    }
                });
                worker.start();
                workers.add(worker);
            }
            for (Thread worker : workers)
                worker.join();
        }
        fuzzer.writePlayed(out);
        System.out.println("END seeds from " + first + ": " + done + " games, " + failed + " failed, " + fuzzer.unfinished + " cut off after " + MAX_DECISIONS + " decisions, "
                + fuzzer.played.size() + " cards used, next seed " + (first + done.get()));
    }

    private RandomPlayFuzzer(List<String> pool) {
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
                for (String id : Files.readAllLines(Path.of(companionFile))) {
                    SwccgCardBlueprint blueprint = library.getSwccgoCardBlueprint(id);
                    if (blueprint == null || blueprint.getSide() == null || blueprint.getCardCategory() == CardCategory.OBJECTIVE)
                        continue;
                    String title = blueprint.getTitle();
                    if (blueprint.getCardCategory() == CardCategory.LOCATION && title.contains(": "))
                        title = title.substring(title.indexOf(": ") + 2);
                    companions.computeIfAbsent(blueprint.getSide(), side -> new TreeMap<>())
                            .computeIfAbsent(title.replaceAll(" \\(.*", ""), name -> new ArrayList<>()).add(id);
                }
            } catch (java.io.IOException exp) {
                throw new java.io.UncheckedIOException(exp);
            }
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
        if (!objectives.get(side).isEmpty() && (!companions.isEmpty() || random.nextInt(3) == 0)) {
            String objective = pick(objectives.get(side), random);
            cards.add(objective);
            cards.addAll(named(side, objective, random));
        }
        for (int i = 0; i < 14; i++)
            cards.add(pick(locations.get(side), random));
        while (cards.size() < 60)
            cards.add(pick(others.get(side), random));
        cards.forEach(deck::addCard);
        for (int i = 0; i < 10 && !shields.get(side).isEmpty(); i++)
            deck.addCardOutsideDeck(pick(shields.get(side), random));
        return deck;
    }

    private static <T> T pick(List<T> list, Random random) {
        return list.get(random.nextInt(list.size()));
    }

    /** Plays one game; returns null, or a tab-separated description of how it failed. */
    private String play(long seed) {
        Random random = new Random(seed);
        Map<String, SwccgDeck> decks = new HashMap<>();
        decks.put(DS, deck(Side.DARK, DS, random));
        decks.put(LS, deck(Side.LIGHT, LS, random));
        Map<String, Integer> clocks = new HashMap<>(Map.of(DS, 0, LS, 0));
        DefaultUserFeedback feedback = new DefaultUserFeedback();
        String lastAction = "";
        String step = "setup";
        ArrayDeque<String> recent = new ArrayDeque<>();
        int decisions = 0;
        NoopCheck noopCheck = null;
        List<String> messages = new ArrayList<>();
        try {
            DefaultSwccgGame game = new DefaultSwccgGame(formats.getFormat("open"), decks, feedback, library, clocks, false);
            feedback.setGame(game);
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
            game.startGame();
            int cardCount = game.getGameState().getAllPermanentCards().size();
            String previous = "";
            int repeats = 0;
            boolean objectivesCounted = false;
            int turn = 0, turnStart = 0;
            while (!game.isFinished() && !game.isCancelled() && decisions < MAX_DECISIONS) {
                String player = null;
                for (String candidate : new String[]{DS, LS})
                    if (player == null && feedback.getAwaitingDecision(candidate) != null)
                        player = candidate;
                if (player == null)
                    return fail("NO_DECISION", "", lastAction, decisions, null);
                AwaitingDecision decision = feedback.getAwaitingDecision(player);
                String key = player + decision.getText();
                repeats = key.equals(previous) ? repeats + 1 : 0;
                previous = key;
                if (repeats > STUCK_REPEATS)
                    return fail("STUCK", decision.getText(), lastAction, decisions, null);
                step = String.valueOf(decision.getText());
                boolean topLevel = step.contains("action or Pass") || step.contains("action to play or Pass");
                if (topLevel && noopCheck != null) {
                    noopCheck.report(game, seed, messages);
                    noopCheck = null;
                }
                if (topLevel)
                    messages.clear();
                Map<Integer, String> before = noop != null && topLevel ? NoopCheck.state(game) : null;
                boolean accepted = false;
                for (int attempt = 0; attempt < 30 && !accepted; attempt++) {
                    Choice choice = attempt < 29 ? choose(decision, random, attempt == 0 && decisions - turnStart > PASS_AFTER) : new Choice("", "");
                    feedback.participantDecided(player);
                    try {
                        decision.decisionMade(choice.answer);
                        accepted = true;
                        PhysicalCard used = choice.cardId.matches("\\d+") ? game.getGameState().findCardById(Integer.parseInt(choice.cardId)) : null;
                        remember(recent, player + ": " + (used == null ? "" : "(" + used.getBlueprintId(true) + ") ") + decision.getText() + " -> " + (choice.description.isEmpty() ? choice.answer : choice.description));
                        if (noop != null && !choice.description.isEmpty()) {
                            if (topLevel)
                                noopCheck = new NoopCheck(before, choice, used, player);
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
                    return fail("NO_VALID_ANSWER", decision.getDecisionType() + " " + decision.getText(), lastAction, decisions, null);
                game.carryOutPendingActionsUntilDecisionNeeded();
                decisions++;
                int turnNow = game.getGameState().getPlayersLatestTurnNumber(DS) + game.getGameState().getPlayersLatestTurnNumber(LS);
                if (turnNow != turn) {
                    turn = turnNow;
                    turnStart = decisions;
                }
                if (decisions - turnStart > MAX_DECISIONS_PER_TURN) {
                    details(seed, recent, new IllegalStateException("No end of turn"));
                    return fail("NO_PROGRESS", decision.getText(), lastAction, decisions, null);
                }
                if (!objectivesCounted && game.getGameState().getPlayersLatestTurnNumber(DS) > 0) {
                    objectivesCounted = true;
                    for (String player2 : new String[]{DS, LS}) {
                        PhysicalCard objective = game.getGameState().getObjectivePlayed(player2);
                        if (objective != null)
                            played.merge(objective.getBlueprintId(true), 1, Integer::sum);
                    }
                }
                if (decisions % 20 == 0) {
                    String problem = checkCards(game, cardCount);
                    if (problem != null)
                        return fail("CARDS", problem, lastAction, decisions, null);
                }
            }
            if (decisions >= MAX_DECISIONS)
                unfinished.incrementAndGet();
            return null;
        } catch (Throwable exp) {
            details(seed, recent, exp);
            return fail(exp.getClass().getSimpleName(), step, lastAction, decisions, exp);
        }
    }

    /** What led up to a failure: the last decisions and the whole stack. */
    private void details(long seed, Iterable<String> recent, Throwable exp) {
        if (detailFolder == null)
            return;
        try (PrintWriter writer = new PrintWriter(Files.newBufferedWriter(detailFolder.resolve(seed + ".txt")))) {
            recent.forEach(writer::println);
            writer.println();
            exp.printStackTrace(writer);
        } catch (java.io.IOException ignored) {
            // the summary row is still written
        }
    }

    private static void remember(ArrayDeque<String> recent, String line) {
        recent.add(line);
        if (recent.size() > 30)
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

    /** No card may vanish, be duplicated within a zone list, or be without a zone. */
    private static String checkCards(DefaultSwccgGame game, int expected) {
        int now = game.getGameState().getAllPermanentCards().size();
        if (now < expected)
            return "permanent cards " + expected + " -> " + now;
        for (String player : new String[]{DS, LS}) {
            Map<PhysicalCard, String> seen = new IdentityHashMap<>();
            Map<String, List<? extends PhysicalCard>> piles = Map.of(
                    "hand", game.getGameState().getHand(player),
                    "reserve", game.getGameState().getReserveDeck(player),
                    "force", game.getGameState().getForcePile(player),
                    "used", game.getGameState().getUsedPile(player),
                    "lost", game.getGameState().getLostPile(player));
            for (Map.Entry<String, List<? extends PhysicalCard>> pile : piles.entrySet())
                for (PhysicalCard card : pile.getValue()) {
                    String other = seen.put(card, pile.getKey());
                    if (other != null)
                        return card.getBlueprintId(true) + " is in " + other + " and " + pile.getKey();
                    if (card.getZone() == null)
                        return card.getBlueprintId(true) + " in " + pile.getKey() + " has no zone";
                }
        }
        return null;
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

    private static Choice choose(AwaitingDecision decision, Random random, boolean pass) {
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
