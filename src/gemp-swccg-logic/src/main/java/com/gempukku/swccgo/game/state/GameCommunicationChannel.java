package com.gempukku.swccgo.game.state;

import com.gempukku.polling.LongPollableResource;
import com.gempukku.polling.WaitingRequest;
import com.gempukku.swccgo.communication.GameStateListener;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.seats.SeatPlan;
import com.gempukku.swccgo.logic.GameUtils;
import com.gempukku.swccgo.logic.decisions.AwaitingDecision;
import com.gempukku.swccgo.logic.timing.GameStats;

import java.util.*;

import static com.gempukku.swccgo.game.state.GameEvent.Type.*;

public class GameCommunicationChannel implements GameStateListener, LongPollableResource {
    private volatile List<GameEvent> _events = Collections.synchronizedList(new LinkedList<GameEvent>());
    private String _self;
    private long _lastConsumed = System.currentTimeMillis();
    private int _channelNumber;
    private volatile WaitingRequest _waitingRequest;
    /** Sees every card face up, whoever owns it: the all-hands view of a replay. */
    private boolean _allCards;

    public GameCommunicationChannel(String self, int channelNumber) {
        _self = self;
        _channelNumber = channelNumber;
    }

    /** This channel sees every card face up, as its owner would. Only for a recording, never for a player or a watcher. */
    public GameCommunicationChannel showingAllCards() {
        _allCards = true;
        return this;
    }

    /** Whether this channel is sent a card in this zone: a public zone, or one its owner sees (every such zone, for all cards). */
    private boolean sees(PhysicalCard card) {
        return card.getZone().isPublic() || (card.getZone().isVisibleByOwner() && (_allCards || card.getOwner().equals(_self)));
    }

    @Override
    public String getPlayerId() {
        return _self;
    }

    public int getChannelNumber() {
        return _channelNumber;
    }

    private Map<String, SeatLook> _looks;

    @Override
    public void setLooks(Map<String, SeatLook> looks) {
        _looks = looks;
    }

    @Override
    public void setPlayerOrder(List<String> participants) {
        List<String> participantIds = new LinkedList<String>(participants);
        appendEvent(new GameEvent(P).participantId(_self).allParticipantIds(participantIds).looks(_looks));
    }

    @Override
    public void setSeats(SeatPlan seatPlan) {
        setSeats(seatPlan, null);
    }

    @Override
    public void setSeats(SeatPlan seatPlan, Map<String, String> tableRules) {
        appendEvent(new GameEvent(P).participantId(_self).allParticipantIds(seatPlan.getPlayers()).seatPlan(seatPlan).tableRules(tableRules).looks(_looks));
    }

    @Override
    public synchronized void unregisterRequest(WaitingRequest waitingRequest) {
        _waitingRequest = null;
    }

    @Override
    public synchronized boolean registerRequest(WaitingRequest waitingRequest) {
        if (!_events.isEmpty())
            return true;

        _waitingRequest = waitingRequest;
        return false;
    }

    /** What had happened before this channel began to listen. */
    public synchronized void putBefore(List<GameEvent> events) {
        _events.addAll(0, events);
    }

    protected synchronized void appendEvent(GameEvent event) {
        _events.add(event);
        if (_waitingRequest != null) {
            _waitingRequest.processRequest();
            _waitingRequest = null;
        }
    }


    /**
     * Whom the table waits for, and for how many seconds already; empty when nobody. Not part of the game: a saved
     * game or a recording has none of it. Never says what is asked.
     */
    public void waitsFor(Map<String, Integer> secondsAsked) {
        appendEvent(new GameEvent(WF).allParticipantIds(new ArrayList<>(secondsAsked.keySet())).seconds(new ArrayList<>(secondsAsked.values())));
    }

    /**
     * What this player has passed in advance, and how often it passed. Only the latest one waits for the page, and it
     * comes with whatever comes next: a pass must not wake a waiting page on its own. Never in a recording.
     */
    public synchronized void passing(Map<String, String> settings) {
        List<GameEvent> events = _events;
        synchronized (events) {
            events.removeIf(event -> event.getType() == PS);
            events.add(new GameEvent(PS).passing(settings));
        }
    }

