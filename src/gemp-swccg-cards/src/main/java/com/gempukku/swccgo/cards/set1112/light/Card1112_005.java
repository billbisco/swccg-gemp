package com.gempukku.swccgo.cards.set1112.light;

import com.gempukku.swccgo.cards.set1230.light.Card1230_085;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.modifiers.querying.ModifiersQuerying;

/**
 * Set: Virtual Set 12: Martyrs & Magistrates
 * Type: Effect
 * Title: Commando Training
 */
public class Card1112_005 extends Card1230_085 {
    public Card1112_005() {
        super(ExpansionSet.VIRTUAL_ORIGINAL_SET_12);
        setGameText("Deploy on table. Ben Kenobi is deploy +1. Your C-3PO, Lando, and Rebels (except [Death Star II] Jedi) ignore location deployment restrictions (and 'power -1') in their game text and apply their Endor deployment modifiers at any location. Once per game, may deploy a [Virtual Set 3] Effect from Reserve Deck; reshuffle. (Immune to Alter.)");
    }

    @Override
    protected String effectIcon() {
        return "Virtual Set 3";
    }

    @Override
    protected Filter effectToDeploy() {
        return new Filter() {
            @Override
            public boolean accepts(GameState gameState, ModifiersQuerying modifiersQuerying, PhysicalCard physicalCard) {
                return physicalCard.getBlueprint().getExpansionSet() == ExpansionSet.VIRTUAL_ORIGINAL_SET_3;
            }
        };
    }
}
