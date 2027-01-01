package com.gempukku.swccgo.tournament;

import com.gempukku.swccgo.collection.CollectionsManager;
import com.gempukku.swccgo.db.PlayerDAO;
import com.gempukku.swccgo.db.PlayerTournamentDAO;
import com.gempukku.swccgo.db.vo.CollectionType;
import com.gempukku.swccgo.draft2.SoloDraftDefinitions;
import com.gempukku.swccgo.game.SwccgCardBlueprintLibrary;
import com.gempukku.swccgo.game.formats.SwccgoFormatLibrary;
import com.gempukku.swccgo.league.SealedLeagueProduct;
import com.gempukku.swccgo.packagedProduct.PackagedProductStorage;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;

/**
 * Keeps player-made queues and tournaments in the database, so that they go on after a restart of the server. Without the
 * table, or while the database can't be reached, the hall works as usual and only the storing is left out.
 */
public class PlayerMadeEvents {
    private static final Logger LOG = LogManager.getLogger(PlayerMadeEvents.class);
    /** How long to wait after a failure before the database is tried again. */
    private static final long RETRY_MS = 60 * 1000L;

    /** What a queue needs besides its own state. */
    public record Services(SwccgCardBlueprintLibrary library, SwccgoFormatLibrary formats, PlayerDAO players,
                           CollectionsManager collections, TournamentPrizes prizes, SealedLeagueProduct sealedProduct,
                           PackagedProductStorage packs, SoloDraftDefinitions soloDrafts,
                           TournamentCollectionRegistry collectionRegistry) {
    }

    public record Restored(List<PlayerMadeQueue> queues, List<PlayerConstructedTournament> tournaments) {
    }

    private final PlayerTournamentDAO _dao;
    private final Map<String, String> _stored = new HashMap<>();
    private long _retryAt;
    /** Results that are not stored yet, by the id of the tournament. */
    private final Map<String, String> _results = new HashMap<>();

    public PlayerMadeEvents(PlayerTournamentDAO dao) {
        _dao = dao;
    }

    /** A tournament is over: its result is kept with the next store(). A private one leaves nothing, and neither does one without a game. */
    public void finished(PlayerConstructedTournament tournament, SwccgoFormatLibrary formats, Function<String, Integer> account) {
        if (!tournament.isPrivateEvent() && tournament.getCurrentRound() > 0)
            _results.put(tournament.getTournamentId(), tournament.getResult(formats).toJson(account));
    }

    /** Stores the events that have changed since the last time, and deletes those that have ended. */
    public void store(Collection<TournamentQueue> queues, Collection<Tournament> tournaments) {
        Map<String, String> now = new HashMap<>();
        for (TournamentQueue queue : queues)
            if (queue instanceof PlayerMadeQueue made)
                now.put(made.getQueueId(), made.saveState());
        for (Tournament tournament : tournaments)
            if (tournament instanceof PlayerConstructedTournament made)
                now.put(made.getTournamentId(), made.saveState());
        if (now.equals(_stored) && _results.isEmpty() || System.currentTimeMillis() < _retryAt)
            return;
        try {
            if (!_dao.isAvailable()) {
                _retryAt = System.currentTimeMillis() + RETRY_MS;
                return;
            }
            for (String id : new ArrayList<>(_results.keySet())) {
                _dao.save(MadeEventResult.KEPT + id, _results.get(id));
                _results.remove(id);
            }
            for (Map.Entry<String, String> event : now.entrySet()) {
                if (!event.getValue().equals(_stored.get(event.getKey()))) {
                    _dao.save(event.getKey(), event.getValue());
                    _stored.put(event.getKey(), event.getValue());
                }
            }
            for (String id : new ArrayList<>(_stored.keySet())) {
                if (!now.containsKey(id)) {
                    _dao.delete(id);
                    _stored.remove(id);
                }
            }
        } catch (RuntimeException exp) {
            _retryAt = System.currentTimeMillis() + RETRY_MS;
            LOG.error("Unable to store the player-made tournaments; they are tried again in a minute", exp);
        }
    }

