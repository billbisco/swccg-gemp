package com.gempukku.swccgo.logic.story;

import com.gempukku.swccgo.common.CardCategory;
import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.LocationPlacementDirection;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.layout.LocationPlacement;
import com.gempukku.swccgo.game.state.GameState;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * Lays out the table of a story campaign's game: every card comes out of its owner's deck, so both decks still hold all
 * their cards between the table, the hand and the Reserve Deck. Objectives stay in the deck. The Light Side goes first.
 */
public final class StoryTable {
    private StoryTable() {
    }

    public static void setUp(SwccgGame game) {
        GameState gameState = game.getGameState();
        StoryState story = gameState.getStory();
        StoryScenario scenario = story.getScenario();

        PhysicalCard before = null;
        for (StoryScenario.Site site : scenario.sites) {
            PhysicalCard location = take(game, site.side, site.card);
            gameState.addLocationToTable(game, location, placeFor(game, scenario.planet, location, before));
            story.getSites().add(location.getPermanentCardId());
            if (location.getBlueprint().getCardSubtype() != CardSubtype.SYSTEM)
                before = location;
        }
        for (StoryScenario.Placement placement : scenario.start) {
            PhysicalCard card = take(game, placement.side, placement.card);
            gameState.playCardToLocation(card, StoryRules.site(game, placement.site), card.getOwner());
            for (String id : placement.with) {
                PhysicalCard with = take(game, placement.side, id);
                boolean character = with.getBlueprint().getCardCategory() == CardCategory.CHARACTER;
                if (character && card.getBlueprint().getCardCategory() == CardCategory.STARSHIP)
                    gameState.attachCardInPilotCapacitySlot(with, card);
                else if (character)
                    gameState.attachCardInPassengerCapacitySlot(with, card);
                else
                    gameState.attachCard(with, card);
            }
        }
        if (scenario.ship != null) {
            PhysicalCard ship = take(game, scenario.ship.side, scenario.ship.card);
            gameState.stackCard(ship, StoryRules.site(game, scenario.ship.site), false, true, false);
            story.setShip(ship.getPermanentCardId());
        }

        for (Map.Entry<String, List<String>> hand : scenario.hands.entrySet())
            for (String id : hand.getValue())
                gameState.addCardToZone(take(game, hand.getKey(), id), Zone.HAND, StoryRules.playerOf(game, hand.getKey()));
        gameState.setFirstPlayer(game.getLightPlayer());
        for (String player : gameState.getPlayerOrder().getAllPlayers()) {
            gameState.shuffleReserveDeck(player);
            int size = game.getModifiersQuerying().getNumCardsToDrawInStartingHand(gameState, player);
            gameState.playerDrawsCardsIntoStartingHandFromReserveDeck(player, Math.max(0, size - gameState.getHand(player).size()));
        }
        game.getModifiersEnvironment().removeEndOfTurnModifiers();
        game.getModifiersEnvironment().removeEndOfTurnCounters();
        game.getActionsEnvironment().removeEndOfTurnActionProxies();
        game.getActionsEnvironment().addUntilEndOfGameActionProxy(new StoryRules());
        story.begin(gameState.getPlayerLifeForce(game.getLightPlayer()));
        gameState.sendMessage("Light Side goes first");
        StoryRules.say(game, scenario.lines.get("start"));
    }

    private static PhysicalCard take(SwccgGame game, String side, String blueprintId) {
        GameState gameState = game.getGameState();
        for (PhysicalCard card : new ArrayList<>(gameState.getReserveDeck(StoryRules.playerOf(game, side)))) {
            if (blueprintId.equals(card.getBlueprintId(true))) {
                gameState.removeCardsFromZone(Collections.singleton(card));
                return card;
            }
        }
        throw new IllegalStateException("The " + side + " deck has no " + blueprintId + " for the story's table");
    }

    /** To the right of the site before; a system, or the first site, goes wherever it may. Generic sites become the planet's. */
    private static LocationPlacement placeFor(SwccgGame game, String planet, PhysicalCard location, PhysicalCard before) {
        List<LocationPlacement> places = game.getGameState().getLocationPlacement(game, location, null, null);
        // A generic site needs a location of its planet on the table; the story says which planet it is on
        LocationPlacement fallback = places.isEmpty() && location.getBlueprint().getUniqueness().isPerSystem()
                ? new LocationPlacement(planet, null, null, null, null) : null;
        for (LocationPlacement place : places) {
            if (place.getDirection() == LocationPlacementDirection.REPLACE)
                continue;
            if (place.getParentSystem() != null && !planet.equals(place.getParentSystem()))
                continue;
            if (fallback == null)
                fallback = place;
            if (before != null && place.getOtherCard() == before && place.getDirection().isRightOf())
                return new LocationPlacement(place.getParentSystem(), place.getParentStarshipOrVehiclePersona(),
                        place.getParentStarshipOrVehicleCard(), before, LocationPlacementDirection.RIGHT_OF);
        }
        if (fallback == null)
            throw new IllegalStateException("No place on the table for " + location.getTitle());
        LocationPlacementDirection direction = fallback.getDirection();
        if (direction != null && !direction.isOneDirection())
            fallback.setDirection(direction.isRightOf() ? LocationPlacementDirection.RIGHT_OF : LocationPlacementDirection.LEFT_OF);
        return fallback;
    }
}
