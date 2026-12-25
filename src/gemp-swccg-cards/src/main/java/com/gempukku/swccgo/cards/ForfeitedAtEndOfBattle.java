package com.gempukku.swccgo.cards;

import com.gempukku.swccgo.common.GameTextActionId;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.AbstractActionProxy;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.GameUtils;
import com.gempukku.swccgo.logic.TriggerConditions;
import com.gempukku.swccgo.logic.actions.RequiredGameTextTriggerAction;
import com.gempukku.swccgo.logic.actions.TriggerAction;
import com.gempukku.swccgo.logic.effects.AddUntilEndOfBattleModifierEffect;
import com.gempukku.swccgo.logic.effects.AddUntilEndOfGameActionProxyEffect;
import com.gempukku.swccgo.logic.effects.ForfeitCardFromTableEffect;
import com.gempukku.swccgo.logic.modifiers.ForfeitValueToUseWhenForfeitedModifier;
import com.gempukku.swccgo.logic.timing.EffectResult;
import com.gempukku.swccgo.logic.timing.PassthruEffect;
import com.gempukku.swccgo.logic.timing.results.AboutToLoseCardFromTableResult;

import java.util.Collections;
import java.util.List;

/**
 * "Your characters present about to be lost during battle (before the damage segment) remain in play and must be
 * forfeited (for 0) at end of battle": the first slips of Molator (V) and K'lor'slug (V).
 */
public final class ForfeitedAtEndOfBattle {
    private ForfeitedAtEndOfBattle() {
    }

    public static List<RequiredGameTextTriggerAction> actions(SwccgGame game, EffectResult effectResult, final PhysicalCard self, final int gameTextSourceCardId) {
        Filter yourCharacterPresent = Filters.and(Filters.your(self), Filters.character, Filters.presentInBattle);
        if (!TriggerConditions.isAboutToBeLost(game, effectResult, yourCharacterPresent)
                || !GameConditions.isDuringBattle(game)
                || GameConditions.isDamageSegmentOfBattle(game)) {
            return null;
        }
        final AboutToLoseCardFromTableResult result = (AboutToLoseCardFromTableResult) effectResult;
        final PhysicalCard character = result.getCardToBeLost();
        final RequiredGameTextTriggerAction action = new RequiredGameTextTriggerAction(self, gameTextSourceCardId);
        action.setText("Keep " + GameUtils.getFullName(character) + " in play until end of battle");
        action.setActionMsg("Keep " + GameUtils.getCardLink(character) + " in play, to be forfeited at end of battle");
        action.appendEffect(
                new PassthruEffect(action) {
                    @Override
                    protected void doPlayEffect(SwccgGame game) {
                        result.getPreventableCardEffect().preventEffectOnCard(character);
                        action.appendEffect(
                                new AddUntilEndOfBattleModifierEffect(action, new ForfeitValueToUseWhenForfeitedModifier(self, character, 0), null));
                        action.appendEffect(
                                new AddUntilEndOfGameActionProxyEffect(action, new ForfeitProxy(self, character, gameTextSourceCardId)));
                    }
                });
        return Collections.singletonList(action);
    }

    /** Forfeits the character when that battle ends, if still on table. */
    private static final class ForfeitProxy extends AbstractActionProxy {
        private final int _sourceId;
        private final int _characterId;
        private final int _gameTextSourceCardId;
        private boolean _done;

        private ForfeitProxy(PhysicalCard source, PhysicalCard character, int gameTextSourceCardId) {
            _sourceId = source.getPermanentCardId();
            _characterId = character.getPermanentCardId();
            _gameTextSourceCardId = gameTextSourceCardId;
        }

        @Override
        public List<TriggerAction> getRequiredAfterTriggers(SwccgGame game, EffectResult effectResult) {
            if (_done || !(TriggerConditions.battleEnded(game, effectResult) || TriggerConditions.battleCanceled(game, effectResult))) {
                return null;
            }
            PhysicalCard source = game.findCardByPermanentId(_sourceId);
            PhysicalCard character = game.findCardByPermanentId(_characterId);
            if (!Filters.onTable.accepts(game, character)) {
                _done = true;
                return null;
            }
            RequiredGameTextTriggerAction action = new RequiredGameTextTriggerAction(source, _gameTextSourceCardId, GameTextActionId.OTHER_CARD_ACTION_2);
            action.setRepeatableTrigger(true);
            action.setText("Forfeit " + GameUtils.getFullName(character));
            action.appendEffect(
                    new PassthruEffect(action) {
                        @Override
                        protected void doPlayEffect(SwccgGame game) {
                            _done = true;
                        }
                    });
            action.appendEffect(
                    new ForfeitCardFromTableEffect(action, character));
            return Collections.<TriggerAction>singletonList(action);
        }
    }
}
