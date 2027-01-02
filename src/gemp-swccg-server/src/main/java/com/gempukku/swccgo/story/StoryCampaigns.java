package com.gempukku.swccgo.story;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.gempukku.swccgo.logic.story.StoryScenario;
import com.gempukku.swccgo.logic.story.StoryState;
import com.gempukku.swccgo.logic.vo.SwccgDeck;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Plays story campaigns from their {@link StoryBook}. It alone decides what happens: the page sends what the player does,
 * games report how they ended, and each step is saved before the page hears of it. How a book works: docs/story-campaign.md.
 */
public class StoryCampaigns {
    private static final Logger LOG = LogManager.getLogger(StoryCampaigns.class);
    public static final int MOST_CAMPAIGNS = 10;
    public static final int LONGEST_NAME = 24;
    /** What a delivered package pays. */
    public static final int DELIVERY = 40;

    /** The player asked for something that can't be done now; the message is for them. */
    public static class StoryException extends Exception {
        public StoryException(String message) {
            super(message);
        }
    }

    /** A game to open: everything but the seats. */
    public record GameToOpen(String player, String campaignId, String game, String formatCode, String title, String opponent,
                             SwccgDeck light, SwccgDeck dark, StoryScenario scenario, boolean clever) {
    }

    /** The hall: opens games and brings them back. */
    public interface Table {
        /** @return the game's id */
        String open(GameToOpen game) throws Exception;

        /** Puts a game back on the server if need be. @return false if it is gone */
        boolean resume(String player, String campaignId, String gameId) throws Exception;

        /** Nobody will go on with this game. */
        void forget(String gameId);

        /** A character that can be put on the table anywhere. */
        boolean isCharacter(String blueprintId);

        /** @throws StoryException with what is wrong with the deck */
        void checkDeck(String formatCode, SwccgDeck deck) throws StoryException;

        String titleOf(String blueprintId);
    }

    private final StoryCampaignDAO _dao;
    private final StoryBook _book;
    private final Random _random;
    private final Map<String, Object> _locks = new ConcurrentHashMap<>();
    private volatile Table _table;

    public StoryCampaigns(StoryCampaignDAO dao) {
        this(dao, StoryBook.lightPrologue(), new Random());
    }

    public StoryCampaigns(StoryCampaignDAO dao, StoryBook book, Random random) {
        _dao = dao;
        _book = book;
        _random = random;
    }

    public void setTable(Table table) {
        _table = table;
    }

    public StoryBook getBook() {
        return _book;
    }

    private Object lock(String player) {
        return _locks.computeIfAbsent(player, name -> new Object());
    }

    // ---- campaigns

    /** What the page needs before a campaign is open: the player's campaigns and who they can be. */
    public Map<String, Object> list(String player) {
        List<Map<String, Object>> campaigns = new ArrayList<>();
        for (String json : _dao.loadAll(player)) {
            StoryProgress progress = StoryProgress.fromJson(json);
            Map<String, Object> one = new LinkedHashMap<>();
            one.put("id", progress.id);
            one.put("name", progress.name);
            one.put("species", progress.species);
            one.put("rank", _book.ranks.get(progress.rank));
            one.put("objective", objective(progress).text);
            one.put("done", progress.has("prologue_biggs_recruit"));
            one.put("updatedAt", progress.updatedAt);
            campaigns.add(one);
        }
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("campaign", _book.campaign);
        body.put("title", _book.title);
        body.put("species", backgrounds(_book.species));
        body.put("professions", backgrounds(_book.professions));
        body.put("campaigns", campaigns);
        body.put("most", MOST_CAMPAIGNS);
        body.put("longestName", LONGEST_NAME);
        return body;
    }

    private List<Map<String, Object>> backgrounds(List<StoryBook.Background> all) {
        List<Map<String, Object>> result = new ArrayList<>();
        for (StoryBook.Background one : all) {
            Map<String, Object> shown = new LinkedHashMap<>();
            shown.put("id", one.id);
            shown.put("name", one.name);
            shown.put("group", one.group);
            shown.put("home", one.home);
            shown.put("text", one.text);
            shown.put("cards", cards(one.pack()));
            result.add(shown);
        }
        return result;
    }

    private List<Map<String, Object>> cards(Map<String, Integer> cards) {
        List<Map<String, Object>> result = new ArrayList<>();
        cards.forEach((card, copies) -> result.add(Map.of("card", card, "title", title(card), "copies", copies)));
        return result;
    }

    public Map<String, Object> create(String player, String name, String species, String profession) throws StoryException {
        String clean = checkName(name);
        StoryBook.Background people = StoryBook.find(_book.species, species), trade = StoryBook.find(_book.professions, profession);
        if (people == null)
            throw new StoryException("Choose who you are.");
        if (trade == null)
            throw new StoryException("Choose what you do.");
        synchronized (lock(player)) {
            if (_dao.loadAll(player).size() >= MOST_CAMPAIGNS)
                throw new StoryException("You have " + MOST_CAMPAIGNS + " campaigns. Delete one to start another.");
            StoryProgress progress = new StoryProgress();
            progress.id = UUID.randomUUID().toString();
            progress.story = _book.id;
            progress.name = clean;
            progress.species = species;
            progress.profession = profession;
            // for lines that are only for one species or profession
            progress.flags.add("is:" + species);
            progress.flags.add("is:" + profession);
            progress.collection.putAll(pack(progress));
            progress.startedAt = System.currentTimeMillis();
            go(progress, _book.start);
            return save(player, progress);
        }
    }

