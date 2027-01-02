package com.gempukku.swccgo.credits;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

/** Which rewards an account has been paid (#2001). Each reward has a name, and is there once per account. */
public interface CreditRewardDAO {
    /** Called before a payment's transaction starts: a table can't be made inside one. */
    default void prepare() {
    }

    /**
     * Notes a payment, in the transaction that is going on ({@link com.gempukku.swccgo.db.CollectionTxn}).
     *
     * @param gameId the game it is for, or null; an account is paid once at most for one game
     * @return false if the account already has this reward, or one for this game: then nothing must be paid
     */
    boolean claim(int playerId, String reward, String gameId, int credits, long now);

    /** The names of the account's rewards that start like this. */
    Set<String> paid(int playerId, String prefix);

    /** In memory, for tests and tools. */
    class InMemory implements CreditRewardDAO {
        private final Map<Integer, Map<String, String>> _paid = new HashMap<>();

        @Override
        public synchronized boolean claim(int playerId, String reward, String gameId, int credits, long now) {
            Map<String, String> paid = _paid.computeIfAbsent(playerId, id -> new HashMap<>());
            if (paid.containsKey(reward) || (gameId != null && paid.containsValue(gameId)))
                return false;
            paid.put(reward, gameId);
            return true;
        }

        @Override
        public synchronized Set<String> paid(int playerId, String prefix) {
            Set<String> names = new TreeSet<>();
            for (String name : _paid.getOrDefault(playerId, Map.of()).keySet())
                if (name.startsWith(prefix))
                    names.add(name);
            return names;
        }
    }
}
