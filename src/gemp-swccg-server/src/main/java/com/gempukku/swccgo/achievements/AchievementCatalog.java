package com.gempukku.swccgo.achievements;

import com.google.gson.Gson;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/** Achievement ids, names, and points the server is willing to store. The file is the catalog. It does not scrape the wiki. */
public final class AchievementCatalog {
    private static final Map<String, CatalogRow> BY_ID = load();
    private static final Set<String> IDS = Set.copyOf(BY_ID.keySet());

    private AchievementCatalog() {
    }

    public static Set<String> ids() {
        return IDS;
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

    static Map<String, CatalogRow> load() {
        InputStream in = AchievementCatalog.class.getResourceAsStream("/achievements/catalog.json");
        if (in == null)
            return Map.of();
        try (InputStream stream = in) {
            CatalogRow[] rows = new Gson().fromJson(new InputStreamReader(stream, StandardCharsets.UTF_8), CatalogRow[].class);
            if (rows == null)
                return Map.of();
            Map<String, CatalogRow> byId = new HashMap<>();
            for (CatalogRow row : rows) {
                if (row != null && row.id != null && !row.id.isEmpty())
                    byId.putIfAbsent(row.id, row);
            }
            return Map.copyOf(byId);
        } catch (Exception e) {
            return Map.of();
        }
    }

    private static final class CatalogRow {
        String id;
        String name;
        Integer points;
    }
}