    /** The cards of the player's species and profession. Both packs may hold the same card. */
    private Map<String, Integer> pack(StoryProgress progress) {
        Map<String, Integer> pack = new LinkedHashMap<>();
        for (StoryBook.Background one : new StoryBook.Background[]{StoryBook.find(_book.species, progress.species), StoryBook.find(_book.professions, progress.profession)})
            if (one != null)
                one.pack().forEach((card, copies) -> pack.merge(card, copies, Integer::sum));
        return pack;
    }

    static String checkName(String name) throws StoryException {
        String clean = name == null ? "" : name.strip();
        int length = clean.codePointCount(0, clean.length());
        if (length == 0)
            throw new StoryException("Enter a name.");
        if (length > LONGEST_NAME)
            throw new StoryException("A name has at most " + LONGEST_NAME + " characters.");
        if (clean.codePoints().anyMatch(c -> Character.isISOControl(c) || Character.getType(c) == Character.FORMAT))
            throw new StoryException("A name can't have control characters.");
        return clean;
    }

    public void delete(String player, String id) throws StoryException {
        synchronized (lock(player)) {
            StoryProgress progress = load(player, id);
            _dao.delete(player, id);
            Table table = _table;
            if (table != null && progress.running != null && progress.running.gameId != null)
                table.forget(progress.running.gameId);
        }
    }

    /** Gives an account an achievement it earned in a campaign; once is enough. */
    public interface Achievements {
        void earn(String player, String achievementId);
    }

    private volatile Achievements _achievements;

    public void setAchievements(Achievements achievements) {
        _achievements = achievements;
    }

    private void earn(String player, StoryProgress progress) {
        for (StoryBook.Achievement achievement : _book.achievements) {
            if (!achievement.applies(progress) || progress.achievements.contains(achievement.id))
                continue;
            progress.achievements.add(achievement.id);
            progress.newAchievements.add(achievement.id);
            Achievements achievements = _achievements;
            if (achievements == null)
                continue;
            try {
                achievements.earn(player, achievement.id);
            } catch (RuntimeException exp) {
                // the story goes on without it
                LOG.error("The achievement " + achievement.id + " of " + player + " was not saved", exp);
            }
        }
    }

    private static List<String> achievementNames(List<String> ids) {
        return ids.stream().map(com.gempukku.swccgo.achievements.AchievementCatalog::name).toList();
    }

    private StoryProgress load(String player, String id) throws StoryException {
        String json = id == null ? null : _dao.load(player, id);
        if (json == null)
            throw new StoryException("This campaign is not there any more.");
        StoryProgress progress = StoryProgress.fromJson(json);
        if (!_book.hasStep(progress.step)) {
            // The story has changed since: this part of it begins again
            progress.running = null;
            go(progress, _book.start);
        }
        if (progress.decks.isEmpty() && progress.has("scene2")) {
            // From before a campaign had decks of its own
            Map<String, Integer> first = firstDeck(progress);
            first.forEach((card, copies) -> progress.collection.merge(card, copies, Math::max));
            progress.decks.add(first);
        }
        return progress;
    }

    private Map<String, Object> save(String player, StoryProgress progress) {
        progress.updatedAt = System.currentTimeMillis();
        earn(player, progress);
        _dao.save(player, progress.id, progress.toJson());
        return view(progress);
    }

    public Map<String, Object> get(String player, String id) throws StoryException {
        synchronized (lock(player)) {
            return view(load(player, id));
        }
    }

    // ---- moving on

    private void go(StoryProgress progress, String next) {
        progress.step = next;
        progress.beat = 0;
        if (next.startsWith("choose:") && choice(next).checkpoint) {
            progress.checkpoint = null;
            progress.checkpoint = progress.toJson();
        }
        if (next.startsWith("game:")) {
            progress.running = new StoryProgress.Running();
            progress.running.game = next.substring("game:".length());
        }
        if (next.equals("sneak")) {
            progress.sneak = new StoryProgress.Sneak();
            _book.sneak.guards.forEach(guard -> progress.sneak.looks += guard.watching ? 'w' : 'a');
        }
    }

    private StoryBook.Choice choice(String step) {
        return _book.choices.get(step.substring(step.indexOf(':') + 1));
    }

    private void apply(StoryProgress progress, List<String> effects) {
        for (String effect : effects) {
            int colon = effect.indexOf(':');
            String what = colon < 0 ? effect : effect.substring(0, colon), value = effect.substring(colon + 1);
            switch (what) {
                case "flag" -> progress.flags.add(value);
                case "unflag" -> progress.flags.remove(value);
                case "grant" -> {
                    String[] card = value.split("\\*");
                    give(progress, card[0], card.length > 1 ? Integer.parseInt(card[1]) : 1);
                }
                case "keep" -> give(progress, value, Math.max(0, 1 - progress.copies(value)));
                case "deck" -> {
                    Map<String, Integer> first = firstDeck(progress);
                    first.forEach((card, copies) -> give(progress, card, copies - progress.copies(card)));
                    progress.decks = new ArrayList<>(List.of(first));
                    progress.deck = 0;
                }
                case "credits" -> progress.credits += Integer.parseInt(value);
                case "link" -> progress.links = Math.min(StoryDecks.LARGEST - StoryDecks.SIZE, progress.links + 1);
                case "rare", "uncommon", "common" -> give(progress, StoryShop.any(_random, List.of(1, 2), what.substring(0, 1).toUpperCase()), 1);
                case "one" -> {
                    String[] any = value.split(",");
                    give(progress, any[_random.nextInt(any.length)], 1);
                }
                case "pool" -> give(progress, _book.pool.get(_random.nextInt(_book.pool.size())), 1);
                case "reveal" -> progress.revealed.add(value);
                case "at" -> moveTo(progress, value);
                case "safe" -> progress.safe = true;
                case "rank" -> progress.rank = value;
                default -> throw new IllegalStateException("The book asks for " + effect);
            }
        }
    }

