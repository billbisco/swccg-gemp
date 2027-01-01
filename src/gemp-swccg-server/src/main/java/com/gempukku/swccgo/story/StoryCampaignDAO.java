package com.gempukku.swccgo.story;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Where story campaigns are kept: one row per campaign, its state as JSON. A player has several. */
public interface StoryCampaignDAO {
    /** The player's campaigns as JSON, the one played last first. */
    List<String> loadAll(String playerName);

    /** @return the campaign as JSON, or null if this player has none with this id */
    String load(String playerName, String campaignId);

    void save(String playerName, String campaignId, String stateJson);

    void delete(String playerName, String campaignId);

    /** In memory only: for tests, and for a server without a database. */
    class InMemory implements StoryCampaignDAO {
        private final Map<String, Map<String, String>> _campaigns = new LinkedHashMap<>();

        @Override
        public synchronized List<String> loadAll(String playerName) {
            List<String> all = new ArrayList<>(_campaigns.getOrDefault(playerName, Map.of()).values());
            java.util.Collections.reverse(all);
            return all;
        }

        @Override
        public synchronized String load(String playerName, String campaignId) {
            return _campaigns.getOrDefault(playerName, Map.of()).get(campaignId);
        }

        @Override
        public synchronized void save(String playerName, String campaignId, String stateJson) {
            Map<String, String> mine = _campaigns.computeIfAbsent(playerName, name -> new LinkedHashMap<>());
            mine.remove(campaignId);
            mine.put(campaignId, stateJson);
        }

        @Override
        public synchronized void delete(String playerName, String campaignId) {
            _campaigns.getOrDefault(playerName, new LinkedHashMap<>()).remove(campaignId);
        }
    }
}
