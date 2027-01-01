package com.gempukku.swccgo.logic.modifiers.querying;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgBuiltInCardBlueprint;
import com.gempukku.swccgo.game.SwccgCardBlueprint;
import com.gempukku.swccgo.game.seats.SeatsInPlay;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.GameUtils;
import com.gempukku.swccgo.logic.modifiers.*;

import java.util.*;

/**
 * A sort of "miscellaneous" subinterface for handling anything relating to cards that isn't better placed on a
 * more specific subinterface.
 */
public interface CardTraits extends BaseQuery, Limits, Piloting, Weapons {

    /**
     * Determines if the limit of how may times a card with any titles of the specified card can be played per turn has
     * been reached.
     * @param gameState the game state
     * @param card the card
     * @return true if the limit has been reached, otherwise false
     */
    default boolean isPlayingCardTitleTurnLimitReached(GameState gameState, PhysicalCard card) {
        if (gameState.getCurrentPhase()== Phase.PLAY_STARTING_CARDS)
            return false;
        if (gameState.getSeatsInPlay() != null && getUniqueCardsFor(gameState, card) == SeatsInPlay.UniqueCards.UNLIMITED)
            return false;

        boolean constrained = false;
        for (TitleComponent component : card.getTitleComponents()) {
            Uniqueness uniqueness = getComponentUniqueness(gameState, card, component);
            if (uniqueness == null || uniqueness == Uniqueness.UNRESTRICTED || uniqueness.isPerSystem()) continue;
            constrained = true;
            if (uniqueness.getValue() <= getTitleComponentPlayedTurnLimitCounter(card, component).getUsedLimit()) return true;
        }
        if (!constrained) return false;

        // Personas are unique this turn for both players; once a persona has been played,
        // other cards of that persona (including different titles) may not be played this turn.
        Set<Persona> personas = new HashSet<Persona>(card.getBlueprint().getPersonas());
        personas.addAll(getPersonas(gameState, card));
        for (Persona persona : personas) {
            if (isPersonaPlayedThisTurn(card, persona)) {
                return true;
            }
        }

        return false;
    }

