package com.gempukku.swccgo.logic.senate;

import java.util.HashMap;
import java.util.Map;

/**
 * The cards that are played in a debate, and what they do there: the words on the card brought to a war of words. Both
 * sides have the same kinds of tools, with the cards each side has.
 */
public enum Tactic {
    // ---- Light Side: when they speak
    BASELESS_ACCUSATIONS("12_56", When.SPEECH, 1, true, "The speaker's politics and agenda count for nothing in this speech."),
    ARE_YOU_BRAIN_DEAD("12_55", When.SPEECH, 0, true, "Heckle: draw destiny and subtract it from the speech. The rancor rises by 2."),
    MY_LOYAL_BODYGUARD("12_63", When.ACCUSED, 0, true, "An accusation against you comes to nothing."),
    // ---- Light Side: when you have drawn destiny
    MINDFUL_OF_THE_FUTURE("12_62", When.DRAWN, 0, true, "Put the destiny you have just drawn aside and draw another."),
    STAY_HERE_WHERE_ITS_SAFE("12_70", When.TURN_OR_DRAWN, 0, true, "Draw destiny: the rancor falls by that much."),
    // ---- Light Side: in your turn
    CORUSCANT_GUARD_LIGHT("12_3", When.TURN, 1, false, "Add 2 to your next speech."),
    SPEAK_WITH_THE_JEDI_COUNCIL("12_69", When.TURN, 1, true, "Add 3 to your next speech."),
    IVE_DECIDED_TO_GO_BACK("12_60", When.TURN, 1, true, "One of your delegates may speak again on this motion."),
    MIGHT_OF_THE_REPUBLIC("12_61", When.TURN, 0, true, "Take a delegate into hand from your Reserve Deck."),
    NEW_LEADERSHIP_IS_NEEDED("12_64", When.TURN, 0, true, "While you are behind: one of your delegates leaves the floor, and one of theirs with it. Not the leaders."),
    VOTE_NOW_LIGHT("12_71", When.TURN, 2, true, "The debate ends and the vote is called. Only when both sides have spoken twice."),
    ALTER_LIGHT("12_54", When.TURN, 1, true, "Repeal one of their laws with a destiny of 4 or less."),
    CONTROL_LIGHT("12_57", When.TURN, 0, true, "The rancor falls by 2."),
    WE_WISH_TO_BOARD_AT_ONCE("12_72", When.TURN, 1, true, "Draw 2 cards."),
    SENATE_HOVERCAM_LIGHT("14_35", When.TURN, 1, false, "The camera is on you: each of your speeches on this motion is worth 1 more."),
    A_TRAGEDY_HAS_OCCURRED("12_37", When.TURN, 0, false, "While you are behind: 3 votes for you, and the rancor rises by 2."),
    MACE_WINDU("12_13", When.TURN, 2, false, "The Jedi are watching: the other side may not thunder until the vote."),
    KI_ADI_MUNDI("12_10", When.TURN, 1, false, "The rancor falls by 4."),
    SENSE_LIGHT("12_68", When.CANCEL, 0, true, "Cancel an Interrupt they have just played with a destiny of 4 or less."),

