package com.gempukku.swccgo.cards.set1116.light;

import com.gempukku.swccgo.cards.set1250.light.Card1250_072;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.modifiers.querying.ModifiersQuerying;

/**
 * Set: Virtual Set 16: Revenge Of The Sith
 * Type: Location
 * Subtype: Site
 * Title: Coruscant: Jedi Council Chamber (V)
 */
public class Card1116_029 extends Card1250_072 {
    public Card1116_029() {
        super(ExpansionSet.VIRTUAL_ORIGINAL_SET_16);
        setLocationDarkSideGameText("If your non-battleground site on table with no related locations (or if you do not control a battleground site), [Virtual Set 9] Wipe Them Out, All Of Them is suspended.");
    }

    /** The Wipe Them Out, All Of Them that this printing suspends: [Virtual Set 9]. */
    @Override
    protected Filter wipeThemOut() {
        return Filters.and(Filters.title("Wipe Them Out, All Of Them"), new Filter() {
            @Override
            public boolean accepts(GameState gameState, ModifiersQuerying modifiersQuerying, PhysicalCard physicalCard) {
                return physicalCard.getBlueprint().getExpansionSet() == ExpansionSet.VIRTUAL_ORIGINAL_SET_9;
            }
        });
    }
}