    /**
     * Determines if the limit of the number of cards on table (or out of play) with same title or persona as the specified
     * card has been reached.
     * @param gameState the game state
     * @param card the card
     * @return true if the limit has been reached, otherwise false
     */
    default boolean isUniquenessOnTableLimitReached(GameState gameState, PhysicalCard card) {
        SwccgCardBlueprint blueprint = card.getBlueprint();
        SwccgBuiltInCardBlueprint permanentWeapon = null;
        Filter countedWithSeats = gameState.getSeatsInPlay() == null ? null
                : Filters.and(Filters.not(card), getCardsCountedForUniqueness(gameState, card.getOwner()));

        // Get any personas (including any permanents aboard).
        Set<Persona> personas = new HashSet<Persona>(getPersonas(gameState, card));
        List<SwccgBuiltInCardBlueprint> permanentsAboard = getPermanentsAboard(gameState, card);
        for (SwccgBuiltInCardBlueprint permanentAboard : permanentsAboard) {
            personas.addAll(permanentAboard.getPersonas(game()));
        }

        // Only check "out of play" for characters, starships, and vehicles
        if (blueprint.getCardCategory() == CardCategory.CHARACTER || blueprint.getCardCategory() == CardCategory.STARSHIP || blueprint.getCardCategory() == CardCategory.VEHICLE) {
            for (Persona persona : personas) {
                if (!Filters.filterCount(getCardsOutOfPlayFor(gameState, card.getOwner()), gameState.getGame(), 1, Filters.persona(persona)).isEmpty()) {
                    return true;
                }
            }
            // Add any permanent weapon personas
            permanentWeapon = getPermanentWeapon(gameState, card);
            if (permanentWeapon != null) {
                personas.addAll(permanentWeapon.getPersonas(game()));
            }
        }

        // Check uniqueness of any personas (within the card) on table
        for (Persona persona : personas) {
            if (countedWithSeats != null) {
                if (Filters.canSpotForUniquenessChecking(gameState.getGame(), Filters.and(countedWithSeats, isOrHasPermanent(Filters.persona(persona)))))
                    return true;
                continue;
            }

            // cards owned by the same player
            if (Filters.canSpotForUniquenessChecking(gameState.getGame(), Filters.and(Filters.your(card), Filters.not(card), Filters.or(Filters.persona(persona), Filters.hasPermanentAboard(Filters.persona(persona)), Filters.hasPermanentWeapon(Filters.persona(persona)))))) {
                return true;
            }

            // opponent's cards that are stolen
            if (Filters.canSpotForUniquenessChecking(gameState.getGame(), Filters.and(Filters.opponents(card), Filters.stolen, Filters.not(card), Filters.or(Filters.persona(persona), Filters.hasPermanentAboard(Filters.persona(persona)), Filters.hasPermanentWeapon(Filters.persona(persona)))))) {
                return true;
            }

            // anybody's cards, with the original persona rule
            if (gameState.isOnePersonaForAll() && Filters.canSpotForUniquenessChecking(gameState.getGame(), Filters.and(Filters.not(card), isOrHasPermanent(Filters.persona(persona))))) {
                return true;
            }

            // any captives (check for the light side player only)
            if (Filters.canSpotForUniquenessChecking(gameState.getGame(), Filters.and(gameState.getCaptivesCountedForUniqueness(card.getOwner()), Filters.not(card), Filters.or(Filters.persona(persona), Filters.hasPermanentAboard(Filters.persona(persona)), Filters.hasPermanentWeapon(Filters.persona(persona)))))) {
                return true;
            }
        }

        // Each component has its own pool; a combo must not sum unrelated titles together.
        for (TitleComponent component : card.getTitleComponents()) {
            Uniqueness uniqueness = getComponentUniqueness(gameState, card, component);
            if (uniqueness == null || uniqueness == Uniqueness.UNRESTRICTED || uniqueness.isPerSystem()) continue;
            Filter identity = Filters.titleComponent(component);
            Filter filterForUniqueness = Filters.and(Filters.not(card), identity);
            if (blueprint.getCardCategory() == CardCategory.LOCATION) {
                filterForUniqueness = Filters.and(filterForUniqueness, Filters.owner(card.getOwner()), Filters.not(Filters.collapsed), Filters.not(Filters.perSystemUniqueness));
            } else if (countedWithSeats != null) {
                filterForUniqueness = Filters.and(countedWithSeats, isOrHasPermanent(identity));
            } else {
                // #176 (Bill 2026-11-05): in a same-side game uniqueness is per player: the player's own cards, plus
                // opponent's cards the player has stolen (as for personas above). In a Light vs Dark game the opponent's
                // cards still count, which is what lets a card convert its opposite-side version.
                if (gameState.isSameSideGame() && !gameState.isOnePersonaForAll())
                    filterForUniqueness = Filters.and(filterForUniqueness, Filters.or(Filters.your(card), Filters.and(Filters.opponents(card), Filters.stolen)));
                filterForUniqueness = Filters.or(filterForUniqueness,
                        Filters.and(Filters.your(card), Filters.not(card), Filters.hasPermanentAboard(identity)),
                        Filters.and(Filters.your(card), Filters.not(card), Filters.hasPermanentWeapon(identity)));
            }
            if (uniqueness.getValue() <= Filters.countForUniquenessChecking(gameState.getGame(), filterForUniqueness)) return true;
            if (uniqueness == Uniqueness.UNIQUE
                    && (blueprint.getCardCategory() == CardCategory.CHARACTER || blueprint.getCardCategory() == CardCategory.STARSHIP || blueprint.getCardCategory() == CardCategory.VEHICLE)
                    && !Filters.Jabbas_Prize.accepts(gameState, query(), card)
                    && !Filters.filterCount(gameState.getAllOutOfPlayCards(), gameState.getGame(), 1, isTrueOutOfPlay(gameState) ? identity : Filters.and(Filters.your(card), identity)).isEmpty()) return true;
        }

        // Check its permanent weapon by title (if any)
        if (permanentWeapon != null) {
            String weaponTitle = permanentWeapon.getTitle(game());
            Uniqueness weaponUniqueness = permanentWeapon.getUniqueness();

            if (weaponUniqueness != null) {

                Filter counted = countedWithSeats == null ? Filters.not(card) : countedWithSeats;
                int count = Filters.countForUniquenessChecking(gameState.getGame(), Filters.and(counted, isOrHasPermanent(Filters.title(weaponTitle))));

                if (weaponUniqueness == Uniqueness.UNIQUE
                        && count > 0) {
                    return true;
                }

                if (weaponUniqueness.getValue() <= count) {
                    return true;
                }
            }
        }

        return false;
    }

