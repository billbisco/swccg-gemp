package com.gempukku.swccgo.game.state;

import com.gempukku.swccgo.common.CardCategory;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.seats.BattleSides;
import com.gempukku.swccgo.logic.modifiers.ExcludedFromBattleModifier;
import com.gempukku.swccgo.logic.modifiers.querying.ModifiersEnvironment;
import com.gempukku.swccgo.logic.modifiers.querying.ModifiersQuerying;
import com.gempukku.swccgo.logic.timing.SnapshotData;
import com.gempukku.swccgo.logic.timing.Snapshotable;
import com.gempukku.swccgo.logic.timing.actions.battle.BattleDamageSegmentAction;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Set;

// This class contains the state information for a
// battle within a game of Gemp-Swccg.
//
public class BattleState implements Snapshotable<BattleState> {
    private SwccgGame _game;
    private String _playerInitiatedBattle;
    private String _darkPlayer;
    private String _lightPlayer;
    private BattleSides _sides;
    /** For the page: who is asked for their side now, and who of the side has acted or passed before. */
    private String _asked;
    private final Set<String> _acted = new HashSet<String>();
    private final Set<String> _passed = new HashSet<String>();
    private PhysicalCard _location;
    private boolean _isLocalTrouble;
    private boolean _isBesieged;
    // The captured starship, if a Besieged battle is fought aboard a starship and not at a site; otherwise null
    private PhysicalCard _besiegedAboard;
    // Only set while isBattleAt evaluates a location filter; never part of a snapshot
    private boolean _locationCountsAsSite;
    private Set<PhysicalCard> _localTroubleParticipants = new HashSet<PhysicalCard>();
    private Set<PhysicalCard> _besiegedParticipants = new HashSet<PhysicalCard>();
    private Set<PhysicalCard> _darkCardsParticipants = new HashSet<PhysicalCard>();
    private Set<PhysicalCard> _lightCardsParticipants = new HashSet<PhysicalCard>();
    private Set<PhysicalCard> _darkCardsParticipantsWhenResultDetermined = new HashSet<PhysicalCard>();
    private Set<PhysicalCard> _lightCardsParticipantsWhenResultDetermined = new HashSet<PhysicalCard>();
    private String _playerToTakeFirstWeaponsSegmentActions;
    private boolean _takingFirstTwoWeaponsSegmentActions;
    private boolean _battleStarted;
    private boolean _reachedPowerSegment;
    private boolean _baseAttritionCalculated;
    private boolean _reachedDamageSegment;
    private boolean _canceled;
    private boolean _endDuringPowerSegment;
    private String _winner;
    private String _loser;
    /** Total ability of each player's participating characters when the winner was set. swccg-guild/work#1578. */
    private Map<String, Float> _abilityWhenResultDetermined = new HashMap<String, Float>();
    /** Identity set. Leaving the table assigns a new card id before the forfeit result is emitted. */
    private Set<PhysicalCard> _forfeitedToAttrition = Collections.newSetFromMap(new IdentityHashMap<PhysicalCard, Boolean>());
    private Map<String, Float> _totalDestinyToPowerOnly = new HashMap<String, Float>();
    private boolean _battleDestinyFromDrawsSwitched;
    private boolean _preBattleDestinyTotalPowerSwitched;
    private Map<String, Float> _totalBattleDestinyFromDraws = new HashMap<String, Float>();
    private Map<String, Float> _totalBattleDestinyDiffFromDraws = new HashMap<String, Float>();
    private Map<String, Float> _totalBattleDestiny = new HashMap<String, Float>();
    private Map<String, Boolean> _totalBattleDestinyOverridden = new HashMap<String, Boolean>();
    private Map<String, List<PhysicalCard>> _battleDestinyDraws = new HashMap<String, List<PhysicalCard>>();
    private Map<String, List<Float>> _battleDestinyDrawValues = new HashMap<String, List<Float>>();
    private Map<String, List<Boolean>> _battleDestinyDrawsCancelableByOpponent = new HashMap<String, List<Boolean>>();
    // Count of destinies actually drawn this battle. Canceled draws stay in this count
    // ("just drew more than two") but are removed from the value/card lists.
    private Map<String, Integer> _numBattleDestinyDrawn = new HashMap<String, Integer>();
    private Map<String, Boolean> _drewDestinyToAttrition = new HashMap<String, Boolean>();
    private Map<String, Integer> _destinyDrawsToPowerMade = new HashMap<String, Integer>();
    private Map<String, Integer> _destinyDrawsToAttritionMade = new HashMap<String, Integer>();
    private Map<String, Boolean> _takesNoBattleDamage = new HashMap<String, Boolean>();
    private Map<String, Float> _baseBattleDamage = new HashMap<String, Float>();
    private Map<String, Float> _battleDamageSatisfied = new HashMap<String, Float>();
    private Map<String, Integer> _forceLostToBattleDamage = new HashMap<String, Integer>();
    private Map<String, Boolean> _allBattleDamageSatisfied = new HashMap<String, Boolean>();
    private Map<String, Float> _baseAttrition = new HashMap<String, Float>();
    private Map<String, Float> _totalAttrition = new HashMap<String, Float>();
    /** Who drew battle destiny for the ability of their side. */
    private Set<String> _drewForAbility = new HashSet<String>();
    /** Who drew "if unable to otherwise" in place of all other battle destiny of their side. */
    private Set<String> _drewInstead = new HashSet<String>();
    private Map<String, Integer> _battleDestinyDrawnBy = new HashMap<String, Integer>();
    private Map<String, Float> _attritionSatisfied = new HashMap<String, Float>();
    private Map<String, Boolean> _allAttritionSatisfied = new HashMap<String, Boolean>();
    private BattleDamageSegmentAction.ChooseCardToLoseOrForfeitEffect _currentLostOrForfeitEffect;

    /**
     * Determines whether every forfeitable card present in this battle is immune to the total attrition.
     * This does not inspect forfeit eligibility, which may itself depend on this result.
     */
    public boolean isAttritionIgnorable(SwccgGame game, String player) {
        return getAttritionRemaining(game, player) > 0 && areAllCardsImmune(game, player, getAttritionTotal(game, player));
    }

