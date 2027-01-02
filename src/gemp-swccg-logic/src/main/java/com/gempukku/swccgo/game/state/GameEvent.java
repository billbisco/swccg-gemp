package com.gempukku.swccgo.game.state;

import com.gempukku.swccgo.common.CardCategory;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.seats.SeatPlan;
import com.gempukku.swccgo.logic.GameUtils;
import com.gempukku.swccgo.logic.decisions.AwaitingDecision;
import com.gempukku.swccgo.logic.timing.GameStats;

import java.util.Collection;
import java.util.List;

public class GameEvent {
    public enum Type {
        P, GPC, TC,
        PCIP, PCIPAR, MCIP, RCFP, RCIP, ROCIP, FCIP, RLFP, TCO,
        // Attack
        SA, EA,
        // Battle
        SB, RFB, ATB, EB,
        // Duel
        SD, ED,
        // Lightsaber Combat
        SLC, ELC,
        // Sabacc
        SS, RSH, ES,
        M, W,
        GS,
        CAC, IP, DD, CA, D,
        // Achievement
        ACH,
        // Whom the table waits for, more than two players only
        WF,
        // The player's own passes in advance (docs/passing.md); only to that player's page
        PS,
        // What everybody may know about a card now (its card info). Only in recordings, for the inspector of a replay
        CI
    }

    private String _message;
    private String _side;
    private Type _type;
    private Zone _zone;
    private String _participantId;
    private String _zoneOwnerId;
    private Integer _locationIndex;
    private String _systemName;
    private List<String> _allParticipantIds;
    private SeatPlan _seatPlan;
    private java.util.Map<String, String> _tableRules;
    private java.util.Map<String, SeatLook> _looks;
    private Integer _index;
    private String _blueprintId;
    private String _testingText;
    private String _backSideTestingText;
    private Boolean _horizontal;
    private Integer _cardId;
    private Integer _targetCardId;
    private String _phase;
    private Boolean _inverted;
    private Boolean _sideways;
    private Boolean _frozen;
    private Boolean _suspendedOrTurnedOff;
    private Boolean _collapsed;
    private Integer _count;
    private String _destinyText;
    private String _cardInfo;
    private Collection<Integer> _seconds;
    private java.util.Map<String, String> _passing;
    private int[] _otherCardIds;
    private int[] _otherCardIds2;
    private String _playerAttacking;
    private String _playerDefending;
    private Collection<Integer> _locationIndexes;
    private GameStats _gameStats;
    private AwaitingDecision _awaitingDecision;
    private String _achievementId;
    private String _achievementName;
    private String _achievementDescription;
    private Integer _points;
    private String _metal;

    public GameEvent(Type type) {
        _type = type;
    }

    public Integer getIndex() {
        return _index;
    }

    public GameEvent index(int index) {
        _index = index;
        return this;
    }

    public Type getType() {
        return _type;
    }

    public GameStats getGameStats() {
        return _gameStats;
    }

    public GameEvent gameStats(GameStats gameStats) {
        _gameStats = gameStats;
        return this;
    }

    public AwaitingDecision getAwaitingDecision() {
        return _awaitingDecision;
    }

    public GameEvent awaitingDecision(AwaitingDecision awaitingDecision) {
        _awaitingDecision = awaitingDecision;
        return this;
    }

    public Zone getZone() {
        return _zone;
    }

    public GameEvent zone(Zone zone) {
        _zone = zone;
        return this;
    }

    public String getMessage() {
        return _message;
    }

    public GameEvent message(String message) {
        _message = message;
        return this;
    }

    public Integer getCount() {
        return _count;
    }

    public GameEvent count(int count) {
        _count = count;
        return this;
    }

    public int[] getOtherCardIds() {
        return _otherCardIds;
    }

    public GameEvent otherCardIds(int[] otherCardIds) {
        _otherCardIds = otherCardIds;
        return this;
    }

    public int[] getOtherCardIds2() {
        return _otherCardIds2;
    }

    public GameEvent otherCardIds2(int[] otherCardIds2) {
        _otherCardIds2 = otherCardIds2;
        return this;
    }

    public String getPlayerAttacking() {
        return _playerAttacking;
    }

    public GameEvent playerAttacking(String playerAttacking) {
        _playerAttacking = playerAttacking;
        return this;
    }

    public String getPlayerDefending() {
        return _playerDefending;
    }

    public GameEvent playerDefending(String playerDefending) {
        _playerDefending = playerDefending;
        return this;
    }

    public String getParticipantId() {
        return _participantId;
    }

