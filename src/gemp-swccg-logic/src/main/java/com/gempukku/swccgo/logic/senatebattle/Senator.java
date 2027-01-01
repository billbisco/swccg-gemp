package com.gempukku.swccgo.logic.senatebattle;

import com.gempukku.swccgo.game.PhysicalCard;

/** A politician at the Senate. */
public final class Senator {
    private final PhysicalCard _card;
    private final Politician _politician;
    private final boolean _leader;
    private volatile boolean _whipped;
    private volatile boolean _crossed;
    private volatile boolean _discredited;
    private volatile boolean _bought;
    private volatile boolean _textUsed;
    private volatile int _change;
    private volatile int _immunity;

    public Senator(PhysicalCard card, Politician politician, boolean leader) {
        _card = card;
        _politician = politician;
        _leader = leader;
    }

    public PhysicalCard getCard() {
        return _card;
    }

    public int getCardId() {
        return _card.getCardId();
    }

    public Politician getPolitician() {
        return _politician;
    }

    public String getName() {
        return _politician.getName();
    }

    public boolean isLeader() {
        return _leader;
    }

    public boolean is(Politician politician) {
        return _politician == politician;
    }

    /** Whether the leader has made sure this one stays. */
    public boolean isWhipped() {
        return _whipped;
    }

    public void setWhipped(boolean whipped) {
        _whipped = whipped;
    }

    /** Whether this one counts for the other side on this motion. */
    public boolean hasCrossed() {
        return _crossed;
    }

    public void setCrossed(boolean crossed) {
        _crossed = crossed;
    }

    /** Whether this one has politics 0 and no game text on this motion. */
    public boolean isDiscredited() {
        return _discredited;
    }

    public void setDiscredited() {
        _discredited = true;
    }

    /** Whether this one has politics 0 on this motion. */
    public boolean isSilenced() {
        return _discredited || _bought;
    }

    public void setSilenced() {
        _bought = true;
    }

    /** Whether a game text that works once a motion has been used. */
    public boolean isTextUsed() {
        return _textUsed;
    }

    public void setTextUsed() {
        _textUsed = true;
    }

    /** Immune to attrition of less than this, from a card on this motion. */
    public int getImmunity() {
        return _immunity;
    }

    public void setImmunity(int immunity) {
        _immunity = Math.max(_immunity, immunity);
    }

    /** What cards and game texts have added to the politics on this motion. */
    public int getChange() {
        return _change;
    }

    public void addChange(int change) {
        _change += change;
    }

    /** The motion is over: this one is home again and as printed. */
    void newMotion() {
        _whipped = false;
        _crossed = false;
        _discredited = false;
        _bought = false;
        _textUsed = false;
        _change = 0;
        _immunity = 0;
    }
}