    private boolean areAllCardsImmune(SwccgGame game, String player, float totalAttrition) {
        GameState gameState = game.getGameState();
        ModifiersQuerying modifiersQuerying = game.getModifiersQuerying();
        Collection<PhysicalCard> cardsInBattle = Filters.filterActive(game, null,
                Filters.and(Filters.owner(player), Filters.participatingInBattle));
        for (PhysicalCard card : cardsInBattle) {
            // Avoid evaluating Captive Fury's restriction when the card has a forfeit attribute.
            if (!modifiersQuerying.hasForfeitAttribute(gameState, card)
                    && !modifiersQuerying.mayNotBeForfeitedInBattle(gameState, card)) {
                continue;
            }
            if (Filters.wherePresent(card).accepts(gameState, modifiersQuerying, getBattleLocation())) {
                float exactImmunity = modifiersQuerying.getImmunityToAttritionOfExactly(gameState, card);
                if (exactImmunity > 0) {
                    if (exactImmunity != totalAttrition) {
                        return false;
                    }
                }
                else if (modifiersQuerying.getImmunityToAttritionLessThan(gameState, card) <= totalAttrition) {
                    return false;
                }
            }
        }
        return true;
    }

    /**
     * Needed to generate snapshot.
     */
    public BattleState() {
    }

    @Override
    public void generateSnapshot(BattleState selfSnapshot, SnapshotData snapshotData) {
        BattleState snapshot = selfSnapshot;

        // Set each field
        snapshot._game = _game;
        snapshot._playerInitiatedBattle = _playerInitiatedBattle;
        snapshot._darkPlayer = _darkPlayer;
        snapshot._lightPlayer = _lightPlayer;
        snapshot._sides = snapshotData.getDataForSnapshot(_sides);
        snapshot._asked = _asked;
        snapshot._acted.addAll(_acted);
        snapshot._passed.addAll(_passed);
        snapshot._location = snapshotData.getDataForSnapshot(_location);
        snapshot._isLocalTrouble = _isLocalTrouble;
        snapshot._isBesieged = _isBesieged;
        snapshot._besiegedAboard = snapshotData.getDataForSnapshot(_besiegedAboard);
        for (PhysicalCard card : _localTroubleParticipants) {
            snapshot._localTroubleParticipants.add(snapshotData.getDataForSnapshot(card));
        }
        for (PhysicalCard card : _besiegedParticipants) {
            snapshot._besiegedParticipants.add(snapshotData.getDataForSnapshot(card));
        }
        for (PhysicalCard card : _darkCardsParticipants) {
            snapshot._darkCardsParticipants.add(snapshotData.getDataForSnapshot(card));
        }
        for (PhysicalCard card : _lightCardsParticipants) {
            snapshot._lightCardsParticipants.add(snapshotData.getDataForSnapshot(card));
        }
        for (PhysicalCard card : _darkCardsParticipantsWhenResultDetermined) {
            snapshot._darkCardsParticipantsWhenResultDetermined.add(snapshotData.getDataForSnapshot(card));
        }
        for (PhysicalCard card : _lightCardsParticipantsWhenResultDetermined) {
            snapshot._lightCardsParticipantsWhenResultDetermined.add(snapshotData.getDataForSnapshot(card));
        }
        snapshot._playerToTakeFirstWeaponsSegmentActions = _playerToTakeFirstWeaponsSegmentActions;
        snapshot._takingFirstTwoWeaponsSegmentActions = _takingFirstTwoWeaponsSegmentActions;
        snapshot._battleStarted = _battleStarted;
        snapshot._reachedPowerSegment = _reachedPowerSegment;
        if (_reachedPowerSegment) {
            throw new UnsupportedOperationException("Cannot generate snapshot of " + getClass().getSimpleName() + " after weapons segment");
        }
        snapshot._baseAttritionCalculated = _baseAttritionCalculated;
        snapshot._reachedDamageSegment = _reachedDamageSegment;
        snapshot._canceled = _canceled;
        snapshot._endDuringPowerSegment = _endDuringPowerSegment;
        snapshot._winner = _winner;
        snapshot._loser = _loser;
        snapshot._abilityWhenResultDetermined.putAll(_abilityWhenResultDetermined);
        for (PhysicalCard card : _forfeitedToAttrition)
            snapshot._forfeitedToAttrition.add(snapshotData.getDataForSnapshot(card));
        snapshot._totalDestinyToPowerOnly.putAll(_totalDestinyToPowerOnly);
        snapshot._battleDestinyFromDrawsSwitched = _battleDestinyFromDrawsSwitched;
        snapshot._preBattleDestinyTotalPowerSwitched = _preBattleDestinyTotalPowerSwitched;
        snapshot._totalBattleDestinyFromDraws.putAll(_totalBattleDestinyFromDraws);
        snapshot._totalBattleDestinyDiffFromDraws.putAll(_totalBattleDestinyDiffFromDraws);
        snapshot._totalBattleDestiny.putAll(_totalBattleDestiny);
        snapshot._totalBattleDestinyOverridden.putAll(_totalBattleDestinyOverridden);
        snapshot._numBattleDestinyDrawn.putAll(_numBattleDestinyDrawn);
        for (String playerId : _battleDestinyDraws.keySet()) {
            List<PhysicalCard> snapshotList = new ArrayList<PhysicalCard>();
            snapshot._battleDestinyDraws.put(playerId, snapshotList);
            for (PhysicalCard card : _battleDestinyDraws.get(playerId)) {
                snapshotList.add(snapshotData.getDataForSnapshot(card));
            }
        }
        for (String playerId : _battleDestinyDrawValues.keySet()) {
            List<Float> snapshotList = new ArrayList<Float>(_battleDestinyDrawValues.get(playerId));
            snapshot._battleDestinyDrawValues.put(playerId, snapshotList);
        }
        for (String playerId : _battleDestinyDrawsCancelableByOpponent.keySet()) {
            List<Boolean> snapshotList = new ArrayList<Boolean>(_battleDestinyDrawsCancelableByOpponent.get(playerId));
            snapshot._battleDestinyDrawsCancelableByOpponent.put(playerId, snapshotList);
        }
        snapshot._drewDestinyToAttrition.putAll(_drewDestinyToAttrition);
        snapshot._destinyDrawsToPowerMade.putAll(_destinyDrawsToPowerMade);
        snapshot._destinyDrawsToAttritionMade.putAll(_destinyDrawsToAttritionMade);
        snapshot._takesNoBattleDamage.putAll(_takesNoBattleDamage);
        snapshot._baseBattleDamage.putAll(_baseBattleDamage);
        snapshot._drewForAbility.addAll(_drewForAbility);
        snapshot._drewInstead.addAll(_drewInstead);
        snapshot._battleDestinyDrawnBy.putAll(_battleDestinyDrawnBy);
        snapshot._battleDamageSatisfied.putAll(_battleDamageSatisfied);
        snapshot._forceLostToBattleDamage.putAll(_forceLostToBattleDamage);
        snapshot._allBattleDamageSatisfied.putAll(_allBattleDamageSatisfied);
        snapshot._baseAttrition.putAll(_baseAttrition);
        snapshot._totalAttrition.putAll(_totalAttrition);
        snapshot._attritionSatisfied.putAll(_attritionSatisfied);
        snapshot._allAttritionSatisfied.putAll(_allAttritionSatisfied);
        if (_currentLostOrForfeitEffect != null) {
            throw new UnsupportedOperationException("Cannot generate snapshot of " + getClass().getSimpleName() + " with ChooseCardToLoseOrForfeitEffect");
        }
    }

