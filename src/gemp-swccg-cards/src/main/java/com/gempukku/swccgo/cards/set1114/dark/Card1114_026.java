package com.gempukku.swccgo.cards.set1114.dark;

import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.cards.effects.usage.OncePerTurnEffect;
import com.gempukku.swccgo.cards.set1240.dark.Card1240_005;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.GameTextActionId;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.effects.choose.DeployStackedCardToLocationEffect;

import java.util.Collections;
import java.util.List;

/**
 * Set: Virtual Set 14: Armed & Operational
 * Type: Character
 * Subtype: Imperial
 * Title: Grand Admiral Thrawn (V)
 */
public class Card1114_026 extends Card1240_005 {
    public Card1114_026() {
        super(ExpansionSet.VIRTUAL_ORIGINAL_SET_14);
        setVirtualSuffix(true);
        setLore("The last remaining Grand Admiral. Found legendary Katana fleet of missing Dreadnaughts. Military genius. Master of unorthodox tactics. Passionate collector of art. Leader.");
        setGameText("Adds 3 to power of anything he pilots. Your [Independent] starships are lost. Once per turn, if at a system of parsec > 6, may deploy a Dreadnaught here from under your Starting Effect. Once per turn, if opponent's alien at same or related location, may peek at opponent's hand.");
    }

    /** Actions of "Once per turn, if at a system of parsec > 6, may deploy a Dreadnaught here from under your Starting Effect". */
    @Override
    protected List<TopLevelGameTextAction> getDreadnaughtActions(String playerId, SwccgGame game, PhysicalCard self, int gameTextSourceCardId) {
        GameTextActionId gameTextActionId = GameTextActionId.LEGACY__GRAND_ADMIRAL_THRAWN_V__DEPLOY_DREADNAUGHT;
        PhysicalCard system = game.getModifiersQuerying().getLocationHere(game.getGameState(), self);
        PhysicalCard startingEffect = Filters.findFirstActive(game, self, Filters.and(Filters.your(self), Filters.Starting_Effect));

        if (system != null && Filters.systemAboveParsec(6).accepts(game, system)
                && startingEffect != null
                && GameConditions.isOncePerTurn(game, self, playerId, gameTextSourceCardId, gameTextActionId)
                && GameConditions.hasStackedCards(game, startingEffect, Filters.and(Filters.Dreadnaught,
                        Filters.deployableToLocation(self, Filters.sameCardId(system), false, 0)))) {
            TopLevelGameTextAction action = new TopLevelGameTextAction(self, playerId, gameTextSourceCardId, gameTextActionId);
            action.setText("Deploy a Dreadnaught here from under your Starting Effect");
            action.appendUsage(new OncePerTurnEffect(action));
            action.appendEffect(new DeployStackedCardToLocationEffect(action, startingEffect, Filters.Dreadnaught, Filters.sameCardId(system), false));
            return Collections.singletonList(action);
        }
        return Collections.emptyList();
    }
}
