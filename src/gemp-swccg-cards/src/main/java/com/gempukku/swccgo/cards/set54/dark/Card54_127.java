package com.gempukku.swccgo.cards.set54.dark;

import com.gempukku.swccgo.cards.set4.dark.Card4_127o;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.timing.EffectResult;
import com.gempukku.swccgo.logic.timing.results.LostFromTableResult;

import java.time.LocalDate;

/**
 * Set: Revised Dagobah
 * Title: Lost In Space
 * Text state: white-border reprint (as reprinted; docs/legacy-versions.md "Text states")
 * <p>
 * The Revised reprint, between the printed card (Card4_127o) and the current card (Card4_127): a starfighter must
 * have been just lost, at a system or sector, and it returns "one of its pilots", which is a character who was
 * piloting it. As printed the pilot takes no part in battles but may be targeted by starship weapons, during a
 * battle too.
 */
public class Card54_127 extends Card4_127o {
    public Card54_127() {
        super();
        setGameText("If a starfighter was just lost at a system or sector, return one of its pilots there (deploy on pilot until captured or rescued by a capital starship). Has no presence. Does not participate in battles or attacks. Targetable by starship weapons (defense value = 0).");
        setTextState(new TextState("4_127", "Revised",
                "Revised Dagobah reprint (Decipher, December 1999)",
                LocalDate.of(1999, 12, 1), LocalDate.of(2013, 4, 16)));
    }

    @Override
    protected Filter getLostFromFilter() {
        return Filters.system_or_sector;
    }

    @Override
    protected boolean isPilotJustLost(SwccgGame game, EffectResult effectResult) {
        return super.isPilotJustLost(game, effectResult)
                && ((LostFromTableResult) effectResult).wasInPilotCapacitySlot();
    }
}
