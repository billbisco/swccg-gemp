package com.gempukku.swccgo.guest;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.LongSupplier;
import java.util.function.Predicate;

/**
 * Minigames for visitors without an account (swccg-guild/work#1988): whether they may play, and how many they may
 * start. A visitor sits under their guest id, plays for fun, in private, and nothing is recorded for them except the
 * Sabacc campaign's progress. A minigame is short and a campaign is many tables, so the limits are wider than Play now's.
 */
public class GuestMinigames {
    static final int LIVE_PER_IP = 6;
    static final int STARTS_PER_IP_PER_HOUR = 90;
    static final int STARTS_PER_HOUR = 1200;
    static final int LIVE = 60;

    private final boolean _enabled;
    private final GuestLimits _limits;
    private final Map<String, String> _ipOfGame = new ConcurrentHashMap<>();
    private final Predicate<String> _running;

    /** @param running whether the game with this id is still being played */
    public GuestMinigames(GuestSettings settings, Predicate<String> running, LongSupplier clock) {
        _enabled = settings.enabled();
        _running = running;
        _limits = new GuestLimits(new GuestSettings(_enabled, LIVE, LIVE_PER_IP, STARTS_PER_IP_PER_HOUR, STARTS_PER_HOUR,
                settings.ipAllowlist(), settings.unloadIdleMinutes(), settings.capEvictIdleMinutes(), settings.saveRetentionDays()), clock);
    }

    public boolean enabled() {
        return _enabled;
    }

    /** Counts a start; null when the visitor may start a minigame, else what to tell them. */
    public synchronized String refuseStart(String ip) {
        if (!_enabled)
            return "Create a free account to play the minigames.";
        _ipOfGame.keySet().removeIf(gameId -> !_running.test(gameId));
        if (_ipOfGame.size() >= LIVE)
            return "All the visitors' tables are taken right now. Try again in a few minutes, or create a free account to play at once.";
        _limits.cleanup();
        int live = 0;
        for (String other : _ipOfGame.values())
            if (other.equals(String.valueOf(ip)))
                live++;
        GuestLimits.Decision decision = _limits.tryStart(ip, live);
        if (decision.allowed())
            return null;
        return "too_many_games".equals(decision.reason()) ? "You have a lot of games open. Finish one first."
                : "That is a lot of games in an hour. Wait a little, or create a free account to play on.";
    }

    public void started(String gameId, String ip) {
        if (gameId != null)
            _ipOfGame.put(gameId, String.valueOf(ip));
    }
}
