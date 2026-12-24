package com.gempukku.swccgo.game.state;

import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.logic.timing.SnapshotData;
import com.gempukku.swccgo.logic.timing.Snapshotable;

import java.util.ArrayList;
import java.util.List;

/** What GameState remembers about one player besides the player's cards. */
public class PlayerState implements Snapshotable<PlayerState> {
    boolean lostPileTurnedOver;
    boolean topOfReserveDeckTurnedOver;
    int turnNumber;
    float totalForceGeneration = 1;
    boolean lifeForceDepleted;
    boolean deployedDeathStarLocation;
    boolean deployedAhchToDagobahLocation;
    boolean playedCriticalMission;
    PhysicalCard objective;
    PhysicalCard startingInterrupt;
    PhysicalCard rep;
    List<PhysicalCard> revealedAfterStartingEffect = new ArrayList<>();

    /** Needed to generate snapshot. */
    public PlayerState() {
    }

    @Override
    public void generateSnapshot(PlayerState snapshot, SnapshotData snapshotData) {
        snapshot.lostPileTurnedOver = lostPileTurnedOver;
        snapshot.topOfReserveDeckTurnedOver = topOfReserveDeckTurnedOver;
        snapshot.turnNumber = turnNumber;
        snapshot.totalForceGeneration = totalForceGeneration;
        snapshot.lifeForceDepleted = lifeForceDepleted;
        snapshot.deployedDeathStarLocation = deployedDeathStarLocation;
        snapshot.deployedAhchToDagobahLocation = deployedAhchToDagobahLocation;
        snapshot.playedCriticalMission = playedCriticalMission;
        snapshot.objective = snapshotData.getDataForSnapshot(objective);
        snapshot.startingInterrupt = snapshotData.getDataForSnapshot(startingInterrupt);
        snapshot.rep = snapshotData.getDataForSnapshot(rep);
        for (PhysicalCard card : revealedAfterStartingEffect)
            snapshot.revealedAfterStartingEffect.add(snapshotData.getDataForSnapshot(card));
    }
}
