package com.gempukku.swccgo.logic.senate;

/** Something special about the debate on one motion. */
public enum HouseRule {
    NONE("", ""),
    TELEVISED("Live on the HoloNet", "Thunder is worth 1 more vote."),
    CLOSED("Closed session", "No cards may be played against a speech."),
    PACKED("Packed chamber", "Each side draws 2 destiny for the roll call."),
    LULLED("After lunch", "Making the case raises no rancor.");

    private final String _name;
    private final String _text;

    HouseRule(String name, String text) {
        _name = name;
        _text = text;
    }

    public String getName() {
        return _name;
    }

    public String getText() {
        return _text;
    }
}
