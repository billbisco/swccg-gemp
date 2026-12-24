package com.gempukku.swccgo.cards.set1115.light;

import com.gempukku.swccgo.cards.set1240.light.Card1240_075;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.modifiers.querying.ModifiersQuerying;

/**
 * Set: Virtual Set 15: Galactic Frontier
 * Type: Character
 * Subtype: Alien
 * Title: Talon Karrde (V)
 */
public class Card1115_029 extends Card1240_075 {
    public Card1115_029() {
        super(ExpansionSet.VIRTUAL_ORIGINAL_SET_15);
        setGameText("Adds 2 to power of anything he pilots. If your [Virtual Set 15] objective on table: aliens are forfeit +2 at Rebel Cell sites; Yerka Mig may deploy on a Rebel Cell site, ignores Jedi, is Immune to Alter, and for remainder of game, you retrieve Force with it only once per turn.");
    }

    @Override
    protected Filter getObjectiveFilter(PhysicalCard self) {
        return Filters.and(Filters.your(self), Filters.Objective, new Filter() {
            @Override
            public boolean accepts(GameState gameState, ModifiersQuerying modifiersQuerying, PhysicalCard physicalCard) {
                return physicalCard.getBlueprint().getExpansionSet() == ExpansionSet.VIRTUAL_ORIGINAL_SET_15;
            }
        });
    }
}
