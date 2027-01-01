package com.gempukku.swccgo.logic.lightsaber;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import static com.gempukku.swccgo.logic.lightsaber.Attack.*;
import static com.gempukku.swccgo.logic.lightsaber.EffectKind.*;

/**
 * The cards that do something in a match, and what they do there: inspired by their printed game text, but made for a
 * fight of two characters. Every other card is only its destiny number.
 *
 * <p>One line for each card: its blueprint id, then when it can be played, what it does and what it takes. The name is
 * the card's title, with _LIGHT or _DARK when both sides have one. The text players read is made from the same line, so it
 * always says what happens.</p>
 * <pre>
 * ready(), answer(), behind(), behindAttacking(), behindDefending(), reaction()    when
 * .does(kind), .does(kind, number), either with fights: STRIKE, COMBAT, DUEL       what; no fights means every fight of its kind
 * .uses(n), .loses(n)                                                              the Force it takes
 * .lost()                                                                          goes to the Lost Pile, not the Used Pile
 * .cancels("Title", ...)                                                           also cancels these cards when they play them
 * .immuneToSense()
 * </pre>
 */
public enum FightCard {
    // ---- Light Side: before an exchange
    YODA("4_2", ready().does(ACTIVATE, 1).does(DRAW, 2).lost()),
    A_JEDIS_STRENGTH("4_75", ready().does(ACTIVATE, 3)),
    OBI_WANS_JOURNAL("10_15", ready().does(DRAW, 2)),
    A_TREMOR_IN_THE_FORCE("1_42", ready().does(PEEK, 3).does(RATTLE)),
    THROUGH_THE_FORCE_THINGS_YOU_WILL_SEE("4_64", ready().does(ARRANGE, 4)),
    JEDI_LEVITATION("4_53", ready().does(ON_TOP)),
    MEDITATION("7_71", ready().does(UNDER, 3)),
    // ---- Light Side: when you are attacked
    QUI_GON_JINNS_LIGHTSABER("11_49", answer().does(CANCEL, COMBAT).does(LESS, 3, STRIKE).lost()),
    MACE_WINDU("12_13", answer().does(CANCEL, DUEL).does(LESS, 3, COMBAT).uses(1).lost()),
    GREAT_WARRIOR("4_77", answer().does(LESS, 3).uses(1).lost()),
    NICK_OF_TIME("7_72", answer().does(LESS, 2)),
    KI_ADI_MUNDI("12_10", answer().does(PAY, 4, COMBAT, DUEL)),
    DODGE("5_45", answer().does(LESS, 2, STRIKE, DUEL)),
    CLASH_OF_SABERS("5_38", answer().does(CANCEL).uses(3)),
    SMOKE_SCREEN("5_69", answer().does(PAY, 3)),
    BLASTER_DEFLECTION("6_61", answer().does(CANCEL, STRIKE).uses(2)),
    SIZE_MATTERS_NOT("4_79", answer().does(LOWER_WINS)),
    LIGHTSABER_PROFICIENCY("1_54", answer().does(CANCEL, COMBAT).uses(1)),
    JEDI_ESCAPE("11_36", answer().does(CANCEL, DUEL).uses(2)),
    CLINGING_TO_THE_EDGE("13_10", answer().does(BEST_OF_3)),
    // ---- Light Side: when you are behind
    HOUJIX("2_50", behind().does(AWAY).uses(1).lost()),
    LUKE_SKYWALKER("1_19", behind().does(ADD, 4, COMBAT, DUEL).uses(1).lost()),
    ANAKINS_LIGHTSABER("3_71", behindAttacking().does(ADD, 5, STRIKE, DUEL).lost()),
    OBI_WAN_KENOBI_PADAWAN_LEARNER("11_6", behind().does(CANCEL_HIGHEST).uses(1).lost()),
    COURAGE_OF_A_SKYWALKER("5_41", behind().does(ADD_DESTINY, STRIKE, DUEL)),
    JEDI_LIGHTSABER("1_155", behind().does(ADD, 3, STRIKE, COMBAT)),
    HIGHER_GROUND("5_50", behind().does(CANCEL_HIGHEST, COMBAT, DUEL).uses(1).lost()),
    SWING_AND_A_MISS("5_72", behindDefending().does(SUBTRACT_DESTINY)),
    STRIKE_BLOCKED("13_43", behind().does(CANCEL_COMBAT_CARD).does(SUBTRACT, 3)),
    GLANCING_BLOW("5_49", behind().does(CANCEL_HIGHEST, COMBAT, DUEL).uses(2)),
    JEDI_PRESENCE("1_92", behind().does(ABILITY, COMBAT, DUEL)),
    A_JEDIS_FOCUS("11_27", behind().does(ADD, 2, COMBAT, DUEL)),
    A_JEDIS_PATIENCE("11_28", behind().does(REDRAW, COMBAT, DUEL)),
    THE_FORCE_IS_STRONG_WITH_THIS_ONE("1_116", behind().does(ADD_DESTINY, COMBAT).uses(1)),
    // ---- Light Side: at any time against a card
    CONTROL_LIGHT("4_48", reaction().cancels("Sense", "Dark Jedi Presence", "Fear")),
    SENSE_LIGHT("1_109", reaction().does(SENSE)),

