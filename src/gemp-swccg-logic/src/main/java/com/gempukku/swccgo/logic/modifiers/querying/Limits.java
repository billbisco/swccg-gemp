package com.gempukku.swccgo.logic.modifiers.querying;

import com.gempukku.swccgo.common.GameTextActionId;
import com.gempukku.swccgo.common.Persona;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.TitleComponent;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.logic.modifiers.LimitCounter;

public interface Limits extends BaseQuery {
    LimitCounter getUntilStartOfPhaseLimitCounter(PhysicalCard card, String playerId, int gameTextSourceCardId, GameTextActionId gameTextActionId, Phase phase);
    LimitCounter getUntilEndOfPhaseLimitCounter(PhysicalCard card, String playerId, int gameTextSourceCardId, GameTextActionId gameTextActionId, Phase phase);
    LimitCounter getUntilEndOfBattleLimitCounter(PhysicalCard card, String playerId, int gameTextSourceCardId, GameTextActionId gameTextActionId);
    LimitCounter getUntilEndOfAttackLimitCounter(PhysicalCard card, String playerId, int gameTextSourceCardId, GameTextActionId gameTextActionId);
    LimitCounter getUntilEndOfDuelLimitCounter(PhysicalCard card, String playerId, int gameTextSourceCardId, GameTextActionId gameTextActionId);
    LimitCounter getUntilEndOfTurnLimitCounter(PhysicalCard card, String playerId, int gameTextSourceCardId, GameTextActionId gameTextActionId);
    /**
     * The name under which the uses of a card's title are counted. In a game for more than two each owner has a count of
     * their own, because several players of one side may have the same card.
     */
    String getLimitTitle(PhysicalCard card, String title);

    LimitCounter getUntilEndOfTurnForCardTitleLimitCounter(String title, GameTextActionId cardAction);
    LimitCounter getUntilEndOfCaptivityLimitCounter(String title, GameTextActionId cardAction, PhysicalCard captive);
    LimitCounter getPerRaceTotalLimitCounter(String title, GameTextActionId cardAction, float raceTotal);
    LimitCounter getUntilEndOfGameLimitCounter(String title, GameTextActionId cardAction);
    LimitCounter getUntilEndOfForceDrainLimitCounter(String title, GameTextActionId cardAction);
    LimitCounter getUntilEndOfForceLossLimitCounter(PhysicalCard card, String playerId, int gameTextSourceCardId, GameTextActionId gameTextActionId);
    LimitCounter getCardTitlePlayedTurnLimitCounter(String title);
    LimitCounter getTitleComponentPlayedTurnLimitCounter(TitleComponent component);

    /**
     * How often the title component was played this turn, as it counts for this card: by its owner alone in a game for
     * more than two, by both players otherwise.
     */
    LimitCounter getTitleComponentPlayedTurnLimitCounter(PhysicalCard card, TitleComponent component);

    /**
     * Records that the specified persona was played this turn.
     * Shared for both players, like unique title played this turn.
     */
    void recordPersonaPlayedThisTurn(Persona persona);

    /**
     * Records that the persona was played this turn with this card: for its owner alone in a game for more than two.
     */
    void recordPersonaPlayedThisTurn(PhysicalCard card, Persona persona);

    /**
     * Determines if the specified persona has already been played this turn.
     */
    boolean isPersonaPlayedThisTurn(Persona persona);

    /**
     * Determines if the persona has already been played this turn, as it counts for this card.
     */
    boolean isPersonaPlayedThisTurn(PhysicalCard card, Persona persona);
}
