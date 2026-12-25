package com.gempukku.swccgo.logic.podrace;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * One thing that happened in a Podrace, in order: what the race page animates and the race log lists.
 */
public final class PodraceEvent {
    private final int _id;
    private final int _leg;
    private final String _type;
    private final String _seat;
    private final Map<String, Float> _totals;
    private final Map<String, Integer> _force;
    private String _target;
    private PodraceShownCard _card;
    private List<PodraceShownCard> _cards;
    private boolean _onlyForSeat;
    private String _text;
    private final Map<String, Object> _extra = new LinkedHashMap<>();

    PodraceEvent(int id, int leg, String type, String seat, Map<String, Float> totals, Map<String, Integer> force) {
        _id = id;
        _leg = leg;
        _type = type;
        _seat = seat;
        _totals = totals;
        _force = force;
    }

    public PodraceEvent target(String seat) {
        _target = seat;
        return this;
    }

    public PodraceEvent card(PodraceShownCard card) {
        _card = card;
        return this;
    }

    public PodraceEvent cards(List<PodraceShownCard> cards) {
        _cards = List.copyOf(cards);
        return this;
    }

    /** The cards of this event are shown only to its racer; everybody else is told how many there are. */
    public PodraceEvent onlyForSeat() {
        _onlyForSeat = true;
        return this;
    }

    public PodraceEvent text(String text) {
        _text = text;
        return this;
    }

    /** A further detail: "value", "need", "success", "amount", "to", "means", "mood". */
    public PodraceEvent with(String key, Object value) {
        _extra.put(key, value);
        return this;
    }

    public int getId() {
        return _id;
    }

    public int getLeg() {
        return _leg;
    }

    public String getType() {
        return _type;
    }

    public String getSeat() {
        return _seat;
    }

    public String getTarget() {
        return _target;
    }

    public PodraceShownCard getCard() {
        return _card;
    }

    public List<PodraceShownCard> getCards() {
        return _cards;
    }

    public boolean isOnlyForSeat() {
        return _onlyForSeat;
    }

    public String getText() {
        return _text;
    }

    public Map<String, Object> getExtra() {
        return _extra;
    }

    /** Both race totals once this event was over. */
    public Map<String, Float> getTotals() {
        return _totals;
    }

    /** Both Force Piles once this event was over. */
    public Map<String, Integer> getForce() {
        return _force;
    }
}
