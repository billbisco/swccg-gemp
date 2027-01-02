package com.gempukku.swccgo.logic.asteroid;

/**
 * The cards that do something in an Asteroid Dogfight. Each does what it prints; the text here is the part of it that
 * matters in an asteroid field. Any other card in a deck is only its destiny number.
 */
public enum DogfightCard {
    ASTEROID_FIELD_LIGHT("4_81", 0, "Deploy it: every asteroid destiny is 1 higher, for both ships. Or return it to your Used Pile: drawn for asteroid destiny, it destroys the other ship."),
    ASTEROID_FIELD_DARK("4_155", 0, "Deploy it: every asteroid destiny is 1 higher, for both ships. Or return it to your Used Pile: drawn for asteroid destiny, it destroys the other ship."),

    SPACE_SLUG_LIGHT("4_6", 2, "Deploy on the Big One. In each of your battle phases it attacks the other ship: draw two destiny. More than that ship's power is a hit."),
    SPACE_SLUG_DARK("4_112", 2, "Deploy on the Big One. In each of your battle phases it attacks the other ship: draw two destiny. More than that ship's power is a hit."),
    SHOO_SHOO("4_59", 0, "With a droid aboard: cancel an attack of the Space Slug."),

    A_FEW_MANEUVERS("1_70", 0, "Your maneuver is +2 this turn, even just after a destiny was drawn against you."),
    DARK_MANEUVERS("1_241", 0, "Your maneuver is +2 this turn, even just after a destiny was drawn against you."),
    DIRECT_ASSAULT("7_87", 0, "Cancel Dark Maneuvers."),
    TOO_FAST("7_265", 0, "Cancel A Few Maneuvers."),
    SPECIAL_MODIFICATIONS("1_65", 1, "Deploy on your starship: maneuver +2 for the rest of the game."),

    STEADY_AIM("7_105", 0, "Before your weapon destiny is drawn: add 2, or add 4 and lose this card."),
    FLAWLESS_MARKSMANSHIP("7_250", 0, "Before your weapon destiny is drawn: add 2, or add 4 and lose this card."),
    DONT_TREAD_ON_ME("7_88", 0, "Add 1 to your just drawn weapon destiny."),
    SURFACE_DEFENSE("7_263", 0, "Add 1 to your just drawn weapon destiny."),
    HOLD_TOGETHER("1_85", 0, "When a weapon targets your ship: subtract 2 from its destiny."),
    STAY_SHARP("7_104", 0, "During your control phase, fire your weapon for free. Add 2 if Han is aboard."),
    ON_THE_LEADER("2_133", 0, "Add 1 to your weapon destiny this turn. Lose this card."),
    TALLON_ROLL("1_270", 0, "Each draws destiny. You add your power and maneuver, they add their power. The lower total loses 1 hull."),
    CORELLIAN_SLIP("2_47", 0, "The other ship's maneuver is -1 this turn. Or, against a Tallon Roll: add your maneuver and a pilot's ability to your total."),

    THEYD_BE_CRAZY("4_61", 1, "Add 2 to each destiny total against the other ship this turn."),
    TAKE_EVASIVE_ACTION("4_149", 1, "Subtract 3 from each asteroid destiny against you this turn. Lose this card."),

    BLUE_MILK("2_46", 0, "A player of your choice activates 1 Force: the top card of that Reserve Deck is gone from there."),
    EBB_OF_BATTLE("13_88", 0, "Activate 1 Force: the top card of your Reserve Deck is gone from there."),
    BROKEN_CONCENTRATION("4_118", 0, "Deploy on table. Once per turn, use 2 Force to put the top card of the other player's Force Pile on top of their Reserve Deck."),
    CLOSE_CALL("4_138", 0, "Cancel an asteroid destiny, and it is drawn again."),
    CLOSER("4_47", 0, "Cancel Close Call."),
    DEFENSIVE_FIRE("4_140", 0, "A random card from the other player's hand goes to their Used Pile, unseen.");

    private final String _blueprintId;
    private final int _force;
    private final String _text;

    DogfightCard(String blueprintId, int force, String text) {
        _blueprintId = blueprintId;
        _force = force;
        _text = text;
    }

    public String getBlueprintId() {
        return _blueprintId;
    }

    /** The Force it takes to play or deploy the card. */
    public int getForce() {
        return _force;
    }

    /** What it does in an asteroid field, in words for players. */
    public String getText() {
        return _text;
    }

    public boolean isAsteroidField() {
        return this == ASTEROID_FIELD_LIGHT || this == ASTEROID_FIELD_DARK;
    }

    public boolean isSpaceSlug() {
        return this == SPACE_SLUG_LIGHT || this == SPACE_SLUG_DARK;
    }

    /** What the card with this blueprint id does, or null for one that is only its destiny number. */
    public static DogfightCard forBlueprint(String blueprintId) {
        for (DogfightCard card : values())
            if (card._blueprintId.equals(blueprintId))
                return card;
        return null;
    }
}
