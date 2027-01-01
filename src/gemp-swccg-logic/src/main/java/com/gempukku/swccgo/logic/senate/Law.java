package com.gempukku.swccgo.logic.senate;

/** What a motion does for the side that proposed it, from the time it is carried until the end of the match. */
public enum Law {
    FUNDS("You activate 1 more Force before each motion."),
    INTELLIGENCE("Before each motion you look at the top 4 cards of your Reserve Deck."),
    APPEAL("Once each motion you may redraw your destiny."),
    TAX("The other side activates 1 less Force before each motion."),
    WHIPS("Add 2 to your roll call."),
    STAFF("You draw 1 more card before each motion."),
    MORALE("Each case you make is worth 1 more."),
    EXPRESS("Your delegates take 1 less Force to join.");

    private final String _text;

    Law(String text) {
        _text = text;
    }

    public String getText() {
        return _text;
    }
}
