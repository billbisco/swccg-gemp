package com.gempukku.swccgo.achievements;

import com.google.gson.Gson;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.Set;

/** Achievement ids the server is willing to store. The file is the catalog. It does not scrape the wiki. */
public final class AchievementCatalog {
    private static final Set<String> IDS = load();

    private AchievementCatalog() {
    }

    public static Set<String> ids() {
        return IDS;
    }

    static Set<String> load() {
        InputStream in = AchievementCatalog.class.getResourceAsStream("/achievements/catalog.json");
        if (in == null)
            return Set.of();
        try (InputStream stream = in) {
            CatalogRow[] rows = new Gson().fromJson(new InputStreamReader(stream, StandardCharsets.UTF_8), CatalogRow[].class);
            if (rows == null)
                return Set.of();
            Set<String> ids = new HashSet<>();
            for (CatalogRow row : rows) {
                if (row != null && row.id != null && !row.id.isEmpty())
                    ids.add(row.id);
            }
            return Set.copyOf(ids);
        } catch (Exception e) {
            return Set.of();
        }
    }

    private static final class CatalogRow {
        String id;
    }
}
