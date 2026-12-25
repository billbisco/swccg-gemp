package com.gempukku.swccgo.logic.modifiers.querying;

import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.modifiers.*;

import java.util.*;

/**
 * The basic shared functionality that is used by nearly all subinterfaces of ModifiersQuerying.
 */
public interface BaseQuery extends ModifiersState {
    ModifiersQuerying query();
    SwccgGame game();

    default Collection<PhysicalCard> getActiveCardsAffectedByModifier(GameState gameState, ModifierType modifierType) {
        Collection<PhysicalCard> allCards = Filters.filterActive(gameState.getGame(), null, Filters.any);
        Collection<PhysicalCard> subset = new HashSet<PhysicalCard>();
        for(PhysicalCard card: allCards) {
            if (!getModifiersAffectingCard(gameState, modifierType, card).isEmpty())
                subset.add(card);
        }
        return subset;
    }

    default boolean isDoubled(GameState gameState, PhysicalCard physicalCard) {
        return isDoubled(gameState, physicalCard, new ModifierCollectorImpl());
    }

    default boolean isDoubled(GameState gameState, PhysicalCard physicalCard, ModifierCollector modifierCollector) {
        boolean retVal = false;
        for (Modifier modifier : getModifiersAffectingCard(gameState, ModifierType.IS_DOUBLED, physicalCard)) {
            retVal = true;
            modifierCollector.addModifier(modifier);
        }
        return retVal;
    }

    /**
     * Adds an increase of a card's destiny, power or forfeit to the total of the player whose card makes it.
     * @param gameState the game state
     * @param increasesByPlayer the total increase per player
     * @param modifier the modifier that makes the increase
     * @param amount the amount (reductions are ignored)
     */
    default void addIncreaseByPlayer(GameState gameState, Map<String, Float> increasesByPlayer, Modifier modifier, float amount) {
        PhysicalCard source = modifier.getSource(gameState);
        if (amount > 0 && source != null) {
            increasesByPlayer.merge(source.getOwner(), amount, Float::sum);
        }
    }

    /**
     * Gets how much of the increases of a card's destiny, power or forfeit is above what a player's cards may add to it.
     * @param gameState the game state
     * @param card the card
     * @param increasesByPlayer the total increase per player
     * @param modifierCollector collector of affecting modifiers
     * @return the amount to take off again
     */
    default float getIncreaseAboveLimitByPlayer(GameState gameState, PhysicalCard card, Map<String, Float> increasesByPlayer, ModifierCollector modifierCollector) {
        Map<String, Float> aboveLimit = new HashMap<>();
        for (Modifier modifier : getModifiersAffectingCard(gameState, ModifierType.STAT_INCREASES_BY_YOUR_CARDS_LIMITED_TO, card)) {
            String playerId = modifier.getSource(gameState).getOwner();
            float above = increasesByPlayer.getOrDefault(playerId, 0f) - modifier.getValue(gameState, query(), card);
            aboveLimit.merge(playerId, Math.max(0, above), Math::max);
            modifierCollector.addModifier(modifier);
        }
        float total = 0;
        for (float above : aboveLimit.values()) {
            total += above;
        }
        return total;
    }
}
