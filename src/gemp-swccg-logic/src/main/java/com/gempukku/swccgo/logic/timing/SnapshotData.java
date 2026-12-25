package com.gempukku.swccgo.logic.timing;

import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.PhysicalCardImpl;

import java.util.Collections;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.Map;

/**
 * Defines data that is used while creating a snapshot.
 */
public class SnapshotData {
    // Identity: a copy is put in the map before its fields (and so its hashCode) are set.
    private Map<Snapshotable, Snapshotable> snapshotableMap = new IdentityHashMap<Snapshotable, Snapshotable>();

    // Only when a snapshot is put back in play: the cards of the table that is undone, by permanent id
    private Map<Integer, PhysicalCardImpl> _cardsToKeep = Collections.emptyMap();
    private boolean _puttingBack;

    /**
     * For putting a snapshot back in play. Its cards become the cards there are, each filled with what the snapshot says
     * of it, and not other objects. Conditions, filters and effects hold the card they were made for, and a snapshot has the
     * same conditions, filters and effects as the game: with new cards they would go on asking the ones that were undone.
     */
    static SnapshotData keeping(Iterable<PhysicalCard> cards) {
        SnapshotData data = new SnapshotData();
        data._puttingBack = true;
        data._cardsToKeep = new HashMap<Integer, PhysicalCardImpl>();
        for (PhysicalCard card : cards) {
            data._cardsToKeep.put(card.getPermanentCardId(), (PhysicalCardImpl) card);
            data.snapshotableMap.put(card, card);
        }
        return data;
    }

    private Snapshotable newOrKept(Snapshotable data) throws ReflectiveOperationException {
        PhysicalCardImpl kept = data instanceof PhysicalCardImpl ? _cardsToKeep.remove(((PhysicalCardImpl) data).getPermanentCardId()) : null;
        if (kept == null && data instanceof PhysicalCardImpl && !_puttingBack)
            return PhysicalCardImpl.forSnapshot();
        if (kept == null)
            return data.getClass().getDeclaredConstructor().newInstance();
        kept.clearForSnapshot();
        return kept;
    }

    /**
     * Gets the snapshotable to store in the snapshot given a snapshotable. This will return the same snapshotable
     * if a snapshot of it is already in the snapshot data, otherwise a new snapshot is taken and returned.
     * @param data the snapshotable
     */
    public <T extends Snapshotable> T getDataForSnapshot(T data) {
        if (data == null) {
            return null;
        }
        Snapshotable dataToReturn = snapshotableMap.get(data);
        if (dataToReturn == null) {
            try {
                dataToReturn = newOrKept(data);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
            snapshotableMap.put(data, dataToReturn);
            snapshotableMap.put(dataToReturn, dataToReturn);
            data.generateSnapshot(dataToReturn, this);
        }
        return (T) dataToReturn;
    }
}
