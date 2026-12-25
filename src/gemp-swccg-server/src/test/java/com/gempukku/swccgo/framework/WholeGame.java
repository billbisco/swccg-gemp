package com.gempukku.swccgo.framework;

import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgCardBlueprint;
import com.gempukku.swccgo.game.SwccgCardBlueprintLibrary;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.actions.AbstractAction;
import com.gempukku.swccgo.game.state.actions.DefaultActionsEnvironment;
import com.gempukku.swccgo.logic.effects.BattleEffect;
import com.gempukku.swccgo.logic.timing.ActionStack;
import com.gempukku.swccgo.logic.timing.DefaultSwccgGame;
import com.gempukku.swccgo.logic.timing.DefaultUserFeedback;
import com.gempukku.swccgo.logic.timing.Effect;
import com.gempukku.swccgo.logic.timing.processes.GameProcess;
import com.gempukku.swccgo.logic.timing.rules.Rule;
import com.gempukku.swccgo.logic.decisions.AwaitingDecision;
import com.gempukku.swccgo.communication.GameStateListener;

import java.lang.reflect.Array;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Deque;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.TreeMap;

/**
 * Everything a game holds in memory, written out so that two games can be compared: every field of the game state, the
 * modifiers, the actions that wait and the turn, and of every object they reach. A card is written once, under its
 * permanent number. If something still holds a card of a table that was undone, that is written as "stale".
 * <p>
 * Left out: the source of chance (an undo does not turn it back, see GameState.generateSnapshot), who listens, and what
 * is the same in every game (blueprints, the library).
 */
public final class WholeGame {
    private static final Set<Class<?>> OPAQUE = Set.of(Random.class, Class.class, Thread.class);

    /** Answers remembered to save time, the one game (some processes note it when they start), and who drew
     * the last destiny in which action (asked only while that action goes on). Also left out: the running number of a question, and where a rule was set up. */
    private static final Set<String> LEFT_OUT = Set.of("_queryCache", "_game", "_lastDestinyDrawPlayer", "_lastDestinyDrawRootAction");

    private final DefaultSwccgGame _game;
    private final Map<Object, String> _seen = new IdentityHashMap<>();
    private final Deque<Object[]> _waiting = new ArrayDeque<>();
    private final TreeMap<String, String> _lines = new TreeMap<>();

    /** The parts of a game there is one of each at a time. An undo replaces them. */
    private static final List<String> PARTS = List.of("_gameState", "_modifiersLogic", "_actionsEnvironment", "_turnProcedure");
    private final Map<Object, String> _parts = new IdentityHashMap<>();
    private final Set<Class<?>> _partTypes = new java.util.HashSet<>();

    private final ActionStack _waitingActions;

    private WholeGame(DefaultSwccgGame game) {
        _game = game;
        _waitingActions = (ActionStack) read(field(DefaultActionsEnvironment.class, "_actionStack"), game.getActionsEnvironment());
        for (String part : PARTS) {
            Object value = read(field(DefaultSwccgGame.class, part), game);
            _parts.put(value, part);
            _partTypes.add(value.getClass());
        }
    }

    public static TreeMap<String, String> of(SwccgGame game) {
        WholeGame whole = new WholeGame((DefaultSwccgGame) game);
        for (String part : PARTS)
            whole._waiting.add(new Object[]{part, read(field(DefaultSwccgGame.class, part), game)});
        whole.finish();
        return whole._lines;
    }

    /** The lines that differ, the first ones first; empty when the games are the same. */
    public static List<String> differences(TreeMap<String, String> expected, TreeMap<String, String> actual) {
        List<String> result = new ArrayList<>();
        Set<String> paths = new java.util.TreeSet<>(expected.keySet());
        paths.addAll(actual.keySet());
        for (String path : paths)
            if (!java.util.Objects.equals(expected.get(path), actual.get(path)))
                result.add(path + ": " + expected.get(path) + " -> " + actual.get(path));
        return result;
    }

    private void finish() {
        while (!_waiting.isEmpty()) {
            Object[] next = _waiting.poll();
            fields((String) next[0], next[1]);
        }
    }

    private void write(String path, Object value) {
        _lines.put(path, text(path, value));
    }

    /** The value in one line; what it holds is written later, under its own path. */
    private String text(String path, Object value) {
        if (value == null)
            return "null";
        Class<?> type = value.getClass();
        if (value instanceof String || value instanceof Number || value instanceof Boolean || value instanceof Character)
            return value.toString();
        if (value instanceof Enum<?> constant)
            return constant.name();
        if (value instanceof PhysicalCard card)
            return card(card);
        if (value instanceof SwccgCardBlueprint || value instanceof SwccgCardBlueprintLibrary || value instanceof SwccgGame
                || value instanceof GameStateListener || value instanceof DefaultUserFeedback || OPAQUE.stream().anyMatch(c -> c.isAssignableFrom(type)))
            return name(type);
        if (_partTypes.contains(type))
            return _parts.containsKey(value) ? "@" + _parts.get(value) : "stale " + name(type);
        if (value instanceof Map<?, ?> map && map.isEmpty())
            return "map of 0";
        if (value instanceof Collection<?> collection && collection.isEmpty())
            return "list of 0";
        String before = _seen.putIfAbsent(value, path);
        if (before != null)
            return "@" + before;
        if (type.isArray()) {
            for (int i = 0; i < Array.getLength(value); i++)
                write(path + "[" + number(i) + "]", Array.get(value, i));
            return "array of " + Array.getLength(value);
        }
        if (value instanceof Map<?, ?> map) {
            boolean ordered = map instanceof LinkedHashMap || map instanceof java.util.SortedMap;
            List<Map.Entry<?, ?>> entries = new ArrayList<>(map.entrySet());
            if (!ordered)
                entries.sort(java.util.Comparator.comparing(entry -> label(entry.getKey())));
            int i = 0;
            for (Map.Entry<?, ?> entry : entries) {
                String key = label(entry.getKey());
                String at = path + "{" + (plain(entry.getKey()) ? key : number(i)) + "}";
                if (!plain(entry.getKey()))
                    write(at + ".key", entry.getKey());
                write(at, entry.getValue());
                i++;
            }
            return "map of " + map.size();
        }
        if (value instanceof Collection<?> collection) {
            List<Object> items = new ArrayList<>(collection);
            if (value instanceof Set<?> && !(value instanceof LinkedHashSet<?>) && !(value instanceof java.util.SortedSet<?>))
                items.sort(java.util.Comparator.comparing(WholeGame::label));
            for (int i = 0; i < items.size(); i++)
                write(path + "[" + number(i) + "]", items.get(i));
            return "list of " + items.size();
        }
        if (type.getName().startsWith("java.") || type.getName().startsWith("javax."))
            return value instanceof java.util.concurrent.atomic.AtomicInteger || value instanceof java.time.temporal.Temporal ? value.toString() : name(type);
        _waiting.add(new Object[]{path, value});
        return name(type);
    }

