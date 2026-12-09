package com.gempukku.swccgo.achievements;

import com.google.gson.Gson;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Achievement ids, names, and points the server is willing to store. The file is the catalog. It does not scrape the wiki. */
public final class AchievementCatalog {
    private static final List<CatalogRow> ROWS = load();
    private static final Map<String, CatalogRow> BY_ID = index(ROWS);
    private static final Set<String> IDS = Set.copyOf(BY_ID.keySet());

    /** One row the board can show. Ids that start with {@code test-} stay in {@link #ids()} and stay off the board. */
    public record Entry(String id, String name, String description, int points, String group, String side) {
    }

    private AchievementCatalog() {
    }

    public static Set<String> ids() {
        return IDS;
    }

    /** Board order: the catalog file, skipping grant-only test ids. */
    public static List<Entry> entries() {
        List<Entry> visible = new ArrayList<>();
        for (CatalogRow row : ROWS) {
            if (row.id == null || row.id.startsWith("test-"))
                continue;
            visible.add(new Entry(
                    row.id,
                    row.name == null ? row.id : row.name,
                    row.description == null ? "" : row.description,
                    row.points == null ? 0 : row.points,
                    row.group == null ? "" : row.group,
                    row.side == null ? "" : row.side));
        }
        return List.copyOf(visible);
    }

    public static String name(String id) {
        CatalogRow row = BY_ID.get(id);
        if (row == null || row.name == null)
            return id;
        return row.name;
    }

    public static int points(String id) {
        CatalogRow row = BY_ID.get(id);
        if (row == null || row.points == null)
            return 0;
        return row.points;
    }

    static List<CatalogRow> load() {
        InputStream in = AchievementCatalog.class.getResourceAsStream("/achievements/catalog.json");
        if (in == null)
            return List.of();
        try (InputStream stream = in) {
            CatalogRow[] rows = new Gson().fromJson(new InputStreamReader(stream, StandardCharsets.UTF_8), CatalogRow[].class);
            if (rows == null)
                return List.of();
            List<CatalogRow> ordered = new ArrayList<>();
            Map<String, CatalogRow> seen = new HashMap<>();
            for (CatalogRow row : rows) {
                if (row != null && row.id != null && !row.id.isEmpty() && seen.putIfAbsent(row.id, row) == null)
                    ordered.add(row);
            }
            return List.copyOf(ordered);
        } catch (Exception e) {
            return List.of();
        }
    }

    private static Map<String, CatalogRow> index(List<CatalogRow> rows) {
        Map<String, CatalogRow> byId = new HashMap<>();
        for (CatalogRow row : rows)
            byId.put(row.id, row);
        return Map.copyOf(byId);
    }

    private static final class CatalogRow {
        String id;
        String name;
        Integer points;
        String description;
        String group;
        String side;
    }
}