    private static void clearNews(StoryProgress progress) {
        progress.news.clear();
        progress.lost = 0;
        progress.newCards.clear();
        progress.newAchievements.clear();
    }

    private void give(StoryProgress progress, String card, int copies) {
        if (copies <= 0)
            return;
        progress.collection.merge(card, copies, Integer::sum);
        progress.newCards.merge(card, copies, Integer::sum);
        progress.news.add(title(card) + (copies > 1 ? " ×" + copies : ""));
    }

    private static void moveTo(StoryProgress progress, String place) {
        progress.at = place;
        progress.x = null;
        progress.y = null;
    }

    private String title(String card) {
        Table table = _table;
        String title = table == null ? null : table.titleOf(card);
        return title == null ? card : title;
    }

    private static void expect(boolean ok) throws StoryException {
        if (!ok)
            throw new StoryException("The story has moved on. Here is where it stands.");
    }

    /** The player has read up to this line of a scene; at the last one the story goes on. */
    public Map<String, Object> read(String player, String id, String sceneId, int beat, boolean done) throws StoryException {
        synchronized (lock(player)) {
            StoryProgress progress = load(player, id);
            expect(("scene:" + sceneId).equals(progress.step));
            StoryBook.Scene scene = _book.scenes.get(sceneId);
            if (done) {
                clearNews(progress);
                apply(progress, scene.effects);
                go(progress, scene.next);
            } else {
                progress.beat = Math.max(0, Math.min(beat, scene.beats.size() - 1));
            }
            return save(player, progress);
        }
    }

    public Map<String, Object> choose(String player, String id, String optionId) throws StoryException {
        synchronized (lock(player)) {
            StoryProgress progress = load(player, id);
            expect(progress.step.startsWith("choose:"));
            take(progress, choice(progress.step).options, optionId);
            return save(player, progress);
        }
    }

    private void take(StoryProgress progress, List<StoryBook.Option> options, String optionId) throws StoryException {
        StoryBook.Option option = options.stream().filter(o -> o.id.equals(optionId) && o.applies(progress)).findFirst().orElse(null);
        expect(option != null);
        clearNews(progress);
        pay(progress, option.cost);
        apply(progress, option.effects);
        go(progress, option.next);
    }

    /** Takes the campaign back to the moment before the answer to Biggs. */
    public Map<String, Object> restoreCheckpoint(String player, String id) throws StoryException {
        synchronized (lock(player)) {
            StoryProgress progress = load(player, id);
            if (progress.checkpoint == null)
                throw new StoryException("There is no earlier choice to go back to.");
            expect(progress.running == null || progress.running.gameId == null);
            StoryProgress before = StoryProgress.fromJson(progress.checkpoint);
            before.checkpoint = progress.checkpoint;
            before.achievements = progress.achievements;
            return save(player, before);
        }
    }

    // ---- the overworld

    private StoryBook.Place place(StoryProgress progress, String placeId) throws StoryException {
        StoryBook.Place place = _book.places.get(placeId);
        expect(place != null && (!isHidden(placeId) || progress.revealed.contains(placeId)));
        return place;
    }

    private static boolean isHidden(String placeId) {
        JSONObject place = MAP.getJSONObject("places").getJSONObject(placeId);
        return place != null && place.getBooleanValue("hidden");
    }

    private static final JSONObject MAP = JSON.parseObject(StoryBook.tatooineMap());

    /** The player walked into a place, or stopped in the open (place null). */
    public Map<String, Object> walk(String player, String id, String placeId, Integer x, Integer y) throws StoryException {
        synchronized (lock(player)) {
            StoryProgress progress = load(player, id);
            expect("map".equals(progress.step) && progress.running == null);
            clearNews(progress);
            if (placeId != null) {
                // A place without a part in the story is only somewhere to have been
                if (_book.places.containsKey(placeId)) {
                    place(progress, placeId);
                    progress.at = placeId;
                }
                progress.safe = false;
            }
            progress.x = clamp(x, MAP.getJSONObject("grid").getIntValue("cols") * MAP.getJSONObject("grid").getIntValue("tileWidth"));
            progress.y = clamp(y, MAP.getJSONObject("grid").getIntValue("rows") * MAP.getJSONObject("grid").getIntValue("tileHeight"));
            return save(player, progress);
        }
    }

    private static Integer clamp(Integer value, int most) {
        return value == null ? null : Math.max(0, Math.min(most, value));
    }