    public BattleState(SwccgGame game, String playerId, PhysicalCard location, boolean isLocalTrouble) {
        this(game, playerId, location, isLocalTrouble, false);
    }

    public BattleState(SwccgGame game, String playerId, PhysicalCard location, boolean isLocalTrouble, boolean isBesieged) {
        _game = game;
        _playerInitiatedBattle = playerId;
        _darkPlayer = game.getDarkPlayer();
        _lightPlayer = game.getLightPlayer();
        _location = location;
        _isLocalTrouble = isLocalTrouble;
        _isBesieged = isBesieged;
        if (game.getGameState().getSeatsInPlay() != null)
            setSides(new BattleSides(playerId, Collections.singletonList(game.getOpponent(playerId))));
    }

    /** Who fights whom when the game has more than two players; null in a game for two. */
    public BattleSides getSides() {
        return _sides;
    }

    /**
     * Notes who is asked for their side: in the weapons segment, for battle destiny, or to forfeit. Only shown, never used
     * by the rules.
     * @param playerId the player, or null when that part of the battle is over
     */
    public void setAsked(String playerId, Collection<String> acted, Collection<String> passed) {
        _asked = playerId;
        _acted.clear();
        _acted.addAll(acted);
        _passed.clear();
        _passed.addAll(passed);
    }

    public String getAsked() {
        return _asked;
    }

    public boolean hasActed(String playerId) {
        return _acted.contains(playerId);
    }

    public boolean hasPassed(String playerId) {
        return _passed.contains(playerId);
    }

    /** Before the first card is added. */
    public void setSides(BattleSides sides) {
        _sides = sides;
        boolean darkAttacks = _game.getGameState().getSide(sides.getAttacker()) == Side.DARK;
        _darkPlayer = darkAttacks ? sides.getAttacker() : sides.getDefenders().get(0);
        _lightPlayer = darkAttacks ? sides.getDefenders().get(0) : sides.getAttacker();
    }

    /**
     * Total power, destiny, attrition and the result belong to a side. They are kept under the name of the player who came
     * in first on it; with two players that is the player.
     */
    private String side(String playerId) {
        return _sides == null ? playerId : _sides.getSideKey(playerId);
    }

    private String otherSide(SwccgGame game, String playerId) {
        return _sides == null || !_sides.isIn(playerId) ? game.getOpponent(playerId) : side(_sides.enemiesOf(playerId).get(0));
    }

    /** Nobody else on this player's side: every value of the side is this player's. */
    private boolean isAlone(String playerId) {
        return _sides == null || _sides.alliesOf(playerId).isEmpty();
    }

    private Collection<PhysicalCard> onSideOf(String playerId, Collection<PhysicalCard> darkCards, Collection<PhysicalCard> lightCards) {
        if (_sides != null && !_sides.isIn(playerId))
            return Collections.emptyList();
        return side(_darkPlayer).equals(side(playerId)) ? darkCards : lightCards;
    }

    private Collection<PhysicalCard> of(String playerId, Collection<PhysicalCard> cardsOfSide) {
        if (isAlone(playerId))
            return cardsOfSide;
        List<PhysicalCard> own = new ArrayList<PhysicalCard>(cardsOfSide);
        own.removeIf(card -> !card.getOwner().equals(playerId));
        return own;
    }

    /** The cards of everybody on this player's side. */
    public Collection<PhysicalCard> getCardsParticipatingOnSide(String playerId) {
        return onSideOf(playerId, _darkCardsParticipants, _lightCardsParticipants);
    }

    public Collection<PhysicalCard> getCardsParticipatingOnSideWhenResultDetermined(String playerId) {
        return onSideOf(playerId, _darkCardsParticipantsWhenResultDetermined, _lightCardsParticipantsWhenResultDetermined);
    }

    /** Who draws for this player's side, one after the other: whoever still has a card in the battle and is not leaving the game. */
    public List<String> getAskingOrder(String playerId) {
        if (isAlone(playerId))
            return Collections.singletonList(playerId);
        List<String> players = new ArrayList<String>(_sides.getAskingOrder(playerId));
        players.removeIf(player -> !_game.getGameState().getSeatsInPlay().isIn(player) || getCardsParticipating(player).isEmpty());
        return players.isEmpty() ? _sides.getAskingOrder(playerId) : players;
    }

    public String getPlayerInitiatedBattle() {
        return _playerInitiatedBattle;
    }

    /**
     * Sets the player to take the first (or first two) weapons segment actions. Replaces any earlier player set, so the
     * most recent card to resolve determines who goes first.
     * @param playerId the player
     * @param firstTwo true if the player takes the first two actions, otherwise false
     */
    public void setPlayerToTakeFirstWeaponsSegmentActions(String playerId, boolean firstTwo) {
        _playerToTakeFirstWeaponsSegmentActions = playerId;
        _takingFirstTwoWeaponsSegmentActions = firstTwo;
    }

