package com.gempukku.swccgo.logic.senatebattle;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** One thing that happened in a Senate Battle, in order: what the page plays and the log lists. */
public final class SenateBattleEvent {
    private final int _id;
    private final int _motion;
    private final String _type;
    private final String _seat;
    private final Map<String, SideState> _state;
    private ShownCard _card;
    private List<ShownCard> _cards;
    private boolean _onlyForSeat;
    private String _text;
    private final Map<String, Object> _extra = new LinkedHashMap<>();

    SenateBattleEvent(int id, int motion, String type, String seat, Map<String, SideState> state) {
        _id = id;
        _motion = motion;
        _type = type;
        _seat = seat;
        _state = state;
    }

    public SenateBattleEvent card(ShownCard card) {
        _card = card;
        return this;
    }

    public SenateBattleEvent cards(List<ShownCard> cards) {
        _cards = List.copyOf(cards);
        return this;
    }

    /** The cards of this event are shown only to its player; everybody else is told how many there are. */
    public SenateBattleEvent onlyForSeat() {
        _onlyForSeat = true;
        return this;
    }

    public SenateBattleEvent text(String text) {
        _text = text;
        return this;
    }

    /** A further detail, such as "actor", "target", "line", "value", "parts", "success". */
    public SenateBattleEvent with(String key, Object value) {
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

    /** How each side stood once this event was over, by seat. */
    public Map<String, SideState> getState() {
        return _state;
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
