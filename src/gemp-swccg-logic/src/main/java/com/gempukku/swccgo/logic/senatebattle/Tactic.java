package com.gempukku.swccgo.logic.senatebattle;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/** The cards besides the politicians, and what they do in a Senate Battle. Most exist on both sides under different titles. */
public enum Tactic {
    // ---- in your turn
    VOTE_NOW("12_71", "12_162", Kind.INTERRUPT, 0, "Draw destiny. If it is more than 2, draw up to X cards, 4 at most. X = your politics minus theirs.", When.TURN),
    MIGHT("12_61", "12_159", Kind.INTERRUPT, 1, "Retrieve 1 damage for each of your politicians at the Senate, OR take a politician into hand from your Reserve Deck; reshuffle.", When.TURN),
    LEADERSHIP("12_64", "12_160", Kind.INTERRUPT, 0, "If you have a senate majority, activate 1 Force, OR if they have one: place a senator of yours in your Used Pile and one of theirs in theirs.", When.TURN),
    ACCUSATIONS("12_56", "12_151", Kind.INTERRUPT, 1, "A politician of theirs has politics 0 and no game text on this motion.", When.TURN, When.BATTLE),
    CREDITS("12_42", null, Kind.EFFECT, 0, "Bribe: a senator of theirs that shares an agenda with one of yours crosses the floor. Use Force equal to its politics.", When.TURN),
    PAYROLL(null, "12_156", Kind.INTERRUPT, 2, "A senator of theirs that shares an agenda with one of yours: yours gets its politics, and it has 0.", When.TURN),
    SECURITY_CONTROL("12_47", null, Kind.TABLE, 1, "Your politicians are forfeit +2 for the rest of the game.", When.TURN),
    KEDER(null, "12_109", Kind.CHARACTER, 1, "Draw destiny. If destiny +1 is more than the politics of a senator of theirs, that senator is lost.", When.TURN),
    HOVERCAM("14_35", "14_100", Kind.TABLE, 1, "When a motion begins while you have a senate majority, activate 2 more Force.", When.TURN),
    BOARD("12_72", "12_133", Kind.INTERRUPT, 0, "Draw 2 cards.", When.TURN),
    ALTER("12_54", "12_145", Kind.INTERRUPT, 0, "Draw destiny. If it is less than the ability of your best politician, an Effect of theirs is lost.", When.TURN),
    // ---- Political Effects: they wait on the table until a senator from hand is placed on them
    SUBTRACT("12_40", "12_127", Kind.POLITICAL, 0, "Once, place a senator here from hand to subtract 3 from a battle destiny just drawn.", When.TURN),
    ADD("12_48", "12_138", Kind.POLITICAL, 0, "Once, place a senator here from hand to add 3 to a battle destiny just drawn.", When.TURN),
    OUTRAGE("12_45", "12_142", Kind.POLITICAL, 0, "Once, place a senator here from hand to stop one of yours from being lobbied or bribed.", When.TURN),
    DEFER("12_43", "12_137", Kind.POLITICAL, 0, "Once, place a senator here from hand during the battle: 2 more damage if you win it.", When.TURN),
    // ---- in the battle
    GO_BACK("12_60", "12_155", Kind.INTERRUPT, 0, "Take a senator of yours back into hand, even one who has crossed the floor, OR during the battle: one of yours is politics 0, and you draw one more battle destiny.", When.TURN, When.BATTLE),
    STAY_HERE("12_70", null, Kind.INTERRUPT, 1, "One of yours with a peace or order agenda: draw destiny X. Politics +X, and attrition against you is X lower.", When.BATTLE),
    WIPE_THEM_OUT(null, "12_143", Kind.EFFECT, 1, "Draw one more battle destiny.", When.BATTLE),
    BODYGUARD("12_63", null, Kind.INTERRUPT, 1, "Draw one more battle destiny.", When.BATTLE),
    // ---- when a battle destiny has just been drawn
    REDRAW("12_62", "12_152", Kind.INTERRUPT, 0, "Put a battle destiny you have just drawn aside and draw another.", When.DRAWN),
    // ---- in the damage segment
    LEAVING("12_50", "12_136", Kind.EFFECT, 1, "When nobody of yours can be forfeited any more: cancel all remaining battle damage. Out of play.", When.DAMAGE),
    BRAIN_DEAD("12_55", null, Kind.INTERRUPT, 0, "In a battle you have lost: the senator you have just forfeited goes to your Used Pile, and 3 damage is canceled.", When.DAMAGE),
    // ---- when they play an Interrupt
    SENSE("12_68", "12_157", Kind.INTERRUPT, 0, "Draw destiny. If it is less than the ability of your best politician, an Interrupt they have just played is canceled.", When.RESPONSE);

    /** When a card can be played. */
    public enum When {
        TURN("In your turn"), BATTLE("In the battle"), DRAWN("When you have drawn battle destiny"), DAMAGE("In the damage segment"), RESPONSE("When they play an Interrupt");

        private final String _text;

        When(String text) {
            _text = text;
        }

        public String getText() {
            return _text;
        }
    }

    /** What kind of card it is here. */
    public enum Kind {
        /** Can be canceled with Sense; none are played in a filibuster. */
        INTERRUPT,
        /** Used at once. */
        EFFECT, CHARACTER,
        /** Stays on the table and works all the time. */
        TABLE,
        /** Stays on the table and is used once. */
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
    private final String _text;
    private final When[] _when;

    Tactic(String light, String dark, Kind kind, int force, String text, When... when) {
        _light = light;
        _dark = dark;
        _kind = kind;
        _force = force;
        _text = text;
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
        return _kind == Kind.TABLE || _kind == Kind.POLITICAL;
    }

    /** The Force it takes to play it, before any twist; a bribe costs more, see its text. */
    public int getForce() {
        return _force;
    }

    public String getText() {
        return _text;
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
