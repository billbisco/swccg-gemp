package com.gempukku.swccgo.cards.set1110.light;

import com.gempukku.swccgo.cards.AbstractUsedInterrupt;
import com.gempukku.swccgo.cards.actions.PlaceTwoOtherCardsFromHandActionBuilder;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.actions.PlayInterruptAction;
import com.gempukku.swccgo.logic.timing.EffectResult;

import java.util.List;

/**
 * Set: Virtual Set 10: Fourth Anthology
 * Type: Interrupt
 * Subtype: Used
 * Title: Shocking Information
 */
public class Card1110_007 extends AbstractUsedInterrupt {
    public Card1110_007() {
        super(Side.LIGHT, 5, Title.Shocking_Information, Uniqueness.UNIQUE, ExpansionSet.VIRTUAL_ORIGINAL_SET_10, Rarity.V);
        setVirtualSuffix(true);
        setLore("'R2-D2, you know better than to trust a strange computer.'");
        setGameText("Unless you have a senate majority, if opponent just took a character into hand from Reserve Deck, deployed a character from Reserve Deck (except with an Effect with 'matching' in game text), or just drew a card from Reserve Deck using a character's game text, they must place 2 other cards from hand on Used Pile (if possible).");
        addIcons(Icon.CLOUD_CITY);
    }

    @Override
    protected List<PlayInterruptAction> getGameTextOptionalAfterActions(final String playerId, SwccgGame game, EffectResult effectResult, final PhysicalCard self) {
        return PlaceTwoOtherCardsFromHandActionBuilder.getActions(playerId, game, effectResult, self);
    }
}
