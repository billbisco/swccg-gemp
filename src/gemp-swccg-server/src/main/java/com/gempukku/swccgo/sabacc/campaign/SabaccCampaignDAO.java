package com.gempukku.swccgo.sabacc.campaign;

/** Where Sabacc campaigns are kept (swccg-guild/work#1802): one JSON state per account. */
public interface SabaccCampaignDAO {
    /** The player's saved campaign as JSON, or null if they never started one. */
    String load(String playerName);

    void save(String playerName, String stateJson);

    /** Forgets this player's campaign. */
    void delete(String playerName);

    /** Keeps campaigns in memory only (tests, and servers without a database). */
    class InMemory implements SabaccCampaignDAO {
        private final java.util.Map<String, String> _states = new java.util.concurrent.ConcurrentHashMap<>();

        @Override
        public String load(String playerName) {
            return _states.get(playerName);
        }

        @Override
        public void save(String playerName, String stateJson) {
            _states.put(playerName, stateJson);
        }

        @Override
        public void delete(String playerName) {
            _states.remove(playerName);
        }
    }
}
