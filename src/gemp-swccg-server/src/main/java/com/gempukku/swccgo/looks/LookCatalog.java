package com.gempukku.swccgo.looks;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.gempukku.swccgo.achievements.AchievementCatalog;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * What players can wear (#2003, docs/credits.md), from resources/looks.json: titles, card backs, table mats, paints for Podracers, rooms,
 * keepsakes and victory scenes, looks only. An entry
 * that is not right stops the server at its start, not a purchase later.
 */
public final class LookCatalog {
    private static final class Holder {
        private static final LookCatalog CATALOG = load();
    }

    /** One of each can be worn. The code is what the file, the page and the table player_look_choice say. */
    public enum Kind {
        BACK_LIGHT("back-light"), BACK_DARK("back-dark"), TITLE("title"), MAT("mat"), POD("pod"),
        /** The room around the 3D table, on the player's own screen only. */
        ROOM("room"),
        /** A keepsake at the edge of the table. Only ever earned. */
        SHELF("shelf"),
        /** What everybody at the table sees when the player wins. */
        SCENE("scene");

        public final String code;

        Kind(String code) {
            this.code = code;
        }

        public static Kind of(String code) {
            for (Kind kind : values())
                if (kind.code.equals(code))
                    return kind;
            return null;
        }
    }

    /**
     * @param id      never changed: accounts own it by this name. It starts with its kind (a back's with its side), and its
     *                picture is images/backs/&lt;side&gt;cardback-&lt;the rest&gt;.webp or images/mats/&lt;the rest&gt;.webp, where the
     *                game page finds it
     * @param price   in credits; 0 for an item that is only earned
     * @param picture null for a title, and for a paint: podraceScene.js puts that on every Podracer
     * @param earned  the achievement that gives it, or null for an item that is bought
     * @param free    everybody has it: nobody pays for it or gives it away
     */
    public record Item(String id, Kind kind, String name, String line, int price, String picture, String earned, boolean free) {
        /** Whether credits buy it. */
        public boolean sold() {
            return earned == null && !free;
        }
    }

    /** Short enough for one line beside a name on a phone; no comma, which separates the seats in a game's events. */
    private static final Pattern NAME = Pattern.compile("[A-Z][A-Za-z' -]{1,19}"), ID = Pattern.compile("[a-z][a-z0-9-]{2,44}");

    private final Map<String, Item> _items = new LinkedHashMap<>();

    private LookCatalog(JSONArray json) {
        for (Object each : json) {
            JSONObject one = (JSONObject) each;
            Item item = new Item(one.getString("id"), Kind.of(one.getString("kind")), one.getString("name"), one.getString("line"),
                    one.containsKey("price") ? one.getInteger("price") : 0, one.getString("picture"), one.getString("earned"), one.getBooleanValue("free"));
            check(item, one.containsKey("price"));
            if (_items.put(item.id(), item) != null)
                throw new IllegalArgumentException("looks.json has " + item.id() + " twice");
        }
    }

    private static void check(Item item, boolean priced) {
        String wrong = item.id() == null || !ID.matcher(item.id()).matches() ? "its id"
                : item.kind() == null ? "its kind"
                : item.name() == null || !NAME.matcher(item.name()).matches() ? "its name"
                : item.line() == null || item.line().isBlank() ? "its line"
                : item.free() ? (priced || item.earned() != null ? "neither a price nor what earns it, as it is free" : wrongPicture(item))
                : item.kind() == Kind.SHELF && item.earned() == null ? "what earns it: keepsakes are never sold"
                : priced == (item.earned() != null) || (priced && item.price() <= 0) ? "a price above 0, or what earns it"
                : item.earned() != null && !AchievementCatalog.ids().contains(item.earned()) ? "an achievement that exists"
                : item.kind() == Kind.POD && !item.id().startsWith("pod-") ? "an id that starts with pod-"
                : wrongPicture(item);
        if (wrong != null)
            throw new IllegalArgumentException("looks.json: " + item.id() + " needs " + wrong);
    }

    private static String wrongPicture(Item item) {
        if (item.kind() == Kind.TITLE || item.kind() == Kind.POD)
            return item.picture() == null ? null : "no picture";
        return picture(item).equals(item.picture()) ? null : "the picture " + picture(item);
    }

    private static String picture(Item item) {
        String start = switch (item.kind()) {
            case BACK_LIGHT -> "light";
            case BACK_DARK -> "dark";
            case TITLE, MAT, POD, ROOM, SHELF, SCENE -> item.kind().code;
        };
        String folder = switch (item.kind()) {
            case MAT -> "images/mats/";
            case ROOM -> "images/rooms/";
            case SHELF -> "images/shelf/";
            case SCENE -> "images/scenes/";
            default -> "images/backs/" + start + "cardback-";
        };
        return folder + (item.id().startsWith(start + "-") ? item.id().substring(start.length() + 1) : "?") + ".webp";
    }

    public static LookCatalog get() {
        return Holder.CATALOG;
    }

    public static LookCatalog parse(String json) {
        return new LookCatalog(JSON.parseArray(json));
    }

    private static LookCatalog load() {
        try (InputStream in = LookCatalog.class.getResourceAsStream("/looks.json")) {
            if (in == null)
                throw new IllegalStateException("looks.json is missing");
            return parse(new String(in.readAllBytes(), StandardCharsets.UTF_8));
        } catch (IOException exp) {
            throw new IllegalStateException("looks.json can't be read", exp);
        }
    }

    /** In the order of the file, which is the shop's. */
    public Collection<Item> items() {
        return Collections.unmodifiableCollection(_items.values());
    }

    /** Null for an item that is not there (any more). */
    public Item item(String id) {
        return id == null ? null : _items.get(id);
    }
}
