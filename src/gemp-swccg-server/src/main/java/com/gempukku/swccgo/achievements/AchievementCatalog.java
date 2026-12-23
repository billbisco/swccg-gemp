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
    private static final Set<String> IDS = grantable(ROWS);

    /**
     * One row the board can show. Ids that start with {@code test-} stay in {@link #ids()} and stay off the board.
     * A {@code retired} row ({@code "retired": true} in the file) is no longer earned: it is left out of {@link #ids()}
     * (so no new award is stored) and of {@link #entries()}, but {@link #allEntries()} keeps it so awards already
     * stored still show where someone earned it.
     */
    public record Entry(String id, String name, String description, int points, String group, String side, boolean retired) {
        public Entry(String id, String name, String description, int points, String group, String side) {
            this(id, name, description, points, group, side, false);
        }
    }

    /**
     * The 17 achievement sections, in board and wiki order. Every catalog row's {@code group} is one of these
     * (guarded by AchievementSectionsTests). Placement rules for new rows: achievement-tests/DESIGN.md.
     */
    public static final List<String> SECTIONS = List.of(
            "Game",
            "Battle",
            "Weapons & Devices",
            "Force",
            "Jedi & Sith",
            "Objectives",
            "Characters",
            "Species",
            "Jabba's Palace",
            "Professions & Droids",
            "Captives & Creatures",
            "Starfighters",
            "Capital Ships & Space",
            "Vehicles",
            "Locations",
            "Podracing & Sabacc",
            "Interrupts & Effects");

    private AchievementCatalog() {
    }

    /** Ids a game may still award: every row except retired ones. */
    public static Set<String> ids() {
        return IDS;
    }

    /** Board order: the catalog file, skipping grant-only test ids and retired rows. */
    public static List<Entry> entries() {
        return entries(false);
    }

    /** Board order, retired rows included (flagged). For pages that show only what was earned. */
    public static List<Entry> allEntries() {
        return entries(true);
    }

    public static boolean retired(String id) {
        CatalogRow row = BY_ID.get(id);
        return row != null && Boolean.TRUE.equals(row.retired);
    }

    private static List<Entry> entries(boolean withRetired) {
        List<Entry> visible = new ArrayList<>();
        for (CatalogRow row : ROWS) {
            if (row.id == null || row.id.startsWith("test-"))
                continue;
            boolean retired = Boolean.TRUE.equals(row.retired);
            if (retired && !withRetired)
                continue;
            visible.add(new Entry(
                    row.id,
                    row.name == null ? row.id : row.name,
                    row.description == null ? "" : row.description,
                    row.points == null ? 0 : row.points,
                    row.group == null ? "" : row.group,
                    row.side == null ? "" : row.side,
                    retired));
        }
        return List.copyOf(visible);
    }

    public static String name(String id) {
        CatalogRow row = BY_ID.get(id);
        if (row == null || row.name == null)
            return id;
        return row.name;
    }

    public static String description(String id) {
        CatalogRow row = BY_ID.get(id);
        if (row == null || row.description == null)
            return "";
        return row.description;
    }

    public static int points(String id) {
        CatalogRow row = BY_ID.get(id);
        if (row == null || row.points == null)
            return 0;
        return row.points;
    }

    /**
     * The main catalog, then the batch files {@code /achievements/catalog-bNN.json} (NN = 01..99) that exist,
     * in that order (swccg-guild/work#1673: each build batch adds its rows in its own file). An id seen twice
     * keeps its first row.
     */
    static List<CatalogRow> load() {
        List<CatalogRow> ordered = new ArrayList<>();
        Map<String, CatalogRow> seen = new HashMap<>();
        readInto("/achievements/catalog.json", ordered, seen);
        for (int i = 1; i <= 99; i++)
            readInto(String.format("/achievements/catalog-b%02d.json", i), ordered, seen);
        return List.copyOf(ordered);
    }

    private static void readInto(String resource, List<CatalogRow> ordered, Map<String, CatalogRow> seen) {
        InputStream in = AchievementCatalog.class.getResourceAsStream(resource);
        if (in == null)
            return;
        try (InputStream stream = in) {
            CatalogRow[] rows = new Gson().fromJson(new InputStreamReader(stream, StandardCharsets.UTF_8), CatalogRow[].class);
            if (rows == null)
                return;
            for (CatalogRow row : rows) {
                if (row != null && row.id != null && !row.id.isEmpty() && seen.putIfAbsent(row.id, row) == null)
                    ordered.add(row);
            }
        } catch (Exception e) {
            // a broken batch file must not take the whole catalog down; its rows are simply missing
        }
    }

    private static Set<String> grantable(List<CatalogRow> rows) {
        Set<String> ids = new java.util.HashSet<>();
        for (CatalogRow row : rows) {
            if (!Boolean.TRUE.equals(row.retired))
                ids.add(row.id);
        }
        return Set.copyOf(ids);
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
        Boolean retired;
    }
}