    private static Filter isOrHasPermanent(Filter identity) {
        return Filters.or(identity, Filters.hasPermanentAboard(identity), Filters.hasPermanentWeapon(identity));
    }

    /**
     * With more than two players: whose copies count against each other when this card is played, the table option for
     * unique cards. It is about cards that deploy; everything else stays one for each player.
     */
    default SeatsInPlay.UniqueCards getUniqueCardsFor(GameState gameState, PhysicalCard card) {
        CardCategory category = card.getBlueprint().getCardCategory();
        if (category == CardCategory.LOCATION || category == CardCategory.INTERRUPT || Filters.or(Filters.Objective, Filters.Defensive_Shield).accepts(gameState, query(), card))
            return SeatsInPlay.UniqueCards.PER_PLAYER;
        return getUniqueCardsNow(gameState);
    }

    /** Nobody may be kept from starting by somebody else's starting cards. */
    private static SeatsInPlay.UniqueCards getUniqueCardsNow(GameState gameState) {
        SeatsInPlay.UniqueCards option = gameState.getSeatsInPlay().getUniqueCards();
        return gameState.getCurrentPhase() == Phase.PLAY_STARTING_CARDS && option != SeatsInPlay.UniqueCards.UNLIMITED
                ? SeatsInPlay.UniqueCards.PER_PLAYER : option;
    }

    /**
     * With more than two players: the cards on table, locations aside, that count against the uniqueness of a card of
     * this player.
     */
    default Filter getCardsCountedForUniqueness(GameState gameState, String playerId) {
        Filter ofPlayer = Filters.or(Filters.your(playerId), Filters.and(Filters.opponents(playerId), Filters.stolen));
        Filter others = switch (getUniqueCardsNow(gameState)) {
            case PER_PLAYER -> ofPlayer;
            case PER_TEAM -> Filters.or(ofPlayer, Filters.not(Filters.opponents(playerId)));
            case ONE_FOR_ALL -> Filters.any;
            case UNLIMITED -> Filters.none;
        };
        Filter onePerPlayer = Filters.or(Filters.Objective, Filters.Defensive_Shield);
        return Filters.or(Filters.and(onePerPlayer, ofPlayer), Filters.and(Filters.not(onePerPlayer), others));
    }

    /**
     * The cards out of play that stop this player from playing the same unique character, starship or vehicle again: the
     * player's own, or everybody's with the table option "True out of play". What a card text calls "out of play" is always
     * everybody's (GameState.getAllOutOfPlayCards).
     */
    default Collection<PhysicalCard> getCardsOutOfPlayFor(GameState gameState, String playerId) {
        if (isTrueOutOfPlay(gameState))
            return gameState.getAllOutOfPlayCards();
        Collection<PhysicalCard> cards = new LinkedList<>(gameState.getOutOfPlayPile(playerId));
        cards.addAll(getCardsConsideredOutOfPlay(gameState));
        return Filters.filter(cards, gameState.getGame(), Filters.your(playerId));
    }

    private boolean isTrueOutOfPlay(GameState gameState) {
        return gameState.getSeatsInPlay() != null && gameState.getSeatsInPlay().isTrueOutOfPlay();
    }

    default Collection<PhysicalCard> getCardsConsideredOutOfPlay(GameState gameState) {
        Collection<PhysicalCard> cards = new HashSet<PhysicalCard>();
        for(PhysicalCard card: Filters.filterStacked(gameState.getGame(), Filters.any)) {
            if (!getModifiersAffectingCard(gameState, ModifierType.CONSIDERED_OUT_OF_PLAY, card).isEmpty())
                cards.add(card);
        }
        for(PhysicalCard card: Filters.filterActive(gameState.getGame(), null, SpotOverride.INCLUDE_ALL, Filters.any)) {
            if (!getModifiersAffectingCard(gameState, ModifierType.CONSIDERED_OUT_OF_PLAY, card).isEmpty())
                cards.add(card);
        }

        return cards;
    }