    /**
     * Gets the player a card caused to take the first weapons segment action.
     * @return the player, or null if no card did so
     */
    public String getPlayerToTakeFirstWeaponsSegmentActions() {
        return _playerToTakeFirstWeaponsSegmentActions;
    }

    /**
     * Determines if a card caused the player to take the first two weapons segment actions.
     * @param playerId the player
     * @return true or false
     */
    public boolean isTakingFirstTwoWeaponsSegmentActions(String playerId) {
        return _takingFirstTwoWeaponsSegmentActions && playerId.equals(_playerToTakeFirstWeaponsSegmentActions);
    }

    public String getDarkPlayer() {
        return _darkPlayer;
    }

    public String getLightPlayer() {
        return _lightPlayer;
    }

    public PhysicalCard getBattleLocation() {
        return _location;
    }

    public Collection<PhysicalCard> getDarkCardsParticipating() {
        return _darkCardsParticipants;
    }

    public Collection<PhysicalCard> getLightCardsParticipating() {
        return _lightCardsParticipants;
    }

    public Collection<PhysicalCard> getCardsParticipating(String playerId) {
        return of(playerId, getCardsParticipatingOnSide(playerId));
    }

    public Collection<PhysicalCard> getAllCardsParticipating() {
        Collection<PhysicalCard> allCards = new LinkedList<PhysicalCard>();
        allCards.addAll(_darkCardsParticipants);
        allCards.addAll(_lightCardsParticipants);
        return allCards;
    }

    public Collection<PhysicalCard> getCardsParticipatingWhenResultDetermined(String playerId) {
        return of(playerId, getCardsParticipatingOnSideWhenResultDetermined(playerId));
    }

    public Collection<PhysicalCard> getAllCardsParticipatingWhenResultDetermined() {
        Collection<PhysicalCard> allCards = new LinkedList<PhysicalCard>();
        allCards.addAll(_darkCardsParticipantsWhenResultDetermined);
        allCards.addAll(_lightCardsParticipantsWhenResultDetermined);
        return allCards;
    }

    public void setLocalTroubleParticipants(Collection<PhysicalCard> cards) {
        _localTroubleParticipants.addAll(cards);
    }

    public boolean isLocalTroubleParticipant(PhysicalCard card) {
        for (PhysicalCard ltCard : _localTroubleParticipants) {
            if (ltCard.getCardId() == card.getCardId()) {
                return true;
            }
        }
        return false;
    }

    /**
     * Local Trouble bystanders at the battle location are inactive by rule (not excluded).
     * Exception: an open vehicle with a participating character aboard stays active.
     */
    public boolean isInactiveAsLocalTroubleNonParticipant(PhysicalCard card) {
        if (!_isLocalTrouble) {
            return false;
        }
        CardCategory category = card.getBlueprint().getCardCategory();
        if (category != CardCategory.CHARACTER && category != CardCategory.VEHICLE && category != CardCategory.STARSHIP) {
            return false;
        }
        if (isLocalTroubleParticipant(card)) {
            return false;
        }
        PhysicalCard cardLocation = _game.getModifiersQuerying().getLocationThatCardIsAt(_game.getGameState(), card);
        if (cardLocation == null || _location == null || cardLocation.getCardId() != _location.getCardId()) {
            return false;
        }
        if (category == CardCategory.VEHICLE && !card.getBlueprint().hasKeyword(Keyword.ENCLOSED)) {
            for (PhysicalCard aboard : _game.getGameState().getAboardCards(card, false)) {
                if (aboard.getBlueprint().getCardCategory() == CardCategory.CHARACTER && isLocalTroubleParticipant(aboard)) {
                    return false;
                }
            }
        }
        return true;
    }

    public void setBesiegedAboard(PhysicalCard capturedStarship) {
        _besiegedAboard = capturedStarship;
    }

    public PhysicalCard getBesiegedAboard() {
        return _besiegedAboard;
    }

    /**
     * Determines if the battle is at a location accepted by the filter. A Besieged battle fought aboard a starship is
     * recorded at the system the starship is at, but is fought "as if present together at a site": for this question
     * its location is a site and not a system.
     */
    public boolean isBattleAt(SwccgGame game, PhysicalCard location, Filter locationFilter) {
        if (_besiegedAboard == null)
            return locationFilter.accepts(game, location);

        _locationCountsAsSite = true;
        try {
            return locationFilter.accepts(game, location);
        } finally {
            _locationCountsAsSite = false;
        }
    }

    public boolean countsAsSite(PhysicalCard location) {
        return _locationCountsAsSite && location.getCardId() == _location.getCardId();
    }

    public Collection<PhysicalCard> getBesiegedParticipants() {
        return Collections.unmodifiableCollection(_besiegedParticipants);
    }

    public void setBesiegedParticipants(Collection<PhysicalCard> cards) {
        _besiegedParticipants.addAll(cards);
    }

    public void addParticipant(GameState gameState, PhysicalCard card) {
        // With more than two players others may have cards here
        if (_sides == null ? !card.getOwner().equals(_darkPlayer) && !card.getOwner().equals(_lightPlayer) : !_sides.isIn(card.getOwner()))
            return;
        getCardsParticipatingOnSide(card.getOwner()).add(card);
    }

    public void addParticipants(GameState gameState, Collection<PhysicalCard> cards) {
        for (PhysicalCard card : cards)
            addParticipant(gameState, card);
    }

    public void removeParticipant(GameState gameState, PhysicalCard card) {
        _darkCardsParticipants.remove(card);
        _lightCardsParticipants.remove(card);
    }

    public void addDarkCardParticipant(PhysicalCard card) {
        _darkCardsParticipants.add(card);
    }

    public void addLightCardParticipant(PhysicalCard card) {
        _lightCardsParticipants.add(card);
    }

    public boolean isCardParticipatingInBattle(PhysicalCard card) {
        for (PhysicalCard cardInBattle : getAllCardsParticipating())
            if (cardInBattle.getCardId()==card.getCardId())
                return true;

        return false;
    }

    public void setCardsParticipatingWhenResultDetermined() {
        _darkCardsParticipantsWhenResultDetermined.addAll(_darkCardsParticipants);
        _lightCardsParticipantsWhenResultDetermined.addAll(_lightCardsParticipants);
    }

