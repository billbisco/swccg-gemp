package com.gempukku.swccgo.cards.set1113.light;

import com.gempukku.swccgo.cards.set1210.light.Card1210_149;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.modifiers.querying.ModifiersQuerying;

/**
 * Set: Virtual Set 13: Remote Outpost
 * Type: Interrupt
 * Subtype: Used
 * Title: Darklighter Spin
 */
public class Card1113_005 extends Card1210_149 {
    public Card1113_005() {
        super(ExpansionSet.VIRTUAL_ORIGINAL_SET_13);
        setGameText("Deploy a Virtual Set 13 site from Reserve Deck; reshuffle. OR If opponent just modified your battle destiny draw, cancel and redraw it (and it may not be modified). OR If opponent just canceled your battle destiny draw, make that destiny = X instead, where X is the number of battlegrounds you occupy.");
    }

    @Override
    protected String locationName() {
        return "a Virtual Set 13 site";
    }

    @Override
    protected Filter locationToDeploy() {
        return Filters.and(Filters.site, new Filter() {
            @Override
            public boolean accepts(GameState gameState, ModifiersQuerying modifiersQuerying, PhysicalCard physicalCard) {
                return physicalCard.getBlueprint().getExpansionSet() == ExpansionSet.VIRTUAL_ORIGINAL_SET_13;
            }
        });
    }
}
