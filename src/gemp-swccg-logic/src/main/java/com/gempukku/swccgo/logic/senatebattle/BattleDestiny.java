package com.gempukku.swccgo.logic.senatebattle;

import com.gempukku.swccgo.game.PhysicalCard;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/** A battle destiny that has just been drawn and can still be changed. */
public final class BattleDestiny {
    /** One reason for the number: "Destiny" 4, "Ascertaining The Truth" -3. */
    public record Part(String label, int value) {
    }

    private final Delegation _side;
    private final PhysicalCard _card;
    private final List<Part> _parts = new CopyOnWriteArrayList<>();
    private volatile int _value;
    private volatile boolean _canceled;

    public BattleDestiny(Delegation side, PhysicalCard card, String label, int value) {
        _side = side;
        _card = card;
        _value = value;
        _parts.add(new Part(label, value));
    }

    /** Who has drawn it. */
    public Delegation getSide() {
        return _side;
    }

    /** The card, or null when there was none to draw. */
    public PhysicalCard getCard() {
        return _card;
    }

    public int getValue() {
        return _value;
    }

    public List<Part> getParts() {
        return _parts;
    }

    public void change(String label, int change) {
        int before = _value;
        _value = Math.max(0, _value + change);
        _parts.add(new Part(label, _value - before));
    }

    public boolean isCanceled() {
        return _canceled;
    }

    public void cancel(String label) {
        change(label, -_value);
        _canceled = true;
    }
}
