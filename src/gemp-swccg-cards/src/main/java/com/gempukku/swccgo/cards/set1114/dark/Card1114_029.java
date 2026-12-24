package com.gempukku.swccgo.cards.set1114.dark;

import com.gempukku.swccgo.cards.AbstractAdmiralsOrder;
import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.GameUtils;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.effects.AddUntilEndOfTurnModifierEffect;
import com.gempukku.swccgo.logic.effects.TargetCardOnTableEffect;
import com.gempukku.swccgo.logic.effects.UnrespondableEffect;
import com.gempukku.swccgo.logic.effects.choose.PlaceStackedCardsOutOfPlayEffect;
import com.gempukku.swccgo.logic.modifiers.ImmuneToAttritionModifier;
import com.gempukku.swccgo.logic.modifiers.MayNotHaveDeployCostReducedBelowPrintedModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;
import com.gempukku.swccgo.logic.modifiers.TotalBattleDestinyModifier;
import com.gempukku.swccgo.logic.timing.Action;

import java.util.Collections;
import java.util.LinkedList;
import java.util.List;

/**
 * Set: Virtual Set 14: Armed & Operational
 * Type: Admiral's Order
 * Title: Nothing Can Get Through Our Shield
 */
public class Card1114_029 extends AbstractAdmiralsOrder {
    public Card1114_029() {
        super(Side.DARK, "Nothing Can Get Through Our Shield", ExpansionSet.VIRTUAL_ORIGINAL_SET_14, Rarity.V);
        setVirtualSuffix(true);
        setGameText("Starships may not have their deploy costs reduced below their printed deploy costs. During battle, may place 3 Defensive Shields from under your Starting Effect out of play to make your starship immune to attrition this turn. At sites related to systems you occupy, your total battle destiny is +1.");
        addIcons(Icon.THEED_PALACE);
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, PhysicalCard self) {
        List<Modifier> modifiers = new LinkedList<Modifier>();
        modifiers.add(new MayNotHaveDeployCostReducedBelowPrintedModifier(self, Filters.starship));
        modifiers.add(new TotalBattleDestinyModifier(self, Filters.relatedSiteTo(self, Filters.and(Filters.system, Filters.occupies(self.getOwner()))), 1, self.getOwner()));
        return modifiers;
    }

    @Override
    protected List<TopLevelGameTextAction> getGameTextTopLevelActions(final String playerId, SwccgGame game, final PhysicalCard self, int gameTextSourceCardId) {
        // Check condition(s)
        if (GameConditions.isDuringBattle(game)) {
            Filter yourStarship = Filters.and(Filters.your(self), Filters.starship);
            PhysicalCard startingEffect = Filters.findFirstActive(game, self, Filters.and(Filters.your(self), Filters.Starting_Effect, Filters.hasStacked(3, Filters.Defensive_Shield)));
            if (startingEffect != null
                    && GameConditions.canTarget(game, self, yourStarship)) {

                final TopLevelGameTextAction action = new TopLevelGameTextAction(self, gameTextSourceCardId);
                action.setText("Make starship immune to attrition");
                // Choose target(s)
                action.appendTargeting(
                        new TargetCardOnTableEffect(action, playerId, "Choose starship", yourStarship) {
                            @Override
                            protected void cardTargeted(final int targetGroupId, final PhysicalCard starship) {
                                action.addAnimationGroup(starship);
                                // Pay cost(s)
                                action.appendCost(
                                        new PlaceStackedCardsOutOfPlayEffect(action, playerId, 3, 3, startingEffect, Filters.Defensive_Shield));
                                // Allow response(s)
                                action.allowResponses("Make " + GameUtils.getCardLink(starship) + " immune to attrition",
                                        new UnrespondableEffect(action) {
                                            @Override
                                            protected void performActionResults(Action targetingAction) {
                                                PhysicalCard finalTarget = action.getPrimaryTargetCard(targetGroupId);
                                                // Perform result(s)
                                                action.appendEffect(
                                                        new AddUntilEndOfTurnModifierEffect(action,
                                                                new ImmuneToAttritionModifier(self, finalTarget),
                                                                "Makes " + GameUtils.getCardLink(finalTarget) + " immune to attrition"));
                                            }
                                        });
                            }
                        });
                return Collections.singletonList(action);
            }
        }
        return null;
    }
}
