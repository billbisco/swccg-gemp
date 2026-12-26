package com.gempukku.swccgo.logic.senatebattle;

import com.gempukku.swccgo.game.PhysicalCard;

/** An Effect that stays on the table. */
public final class EffectOnTable {
    private final PhysicalCard _card;
    private final Tactic _tactic;
    private volatile PhysicalCard _senator;

    public EffectOnTable(PhysicalCard card, Tactic tactic) {
        _card = card;
        _tactic = tactic;
    }

    public PhysicalCard getCard() {
        return _card;
    }

    public Tactic getTactic() {
        return _tactic;
    }

    /** The politician placed on it, or null. */
    public PhysicalCard getSenator() {
        return _senator;
    }

    public void setSenator(PhysicalCard senator) {
        _senator = senator;
    }

    /** Whether a Political Effect has done what it does. */
    public boolean isUsed() {
        return _senator != null;
    }
}
