package com.gempukku.swccgo.cards.set4.dark;

import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.GameUtils;
import com.gempukku.swccgo.logic.TriggerConditions;
import com.gempukku.swccgo.logic.conditions.Condition;
import com.gempukku.swccgo.logic.conditions.TrueCondition;
import com.gempukku.swccgo.logic.timing.EffectResult;
import com.gempukku.swccgo.logic.timing.results.LostFromTableResult;

import java.time.LocalDate;

/**
 * Set: Dagobah
 * Title: Lost In Space
 * Text state: o (as printed; docs/legacy-versions.md "Text states")
 * <p>
 * As printed it deploys only for a pilot who was aboard a starfighter just lost at a system. The current card
 * (Card4_127) deploys for any pilot just lost from a system or sector, whether or not their starship was lost. As
 * printed the pilot takes no part in battles but may be targeted by starship weapons, during a battle too; the
 * current card says "except during battle". Being rescued or captured plays as the current card.
 */
public class Card4_127o extends Card4_127 {
    public Card4_127o() {
        super();
        setGameText("Deploy on one pilot aboard a starfighter just lost at a system. Pilot 'drifts' without presence at that system (until captured or rescued by a capital starship) and does not participate in battles or attacks, but may be targeted by starship weapons (maneuver = 0).");
        setTextState(new TextState("4_127", "Printed",
                "Dagobah printing (Decipher, April 1997)",
                LocalDate.of(1997, 4, 1), LocalDate.of(2013, 4, 16)));
    }

    @Override
    protected boolean isPilotJustLost(SwccgGame game, EffectResult effectResult) {
        if (!TriggerConditions.justLostFromLocation(game, effectResult, Filters.pilot, getLostFromFilter())) {
            return false;
        }
        PhysicalCard wasAboard = ((LostFromTableResult) effectResult).getFromAttachedTo();
        return wasAboard != null && Filters.starfighter.accepts(game, wasAboard)
                && GameUtils.getZoneFromZoneTop(wasAboard.getZone()) == Zone.LOST_PILE;
    }

    @Override
    protected Condition getMayBeTargetedCondition() {
        return new TrueCondition();
    }

    /**
     * Gets the filter for where the starfighter must have been lost.
     */
    protected Filter getLostFromFilter() {
        return Filters.system;
    }
}