    // ---- Dark Side: before an exchange
    THE_EMPEROR("10_51", ready().does(ACTIVATE, 1).does(DRAW, 2).lost()),
    PRESENCE_OF_THE_FORCE("1_227", ready().does(ACTIVATE, 3)),
    HOLONET_TRANSMISSION("4_143", ready().does(DRAW, 2)),
    A_DISTURBANCE_IN_THE_FORCE("1_208", ready().does(PEEK, 3).does(RATTLE)),
    UNCERTAIN_IS_THE_FUTURE("4_151", ready().does(ARRANGE, 4)),
    LEVITATION_ATTACK("5_146", ready().does(ON_TOP)),
    QUIETLY_OBSERVING("11_74", ready().does(UNDER, 3)),
    // ---- Dark Side: when you are attacked
    MAULS_LIGHTSABER("11_99", answer().does(CANCEL, COMBAT).does(LESS, 3, STRIKE).lost()),
    DARTH_SIDIOUS("14_78", answer().does(CANCEL, DUEL).does(LESS, 3, COMBAT).uses(1).lost()),
    GRAND_MOFF_TARKIN("1_179", answer().does(LESS, 3).uses(1).lost()),
    FEAR("4_141", answer().does(LESS, 2)),
    MIND_TRICKS_DONT_WORK_ON_ME("12_136", answer().does(PAY, 4, COMBAT, DUEL)),
    BROKEN_CONCENTRATION("4_118", answer().does(LESS, 2, STRIKE, DUEL)),
    YOU_ARE_BEATEN("5_163", answer().does(CANCEL).uses(3)),
    PROJECTIVE_TELEPATHY("5_149", answer().does(PAY, 3)),
    FORCE_FIELD("5_142", answer().does(CANCEL, STRIKE).uses(2)),
    LIGHTSABER_PARRY("11_83", answer().does(CANCEL, COMBAT).uses(1)),
    YOUR_POWERS_ARE_WEAK_OLD_MAN("1_280", answer().does(LOWER_WINS)),
    DARK_RAGE("13_64", answer().does(CANCEL, DUEL).uses(2)),
    ALL_TOO_EASY("5_112", answer().does(BEST_OF_3)),
    // ---- Dark Side: when you are behind
    GHHHK("2_132", behind().does(AWAY).uses(1).lost()),
    DARTH_VADER("1_168", behind().does(ADD, 4, COMBAT, DUEL).uses(1).lost()),
    VADERS_LIGHTSABER("1_324", behindAttacking().does(ADD, 5, STRIKE, DUEL).lost()),
    DARTH_MAUL_YOUNG_APPRENTICE("12_101", behind().does(CANCEL_HIGHEST).uses(1).lost()),
    FOCUSED_ATTACK("5_141", behind().does(ADD_DESTINY, STRIKE, DUEL)),
    DARK_STRIKE("5_135", behind().does(ADD, 3, STRIKE, COMBAT)),
    END_THIS_DESTRUCTIVE_CONFLICT("5_139", behind().does(CANCEL_HIGHEST, COMBAT, DUEL).uses(1).lost()),
    SLIP_SLIDING_AWAY("5_154", behindDefending().does(SUBTRACT_DESTINY)),
    BLOW_PARRIED("13_58", behind().does(CANCEL_COMBAT_CARD).does(SUBTRACT, 3)),
    PHYSICAL_CHOKE("1_264", behind().does(CANCEL_HIGHEST, COMBAT, DUEL).uses(2)),
    DARK_JEDI_PRESENCE("1_240", behind().does(ABILITY, COMBAT, DUEL)),
    RELEASE_YOUR_ANGER("5_150", behind().does(ADD, 2, COMBAT, DUEL)),
    THE_EBB_OF_BATTLE("13_88", behind().does(REDRAW, COMBAT, DUEL)),
    I_HAVE_YOU_NOW("1_248", behind().does(ADD_DESTINY, COMBAT).uses(1)),
    FORCE_LIGHTNING("9_136", behindAttacking().does(NEED, 4).uses(2)),
    // ---- Dark Side: at any time against a card
    CONTROL_DARK("4_139", reaction().cancels("Sense", "Jedi Presence", "Nick Of Time")),
    SENSE_DARK("1_267", reaction().does(SENSE));
    /** When a card can be played. */
    public enum When {
        READY("Before an exchange"), ANSWER("When you are attacked"), BEHIND("When you are behind"),
        BEHIND_ATTACKING("When you attacked and are behind"), BEHIND_DEFENDING("When you are attacked and behind"), CANCEL("When they play a card");