    /** What the player does at a place, or at a spot in a town. */
    public Map<String, Object> act(String player, String id, String placeId, String spotId, String actionId) throws StoryException {
        synchronized (lock(player)) {
            StoryProgress progress = load(player, id);
            expect("map".equals(progress.step) && progress.running == null);
            StoryBook.Place place = place(progress, placeId);
            moveTo(progress, placeId);
            if ("delivery".equals(actionId)) {
                deliver(progress, placeId, place);
            } else {
                StoryBook.Place spot = spotId == null ? place : place.spots.get(spotId);
                expect(spot != null);
                take(progress, spot.actions, actionId);
            }
            return save(player, progress);
        }
    }

    /** Something to do on another planet, or the way back to the map. */
    public Map<String, Object> travel(String player, String id, String planet, String actionId) throws StoryException {
        synchronized (lock(player)) {
            StoryProgress progress = load(player, id);
            expect("galaxy".equals(progress.step) && planet != null && _book.galaxy.containsKey(planet));
            take(progress, _book.galaxy.get(planet).actions, actionId);
            return save(player, progress);
        }
    }

    private void deliver(StoryProgress progress, String placeId, StoryBook.Place place) throws StoryException {
        expect(place.delivery && progress.has("answered"));
        clearNews(progress);
        if (progress.deliveryFrom == null) {
            progress.deliveryFrom = placeId;
        } else {
            expect(!progress.deliveryFrom.equals(placeId));
            progress.deliveryFrom = null;
            progress.deliveries++;
            apply(progress, List.of("pool", "credits:" + DELIVERY));
        }
    }

    /** A patrol caught the player on the way. It is saved before the player sees it, so looking again changes nothing. */
    public Map<String, Object> patrol(String player, String id, String near, Integer x, Integer y, String enemy) throws StoryException {
        synchronized (lock(player)) {
            StoryProgress progress = load(player, id);
            expect("map".equals(progress.step));
            if (progress.running != null)
                return view(progress);
            expect(!progress.safe);
            clearNews(progress);
            progress.x = x;
            progress.y = y;
            StoryBook.Place place = _book.places.get(near);
            progress.running = new StoryProgress.Running();
            progress.running.game = _book.wandering.contains(enemy) ? enemy : _book.wandering.get(0);
            progress.running.accepted = false;
            progress.running.site = place != null ? place.site : _book.patrolSite.get("default");
            return save(player, progress);
        }
    }

    public Map<String, Object> answerPatrol(String player, String id, boolean fight) throws StoryException {
        synchronized (lock(player)) {
            StoryProgress progress = load(player, id);
            expect(progress.running != null && !progress.running.accepted);
            if (fight) {
                progress.running.accepted = true;
                progress.step = "game:" + progress.running.game;
            } else {
                progress.running = null;
                progress.safe = true;
            }
            return save(player, progress);
        }
    }

    // ---- shops

    private StoryBook.Shop shopAt(StoryProgress progress, String placeId, String spotId) throws StoryException {
        expect("map".equals(progress.step) && progress.running == null);
        StoryBook.Place place = place(progress, placeId), spot = spotId == null ? place : place.spots.get(spotId);
        expect(spot != null && spot.shop != null);
        return spot.shop;
    }

    private StoryShop.Stock stock(StoryProgress progress, String placeId, StoryBook.Shop shop) {
        StoryShop.Stock stock = progress.shops.get(placeId);
        if (stock == null || progress.games - stock.since >= StoryShop.RESTOCK) {
            stock = new StoryShop.Stock();
            stock.since = progress.games;
            stock.cards = StoryShop.stock(_random, shop.sets);
            progress.shops.put(placeId, stock);
        }
        return stock;
    }

    private static int price(StoryProgress progress, StoryBook.Shop shop, int full) {
        return shop.friend != null && progress.has(shop.friend) ? full * 4 / 5 : full;
    }

    /**
     * What the player does in a shop; the answer has the shop as it is then.
     * @param what "look", "buy", "sell" or "pack"
     */
    public Map<String, Object> shop(String player, String id, String placeId, String spotId, String what, String card) throws StoryException {
        synchronized (lock(player)) {
            StoryProgress progress = load(player, id);
            StoryBook.Shop shop = shopAt(progress, placeId, spotId);
            StoryShop.Stock stock = stock(progress, placeId, shop);
            clearNews(progress);
            switch (what == null ? "" : what) {
                case "look" -> {
                }
                case "buy" -> {
                    expect(card != null && stock.cards.contains(card));
                    pay(progress, price(progress, shop, StoryShop.price(card)));
                    stock.cards.remove(card);
                    give(progress, card, 1);
                }
                case "pack" -> {
                    expect(shop.pack != null);
                    pay(progress, price(progress, shop, StoryShop.PACK_PRICE));
                    StoryShop.pack(_random, shop.pack).forEach(one -> give(progress, one, 1));
                }
                case "sell" -> {
                    expect(card != null && StoryShop.worth(card) > 0 && spare(progress, card) > 0);
                    if (progress.collection.merge(card, -1, Integer::sum) <= 0)
                        progress.collection.remove(card);
                    progress.credits += StoryShop.worth(card);
                }
                default -> expect(false);
            }
            Map<String, Object> view = save(player, progress);
            view.put("shop", shopView(progress, placeId, spotId, shop, stock));
            return view;
        }
    }

    private static void pay(StoryProgress progress, int credits) throws StoryException {
        if (progress.credits < credits)
            throw new StoryException("You need " + credits + " credits and have " + progress.credits + ".");
        progress.credits -= credits;
    }

