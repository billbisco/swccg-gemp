package com.gempukku.swccgo.logic.lightsaber;

/** The three ways to win a round. */
public enum Attack {
    /** Two weapon destiny against the defense value; only the attacker can win. */
    STRIKE("strike", "Strike"),
    /** Each draws two destiny; the higher total wins. */
    COMBAT("combat", "Lightsaber combat"),
    /** Each draws two destiny and adds power or ability, whichever is higher; the higher total wins. */
    DUEL("duel", "Duel");

    private final String _id;
    private final String _name;

    Attack(String id, String name) {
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