    public void updateParticipants(SwccgGame game) {
        GameState gameState = game.getGameState();
        ModifiersQuerying modifiersQuerying = game.getModifiersQuerying();
        ModifiersEnvironment modifiersEnvironment = game.getModifiersEnvironment();

        // Figure out cards that will initially participate in battle for each side
        Collection<PhysicalCard> previousParticipants = getAllCardsParticipating();
        _darkCardsParticipants.clear();
        _lightCardsParticipants.clear();

        Collection<PhysicalCard> currentParticipants;
        if (_isLocalTrouble)
            currentParticipants = Filters.filterActive(game, null, Filters.and(Filters.canParticipateInBattleAt(_location, _playerInitiatedBattle), Filters.in(_localTroubleParticipants)));
        else if (_isBesieged)
            currentParticipants = Filters.filterAllOnTable(game, Filters.in(_besiegedParticipants));
        else
            currentParticipants = Filters.filterActive(game, null, Filters.canParticipateInBattleAt(_location, _playerInitiatedBattle));

        for (PhysicalCard currentParticipant : currentParticipants) {
            if (!previousParticipants.contains(currentParticipant)) {
                // Only add participants if not reached power segment and card has not already participated in a battle
                // (except a device or weapon that returns to this battle, e.g. on another character),
                // otherwise set card as excluded from battle
                if (!_reachedPowerSegment &&
                        (!modifiersQuerying.hasParticipatedInBattle(currentParticipant)
                                || Filters.or(Filters.device, Filters.weapon).accepts(game, currentParticipant))) {

                    modifiersQuerying.participatedInBattle(currentParticipant, _location);
                    gameState.addCardToBattleGroup(currentParticipant);
                    addParticipant(gameState, currentParticipant);
                }
                else {
                    modifiersEnvironment.addUntilEndOfBattleModifier(new ExcludedFromBattleModifier(null, Filters.sameCardId(currentParticipant)));
                }
            }
            else {
                addParticipant(gameState, currentParticipant);
            }
        }

        // Cards that arrive mid-battle but cannot participate (e.g. already battled elsewhere this turn
        // via a react) never enter currentParticipants, so the exclude modifier above never applied.
        // Apply ExcludedFromBattleModifier so getCardState returns INACTIVE for the rest of the battle.
        // Do not mark them inactive before they arrive — react itself must still be legal.
        // In a Besieged battle the cards at the site that are not in it (e.g. a tractor beam holding the starship) stay active.
        Collection<PhysicalCard> presentButIneligible;
        if (_isBesieged) {
            presentButIneligible = Collections.emptyList();
        }
        else if (_isLocalTrouble) {
            presentButIneligible = Filters.filterActive(game, null, Filters.and(
                    Filters.initiallyParticipatesInBattle(_location),
                    Filters.in(_localTroubleParticipants),
                    Filters.not(Filters.in(currentParticipants)),
                    Filters.not(Filters.in(getAllCardsParticipating()))));
        }
        else {
            presentButIneligible = Filters.filterActive(game, null, Filters.and(
                    Filters.initiallyParticipatesInBattle(_location),
                    Filters.not(Filters.in(currentParticipants)),
                    Filters.not(Filters.in(getAllCardsParticipating()))));
        }
        for (PhysicalCard card : presentButIneligible) {
            if (!modifiersQuerying.isExcludedFromBattle(gameState, card)) {
                modifiersEnvironment.addUntilEndOfBattleModifier(new ExcludedFromBattleModifier(null, Filters.sameCardId(card)));
            }
        }

        for (PhysicalCard previousParticipant : previousParticipants) {
            // Remove cards no longer in the battle
            if (!_darkCardsParticipants.contains(previousParticipant) && !_lightCardsParticipants.contains(previousParticipant)) {
                gameState.removeCardFromBattleGroup(previousParticipant);
                removeParticipant(gameState, previousParticipant);
            }
        }
    }

    public boolean isLocalTrouble() {
        return _isLocalTrouble;
    }

    public boolean isBombingRun() {
        for (PhysicalCard card : getAllCardsParticipating()) {
             if (card.isMakingBombingRun()) {
                 return true;
             }
        }
        return false;
    }

    public boolean isBesieged() {
        return _isBesieged;
    }

    public void battleStarted() {
        _battleStarted = true;
    }

    public boolean isBattleStarted() {
        return _battleStarted;
    }

    public void cancel() {
        _canceled = true;
    }

    public boolean isCanceled() {
        return _canceled;
    }

    public boolean canContinue(SwccgGame game) {
        if (_canceled)
            return false;
        // #136: reused within a query scope (the board doesn't change there); see ModifiersQuerying.battleCanContinue
        return game.getModifiersQuerying().battleCanContinue(game.getGameState(), this, () -> canContinueImpl(game));
    }

    private boolean canContinueImpl(SwccgGame game) {
        if (_canceled)
            return false;

        if (isReachedDamageSegment())
            return true;

        if (_isBesieged) {
            boolean dsHasCharacter = false;
            boolean lsHasCharacter = false;
            for (PhysicalCard card : _darkCardsParticipants) {
                if (card.getBlueprint().getCardCategory() == CardCategory.CHARACTER)
                    dsHasCharacter = true;
            }
            for (PhysicalCard card : _lightCardsParticipants) {
                if (card.getBlueprint().getCardCategory() == CardCategory.CHARACTER)
                    lsHasCharacter = true;
            }
            return dsHasCharacter && lsHasCharacter;
        }

        if (_sides != null)
            return _sides.getAttackers().stream().anyMatch(player -> canFight(game, player, Filters.mayInitiateBattle))
                    && _sides.getDefenders().stream().anyMatch(player -> canFight(game, player, Filters.mayBeBattled));

        boolean foundMayInitiateBattle = Filters.canSpot(game, null, Filters.and(Filters.owner(_playerInitiatedBattle), Filters.mayInitiateBattle, Filters.canParticipateInBattleAt(_location, _playerInitiatedBattle)));
        boolean foundMayBeBattled = Filters.canSpot(game, null, Filters.and(Filters.owner(game.getOpponent(_playerInitiatedBattle)), Filters.mayBeBattled, Filters.canParticipateInBattleAt(_location, _playerInitiatedBattle)));

        return (foundMayInitiateBattle || game.getModifiersQuerying().hasPresenceAt(game.getGameState(), _playerInitiatedBattle, _location, true, _playerInitiatedBattle, null))
                && (foundMayBeBattled || game.getModifiersQuerying().hasPresenceAt(game.getGameState(), game.getOpponent(_playerInitiatedBattle), _location, true, _playerInitiatedBattle, null));
    }

