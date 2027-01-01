package com.gempukku.swccgo.logic.asteroid;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** One thing that happened in a dogfight, in order: what the page animates and the log lists. */
public final class AsteroidEvent {
    private final int _id;
    private final int _turn;
    private final String _type;
    private final String _seat;
    private final int _sectors;
    private final Map<String, Integer> _hull;
    private final Map<String, Integer> _force;
    private ShownCard _card;
    private boolean _onlyForSeat;
    private String _text;
    private String _ownText;
    private final Map<String, Object> _extra = new LinkedHashMap<>();

    AsteroidEvent(int id, int turn, String type, String seat, int sectors, Map<String, Integer> hull, Map<String, Integer> force) {
        _id = id;
        _turn = turn;
        _type = type;
        _seat = seat;
        _sectors = sectors;
        _hull = hull;
        _force = force;
    }

    public AsteroidEvent card(ShownCard card) {
        _card = card;
        return this;
    }

    /** The card of this event is shown only to its player. */
    public AsteroidEvent onlyForSeat() {
        _onlyForSeat = true;
        return this;
    }

    public AsteroidEvent text(String text) {
        _text = text;
        return this;
    }

    /** The same in words that name the card, for its player only. */
    public AsteroidEvent ownText(String text) {
        _ownText = text;
        return this;
    }

    public AsteroidEvent with(String key, Object value) {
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

    public int getSectors() {
        return _sectors;
    }

    public ShownCard getCard() {
        return _card;
    }

    public boolean isOnlyForSeat() {
        return _onlyForSeat;
    }

    public String getText() {
        return _text;
    }

    public String getOwnText() {
        return _ownText != null ? _ownText : _text;
    }

    public Map<String, Object> getExtra() {
        return _extra;
    }

    /** Both hulls once this event was over. */
    public Map<String, Integer> getHull() {
        return _hull;
    }

    /** Both Force Piles once this event was over. */
    public Map<String, Integer> getForce() {
        return _force;
    }
}