    /** Copies that are in none of the player's decks. */
    private static int spare(StoryProgress progress, String card) {
        int used = 0;
        for (Map<String, Integer> deck : progress.decks)
            used = Math.max(used, deck.getOrDefault(card, 0));
        return progress.copies(card) - used;
    }

    private Map<String, Object> shopView(StoryProgress progress, String placeId, String spotId, StoryBook.Shop shop, StoryShop.Stock stock) {
        Map<String, Object> view = new LinkedHashMap<>();
        view.put("place", placeId);
        view.put("spot", spotId);
        view.put("keeper", shop.keeper);
        List<Map<String, Object>> buy = new ArrayList<>(), sell = new ArrayList<>();
        for (String card : stock.cards)
            buy.add(Map.of("card", card, "title", title(card), "copies", 1, "price", price(progress, shop, StoryShop.price(card))));
        progress.collection.forEach((card, copies) -> {
            int spare = spare(progress, card);
            if (spare > 0 && StoryShop.worth(card) > 0)
                sell.add(Map.of("card", card, "title", title(card), "copies", spare, "price", StoryShop.worth(card)));
        });
        view.put("buy", buy);
        view.put("sell", sell);
        if (shop.pack != null)
            view.put("pack", Map.of("set", shop.pack, "price", price(progress, shop, StoryShop.PACK_PRICE)));
        view.put("restock", StoryShop.RESTOCK - (progress.games - stock.since));
        return view;
    }

    // ---- past the guards

    public Map<String, Object> sneak(String player, String id, String move) throws StoryException {
        synchronized (lock(player)) {
            StoryProgress progress = load(player, id);
            expect("sneak".equals(progress.step));
            StoryProgress.Sneak sneak = progress.sneak;
            boolean watching = sneak.isWatching(sneak.guard);
            switch (move == null ? "" : move) {
                case "wait" -> {
                    expect(!sneak.spotted);
                    sneak.look(sneak.guard, !watching);
                }
                case "cross" -> {
                    expect(!sneak.spotted);
                    if (!watching)
                        sneak.guard++;
                    else if (sneak.dodgeUsed)
                        caught(progress);
                    else
                        sneak.spotted = true;
                }
                case "crate" -> {
                    expect(!sneak.spotted && !sneak.crateUsed);
                    sneak.crateUsed = true;
                    sneak.guard++;
                }
                case "dodge" -> {
                    expect(sneak.spotted && !sneak.dodgeUsed);
                    sneak.dodgeUsed = true;
                    sneak.spotted = false;
                    sneak.look(sneak.guard, false);
                }
                case "fight" -> {
                    expect(sneak.spotted);
                    caught(progress);
                }
                default -> expect(false);
            }
            if (progress.sneak != null && progress.sneak.guard >= progress.sneak.looks.length()) {
                progress.sneak = null;
                apply(progress, _book.sneak.done);
                go(progress, _book.sneak.next);
            }
            return save(player, progress);
        }
    }

    private void caught(StoryProgress progress) {
        progress.sneak = null;
        go(progress, _book.sneak.caught);
    }

    /** Copies the files in the prefect's office. */
    public Map<String, Object> copyFiles(String player, String id) throws StoryException {
        synchronized (lock(player)) {
            StoryProgress progress = load(player, id);
            expect("terminal".equals(progress.step));
            apply(progress, strings(_book.terminal.getJSONArray("do")));
            go(progress, _book.terminal.getString("next"));
            return save(player, progress);
        }
    }

    // ---- the briefing

    /** The two decks of a game: the player's own, with what the game needs on top, and an enemy's of the same size. */
    private record Ready(Map<String, Integer> light, Map<String, Integer> dark, List<StoryDecks.Loan> loans) {
    }

    private Ready ready(StoryProgress progress, String gameId, StoryScenario scenario) {
        StoryBook.Game game = _book.games.get(gameId);
        Map<String, Integer> light = new LinkedHashMap<>(progress.decks.get(progress.deck));
        List<StoryDecks.Loan> loans = StoryDecks.lend(light, StoryDecks.needed(scenario, StoryScenario.LIGHT, game.essential));
        Map<String, Integer> dark = StoryDecks.sized(StoryDecks.swapped(_book.decks.get(game.dark), game.swap),
                StoryDecks.needed(scenario, StoryScenario.DARK, null), StoryDecks.size(light));
        return new Ready(light, dark, loans);
    }

    private static int largestDeck(StoryProgress progress) {
        return Math.min(StoryDecks.LARGEST, StoryDecks.SIZE + progress.links);
    }

    /** The first deck: the cards of the species and the profession, and the ones everybody starts with. */
    private Map<String, Integer> firstDeck(StoryProgress progress) {
        Map<String, Integer> deck = pack(progress);
        StoryDecks.read(_book.startDeck).forEach((card, copies) -> deck.merge(card, copies, Integer::sum));
        return deck;
    }

