package com.gempukku.swccgo.cards.set1116.dark;

import com.gempukku.swccgo.cards.AbstractNormalEffect;
import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.GameTextActionId;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.PlayCardOptionId;
import com.gempukku.swccgo.common.PlayCardZoneOption;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.state.BattleState;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.TriggerConditions;
import com.gempukku.swccgo.logic.actions.RequiredGameTextTriggerAction;
import com.gempukku.swccgo.logic.conditions.Condition;
import com.gempukku.swccgo.logic.decisions.YesNoDecision;
import com.gempukku.swccgo.logic.effects.AttachCardFromTableEffect;
import com.gempukku.swccgo.logic.effects.PlayoutDecisionEffect;
import com.gempukku.swccgo.logic.effects.choose.ChooseCardOnTableEffect;
import com.gempukku.swccgo.logic.effects.choose.TakeCardIntoHandFromReserveDeckEffect;
import com.gempukku.swccgo.logic.modifiers.MayNotCancelDestinyDrawsModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;
import com.gempukku.swccgo.logic.modifiers.querying.ModifiersQuerying;
import com.gempukku.swccgo.logic.timing.EffectResult;
import com.gempukku.swccgo.logic.timing.PassthruEffect;

import java.util.Collection;
import java.util.List;

/**
 * Set: Virtual Set 16: Revenge Of The Sith
 * Type: Effect
 * Title: An Enemy Of The Republic (V)
 */
public class Card1116_040 extends AbstractNormalEffect {
    public Card1116_040() {
        this(ExpansionSet.VIRTUAL_ORIGINAL_SET_16);
        setVirtualSuffix(true);
    }

    /** The same card in another set (the Virtual Block 5 printing 1250_18). */
    protected Card1116_040(ExpansionSet expansionSet) {
        super(Side.DARK, 6, PlayCardZoneOption.ATTACHED, "An Enemy Of The Republic", Uniqueness.UNIQUE, expansionSet, Rarity.V);
        setGameText("Deploy on Sidious. While at Senate, if battle was just initiated anywhere, opponent must relocate this card to their participating non-droid character; during battle here, your destiny draws may not be canceled. If character about to be captured, missing or lost, relocate this card to Sidious; may take any one card into hand from Reserve Deck; reshuffle.");
        addIcons(Icon.EPISODE_I);
    }

    @Override
    protected Filter getGameTextValidDeployTargetFilter(SwccgGame game, PhysicalCard self, PlayCardOptionId playCardOptionId, boolean asReact) {
        return Filters.Sidious;
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, PhysicalCard self) {
        return List.of(new MayNotCancelDestinyDrawsModifier(self,
                new Condition() {
                    @Override
                    public boolean isFulfilled(GameState state, ModifiersQuerying querying) {
                        return state.isDuringBattle() && self.getAttachedTo() != null
                                && state.getBattleLocation().equals(querying.getLocationHere(state, self.getAttachedTo()));
                    }
                },
                self.getOwner(), null));
    }

    @Override
    protected List<RequiredGameTextTriggerAction> getGameTextRequiredAfterTriggers(SwccgGame game, EffectResult result,
                                                                                   PhysicalCard self, int sourceId) {
        PhysicalCard bearer = self.getAttachedTo();
        if (bearer == null) return null;
        if (TriggerConditions.battleInitiated(game, result)
                && Filters.at(Filters.Galactic_Senate).accepts(game, bearer)) {
            RequiredGameTextTriggerAction action = relocateToBattle(game, self, sourceId);
            return action == null ? null : List.of(action);
        }
        if (!Filters.Sidious.accepts(game, bearer)
                && isBearerAboutToLeave(game, result, bearer)) {
            RequiredGameTextTriggerAction action = returnToSidious(game, self, sourceId);
            return action == null ? null : List.of(action);
        }
        return null;
    }

    /** The opponent's participating characters that this card may relocate to: non-droids. */
    protected Filter relocationTargetFilter() {
        return Filters.and(Filters.character, Filters.not(Filters.droid));
    }

    /** "If character about to be captured, missing or lost". */
    protected boolean isBearerAboutToLeave(SwccgGame game, EffectResult result, PhysicalCard bearer) {
        return TriggerConditions.isAboutToBeLostIncludingAllCardsSituation(game, result, bearer)
                || TriggerConditions.isAboutToBeCaptured(game, result, bearer)
                || TriggerConditions.isAboutToGoMissing(game, result, bearer);
    }

    private RequiredGameTextTriggerAction relocateToBattle(SwccgGame game, PhysicalCard self, int sourceId) {
        String opponent = game.getOpponent(self.getOwner());
        BattleState battle = game.getGameState().getBattleState();
        if (battle == null) return null;
        Collection<PhysicalCard> targets = Filters.filter(battle.getCardsParticipating(opponent), game,
                Filters.and(relocationTargetFilter(), Filters.your(opponent)));
        if (targets.isEmpty()) return null;

        RequiredGameTextTriggerAction action = new RequiredGameTextTriggerAction(self, sourceId);
        action.setText("Relocate to a participating character");
        action.appendEffect(new ChooseCardOnTableEffect(action, opponent, "Choose your participating character", targets) {
            @Override
            protected void cardSelected(PhysicalCard target) {
                action.appendEffect(new AttachCardFromTableEffect(action, self, target));
            }
        });
        return action;
    }

    private RequiredGameTextTriggerAction returnToSidious(SwccgGame game, PhysicalCard self, int sourceId) {
        PhysicalCard sidious = Filters.findFirstActive(game, self, Filters.and(Filters.your(self), Filters.Sidious));
        if (sidious == null) return null;
        String owner = self.getOwner();
        GameTextActionId id = GameTextActionId.LEGACY__AN_ENEMY_OF_THE_REPUBLIC__TAKE_INTO_HAND;
        RequiredGameTextTriggerAction action = new RequiredGameTextTriggerAction(self, sourceId, id);
        action.setText("Relocate to Sidious");
        action.appendEffect(new AttachCardFromTableEffect(action, self, sidious));
        action.appendEffect(new PassthruEffect(action) {
            @Override
            protected void doPlayEffect(SwccgGame game) {
                if (self.getAttachedTo() != sidious
                        || !GameConditions.canTakeCardsIntoHandFromReserveDeck(game, owner, self, id)) return;
                action.appendEffect(new PlayoutDecisionEffect(action, owner,
                        new YesNoDecision("Take a card into hand from Reserve Deck?") {
                    @Override
                    public void yes() {
                        action.appendEffect(new TakeCardIntoHandFromReserveDeckEffect(action, owner, Filters.any, true));
                    }
                }));
            }
        });
        return action;
    }
}