    public GameEvent participantId(String participantId) {
        _participantId = participantId;
        return this;
    }

    public List<String> getAllParticipantIds() {
        return _allParticipantIds;
    }

    public GameEvent allParticipantIds(List<String> allParticipantIds) {
        _allParticipantIds = allParticipantIds;
        return this;
    }

    /** Who sits where; only with more than two players. */
    public SeatPlan getSeatPlan() {
        return _seatPlan;
    }

    public java.util.Map<String, String> getTableRules() {
        return _tableRules;
    }

    public GameEvent tableRules(java.util.Map<String, String> tableRules) {
        _tableRules = tableRules;
        return this;
    }

    /** What the players wear (#2003), by player; null when nobody wears anything. */
    public java.util.Map<String, SeatLook> getLooks() {
        return _looks;
    }

    public GameEvent looks(java.util.Map<String, SeatLook> looks) {
        _looks = looks;
        return this;
    }

    public GameEvent seatPlan(SeatPlan seatPlan) {
        _seatPlan = seatPlan;
        return this;
    }

    public String getSide() {
        return _side;
    }

    public GameEvent side(String side) {
        _side = side;
        return this;
    }

    public String getZoneOwnerId() {
        return _zoneOwnerId;
    }

    public GameEvent zoneOwnerId(String zoneOwnerId) {
        _zoneOwnerId = zoneOwnerId;
        return this;
    }

    public Integer getLocationIndex() {
        return _locationIndex;
    }

    public GameEvent locationIndex(int locationIndex) {
        _locationIndex = locationIndex;
        return this;
    }

    public Collection<Integer> getLocationIndexes() {
        return _locationIndexes;
    }

    public GameEvent locationIndexes(Collection<Integer> locationIndexes) {
        _locationIndexes = locationIndexes;
        return this;
    }

    public GameEvent card(PhysicalCard physicalCard, GameState gameState, boolean alwaysShowCardFront) {
        String blueprintId = physicalCard.getBlueprintId(gameState, alwaysShowCardFront);
        boolean hiddenIdentity = GameUtils.isGenericCardBack(blueprintId);
        GameEvent gameEvent = cardId(physicalCard.getCardId()).blueprintId(blueprintId);
        if (!hiddenIdentity) {
            gameEvent = gameEvent.testingText(physicalCard.getTestingText(gameState, alwaysShowCardFront, false));
            gameEvent = gameEvent.backSideTestingText(physicalCard.getTestingText(gameState, alwaysShowCardFront, true));
        }
        gameEvent = gameEvent.horizontal(GameUtils.serializeAsHorizontal(physicalCard, gameState, alwaysShowCardFront));
        gameEvent = gameEvent.participantId(physicalCard.getOwner()).zone(physicalCard.getZone()).zoneOwnerId(physicalCard.getZoneOwner());
        gameEvent = gameEvent.locationIndex(physicalCard.getLocationZoneIndex()).inverted(physicalCard.isInverted()).sideways(physicalCard.isSideways());
        gameEvent = gameEvent.frozen(physicalCard.isFrozen()).suspendedOrTurnedOff(physicalCard.isSuspended() || physicalCard.isBinaryOff() || physicalCard.isMissing());
        gameEvent = gameEvent.collapsed(physicalCard.isCollapsed()).phase(gameState.getCurrentPhase().toString());

        // Get the system name (or starship/vehicle persona or card id) related to this location.
        // Skip when the client only receives a generic card back so a sniffer cannot tell a site from an Effect.
        PhysicalCard systemSource = physicalCard;
        if (physicalCard.getZone() == Zone.BETWEEN_SITES) {
            PhysicalCard left = gameState.getBetweenSiteLeft(physicalCard);
            if (left != null) {
                systemSource = left;
            }
        }
        if (!hiddenIdentity && systemSource.getBlueprint().getCardCategory() == CardCategory.LOCATION) {
            if (systemSource.getPartOfSystem() != null) {
                gameEvent = gameEvent.systemName(systemSource.getPartOfSystem());
            } else if (systemSource.getSystemOrbited() != null) {
                gameEvent = gameEvent.systemName(systemSource.getSystemOrbited());
            } else if (systemSource.getBlueprint().getRelatedStarshipOrVehiclePersona() != null) {
                gameEvent = gameEvent.systemName(systemSource.getBlueprint().getRelatedStarshipOrVehiclePersona().name());
            } else if (systemSource.getRelatedStarshipOrVehicle() != null) {
                if (!systemSource.getRelatedStarshipOrVehicle().getBlueprint().getPersonas().isEmpty())
                    gameEvent = gameEvent.systemName(systemSource.getRelatedStarshipOrVehicle().getBlueprint().getPersonas().iterator().next().name());
                else
                    gameEvent = gameEvent.systemName(String.valueOf(systemSource.getRelatedStarshipOrVehicle().getCardId()));
            }
        }

        PhysicalCard attachedTo = physicalCard.getAttachedTo();
        if (attachedTo != null)
            gameEvent = gameEvent.targetCardId(attachedTo.getCardId());
        PhysicalCard stackedOn = physicalCard.getStackedOn();
        if (stackedOn != null)
            gameEvent = gameEvent.targetCardId(stackedOn.getCardId());
        return gameEvent;
    }

