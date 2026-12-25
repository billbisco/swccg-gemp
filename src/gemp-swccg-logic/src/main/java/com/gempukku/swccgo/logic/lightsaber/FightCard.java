package com.gempukku.swccgo.logic.lightsaber;

import java.util.EnumSet;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * The dueling, lightsaber, lightsaber combat and battle cards that do something in a match, and what they do there: their
 * printed game text brought to a fight of two characters. Every other card is worth its destiny number as a combat card.
 *
 * <p>Both sides of the Force have the same kinds of tools, with the cards each side has.</p>
 */
public enum FightCard {
    // ---- Light Side: when you are attacked
    BLASTER_DEFLECTION("6_61", When.ANSWER, "Cancel a strike.", 0, false, false, Attack.STRIKE),
    DODGE("5_45", When.ANSWER, "Subtract 3 from each destiny of a strike.", 0, false, false, Attack.STRIKE),
    A_JEDIS_CONCENTRATION("11_26", When.ANSWER, "Cancel a strike. In a duel, they lose 4 Force or the duel is canceled.", 0, true, false, Attack.STRIKE, Attack.DUEL),
    JEDI_ESCAPE("11_36", When.ANSWER, "Cancel a duel.", 1, true, false, Attack.DUEL),
    CLASH_OF_SABERS("5_38", When.ANSWER, "Cancel any attack.", 2, false, false, Attack.STRIKE, Attack.COMBAT, Attack.DUEL),
    CLINGING_TO_THE_EDGE("13_10", When.ANSWER, "They have a combat card and you have none: draw 3 destiny and use the best 2.", 0, true, false, Attack.COMBAT),
    // ---- Light Side: when you are behind
    SWING_AND_A_MISS("5_72", When.BEHIND_DEFENDING, "Draw destiny and subtract it from the strike. Also cancels Dark Strike, Focused Attack and End This Destructive Conflict.", 0, false, false, Attack.STRIKE),
    A_JEDIS_FOCUS("11_27", When.BEHIND, "Add the destiny number of the top card of your Lost Pile to your total in a duel.", 0, true, false, Attack.DUEL),
    A_JEDIS_PATIENCE("11_28", When.BEHIND, "Cancel your lowest duel destiny and draw another.", 0, true, false, Attack.DUEL),
    COURAGE_OF_A_SKYWALKER("5_41", When.BEHIND, "Add one destiny to your total in a duel.", 0, true, false, Attack.DUEL),
    GLANCING_BLOW("5_49", When.BEHIND, "Cancel their highest destiny in a duel or lightsaber combat.", 0, true, false, Attack.DUEL, Attack.COMBAT),
    STRIKE_BLOCKED("13_43", When.BEHIND, "Cancel a combat card they used: they draw destiny instead, minus 1. Also cancels Dark Strike and You Are Beaten.", 0, false, false, Attack.DUEL, Attack.COMBAT),
    THE_FORCE_IS_STRONG_WITH_THIS_ONE("1_116", When.BEHIND, "Add one destiny to your total in lightsaber combat.", 0, true, false, Attack.COMBAT),
    DONT_TREAD_ON_ME("7_88", When.BEHIND_ATTACKING, "Add 1 to your strike.", 0, false, false, Attack.STRIKE),
    SMOKE_SCREEN("5_69", When.BEHIND, "Use your ability number in place of your lowest destiny in a duel or lightsaber combat.", 0, false, false, Attack.DUEL, Attack.COMBAT),
    A_JEDIS_RESILIENCE("11_29", When.BEHIND, "You are losing a duel: cancel it.", -1, true, false, Attack.DUEL),
    HOUJIX("2_50", When.BEHIND, "You are losing and have no combat cards: nobody wins this exchange.", 0, true, true, Attack.STRIKE, Attack.COMBAT, Attack.DUEL),
    // ---- Light Side: at any time against a card
    SENSE_LIGHT("1_109", When.CANCEL, "Draw destiny. Less than your ability: cancel an Interrupt they just played.", 0, false, false),
    CONTROL_LIGHT("4_48", When.CANCEL, "Cancel Sense.", 0, false, true),

