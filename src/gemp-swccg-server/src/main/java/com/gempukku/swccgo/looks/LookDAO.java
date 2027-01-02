package com.gempukku.swccgo.looks;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

/** Which looks an account has bought, and which it wears (#2003). */
public interface LookDAO {
    /** Called before a purchase's transaction starts: a table can't be made inside one. */
    default void prepare() {
    }

    /**
     * Notes a purchase, in the transaction that is going on ({@link com.gempukku.swccgo.db.CollectionTxn}).
     *
     * @return false if the account has the item already: then nothing must be paid
     */
    boolean add(int playerId, String item, int credits, long now);

    /** The ids of everything the account has bought. */
    Set<String> owned(int playerId);

    /** What the account wears: kind to item. */
    Map<String, String> worn(int playerId);

    /** @param item null takes off what is worn of this kind */
    void wear(int playerId, String kind, String item);

    /** An account takes no gifts from another one that it has muted, or from nobody at all: {@code fromId} {@link #ANYBODY}. */
    void refuse(int playerId, int fromId, boolean on);

    boolean refuses(int playerId, int fromId);

    int ANYBODY = 0;

    /** In memory, for tests and tools. */
    class InMemory implements LookDAO {
        private final Map<Integer, Set<String>> _owned = new HashMap<>();
        private final Map<Integer, Map<String, String>> _worn = new HashMap<>();

        @Override
        public synchronized boolean add(int playerId, String item, int credits, long now) {
            return _owned.computeIfAbsent(playerId, id -> new TreeSet<>()).add(item);
        }

        @Override
        public synchronized Set<String> owned(int playerId) {
            return new TreeSet<>(_owned.getOrDefault(playerId, Set.of()));
        }

        @Override
        public synchronized Map<String, String> worn(int playerId) {
            return new HashMap<>(_worn.getOrDefault(playerId, Map.of()));
        }

        private final Set<String> _refused = new TreeSet<>();

        @Override
        public synchronized void refuse(int playerId, int fromId, boolean on) {
            if (on)
                _refused.add(playerId + " " + fromId);
            else
                _refused.remove(playerId + " " + fromId);
        }

        @Override
        public synchronized boolean refuses(int playerId, int fromId) {
            return _refused.contains(playerId + " " + fromId);
        }

        @Override
        public synchronized void wear(int playerId, String kind, String item) {
            Map<String, String> worn = _worn.computeIfAbsent(playerId, id -> new HashMap<>());
            if (item == null)
                worn.remove(kind);
            else
                worn.put(kind, item);
        }
    }
}
