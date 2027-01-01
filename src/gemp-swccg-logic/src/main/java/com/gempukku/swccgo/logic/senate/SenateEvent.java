package com.gempukku.swccgo.logic.senate;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** One thing that happened in a debate, in order: what the page plays and the log lists. */
public final class SenateEvent {
    private final int _id;
    private final int _motion;
    private final String _type;
    private final String _seat;
    private final int _rancor;
    private final Map<String, Integer> _votes;
    private final Map<String, Integer> _force;
    private final Map<String, Integer> _wins;
    private ShownCard _card;
    private List<ShownCard> _cards;
    private boolean _onlyForSeat;
    private String _text;
    private final Map<String, Object> _extra = new LinkedHashMap<>();

    SenateEvent(int id, int motion, String type, String seat, int rancor, Map<String, Integer> votes, Map<String, Integer> force, Map<String, Integer> wins) {
        _id = id;
        _motion = motion;
        _type = type;
        _seat = seat;
        _rancor = rancor;
        _votes = votes;
        _force = force;
        _wins = wins;
    }

    public SenateEvent card(ShownCard card) {
        _card = card;
        return this;
    }

    public SenateEvent cards(List<ShownCard> cards) {
        _cards = List.copyOf(cards);
        return this;
    }

    /** The cards of this event are shown only to its player; everybody else is told how many there are. */
    public SenateEvent onlyForSeat() {
        _onlyForSeat = true;
        return this;
    }

    public SenateEvent text(String text) {
        _text = text;
        return this;
    }

    /** A further detail, such as "actor", "target", "line", "tone", "value", "parts", "success". */
    public SenateEvent with(String key, Object value) {
        _extra.put(key, value);
        return this;
    }

    public int getId() {
        return _id;
    }

    /** The number of the motion, from 1; 0 before the first. */
    public int getMotion() {
        return _motion;
    }

    public String getType() {
        return _type;
    }

    public String getSeat() {
        return _seat;
    }

    /** The rancor once this event was over; so are the next three. */
    public int getRancor() {
        return _rancor;
    }

    public Map<String, Integer> getVotes() {
        return _votes;
    }

    public Map<String, Integer> getForce() {
        return _force;
    }

    public Map<String, Integer> getWins() {
        return _wins;
    }

    public ShownCard getCard() {
        return _card;
    }

    public List<ShownCard> getCards() {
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
}