    private boolean alwaysShowCardFront(PhysicalCard card, GameState gameState) {
        // All cards: a face-down stacked card as its owner may examine it. Face-down piles stay face down for everyone.
        return GameUtils.canExamineFaceDownStackedCard(gameState, _allCards ? card.getOwner() : _self, card);
    }

    private int[] getCardIds(Collection<PhysicalCard> cards) {
        int[] result = new int[cards.size()];
        int index = 0;
        for (PhysicalCard card : cards) {
            result[index] = card.getCardId();
            index++;
        }
        return result;
    }

    @Override
    public void setCurrentPhase(String phase) {
        appendEvent(new GameEvent(GPC).phase(phase));
    }

    @Override
    public void cardCreated(PhysicalCard card, GameState gameState, boolean restoreSnapshot) {
        if (!card.isNotShownOnUserInterface() && sees(card))
            appendEvent(new GameEvent(restoreSnapshot ? PCIPAR : PCIP).card(card, gameState, alwaysShowCardFront(card, gameState)));
    }

    @Override
    public void cardReplaced(PhysicalCard card, GameState gameState) {
        if (!card.isNotShownOnUserInterface() && sees(card))
            appendEvent(new GameEvent(RCIP).card(card, gameState, alwaysShowCardFront(card, gameState)));
    }

    @Override
    public void locationsRemoved(Collection<Integer> locationIndexes) {
        appendEvent(new GameEvent(RLFP).locationIndexes(locationIndexes));
    }

    @Override
    public void cardMoved(PhysicalCard card, GameState gameState) {
        appendEvent(new GameEvent(MCIP).card(card, gameState, alwaysShowCardFront(card, gameState)));
    }

    @Override
    public void cardRotated(PhysicalCard card, GameState gameState) {
        appendEvent(new GameEvent(ROCIP).card(card, gameState, alwaysShowCardFront(card, gameState)));
    }

    @Override
    public void cardFlipped(PhysicalCard card, GameState gameState) {
        appendEvent(new GameEvent(FCIP).card(card, gameState, alwaysShowCardFront(card, gameState)));
    }

    @Override
    public void cardTurnedOver(PhysicalCard card, GameState gameState) {
        appendEvent(new GameEvent(TCO).card(card, gameState, alwaysShowCardFront(card, gameState)));
    }

    @Override
    public void cardsRemoved(String zoneOwner, Collection<PhysicalCard> cards) {
        Set<PhysicalCard> removedCardsVisibleByPlayer = new HashSet<PhysicalCard>();
        for (PhysicalCard card : cards) {
            if (!card.isNotShownOnUserInterface() && sees(card))
                removedCardsVisibleByPlayer.add(card);
        }
        if (!removedCardsVisibleByPlayer.isEmpty())
            appendEvent(new GameEvent(RCFP).otherCardIds(getCardIds(removedCardsVisibleByPlayer)).participantId(zoneOwner));
    }

    @Override
    public void startBattle(PhysicalCard location, Collection<PhysicalCard> cards) {
        GameEvent gameEvent = new GameEvent(SB).locationIndex(location.getLocationZoneIndex()).otherCardIds(getCardIds(cards));
        appendEvent(gameEvent);
    }

    @Override
    public void addToBattle(PhysicalCard card, GameState gameState) {
        appendEvent(new GameEvent(ATB).card(card, gameState, alwaysShowCardFront(card, gameState)));
    }

    @Override
    public void removeFromBattle(PhysicalCard card, GameState gameState) {
        appendEvent(new GameEvent(RFB).card(card, gameState, alwaysShowCardFront(card, gameState)));
    }

    @Override
    public void finishBattle() {
        appendEvent(new GameEvent(EB));
    }

    @Override
    public void startAttack(PhysicalCard location, String playerAttacking, String playerDefending, Collection<PhysicalCard> attackingCards, Collection<PhysicalCard> defendingCards) {
        GameEvent gameEvent = new GameEvent(SA).locationIndex(location.getLocationZoneIndex()).otherCardIds(getCardIds(attackingCards)).otherCardIds2(getCardIds(defendingCards));
        gameEvent.playerAttacking(playerAttacking).playerDefending(playerDefending);
        appendEvent(gameEvent);
    }