    default Collection<PhysicalCard> getCardsForPersonaChecking(String playerId) {
        Collection<PhysicalCard> cards = new LinkedList<>();
        boolean withSeats = game().getGameState().getSeatsInPlay() != null;
        //my cards on table
        cards.addAll(Filters.filterAllOnTable(game(), withSeats ? getCardsCountedForUniqueness(game().getGameState(), playerId) : Filters.your(playerId)));

        //cards in my out of play pile
        cards.addAll(game().getGameState().getOutOfPlayPile(playerId));

        //my cards that are considered out of play
        cards.addAll(Filters.filter(game().getModifiersQuerying().getCardsConsideredOutOfPlay(game().getGameState()), game(), Filters.your(playerId)));

        //anybody's cards out of play, with the option for that
        if (isTrueOutOfPlay(game().getGameState()))
            cards.addAll(game().getGameState().getAllOutOfPlayCards());

        if (withSeats)
            return cards;

        //opponent's cards on table that are stolen
        cards.addAll(Filters.filterAllOnTable(game(), Filters.and(Filters.opponents(playerId), Filters.stolen)));

        //captives on table (only for the light side player)
        cards.addAll(Filters.filterAllOnTable(game(), game().getGameState().getCaptivesCountedForUniqueness(playerId)));

        return cards;
    }

    /**
     * Determines if the card is placed in Used Pile (instead of Lost Pile) when canceled by the specified player and card.
     * @param gameState the game state
     * @param card the card being canceled
     * @param canceledByPlayerId the player canceling the card
     * @param canceledByCard the card canceling the card
     * @return true if card is to be placed in Used Pile, otherwise false
     */
    default boolean isPlacedInUsedPileWhenCanceled(GameState gameState, PhysicalCard card, String canceledByPlayerId, PhysicalCard canceledByCard) {
        for (Modifier modifier : getModifiersAffectingCard(gameState, ModifierType.PLACE_IN_USED_PILE_WHEN_CANCELED, card)) {
            if (modifier.isPlacedInUsedPileWhenCanceled(gameState, query(), canceledByPlayerId, canceledByCard)) {
                return true;
            }
        }
        return false;
    }

    default boolean isPlacedOutOfPlayWhenPlayedAsSubtype(GameState gameState, PhysicalCard card, CardSubtype subtype) {
        for (Modifier m:getModifiersAffectingCard(gameState, ModifierType.PLACED_OUT_OF_PLAY_WHEN_COMPLETED, card)) {
            if (((InterruptPlacedOutOfPlayWhenCompletedModifier)m).affectsSubtype(subtype))
                return true;
        }
        return false;
    }

    default boolean isForfeitedToUsedPile(GameState gameState, PhysicalCard card) {
        return !getModifiersAffectingCard(gameState, ModifierType.FORFEITED_TO_USED_PILE, card).isEmpty();
    }

    /**
     * Determines if the specified site, when it leaves table (instead of being lost), is placed in its owner's Used Pile
     * together with all cards there.
     * @param gameState the game state
     * @param site the site
     * @return true or false
     */
    default boolean isSiteAndCardsTherePlacedInUsedPileWhenLeavesTable(GameState gameState, PhysicalCard site) {
        return !getModifiersAffectingCard(gameState, ModifierType.SITE_AND_CARDS_THERE_TO_USED_PILE_WHEN_LEAVES_TABLE, site).isEmpty();
    }

    /**
     * Gets the amount of extra Force the specified player must first use to flip over a 'bluff card' at the specified
     * location.
     * @param gameState the game state
     * @param location the location the 'bluff cards' are stacked on
     * @param playerId the player flipping the 'bluff card'
     * @return the amount of Force
     */
    default int getExtraForceCostToFlipBluffCard(GameState gameState, PhysicalCard location, String playerId) {
        int result = 0;
        for (Modifier modifier : getModifiersAffectingCard(gameState, ModifierType.EXTRA_FORCE_COST_TO_FLIP_BLUFF_CARD, location)) {
            if (modifier.isForPlayer(playerId)) {
                result += modifier.getValue(gameState, query(), location);
            }
        }
        return Math.max(0, result);
    }

    /**
     * Determines if the specified card at the specified site goes to Used Pile with the site when the site leaves table
     * (see isSiteAndCardsTherePlacedInUsedPileWhenLeavesTable).
     * @param gameState the game state
     * @param site the site
     * @param cardThere a card at the site
     * @return true or false
     */
    default boolean isCardPlacedInUsedPileWhenSiteLeavesTable(GameState gameState, PhysicalCard site, PhysicalCard cardThere) {
        for (Modifier modifier : getModifiersAffectingCard(gameState, ModifierType.SITE_AND_CARDS_THERE_TO_USED_PILE_WHEN_LEAVES_TABLE, site)) {
            String owner = (modifier instanceof SiteAndCardsThereToUsedPileWhenLeavesTableModifier)
                    ? ((SiteAndCardsThereToUsedPileWhenLeavesTableModifier) modifier).getCardsThereOwner() : null;
            if (owner == null || owner.equals(cardThere.getOwner()))
                return true;
        }
        return false;
    }

