package com.gempukku.swccgo.logic.senatebattle;

/** What a motion is about, besides the agendas on the cards. Politicians have a conscience on one or two of these. */
public enum Issue {
    CREATURE_RIGHTS("Creature rights"),
    SCIENCE("Science"),
    SPORT("Sport"),
    PUBLIC_MORALS("Public morals"),
    LABOR("Labor"),
    DEFENSE("Defense"),
    TRADITION("Tradition"),
    INFRASTRUCTURE("Infrastructure"),
    HEALTH("Health");

    private final String _name;

    Issue(String name) {
        _name = name;
    }

    public String getName() {
        return _name;
    }
}