        private final String _text;

        When(String text) {
            _text = text;
        }

        public String getText() {
            return _text;
        }

        /** Whether it is played in the clash. */
        public boolean isBehind() {
            return this == BEHIND || this == BEHIND_ATTACKING || this == BEHIND_DEFENDING;
        }
    }

    /**
     * One thing a card does.
     * @param kind    what
     * @param number  how much, or 0
     * @param attacks the fights it does it in; empty outside a fight
     */
    public record Effect(EffectKind kind, int number, Set<Attack> attacks) {
        public boolean isFor(Attack attack) {
            return attacks.contains(attack);
        }
    }

    private static final class Play {
        private final When _when;
        private final List<Effect> _effects = new ArrayList<>();
        private final List<String> _cancels = new ArrayList<>();
        private int _force;
        private boolean _forceLost;
        private boolean _lost;
        private boolean _immune;

        private Play(When when) {
            _when = when;
        }

        Play does(EffectKind kind, Attack... attacks) {
            return does(kind, 0, attacks);
        }

        Play does(EffectKind kind, int number, Attack... attacks) {
            if (kind.hasNumber() && number < 1)
                throw new IllegalArgumentException(kind + " needs a number");
            Set<Attack> fights = kind.getAttacks();
            if (attacks.length > 0) {
                if (!fights.containsAll(Set.of(attacks)))
                    throw new IllegalArgumentException(kind + " does nothing in one of these fights");
                fights.retainAll(Set.of(attacks));
            }
            _effects.add(new Effect(kind, number, fights));
            return this;
        }

        Play uses(int force) {
            _force = force;
            return this;
        }

        Play loses(int force) {
            _force = force;
            _forceLost = true;
            return this;
        }

        Play lost() {
            _lost = true;
            return this;
        }

        Play immuneToSense() {
            _immune = true;
            return this;
        }

        Play cancels(String... titles) {
            _cancels.addAll(List.of(titles));
            return this;
        }
    }

    private static Play ready() {
        return new Play(When.READY);
    }

    private static Play answer() {
        return new Play(When.ANSWER);
    }

    private static Play behind() {
        return new Play(When.BEHIND);
    }

