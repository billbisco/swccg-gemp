package com.gempukku.swccgo.game.seats;

import com.gempukku.swccgo.game.ActionsEnvironment;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgCardBlueprint;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.modifiers.querying.ModifiersQuerying;
import com.gempukku.swccgo.logic.timing.Action;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Deque;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Tells whether an action needs to know which opponent it is against. A card often has several actions and only one of them
 * is about an opponent: Radar Scanner's look at a hand is, deploying a card from Reserve Deck is not. The code of a card
 * asks for its opponent once and hands the name to the effects that need it, so the name is found in what such an action
 * is made of.
 */
final class OpponentInAction {
    private static final Map<Class<?>, List<Field>> FIELDS = new ConcurrentHashMap<>();

    private OpponentInAction() {
    }

    /** @param opponent the opponent for whom this action was made */
    static boolean isMeant(Action action, String opponent) {
        if (action.isAlwaysAgainstOneOpponent())
            return true;
        String text = action.getText();
        if (text != null && (text.contains(opponent) || text.toLowerCase(Locale.ROOT).contains("opponent")))
            return true;
        Set<Object> seen = Collections.newSetFromMap(new IdentityHashMap<>());
        Deque<Object> open = new ArrayDeque<>();
        open.add(action);
        while (!open.isEmpty()) {
            Object part = open.pop();
            if (part.equals(opponent))
                return true;
            if (!seen.add(part))
                continue;
            if (part instanceof Collection)
                addAll(open, (Collection<?>) part);
            else if (part instanceof Map) {
                addAll(open, ((Map<?, ?>) part).keySet());
                addAll(open, ((Map<?, ?>) part).values());
            }
            else if (part instanceof Object[])
                addAll(open, List.of((Object[]) withoutNulls((Object[]) part)));
            else if (belongsToTheAction(part))
                addFields(open, part);
        }
        return false;
    }

    /** The game itself knows every player; only what was made for the action counts. */
    private static boolean belongsToTheAction(Object part) {
        return part.getClass().getName().startsWith("com.gempukku.") && !part.getClass().isEnum()
                && !(part instanceof SwccgGame || part instanceof GameState || part instanceof ModifiersQuerying
                || part instanceof ActionsEnvironment || part instanceof PhysicalCard || part instanceof SwccgCardBlueprint);
    }

    private static void addFields(Deque<Object> open, Object part) {
        for (Field field : FIELDS.computeIfAbsent(part.getClass(), OpponentInAction::getFields)) {
            try {
                Object value = field.get(part);
                if (value != null)
                    open.push(value);
            } catch (IllegalAccessException e) {
                throw new IllegalStateException(e);
            }
        }
    }

    private static List<Field> getFields(Class<?> type) {
        List<Field> fields = new ArrayList<>();
        for (Class<?> each = type; each != null && each != Object.class; each = each.getSuperclass()) {
            for (Field field : each.getDeclaredFields()) {
                if (field.getType().isPrimitive() || Modifier.isStatic(field.getModifiers()))
                    continue;
                field.setAccessible(true);
                fields.add(field);
            }
        }
        return fields;
    }

    private static void addAll(Deque<Object> open, Collection<?> parts) {
        for (Object part : parts) {
            if (part != null)
                open.push(part);
        }
    }

    private static Object[] withoutNulls(Object[] parts) {
        List<Object> present = new ArrayList<>();
        for (Object part : parts) {
            if (part != null)
                present.add(part);
        }
        return present.toArray();
    }
}
