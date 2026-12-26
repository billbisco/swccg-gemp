package com.gempukku.swccgo.logic.senate;

import com.gempukku.swccgo.game.PhysicalCard;

/** A politician on the floor of the Senate. */
public final class Delegate {
    private final PhysicalCard _card;
    private final Politician _politician;
    private final boolean _leader;
    private volatile boolean _spoken;
    private volatile boolean _shamed;

    public Delegate(PhysicalCard card, Politician politician, boolean leader) {
        _card = card;
        _politician = politician;
        _leader = leader;
    }

    public PhysicalCard getCard() {
        return _card;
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

    /** Whether this delegate has spoken on the motion on the floor. */
    public boolean hasSpoken() {
        return _spoken;
    }

    public void setSpoken(boolean spoken) {
        _spoken = spoken;
    }

    /** Whether this delegate has to sit out the rest of the motion. */
    public boolean isShamed() {
        return _shamed;
    }

    public void setShamed(boolean shamed) {
        _shamed = shamed;
    }

    public boolean canSpeak() {
        return !_spoken && !_shamed;
    }

    public boolean has(Perk perk) {
        return _politician.getPerk() == perk;
    }
}
