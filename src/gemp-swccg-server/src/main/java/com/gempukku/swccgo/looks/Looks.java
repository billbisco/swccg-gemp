package com.gempukku.swccgo.looks;

import com.gempukku.swccgo.achievements.AchievementAwardDAO;
import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.collection.CollectionsManager;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.db.PlayerDAO;
import com.gempukku.swccgo.db.vo.CollectionType;
import com.gempukku.swccgo.game.CardCollection;
import com.gempukku.swccgo.game.Player;
import com.gempukku.swccgo.game.state.SeatLook;
import com.gempukku.swccgo.guest.GuestIdentity;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Titles, card backs, table mats and paints for Podracers (#2003, docs/credits.md): what they cost, who has them, and who wears them at the table. They
 * change nothing in a game. An item that an achievement gives is not in the table of bought items: whoever has the
 * achievement has it.
 */
public class Looks {
    private static final Logger LOG = LogManager.getLogger(Looks.class);

    public enum Bought {YES, HAS_IT, NOT_ENOUGH, NOT_FOR_SALE, PRICE_CHANGED}

    private final LookCatalog _catalog;
    private final LookDAO _dao;
    private final CollectionsManager _collections;
    private final AchievementAwardDAO _achievements;
    private final PlayerDAO _players;

    public Looks(LookCatalog catalog, LookDAO dao, CollectionsManager collections, AchievementAwardDAO achievements, PlayerDAO players) {
        _catalog = catalog;
        _dao = dao;
        _collections = collections;
        _achievements = achievements;
        _players = players;
    }

    /**
     * Buys an item for good. The credits, the item and the line in the credit history are saved together or not at all,
     * and an account has an item once: a second click or a second tab pays nothing.
     *
     * @param price what the page showed
     */
    public Bought buy(Player player, String id, int price) {
        LookCatalog.Item item = _catalog.item(id);
        if (item == null || item.earned() != null)
            return Bought.NOT_FOR_SALE;
        if (price != item.price())
            return Bought.PRICE_CHANGED;
        _dao.prepare();
        boolean[] had = new boolean[1];
        boolean paid = _collections.removeCurrencyIfClaimed(reason(item), player, CollectionType.MY_CARDS, item.price(), () -> {
            boolean added = _dao.add(player.getId(), item.id(), item.price(), System.currentTimeMillis());
            had[0] = !added;
            return added;
        });
        return paid ? Bought.YES : had[0] || _dao.owned(player.getId()).contains(id) ? Bought.HAS_IT : Bought.NOT_ENOUGH;
    }

    private static String reason(LookCatalog.Item item) {
        return switch (item.kind()) {
            case TITLE -> "Title: ";
            case BACK_LIGHT -> "Light card back: ";
            case BACK_DARK -> "Dark card back: ";
            case MAT -> "Table mat: ";
            case POD -> "Podracer paint: ";
        } + item.name();
    }

    /**
     * Wears an item that the player has; null is the usual back, or no title.
     *
     * @return false if the player does not have it, or it is of another kind
     */
    public boolean wear(Player player, LookCatalog.Kind kind, String id) {
        LookCatalog.Item item = _catalog.item(id);
        if (kind == null || (id != null && (item == null || item.kind() != kind || !has(player.getId(), item))))
            return false;
        _dao.wear(player.getId(), kind.code, id);
        return true;
    }

    private boolean has(int playerId, LookCatalog.Item item) {
        return (item.earned() != null ? _achievements.ownedAchievementIds(playerId) : _dao.owned(playerId)).contains(item.earned() != null ? item.earned() : item.id());
    }

    private LookCatalog.Item worn(Map<String, String> worn, LookCatalog.Kind kind) {
        LookCatalog.Item item = _catalog.item(worn.get(kind.code));
        return item != null && item.kind() == kind ? item : null;
    }

    /** What is worn of a kind, and really the player's: an achievement can be taken back, or stay behind when accounts are merged. */
    private LookCatalog.Item now(Player player, Map<String, String> worn, LookCatalog.Kind kind) {
        LookCatalog.Item item = worn(worn, kind);
        return item != null && item.earned() != null && !has(player.getId(), item) ? null : item;
    }

    /**
     * How a player sits at a table.
     *
     * @param side of the deck they play
     * @return null for a visitor, a bot, and somebody who wears nothing; also when it can't be read: a game goes on without
     */
    public SeatLook atTable(String playerName, Side side) {
        if (playerName == null || Player.isBot(playerName) || GuestIdentity.isGuestId(playerName))
            return null;
        try {
            Player player = _players.getPlayer(playerName);
            Map<String, String> worn = player == null ? Map.of() : _dao.worn(player.getId());
            if (worn.isEmpty())
                return null;
            LookCatalog.Item title = now(player, worn, LookCatalog.Kind.TITLE), mat = now(player, worn, LookCatalog.Kind.MAT), pod = now(player, worn, LookCatalog.Kind.POD);
            LookCatalog.Item back = side == null ? null : now(player, worn, side == Side.LIGHT ? LookCatalog.Kind.BACK_LIGHT : LookCatalog.Kind.BACK_DARK);
            return title == null && back == null && mat == null && pod == null ? null
                    : new SeatLook(title == null ? "" : title.name(), back == null ? "" : back.id(), mat == null ? "" : mat.id(), pod == null ? "" : pod.id());
        } catch (RuntimeException exp) {
            LOG.error("The looks of " + playerName + " can't be read", exp);
            return null;
        }
    }

    /** What the shop shows: every item, and whether this player has it and wears it. */
    public Map<String, Object> shop(Player player) {
        Set<String> bought = _dao.owned(player.getId()), achieved = _achievements.ownedAchievementIds(player.getId());
        Map<String, String> worn = _dao.worn(player.getId());
        List<Map<String, Object>> items = new ArrayList<>();
        for (LookCatalog.Item item : _catalog.items()) {
            Map<String, Object> one = new LinkedHashMap<>();
            boolean has = item.earned() == null ? bought.contains(item.id()) : achieved.contains(item.earned());
            one.put("id", item.id());
            one.put("kind", item.kind().code);
            one.put("name", item.name());
            one.put("line", item.line());
            if (item.picture() != null)
                one.put("picture", item.picture());
            if (item.earned() == null)
                one.put("price", item.price());
            else {
                one.put("achievement", AchievementCatalog.name(item.earned()));
                one.put("how", AchievementCatalog.description(item.earned()));
            }
            one.put("owned", has);
            one.put("worn", has && item.id().equals(worn.get(item.kind().code)));
            items.add(one);
        }
        CardCollection collection = _collections.getPlayerCollection(player, CollectionType.MY_CARDS.getCode());
        Map<String, Object> shop = new LinkedHashMap<>();
        shop.put("player", player.getName());
        shop.put("credits", collection == null ? 0 : collection.getCurrency());
        shop.put("items", items);
        return shop;
    }
}
