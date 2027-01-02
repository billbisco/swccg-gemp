package com.gempukku.swccgo.looks;

import com.gempukku.swccgo.achievements.AchievementAwardDAO;
import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.bugreport.PlayerNotices;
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

import java.sql.SQLException;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Titles, card backs, table mats, paints for Podracers, rooms, keepsakes and victory scenes (#2003, #2016, #2018, docs/credits.md): what they cost, who has them, and who wears them at the table. They
 * change nothing in a game. An item that an achievement gives is not in the table of bought items: whoever has the
 * achievement has it.
 */
public class Looks {
    private static final Logger LOG = LogManager.getLogger(Looks.class);
    /** The account of the deck library. */
    private static final String LIBRARIAN = "Librarian";

    public enum Bought {YES, HAS_IT, NOT_ENOUGH, NOT_FOR_SALE, PRICE_CHANGED}

    /** What came of a gift. */
    public enum Gift {SENT, NOT_FOR_SALE, PRICE_CHANGED, NO_SUCH_WORDS, NO_SUCH_PLAYER, YOURSELF, HAS_IT, REFUSED, ENOUGH_TODAY, NOT_ENOUGH, NOT_AVAILABLE}

    /** What can be said with a gift, as stored. feedback.js and looksUi.js have the words; nobody can write their own. */
    public static final List<String> GIFT_WORDS = List.of("force", "game", "thanks", "welcome", "birthday", "suits");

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

    private PlayerNotices _notices;
    private int _giftsPerDay;

    /** Without this nobody can give anything to others. */
    public void setGifts(PlayerNotices notices, int perDay) {
        _notices = notices;
        _giftsPerDay = perDay;
    }

    /**
     * Buys an item for good. The credits, the item and the line in the credit history are saved together or not at all,
     * and an account has an item once: a second click or a second tab pays nothing.
     *
     * @param price what the page showed
     */
    public Bought buy(Player player, String id, int price) {
        LookCatalog.Item item = _catalog.item(id);
        if (item == null || !item.sold())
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

    /**
     * Buys an item for somebody else. The credits, the item, the notice to the one who gets it and a line in both credit
     * histories are saved together or not at all.
     *
     * @param to    the name as it was typed
     * @param words one of {@link #GIFT_WORDS}
     */
    public Gift give(Player player, String id, int price, String to, String words) throws SQLException {
        LookCatalog.Item item = _catalog.item(id);
        if (_notices == null || !_notices.canTellGifts())
            return Gift.NOT_AVAILABLE;
        if (item == null || !item.sold())
            return Gift.NOT_FOR_SALE;
        if (price != item.price())
            return Gift.PRICE_CHANGED;
        if (words == null || !GIFT_WORDS.contains(words))
            return Gift.NO_SUCH_WORDS;
        Player friend = person(to);
        if (friend == null)
            return Gift.NO_SUCH_PLAYER;
        if (friend.getId() == player.getId())
            return Gift.YOURSELF;
        _dao.prepare();
        if (_dao.refuses(friend.getId(), player.getId()) || _dao.refuses(friend.getId(), LookDAO.ANYBODY))
            return Gift.REFUSED;
        if (_dao.owned(friend.getId()).contains(id))
            return Gift.HAS_IT;
        Date today = today();
        Gift[] why = {Gift.NOT_ENOUGH};
        boolean paid = _collections.removeCurrencyIfClaimed("Gift to " + friend.getName() + ": " + reason(item), player, CollectionType.MY_CARDS, item.price(),
                friend, "Gift from " + player.getName() + ": " + reason(item), () -> {
            // Asked here, where one gift of a player waits for the other: many clicks at once don't get around the limit
            if (_notices.giftsSince(player.getId(), today) >= _giftsPerDay) {
                why[0] = Gift.ENOUGH_TODAY;
                return false;
            }
            if (!_dao.add(friend.getId(), item.id(), 0, System.currentTimeMillis())) {
                why[0] = Gift.HAS_IT;
                return false;
            }
            if (!_notices.gift(player.getId(), friend.getId(), item.id(), words + " " + item.id()))
                throw new IllegalStateException(player.getName() + " gave " + item.id() + " to " + friend.getName() + " before"); // takes it all back
            return true;
        });
        if (!paid)
            return why[0];
        _notices.changed(friend.getId());
        return Gift.SENT;
    }

    /** Somebody with an account who plays; names may be typed in any case. */
    private Player person(String name) throws SQLException {
        Player person = name == null || name.isBlank() ? null : _players.findPlayerForLogin(name.trim());
        return person == null || Player.isBot(person.getName()) || GuestIdentity.isGuestId(person.getName()) || LIBRARIAN.equals(person.getName())
                || person.hasType(Player.Type.DEACTIVATED) || !person.hasType(Player.Type.UNBANNED) ? null : person;
    }

    /** When the day began, in GMT like the weeks of the allowance. */
    private static Date today() {
        return Date.from(Instant.now().truncatedTo(ChronoUnit.DAYS));
    }

    /**
     * Takes no gifts from this player, whom the account has muted, or takes them again.
     *
     * @param from a name, or null for everybody
     */
    public void refuse(Player player, String from, boolean on) throws SQLException {
        Player person = from == null ? null : _players.findPlayerForLogin(from.trim());
        if (from == null || person != null)
            _dao.refuse(player.getId(), from == null ? LookDAO.ANYBODY : person.getId(), on);
    }

    private static String reason(LookCatalog.Item item) {
        return switch (item.kind()) {
            case TITLE -> "Title: ";
            case BACK_LIGHT -> "Light card back: ";
            case BACK_DARK -> "Dark card back: ";
            case MAT -> "Table mat: ";
            case POD -> "Podracer paint: ";
            case ROOM -> "Room: ";
            case SHELF -> "Keepsake: ";
            case SCENE -> "Victory scene: ";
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
        return item.free() || (item.earned() != null ? _achievements.ownedAchievementIds(playerId) : _dao.owned(playerId)).contains(item.earned() != null ? item.earned() : item.id());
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
            LookCatalog.Item title = now(player, worn, LookCatalog.Kind.TITLE), mat = now(player, worn, LookCatalog.Kind.MAT), pod = now(player, worn, LookCatalog.Kind.POD),
                    shelf = now(player, worn, LookCatalog.Kind.SHELF), scene = now(player, worn, LookCatalog.Kind.SCENE);
            LookCatalog.Item back = side == null ? null : now(player, worn, side == Side.LIGHT ? LookCatalog.Kind.BACK_LIGHT : LookCatalog.Kind.BACK_DARK);
            return title == null && back == null && mat == null && pod == null && shelf == null && scene == null ? null
                    : new SeatLook(title == null ? "" : title.name(), back == null ? "" : back.id(), mat == null ? "" : mat.id(), pod == null ? "" : pod.id(),
                    shelf == null ? "" : shelf.id(), scene == null ? "" : scene.id());
        } catch (RuntimeException exp) {
            LOG.error("The looks of " + playerName + " can't be read", exp);
            return null;
        }
    }

    /** The room around the 3D table, which only its owner sees: its id, or "" for the usual one. */
    public String room(Player player) {
        LookCatalog.Item room = worn(_dao.worn(player.getId()), LookCatalog.Kind.ROOM);
        return room == null ? "" : room.id();
    }

    /** What the shop shows: every item, and whether this player has it and wears it. */
    public Map<String, Object> shop(Player player) {
        Set<String> bought = _dao.owned(player.getId()), achieved = _achievements.ownedAchievementIds(player.getId());
        Map<String, String> worn = _dao.worn(player.getId());
        List<Map<String, Object>> items = new ArrayList<>();
        for (LookCatalog.Item item : _catalog.items()) {
            Map<String, Object> one = new LinkedHashMap<>();
            boolean has = item.free() || (item.earned() == null ? bought.contains(item.id()) : achieved.contains(item.earned()));
            one.put("id", item.id());
            one.put("kind", item.kind().code);
            one.put("name", item.name());
            one.put("line", item.line());
            if (item.picture() != null)
                one.put("picture", item.picture());
            if (item.free())
                one.put("free", true);
            else if (item.earned() == null)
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
        if (_notices != null && _notices.canTellGifts())
            shop.put("gifts", Map.of("left", Math.max(0, _giftsPerDay - _notices.giftsSince(player.getId(), today())), "perDay", _giftsPerDay,
                    "taken", !_dao.refuses(player.getId(), LookDAO.ANYBODY)));
        return shop;
    }
}
