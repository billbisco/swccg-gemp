package com.gempukku.swccgo.cards.set1106.dark;

import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.common.GameTextActionId;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.TriggerConditions;
import com.gempukku.swccgo.logic.actions.OptionalGameTextTriggerAction;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.effects.ActivateForceEffect;
import com.gempukku.swccgo.logic.effects.LoseForceEffect;
import com.gempukku.swccgo.logic.effects.PutStackedCardInLostPileEffect;
import com.gempukku.swccgo.logic.effects.choose.ChooseStackedCardEffect;
import com.gempukku.swccgo.logic.effects.choose.TakeCardIntoHandFromLostPileEffect;
import com.gempukku.swccgo.logic.timing.EffectResult;

import java.time.LocalDate;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;

/**
 * Title: Ability, Ability, Ability (V)
 * Text state: o (Original Virtual Set 6 slip (by 12 January 2004); docs/legacy-versions.md "Text states")
 * <p>
 * The character goes to hand instead of being retrieved, you may also activate 1 Force, and a combat card costs you 1 Force instead of the top card of Reserve Deck.
 */
public class Card1106_027o extends Card1106_027 {
    public Card1106_027o() {
        super();
        setGameText("Deploy on table. You may not play Imperial Barrier. Every time you initiate a battle, you may activate 1 Force and/or take the topmost character (that does not have a permanent weapon or maintenance cost) from your Lost Pile into hand. Senators are deploy +2. May lose 1 Force to cause a combat card to be lost. [Immune to Alter]");
        setTextState(new TextState("1106_27", "Printed",
                "Original Virtual Set 6 slip (by 12 January 2004)",
                LocalDate.of(2004, 1, 12), LocalDate.of(2006, 12, 4)));
    }

    @Override
    protected List<TopLevelGameTextAction> getGameTextTopLevelActions(final String playerId, SwccgGame game, final PhysicalCard self, int gameTextSourceCardId) {
        GameTextActionId gameTextActionId = GameTextActionId.LEGACY__ABILITY_ABILITY_ABILITY_V__PLACE_COMBAT_CARD;
        if ( Filters.canSpotFromStacked(game, Filters.combatCard)) {
            final TopLevelGameTextAction action = new TopLevelGameTextAction(self, playerId, gameTextSourceCardId, gameTextActionId);
            action.setText("Place a combat card in Lost Pile");
            action.appendCost(
                    new LoseForceEffect(action, playerId, 1, true));
            action.appendEffect(
                    new ChooseStackedCardEffect(action, playerId, Filters.any, Filters.combatCard) {
                        @Override
                        protected void cardSelected(PhysicalCard combatCard) {
                            action.appendEffect(
                                    new PutStackedCardInLostPileEffect(action, combatCard.getOwner(), combatCard, false));
                        }
                    });
            return Collections.singletonList(action);
        }
        return null;
    }

    /** "take the topmost character (without a permanent weapon or a maintenance cost) from your Lost Pile into hand" */
    @Override
    protected List<OptionalGameTextTriggerAction> getGameTextOptionalAfterTriggers(final String playerId, SwccgGame game, EffectResult effectResult, final PhysicalCard self, int gameTextSourceCardId) {
        List<OptionalGameTextTriggerAction> actions = new LinkedList<OptionalGameTextTriggerAction>();
        // Check condition(s)
        if (TriggerConditions.battleInitiated(game, effectResult, playerId)) {
            if (GameConditions.canActivateForce(game, playerId)) {
                final OptionalGameTextTriggerAction activate = new OptionalGameTextTriggerAction(self, gameTextSourceCardId, GameTextActionId.OTHER_CARD_ACTION_2);
                activate.setText("Activate 1 Force");
                activate.appendEffect(
                        new ActivateForceEffect(activate, playerId, 1));
                actions.add(activate);
            }
            PhysicalCard topmost = null;
            for (PhysicalCard card : game.getGameState().getLostPile(playerId)) {
                if (Filters.and(Filters.character, Filters.not(Icon.PERMANENT_WEAPON), Filters.not(Icon.MAINTENANCE)).accepts(game, card)) {
                    topmost = card;
                    break;
                }
            }
            if (topmost != null) {
                final OptionalGameTextTriggerAction take = new OptionalGameTextTriggerAction(self, gameTextSourceCardId, GameTextActionId.OTHER_CARD_ACTION_3);
                take.setText("Take topmost character into hand from Lost Pile");
                take.appendEffect(
                        new TakeCardIntoHandFromLostPileEffect(take, playerId, topmost, false, true));
                actions.add(take);
            }
        }
        return actions;
    }
}