    /**
     * Determines if a card is lost anytime it is about to be stolen.
     * @param gameState the game state
     * @param card a card
     * @return true if card is lost anytime it is about to be stolen, otherwise false
     */
    default boolean isLostIfAboutToBeStolen(GameState gameState, PhysicalCard card) {
        return !getModifiersAffectingCard(gameState, ModifierType.LOST_IF_ABOUT_TO_BE_STOLEN, card).isEmpty();
    }

    default boolean isMatchingPair(GameState gameState, PhysicalCard character, PhysicalCard starshipVehicleOrWeapon) {
        if (character.getBlueprint().getCardCategory()==CardCategory.CHARACTER) {
            SwccgCardBlueprint characterBlueprint = character.getBlueprint();

            // Do checking based on if other card is starship, vehicle, or weapon
            if (starshipVehicleOrWeapon.getBlueprint().getCardCategory()==CardCategory.STARSHIP) {
                SwccgCardBlueprint starshipBlueprint = starshipVehicleOrWeapon.getBlueprint();

                // Check if the character has the starship as matching (or vice versa)
                if (characterBlueprint.getMatchingStarshipFilter().accepts(gameState, query(), starshipVehicleOrWeapon)
                        || starshipBlueprint.getMatchingPilotFilter().accepts(gameState, query(), character)
                        || !getModifiersAffectingCard(gameState, ModifierType.CONSIDERED_MATCHING_PILOT, character).isEmpty()) {

                    // Further check that the character is a valid pilot for the starship
                    if (Filters.pilot.accepts(gameState, query(), character)
                            && starshipBlueprint.getValidPilotFilter(starshipVehicleOrWeapon.getOwner(),gameState.getGame(),
                                starshipVehicleOrWeapon,false).accepts(gameState, query(), character))
                        return true;
                }
            }
            else if (starshipVehicleOrWeapon.getBlueprint().getCardCategory()==CardCategory.VEHICLE) {
                SwccgCardBlueprint vehicleBlueprint = starshipVehicleOrWeapon.getBlueprint();
                // Creature and transport vehicles are not 'piloted'
                if (vehicleBlueprint.getCardSubtype()==CardSubtype.CREATURE
                        || vehicleBlueprint.getCardSubtype()==CardSubtype.TRANSPORT) {
                    return false;
                }

                // Check if the character has the vehicle as matching (or vice versa)
                if (characterBlueprint.getMatchingVehicleFilter().accepts(gameState, query(), starshipVehicleOrWeapon)
                        || vehicleBlueprint.getMatchingPilotFilter().accepts(gameState, query(), character)
                        || !getModifiersAffectingCard(gameState, ModifierType.CONSIDERED_MATCHING_PILOT, character).isEmpty()) {

                    // Further check that the character is a valid pilot for the vehicle
                    if (Filters.pilot.accepts(gameState, query(), character)
                            && vehicleBlueprint.getValidPilotFilter(starshipVehicleOrWeapon.getOwner(), gameState.getGame(),
                                starshipVehicleOrWeapon, false).accepts(gameState, query(), character)) {
                        return true;
                    }
                }
            }
            else if (starshipVehicleOrWeapon.getBlueprint().getCardCategory()==CardCategory.WEAPON) {
                SwccgCardBlueprint weaponBlueprint = starshipVehicleOrWeapon.getBlueprint();
                // Only character weapons can be 'matching'
                if (weaponBlueprint.getCardSubtype()!=CardSubtype.CHARACTER) {
                    return false;
                }

                // Check if the character has the weapon as matching (or vice versa)
                if (characterBlueprint.getMatchingWeaponFilter().accepts(gameState, query(), starshipVehicleOrWeapon)
                        || weaponBlueprint.getMatchingCharacterFilter().accepts(gameState, query(), character)) {

                    // Further check that the character is a valid user for the weapon
                    if (weaponBlueprint.getValidToUseWeaponFilter(starshipVehicleOrWeapon.getOwner(), gameState.getGame(), starshipVehicleOrWeapon).accepts(gameState, query(), character)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    default boolean hasMindscannedCharacter(GameState gameState, PhysicalCard card) {
        return !getModifiersAffectingCard(gameState, ModifierType.MINDSCANNED_CHARACTER, card).isEmpty();
    }

    default SwccgCardBlueprint getMindscannedCharacterBlueprint(GameState gameState, PhysicalCard card) {
        //there shouldn't be more than one
        for(Modifier m:getModifiersAffectingCard(gameState, ModifierType.MINDSCANNED_CHARACTER, card)) {
            return ((MindscannedCharacterModifier) m).getmindScannedCharacter().getBlueprint();
        }
        return null;
    }

    default boolean mindscannedCharacterGameTextWasCanceled(GameState gameState, PhysicalCard card) {
        //there shouldn't be more than one
        for(Modifier m:getModifiersAffectingCard(gameState, ModifierType.MINDSCANNED_CHARACTER, card)) {
            return ((MindscannedCharacterModifier) m).wasGameTextCanceled();
        }
        return true;
    }

    default boolean mayBeRevealedAsResistanceAgent(GameState gameState, PhysicalCard card) {
        return !getModifiersAffectingCard(gameState, ModifierType.MAY_BE_REVEALED_AS_RESISTANCE_AGENT, card).isEmpty();
    }

    default boolean isCommuning(GameState gameState, Filterable filter) {
        Collection<PhysicalCard> stackedCards = Filters.filterStacked(gameState.getGame(), Filters.and(filter));
        for (PhysicalCard card:stackedCards) {
            if(!getModifiersAffectingCard(gameState, ModifierType.COMMUNING, card).isEmpty())
                return true;
        }
        return false;
    }

    /**
     * Determines if the two cards have the same card title. For combo cards, each title is checked.
     *
     * @param gameState the game state
     * @param card1 a card
     * @param card2 a card
     * @return true if cards have same card title, otherwise false
     */
    default boolean cardTitlesMatch(GameState gameState, PhysicalCard card1, PhysicalCard card2) {
        return !card2.isBlownAway() && card1.getTitleComponents().stream().anyMatch(card2.getTitleComponents()::contains);
    }

    default boolean isSpecies(GameState gameState, PhysicalCard physicalCard, Species species) {

        boolean retVal =  physicalCard.getBlueprint().hasSpeciesAttribute() && physicalCard.getBlueprint().getSpecies() == species;

        for (Modifier modifier : getModifiersAffectingCard(gameState, ModifierType.GIVE_SPECIES, physicalCard)) {
            if (modifier.hasSpecies(gameState, query(), physicalCard, species)) {
                retVal = true;
            }
        }

        return retVal;

    }

    /**
     * Gets the personas of the specified card.
     * @param gameState the game state
     * @param card the card
     * @return personas
     */
    default Set<Persona> getPersonas(GameState gameState, PhysicalCard card) {
        if (card.getBlueprint().hasCharacterPersonaOnlyWhileOnTable() && !Filters.onTable.accepts(gameState, query(), card)) {
            return Collections.emptySet();
        }
        Set<Persona> personas = new HashSet<Persona>();
        personas.addAll(card.getBlueprint().getPersonas());
        if (card.isCrossedOver()) {
            Set<Persona> crossedOverPersonas = new HashSet<Persona>();
            for (Persona persona : personas) {
                crossedOverPersonas.add(persona.getCrossedOverPersona());
            }
            return crossedOverPersonas;
        }
        if (!card.isStolen()) {
            List<SwccgBuiltInCardBlueprint> permanentsAboard = getPermanentsAboard(gameState, card);
            for (SwccgBuiltInCardBlueprint permanentAboard : permanentsAboard) {
                Set<Persona> personasAboard = permanentAboard.getPersonas(gameState.getGame());
                if (!permanentsAboard.isEmpty()) {
                    personas.addAll(personasAboard);
                }
            }
        }
        return personas;
    }

    /**
     * Determines if the specified card has the specified persona.
     * @param gameState the game state
     * @param card the card
     * @param persona the persona
     * @return true or false
     */
    default boolean hasPersona(GameState gameState, PhysicalCard card, Persona persona) {
        return getPersonas(gameState, card).contains(persona);
    }

    default CardSubtype getModifiedSubtype(GameState gameState, PhysicalCard card) {
        for(Modifier m:getModifiersAffectingCard(gameState, ModifierType.MODIFY_CARD_SUBTYPE, card)) {
            return ((ChangeCardSubtypeModifier)m).getSubtype();
        }
        return null;
    }

    default Set<CardType> getCardTypes(GameState gameState, PhysicalCard card) {
        Set<CardType> types = new HashSet<>();
        if (card.isDejarikHologramAtHolosite())
            return types;

        types.addAll(card.getBlueprint().getCardTypes());
        for(Modifier m:getModifiersAffectingCard(gameState, ModifierType.ADD_CARD_TYPE, card)) {
            types.add(((AddCardTypeModifier)m).getType());
        }
        return types;
    }

    /**
     * Determines if the specified card ignores objective restrictions when force draining at the specified target.
     * @param gameState the game state
     * @param location the target card (location)
     * @param sourceCard the source of the modifier
     * @param playerId the player
     * @return true if card ignores objective restrictions when force draining at target
     */
    default boolean ignoresObjectiveRestrictionsWhenForceDrainingAtLocation(GameState gameState, PhysicalCard location, PhysicalCard sourceCard, String playerId) {

        if (location != null && getCardTypes(gameState, sourceCard).contains(CardType.OBJECTIVE)) {
            for (Modifier modifier : getModifiersAffectingCard(gameState, ModifierType.IGNORES_OBJECTIVE_RESTRICTIONS_WHEN_FORCE_DRAINING_AT_LOCATION, location)) {
                if (modifier.isForPlayer(playerId)) {
                    //if (modifier.isAffectedTarget(gameState, query(), location)) {
                    return true;
                    //}
                }
            }
        }

        return false;
    }



    default Uniqueness getComponentUniqueness(GameState gameState, PhysicalCard card, TitleComponent component) {
        if (!getModifiersAffectingCard(gameState, ModifierType.NOT_UNIQUE, card).isEmpty()) return null;
        if (!getModifiersAffectingCard(gameState, ModifierType.UNIQUE, card).isEmpty()) return Uniqueness.UNIQUE;
        // A text state printed with another uniqueness than its errata (e.g. 4_21o, non-unique; docs/legacy-versions.md
        // "Printed readings ruled by Bill"): its title component is the bare card's, its uniqueness is the printed one.
        Uniqueness printed = card.getBlueprint().getPrintedComponentUniqueness(component);
        if (printed != component.uniqueness()) {
            return printed;
        }
        // Null and UNRESTRICTED have the same printed symbol, but legacy predicates distinguish them.
        return component.uniqueness() == Uniqueness.UNRESTRICTED && card.getBlueprint().getUniqueness() == null
                ? null : component.uniqueness();
    }

    default Uniqueness getUniqueness(GameState gameState, PhysicalCard card) {
        if (!getModifiersAffectingCard(gameState, ModifierType.NOT_UNIQUE, card).isEmpty())
            return null;

        if (!getModifiersAffectingCard(gameState, ModifierType.UNIQUE, card).isEmpty())
            return Uniqueness.UNIQUE;

        return card.getBlueprint().getUniqueness();
    }

    /**
     * Gets the subtype the Interrupt is played as. A card that makes an Interrupt an Out Of Play Interrupt
     * ({@link ChangeCardSubtypeModifier} to {@link CardSubtype#OUT_OF_PLAY}, e.g. Hoth objectives making T-47 Battle
     * Formation or Walker Garrison "an Out Of Play Interrupt") wins over Lost/Used Interrupt modifiers, so the
     * Interrupt is placed out of play when completed.
     * @param gameState the game state
     * @param card the Interrupt
     * @return the subtype
     */
    default CardSubtype getInterruptType(GameState gameState, PhysicalCard card) {
        CardSubtype modifiedSubtype = card.getBlueprint().getCardCategory() == CardCategory.INTERRUPT
                ? getModifiedSubtype(gameState, card) : null;
        if (modifiedSubtype == CardSubtype.OUT_OF_PLAY)
            return CardSubtype.OUT_OF_PLAY;

        if (!getModifiersAffectingCard(gameState, ModifierType.LOST_INTERRUPT, card).isEmpty())
            return CardSubtype.LOST;

        if (!getModifiersAffectingCard(gameState, ModifierType.USED_INTERRUPT, card).isEmpty())
            return CardSubtype.USED;

        if (modifiedSubtype != null)
            return modifiedSubtype;

        return card.getBlueprint().getCardSubtype();
    }
}
