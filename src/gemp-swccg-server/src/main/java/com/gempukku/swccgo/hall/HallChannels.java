package com.gempukku.swccgo.hall;

import com.gempukku.swccgo.SubscriptionExpiredException;
import com.gempukku.swccgo.game.Player;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * The open pages of the Game Hall. A player may have several, each with a channel of its own, so that a second one takes nothing from
 * the first. A player has left the hall when the last of them is gone.
 */
class HallChannels {
    /** More pages than anybody reads; the one that asked longest ago makes room. */
    static final int MAX_PAGES_PER_PLAYER = 8;

    private final Map<Player, Map<Integer, HallCommunicationChannel>> _pages = new ConcurrentHashMap<>();

    synchronized void open(Player player, HallCommunicationChannel channel) {
        Map<Integer, HallCommunicationChannel> pages = _pages.computeIfAbsent(player, p -> new ConcurrentHashMap<>());
        while (pages.size() >= MAX_PAGES_PER_PLAYER)
            pages.values().remove(pages.values().stream().min(Comparator.comparingLong(HallCommunicationChannel::getLastAccessed)).orElseThrow());
        pages.put(channel.getChannelNumber(), channel);
    }

    HallCommunicationChannel get(Player player, int channelNumber) throws SubscriptionExpiredException {
        Map<Integer, HallCommunicationChannel> pages = _pages.get(player);
        HallCommunicationChannel channel = pages == null ? null : pages.get(channelNumber);
        if (channel == null)
            throw new SubscriptionExpiredException();
        return channel;
    }

    Set<Player> players() {
        return _pages.keySet();
    }

    Collection<HallCommunicationChannel> all() {
        List<HallCommunicationChannel> all = new ArrayList<>();
        _pages.values().forEach(pages -> all.addAll(pages.values()));
        return all;
    }

    /** Closes the pages that have asked for nothing since then. Returns the players who have none left. */
    synchronized List<Player> closeQuietSince(long time) {
        List<Player> gone = new ArrayList<>();
        for (Player player : new ArrayList<>(_pages.keySet())) {
            Map<Integer, HallCommunicationChannel> pages = _pages.get(player);
            pages.values().removeIf(channel -> channel.getLastAccessed() < time);
            if (pages.isEmpty()) {
                _pages.remove(player);
                gone.add(player);
            }
        }
        return gone;
    }
}
