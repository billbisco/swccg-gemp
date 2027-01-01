package com.gempukku.swccgo.logic.lightsaber;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * One thing that happened in a lightsaber match, in order: what the page animates and the log lists.
 */
public final class DuelEvent {
    private final int _id;
    private final int _round;
    private final int _exchange;
    private final String _type;
    private final String _seat;
    private final Map<String, Float> _totals;
    private final Map<String, Integer> _force;
    private final Map<String, Integer> _rounds;
    private String _target;
    private DuelShownCard _card;
    private List<DuelShownCard> _cards;
    private boolean _onlyForSeat;
    private String _text;
    private final Map<String, Object> _extra = new LinkedHashMap<>();

    DuelEvent(int id, int round, int exchange, String type, String seat, Map<String, Float> totals, Map<String, Integer> force, Map<String, Integer> rounds) {
        _id = id;
        _round = round;
        _exchange = exchange;
        _type = type;
        _seat = seat;
        _totals = totals;
        _force = force;
        _rounds = rounds;
    }

    public DuelEvent target(String seat) {
        _target = seat;
        return this;
    }

    public DuelEvent card(DuelShownCard card) {
        _card = card;
        return this;
    }

    public DuelEvent cards(List<DuelShownCard> cards) {
        _cards = List.copyOf(cards);
        return this;
    }

    /** The cards of this event are shown only to its duelist; everybody else is told how many there are. */
    public DuelEvent onlyForSeat() {
        _onlyForSeat = true;
        return this;
    }

    public DuelEvent text(String text) {
        _text = text;
        return this;
    }

    /** A further detail: "value", "need", "success", "amount", "kind", "mood". */
    public DuelEvent with(String key, Object value) {
        _extra.put(key, value);
        return this;
    }

    public int getId() {
        return _id;
    }

    public int getRound() {
        return _round;
    }

    public int getExchange() {
        return _exchange;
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

    public DuelShownCard getCard() {
        return _card;
    }

    public List<DuelShownCard> getCards() {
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

    /** Both totals once this event was over. */
    public Map<String, Float> getTotals() {
        return _totals;
    }

    /** Both Force Piles once this event was over. */
    public Map<String, Integer> getForce() {
        return _force;
    }

    /** The rounds each has won once this event was over. */
    public Map<String, Integer> getRounds() {
        return _rounds;
    }
}
