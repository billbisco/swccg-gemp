package com.gempukku.swccgo.collection;

import com.gempukku.swccgo.db.CollectionDAO;
import com.gempukku.swccgo.db.PlayerDAO;
import com.gempukku.swccgo.db.vo.CollectionType;
import com.gempukku.swccgo.game.CardCollection;
import com.gempukku.swccgo.game.Player;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** The real collections of players, kept in memory, with their credit history. */
public final class TestCollections {
    /** "Rey +150 Game with Finn" */
    public final List<String> history = Collections.synchronizedList(new ArrayList<>());
    public final CollectionsManager manager;

    public TestCollections(PlayerDAO players) {
        Map<String, CardCollection> rows = new ConcurrentHashMap<>();
        manager = new CollectionsManager(players, new CollectionDAO() {
            @Override
            public Map<Integer, CardCollection> getPlayerCollectionsByType(String type) {
                return new HashMap<>();
            }

            @Override
            public CardCollection getPlayerCollection(int playerId, String type) {
                return rows.get(playerId + type);
            }

            @Override
            public void setPlayerCollection(int playerId, String type, CardCollection collection) {
                rows.put(playerId + type, collection);
            }
        }, new TransferDAO() {
            @Override
            public boolean hasUndeliveredPackages(String player) {
                return false;
            }

            @Override
            public Map<String, ? extends CardCollection> consumeUndeliveredPackages(String player) {
                return Map.of();
            }

            @Override
            public void addTransferTo(boolean notifyPlayer, String player, String reason, String collectionName, int currency, CardCollection items) {
                history.add(player + " +" + currency + " " + reason);
            }

            @Override
            public void addNote(String player, String reason, String collectionName) {
                history.add(player + " " + reason);
            }

            @Override
            public void addTransferFrom(String player, String reason, String collectionName, int currency, CardCollection items) {
                history.add(player + " -" + currency + " " + reason);
            }
        });
    }

    public int credits(Player player) {
        return manager.getPlayerCollection(player, CollectionType.MY_CARDS.getCode()).getCurrency();
    }
}
