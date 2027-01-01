package com.gempukku.swccgo.logic.effects;

import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.seats.BattleSides;
import com.gempukku.swccgo.logic.modifiers.MayNotHideFromBattleModifier;
import com.gempukku.swccgo.logic.modifiers.MayNotReactFromLocationModifier;
import com.gempukku.swccgo.logic.modifiers.MayNotReactToLocationModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;
import com.gempukku.swccgo.logic.modifiers.NoBattleDamageModifier;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;

/**
 * Options bag for initiating a battle outside the normal "your battle phase + location never battled this turn" path.
 * Shared by Here We Go Again, Counterattack, and future unusual battles. Do not fork a second re-battle system.
 */
public class UnusualBattleInitOptions {
    private final String _playerId;
    private final PhysicalCard _location;
    private final PhysicalCard _sourceCard;
    private final boolean _forFree;
    private final boolean _clearPriorParticipationForLocation;
    private final Collection<Modifier> _extraUntilEndOfBattleModifiers;
    private final BattleSides _endedSides;

    public UnusualBattleInitOptions(String playerId, PhysicalCard location, PhysicalCard sourceCard, boolean forFree,
                                    boolean clearPriorParticipationForLocation, Collection<Modifier> extraUntilEndOfBattleModifiers,
                                    BattleSides endedSides) {
        _playerId = playerId;
        _location = location;
        _sourceCard = sourceCard;
        _forFree = forFree;
        _clearPriorParticipationForLocation = clearPriorParticipationForLocation;
        _extraUntilEndOfBattleModifiers = extraUntilEndOfBattleModifiers != null ? extraUntilEndOfBattleModifiers : Collections.emptyList();
        _endedSides = endedSides;
    }

    /**
     * Shared Here We Go Again / Counterattack package: interrupt player is initiator, participation at the
     * re-battle location is cleared, initiate cost is paid, and printed react/hide/loser-BD restrictions apply.
     * @param endedSides the sides of the battle that just ended, or null in a game for two players
     */
    public static UnusualBattleInitOptions reinitiateBattle(SwccgGame game, String playerId, PhysicalCard location, PhysicalCard sourceCard,
                                                            BattleSides endedSides, Collection<Modifier> additionalModifiers) {
        List<Modifier> extras = new LinkedList<Modifier>();
        extras.addAll(restrictionModifiers(game, sourceCard, location, playerId));
        if (additionalModifiers != null) {
            extras.addAll(additionalModifiers);
        }
        return new UnusualBattleInitOptions(playerId, location, sourceCard, false, true, extras, endedSides);
    }

    /**
     * React/hide/loser-BD package for this re-battle only.
     * Reacts allowed only for opponent of the interrupt player; neither side may react away or hide;
     * loser of this battle ignores battle damage.
     */
    public static List<Modifier> restrictionModifiers(SwccgGame game, PhysicalCard source, PhysicalCard location, String interruptPlayer) {
        List<Modifier> modifiers = new ArrayList<Modifier>();
        modifiers.add(new MayNotHideFromBattleModifier(source, Filters.sameCardId(location)));
        for (String player : game.getGameState().getPlayerOrder().getAllPlayers()) {
            if (!game.getGameState().areOpponents(interruptPlayer, player))
                modifiers.add(new MayNotReactToLocationModifier(source, Filters.sameCardId(location), player));
            modifiers.add(new MayNotReactFromLocationModifier(source, Filters.sameCardId(location), player));
            modifiers.add(new NoBattleDamageModifier(source, Filters.sameCardId(location), player));
        }
        return modifiers;
    }

    public String getPlayerId() {
        return _playerId;
    }

    public PhysicalCard getLocation() {
        return _location;
    }

    public PhysicalCard getSourceCard() {
        return _sourceCard;
    }

    public boolean isForFree() {
        return _forFree;
    }

    public boolean isClearPriorParticipationForLocation() {
        return _clearPriorParticipationForLocation;
    }

    /** The sides of the battle that just ended, or null in a game for two players. */
    public BattleSides getEndedSides() {
        return _endedSides;
    }

    public Collection<Modifier> getExtraUntilEndOfBattleModifiers() {
        return _extraUntilEndOfBattleModifiers;
    }
}
