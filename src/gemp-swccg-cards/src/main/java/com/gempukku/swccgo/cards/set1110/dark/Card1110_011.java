package com.gempukku.swccgo.cards.set1110.dark;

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
 * Title: Shocking Revelation
 */
public class Card1110_011 extends AbstractUsedInterrupt {
    public Card1110_011() {
        super(Side.DARK, 5, Title.Shocking_Revelation, Uniqueness.UNIQUE, ExpansionSet.VIRTUAL_ORIGINAL_SET_10, Rarity.V);
        setVirtualSuffix(true);
        setLore("'Well, don't blame me. I'm an interpreter. I'm not supposed to know a power socket from a computer terminal.'");
        setGameText("Unless you have a senate majority, if opponent just took into hand or deployed character (except with an Effect with 'matching' in game text) from Reserve Deck or just drew a card from Reserve Deck using a character's game text, they must place 2 other cards from hand on Used Pile (if possible).");
        addIcons(Icon.CLOUD_CITY);
    }

    @Override
    protected List<PlayInterruptAction> getGameTextOptionalAfterActions(final String playerId, SwccgGame game, EffectResult effectResult, final PhysicalCard self) {
        return PlaceTwoOtherCardsFromHandActionBuilder.getActions(playerId, game, effectResult, self);
    }
}
