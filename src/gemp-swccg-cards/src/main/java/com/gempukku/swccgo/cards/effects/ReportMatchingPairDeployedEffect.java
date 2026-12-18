package com.gempukku.swccgo.cards.effects;

import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.timing.AchievementListener;
import com.gempukku.swccgo.logic.timing.Action;
import com.gempukku.swccgo.logic.timing.PassthruEffect;

/**
 * Report-only: after Squadron Assignments, Get To Your Ships! or Combat Response deployed a starfighter and its matching
 * pilot together, tells the achievement listener which starfighter it was. Changes nothing in the game.
 */
public class ReportMatchingPairDeployedEffect extends PassthruEffect {
    private final String _playerId;
    private final PhysicalCard _revealedCard;

    /**
     * @param action the card's action
     * @param playerId the player deploying the pair
     * @param revealedCard the starfighter or pilot revealed from hand
     */
    public ReportMatchingPairDeployedEffect(Action action, String playerId, PhysicalCard revealedCard) {
        super(action);
        _playerId = playerId;
        _revealedCard = revealedCard;
    }

    @Override
    protected void doPlayEffect(SwccgGame game) {
        AchievementListener listener = game.getAchievementListener();
        if (listener == null || _revealedCard == null)
            return;
        PhysicalCard starfighter = Filters.character.accepts(game, _revealedCard) ? _revealedCard.getAttachedTo() : _revealedCard;
        if (starfighter == null || starfighter.getZone() == null || !starfighter.getZone().isInPlay()
                || !Filters.starfighter.accepts(game, starfighter))
            return;
        for (PhysicalCard pilot : game.getGameState().getPilotCardsAboard(game.getModifiersQuerying(), starfighter, false)) {
            if (game.getModifiersQuerying().isMatchingPair(game.getGameState(), pilot, starfighter)) {
                listener.onCardFact(game, _playerId, "matching-pair-deployed", starfighter);
                return;
            }
        }
    }
}
