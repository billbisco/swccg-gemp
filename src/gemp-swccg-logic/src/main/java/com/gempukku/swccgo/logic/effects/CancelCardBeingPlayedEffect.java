package com.gempukku.swccgo.logic.effects;

import com.gempukku.swccgo.common.CardCategory;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.GameUtils;
import com.gempukku.swccgo.logic.actions.SubAction;
import com.gempukku.swccgo.logic.modifiers.PlaceOnBottomOfForcePileWhenCanceledModifier;
import com.gempukku.swccgo.logic.modifiers.querying.ModifiersQuerying;
import com.gempukku.swccgo.logic.timing.AbstractSubActionEffect;
import com.gempukku.swccgo.logic.timing.AchievementListener;
import com.gempukku.swccgo.logic.timing.Action;
import com.gempukku.swccgo.logic.timing.PassthruEffect;

import java.util.Collections;
import java.util.List;

/**
 * Creates an effect that cancels a card being played/deployed.
 */
public class CancelCardBeingPlayedEffect extends AbstractSubActionEffect {
    private final RespondablePlayingCardEffect _playingCardEffect;

    /**
     * Creates an effect that cancels a card being played/deployed.
     * @param action the action performing this effect
     * @param playingCardEffect the playing card effect
     */
    public CancelCardBeingPlayedEffect(Action action, RespondablePlayingCardEffect playingCardEffect) {
        super(action);
        _playingCardEffect = playingCardEffect;
    }

    @Override
    public boolean isPlayableInFull(SwccgGame game) {
        return true;
    }

    @Override
    protected SubAction getSubAction(final SwccgGame game) {
        final GameState gameState = game.getGameState();
        final ModifiersQuerying modifiersQuerying = game.getModifiersQuerying();

        final PhysicalCard actionSource = _action.getActionSource();
        final String performingPlayer = _action.getPerformingPlayer();
        final PhysicalCard cardToCancel = _playingCardEffect.getCard();

        final SubAction subAction = new SubAction(_action);

        if (!_playingCardEffect.isCanceled()) {
            // Perform the process of canceling the card
            subAction.appendEffect(
                    new PassthruEffect(subAction) {
                        @Override
                        protected void doPlayEffect(SwccgGame game) {

                            if (performingPlayer != null)
                                gameState.sendMessage(performingPlayer + " cancels " + GameUtils.getCardLink(cardToCancel) + " using " + GameUtils.getCardLink(actionSource));
                            else
                                gameState.sendMessage(GameUtils.getCardLink(actionSource) + " cancels " + GameUtils.getCardLink(cardToCancel));

                            _playingCardEffect.cancel(actionSource);
                            if (actionSource != null && cardToCancel != null) {
                                AchievementListener listener = game.getAchievementListener();
                                if (listener != null
                                        && Title.It_Could_Be_Worse.equals(cardToCancel.getTitle())
                                        && (Title.Its_Worse.equals(actionSource.getTitle()) || Title.Ommni_Box_Its_Worse.equals(actionSource.getTitle())))
                                    listener.onCardFact(game, actionSource.getOwner(), "its-worse", actionSource);
                                // Achievements only: a Tallon Roll being played was canceled (report only).
                                if (listener != null && Filters.Tallon_Roll.accepts(game, cardToCancel))
                                    listener.onCardFact(game, actionSource.getOwner(), "tallon-roll-canceled", cardToCancel);
                                // Achievements only: a Lateral Damage being played was canceled (report only).
                                if (listener != null && Title.Lateral_Damage.equals(cardToCancel.getTitle()))
                                    listener.onCardFact(game, actionSource.getOwner(), "lateral-damage-canceled", actionSource);
                                // A combo card (e.g. Sense & Recoil In Fear) reports the half that canceled.
                                String sourceTitle = senseOrAlterHalf(actionSource);
                                CardCategory canceled = cardToCancel.getBlueprint() == null ? null : cardToCancel.getBlueprint().getCardCategory();
                                if (listener != null && (Title.Sense.equals(sourceTitle) || Title.Alter.equals(sourceTitle))
                                        && (canceled == CardCategory.INTERRUPT || canceled == CardCategory.EFFECT)) {
                                    String actor = actionSource.getOwner();
                                    String canceledOwner = cardToCancel.getOwner();
                                    boolean same = actor != null && actor.equals(canceledOwner);
                                    String kind = canceled == CardCategory.INTERRUPT ? "Interrupt" : "Effect";
                                    listener.onCardFact(game, actor, "sense-alter:" + sourceTitle + ":" + kind + ":" + (same ? "same" : "other"), actionSource);
                                    // Same moment, about the card that was canceled (report only).
                                    listener.onCardFact(game, actor, "sense-alter-canceled", cardToCancel);
                                }
                            }

                            // Check if card is not longer in the "void" (which means it was already moved somewhere else)
                            // or if it is to be placed out of play
                            if (cardToCancel.getZone() == Zone.VOID && !_playingCardEffect.isToBePlacedOutOfPlay()) {

                                // Check if card should be placed in Used Pile or Lost Pile
                                if (PlaceOnBottomOfForcePileWhenCanceledModifier.isPlacedOnBottomOfForcePileWhenCanceled(gameState, modifiersQuerying, cardToCancel)) {
                                    subAction.appendEffect(
                                            new PutCardsInCardPileEffect(subAction, game, Collections.singletonList(cardToCancel), Zone.FORCE_PILE, true));
                                }
                                else if (modifiersQuerying.isPlacedInUsedPileWhenCanceled(gameState, cardToCancel, performingPlayer, actionSource)) {
                                    if (actionSource != null) {
                                        gameState.activatedCard(null, actionSource);
                                    }
                                    subAction.appendEffect(
                                            new PutCardFromVoidInUsedPileEffect(subAction, performingPlayer, cardToCancel));
                                }
                                else {
                                    subAction.appendEffect(
                                            new PutCardFromVoidInLostPileEffect(subAction, performingPlayer, cardToCancel));
                                }
                            }
                        }
                    }
            );
        }
        return subAction;
    }

    @Override
    protected boolean wasActionCarriedOut() {
        return true;
    }

    /** "Sense" or "Alter" when the card carries that title (also as a combo half), else its own title. Achievements only. */
    private static String senseOrAlterHalf(PhysicalCard card) {
        List<String> titles = card.getTitles();
        if (Title.Sense.equals(card.getTitle()) || (titles != null && titles.contains(Title.Sense)))
            return Title.Sense;
        if (Title.Alter.equals(card.getTitle()) || (titles != null && titles.contains(Title.Alter)))
            return Title.Alter;
        return card.getTitle();
    }
}

