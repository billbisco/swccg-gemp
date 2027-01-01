package com.gempukku.swccgo.game.asking;

import com.gempukku.swccgo.logic.timing.Effect;
import com.gempukku.swccgo.logic.timing.EffectResult;

import java.util.Collection;
import java.util.List;

/**
 * Why a player is offered optional actions.
 * @param before what is about to happen, for responses to it; null otherwise
 * @param after what just happened, for responses to it; empty otherwise
 */
public record Happening(Kind kind, Effect before, Collection<? extends EffectResult> after) {
    public enum Kind { PHASE, FIGHT, ATTACK_RUN, BEFORE, AFTER }

    /** The player may act in the current phase. */
    public static final Happening PHASE = new Happening(Kind.PHASE, null, List.of());
    /** The weapons segment of a battle or an attack. */
    public static final Happening FIGHT = new Happening(Kind.FIGHT, null, List.of());
    /** Providing cover in an Attack Run. */
    public static final Happening ATTACK_RUN = new Happening(Kind.ATTACK_RUN, null, List.of());

    public static Happening before(Effect effect) {
        return new Happening(Kind.BEFORE, effect, List.of());
    }

    public static Happening after(Collection<? extends EffectResult> results) {
        return new Happening(Kind.AFTER, null, results);
    }
}