    private boolean canFight(SwccgGame game, String playerId, Filter withoutPresence) {
        return Filters.canSpot(game, null, Filters.and(Filters.owner(playerId), withoutPresence, Filters.canParticipateInBattleAt(_location, _playerInitiatedBattle)))
                || game.getModifiersQuerying().hasPresenceAt(game.getGameState(), playerId, _location, true, _playerInitiatedBattle, null);
    }

    public void endDuringPowerSegment() {
        _endDuringPowerSegment = true;
    }

    public boolean isEndDuringPowerSegment() {
        return _endDuringPowerSegment;
    }

    public void reachedPowerSegment() {
        _reachedPowerSegment = true;
    }

    public boolean isReachedPowerSegment() {
        return _reachedPowerSegment;
    }

    public void baseAttritionCalculated() {
        _baseAttritionCalculated = true;
    }

    public boolean isBaseAttritionCalculated() {
        return _baseAttritionCalculated;
    }

    public void reachedDamageSegment() {
        _reachedDamageSegment = true;
    }

    public boolean isReachedDamageSegment() {
        return _reachedDamageSegment;
    }

    public void setWinner(String winner) {
        _winner = side(winner);
    }

    public void setLoser(String loser) {
        _loser = side(loser);
    }

    public void setAbilityWhenResultDetermined(String playerId, float ability) {
        _abilityWhenResultDetermined.put(side(playerId), ability);
    }

    /** Null when the winner was never determined. */
    public Float getAbilityWhenResultDetermined(String playerId) {
        return _abilityWhenResultDetermined.get(side(playerId));
    }

    public void noteForfeitedToAttrition(PhysicalCard card) {
        if (card != null)
            _forfeitedToAttrition.add(card);
    }

    public boolean wasForfeitedToAttrition(PhysicalCard card) {
        return card != null && _forfeitedToAttrition.contains(card);
    }

    public boolean isWinner(String playerId) {
        return (_winner != null && _winner.equals(side(playerId)));
    }

    public boolean isLoser(String playerId) {
        return (_loser != null && _loser.equals(side(playerId)));
    }

    public void increaseTotalDestinyToPowerOnly(String player, float destiny, int numDraws) {
        player = side(player);
        final Float previousValue = _totalDestinyToPowerOnly.get(player);
        if (previousValue==null)
            _totalDestinyToPowerOnly.put(player, destiny);
        else
            _totalDestinyToPowerOnly.put(player, previousValue + destiny);

        final Integer previousNumDraws = _destinyDrawsToPowerMade.get(player);
        if (previousNumDraws==null)
            _destinyDrawsToPowerMade.put(player, numDraws);
        else
            _destinyDrawsToPowerMade.put(player, previousNumDraws + numDraws);
    }

    public float getTotalDestinyToPowerOnly(String player) {
        player = side(player);
        final Float value = _totalDestinyToPowerOnly.get(player);
        if (value==null)
            return 0;
        else
            return value;
    }

    public int getNumDestinyToTotalPowerDrawn(String player) {
        player = side(player);
        final Integer value = _destinyDrawsToPowerMade.get(player);
        if (value==null)
            return 0;
        else
            return value;
    }

    public void switchBattleDestinyFromDraws() {
        _battleDestinyFromDrawsSwitched = true;
    }

    public void switchPreBattleDestinyTotalPower() {
        _preBattleDestinyTotalPowerSwitched = !_preBattleDestinyTotalPowerSwitched;
    }

    public boolean isPreBattleDestinyTotalPowerSwitched() {
        return _preBattleDestinyTotalPowerSwitched;
    }

    public void increaseTotalBattleDestinyFromDraws(String player, List<PhysicalCard> destinyCardDraws, List<Boolean> destinyDrawCancelableByOpponent, List<Float> destinyDrawValues, Float totalDestiny) {
        _battleDestinyDrawnBy.merge(player, destinyCardDraws.size(), Integer::sum);
        player = side(player);
        List<PhysicalCard> previousDraws = _battleDestinyDraws.get(player);
        if (previousDraws == null) {
            previousDraws = new ArrayList<PhysicalCard>();
            _battleDestinyDraws.put(player, previousDraws);
        }
        previousDraws.addAll(destinyCardDraws);
        incrementNumBattleDestinyDrawn(player, destinyCardDraws.size());

        List<Boolean> previousDrawsCancelableByOpponent = _battleDestinyDrawsCancelableByOpponent.get(player);
        if (previousDrawsCancelableByOpponent == null) {
            previousDrawsCancelableByOpponent = new ArrayList<Boolean>();
            _battleDestinyDrawsCancelableByOpponent.put(player, previousDrawsCancelableByOpponent);
        }
        previousDrawsCancelableByOpponent.addAll(destinyDrawCancelableByOpponent);

        List<Float> previousDrawValues = _battleDestinyDrawValues.get(player);
        if (previousDrawValues == null) {
            previousDrawValues = new ArrayList<Float>();
            _battleDestinyDrawValues.put(player, previousDrawValues);
        }
        previousDrawValues.addAll(destinyDrawValues);

        Float totalFromDraws = _totalBattleDestinyFromDraws.get(player);
        if (totalFromDraws == null) {
            totalFromDraws = 0f;
        }
        for (Float drawValue : destinyDrawValues) {
            totalFromDraws += drawValue;
        }
        _totalBattleDestinyFromDraws.put(player, totalFromDraws);

        Float previousTotal = _totalBattleDestiny.get(player);
        if (previousTotal == null) {
            previousTotal = 0f;
        }
        _totalBattleDestiny.put(player, previousTotal + totalDestiny);
        _totalBattleDestinyDiffFromDraws.put(player, _totalBattleDestiny.get(player) - _totalBattleDestinyFromDraws.get(player));
    }

