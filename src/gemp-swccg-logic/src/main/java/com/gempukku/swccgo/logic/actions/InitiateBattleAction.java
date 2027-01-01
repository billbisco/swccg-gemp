package com.gempukku.swccgo.logic.actions;

import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.seats.BattleStart;
import com.gempukku.swccgo.logic.effects.BattleEffect;
import com.gempukku.swccgo.logic.effects.PayInitiateBattleCostEffect;
import com.gempukku.swccgo.logic.timing.PassthruEffect;
import com.gempukku.swccgo.logic.modifiers.Modifier;
import com.gempukku.swccgo.logic.timing.Action;
import com.gempukku.swccgo.logic.timing.Effect;
import com.gempukku.swccgo.logic.timing.SnapshotData;

import java.util.Collections;
import java.util.List;

/**
 * The action to initiate a battle.
 */
public class InitiateBattleAction extends AbstractTopLevelRuleAction {
    private PhysicalCard _location;
    private boolean _useForceCostApplied;
    private boolean _battleInitiated;
    private boolean _free;
    private List<String> _defenders;
    private boolean _canceled;
    private boolean _askedWhom;

    /**
     * Needed to generate snapshot.
     */
    public InitiateBattleAction() {
    }

    @Override
    public void generateSnapshot(Action selfSnapshot, SnapshotData snapshotData) {
        super.generateSnapshot(selfSnapshot, snapshotData);
        InitiateBattleAction snapshot = (InitiateBattleAction) selfSnapshot;

        snapshot._location = snapshotData.getDataForSnapshot(_location);
        snapshot._useForceCostApplied = _useForceCostApplied;
        snapshot._battleInitiated = _battleInitiated;
        snapshot._free = _free;
        snapshot._defenders = _defenders;
        snapshot._canceled = _canceled;
        snapshot._askedWhom = _askedWhom;
    }

    /**
     * Creates an action to initiate a battle at the specified location.
     * @param playerId the player initiating the battle
     * @param location the location
     */
    public InitiateBattleAction(String playerId, final PhysicalCard location, boolean free) {
        super(location, playerId);
        _location = location;
        _free = free;
    }

    public PhysicalCard getLocation() {
        return _location;
    }

    /** With more than two players: whom the attacker chose to battle, not empty. */
    public void setDefenders(List<String> defenders) {
        _defenders = defenders;
    }

    /** The attacker looked whom to battle and changed their mind: nothing happens and nothing is paid. */
    public void cancelBattle() {
        _canceled = true;
    }

    @Override
    public boolean isAlwaysAgainstOneOpponent() {
        return true;
    }

    @Override
    public String getText() {
        if (_free)
            return "Initiate battle for free";
        return "Initiate battle";
    }

    @Override
    public Effect nextEffect(SwccgGame game) {
        if (_canceled)
            return null;
        // A card starts this battle: nobody was asked yet whom it is against
        if (_defenders == null && !_askedWhom && game.getGameState().getSeatsInPlay() != null) {
            _askedWhom = true;
            return new PassthruEffect(this) {
                @Override
                protected void doPlayEffect(SwccgGame game) {
                    BattleStart.askWhom(game, getPerformingPlayer(), _location, defenders -> _defenders = defenders);
                }
            };
        }
        if (!isAnyCostFailed()) {
            Effect cost = getNextCost();
            if (cost != null)
                return cost;

            if (!_useForceCostApplied) {
                _useForceCostApplied = true;

                appendCost(new PayInitiateBattleCostEffect(this, _location, getPerformingPlayer(), _free));
                return getNextCost();
            }

            if (!_battleInitiated) {
                _battleInitiated = true;

                return new BattleEffect(this, _location, _defenders, getAddedModifiers());
            }

            Effect effect = getNextEffect();
            if (effect != null)
                return effect;
        }

        return null;
    }

    public List<Modifier> getAddedModifiers() {
        return Collections.emptyList();
    }

    @Override
    public boolean wasActionCarriedOut() {
        return _battleInitiated;
    }
}