    // ---- Dark Side: when they speak
    LITTLE_REAL_POWER("12_151", When.SPEECH, 1, true, "The speaker's politics and agenda count for nothing in this speech."),
    KILL_THEM_IMMEDIATELY("12_149", When.SPEECH, 0, true, "Heckle: draw destiny and subtract it from the speech. The rancor rises by 2."),
    TC_14("12_119", When.ACCUSED, 0, false, "A polite protocol droid answers for you: an accusation against you comes to nothing."),
    // ---- Dark Side: when you have drawn destiny
    MASTERFUL_MOVE("12_152", When.DRAWN, 0, true, "Put the destiny you have just drawn aside and draw another."),
    DROP("12_132", When.DRAWN, 0, false, "The destiny you have just drawn does not raise the rancor."),
    // ---- Dark Side: in your turn
    CORUSCANT_GUARD_DARK("12_100", When.TURN, 1, false, "Add 2 to your next speech."),
    WIPE_THEM_OUT("12_143", When.TURN, 1, false, "Add 4 to your next speech. The rancor rises by 1."),
    SQUABBLING_DELEGATES("12_159", When.TURN, 1, true, "One of your delegates may speak again on this motion."),
    NEIMOIDIAN_ADVISOR("12_154", When.TURN, 0, true, "Take a delegate into hand from your Reserve Deck."),
    THE_POINT_IS_CONCEDED("12_160", When.TURN, 0, true, "While you are behind: one of your delegates leaves the floor, and one of theirs with it. Not the leaders."),
    VOTE_NOW_DARK("12_162", When.TURN, 2, true, "The debate ends and the vote is called. Only when both sides have spoken twice."),
    ALTER_DARK("12_145", When.TURN, 1, true, "Repeal one of their laws with a destiny of 4 or less."),
    CONTROL_DARK("12_146", When.TURN, 0, true, "The rancor falls by 2."),
    WE_MUST_ACCELERATE_OUR_PLANS("12_163", When.TURN, 1, true, "Draw 2 cards."),
    SENATE_HOVERCAM_DARK("14_100", When.TURN, 1, false, "The camera is on you: each of your speeches on this motion is worth 1 more."),
    NO_CIVILITY_ONLY_POLITICS("12_155", When.TURN, 0, true, "Add 1 to your next speech for every 3 rancor."),
    ON_THE_PAYROLL("12_156", When.TURN, 2, true, "One of their delegates who has not spoken, not the leader, has been bought: you get their politics in votes, and they sit this motion out."),
    THE_PHANTOM_MENACE("12_139", When.TURN, 1, false, "From the shadows, the rancor rises by 3."),
    NUTE_GUNRAY("12_112", When.TURN, 1, false, "The other side's next speech raises the rancor by 3 more."),
    DARTH_SIDIOUS("14_78", When.TURN, 3, false, "\"I will make it legal.\" 1 vote for you for every 2 rancor."),
    KEDER_THE_BLACK("12_109", When.TURN, 2, false, "An assassin: draw destiny. If it is higher than the politics of one of their delegates, not the leader, that delegate is lost."),
    SENSE_DARK("12_157", When.CANCEL, 0, true, "Cancel an Interrupt they have just played with a destiny of 4 or less.");

    /** When a card can be played. */
    public enum When {
        TURN("In your turn"), SPEECH("When they speak"), ACCUSED("When you are accused"), DRAWN("When you have drawn destiny"),
        TURN_OR_DRAWN("In your turn, or when you have drawn destiny"), CANCEL("When they play an Interrupt");

        private final String _text;

        When(String text) {
            _text = text;
        }

        public String getText() {
            return _text;
        }
    }

    private static final Map<String, Tactic> BY_BLUEPRINT = new HashMap<>();

    static {
        for (Tactic tactic : values())
            BY_BLUEPRINT.put(tactic._blueprintId, tactic);
    }

    private final String _blueprintId;
    private final When _when;
    private final int _force;
    private final boolean _interrupt;
    private final String _text;

    Tactic(String blueprintId, When when, int force, boolean interrupt, String text) {
        _blueprintId = blueprintId;
        _when = when;
        _force = force;
        _interrupt = interrupt;
        _text = text;
    }

    /** The tactic with this blueprint id, or null. */
    public static Tactic forBlueprint(String blueprintId) {
        return BY_BLUEPRINT.get(blueprintId);
    }

    public String getBlueprintId() {
        return _blueprintId;
    }

    public When getWhen() {
        return _when;
    }

    public boolean isFor(When when) {
        return _when == when || (_when == When.TURN_OR_DRAWN && (when == When.TURN || when == When.DRAWN));
    }

    /** The Force it takes to play it. */
    public int getForce() {
        return _force;
    }

    /** "Use 2 Force", or null when it is free. */
    public String getCost() {
        return _force == 0 ? null : "Use " + _force + " Force";
    }

    /** Interrupts can be canceled with Sense. */
    public boolean isInterrupt() {
        return _interrupt;
    }

    /** What it does in a debate. */
    public String getText() {
        return _text;
    }

    /** For the AI and the script: "SENSE" for both Sense cards. */
    public String getAction() {
        return name().toLowerCase(java.util.Locale.ROOT);
    }
}