    public float getTotalBattleDestinyFromDrawsOnly(SwccgGame game, String player) {
        player = side(player);
        String playerToUse = _battleDestinyFromDrawsSwitched ? otherSide(game, player) : player;
        final Float value = _totalBattleDestinyFromDraws.get(playerToUse);
        if (value == null)
            return 0;
        else
            return value;
    }

    public void setTotalBattleDestiny(SwccgGame game, String player, float destiny) {
        player = side(player);
        String playerToUse = _battleDestinyFromDrawsSwitched ? otherSide(game, player) : player;
        _totalBattleDestiny.put(playerToUse, destiny);
        _totalBattleDestinyOverridden.put(playerToUse, true);
    }

    public float getTotalBattleDestiny(SwccgGame game, String player) {
        player = side(player);
        String playerToUse = _battleDestinyFromDrawsSwitched ? otherSide(game, player) : player;
        Float value;
        if (_totalBattleDestinyOverridden.get(player) != null && _totalBattleDestinyOverridden.get(player)) {
            value = _totalBattleDestiny.get(player);
            if (value == null) {
                value = 0f;
            }
        }
        else {
            value = _totalBattleDestinyFromDraws.get(playerToUse);
            if (value == null) {
                value = 0f;
            }
            Float valueToAdd = _totalBattleDestinyDiffFromDraws.get(player);
            if (valueToAdd != null) {
                value += valueToAdd;
            }
        }

        return value;
    }

    /**
     * Lifetime battle destinies drawn/attempted this battle, including canceled draws
     * (just-drawn CancelDestinyEffect and cancel-previous).
     */
    public int getNumBattleDestinyDrawn(String player) {
        player = side(player);
        Integer drawn = _numBattleDestinyDrawn.get(player);
        return drawn != null ? drawn : 0;
    }

    /**
     * Remaining uncanceled battle destiny draws that contribute to total battle destiny /
     * attrition existence.
     */
    public int getNumUncanceledBattleDestinyDrawn(String player) {
        player = side(player);
        return _battleDestinyDraws.get(player) != null ? _battleDestinyDraws.get(player).size() : 0;
    }

    /** How many battle destinies the others of this player's side drew; "may not draw more than X" counts them. */
    public int getNumBattleDestinyDrawnByAllies(String player) {
        int drawn = 0;
        if (_sides != null) {
            for (String ally : _sides.alliesOf(player))
                drawn += _battleDestinyDrawnBy.getOrDefault(ally, 0);
        }
        return drawn;
    }

    /** Somebody of the side draws the one battle destiny that its ability gives. */
    public void drawsForAbility(String player) {
        _drewForAbility.add(side(player));
    }

    /** Somebody of the side draws "if unable to otherwise": the side draws nothing else. */
    public void drawsInstead(String player) {
        _drewInstead.add(side(player));
    }

    public boolean isDrawnInstead(String player) {
        return _drewInstead.contains(side(player));
    }

    public boolean isDrawnForAbility(String player) {
        return _drewForAbility.contains(side(player));
    }

    public void incrementNumBattleDestinyDrawn(String player) {
        incrementNumBattleDestinyDrawn(player, 1);
    }

    public void incrementNumBattleDestinyDrawn(String player, int amount) {
        player = side(player);
        if (amount <= 0) {
            return;
        }
        Integer previousDrawn = _numBattleDestinyDrawn.get(player);
        _numBattleDestinyDrawn.put(player, (previousDrawn == null ? 0 : previousDrawn) + amount);
    }

    public int getNumBattleDestinyDrawnCancelableByOpponent(String player) {
        player = side(player);
        int numCancelable = 0;
        List<Boolean> list = _battleDestinyDrawsCancelableByOpponent.get(player);
        if (list != null) {
            for (Boolean cancelable : list) {
                if (cancelable) {
                    numCancelable++;
                }
            }
        }
        return numCancelable;
    }

    public List<PhysicalCard> getBattleDestinyDraws(String player) {
        player = side(player);
        return _battleDestinyDraws.get(player);
    }

    public List<Float> getBattleDestinyDrawsValues(String player) {
        player = side(player);
        return _battleDestinyDrawValues.get(player);
    }

    public List<Boolean> getBattleDestinyDrawsCancelableByOpponent(String player) {
        player = side(player);
        return _battleDestinyDrawsCancelableByOpponent.get(player);
    }

    public void cancelPreviousBattleDestinyDraws(String player, Set<Integer> drawsToCancel) {
        player = side(player);
        List<Integer> orderedDrawsToCancel = new LinkedList<Integer>(drawsToCancel);
        Collections.sort(orderedDrawsToCancel);
        Collections.reverse(orderedDrawsToCancel);

        for (Integer orderDrawToCancel : orderedDrawsToCancel) {
            _battleDestinyDrawsCancelableByOpponent.get(player).remove(orderDrawToCancel.intValue());
            _battleDestinyDrawValues.get(player).remove(orderDrawToCancel.intValue());
            _battleDestinyDraws.get(player).remove(orderDrawToCancel.intValue());
        }

        if (_totalBattleDestinyOverridden.get(player) == null || !_totalBattleDestinyOverridden.get(player)) {
            float totalBattleDestiny = 0;
            for (Float value : _battleDestinyDrawValues.get(player)) {
                totalBattleDestiny += value;
            }
            _totalBattleDestinyFromDraws.put(player, totalBattleDestiny);
            // Keep the running total in step, so a battle destiny drawn later (a redraw) adds to the right base.
            Float diffFromDraws = _totalBattleDestinyDiffFromDraws.get(player);
            _totalBattleDestiny.put(player, totalBattleDestiny + (diffFromDraws != null ? diffFromDraws : 0f));
        }
    }

    public void increaseAttritionFromDestinyToAttritionDrawn(String player, float destiny, int numDraws) {
        player = side(player);
        increaseBaseAttrition(otherSide(_game, player), destiny);
        final Integer previousNumDraws = _destinyDrawsToAttritionMade.get(player);
        if (previousNumDraws==null)
            _destinyDrawsToAttritionMade.put(player, numDraws);
        else
            _destinyDrawsToAttritionMade.put(player, previousNumDraws + numDraws);
    }