    /** The events that the last server had. One that can't be read is logged and stays in the database. */
    public Restored restore(Services services) {
        Restored restored = new Restored(new ArrayList<>(), new ArrayList<>());
        Map<String, String> states;
        try {
            if (!_dao.isAvailable())
                return restored;
            states = _dao.loadAll();
        } catch (RuntimeException exp) {
            LOG.error("Unable to read the player-made tournaments", exp);
            return restored;
        }
        states.forEach((id, json) -> {
            try {
                PlayerMadeEventState state = PlayerMadeEventState.fromJson(json);
                if (services.formats().getFormat(state.format) == null)
                    throw new IllegalStateException("Unknown format " + state.format);
                if (state.running)
                    restored.tournaments().add(tournament(state, services));
                else
                    restored.queues().add(queue(state, services));
                _stored.put(id, json);
            } catch (RuntimeException exp) {
                LOG.error("Unable to go on with the player-made tournament " + id, exp);
            }
        });
        if (!states.isEmpty())
            LOG.info("Player-made tournaments that go on: " + restored.queues().size() + " waiting, "
                    + restored.tournaments().size() + " running, of " + states.size());
        return restored;
    }

    private static PlayerMadeQueue queue(PlayerMadeEventState state, Services services) {
        Set<String> missing = missingPlayers(state, services);
        PlayerMadeQueue queue = emptyQueue(state, services);
        queue.restore(state, services.library());
        missing.forEach(queue::removePlayer);
        register(state, services);
        return queue;
    }

    private static PlayerConstructedTournament tournament(PlayerMadeEventState state, Services services) {
        Set<String> missing = missingPlayers(state, services);
        TournamentProduct product = product(state);
        // The packs of a draft are only in memory: it starts again. A solo cube draft is in the players' collections.
        PlayerConstructedTournament draftedAgain = null;
        if (state.stage == Tournament.Stage.DRAFT && state.cubeSoloType == null) {
            List<String> drafters = new ArrayList<>(state.players);
            drafters.removeAll(state.dropped);
            drafters.removeAll(missing);
            if (!drafters.isEmpty())
                draftedAgain = emptyQueue(state, services).draftAgain(services.collections(), drafters);
            else
                state.stage = Tournament.Stage.DECK_BUILDING; // nobody is left: it ends there
        }
        register(state, services);
        PlayerConstructedTournament tournament = PlayerConstructedTournament.restore(state, services.library(),
                collectionType(state, product), draftedAgain);
        missing.forEach(tournament::removeMissingPlayer);
        return tournament;
    }

    /** Players whose account was renamed or closed while the event was stored. */
    private static Set<String> missingPlayers(PlayerMadeEventState state, Services services) {
        Set<String> missing = new HashSet<>();
        for (String player : state.players)
            if (services.players().getPlayer(player) == null)
                missing.add(player);
        return missing;
    }

    private static PlayerMadeQueue emptyQueue(PlayerMadeEventState state, Services services) {
        TournamentProduct product = product(state);
        return new PlayerMadeQueue(state.id, state.name, state.host, state.format, state.pairing, state.totalGames,
                state.maxPlayers, state.readyCheckSeconds, state.privateEvent, services.prizes(), state.eventType,
                state.draftMode, product, state.packCount, collectionType(state, product), services.sealedProduct(),
                services.packs(), services.soloDrafts(), services.collectionRegistry());
    }

    private static void register(PlayerMadeEventState state, Services services) {
        TournamentProduct product = product(state);
        if (product != null)
            services.collectionRegistry().register(collectionType(state, product), state.players,
                    product.isJsonCube() ? product.getCubeDraftType() : null);
    }

    private static TournamentProduct product(PlayerMadeEventState state) {
        if (!TournamentProduct.isLimitedType(state.eventType))
            return null;
        TournamentProduct product = TournamentProduct.get(state.product);
        if (product == null)
            throw new IllegalStateException("Unknown product " + state.product);
        return product;
    }

    private static CollectionType collectionType(PlayerMadeEventState state, TournamentProduct product) {
        return product == null ? CollectionType.ALL_CARDS : new CollectionType(state.id, product.getDisplayName());
    }
}