    // ---- Dark Side: when you are attacked
    FORCE_FIELD("5_142", When.ANSWER, "Cancel a strike.", 0, false, false, Attack.STRIKE),
    LIGHTSABER_PARRY("11_83", When.ANSWER, "Cancel a strike. In a duel, they lose 4 Force or the duel is canceled.", 0, true, false, Attack.STRIKE, Attack.DUEL),
    DARK_RAGE("13_64", When.ANSWER, "Cancel a duel.", 3, false, true, Attack.DUEL),
    PROJECTIVE_TELEPATHY("5_149", When.ANSWER, "They use 2 Force or their attack is canceled.", 0, false, false, Attack.STRIKE, Attack.COMBAT, Attack.DUEL),
    YOU_ARE_BEATEN("5_163", When.ANSWER, "Cancel any attack.", 2, false, false, Attack.STRIKE, Attack.COMBAT, Attack.DUEL),
    FORCE_PUSH("13_70", When.ATTACK_OR_ANSWER, "Reveal one of their combat cards. Destiny over 4: it goes back on their Reserve Deck. Otherwise lose 1 Force.", 0, false, true, Attack.STRIKE, Attack.COMBAT, Attack.DUEL),
    // ---- Dark Side: when you are behind
    FOCUSED_ATTACK("5_141", When.BEHIND, "Add one destiny to your total in a duel.", 0, true, false, Attack.DUEL),
    DARK_STRIKE("5_135", When.BEHIND_ATTACKING, "Add 3 to your strike. Also cancels Swing-And-A-Miss.", 0, false, false, Attack.STRIKE),
    END_THIS_DESTRUCTIVE_CONFLICT("5_139", When.BEHIND, "Cancel their highest destiny in a duel or lightsaber combat.", 3, true, false, Attack.DUEL, Attack.COMBAT),
    BLOW_PARRIED("13_58", When.BEHIND, "Cancel a combat card they used: they draw destiny instead, minus 1. Also cancels Glancing Blow and Clash Of Sabers.", 0, false, false, Attack.DUEL, Attack.COMBAT),
    THE_EBB_OF_BATTLE("13_88", When.BEHIND, "Add 1 to your total in a duel.", 0, false, true, Attack.DUEL),
    VADERS_ANGER("11_89", When.BEHIND_ATTACKING, "Add 1 to your strike.", 0, false, false, Attack.STRIKE),
    I_HAVE_YOU_NOW("1_248", When.BEHIND, "Add one destiny to your total in lightsaber combat.", 0, true, false, Attack.COMBAT),
    RELEASE_YOUR_ANGER("5_150", When.BEHIND_DEFENDING, "They attacked you: add one destiny to your total in a duel or lightsaber combat.", 0, false, false, Attack.DUEL, Attack.COMBAT),
    SURFACE_DEFENSE("7_263", When.BEHIND_ATTACKING, "Add 1 to your strike.", 0, false, false, Attack.STRIKE),
    FORCE_LIGHTNING("9_136", When.BEHIND_ATTACKING, "The Emperor's strike: their defense value is 4 less.", 0, false, false, Attack.STRIKE),
    GHHHK("2_132", When.BEHIND, "You are losing and have no combat cards: nobody wins this exchange.", 0, true, true, Attack.STRIKE, Attack.COMBAT, Attack.DUEL),
    // ---- Dark Side: at any time against a card
    SENSE_DARK("1_267", When.CANCEL, "Draw destiny. Less than your ability: cancel an Interrupt they just played.", 0, false, false),
    CONTROL_DARK("4_139", When.CANCEL, "Cancel Sense.", 0, false, true);

    /** When a card can be played. */
    public enum When {
        ANSWER("When you are attacked"), ATTACK_OR_ANSWER("Before an attack"), BEHIND("When you are behind"),
        BEHIND_ATTACKING("When your strike misses"), BEHIND_DEFENDING("When you are attacked and behind"), CANCEL("When they play an Interrupt");

        private final String _text;

        When(String text) {
            _text = text;
        }

        public String getText() {
            return _text;
        }
    }

    private static final Map<String, FightCard> BY_BLUEPRINT = new HashMap<>();

    static {
        for (FightCard card : values())
            BY_BLUEPRINT.put(card._blueprintId, card);
    }

    private final String _blueprintId;
    private final When _when;
    private final String _text;
    private final int _force;
    private final boolean _lostWhenPlayed;
    private final boolean _immuneToSense;
    private final Set<Attack> _attacks;

    FightCard(String blueprintId, When when, String text, int force, boolean lostWhenPlayed, boolean immuneToSense, Attack... attacks) {
        _blueprintId = blueprintId;
        _when = when;
        _text = text;
        _force = force;
        _lostWhenPlayed = lostWhenPlayed;
        _immuneToSense = immuneToSense;
        _attacks = attacks.length == 0 ? EnumSet.noneOf(Attack.class) : EnumSet.of(attacks[0], attacks);
    }

    /** The fight card with this blueprint id, or null. */
    public static FightCard forBlueprint(String blueprintId) {
        return BY_BLUEPRINT.get(blueprintId);
    }

    public String getBlueprintId() {
        return _blueprintId;
    }

    public When getWhen() {
        return _when;
    }

    /** What it does in a match, in a sentence. */
    public String getText() {
        return _text;
    }

    /** The Force it takes to play it. */
    public int getForce() {
        return Math.abs(_force);
    }

    /** Whether that Force is lost, not used. */
    public boolean isForceLost() {
        return _force < 0;
    }

    /** "Use 2 Force", or null when it is free. */
    public String getCost() {
        return _force == 0 ? null : (_force < 0 ? "Lose " : "Use ") + Math.abs(_force) + " Force";
    }

    public boolean isLostWhenPlayed() {
        return _lostWhenPlayed;
    }

    public boolean isImmuneToSense() {
        return _immuneToSense;
    }

    public boolean isFor(Attack attack) {
        return _attacks.contains(attack);
    }

    /** Whether this card says that it cancels the other one. */
    public boolean cancels(FightCard other) {
        switch (this) {
            case SWING_AND_A_MISS:
                return other == DARK_STRIKE || other == FOCUSED_ATTACK || other == END_THIS_DESTRUCTIVE_CONFLICT;
            case STRIKE_BLOCKED:
                return other == DARK_STRIKE || other == YOU_ARE_BEATEN;
            case DARK_STRIKE:
                return other == SWING_AND_A_MISS;
            case BLOW_PARRIED:
                return other == GLANCING_BLOW || other == CLASH_OF_SABERS;
            case CONTROL_LIGHT:
            case CONTROL_DARK:
                return other == SENSE_LIGHT || other == SENSE_DARK;
            default:
                return false;
        }
    }

    public boolean isSense() {
        return this == SENSE_LIGHT || this == SENSE_DARK;
    }
}