    private String card(PhysicalCard card) {
        PhysicalCard current = _game.getGameState().findCardByPermanentId(card.getPermanentCardId());
        String name = "card" + number(card.getPermanentCardId());
        if (current != card)
            name = "stale " + name;
        if (_seen.putIfAbsent(card, name) == null)
            _waiting.add(new Object[]{name, card});
        return name;
    }

    private void fields(String path, Object holder) {
        for (Class<?> type = holder.getClass(); type != null && type != Object.class; type = type.getSuperclass())
            for (Field field : type.getDeclaredFields())
                if (!Modifier.isStatic(field.getModifiers()) && !isLeftOut(holder, field.getName()))
                    write(path + "." + field.getName(), read(field, holder));
    }

    /** What nobody reads again, or what is set anew before it is read. */
    private boolean isLeftOut(Object holder, String field) {
        if (LEFT_OUT.contains(field))
            return true;
        // The running number of a question; and what a question that was answered would still offer
        if (holder instanceof AwaitingDecision)
            return field.equals("_id") || !isPending(holder) && Set.of("_whenPassed", "_actions").contains(field);
        // A rule notes where it was set up; the test for the rules looks at what they do after an undo
        if (holder instanceof Rule)
            return field.endsWith("Environment");
        // The costs and effects that are done
        if (holder instanceof AbstractAction)
            return field.startsWith("_processed");
        // An action tells its effect whose it is before the effect is performed (AbstractAction.getNextEffect); the effect of
        // a battle keeps the action it started, and what follows a phase action keeps that action, only to ask if it was carried out
        if (holder instanceof Effect && Set.of("_action", "_subAction", "val$action").contains(field))
            return true;
        // Where the battle was started; from the weapons segment on the battle itself is asked for that
        if (holder instanceof BattleEffect && field.equals("_location"))
            return true;
        // While an action goes on: whom to ask after it is decided when it is over
        return holder instanceof GameProcess && field.equals("_nextProcess") && !_waitingActions.isEmpty();
    }

    private boolean isPending(Object decision) {
        return _game.getGameState().getSeatedPlayers().stream().anyMatch(player -> _game.getUserFeedback().getAwaitingDecision(player) == decision);
    }

    private static boolean plain(Object key) {
        return key == null || key instanceof String || key instanceof Number || key instanceof Enum<?> || key instanceof PhysicalCard;
    }

    private static String label(Object key) {
        if (key instanceof PhysicalCard card)
            return "card" + number(card.getPermanentCardId());
        if (key instanceof Number n)
            return number(n.intValue());
        if (key instanceof Enum<?> constant)
            return constant.name();
        return key == null || key instanceof String ? String.valueOf(key) : name(key.getClass()) + written(key);
    }

    /** What an object says of itself, to put the keys of a map in order: many have no order of their own, or another in every run. */
    private static String written(Object key) {
        TreeMap<String, String> values = new TreeMap<>();
        for (Class<?> type = key.getClass(); type != null && type != Object.class && !type.getName().startsWith("java."); type = type.getSuperclass())
            for (Field field : type.getDeclaredFields()) {
                Object value = Modifier.isStatic(field.getModifiers()) ? null : read(field, key);
                if (value instanceof Record)
                    value = written(value);
                if (value instanceof String || value instanceof Number || value instanceof Boolean || value instanceof Enum<?>)
                    values.put(field.getName(), value.toString());
                else if (value != null && value.getClass().getName().startsWith("com.gempukku") && !(value instanceof SwccgGame) && !(value instanceof PhysicalCard) && key instanceof Record)
                    values.put(field.getName(), written(value));
            }
        return values.toString();
    }

    /** Lambdas get a new number in every run. */
    private static String name(Class<?> type) {
        return type.getName().replaceAll("\\$\\$Lambda.*", " lambda").replace("com.gempukku.swccgo.", "");
    }

    private static String number(int number) {
        return String.format("%04d", number);
    }

    private static Field field(Class<?> type, String name) {
        try {
            return type.getDeclaredField(name);
        } catch (NoSuchFieldException e) {
            throw new AssertionError(e);
        }
    }

    private static Object read(Field field, Object holder) {
        try {
            field.setAccessible(true);
            return field.get(holder);
        } catch (ReflectiveOperationException e) {
            throw new AssertionError(e);
        }
    }
}