    public boolean isDrewDestinyToAttrition(String player) {
        player = side(player);
        final Boolean value = _drewDestinyToAttrition.get(player);
        if (value==null)
            return false;
        else
            return value;
    }

    public void setDrewDestinyToAttrition(String player, boolean drew) {
        player = side(player);
        _drewDestinyToAttrition.put(player, drew);
    }

    public int getNumDestinyToAttritionDrawn(String player) {
        player = side(player);
        final Integer value = _destinyDrawsToAttritionMade.get(player);
        if (value==null)
            return 0;
        else
            return value;
    }

    public void setBaseBattleDamage(String player, float damage) {
        player = side(player);
        _baseBattleDamage.put(player, damage);
    }

    public float getBaseBattleDamage(String player) {
        player = side(player);
        final Float baseDamage = _baseBattleDamage.get(player);
        if (baseDamage==null)
            return 0;
        return Math.max(0, baseDamage);
    }

    public float getBattleDamageTotal(SwccgGame game, String player) {
        if (_baseBattleDamage.get(side(player)) == null)
            return 0;

        return game.getModifiersQuerying().getTotalBattleDamage(game.getGameState(), player);
    }

    public float getBattleDamageRemaining(SwccgGame game, String player) {
        player = side(player);
        if (_allBattleDamageSatisfied.get(player) != null)
            return 0;

        return Math.max(0, getBattleDamageTotal(game, player) - getBattleDamageSatisfied(player));
    }

    public void increaseForceLostToBattleDamage(String player, int increaseBy) {
        player = side(player);
        final Integer previousValue = _forceLostToBattleDamage.get(player);
        if (previousValue==null)
            _forceLostToBattleDamage.put(player, increaseBy);
        else
            _forceLostToBattleDamage.put(player, previousValue + increaseBy);
    }

    public int getForceLostToBattleDamage(String player) {
        player = side(player);
        final Integer forceLost = _forceLostToBattleDamage.get(player);
        if (forceLost==null)
            return 0;
        return forceLost;
    }

    public void increaseBattleDamageSatisfied(String player, float increaseBy) {
        player = side(player);
        final Float previousValue = _battleDamageSatisfied.get(player);
        if (previousValue==null)
            _battleDamageSatisfied.put(player, increaseBy);
        else
            _battleDamageSatisfied.put(player, previousValue + increaseBy);
    }

    public void satisfyAllBattleDamage(String player) {
        player = side(player);
        _allBattleDamageSatisfied.put(player, true);
    }

    public float getBattleDamageSatisfied(String player) {
        player = side(player);
        final Float satisfied = _battleDamageSatisfied.get(player);
        if (satisfied == null)
            return 0;
        return satisfied;
    }

    public float getTotalPower(SwccgGame game, String playerId) {
        return isReachedDamageSegment() ? 0 : getPowerOfSide(game, playerId);
    }

    /** The total power of this player's side, destinies included; the only place where it is added up. */
    public float getPowerOfSide(SwccgGame game, String playerId) {
        String preBattleDestinyPlayerIdToUse = isPreBattleDestinyTotalPowerSwitched() ? otherSide(game, playerId) : playerId;

        float totalPower = game.getModifiersQuerying().getTotalPowerAtLocation(game.getGameState(), _location, preBattleDestinyPlayerIdToUse, true, false);

        // Add total destiny to power only
        totalPower += getTotalDestinyToPowerOnly(preBattleDestinyPlayerIdToUse);

        // Add total battle destiny to power
        totalPower += getTotalBattleDestiny(game, playerId);

        // Apply any modifiers after destinies are drawn
        totalPower += game.getModifiersQuerying().getTotalPowerDuringBattle(game.getGameState(), playerId, getBattleLocation());

        return Math.max(0, totalPower);
    }

    public void increaseBaseAttrition(String player, float increaseBy) {
        player = side(player);
        _baseAttrition.put(player, getBaseAttrition(player) + increaseBy);
    }

    public float getBaseAttrition(String player) {
        player = side(player);
        final Float baseAttrition = _baseAttrition.get(player);
        if (baseAttrition==null)
            return 0;
        return Math.max(0, baseAttrition);
    }

    public void setAttritionTotal(String player, float attrition) {
        player = side(player);
        Float currentAttrition = _totalAttrition.get(player);
        if (currentAttrition == null || currentAttrition > attrition) {
            _totalAttrition.put(player, attrition);
        }
    }

    public boolean hasAttritionTotal(String player) {
        player = side(player);
        return _totalBattleDestiny.get(player)!=null;
    }

    public float getAttritionTotal(SwccgGame game, String player) {
        player = side(player);
        if (_reachedDamageSegment) {
            // Null-safe: end-of-battle forfeit effects can run after totals are cleared
            Float attrition = _totalAttrition.get(player);
            return attrition == null ? 0 : attrition;
        }

        if (_baseAttrition.get(player) == null)
            return 0;

        return game.getModifiersQuerying().getTotalAttrition(game.getGameState(), player);
    }

    public float getAttritionRemaining(SwccgGame game, String player) {
        player = side(player);
        if (_allAttritionSatisfied.get(player) != null)
            return 0;

        return Math.max(0, getAttritionTotal(game, player) - getAttritionSatisfied(player));
    }

    public void increaseAttritionSatisfied(String player, float increaseBy) {
        player = side(player);
        final Float previousValue = _attritionSatisfied.get(player);
        if (previousValue==null)
            _attritionSatisfied.put(player, increaseBy);
        else
            _attritionSatisfied.put(player, previousValue + increaseBy);
    }

    public void satisfyAllAttrition(String player) {
        player = side(player);
        _allAttritionSatisfied.put(player, true);
    }

    public float getAttritionSatisfied(String player) {
        player = side(player);
        final Float satisfied = _attritionSatisfied.get(player);
        if (satisfied==null)
            return 0;
        return satisfied;
    }

    public void setCurrentLoseOrForfeitEffect(BattleDamageSegmentAction.ChooseCardToLoseOrForfeitEffect effect) {
        _currentLostOrForfeitEffect = effect;
    }

    public BattleDamageSegmentAction.ChooseCardToLoseOrForfeitEffect getCurrentLoseOrForfeitEffect() {
        return _currentLostOrForfeitEffect;
    }
}