    private static Play behindAttacking() {
        return new Play(When.BEHIND_ATTACKING);
    }

    private static Play behindDefending() {
        return new Play(When.BEHIND_DEFENDING);
    }

    private static Play reaction() {
        return new Play(When.CANCEL);
    }

    private static final Map<String, FightCard> BY_BLUEPRINT = new HashMap<>();

    static {
        for (FightCard card : values())
            if (BY_BLUEPRINT.put(card._blueprintId, card) != null)
                throw new IllegalStateException(card._blueprintId + " is there twice");
    }

    private final String _blueprintId;
    private final Play _play;
    private final String _text;

    FightCard(String blueprintId, Play play) {
        _blueprintId = blueprintId;
        _play = play;
        _text = words(play);
    }

    /** The fight card with this blueprint id, or null. */
    public static FightCard forBlueprint(String blueprintId) {
        return BY_BLUEPRINT.get(blueprintId);
    }

    public String getBlueprintId() {
        return _blueprintId;
    }

    public When getWhen() {
        return _play._when;
    }

    /** Everything it does, in order. */
    public List<Effect> getEffects() {
        return List.copyOf(_play._effects);
    }

    /** What it does in this fight. */
    public List<Effect> getEffects(Attack attack) {
        List<Effect> effects = new ArrayList<>();
        for (Effect effect : _play._effects)
            if (effect.isFor(attack))
                effects.add(effect);
        return effects;
    }

    /** Whether it does this in any fight. */
    public boolean has(EffectKind kind) {
        for (Effect effect : _play._effects)
            if (effect.kind() == kind)
                return true;
        return false;
    }

    /** What it does in a match, in a sentence or two. */
    public String getText() {
        return _text;
    }

    /** The Force it takes to play it. */
    public int getForce() {
        return _play._force;
    }

    /** Whether that Force is lost, not used. */
    public boolean isForceLost() {
        return _play._forceLost;
    }

    /** "Use 2 Force", or null when it is free. */
    public String getCost() {
        return _play._force == 0 ? null : (_play._forceLost ? "Lose " : "Use ") + _play._force + " Force";
    }

    public boolean isLostWhenPlayed() {
        return _play._lost;
    }

    public boolean isImmuneToSense() {
        return _play._immune;
    }

    public boolean isFor(Attack attack) {
        return !getEffects(attack).isEmpty();
    }

    /** The titles of the cards it cancels. */
    public List<String> getCanceledTitles() {
        return List.copyOf(_play._cancels);
    }

    /** Whether this card says that it cancels the other one. */
    public boolean cancels(FightCard other) {
        for (String title : _play._cancels)
            if (other.isCalled(title))
                return true;
        return false;
    }

    /** Whether this is the name of the card with this title. */
    public boolean isCalled(String title) {
        return title.replaceAll("[^A-Za-z]", "").toUpperCase(Locale.ROOT).equals(name().replaceAll("_(LIGHT|DARK)$", "").replace("_", ""));
    }

    public boolean isSense() {
        return has(SENSE);
    }

    // ---- the text

    private static String words(Play play) {
        List<String> sentences = new ArrayList<>();
        for (Effect effect : play._effects)
            sentences.add(words(effect));
        if (!play._cancels.isEmpty())
            sentences.add((play._effects.isEmpty() ? "Cancel " : "Also cancels ") + list(play._cancels, play._effects.isEmpty() ? "or" : "and") + ".");
        // Effects for different fights: one or the other, never both
        boolean either = play._effects.size() == 2 && !play._effects.get(0).attacks().isEmpty() && !play._effects.get(1).attacks().isEmpty()
                && Collections.disjoint(play._effects.get(0).attacks(), play._effects.get(1).attacks());
        return String.join(either ? " OR " : " ", sentences);
    }