    /** Keeps one of the player's decks: cards of the campaign's collection only. */
    public Map<String, Object> saveDeck(String player, String id, int slot, Map<String, Integer> cards) throws StoryException {
        synchronized (lock(player)) {
            StoryProgress progress = load(player, id);
            expect(progress.running == null && !progress.decks.isEmpty() && slot >= 0 && slot < StoryDecks.SLOTS && slot <= progress.decks.size() && cards != null);
            for (Map.Entry<String, Integer> card : cards.entrySet()) {
                if (card.getValue() == null || card.getValue() < 1 || card.getValue() > progress.copies(card.getKey()))
                    throw new StoryException("You don't have that many copies of " + title(card.getKey()) + ".");
            }
            int size = StoryDecks.size(cards), most = largestDeck(progress);
            if (size < StoryDecks.SIZE || size > most)
                throw new StoryException("Your deck needs " + (most == StoryDecks.SIZE ? "" + most : StoryDecks.SIZE + " to " + most) + " cards; this one has " + size + ".");
            Table table = _table;
            if (table != null)
                table.checkDeck(format(_book.games.get(_book.wandering.get(0)).format, size), StoryDecks.toDeck("Your deck", cards));
            clearNews(progress);
            if (slot == progress.decks.size())
                progress.decks.add(new LinkedHashMap<>(cards));
            else
                progress.decks.set(slot, new LinkedHashMap<>(cards));
            progress.deck = slot;
            return save(player, progress);
        }
    }

    public Map<String, Object> useDeck(String player, String id, int slot) throws StoryException {
        synchronized (lock(player)) {
            StoryProgress progress = load(player, id);
            expect(progress.running == null && slot >= 0 && slot < progress.decks.size());
            clearNews(progress);
            progress.deck = slot;
            return save(player, progress);
        }
    }

    /** A format at this deck size (see {@link com.gempukku.swccgo.game.DeckSize}). */
    private static String format(String code, int size) {
        return size == StoryDecks.LARGEST ? code : com.gempukku.swccgo.game.DeckSize.code(code, size);
    }

    /** Out of the briefing: into the game, or back to where the signal is lit. */
    public Map<String, Object> leaveBriefing(String player, String id, boolean start) throws StoryException {
        synchronized (lock(player)) {
            StoryProgress progress = load(player, id);
            expect(progress.step.startsWith("brief:"));
            if (start) {
                go(progress, "game:" + progress.step.substring("brief:".length()));
            } else {
                String back = _book.games.get(progress.step.substring("brief:".length())).back;
                if ("map".equals(back))
                    apply(progress, List.of("at:hidden_landing_site"));
                go(progress, back);
            }
            return save(player, progress);
        }
    }

    // ---- games

    private StoryScenario scenario(StoryProgress progress, String gameId, String site) {
        StoryBook.Game game = _book.games.get(gameId);
        String json = JSON.toJSONString(game.scenario);
        if (site != null)
            json = json.replace("$place", site);
        if (json.contains("$crew"))
            json = json.replace("$crew", crew(progress));
        StoryScenario scenario = JSON.parseObject(json, StoryScenario.class);
        scenario.id = gameId;
        if (game.banter)
            scenario.banter = JSON.parseArray(JSON.toJSONString(_book.banter), StoryScenario.Banter.class);
        // The lines go into the game's log as HTML
        String name = escape(progress.name);
        scenario.lines.values().forEach(lines -> lines.forEach(line -> fill(line, name)));
        scenario.banter.forEach(banter -> banter.lines.forEach(line -> fill(line, name)));
        return scenario;
    }

    /** Somebody of the player's own people who stands beside Biggs when an enemy comes. */
    private String crew(StoryProgress progress) {
        Table table = _table;
        List<String> deck = progress.decks.isEmpty() ? List.of() : new ArrayList<>(progress.decks.get(progress.deck).keySet());
        List<String> able = deck.stream().filter(card -> table != null && !"1_3".equals(card) && table.isCharacter(card)).toList();
        return able.isEmpty() ? "6_26" : able.get(_random.nextInt(able.size()));
    }

    private static void fill(StoryScenario.Line line, String name) {
        line.speaker = line.speaker.replace("{name}", name);
        line.text = line.text.replace("{name}", name);
    }

    static String escape(String text) {
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&#39;");
    }

    /** Opens the game the story has come to, or brings back the one that is under way. */
    public Map<String, Object> play(String player, String id) throws StoryException {
        synchronized (lock(player)) {
            StoryProgress progress = load(player, id);
            expect(progress.step.startsWith("game:") && progress.running != null);
            StoryProgress.Running running = progress.running;
            try {
                if (running.gameId != null && _table.resume(player, id, running.gameId))
                    return Map.of("gameId", running.gameId);
                StoryBook.Game game = _book.games.get(running.game);
                StoryScenario scenario = scenario(progress, running.game, running.site);
                Ready ready = ready(progress, running.game, scenario);
                running.gameId = _table.open(new GameToOpen(player, id, running.game, format(game.format, StoryDecks.size(ready.light)), game.title, game.opponent,
                        StoryDecks.toDeck(progress.name, ready.light), StoryDecks.toDeck(game.opponent, ready.dark), scenario, game.clever));
                save(player, progress);
                return Map.of("gameId", running.gameId);
            } catch (StoryException exp) {
                throw exp;
            } catch (Exception exp) {
                LOG.error("A story game of " + player + " can't be opened", exp);
                throw new StoryException(exp instanceof com.gempukku.swccgo.hall.HallException && exp.getMessage() != null ? exp.getMessage()
                        : "The game can't be opened right now. Please try again in a moment.");
            }
        }
    }

