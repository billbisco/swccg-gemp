package com.gempukku.swccgo.achievements;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Achievements earned in the running season. An icon is present once someone has earned it.
 * The first player to earn it is listed first. Each later player is one line, with that player's earliest replay.
 * Challenger prize points count each achievement once, from Challenger games only.
 */
public final class TournamentAchievementWall {
    public record Earner(String player, String replay, Integer pairingId, long earnedAt) {
    }

    public record Row(String id, String name, String description, int points, List<Earner> earners) {
    }

    /** {@code achievementIds}: the achievements that scored, in catalog order. */
    public record Prize(String player, int points, List<String> achievementIds) {
    }

    public record Page(List<Row> rows, List<Prize> prize) {
    }

    private TournamentAchievementWall() {
    }

    public static Page page(List<AchievementCatalog.Entry> entries, List<TournamentEarn> earns,
                            Map<Integer, String> names, Set<String> challengerEvents, Map<Integer, Integer> gameToPairing) {
        Map<String, Map<Integer, TournamentEarn>> byAchievement = new LinkedHashMap<>();
        if (earns != null) {
            for (TournamentEarn earn : earns) {
                if (earn == null || earn.achievementId() == null)
                    continue;
                Map<Integer, TournamentEarn> players = byAchievement.computeIfAbsent(earn.achievementId(), id -> new LinkedHashMap<>());
                TournamentEarn earlier = players.get(earn.playerId());
                if (earlier == null || earn.earnedAt() < earlier.earnedAt())
                    players.put(earn.playerId(), earn);
            }
        }
        List<Row> rows = new ArrayList<>();
        if (entries != null) {
            for (AchievementCatalog.Entry entry : entries) {
                if (entry == null || entry.id() == null)
                    continue;
                Map<Integer, TournamentEarn> players = byAchievement.get(entry.id());
                if (players == null || players.isEmpty())
                    continue;
                List<Earner> earners = new ArrayList<>();
                for (TournamentEarn earn : players.values()) {
                    String name = playerName(earn.playerId(), names);
                    Integer pairing = gameToPairing == null ? null : gameToPairing.get(earn.gameId());
                    earners.add(new Earner(name, replay(name, earn.recordingId()), pairing, earn.earnedAt()));
                }
                earners.sort(Comparator.comparingLong(Earner::earnedAt).thenComparing(earner -> earner.player() == null ? "" : earner.player()));
                rows.add(new Row(entry.id(), entry.name(), entry.description(), entry.points(), List.copyOf(earners)));
            }
        }
        return new Page(List.copyOf(rows), prize(entries, earns, names, challengerEvents));
    }

    private static List<Prize> prize(List<AchievementCatalog.Entry> entries, List<TournamentEarn> earns,
                                     Map<Integer, String> names, Set<String> challengerEvents) {
        Map<String, Integer> pointsById = new LinkedHashMap<>();
        if (entries != null) {
            for (AchievementCatalog.Entry entry : entries) {
                if (entry != null && entry.id() != null)
                    pointsById.put(entry.id(), entry.points());
            }
        }
        Map<Integer, Map<String, Boolean>> seen = new LinkedHashMap<>();
        if (earns != null && challengerEvents != null) {
            for (TournamentEarn earn : earns) {
                if (earn == null || earn.eventKey() == null || !challengerEvents.contains(earn.eventKey()))
                    continue;
                if (!pointsById.containsKey(earn.achievementId()))
                    continue;
                seen.computeIfAbsent(earn.playerId(), id -> new LinkedHashMap<>()).put(earn.achievementId(), Boolean.TRUE);
            }
        }
        List<Prize> prize = new ArrayList<>();
        for (Map.Entry<Integer, Map<String, Boolean>> player : seen.entrySet()) {
            int total = 0;
            List<String> scored = new ArrayList<>();
            for (String id : pointsById.keySet()) {
                if (player.getValue().containsKey(id)) {
                    total += pointsById.get(id);
                    scored.add(id);
                }
            }
            prize.add(new Prize(playerName(player.getKey(), names), total, List.copyOf(scored)));
        }
        prize.sort(Comparator.comparingInt(Prize::points).reversed().thenComparing(row -> row.player() == null ? "" : row.player()));
        return List.copyOf(prize);
    }

    static String replay(String playerName, String recordingId) {
        if (playerName == null || playerName.isBlank() || recordingId == null || recordingId.isBlank())
            return null;
        // A recording is named by its game: the game link, opened from the earner's seat
        return com.gempukku.swccgo.game.GameRecorder.GAME_LINK + "$" + recordingId;
    }

    private static String playerName(int playerId, Map<Integer, String> names) {
        String name = names == null ? null : names.get(playerId);
        if (name == null || name.isBlank())
            return Integer.toString(playerId);
        return name;
    }
}
