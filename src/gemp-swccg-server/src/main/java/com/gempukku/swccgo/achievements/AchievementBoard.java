package com.gempukku.swccgo.achievements;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Turns the catalog and a player's earns into the tiles on the account board.
 * Gold stays if the same achievement was also earned in a casual game.
 * The replay link is the earliest earn that still has a recording.
 */
public final class AchievementBoard {
    public record ShownEarn(String metal, long earnedAt, String eventKey, String replay) {
    }

    public record Tile(String id, String name, String description, int points, String group, String side,
                       String metal, int count, Long firstEarnedAt, String replay, List<ShownEarn> earns, boolean retired) {
    }

    private AchievementBoard() {
    }

    public static String replay(String playerName, String recordingId) {
        if (playerName == null || playerName.isEmpty() || recordingId == null || recordingId.isEmpty())
            return null;
        // A recording is named by its game: the game link, opened from the earner's seat
        return com.gempukku.swccgo.game.GameRecorder.GAME_LINK + "$" + recordingId;
    }

    public static List<Tile> tiles(List<AchievementCatalog.Entry> entries, List<PlayerEarn> earns, String playerName) {
        Map<String, List<ShownEarn>> byId = new LinkedHashMap<>();
        if (earns != null) {
            for (PlayerEarn earn : earns) {
                if (earn == null || earn.achievementId() == null)
                    continue;
                byId.computeIfAbsent(earn.achievementId(), id -> new ArrayList<>())
                        .add(new ShownEarn(earn.metal(), earn.earnedAt(), earn.eventKey(), replay(playerName, earn.recordingId())));
            }
        }
        List<Tile> tiles = new ArrayList<>();
        if (entries == null)
            return tiles;
        for (AchievementCatalog.Entry entry : entries) {
            List<ShownEarn> shown = byId.getOrDefault(entry.id(), List.of());
            // A retired row stays only for players who earned it before it was retired.
            if (entry.retired() && shown.isEmpty())
                continue;
            tiles.add(tile(entry, shown));
        }
        return tiles;
    }

    /**
     * The earns as another player sees them (swccg-guild/work#1449): a casual game stays private, so its replay is left
     * out, because anybody with a replay's link can watch it. A league or tournament game keeps its replay.
     */
    public static List<PlayerEarn> forOthers(List<PlayerEarn> earns) {
        List<PlayerEarn> shown = new ArrayList<>();
        if (earns == null)
            return shown;
        for (PlayerEarn earn : earns) {
            if (earn == null || earn.eventKey() != null)
                shown.add(earn);
            else
                shown.add(new PlayerEarn(earn.achievementId(), earn.metal(), earn.earnedAt(), null, null));
        }
        return shown;
    }

    private static Tile tile(AchievementCatalog.Entry entry, List<ShownEarn> earns) {
        String metal = "black";
        boolean silver = false;
        ShownEarn first = null;
        ShownEarn firstWithReplay = null;
        for (ShownEarn earn : earns) {
            if ("gold".equals(earn.metal()))
                metal = "gold";
            else if ("silver".equals(earn.metal()))
                silver = true;
            if (first == null || earn.earnedAt() < first.earnedAt())
                first = earn;
            if (earn.replay() != null && (firstWithReplay == null || earn.earnedAt() < firstWithReplay.earnedAt()))
                firstWithReplay = earn;
        }
        if ("black".equals(metal) && silver)
            metal = "silver";
        return new Tile(
                entry.id(),
                entry.name(),
                entry.description(),
                entry.points(),
                entry.group(),
                entry.side() == null ? "" : entry.side(),
                metal,
                earns.size(),
                first == null ? null : first.earnedAt(),
                firstWithReplay == null ? null : firstWithReplay.replay(),
                List.copyOf(earns),
                entry.retired());
    }
}