    /**
     * A game ended. Only the game the campaign waits for counts, and only once.
     * @param won the player won
     * @param state what happened in it
     */
    public void finished(String player, String id, String gameId, boolean won, StoryState state) {
        synchronized (lock(player)) {
            String json = _dao.load(player, id);
            StoryProgress progress = json == null ? null : StoryProgress.fromJson(json);
            if (progress == null || progress.running == null || !gameId.equals(progress.running.gameId))
                return;
            String name = progress.running.game;
            StoryBook.Game game = _book.games.get(name);
            String outcome = state != null && state.getOutcome() != null ? state.getOutcome() : won ? StoryState.WON : StoryState.LOST;
            if (StoryState.LOST.equals(outcome) && state != null && !state.isRescued() && game.results.containsKey("lostEarly"))
                outcome = "lostEarly";
            StoryBook.Result result = game.results.getOrDefault(outcome, game.results.get(StoryState.LOST));
            if (state != null && state.isRescued())
                progress.flags.add(progress.running.game + "_rescued");
            progress.running = null;
            progress.games++;
            clearNews(progress);
            if (StoryState.WON.equals(outcome)) {
                progress.credits += game.credits;
                if (game.credits > 0)
                    progress.news.add(game.credits + " credits");
            } else if (game.fee > 0) {
                int lost = Math.min(progress.credits, game.fee);
                progress.credits -= lost;
                progress.lost = lost;
            }
            apply(progress, result.effects);
            boolean first = StoryState.WON.equals(outcome) && progress.flags.add("won:" + name);
            if (first)
                apply(progress, result.first);
            go(progress, first || result.again == null ? result.next : result.again);
            save(player, progress);
        }
    }

    /** A game was cancelled: it did not happen, and can be started again. */
    public void cancelled(String player, String id, String gameId) {
        synchronized (lock(player)) {
            String json = _dao.load(player, id);
            StoryProgress progress = json == null ? null : StoryProgress.fromJson(json);
            if (progress != null && progress.running != null && gameId.equals(progress.running.gameId)) {
                progress.running.gameId = null;
                save(player, progress);
            }
        }
    }

    private static List<String> strings(com.alibaba.fastjson.JSONArray array) {
        return array.stream().map(String::valueOf).toList();
    }

    // ---- what the page sees

    private StoryBook.Objective objective(StoryProgress progress) {
        return _book.objectives.stream().filter(o -> o.applies(progress)).findFirst().orElseGet(() -> {
            StoryBook.Objective first = new StoryBook.Objective();
            first.text = "Landing on Tatooine.";
            return first;
        });
    }

    private List<Map<String, Object>> options(StoryProgress progress, List<StoryBook.Option> options) {
        List<Map<String, Object>> result = new ArrayList<>();
        for (StoryBook.Option option : options) {
            if (!option.applies(progress))
                continue;
            Map<String, Object> one = new LinkedHashMap<>();
            one.put("id", option.id);
            one.put("label", option.label);
            if (option.hint != null)
                one.put("hint", option.hint);
            if (option.story)
                one.put("story", true);
            if (option.cost > 0)
                one.put("cost", option.cost);
            result.add(one);
        }
        return result;
    }

    private Map<String, Object> placeView(StoryProgress progress, String placeId, StoryBook.Place place) {
        Map<String, Object> one = new LinkedHashMap<>();
        one.put("name", place.name);
        one.put("bg", place.bg);
        one.put("text", place.text);
        one.put("town", place.town);
        if (place.shop != null)
            one.put("shop", true);
        one.put("x", place.x);
        one.put("y", place.y);
        List<Map<String, Object>> actions = options(progress, place.actions);
        if (place.delivery && progress.has("answered") && !placeId.equals(progress.deliveryFrom)) {
            Map<String, Object> delivery = new LinkedHashMap<>();
            delivery.put("id", "delivery");
            delivery.put("label", progress.deliveryFrom == null ? "Pick up a package" : "Hand over the package");
            delivery.put("hint", progress.deliveryFrom == null ? "Take it to another town or farm for a card and " + DELIVERY + " credits" : "Reward: a card and " + DELIVERY + " credits");
            actions.add(delivery);
        }
        one.put("actions", actions);
        if (!place.spots.isEmpty()) {
            Map<String, Object> spots = new LinkedHashMap<>();
            place.spots.forEach((id, spot) -> spots.put(id, placeView(progress, id, spot)));
            one.put("spots", spots);
        }
        return one;
    }

