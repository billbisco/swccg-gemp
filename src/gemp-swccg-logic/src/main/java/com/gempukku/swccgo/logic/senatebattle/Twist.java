package com.gempukku.swccgo.logic.senatebattle;

/** What is different while one motion is debated. */
public enum Twist {
    NONE("", ""),
    FEEDING_TIME("Feeding time", "After the battle, the senator with the lowest politics on the losing side is eaten. Leaders are too tough."),
    POWER_LOSS("Power loss", "Both sides activate 3 less Force."),
    NUMBERS_BANNED("Numbers are banned", "Every battle destiny counts as 3, whatever is drawn."),
    PHOTO_FINISH("Photo finish", "Both sides draw one more battle destiny."),
    MAINTENANCE("Maintenance", "Before the turns, each side uses 1 Force for each of its senators besides the leader, or the senator goes back to hand."),
    HIGH_STAKES("High stakes", "The winner deals 3 more damage."),
    FILIBUSTER("Filibuster", "No Interrupts during the battle."),
    FREE_VOTE("Free vote", "Whips do not work."),
    OPEN_BAR("Open bar", "Both sides draw 2 more cards."),
    LEADERS_DEBATE("Leaders' debate", "The leaders are politics +3."),
    LANDSLIDE("Landslide", "Attrition is doubled."),
    RECOUNT("Recount", "The side that is behind at the roll call draws one more battle destiny."),
    SPENDING_LIMIT("Spending limit", "Everything that costs Force costs 1 more, except deploying."),
    OPEN_LOBBY("Open lobby", "Lobbying is free, and each side may do it twice.");

    private final String _name;
    private final String _text;

    Twist(String name, String text) {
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
