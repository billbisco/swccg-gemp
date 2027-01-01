package com.gempukku.swccgo.logic.senatebattle;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/** The cards besides the politicians; what they do is in {@link SenateBattleTable#text}. Most exist on both sides under different titles. */
public enum Tactic {
    // ---- in your turn
    VOTE_NOW("12_71", "12_162", Kind.INTERRUPT, 0, When.TURN),
    MIGHT("12_61", "12_159", Kind.INTERRUPT, 0, When.TURN),
    LEADERSHIP("12_64", "12_160", Kind.INTERRUPT, 0, When.TURN),
    ACCUSATIONS("12_56", "12_151", Kind.INTERRUPT, 0, When.TURN),
    PAYROLL(null, "12_156", Kind.INTERRUPT, 0, When.TURN),
    SECURITY_CONTROL("12_47", null, Kind.EFFECT, 0, When.TURN),
    HOVERCAM("14_35", "14_100", Kind.EFFECT, 0, When.TURN),
    BOARD("12_72", null, Kind.INTERRUPT, 3, When.TURN),
    ALTER("12_54", "12_145", Kind.INTERRUPT, 0, When.TURN),
    /** Used in the damage segment, when nobody is left to forfeit. */
    LEAVING("12_50", "12_136", Kind.EFFECT, 3, When.TURN),
    // ---- Political Effects: a senator from hand is placed on them when a battle destiny has just been drawn
    SUBTRACT("12_40", "12_127", Kind.POLITICAL, 0, When.TURN),
    ADD("12_48", "12_138", Kind.POLITICAL, 0, When.TURN),
    // ---- in the battle
    GO_BACK("12_60", "12_155", Kind.INTERRUPT, 0, When.TURN, When.BATTLE),
    STAY_HERE("12_70", null, Kind.INTERRUPT, 0, When.BATTLE),
    // ---- when they play an Interrupt
    SENSE("12_68", "12_157", Kind.INTERRUPT, 0, When.RESPONSE);

    /** When a card can be played. */
    public enum When {
        TURN("In your turn"), BATTLE("In the battle"), RESPONSE("When they play an Interrupt");

        private final String _text;

        When(String text) {
            _text = text;
        }

        public String getText() {
            return _text;
        }
    }

    /** What kind of card it is. */
    public enum Kind {
        /** Can be canceled with Sense. */
        INTERRUPT,
        /** Stays on the table and works all the time. */
        EFFECT,
        /** Stays on the table until a senator is on it. */
        POLITICAL
    }

    private static final Map<String, Tactic> BY_BLUEPRINT = new HashMap<>();

    static {
        for (Tactic tactic : values()) {
            if (tactic._light != null)
                BY_BLUEPRINT.put(tactic._light, tactic);
            if (tactic._dark != null)
                BY_BLUEPRINT.put(tactic._dark, tactic);
        }
    }

    private final String _light;
    private final String _dark;
    private final Kind _kind;
    private final int _force;
    private final When[] _when;

    Tactic(String light, String dark, Kind kind, int force, When... when) {
        _light = light;
        _dark = dark;
        _kind = kind;
        _force = force;
        _when = when;
    }

    /** The tactic with this blueprint id, or null. */
    public static Tactic forBlueprint(String blueprintId) {
        return BY_BLUEPRINT.get(blueprintId);
    }

    /** The card of the Light Side, or null. */
    public String getLight() {
        return _light;
    }

    /** The card of the Dark Side, or null. */
    public String getDark() {
        return _dark;
    }

    public Kind getKind() {
        return _kind;
    }

    public boolean isInterrupt() {
        return _kind == Kind.INTERRUPT;
    }

    /** Whether it stays on the table. */
    public boolean stays() {
        return _kind != Kind.INTERRUPT;
    }

    /** The Force it takes to play it. */
    public int getForce() {
        return _force;
    }

    public boolean isFor(When when) {
        for (When each : _when)
            if (each == when)
                return true;
        return false;
    }

    /** "In your turn" or "In your turn or in the battle". */
    public String getWhen() {
        return _when.length == 1 ? _when[0].getText() : _when[0].getText() + " or " + _when[1].getText().toLowerCase(Locale.ROOT);
    }

    /** The name in options: "vote_now". */
    public String getAction() {
        return name().toLowerCase(Locale.ROOT);
    }
}