    private Map<String, Object> view(StoryProgress progress) {
        Map<String, Object> view = new LinkedHashMap<>();
        view.put("id", progress.id);
        view.put("name", progress.name);
        view.put("species", progress.species);
        StoryBook.Background people = StoryBook.find(_book.species, progress.species), trade = StoryBook.find(_book.professions, progress.profession);
        view.put("who", (people == null ? "" : people.name) + (trade == null ? "" : " " + trade.name.toLowerCase(java.util.Locale.ROOT)));
        view.put("rank", _book.ranks.get(progress.rank));
        view.put("step", progress.step);
        view.put("news", progress.news);
        view.put("newCards", cards(progress.newCards));
        view.put("newAchievements", achievementNames(progress.newAchievements));
        view.put("achievements", achievementNames(progress.achievements));
        view.put("objective", objective(progress));
        view.put("canGoBack", progress.checkpoint != null);
        view.put("galacticState", galacticState(progress));
        view.put("collection", cards(progress.collection));
        view.put("credits", progress.credits);
        view.put("lost", progress.lost);
        view.put("links", progress.links);
        view.put("decks", progress.decks);
        view.put("deck", progress.deck);
        view.put("smallest", StoryDecks.SIZE);
        view.put("largest", largestDeck(progress));
        view.put("slots", StoryDecks.SLOTS);
        String step = progress.step, what = step.substring(step.indexOf(':') + 1);
        if (step.startsWith("scene:")) {
            List<JSONObject> beats = new ArrayList<>();
            for (JSONObject beat : _book.scenes.get(what).beats)
                if ((beat.getJSONArray("if") == null || progress.flags.containsAll(strings(beat.getJSONArray("if"))))
                        && (beat.getJSONArray("unless") == null || strings(beat.getJSONArray("unless")).stream().noneMatch(progress::has)))
                    beats.add(beat);
            Map<String, Object> scene = new LinkedHashMap<>();
            scene.put("id", what);
            scene.put("crawl", _book.scenes.get(what).crawl);
            scene.put("beats", beats);
            scene.put("beat", Math.min(progress.beat, beats.size() - 1));
            view.put("scene", scene);
        } else if (step.startsWith("choose:")) {
            StoryBook.Choice choice = _book.choices.get(what);
            Map<String, Object> one = new LinkedHashMap<>();
            one.put("id", what);
            one.put("bg", choice.bg);
            one.put("portrait", choice.portrait);
            one.put("text", choice.text);
            one.put("options", options(progress, choice.options));
            view.put("choice", one);
        } else if (step.startsWith("game:")) {
            view.put("game", gameView(what));
        } else if (step.startsWith("brief:")) {
            view.put("briefing", briefing(progress, what));
        } else if (step.equals("sneak")) {
            Map<String, Object> sneak = new LinkedHashMap<>();
            sneak.put("bg", _book.sneak.bg);
            sneak.put("guards", _book.sneak.guards);
            sneak.put("now", progress.sneak);
            view.put("sneak", sneak);
        } else if (step.equals("terminal")) {
            view.put("terminal", _book.terminal);
        } else if (step.equals("galaxy")) {
            Map<String, Object> planets = new LinkedHashMap<>();
            _book.galaxy.forEach((name, planet) -> planets.put(name, placeView(progress, name, planet)));
            view.put("galaxy", planets);
        } else if (step.equals("map")) {
            Map<String, Object> map = new LinkedHashMap<>();
            map.put("at", progress.at);
            map.put("x", progress.x);
            map.put("y", progress.y);
            map.put("safe", progress.safe);
            Map<String, Object> places = new LinkedHashMap<>();
            _book.places.forEach((id, place) -> {
                if (!isHidden(id) || progress.revealed.contains(id))
                    places.put(id, placeView(progress, id, place));
            });
            map.put("places", places);
            map.put("carrying", progress.deliveryFrom == null ? null : _book.places.get(progress.deliveryFrom).name);
            map.put("mode", _book.vehicles.entrySet().stream().filter(v -> progress.copies(v.getKey()) > 0).map(Map.Entry::getValue).findFirst().orElse("foot"));
            if (progress.running != null) {
                StoryBook.Game enemy = _book.games.get(progress.running.game);
                Map<String, Object> met = new LinkedHashMap<>();
                met.put("site", title(progress.running.site));
                met.put("name", enemy.opponent);
                met.put("greeting", enemy.greeting);
                met.put("portrait", enemy.portrait);
                met.put("credits", enemy.credits);
                met.put("fee", Math.min(enemy.fee, progress.credits));
                map.put("patrol", met);
            }
            view.put("map", map);
        }
        return view;
    }

    private Map<String, Object> gameView(String gameId) {
        StoryBook.Game game = _book.games.get(gameId);
        Map<String, Object> one = new LinkedHashMap<>();
        one.put("id", gameId);
        one.put("title", game.title);
        one.put("opponent", game.opponent);
        one.put("goal", game.goal);
        return one;
    }

    private Map<String, Object> briefing(StoryProgress progress, String gameId) {
        Ready ready = ready(progress, gameId, scenario(progress, gameId, null));
        Map<String, Object> one = gameView(gameId);
        StoryScenario scenario = _book.games.get(gameId).scenario;
        List<Map<String, Object>> enemies = new ArrayList<>();
        for (int i = 0; i < scenario.sites.size(); i++) {
            List<String> there = new ArrayList<>();
            for (StoryScenario.Placement placement : scenario.start) {
                if (placement.site == i && StoryScenario.DARK.equals(placement.side)) {
                    List<String> with = placement.with.stream().map(this::title).toList();
                    there.add(title(placement.card) + (with.isEmpty() ? "" : " with " + String.join(", ", with)));
                }
            }
            if (!there.isEmpty())
                enemies.add(Map.of("site", title(scenario.sites.get(i).card), "cards", there));
        }
        one.put("enemies", enemies);
        String intel = _book.games.get(gameId).intel;
        one.put("intel", intel != null ? intel : _book.flags.get(progress.has("office_fight") ? "office_fight" : "office_run")
                + ". The patrol schedule you copied shows where they stand:");
        one.put("cards", StoryDecks.size(ready.light));
        one.put("loans", ready.loans.stream().map(loan -> Map.of("card", loan.card(), "title", title(loan.card()), "copies", loan.copies())).toList());
        return one;
    }

    private List<String> galacticState(StoryProgress progress) {
        List<String> lines = new ArrayList<>();
        for (String flag : progress.flags)
            if (_book.flags.containsKey(flag))
                lines.add(_book.flags.get(flag));
        if (progress.deliveries > 0)
            lines.add("Packages delivered: " + progress.deliveries);
        return lines;
    }
}
