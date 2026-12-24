package com.gempukku.swccgo.cards.set1108.light;

import com.gempukku.swccgo.cards.set1230.light.Card1230_096;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.PlayCardOption;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.actions.PlayCardAction;
import com.gempukku.swccgo.logic.effects.choose.DeployStackedCardToLocationEffect;
import com.gempukku.swccgo.logic.modifiers.querying.ModifiersQuerying;

import java.util.Collection;
import java.util.Collections;
import java.util.List;

/**
 * Set: Virtual Set 8
 * Type: Effect
 * Subtype: Immediate
 * Title: The Time For Our Attack Has Come (V)
 */
public class Card1108_020 extends Card1230_096 {
    public Card1108_020() {
        super(ExpansionSet.VIRTUAL_ORIGINAL_SET_8);
        setGameText("If you just deployed or moved a second Rebel starfighter to a system, deploy a [Death Star II] starship there from under your Starting Effect; deploy on that starship: it is power and hyperspeed +2 and immune to attrition < 5. Once per game this starship may make an additional move. (Immune to Control.)");
    }

    @Override
    protected List<PlayCardAction> getDeployWithStarshipActions(String playerId, SwccgGame game, PhysicalCard self,
                                                                PlayCardOption option, PhysicalCard system, boolean forFree) {
        PhysicalCard startingEffect = Filters.findFirstActive(game, self, Filters.and(Filters.your(self), Filters.Starting_Effect));
        if (startingEffect == null)
            return Collections.emptyList();

        final Collection<PhysicalCard> starships = Filters.filterStacked(game, Filters.and(newStarship(self), Filters.stackedOn(self, Filters.sameCardId(startingEffect)),
                Filters.deployableToLocation(self, Filters.sameCardId(system), false, 0)));
        if (starships.isEmpty())
            return Collections.emptyList();

        PlayCardAction action = deployOnNewStarship(playerId, game, self, option, system, forFree, new Filter() {
            @Override
            public boolean accepts(GameState gameState, ModifiersQuerying modifiersQuerying, PhysicalCard card) {
                return starships.contains(card);
            }
        });
        action.setText("Deploy with starship from under Starting Effect");
        action.appendPreTargetingCost(
                new DeployStackedCardToLocationEffect(action, startingEffect, newStarship(self), Filters.sameCardId(system)));
        return Collections.singletonList(action);
    }
}
