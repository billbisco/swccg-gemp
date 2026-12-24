package com.gempukku.swccgo.game;

import java.util.List;
import java.util.ArrayList;
import com.gempukku.swccgo.logic.effects.choose.ChooseZoneOwnerEffect;
import com.gempukku.swccgo.common.PlayCardOptionId;
import com.gempukku.swccgo.common.PlayCardZoneOption;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.game.seats.SeatsInPlay;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.effects.choose.ChoosePlayerByExistingCardPileEffect;
import com.gempukku.swccgo.logic.effects.choose.ChoosePlayerBySideEffect;
import com.gempukku.swccgo.logic.effects.choose.ChoosePlayerEffect;
import com.gempukku.swccgo.logic.modifiers.ModifierFlag;
import com.gempukku.swccgo.logic.timing.Action;

/**
 * This class is used to represent a way in which a card can be played, specifically needed when an Effect card
 * can be played in multiple ways.
 */
public class PlayCardOption {
    private PlayCardOptionId _playCardOptionId;
    private String _text;
    private String _title;
    private PlayCardZoneOption _zoneOption;

    /**
     * Creates a play card option.
     * @param playCardOptionId the play card option id
     * @param zoneOption the play card zone option
     * @param text the text to show on User Interface to identify the action choice
     */
    public PlayCardOption(PlayCardOptionId playCardOptionId, PlayCardZoneOption zoneOption, String text) {
        _playCardOptionId = playCardOptionId;
        _zoneOption = zoneOption;
        _text = text;
    }

    /** What the card is called, for the rule that a Reserve Deck holds one 'insert' card of a name from opponents. */
    public PlayCardOption ofCard(String title) {
        _title = title;
        return this;
    }

    /**
     * Gets the play card option id.
     * @return the id
     */
    public PlayCardOptionId getId() {
        return _playCardOptionId;
    }

    /**
     * Gets the text show on User Interface to identify the action choice.
     * @return the text
     */
    public String getText() {
        return _text;
    }

    /**
     * Gets the zone to play the card to.
     * @return the zone
     */
    public Zone getZone() {
        return _zoneOption.getZone();
    }

    /**
     * Determines if this play card option is valid given the current game state.
     * @param playerId the player performing the play card action
     * @param gameState the game state
     * @return true if option is valid, otherwise false
     */
    public boolean isValidOption(String playerId, GameState gameState) {
        if (_zoneOption.isAsInsertCard()
                && gameState.getGame().getModifiersQuerying().hasFlagActive(gameState, ModifierFlag.MAY_NOT_DEPLOY_INSERT_CARDS, playerId)) {
            return false;
        }

        Zone zoneToCheck = _zoneOption.getZoneThatCannotBeEmpty();
        if (zoneToCheck == null)
            return true;

        int minCardsInZone = _zoneOption.getMinimumCardsInZone();

        // Check number of cards in zone for players
        if (_zoneOption.isYourZoneAnOption()
                && gameState.getCardPileSize(playerId, zoneToCheck) >= minCardsInZone)
            return true;

        if (_zoneOption.isOpponentsZoneAnOption()
                && !getOpponentsWithZone(playerId, gameState).isEmpty())
            return true;

        return false;
    }

    /** Every opponent to whose zone the card can be played. */
    private List<String> getOpponentsWithZone(String playerId, GameState gameState) {
        List<String> opponents = new ArrayList<String>(gameState.getOpponents(playerId));
        Zone zoneToCheck = _zoneOption.getZoneThatCannotBeEmpty();
        if (zoneToCheck != null)
            opponents.removeIf(opponent -> gameState.getCardPileSize(opponent, zoneToCheck) < _zoneOption.getMinimumCardsInZone());
        if (_zoneOption.isAsInsertCard())
            opponents.removeIf(opponent -> !mayInsert(playerId, opponent, gameState));
        return opponents;
    }

    /** With more than two players: one 'insert' card of a name from opponents in each Reserve Deck, or by the table option one from each of them. */
    private boolean mayInsert(String playerId, String deckOwner, GameState gameState) {
        SeatsInPlay seats = gameState.getSeatsInPlay();
        if (seats == null || _title == null)
            return true;
        for (PhysicalCard card : gameState.getReserveDeck(deckOwner, false)) {
            if (card.isInserted() && !deckOwner.equals(card.getOwner()) && card.getTitles().contains(_title)
                    && (playerId.equals(card.getOwner()) || !seats.isInsertCardFromEachPlayer()))
                return false;
        }
        return true;
    }

    /**
     * Gets the zone owner if the card can only be played to one zone owner.
     * If null is returned, then getChoosePlayerZoneEffect should be called to get an effect to choose the zone owner.
     * @param playerId the player performing the play card action
     * @param gameState the game state
     * @return the zone owner to play the card to, or null
     */
    public String getZoneOwner(String playerId, GameState gameState) {
        if (_zoneOption.isYourZoneAnOption() && !_zoneOption.isOpponentsZoneAnOption())
            return playerId;

        if (!_zoneOption.isYourZoneAnOption() && _zoneOption.isOpponentsZoneAnOption())
            return gameState.getSeatsInPlay() != null ? null : gameState.getOpponent(playerId);

        return null;
    }

    /**
     * Gets the effect that the specified action should perform to determine which player's zone to choose.
     * @param action the play card action
     * @param playerId the player performing the play card action
     * @param gameState the game state
     * @return the zone owner to play the card to, or null
     */
    public ChoosePlayerEffect getChoosePlayerZoneEffect(Action action, String playerId, GameState gameState) {
        if (gameState.getSeatsInPlay() != null && _zoneOption.isOpponentsZoneAnOption()) {
            List<String> players = getOpponentsWithZone(playerId, gameState);
            Zone zone = _zoneOption.getZoneThatCannotBeEmpty();
            if (_zoneOption.isYourZoneAnOption() && (zone == null || gameState.getCardPileSize(playerId, zone) >= _zoneOption.getMinimumCardsInZone()))
                players.add(0, playerId);
            return new ChooseZoneOwnerEffect(action, playerId, players);
        }
        if (!_zoneOption.isYourZoneAnOption() || !_zoneOption.isOpponentsZoneAnOption())
            throw new UnsupportedOperationException("Both players' zones were not an option");

        Zone zoneToChoose = _zoneOption.getZoneThatCannotBeEmpty();
        if (zoneToChoose != null) {
            if (gameState.isZoneEmpty(playerId, zoneToChoose)
                    && gameState.isZoneEmpty(gameState.getOpponent(playerId), zoneToChoose)) {
                throw new UnsupportedOperationException("Neither players' " + zoneToChoose.getHumanReadable() + " exist");
            }

            return new ChoosePlayerByExistingCardPileEffect(action, playerId, zoneToChoose);
        }
        else {
            return new ChoosePlayerBySideEffect(action, playerId);
        }
    }
}
