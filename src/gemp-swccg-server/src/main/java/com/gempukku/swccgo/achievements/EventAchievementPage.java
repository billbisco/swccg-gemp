package com.gempukku.swccgo.achievements;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Achievements earned in one event, and the players who earned each one.
 * A player is listed once. Gold wins if any of that player's earns of that achievement were gold.
 */
public final class EventAchievementPage {
    public record Earner(String player, String metal) {
    }

    public record Row(String id, String name, int points, List<Earner> earners) {
    }

    private EventAchievementPage() {
    }

    public static List<Row> rows(List<AchievementCatalog.Entry> entries, List<EventEarn> earns, Map<Integer, String> names) {
        Map<String, Map<Integer, Boolean>> byAchievement = new LinkedHashMap<>();
        if (earns != null) {
            for (EventEarn earn : earns) {
                if (earn == null || earn.achievementId() == null)
                    continue;
                byAchievement.computeIfAbsent(earn.achievementId(), id -> new LinkedHashMap<>())
                        .merge(earn.playerId(), "gold".equals(earn.metal()), Boolean::logicalOr);
            }
        }
        List<Row> rows = new ArrayList<>();
        if (entries == null)
            return List.copyOf(rows);
        for (AchievementCatalog.Entry entry : entries) {
            if (entry == null || entry.id() == null)
                continue;
            Map<Integer, Boolean> players = byAchievement.get(entry.id());
            if (players == null || players.isEmpty())
                continue;
            List<Earner> earners = new ArrayList<>();
            for (Map.Entry<Integer, Boolean> player : players.entrySet()) {
                String metal = Boolean.TRUE.equals(player.getValue()) ? "gold" : "silver";
                earners.add(new Earner(playerName(player.getKey(), names), metal));
            }
            earners.sort(Comparator.comparing(earner -> earner.player() == null ? "" : earner.player()));
            rows.add(new Row(entry.id(), entry.name(), entry.points(), List.copyOf(earners)));
        }
        rows.sort(Comparator.comparingInt(Row::points).reversed()
                .thenComparing(row -> row.name() == null ? "" : row.name())
                .thenComparing(row -> row.id() == null ? "" : row.id()));
        return List.copyOf(rows);
    }

    /** Missing and blank names sort and display as the player id. */
    private static String playerName(int playerId, Map<Integer, String> names) {
        String name = names == null ? null : names.get(playerId);
        if (name == null || name.isBlank())
            return Integer.toString(playerId);
        return name;
    }
}
