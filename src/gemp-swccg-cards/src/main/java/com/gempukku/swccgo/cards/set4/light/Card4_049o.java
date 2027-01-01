package com.gempukku.swccgo.cards.set4.light;

import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.logic.effects.choose.TakeCardIntoHandFromLostPileEffect;
import com.gempukku.swccgo.logic.timing.Action;
import com.gempukku.swccgo.logic.timing.StandardEffect;

import java.time.LocalDate;

/**
 * Set: Dagobah
 * Title: Effective Repairs
 * Text state: o (as printed; docs/legacy-versions.md "Text states")
 * <p>
 * As printed the LOST function searches your Lost Pile and takes one Effect, Utinni Effect, Mobile Effect or
 * Immediate Effect into hand: it is not Force retrieval, and no other kind of Effect may be taken. Decipher's
 * Glossary Supplement (29 January 2002) changed it to "retrieve into hand one Effect of any kind" (the current
 * card, Card4_049).
 */
public class Card4_049o extends Card4_049 {
    public Card4_049o() {
        super();
        setGameText("USED: Cancel Limited Resources. LOST: Use 3 Force to search your Lost Pile and take one Effect, Utinni Effect, Mobile Effect or Immediate Effect into hand.");
        setTextState(new TextState("4_49", "Printed",
                "Dagobah printing (Decipher, April 1997)",
                LocalDate.of(1997, 4, 1), LocalDate.of(2002, 1, 29)));
    }

    @Override
    protected String getTakeEffectText() {
        return "Take Effect into hand from Lost Pile";
    }

    @Override
    protected String getTakeEffectMsg() {
        return "Take an Effect, Utinni Effect, Mobile Effect or Immediate Effect into hand from Lost Pile";
    }

    @Override
    protected StandardEffect getTakeEffectIntoHandEffect(Action action, String playerId) {
        return new TakeCardIntoHandFromLostPileEffect(action, playerId,
                Filters.or(Filters.Effect, Filters.Utinni_Effect, Filters.Mobile_Effect, Filters.Immediate_Effect), false);
    }
}
