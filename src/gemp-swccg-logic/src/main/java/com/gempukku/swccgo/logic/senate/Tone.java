package com.gempukku.swccgo.logic.senate;

/** How a delegate speaks. */
public enum Tone {
    /** Politics, and hardly any rancor. */
    CASE("case", "Make the case"),
    /** Politics and a destiny, which also goes to the rancor. */
    THUNDER("thunder", "Thunder"),
    /** Against one delegate of the other side, who answers with a comeback. */
    ACCUSE("accuse", "Accuse");

    private final String _id;
    private final String _name;

    Tone(String id, String name) {
        _id = id;
        _name = name;
    }

    public String getId() {
        return _id;
    }

    public String getName() {
        return _name;
    }
}
