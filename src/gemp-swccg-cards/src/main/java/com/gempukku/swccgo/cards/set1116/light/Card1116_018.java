package com.gempukku.swccgo.cards.set1116.light;

import com.gempukku.swccgo.cards.AbstractAlien;
import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.cards.effects.AddDestinyToTotalPowerEffect;
import com.gempukku.swccgo.cards.effects.usage.OncePerBattleEffect;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Species;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.TriggerConditions;
import com.gempukku.swccgo.logic.actions.OptionalGameTextTriggerAction;
import com.gempukku.swccgo.logic.actions.RequiredGameTextTriggerAction;
import com.gempukku.swccgo.logic.decisions.YesNoDecision;
import com.gempukku.swccgo.logic.effects.PlaceCardsInUsedPileFromTableEffect;
import com.gempukku.swccgo.logic.effects.PlayoutDecisionEffect;
import com.gempukku.swccgo.logic.effects.choose.ChooseCardsOnTableEffect;
import com.gempukku.swccgo.logic.effects.choose.DrawCardIntoHandFromReserveDeckEffect;
import com.gempukku.swccgo.logic.modifiers.DeployCostToLocationModifier;
import com.gempukku.swccgo.logic.modifiers.MayMoveAsReactModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;
import com.gempukku.swccgo.logic.timing.EffectResult;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;

/**
 * Set: Virtual Set 16: Revenge Of The Sith
 * Type: Character
 * Subtype: Alien
 * Title: Wookiee (V)
 */
public class Card1116_018 extends AbstractAlien {
    public Card1116_018() {
        super(Side.LIGHT, 2, 4, 4, 2, 4, "Wookiee", Uniqueness.UNRESTRICTED, ExpansionSet.VIRTUAL_ORIGINAL_SET_16, Rarity.V);
        setVirtualSuffix(true);
        setSpecies(Species.WOOKIEE);
        setLore("Wookiees are known to be fierce warriors. Combine high technology with a primitive lifestyle. Escaped Imperial slavery after the Battle of Endor.");
        setGameText("Deploys -1 to Kashyyyk. May move as a 'react.' During battle, if he fires a bowcaster, adds one destiny to your total power. If about to be lost from table, may place any cards on him in owner's Used Pile and may draw top card from Reserve Deck.");
        addIcons(Icon.SPECIAL_EDITION, Icon.WARRIOR, Icon.EPISODE_I);
    }

    @Override
    protected List<Modifier> getGameTextAlwaysOnModifiers(SwccgGame game, PhysicalCard self) {
        List<Modifier> modifiers = new LinkedList<Modifier>();
        modifiers.add(new DeployCostToLocationModifier(self, -1, Filters.locationAndCardsAtLocation(Filters.partOfSystem(Title.Kashyyyk))));
        return modifiers;
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, PhysicalCard self) {
        List<Modifier> modifiers = new LinkedList<Modifier>();
        modifiers.add(new MayMoveAsReactModifier(self));
        return modifiers;
    }

    @Override
    protected List<RequiredGameTextTriggerAction> getGameTextRequiredAfterTriggers(SwccgGame game, EffectResult effectResult, PhysicalCard self, int gameTextSourceCardId) {
        // Check condition(s)
        if (TriggerConditions.weaponJustFiredBy(game, effectResult, Filters.bowcaster, self)
                && GameConditions.isDuringBattle(game)
                && GameConditions.isOncePerBattle(game, self, gameTextSourceCardId)
                && GameConditions.canAddDestinyDrawsToPower(game, self.getOwner())) {

            RequiredGameTextTriggerAction action = new RequiredGameTextTriggerAction(self, gameTextSourceCardId);
            action.setPerformingPlayer(self.getOwner());
            action.setText("Add one destiny to total power");
            // Update usage limit(s)
            action.appendUsage(
                    new OncePerBattleEffect(action));
            // Perform result(s)
            action.appendEffect(
                    new AddDestinyToTotalPowerEffect(action, 1, self.getOwner()));
            return Collections.singletonList(action);
        }
        return null;
    }

    @Override
    protected List<OptionalGameTextTriggerAction> getGameTextOptionalAfterTriggers(String playerId, SwccgGame game,
            EffectResult effectResult, PhysicalCard self, int gameTextSourceCardId) {
        if (TriggerConditions.isAboutToBeLost(game, effectResult, self)
                || TriggerConditions.isAboutToBeForfeitedToLostPile(game, effectResult, self)) {
            Collection<PhysicalCard> attached = Filters.filter(self.getCardsAttached(), game, Filters.canBeTargetedBy(self));
            boolean canDraw = !game.getGameState().getReserveDeck(playerId).isEmpty();
            if (attached.isEmpty() && !canDraw) return null;
            OptionalGameTextTriggerAction action = new OptionalGameTextTriggerAction(self, gameTextSourceCardId);
            action.setText("Save attached cards and/or draw a card");
            if (!attached.isEmpty()) {
                action.appendEffect(new ChooseCardsOnTableEffect(action, playerId,
                        "Choose cards on Wookiee to place in owner's Used Pile", 0, attached.size(), attached) {
                    @Override
                    protected void cardsSelected(Collection<PhysicalCard> selectedCards) {
                        if (!selectedCards.isEmpty()) action.insertEffect(new PlaceCardsInUsedPileFromTableEffect(action, selectedCards));
                    }
                });
            }
            if (canDraw) {
                action.appendEffect(new PlayoutDecisionEffect(action, playerId,
                        new YesNoDecision("Draw top card of Reserve Deck into hand?") {
                    @Override
                    protected void yes() {
                        action.insertEffect(new DrawCardIntoHandFromReserveDeckEffect(action, playerId));
                    }
                    @Override
                    protected void no() { }
                }));
            }
            return Collections.singletonList(action);
        }
        return null;
    }
}
