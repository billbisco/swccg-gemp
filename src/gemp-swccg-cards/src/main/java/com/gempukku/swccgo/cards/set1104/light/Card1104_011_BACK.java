package com.gempukku.swccgo.cards.set1104.light;

import com.gempukku.swccgo.cards.set2220.light.Card2220_163_BACK;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.modifiers.Modifier;

import java.util.List;

/**
 * Set: Virtual Set 4: Battle Of Hoth
 * Type: Objective
 * Title: Local Uprising / Liberation
 */
public class Card1104_011_BACK extends Card2220_163_BACK {
    public Card1104_011_BACK() {
        super(ExpansionSet.VIRTUAL_ORIGINAL_SET_4);
        setGameText("While this side up, whenever you must lose Force (except from your card, battle damage, or a Force drain at a battleground), reduce the loss (to a minimum of 1) by the number of Hoth locations you occupy. During your control phase, opponent loses 1 Force for each marker site (except 1st Marker) you control with both a T-47 and a Rebel. During your control phase, may use 2 Force to take any one card into hand from Reserve Deck; reshuffle. Flip this card if you do not control two exterior Hoth sites. Place out of play if Main Power Generators 'blown away.'");
    }

    @Override
    protected Filter forceLossSites() {
        return Filters.not(Filters.First_Marker);
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, PhysicalCard self) {
        return Card1104_011.forRemainderOfGame(self);
    }
}