    @Override
    public void finishAttack() {
        appendEvent(new GameEvent(EA));
    }

    @Override
    public void startDuel(PhysicalCard location, Collection<PhysicalCard> cards) {
        GameEvent gameEvent = new GameEvent(SD).locationIndex(location.getLocationZoneIndex()).otherCardIds(getCardIds(cards));
        appendEvent(gameEvent);
    }

    @Override
    public void finishDuel() {
        appendEvent(new GameEvent(ED));
    }

    @Override
    public void startLightsaberCombat(PhysicalCard location, Collection<PhysicalCard> cards) {
        GameEvent gameEvent = new GameEvent(SLC).locationIndex(location.getLocationZoneIndex()).otherCardIds(getCardIds(cards));
        appendEvent(gameEvent);
    }

    @Override
    public void finishLightsaberCombat() {
        appendEvent(new GameEvent(ELC));
    }

    @Override
    public void startSabacc() {
        appendEvent(new GameEvent(SS));
    }

    @Override
    public void revealSabaccHands() {
        appendEvent(new GameEvent(RSH));
    }

    @Override
    public void finishSabacc() {
        appendEvent(new GameEvent(ES));
    }

    @Override
    public void setCurrentPlayerId(String currentPlayerId) {
        appendEvent(new GameEvent(TC).participantId(currentPlayerId));
    }

    @Override
    public void sendMessage(String message) {
        appendEvent(new GameEvent(M).message(message));
    }

    @Override
    public void sendGameStats(GameStats gameStats) {
        appendEvent(new GameEvent(GS).gameStats(gameStats.makeACopy(_self)));
    }

    @Override
    public void cardAffectedByCard(String playerPerforming, PhysicalCard card, Collection<PhysicalCard> affectedCards, GameState gameState) {
        appendEvent(new GameEvent(CAC).card(card, gameState, true).participantId(playerPerforming).otherCardIds(getCardIds(affectedCards)));
    }

    @Override
    public void interruptPlayed(PhysicalCard card, GameState gameState) {
        appendEvent(new GameEvent(IP).card(card, gameState, true));
    }

    @Override
    public void destinyDrawn(PhysicalCard card, GameState gameState, String destinyText) {
        appendEvent(new GameEvent(DD).card(card, gameState, alwaysShowCardFront(card, gameState)).destinyText(destinyText));
    }

    @Override
    public void cardActivated(String playerPerforming, PhysicalCard card, GameState gameState) {
        appendEvent(new GameEvent(CA).card(card, gameState, alwaysShowCardFront(card, gameState)).participantId(playerPerforming));
    }

    @Override
    public void decisionRequired(String playerId, AwaitingDecision decision) {
        if (playerId.equals(_self))
            appendEvent(new GameEvent(D).awaitingDecision(decision).participantId(playerId));
    }

    @Override
    public void achievementEarned(String playerId, String achievementId, String achievementName, int points, String metal) {
        if (playerId.equals(_self))
            appendEvent(new GameEvent(ACH).achievementId(achievementId).achievementName(achievementName).points(points).metal(metal));
    }

    @Override
    public void achievementEarned(String playerId, String achievementId, String achievementName, String description, int points, String metal) {
        if (playerId.equals(_self))
            appendEvent(new GameEvent(ACH).achievementId(achievementId).achievementName(achievementName)
                    .achievementDescription(description).points(points).metal(metal));
    }

    // synchronized: a poll and a decision POST must not consume one channel's events at the same time (PC #3427)
    public synchronized List<GameEvent> consumeGameEvents() {
        updateLastAccess();
        List<GameEvent> result = _events;
        _events = Collections.synchronizedList(new LinkedList<GameEvent>());
        return result;
    }

    private void updateLastAccess() {
        _lastConsumed = System.currentTimeMillis();
    }

    public long getLastAccessed() {
        return _lastConsumed;
    }
}