    public String getBlueprintId() {
        return _blueprintId;
    }

    public GameEvent blueprintId(String blueprintId) {
        _blueprintId = blueprintId;
        return this;
    }

    public String getTestingText() {
        return _testingText;
    }

    public GameEvent testingText(String text) {
        _testingText = text;
        return this;
    }

    public String getBackSideTestingText() {
        return _backSideTestingText;
    }

    public GameEvent backSideTestingText(String text) {
        _backSideTestingText = text;
        return this;
    }

    public Boolean getHorizontal() {
        return _horizontal;
    }

    public GameEvent horizontal(Boolean horizontal) {
        _horizontal = horizontal;
        return this;
    }

    public Integer getCardId() {
        return _cardId;
    }

    public GameEvent cardId(int cardId) {
        _cardId = cardId;
        return this;
    }

    public String getSystemName() {
        return _systemName;
    }

    public GameEvent systemName(String systemName) {
        _systemName = systemName;
        return this;
    }

    public Integer getTargetCardId() {
        return _targetCardId;
    }

    public GameEvent targetCardId(int targetCardId) {
        _targetCardId = targetCardId;
        return this;
    }

    public String getPhase() {
        return _phase;
    }

    public GameEvent phase(String phase) {
        _phase = phase;
        return this;
    }

    public Boolean isInverted() {
        return _inverted;
    }

    public GameEvent inverted(Boolean inverted) {
        _inverted = inverted;
        return this;
    }

    public Boolean isSideways() {
        return _sideways;
    }

    public GameEvent sideways(Boolean sideways) {
        _sideways = sideways;
        return this;
    }

    public Boolean isFrozen() {
        return _frozen;
    }

    public GameEvent frozen(Boolean frozen) {
        _frozen = frozen;
        return this;
    }

    public Boolean isSuspendedOrTurnedOff() {
        return _suspendedOrTurnedOff;
    }

    public GameEvent suspendedOrTurnedOff(Boolean suspendedOrTurnedOff) {
        _suspendedOrTurnedOff = suspendedOrTurnedOff;
        return this;
    }

    public Boolean isCollapsed() {
        return _collapsed;
    }

    public GameEvent collapsed(Boolean collapsed) {
        _collapsed = collapsed;
        return this;
    }

    /** PS: the settings as the page reads them, by attribute. */
    public java.util.Map<String, String> getPassing() {
        return _passing;
    }

    public GameEvent passing(java.util.Map<String, String> passing) {
        _passing = passing;
        return this;
    }

    /** WF: how long each of the players named has been asked. */
    public Collection<Integer> getSeconds() {
        return _seconds;
    }

    public GameEvent seconds(Collection<Integer> seconds) {
        _seconds = seconds;
        return this;
    }

    public String getCardInfo() {
        return _cardInfo;
    }

    public GameEvent cardInfo(int cardId, String cardInfo) {
        _cardId = cardId;
        _cardInfo = cardInfo;
        return this;
    }

    public String getDestinyText() {
        return _destinyText;
    }

    public GameEvent destinyText(String destinyType) {
        _destinyText = destinyType;
        return this;
    }

    public String getAchievementId() {
        return _achievementId;
    }

    public GameEvent achievementId(String achievementId) {
        _achievementId = achievementId;
        return this;
    }

    public String getAchievementName() {
        return _achievementName;
    }

    public GameEvent achievementName(String achievementName) {
        _achievementName = achievementName;
        return this;
    }

    public String getAchievementDescription() {
        return _achievementDescription;
    }

    public GameEvent achievementDescription(String achievementDescription) {
        _achievementDescription = achievementDescription;
        return this;
    }

    public Integer getPoints() {
        return _points;
    }

    public GameEvent points(int points) {
        _points = points;
        return this;
    }

    public String getMetal() {
        return _metal;
    }

    public GameEvent metal(String metal) {
        _metal = metal;
        return this;
    }
}
