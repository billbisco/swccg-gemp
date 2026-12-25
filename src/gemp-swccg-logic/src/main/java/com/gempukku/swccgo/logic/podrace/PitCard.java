package com.gempukku.swccgo.logic.podrace;

import java.util.Collection;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * The racing cards a racer may hold as pit cards at a Podrace table, with what each does there: the racing part of its
 * printed game text, at its printed cost.
 */
public enum PitCard {
    PIT_DROID("11_60", "Lose 1 Force", "Lose your top race destiny and draw another. Or use 1 Force: 'repair' your Podracer.", false),
    HIT_RACER("11_81", "Use 2 Force", "If the race totals are within 4, draw destiny. If it beats their Podracer's destiny number, it is 'damaged' and draws no race destiny next leg.", true),
    PIT_CREWS("11_84", null, "Draw destiny. If it beats their Podracer's destiny number, it is 'damaged'. Or use 1 Force: 'repair' your Podracer.", true),
    PODRACER_COLLISION("11_85", "Lose 1 Force", "One of their race destinies, at random, goes back to their hand.", true),
    START_YOUR_ENGINES("11_87", null, "Look at the top 3 cards of your Reserve Deck. Keep one on top; the others are lost.", true),
    TUSKEN_RAIDER("12_124", "Use 3 Force", "Draw destiny. If it is more than 3, the best race destiny they placed this leg goes back to their hand.", false),
    A_STEP_BACKWARD("11_30", null, "The top race destiny of both Podracers goes to the Used Pile.", true),
    LOSING_TRACK("11_37", null, "Draw destiny. If it beats their Podracer's destiny number, it is 'damaged'. Or use 1 Force: 'repair' your Podracer.", true),
    NECK_AND_NECK("11_38", "Lose 1 Force", "If the race totals are less than 4 apart, they draw no race destiny next leg.", true),
    PODRACE_PREP("11_39", null, "Instead of drawing race destiny, use a card from your hand.", true),
    TOO_CLOSE_FOR_COMFORT("11_40", null, "Cancels Hit Racer or Podracer Collision. You are asked when it is played on you.", true),
    EITHER_WAY_YOU_WIN("221_57", null, "Exchange a card in your hand with one of your race destinies. They may do the same.", true),
    PODRACER_BAY("11_45", null, "Exchange your top race destiny with the top card of your Lost Pile.", false);

    private static final Map<String, PitCard> BY_ID = new LinkedHashMap<>();

    static {
        for (PitCard card : values())
            BY_ID.put(card._blueprintId, card);
    }

    private final String _blueprintId;
    private final String _cost;
    private final String _text;
    private final boolean _interrupt;

    PitCard(String blueprintId, String cost, String text, boolean interrupt) {
        _blueprintId = blueprintId;
        _cost = cost;
        _text = text;
        _interrupt = interrupt;
    }

    /** The pit card with this blueprint id, or null for a card that is only a destiny at a Podrace table. */
    public static PitCard forBlueprint(String blueprintId) {
        return BY_ID.get(blueprintId);
    }

    public static Collection<PitCard> all() {
        return EnumSet.allOf(PitCard.class);
    }

    public String getBlueprintId() {
        return _blueprintId;
    }

    /** What it costs as it is usually played, or null when that is free. */
    public String getCost() {
        return _cost;
    }

    /** What it does at a Podrace table. */
    public String getText() {
        return _text;
    }

    /** Whether it goes to the Lost Pile once played, as the Lost Interrupts do; the others go to the Used Pile. */
    public boolean isLostWhenPlayed() {
        return _interrupt;
    }
}
