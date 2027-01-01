package com.gempukku.swccgo.cards.set3.dark;

import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.logic.effects.ForfeitCardFromTableEffect;
import com.gempukku.swccgo.logic.timing.Action;
import com.gempukku.swccgo.logic.timing.StandardEffect;

import java.time.LocalDate;

/**
 * Set: Hoth
 * Title: Self-Destruct Mechanism
 * Text state: o (as printed; docs/legacy-versions.md "Text states")
 * <p>
 * As printed the droid is sacrificed by being forfeited, so its forfeit value also satisfies battle damage and it
 * must be a droid in the battle that may be forfeited. Decipher's errata changed it to "lose a droid" (the current
 * card, Card3_134). Re-targeting a weapon plays as the current card.
 */
public class Card3_134o extends Card3_134 {
    public Card3_134o() {
        super();
        setLore("''Fraid there's not much left...I didn't hit it that hard; it musta had a self-destruct.'");
        setGameText("Sacrifice (forfeit) a droid to cancel all attrition against you at same site this turn. OR Re-target an opponent's weapon to one of your droids at same site. If droid is lost, use original target's forfeit number.");
        setTextState(new TextState("3_134", "Printed",
                "Hoth printing (Decipher, November 1996)",
                LocalDate.of(1996, 11, 1), LocalDate.of(1998, 11, 1)));
    }

    @Override
    protected Filter getDroidToSacrificeFilter() {
        return Filters.and(Filters.participatingInBattle, Filters.mayBeForfeited);
    }

    @Override
    protected String getSacrificeText() {
        return "Forfeit droid to cancel all attrition";
    }

    @Override
    protected StandardEffect getSacrificeDroidCost(Action action, PhysicalCard droid) {
        return new ForfeitCardFromTableEffect(action, droid);
    }
}
