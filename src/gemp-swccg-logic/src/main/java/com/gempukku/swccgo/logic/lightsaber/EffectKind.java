package com.gempukku.swccgo.logic.lightsaber;

import java.util.EnumSet;
import java.util.Set;

/** What a {@link FightCard} can do; most kinds go with a number. */
public enum EffectKind {
    // ---- when READY: before an exchange
    /** Look at the top n cards of your Reserve Deck and put one of them on top. */
    ARRANGE(true),
    /** Put another card from hand on top of your Reserve Deck. */
    ON_TOP(false),
    /** The top n cards of your Reserve Deck go to your Used Pile. */
    UNDER(true),
    /** Draw n cards. */
    DRAW(true),
    /** Activate n Force besides the usual. */
    ACTIVATE(true),
    /** The top card of their Reserve Deck goes to their Used Pile. */
    RATTLE(false),
    /** See the top n cards of their Reserve Deck. */
    PEEK(true),

    // ---- when attacked
    /** Cancel the attack. */
    CANCEL(false, Attack.STRIKE, Attack.COMBAT, Attack.DUEL),
    /** Subtract n from each destiny of the attacker. */
    LESS(true, Attack.STRIKE, Attack.COMBAT, Attack.DUEL),
    /** They use n Force or the attack is canceled. */
    PAY(true, Attack.STRIKE, Attack.COMBAT, Attack.DUEL),
    /** They lose n Force or the attack is canceled. */
    PAY_LOST(true, Attack.STRIKE, Attack.COMBAT, Attack.DUEL),
    /** Draw 3 destiny and use the best 2. */
    BEST_OF_3(false, Attack.COMBAT, Attack.DUEL),
    /** The lower total wins. */
    LOWER_WINS(false, Attack.COMBAT),

    // ---- when behind
    /** Add n to your total. */
    ADD(true, Attack.STRIKE, Attack.COMBAT, Attack.DUEL),
    /** Add a destiny to your total. */
    ADD_DESTINY(false, Attack.STRIKE, Attack.COMBAT, Attack.DUEL),
    /** Add the destiny number of the top card of your Lost Pile. */
    ADD_LOST(false, Attack.STRIKE, Attack.COMBAT, Attack.DUEL),
    /** Cancel their highest destiny. */
    CANCEL_HIGHEST(false, Attack.STRIKE, Attack.COMBAT, Attack.DUEL),
    /** Cancel your lowest destiny and draw another. */
    REDRAW(false, Attack.STRIKE, Attack.COMBAT, Attack.DUEL),
    /** Your ability number in place of your lowest destiny. */
    ABILITY(false, Attack.STRIKE, Attack.COMBAT, Attack.DUEL),
    /** Their defense value is n less. */
    NEED(true, Attack.STRIKE),
    /** Subtract n from the strike. */
    SUBTRACT(true, Attack.STRIKE),
    /** Draw destiny and subtract it from the strike. */
    SUBTRACT_DESTINY(false, Attack.STRIKE),
    /** Cancel a combat card they used: they draw destiny instead, minus n if there is a number. */
    CANCEL_COMBAT_CARD(false, Attack.COMBAT),
    /** Nobody wins this exchange. */
    AWAY(false, Attack.STRIKE, Attack.COMBAT, Attack.DUEL),

    // ---- when they play an Interrupt
    /** Draw destiny; if it is low enough, cancel the Interrupt. */
    SENSE(false);

    private final boolean _number;
    private final Set<Attack> _attacks = EnumSet.noneOf(Attack.class);

    EffectKind(boolean number, Attack... attacks) {
        _number = number;
        _attacks.addAll(Set.of(attacks));
    }

    /** Whether this kind needs a number. */
    public boolean hasNumber() {
        return _number;
    }

    /** The fights it can do something in; none for what happens outside a fight. */
    public Set<Attack> getAttacks() {
        return EnumSet.copyOf(_attacks);
    }
}
