package com.gempukku.swccgo.game.asking;

import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.logic.timing.EffectResult;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.regex.Pattern;

/**
 * The cards an effect result is about, read from its getters, so that a new kind of result is not forgotten: those it
 * happened to, those that did it, and the places.
 */
final class CardsInvolved {
    private static final Pattern PLACE = Pattern.compile("get(.*Location|MovedFrom|MovedTo|MovingFrom|MovingTo|AttachedTo|Prison|Site|SystemProbed)");
    private static final Pattern CAUSE = Pattern.compile("get(.*Source.*|CauseCard|.*ByCards?|.*By|CardFiringWeapon|WeaponCardFired|WasPresentWith|LocationsAlongPath|StackedOn|ForceStackedOn|FromAttachedTo|.*NotHit)");

    private enum Role { HIT, CAUSE, PLACE }

    private record Getter(Method method, Role role) {
    }

    private static final ClassValue<List<Getter>> GETTERS = new ClassValue<>() {
        @Override
        protected List<Getter> computeValue(Class<?> type) {
            List<Getter> getters = new ArrayList<>();
            for (Method method : type.getMethods()) {
                if (method.getParameterCount() > 0 || !method.getName().startsWith("get")
                        || !PhysicalCard.class.isAssignableFrom(method.getReturnType()) && !Collection.class.isAssignableFrom(method.getReturnType()))
                    continue;
                getters.add(new Getter(method, PLACE.matcher(method.getName()).matches() ? Role.PLACE
                        : CAUSE.matcher(method.getName()).matches() ? Role.CAUSE : Role.HIT));
            }
            return getters;
        }
    };

    final List<PhysicalCard> hit = new ArrayList<>(), causes = new ArrayList<>(), places = new ArrayList<>();

    CardsInvolved(EffectResult result) {
        for (Getter getter : GETTERS.get(result.getClass())) {
            List<PhysicalCard> cards = getter.role() == Role.HIT ? hit : getter.role() == Role.CAUSE ? causes : places;
            Object value;
            try {
                value = getter.method().invoke(result);
            } catch (ReflectiveOperationException e) {
                throw new IllegalStateException(getter.method() + " cannot be read", e);
            }
            if (value instanceof PhysicalCard card)
                cards.add(card);
            else if (value instanceof Collection<?> several)
                for (Object one : several)
                    if (one instanceof PhysicalCard card)
                        cards.add(card);
        }
    }

    boolean isEmpty() {
        return hit.isEmpty() && causes.isEmpty() && places.isEmpty();
    }
}
