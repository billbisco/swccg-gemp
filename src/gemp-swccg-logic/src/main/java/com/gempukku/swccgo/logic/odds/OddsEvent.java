package com.gempukku.swccgo.logic.odds;

import com.gempukku.swccgo.logic.asteroid.ShownCard;

import java.util.LinkedHashMap;
import java.util.Map;

/** One thing that happened, in order: what the page plays and the log lists. */
public final class OddsEvent {
    private final int _id;
    private final int _turn;
    private final String _type;
    private final String _seat;
    private final Map<String, Integer> _life;
    private final Map<String, Integer> _force;
    private final Map<String, Integer> _totals;
    private ShownCard _card;
    private String _text;
    private final Map<String, Object> _extra = new LinkedHashMap<>();

    OddsEvent(int id, int turn, String type, String seat, Map<String, Integer> life, Map<String, Integer> force, Map<String, Integer> totals) {
        _id = id;
        _turn = turn;
        _type = type;
        _seat = seat;
        _life = life;
        _force = force;
        _totals = totals;
    }

    public OddsEvent card(ShownCard card) {
        _card = card;
        return this;
    }

    public OddsEvent text(String text) {
        _text = text;
        return this;
    }

    public OddsEvent with(String key, Object value) {
        _extra.put(key, value);
        return this;
    }

    public int getId() {
        return _id;
    }

    public int getTurn() {
        return _turn;
    }

    public String getType() {
        return _type;
    }

    public String getSeat() {
        return _seat;
    }

    public ShownCard getCard() {
        return _card;
    }

    public String getText() {
        return _text;
    }

    public Map<String, Object> getExtra() {
        return _extra;
    }

    /** Both players' Life Force once this event was over. */
    public Map<String, Integer> getLife() {
        return _life;
    }

    /** Both Force Piles once this event was over. */
    public Map<String, Integer> getForce() {
        return _force;
    }

    /** Both insert totals once this event was over. */
    public Map<String, Integer> getTotals() {
        return _totals;
    }
}