    private static String words(Effect effect) {
        int n = effect.number();
        boolean strike = effect.isFor(STRIKE);
        boolean onlyStrike = strike && effect.attacks().size() == 1;
        // " in a duel or lightsaber combat"; nothing when it is good in every fight
        String in = effect.attacks().size() == 3 ? "" : " in " + fights(effect);
        // a strike's total is only its attacker's
        String total = onlyStrike ? "your strike" : strike && !in.isEmpty() ? "your strike, or to your total in " + fights(without(effect, STRIKE)) : "your total" + in;
        switch (effect.kind()) {
            case ARRANGE:
                return "Look at the top " + n + " cards of your Reserve Deck and put one of them on top.";
            case ON_TOP:
                return "Put another card from hand on top of your Reserve Deck.";
            case UNDER:
                return "Put the top " + (n == 1 ? "card" : n + " cards") + " of your Reserve Deck on your Used Pile.";
            case DRAW:
                return "Draw " + n + (n == 1 ? " card." : " cards.");
            case ACTIVATE:
                return "Activate " + n + " more Force.";
            case RATTLE:
                return "The top card of their Reserve Deck goes to their Used Pile.";
            case PEEK:
                return "Look at the top " + (n == 1 ? "card" : n + " cards") + " of their Reserve Deck.";
            case CANCEL:
                return "Cancel " + (in.isEmpty() ? "any attack" : fights(effect)) + ".";
            case LESS:
                return "Subtract " + n + " from each of their destinies" + in + ".";
            case PAY:
            case PAY_LOST:
                return "They " + (effect.kind() == PAY ? "use " : "lose ") + n + " Force or their " + (in.isEmpty() ? "attack" : fights(effect).replace("a ", "")) + " is canceled.";
            case BEST_OF_3:
                return "Draw 3 destiny" + (effect.attacks().size() == 2 ? "" : in) + " and use the best 2.";
            case LOWER_WINS:
                return "The lower total wins this lightsaber combat.";
            case ADD:
                return "Add " + n + " to " + total + ".";
            case ADD_DESTINY:
                return "Add a destiny" + (n > 0 ? " plus " + n : "") + " to " + total + ".";
            case ADD_LOST:
                return "Add the destiny number of the top card of your Lost Pile to " + total + ".";
            case CANCEL_HIGHEST:
                return onlyStrike ? "Cancel the highest destiny of the strike." : "Cancel their highest destiny" + in + ".";
            case REDRAW:
                return "Cancel your lowest destiny" + in + " and draw another.";
            case ABILITY:
                return "Use your ability number in place of your lowest destiny" + in + ".";
            case NEED:
                return "Their defense value is " + n + " less for this strike.";
            case SUBTRACT:
                return "Subtract " + n + " from the strike.";
            case SUBTRACT_DESTINY:
                return "Draw destiny" + (n > 0 ? ", add " + n : "") + " and subtract it from the strike.";
            case CANCEL_COMBAT_CARD:
                return "Cancel a combat card they used: they draw destiny instead" + (n > 0 ? ", minus " + n : "") + ".";
            case AWAY:
                return (in.isEmpty() ? "Get away" : "Get away" + in.replace(" in ", " from ")) + ": nobody wins this exchange.";
            case SENSE:
                return "Draw destiny. " + LightsaberTable.SENSE_DESTINY + " or less: cancel an Interrupt they just played.";
            default:
                throw new IllegalArgumentException(effect.kind() + " has no text");
        }
    }

    private static Effect without(Effect effect, Attack attack) {
        Set<Attack> attacks = new HashSet<>(effect.attacks());
        attacks.remove(attack);
        return new Effect(effect.kind(), effect.number(), attacks);
    }

    /** "a strike", "a duel or lightsaber combat" ... */
    private static String fights(Effect effect) {
        List<String> fights = new ArrayList<>();
        if (effect.isFor(STRIKE))
            fights.add("a strike");
        if (effect.isFor(DUEL))
            fights.add("a duel");
        if (effect.isFor(COMBAT))
            fights.add("lightsaber combat");
        return list(fights, "or");
    }

    private static String list(List<String> words, String and) {
        int last = words.size() - 1;
        return last < 1 ? String.join("", words) : String.join(", ", words.subList(0, last)) + " " + and + " " + words.get(last);
    }
}
