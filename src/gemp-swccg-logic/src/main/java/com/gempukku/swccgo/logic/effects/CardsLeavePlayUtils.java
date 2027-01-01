package com.gempukku.swccgo.logic.effects;

import com.gempukku.swccgo.common.CardCategory;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.modifiers.querying.ModifiersQuerying;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public class CardsLeavePlayUtils {

    /**
     * Figures out the cards also leave play (or released) when the specified cards are leaving the table.
     * @param game the game
     * @param cardsLeavingPlay the cards leaving the table
     * @param releaseCaptives true if captives are released, otherwise false
     * @param additionalToLeavePlay additional cards to leave play (since attached/aboard cards leaving play) are added to this list
     * @param releasedCaptives cards that are released are added to this list (since escort is leaving play, unless not releasing captives)
     */
    public static void cardsToLeavePlay(SwccgGame game, Collection<PhysicalCard> cardsLeavingPlay, boolean releaseCaptives,
                                        Collection<PhysicalCard> additionalToLeavePlay, Collection<PhysicalCard> releasedCaptives) {
        for (PhysicalCard card : cardsLeavingPlay) {
            cardsToLeavePlay(game, cardsLeavingPlay, card, releaseCaptives, additionalToLeavePlay, releasedCaptives);
        }
    }

    private static void cardsToLeavePlay(SwccgGame game, Collection<PhysicalCard> cardsLeavingPlay, PhysicalCard card, boolean releaseCaptives,
                                         Collection<PhysicalCard> additionalToLeavePlay, Collection<PhysicalCard> releasedCaptives) {
        GameState gameState = game.getGameState();
        ModifiersQuerying modifiersQuerying = game.getModifiersQuerying();

        List<PhysicalCard> attachedCards = gameState.getAttachedCards(card, true);
        for (PhysicalCard attachedCard : attachedCards) {

            // If card not already checked.
            if (!cardsLeavingPlay.contains(attachedCard)
                    && !additionalToLeavePlay.contains(attachedCard)
                    && !releasedCaptives.contains(attachedCard)) {
                // If releasing captives, then captives are added to release list.
                if (releaseCaptives && attachedCard.isCaptive()) {
                    releasedCaptives.add(attachedCard);
                }
                else {
                    additionalToLeavePlay.add(attachedCard);
                    cardsToLeavePlay(game, cardsLeavingPlay, attachedCard, false, additionalToLeavePlay, releasedCaptives);
                }
            }
        }

        // If card is a starship or vehicle also, check for any related starship/vehicle sites
        if (card.getBlueprint().getCardCategory() == CardCategory.STARSHIP || card.getBlueprint().getCardCategory() == CardCategory.VEHICLE) {
            Collection<PhysicalCard> nonuniqueStarshipVehicleSites = Filters.filterTopLocationsOnTable(game,
                    Filters.and(Filters.or(Filters.starship_site, Filters.vehicle_site), Filters.siteOfStarshipOrVehicle(card)));

            for (PhysicalCard nonuniqueStarshipVehicleSite : nonuniqueStarshipVehicleSites) {

                // Unique starship/vehicle sites (e.g. Executor: Main Corridor) do not leave play with their starship/vehicle
                if (nonuniqueStarshipVehicleSite.getBlueprint().getRelatedStarshipOrVehiclePersona() != null) {
                    continue;
                }

                // If card not already checked.
                if (!cardsLeavingPlay.contains(nonuniqueStarshipVehicleSite)
                        && !additionalToLeavePlay.contains(nonuniqueStarshipVehicleSite)
                        && !releasedCaptives.contains(nonuniqueStarshipVehicleSite)) {
                    additionalToLeavePlay.add(nonuniqueStarshipVehicleSite);
                    cardsToLeavePlay(game, cardsLeavingPlay, nonuniqueStarshipVehicleSite, false, additionalToLeavePlay, releasedCaptives);
                }
            }
        }

        // If card is a top location, check for any cards directly at the location and any converted locations under it.
        if (card.getZone() == Zone.LOCATIONS) {
            List<PhysicalCard> cardsAtLocation = gameState.getCardsAtLocation(card);
            for (PhysicalCard cardAtLocation : cardsAtLocation) {

                // If card not already checked.
                if (!cardsLeavingPlay.contains(cardAtLocation)
                        && !additionalToLeavePlay.contains(cardAtLocation)
                        && !releasedCaptives.contains(cardAtLocation)) {
                    additionalToLeavePlay.add(cardAtLocation);
                    cardsToLeavePlay(game, cardsLeavingPlay, cardAtLocation, false, additionalToLeavePlay, releasedCaptives);
                }
            }

            List<PhysicalCard> convertedLocations = gameState.getConvertedLocationsUnderTopLocation(card);
            for (PhysicalCard convertedLocation : convertedLocations) {

                // If card not already checked.
                if (!cardsLeavingPlay.contains(convertedLocation)
                        && !additionalToLeavePlay.contains(convertedLocation)
                        && !releasedCaptives.contains(convertedLocation)) {
                    additionalToLeavePlay.add(convertedLocation);
                }
            }

            for (PhysicalCard gate : gameState.getVisualRowCardsInOrder()) {
                if (gate.getZone() != Zone.BETWEEN_SITES) {
                    continue;
                }
                PhysicalCard left = gameState.getBetweenSiteLeft(gate);
                PhysicalCard right = gameState.getBetweenSiteRight(gate);
                if ((left == null || left.getCardId() != card.getCardId())
                        && (right == null || right.getCardId() != card.getCardId())) {
                    continue;
                }
                if (!cardsLeavingPlay.contains(gate)
                        && !additionalToLeavePlay.contains(gate)
                        && !releasedCaptives.contains(gate)) {
                    additionalToLeavePlay.add(gate);
                    cardsToLeavePlay(game, cardsLeavingPlay, gate, false, additionalToLeavePlay, releasedCaptives);
                }
            }
        }

        // If card is a Space Slug, check for cards at a related Space Slug Belly
        if (Filters.Space_Slug.accepts(game, card)) {
            PhysicalCard spaceSlugBelly = Filters.findFirstFromTopLocationsOnTable(game,
                    Filters.and(Filters.Space_Slug_Belly, Filters.relatedSite(card)));
            if (spaceSlugBelly != null) {

                Collection<PhysicalCard> cardsAtLocation = Filters.filterAllOnTable(game, Filters.at(spaceSlugBelly));
                for (PhysicalCard cardAtLocation : cardsAtLocation) {

                    // If card not already checked.
                    if (!cardsLeavingPlay.contains(cardAtLocation)
                            && !additionalToLeavePlay.contains(cardAtLocation)
                            && !releasedCaptives.contains(cardAtLocation)) {
                        additionalToLeavePlay.add(cardAtLocation);
                        cardsToLeavePlay(game, cardsLeavingPlay, cardAtLocation, false, additionalToLeavePlay, releasedCaptives);
                    }
                }
            }
        }

        // Check stacked cards
        List<PhysicalCard> stackedCards = gameState.getStackedCards(card);
        for (PhysicalCard stackedCard : stackedCards) {

            // If card not already checked.
            if (!cardsLeavingPlay.contains(stackedCard)
                    && !additionalToLeavePlay.contains(stackedCard)
                    && !releasedCaptives.contains(stackedCard)) {
                additionalToLeavePlay.add(stackedCard);
                cardsToLeavePlay(game, cardsLeavingPlay, stackedCard, false, additionalToLeavePlay, releasedCaptives);
            }
        }
    }

    /**
     * Of the cards about to leave the table (to the Lost Pile), figures out which ones go to Used Pile instead, because
     * they are sites whose leaving table is modified to place them and all cards there in Used Pile, or cards at such sites.
     * Must be called while the cards are still on table.
     * @param game the game
     * @param cardsLeavingTable the cards about to leave the table
     * @return the cards that go to Used Pile instead
     */
    public static Set<PhysicalCard> cardsToUsedPileBecauseSiteLeavesTable(SwccgGame game, Collection<PhysicalCard> cardsLeavingTable) {
        GameState gameState = game.getGameState();
        ModifiersQuerying modifiersQuerying = game.getModifiersQuerying();
        Set<PhysicalCard> sites = new LinkedHashSet<PhysicalCard>();
        for (PhysicalCard card : cardsLeavingTable) {
            if (card.getZone() == Zone.LOCATIONS
                    && modifiersQuerying.isSiteAndCardsTherePlacedInUsedPileWhenLeavesTable(gameState, card)) {
                sites.add(card);
            }
        }
        Set<PhysicalCard> result = new LinkedHashSet<PhysicalCard>(sites);
        if (sites.isEmpty()) {
            return result;
        }
        for (PhysicalCard card : cardsLeavingTable) {
            if (sites.contains(card))
                continue;
            PhysicalCard location = modifiersQuerying.getLocationThatCardIsAt(gameState, card);
            if (location != null && sites.contains(location)
                    && modifiersQuerying.isCardPlacedInUsedPileWhenSiteLeavesTable(gameState, location, card)) {
                result.add(card);
            }
        }
        return result;
    }

    /**
     * Of the cards about to leave the table (by any means, not only to the Lost Pile), takes out the ones that go to
     * Used Pile instead (see cardsToUsedPileBecauseSiteLeavesTable) and removes them from both collections.
     * Must be called while the cards are still on table.
     * @param game the game
     * @param cardsLeavingTable the cards about to leave the table
     * @param attachedCardsLeavingTable the attached (and other additional) cards about to leave the table
     * @return the cards that go to Used Pile instead
     */
    public static Set<PhysicalCard> takeCardsToUsedPileBecauseSiteLeavesTable(SwccgGame game, Collection<PhysicalCard> cardsLeavingTable, Collection<PhysicalCard> attachedCardsLeavingTable) {
        List<PhysicalCard> all = new ArrayList<PhysicalCard>(cardsLeavingTable);
        all.addAll(attachedCardsLeavingTable);
        Set<PhysicalCard> result = cardsToUsedPileBecauseSiteLeavesTable(game, all);
        cardsLeavingTable.removeAll(result);
        attachedCardsLeavingTable.removeAll(result);
        return result;
    }
}
