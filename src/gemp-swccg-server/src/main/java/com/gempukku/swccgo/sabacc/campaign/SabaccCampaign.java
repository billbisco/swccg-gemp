package com.gempukku.swccgo.sabacc.campaign;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.gempukku.swccgo.credits.CampaignRewards;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.sabacc.SabaccHandResult;
import com.gempukku.swccgo.logic.sabacc.SabaccTableListener;
import com.gempukku.swccgo.sabacc.SabaccDealers;
import com.gempukku.swccgo.sabacc.SabaccTableHost;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Predicate;

/**
 * The Sabacc campaign (ticket 1802): stranded on Tatooine by Lando, you play your way across the galaxy to
 * Cloud City for your revenge.
 *
 * <ul>
 *   <li><b>The purse</b> is the campaign's own money, separate from account credits. It starts with Lando's pity
 *   money; when it falls under the pity line after a table, a small grant arrives (once per drop) so nobody is stuck.</li>
 *   <li><b>Banks.</b> Every opponent sits with a bank. Each hand moves money between the purse and that bank: a win
 *   comes out of the bank (never more than is left), a loss goes back into it (never above its full size). An
 *   opponent is beaten when their bank is broken; the bank carries over between sittings. A beaten opponent can be
 *   played again for money with a full bank, which changes nothing in the story.</li>
 *   <li><b>Chapters</b> open one after another: the boss sits down once the chapter's other opponents named in
 *   {@code requires} are beaten and the purse covers the boss's stake; breaking the boss's bank plays the chapter's
 *   outro and opens the next chapter (or the epilogue).</li>
 *   <li><b>Lando</b>, the final boss, is Light or Dark at random, chosen once per playthrough.</li>
 * </ul>
 * Every change is saved at once, so a player can stop and come back.
 */
public class SabaccCampaign {
    /** Opens the table for a campaign sitting (the Hall does it; tests open their own). */
    public interface TableOpener {
        /**
         * @param player       the punter
         * @param dealer       the opponent
         * @param playersDeck  the dealer whose house deck the punter plays
         * @param minBet       the smallest bet
         * @param maxBet       the largest bet (0 for the table's usual limit)
         * @param money        the purse and bank, the table's listener
         * @param info         extra facts for the table page
         * @return the game id
         */
        String open(String player, SabaccDealers.Dealer dealer, SabaccDealers.Dealer playersDeck, int minBet, int maxBet,
                    Sitting money, Map<String, Object> info) throws Exception;
    }

    /** Opens a scripted prologue table (the Hall does it; tests open their own). */
    public interface PrologueOpener {
        /**
         * @param player     the punter
         * @param dealer     the dealer
         * @param house      the dealer whose house deck the punter plays (the script's cards are added to it)
         * @param table      the script: decks, the dealer's moves, the coach and the table's money
         * @return the game id
         */
        String open(String player, SabaccDealers.Dealer dealer, SabaccDealers.Dealer house, PrologueTable table) throws Exception;
    }

    /** Takes a table's game off the server when the campaign lets go of it while it is still running. */
    public interface TableCloser {
        void close(String gameId);
    }

    /** A request the campaign refuses, with a reason for the player. */
    public static class CampaignException extends Exception {
        public CampaignException(String message) {
            super(message);
        }
    }

    private static final org.apache.logging.log4j.Logger LOG = org.apache.logging.log4j.LogManager.getLogger(SabaccCampaign.class);

    private final SabaccCampaignDAO _dao;
    private final CampaignBook _book;
    private final SabaccDealers _dealers;
    private final Random _random;
    private final java.util.function.LongSupplier _clock;
    private volatile TableOpener _opener;
    /** Whether a game is still running (a sitting whose game is gone is forgotten). */
    private volatile Predicate<String> _gameRunning = gameId -> true;
    private final Map<String, Sitting> _sittings = new ConcurrentHashMap<>();
    private final Map<String, PrologueTable> _prologueTables = new ConcurrentHashMap<>();
    private volatile PrologueBook _prologue = PrologueBook.parse("{}");
    private volatile PrologueOpener _prologueOpener;
    private volatile TableCloser _tableCloser = gameId -> { };
    /** Lando's last stand in the finale: scripted tables, one per Lando (resources/sabacc/last-stand.json, #1828). */
    private volatile PrologueBook _lastStand = PrologueBook.load("/sabacc/last-stand.json");
    /** Told of campaign moments the achievements hook into: "prologueCompleted" (played through, never on a skip). */
    private volatile java.util.function.BiConsumer<String, String> _events = (player, event) -> { };

    public SabaccCampaign(SabaccCampaignDAO dao) {
        this(dao, CampaignBook.get(), SabaccDealers.get(), new Random(), System::currentTimeMillis);
        _prologue = PrologueBook.get();
    }

    public SabaccCampaign(SabaccCampaignDAO dao, CampaignBook book, SabaccDealers dealers, Random random,
                          java.util.function.LongSupplier clock) {
        _dao = dao;
        _book = book;
        _dealers = dealers;
        _random = random;
        _clock = clock;
    }

    public void setTableOpener(TableOpener opener) {
        _opener = opener;
    }

    /** Who hears of campaign moments (player, event): "prologueCompleted" when the prologue is played to its end. */
    public void setEventListener(java.util.function.BiConsumer<String, String> events) {
        _events = events != null ? events : (player, event) -> { };
    }

    private volatile CampaignRewards _rewards;

    /** Who pays for a finished chapter (#2001); null pays nothing. */
    public void setRewards(CampaignRewards rewards) {
        _rewards = rewards;
    }

    /** Notes what was finished for the page, with what was paid. A visitor is told about credits elsewhere. */
    private void finished(String player, CampaignState state, java.util.function.Function<CampaignRewards, CampaignRewards.News> pay) {
        CampaignRewards rewards = _rewards;
        if (rewards == null || com.gempukku.swccgo.guest.GuestIdentity.isGuestId(player))
            return;
        try {
            CampaignRewards.News news = pay.apply(rewards);
            // The prologue can be played again and again: only the first time is news
            if (news.credits > 0 || news.chapter > 0 || "campaign".equals(news.what))
                state.rewards.add(news);
        } catch (RuntimeException exp) {
            // It is paid with the next look at the campaign: payWhatIsDue
            LOG.error("The campaign of " + player + " was not paid", exp);
        }
    }

    /**
     * Pays what is finished but was never paid: a campaign from before there were credits for it, one that came along from
     * a visitor, or a payment that failed. True when the state changed.
     */
    private boolean payWhatIsDue(String player, CampaignState state) {
        CampaignRewards rewards = _rewards;
        if (rewards == null || !state.started)
            return false;
        try {
            List<CampaignBook.Chapter> chapters = _book.chapters();
            List<Integer> done = new ArrayList<>();
            for (int i = 0; i < chapters.size(); i++)
                if (state.doneChapters.contains(chapters.get(i).id()))
                    done.add(i);
            return state.rewards.addAll(rewards.payWhatIsDue(player, done, chapters.size()));
        } catch (RuntimeException exp) {
            LOG.error("The campaign of " + player + " was not paid", exp);
            return false;
        }
    }

    /** The player has seen what the campaign paid. */
    public synchronized Map<String, Object> rewardsSeen(String player) {
        CampaignState state = load(player);
        state.rewards.clear();
        save(player, state);
        return toJson(player, state);
    }

    public void setTableCloser(TableCloser closer) {
        _tableCloser = closer != null ? closer : gameId -> { };
    }

    public void setPrologueOpener(PrologueOpener opener) {
        _prologueOpener = opener;
    }

    /** The prologue to play: resources/sabacc/prologue.json for the server, none unless a test sets one. */
    public void setPrologue(PrologueBook prologue) {
        _prologue = prologue;
    }

    /** Last stands that have just ended: the page still asks for their closing scene (the newest hundred). */
    private final Map<String, PrologueTable> _closedStands = java.util.Collections.synchronizedMap(new LinkedHashMap<String, PrologueTable>() {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, PrologueTable> eldest) {
            return size() > 100;
        }
    });

    /** The finale's last-stand tables (tests set their own). */
    public void setLastStand(PrologueBook lastStand) {
        _lastStand = lastStand;
    }

    public PrologueBook getPrologue() {
        return _prologue;
    }

    public void setGameRunning(Predicate<String> gameRunning) {
        _gameRunning = gameRunning;
    }

    public CampaignBook getBook() {
        return _book;
    }

    // ---- state ----

    private CampaignState load(String player) {
        CampaignState state = CampaignState.fromJson(_dao.load(player));
        if (state.activeGameId != null && ((!_sittings.containsKey(state.activeGameId) && !_prologueTables.containsKey(state.activeGameId))
                || !_gameRunning.test(state.activeGameId))) {
            _sittings.remove(state.activeGameId);
            _prologueTables.remove(state.activeGameId);
            state.activeGameId = null;
            state.activeOpponent = null;
        }
        if (state.prologueGameId != null && (!_prologueTables.containsKey(state.prologueGameId) || !_gameRunning.test(state.prologueGameId))) {
            _prologueTables.remove(state.prologueGameId);
            state.prologueGameId = null;
        }
        return state;
    }

    private void save(String player, CampaignState state) {
        state.updatedAt = _clock.getAsLong();
        _dao.save(player, state.toJson());
    }

    /** The dealer an opponent entry plays as: Lando's entries become this playthrough's Lando. */
    SabaccDealers.Dealer dealerFor(CampaignBook.Opponent opponent, CampaignState state) {
        String id = opponent.dealerId();
        if (state.landoDealer != null && (_book.landoDealers().contains(id) || "lando".equals(id)))
            id = state.landoDealer;
        return _dealers.byId(id);
    }

    private int bankLeft(CampaignState state, CampaignBook.Chapter chapter, CampaignBook.Opponent opponent) {
        Integer left = state.bankLeft.get(CampaignState.key(chapter.id(), opponent.dealerId()));
        return left != null ? left : opponent.bank();
    }

    private boolean requirementsMet(CampaignState state, CampaignBook.Chapter chapter, CampaignBook.Opponent opponent) {
        String key = CampaignState.key(chapter.id(), opponent.dealerId());
        if (state.beaten.contains(key))
            return true;
        if (opponent.requiresAny() > 0) {
            int beaten = 0;
            for (CampaignBook.Opponent other : chapter.opponents()) {
                if (!other.isBoss() && state.beaten.contains(CampaignState.key(chapter.id(), other.dealerId())))
                    beaten++;
            }
            return beaten >= opponent.requiresAny();
        }
        for (String needed : opponent.requiresBeaten())
            if (!state.beaten.contains(CampaignState.key(chapter.id(), needed)))
                return false;
        return true;
    }

    /**
     * The smallest stake that seats the player anywhere in the current chapter: its cheapest opponent's smallest bet.
     * Below it the player could sit nowhere new, so that is where the pity line is (never under the book's own line).
     */
    private int pityLine(CampaignState state) {
        int line = _book.pityBelow();
        CampaignBook.Chapter chapter = state.chapter != null ? _book.chapter(state.chapter) : null;
        if (chapter != null && !state.finished) {
            int cheapest = Integer.MAX_VALUE;
            for (CampaignBook.Opponent o : chapter.opponents())
                cheapest = Math.min(cheapest, o.minBet());
            if (cheapest != Integer.MAX_VALUE)
                line = Math.max(line, cheapest);
        }
        return line;
    }

    /**
     * Gives the pity grant if the purse can't cover the current chapter's cheapest table and no table is open; true
     * when the state changed. The grant is the book's, or enough for pity.bets of the chapter's smallest bets if that's
     * more, so a broke player is never stuck in a later chapter where the smallest bet is bigger than the grant.
     */
    private boolean pity(CampaignState state) {
        if (!state.started || state.activeGameId != null)
            return false;
        int line = pityLine(state);
        if (state.purse >= line) {
            // Back over the line: the next drop brings a grant again (true: the state changed, save it)
            boolean changed = state.pityGiven;
            state.pityGiven = false;
            return changed;
        }
        // No "once per drop" flag is needed: a grant always lifts the purse over the line, so a second grant takes a
        // real drop (a flag that only reset when the journey page was viewed missed drops at back-to-back tables)
        state.purse = Math.max(state.purse + _book.pityGrant(), _book.pityBets() * line);
        state.pityGiven = true;
        state.brokeEver = true;
        if (!_book.pityPages().isEmpty())
            state.pending.add(_book.pityPages().get(state.pityCount % _book.pityPages().size()).id());
        state.pityCount++;
        return true;
    }

    // ---- requests ----

    /** The campaign as the journey page shows it. */
    public synchronized Map<String, Object> view(String player) {
        CampaignState state = load(player);
        boolean changed = pity(state);
        if (payWhatIsDue(player, state) || changed)
            save(player, state);
        return toJson(player, state);
    }

    /** Starts the campaign (or, with {@code restart}, starts it over): the prologue and the first chapter's intro. */
    public synchronized Map<String, Object> start(String player, boolean restart) throws CampaignException {
        CampaignState state = load(player);
        if (state.started && !restart)
            return toJson(player, state);
        if (state.activeGameId != null)
            throw new CampaignException("Leave your sabacc table first.");
        CampaignState fresh = new CampaignState();
        fresh.started = true;
        fresh.purse = _book.startPurse();
        fresh.startedAt = _clock.getAsLong();
        fresh.rewards = state.rewards;
        if (!_book.landoDealers().isEmpty())
            fresh.landoDealer = _book.landoDealers().get(_random.nextInt(_book.landoDealers().size()));
        if (state.prologueGameId != null)
            throw new CampaignException("Leave your sabacc table first.");
        if (_prologue.exists()) {
            // The playable prologue tells the start of the story (Bill, 25 Dec 2026), so the old prologue pages aren't shown
            fresh.prologueDone = false;
            fresh.prologueStep = 0;
        } else {
            fresh.prologueDone = true;
            for (CampaignBook.Page page : _book.prologue())
                fresh.pending.add(page.id());
        }
        if (!_book.chapters().isEmpty())
            openChapter(fresh, _book.chapters().get(0));
        save(player, fresh);
        return toJson(player, fresh);
    }

    private void openChapter(CampaignState state, CampaignBook.Chapter chapter) {
        state.openChapters.add(chapter.id());
        state.chapter = chapter.id();
        queue(state, chapter.intro());
    }

    private static void queue(CampaignState state, List<CampaignBook.Page> pages) {
        for (CampaignBook.Page page : pages)
            if (!state.pending.contains(page.id()))
                state.pending.add(page.id());
    }

    /** The player has read a story page. */
    public synchronized Map<String, Object> seen(String player, String pageId) {
        CampaignState state = load(player);
        if (pageId != null && state.pending.remove(pageId))
            state.seen.add(pageId);
        save(player, state);
        return toJson(player, state);
    }

    /** Sits the player down with an opponent of an open chapter; answers the game id. */
    public String sit(String player, String dealerId) throws CampaignException {
        PrologueBook.Item stand;
        Sitting sitting;
        SabaccDealers.Dealer dealer;
        SabaccDealers.Dealer playersDeck;
        CampaignBook.Opponent opponent;
        CampaignBook.Chapter chapter;
        synchronized (this) {
            CampaignState state = load(player);
            if (!state.started)
                throw new CampaignException("Start the campaign first.");
            if (state.activeGameId != null || state.prologueGameId != null)
                throw new CampaignException("You're already at a sabacc table.");
            if (state.inPrologue())
                throw new CampaignException("Play or skip the prologue first.");
            chapter = null;
            opponent = null;
            String wanted = dealerId == null ? "" : dealerId.trim().toLowerCase();
            for (CampaignBook.Chapter c : _book.chapters()) {
                if (!state.openChapters.contains(c.id()))
                    continue;
                for (CampaignBook.Opponent o : c.opponents()) {
                    SabaccDealers.Dealer d = dealerFor(o, state);
                    if (o.dealerId().equals(wanted) || (d != null && d.getId().equals(wanted))) {
                        chapter = c;
                        opponent = o;
                    }
                }
            }
            if (opponent == null)
                throw new CampaignException("That opponent isn't at any table you can reach yet.");
            if (!requirementsMet(state, chapter, opponent))
                throw new CampaignException("Beat the others in " + chapter.location() + " first.");
            dealer = dealerFor(opponent, state);
            if (dealer == null)
                throw new CampaignException("That dealer has no deck yet.");
            String key = CampaignState.key(chapter.id(), opponent.dealerId());
            boolean rematch = state.beaten.contains(key);
            int need = rematch ? opponent.minBet() : Math.max(opponent.minBet(), opponent.requiresPurse());
            if (state.purse < need)
                throw new CampaignException("You need " + need + " credits in your purse to sit with " + dealer.getName() + ".");
            if (rematch)
                state.bankLeft.put(key, opponent.bank());
            save(player, state);
            playersDeck = opposite(dealer);
            sitting = new Sitting(player, chapter, opponent, dealer);
            // Lando's last stand: his bank is under a quarter, so this sitting is the scripted final hand (#1828)
            stand = lastStandItem(state, chapter, opponent, dealer);
        }
        if (stand != null)
            return openLastStand(player, chapter, opponent, dealer, stand);
        TableOpener opener = _opener;
        if (opener == null)
            throw new CampaignException("Sabacc tables can't be opened right now.");
        String gameId;
        try {
            gameId = opener.open(player, dealer, playersDeck, opponent.minBet(), opponent.maxBet(), sitting, tableInfo(sitting));
        } catch (CampaignException e) {
            throw e;
        } catch (Exception e) {
            throw new CampaignException(e.getMessage() != null ? e.getMessage() : "The table could not be opened.");
        }
        synchronized (this) {
            CampaignState state = load(player);
            sitting._gameId = gameId;
            _sittings.put(gameId, sitting);
            state.activeGameId = gameId;
            state.activeOpponent = CampaignState.key(chapter.id(), opponent.dealerId());
            if (state.beaten.contains(state.activeOpponent))
                state.bankLeft.put(state.activeOpponent, opponent.bank());
            save(player, state);
        }
        return gameId;
    }

    // ---- Lando's last stand (ticket 1828) ----

    /**
     * The last-stand table for this sitting, or null: only the last chapter's boss (Lando), not yet beaten, with his bank
     * under a quarter, when last-stand.json has a table for this Lando and prologue tables can be opened.
     */
    private PrologueBook.Item lastStandItem(CampaignState state, CampaignBook.Chapter chapter, CampaignBook.Opponent opponent,
                                            SabaccDealers.Dealer dealer) {
        List<CampaignBook.Chapter> chapters = _book.chapters();
        if (!opponent.isBoss() || chapters.isEmpty() || chapters.get(chapters.size() - 1) != chapter || _prologueOpener == null)
            return null;
        if (state.beaten.contains(CampaignState.key(chapter.id(), opponent.dealerId())))
            return null;
        if (bankLeft(state, chapter, opponent) * 4 > opponent.bank())
            return null;
        PrologueBook.Item item = _lastStand.item("last-stand-" + dealer.getId());
        if (item == null || !item.isTable())
            return null;
        // The purse on the table is the player's: the script's all-in bets it all
        com.alibaba.fastjson.JSONObject raw = com.alibaba.fastjson.JSON.parseObject(item.raw().toJSONString());
        raw.put("purse", state.purse);
        com.alibaba.fastjson.JSONObject book = new com.alibaba.fastjson.JSONObject();
        book.put("sequence", List.of(raw));
        return PrologueBook.parse(book.toJSONString()).item(0);
    }

    private String openLastStand(String player, CampaignBook.Chapter chapter, CampaignBook.Opponent opponent,
                                 SabaccDealers.Dealer dealer, PrologueBook.Item item) throws CampaignException {
        LastStandTable table = new LastStandTable(item, dealer, player, done -> lastStandClosed((LastStandTable) done, chapter, opponent, dealer));
        SabaccDealers.Dealer house = item.table().playerDeckId() != null ? _dealers.byId(item.table().playerDeckId()) : null;
        if (house == null)
            house = opposite(dealer);
        PrologueOpener opener = _prologueOpener;
        if (opener == null)
            throw new CampaignException("Sabacc tables can't be opened right now.");
        String gameId;
        try {
            gameId = opener.open(player, dealer, house, table);
        } catch (Exception e) {
            throw new CampaignException(e.getMessage() != null ? e.getMessage() : "The table could not be opened.");
        }
        synchronized (this) {
            CampaignState state = load(player);
            table.setGameId(gameId);
            _prologueTables.put(gameId, table);
            state.activeGameId = gameId;
            state.activeOpponent = CampaignState.key(chapter.id(), opponent.dealerId());
            save(player, state);
        }
        return gameId;
    }

    /** The last stand is over: calling the cheat breaks Lando's bank (the outro, the epilogue and the achievements). */
    private synchronized void lastStandClosed(LastStandTable table, CampaignBook.Chapter chapter, CampaignBook.Opponent opponent,
                                              SabaccDealers.Dealer dealer) {
        String player = table.getPunter();
        _prologueTables.remove(table.getGameId());
        if (table.getGameId() != null)
            _closedStands.put(table.getGameId(), table);
        CampaignState state = CampaignState.fromJson(_dao.load(player));
        if (table.getGameId() != null && table.getGameId().equals(state.activeGameId)) {
            state.activeGameId = null;
            state.activeOpponent = null;
        }
        save(player, state);
        if (!table.punterWon()) {
            CampaignState lost = load(player);
            lost.badEnding = true;
            // Lando got away with it: the bad ending plays, and his last stand can be tried again
            queue(lost, _book.badEnding());
            save(player, lost);
            Sitting sitting = new Sitting(player, chapter, opponent, dealer);
            sitting.setEarner(table.getEarner());
            sitting.earn(com.gempukku.swccgo.achievements.SabaccCampaignAwards.OLD_BUDDY);
            return;
        }
        Sitting sitting = new Sitting(player, chapter, opponent, dealer);
        sitting._isLastStand = true;
        sitting.setEarner(table.getEarner());
        // The purse gets what the table showed: the all-in hand won (the player's money back), and at least the bank
        // he had left (ticket 1802 playthrough: it paid only his last credit while the table showed the win)
        CampaignState now = load(player);
        int won = Math.max(table.balance(player) - now.purse, bankLeft(now, chapter, opponent));
        sitting.settle(1, 0, null, won);
    }

    /** The punter plays the house deck of the same variant from the other side of the Force (a Hall dealer's). */
    private SabaccDealers.Dealer opposite(SabaccDealers.Dealer dealer) {
        SabaccDealers.Dealer sameSide = null;
        for (SabaccDealers.Dealer other : _dealers.all()) {
            if (other == dealer || other.getVariant() != dealer.getVariant())
                continue;
            if (!other.getSide().equals(dealer.getSide()))
                return other;
            if (sameSide == null)
                sameSide = other;
        }
        return sameSide != null ? sameSide : dealer;
    }

    private Map<String, Object> tableInfo(Sitting sitting) {
        Map<String, Object> info = new LinkedHashMap<>();
        info.put("campaign", true);
        info.put("chapterId", sitting._chapter.id());
        info.put("chapterTitle", sitting._chapter.title());
        info.put("role", sitting._opponent.role());
        // The odds at this campaign table (campaign.json): a Lando's own odds in the finale, else the opponent's
        double pays = _book.landoPays(sitting._dealer.getId());
        if (pays <= 0)
            pays = sitting._opponent.pays();
        if (pays > 0)
            info.put("housePays", pays);
        // Back at Cloud City every table stands in the same dark casino as the chapter's scenes, whatever side deals
        List<CampaignBook.Chapter> chapters = _book.chapters();
        if (chapters.get(chapters.size() - 1) == sitting._chapter && sitting._chapter.art() != null)
            info.put("background", CampaignBook.webPath(sitting._chapter.art()));
        return info;
    }

    /** The campaign facts the table page shows for a campaign table, or null for any other table. */
    public synchronized Map<String, Object> tableView(String gameId) {
        Sitting sitting = gameId != null ? _sittings.get(gameId) : null;
        if (sitting == null)
            return null;
        CampaignState state = load(sitting._player);
        Map<String, Object> campaign = new LinkedHashMap<>();
        campaign.put("chapterId", sitting._chapter.id());
        campaign.put("chapterTitle", sitting._chapter.title());
        campaign.put("location", sitting._chapter.location());
        campaign.put("role", sitting._opponent.role());
        campaign.put("name", sitting._dealer.getName());
        campaign.put("bank", sitting._opponent.bank());
        campaign.put("bankLeft", bankLeft(state, sitting._chapter, sitting._opponent));
        // What the dealer says to a bet over the credits they have left (the page picks one)
        campaign.put("overBank", com.gempukku.swccgo.sabacc.SabaccTableHost.linesOf(sitting._dealer.getId(), "overBank"));
        campaign.put("purse", state.purse);
        campaign.put("beaten", sitting._brokeBank);
        campaign.put("currency", "credits");
        return campaign;
    }

    // ---- the playable prologue (prologue.json; Bill, 25 Dec 2026) ----

    /** The player has watched a scene of the prologue: on to the next item (or the campaign, after the last). */
    public synchronized Map<String, Object> prologueNext(String player, int step) {
        CampaignState state = load(player);
        if (state.inPrologue() && state.prologueGameId == null && step == state.prologueStep) {
            PrologueBook.Item item = _prologue.item(state.prologueStep);
            boolean completed = (item == null || !item.isTable()) && advancePrologue(state);
            save(player, state);
            if (completed)
                _events.accept(player, "prologueCompleted");
        }
        return toJson(player, state);
    }

    /** On to the next item; true if that was the last (the prologue played to its end). */
    private boolean advancePrologue(CampaignState state) {
        state.prologueStep++;
        if (_prologue.item(state.prologueStep) == null) {
            state.prologueDone = true;
            state.prologueStep = 0;
            state.prologueCompleted = true;
            return true;
        }
        return false;
    }

    /** Skips the rest of the prologue, straight to the campaign map (Bill: "they can just skip it"). */
    public synchronized Map<String, Object> prologueSkip(String player) {
        CampaignState state = load(player);
        if (state.started) {
            state.prologueDone = true;
            state.prologueStep = 0;
            // A prologue table left open is let go: the campaign's own tables open at once
            String left = state.prologueGameId;
            if (left != null)
                _prologueTables.remove(left);
            state.prologueGameId = null;
            save(player, state);
            // The table the player walked away from is over: nothing of it stays on the server or in the Hall
            if (left != null)
                _tableCloser.close(left);
        }
        return toJson(player, state);
    }

    /**
     * The player clicked Return to Hall in the middle of a
     * match: the match is over. The table's game is taken off the server, and the campaign lets go of it, so the player
     * can sit down again, with that opponent too. Hands already settled stay settled: the purse and the opponent's bank
     * keep what those hands made them, and a hand still being played counts for nothing. Nothing is awarded.
     * The browser Back button, a refresh or a closed tab does not come here: the match goes on, and the campaign offers it again.
     */
    public Map<String, Object> leave(String player) {
        List<String> left = new ArrayList<>();
        synchronized (this) {
            CampaignState state = load(player);
            for (String gameId : new String[]{state.activeGameId, state.prologueGameId})
                if (gameId != null && !left.contains(gameId))
                    left.add(gameId);
            for (String gameId : left) {
                _sittings.remove(gameId);
                _prologueTables.remove(gameId);
            }
            state.activeGameId = null;
            state.activeOpponent = null;
            state.prologueGameId = null;
            pity(state);
            save(player, state);
        }
        for (String gameId : left)
            _tableCloser.close(gameId);
        synchronized (this) {
            return toJson(player, load(player));
        }
    }

    /**
     * A visitor made an account: their campaign is the account's from now on, unless it has one. A table they still sat
     * at closes as if they had left it, because its seat is the visitor's.
     */
    public void adopt(String guestId, String account) {
        if (guestId == null || account == null || _dao.load(guestId) == null || _dao.load(account) != null)
            return;
        leave(guestId);
        synchronized (this) {
            _dao.save(account, _dao.load(guestId));
            _dao.delete(guestId);
        }
    }

    /** After {@link #adopt}, and once the visitor's achievements are the account's: what they had finished is paid now. */
    public synchronized void payAfterAdoption(String account) {
        CampaignState state = load(account);
        if (payWhatIsDue(account, state))
            save(account, state);
    }

    /** Plays the prologue again from the start (the campaign itself is left as it is). */
    public synchronized Map<String, Object> prologueReplay(String player) throws CampaignException {
        CampaignState state = load(player);
        if (!state.started)
            throw new CampaignException("Start the campaign first.");
        if (state.activeGameId != null || state.prologueGameId != null)
            throw new CampaignException("Leave your sabacc table first.");
        if (!_prologue.exists())
            throw new CampaignException("There is no prologue to play.");
        state.prologueDone = false;
        state.prologueStep = 0;
        save(player, state);
        return toJson(player, state);
    }

    /** Sits the player down at the prologue's scripted table; answers the game id. */
    public String prologueSit(String player) throws CampaignException {
        PrologueTable table;
        SabaccDealers.Dealer dealer, house;
        final int step;
        synchronized (this) {
            CampaignState state = load(player);
            if (!state.inPrologue())
                throw new CampaignException("The prologue is over.");
            if (state.prologueGameId != null)
                return state.prologueGameId;
            if (state.activeGameId != null)
                throw new CampaignException("You're already at a sabacc table.");
            PrologueBook.Item item = _prologue.item(state.prologueStep);
            if (item == null || !item.isTable())
                throw new CampaignException("There's no table to sit at yet.");
            dealer = _dealers.byId(item.table().dealerId());
            if (dealer == null)
                throw new CampaignException("The prologue's dealer has no deck yet.");
            house = item.table().playerDeckId() != null ? _dealers.byId(item.table().playerDeckId()) : null;
            if (house == null)
                house = opposite(dealer);
            step = state.prologueStep;
            table = new PrologueTable(item, dealer, player, done -> prologueTableClosed(done, step));
        }
        PrologueOpener opener = _prologueOpener;
        if (opener == null)
            throw new CampaignException("Sabacc tables can't be opened right now.");
        String gameId;
        try {
            gameId = opener.open(player, dealer, house, table);
        } catch (Exception e) {
            throw new CampaignException(e.getMessage() != null ? e.getMessage() : "The table could not be opened.");
        }
        synchronized (this) {
            CampaignState state = load(player);
            table.setGameId(gameId);
            _prologueTables.put(gameId, table);
            state.prologueGameId = gameId;
            save(player, state);
        }
        return gameId;
    }

    private synchronized void prologueTableClosed(PrologueTable table, int step) {
        String player = table.getPunter();
        CampaignState state = CampaignState.fromJson(_dao.load(player));
        if (table.getGameId() != null && table.getGameId().equals(state.prologueGameId))
            state.prologueGameId = null;
        boolean atStep = state.inPrologue() && state.prologueStep == step;
        // Fleeced (#1660) is earned at the prologue's last table, played through to its last hand and not skipped:
        // the awards are kept with a game, and only the scenes after it are left (they are watched on the map page)
        if (atStep && table.playedThrough() && lastTable(step)) {
            table.onPrologueEvent(com.gempukku.swccgo.achievements.SabaccCampaignAwards.PROLOGUE_COMPLETED);
            finished(player, state, rewards -> rewards.prologue(player));
        }
        boolean completed = atStep && advancePrologue(state);
        save(player, state);
        if (completed)
            _events.accept(player, "prologueCompleted");
    }

    /** True if no scripted table comes after the item at this step. */
    private boolean lastTable(int step) {
        for (int i = step + 1; i < _prologue.sequence().size(); i++)
            if (_prologue.sequence().get(i).isTable())
                return false;
        return true;
    }

    /** The coach and scenes the table page shows at a prologue table, or null for any other table. */
    public Map<String, Object> prologueView(String gameId) {
        PrologueTable table = gameId != null ? _prologueTables.get(gameId) : null;
        if (table == null)
            table = gameId != null ? _closedStands.get(gameId) : null;
        if (table == null)
            return null;
        Map<String, Object> view = table.view();
        if (_prologue.ship() != null)
            view.put("ship", _prologue.ship());
        return view;
    }

    /** The prologue table playing this game, or null. */
    public PrologueTable prologueTable(String gameId) {
        return gameId != null ? _prologueTables.get(gameId) : null;
    }

    // ---- the purse and bank at a table ----

    /**
     * One sitting with one opponent: the table's money. The punter's balance is the purse; each hand moves money between
     * the purse and the opponent's bank, and is saved at once.
     */
    public final class Sitting implements SabaccTableListener, SabaccTableHost.LineCues {
        private final String _player;
        private final CampaignBook.Chapter _chapter;
        private final CampaignBook.Opponent _opponent;
        private final SabaccDealers.Dealer _dealer;
        private String _gameId;
        private boolean _brokeBank;
        private boolean _saidLow;
        private boolean _cueBroken;
        private boolean _lastStandDue;
        private boolean _isLastStand;
        /** Notes an achievement for the punter in this table's game (set by the hall when the table opens). */
        private volatile java.util.function.Consumer<String> _earner;

        Sitting(String player, CampaignBook.Chapter chapter, CampaignBook.Opponent opponent, SabaccDealers.Dealer dealer) {
            _player = player;
            _chapter = chapter;
            _opponent = opponent;
            _dealer = dealer;
        }

        public String getPlayer() {
            return _player;
        }

        public SabaccDealers.Dealer getDealer() {
            return _dealer;
        }

        public CampaignBook.Opponent getOpponent() {
            return _opponent;
        }

        public CampaignBook.Chapter getChapter() {
            return _chapter;
        }

        /** Where this sitting's achievements go: the game's {@code earnAchievement} for the punter (#1660). */
        public void setEarner(java.util.function.Consumer<String> earner) {
            _earner = earner;
        }

        /**
         * Awards a campaign achievement to the punter at this table, e.g. the prologue's
         * {@link com.gempukku.swccgo.achievements.SabaccCampaignAwards#FLEECED} (#1660). Without a game, nothing happens.
         */
        public void earn(String achievementId) {
            java.util.function.Consumer<String> earner = _earner;
            if (earner != null && achievementId != null)
                earner.accept(achievementId);
        }

        /**
         * A prologue engine event at this table: {@code prologueCompleted} earns Fleeced, {@code cheatCalled} earns
         * Called It; anything else (a Skip) earns nothing (#1660).
         */
        public void onPrologueEvent(String event) {
            earn(com.gempukku.swccgo.achievements.SabaccCampaignAwards.forPrologueEvent(event));
        }

        /** True once this sitting has broken the opponent's bank. */
        public boolean brokeBank() {
            return _brokeBank;
        }

        @Override
        public int balance(String punterId) {
            synchronized (SabaccCampaign.this) {
                return load(_player).purse;
            }
        }

        @Override
        public int betCap() {
            synchronized (SabaccCampaign.this) {
                // A bet may be as large as the bank left: a win never pays more than the bank holds
                return Math.max(1, bankLeft(load(_player), _chapter, _opponent));
            }
        }

        @Override
        public String closeReason() {
            if (_brokeBank)
                return "you broke " + _dealer.getName() + "'s bank";
            if (_lastStandDue)
                return _dealer.getName() + " wants one last hand, all in: sit down with him again";
            return null;
        }

        /**
         * True if this opponent ends the campaign with a last stand (ticket 1828): the last chapter's boss,
         * with a last-stand table for this dealer. His bank is never broken at an ordinary table, so the finale can't be
         * skipped by a big win: once it's under a quarter the sitting ends, and the next sitting is the last stand.
         */
        private boolean hasLastStand() {
            List<CampaignBook.Chapter> chapters = _book.chapters();
            if (!_opponent.isBoss() || chapters.isEmpty() || chapters.get(chapters.size() - 1) != _chapter || _prologueOpener == null)
                return false;
            PrologueBook.Item item = _lastStand.item("last-stand-" + _dealer.getId());
            return item != null && item.isTable();
        }

        @Override
        public int settle(int handNumber, int bet, SabaccHandResult result, int change) {
            synchronized (SabaccCampaign.this) {
                CampaignState state = load(_player);
                String key = CampaignState.key(_chapter.id(), _opponent.dealerId());
                int left = bankLeft(state, _chapter, _opponent);
                int delta = change;
                // A win never pays more than the bank holds, except Lando's last stand: all in, he pays it all
                if (delta > left && !_isLastStand)
                    delta = left;
                boolean finale = !_isLastStand && hasLastStand() && !state.beaten.contains(key);
                // The finale's boss keeps at least one credit until his last stand (ticket 1828)
                if (finale && delta >= left)
                    delta = left - 1;
                if (delta < -state.purse)
                    delta = -state.purse;
                state.purse += delta;
                // A loss goes back into the bank only if the campaign says banks refill (campaign.json bankRefills)
                left = Math.min(_opponent.bank(), left - (delta < 0 && !_book.bankRefills() ? 0 : delta));
                if (_isLastStand && delta > 0)
                    left = 0;
                state.bankLeft.put(key, left);
                if (finale && left * 4 <= _opponent.bank())
                    _lastStandDue = true;
                if (left <= 0 && !_brokeBank) {
                    _brokeBank = true;
                    _cueBroken = true;
                    bankBroken(state, key);
                }
                save(_player, state);
                return state.purse;
            }
        }

        private void bankBroken(CampaignState state, String key) {
            boolean first = state.beaten.add(key);
            if (!_opponent.isBoss())
                return;
            // The chapter's boss: the outro, then the next chapter (or the epilogue).
            // A later win plays that same road again and still walks on to the next chapter.
            if (first) {
                state.doneChapters.add(_chapter.id());
            }
            queue(state, _chapter.outro());
            List<CampaignBook.Chapter> chapters = _book.chapters();
            int index = chapters.indexOf(_chapter);
            if (first) {
                earn(com.gempukku.swccgo.achievements.SabaccCampaignAwards.forBoss(index, chapters.size()));
                finished(_player, state, rewards -> rewards.chapter(_player, index, chapters.size()));
            }
            if (index >= 0 && index + 1 < chapters.size()) {
                CampaignBook.Chapter next = chapters.get(index + 1);
                if (first)
                    openChapter(state, next);
                else {
                    state.chapter = next.id();
                    queue(state, next.intro());
                }
            } else {
                if (first && !state.finished) {
                    state.finished = true;
                    state.badEnding = false;
                    if (!state.brokeEver)
                        earn(com.gempukku.swccgo.achievements.SabaccCampaignAwards.NEVER_BROKE);
                    finished(_player, state, rewards -> rewards.campaign(_player));
                }
                queue(state, _book.epilogue());
            }
        }

        @Override
        public String cue(String key) {
            if ("open".equals(key))
                return _opponent.isBoss() ? "bossIntro" : "campaignIntro";
            if (_cueBroken && ("punterWins".equals(key) || "punterPerfect".equals(key) || "punterStreak".equals(key)
                    || "dealerBust".equals(key) || "cheatCalled".equals(key))) {
                _cueBroken = false;
                return "bankBroken";
            }
            if (!_saidLow && !_brokeBank && key.startsWith("punter") || "dealerBust".equals(key)) {
                synchronized (SabaccCampaign.this) {
                    int left = bankLeft(load(_player), _chapter, _opponent);
                    if (!_saidLow && !_brokeBank && left * 4 < _opponent.bank()) {
                        _saidLow = true;
                        return "bankLow";
                    }
                }
            }
            return null;
        }

        @Override
        public void onTableEvent(SwccgGame game, String event, SabaccHandResult result) {
            // A correct call of Lando's cheat earns Called It (#1660, #1828)
            if ("cheatCalled".equals(event))
                onPrologueEvent(com.gempukku.swccgo.achievements.SabaccCampaignAwards.CHEAT_CALLED);
            if (!"close".equals(event))
                return;
            synchronized (SabaccCampaign.this) {
                // Keep the sitting after the table closes: the last view still needs the bank, the purse,
                // and whether the boss was beaten, so the page can offer Continue instead of the Hall.
                CampaignState state = CampaignState.fromJson(_dao.load(_player));
                if (_gameId == null || _gameId.equals(state.activeGameId)) {
                    state.activeGameId = null;
                    state.activeOpponent = null;
                }
                pity(state);
                save(_player, state);
            }
        }

        @Override
        public String currency() {
            return "credits";
        }
    }

    // ---- JSON for the journey page ----

    private Map<String, Object> toJson(String player, CampaignState state) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("started", state.started);
        body.put("finished", state.finished);
        body.put("badEnding", state.badEnding);
        body.put("purse", state.purse);
        body.put("currency", "credits");
        body.put("chapter", state.chapter);
        body.put("activeGameId", state.activeGameId);
        body.put("brokeEver", state.brokeEver);
        body.put("pityCount", state.pityCount);
        List<Map<String, Object>> pending = new ArrayList<>();
        for (String id : state.pending) {
            CampaignBook.Page page = _book.page(id);
            if (page != null)
                pending.add(storyPage(state, page));
        }
        body.put("pendingStory", pending);
        if (_rewards != null) {
            body.put("credits", _rewards.describe(player, _book.chapters().size()));
            body.put("rewards", state.rewards);
        }
        body.put("prologueAvailable", _prologue.exists());
        body.put("prologueCompleted", state.prologueCompleted);
        if (state.inPrologue()) {
            Map<String, Object> prologue = new LinkedHashMap<>();
            prologue.put("step", state.prologueStep);
            prologue.put("steps", _prologue.sequence().size());
            if (_prologue.music() != null)
                prologue.put("music", _prologue.music());
            if (_prologue.ship() != null)
                prologue.put("ship", _prologue.ship());
            PrologueBook.Item item = _prologue.item(state.prologueStep);
            if (item != null) {
                Map<String, Object> current = new LinkedHashMap<>();
                current.put("type", item.type());
                current.put("id", item.id());
                if (item.isTable()) {
                    SabaccDealers.Dealer dealer = _dealers.byId(item.table().dealerId());
                    current.put("dealer", dealer != null ? dealer.getName() : item.table().dealerId());
                    if (item.raw().get("intro") != null)
                        current.put("intro", item.raw().get("intro"));
                } else {
                    // A scene as it is written: its beats and whatever they use (music, the flights they name)
                    current.putAll(item.raw());
                }
                prologue.put("item", current);
            }
            if (state.prologueGameId != null)
                prologue.put("gameId", state.prologueGameId);
            body.put("prologue", prologue);
        }
        // The pages already read, in the story's own order (prologue, each chapter's intro and outro, epilogue), for
        // "Read the story so far". Not the order read: the saved state doesn't keep it (a JSON set loads back in any
        // order). Lando's pity notes are left out: they repeat, and they aren't the story.
        List<Map<String, Object>> soFar = new ArrayList<>();
        for (CampaignBook.Page page : _book.storyPages())
            if (state.seen.contains(page.id()))
                soFar.add(storyPage(state, page));
        body.put("storySoFar", soFar);
        List<Map<String, Object>> chapters = new ArrayList<>();
        List<CampaignBook.Chapter> bookChapters = _book.chapters();
        for (int chapterIndex = 0; chapterIndex < bookChapters.size(); chapterIndex++) {
            CampaignBook.Chapter chapter = bookChapters.get(chapterIndex);
            Map<String, Object> c = new LinkedHashMap<>();
            String chapterState = state.doneChapters.contains(chapter.id()) ? "done"
                    : state.openChapters.contains(chapter.id()) ? "open" : "locked";
            c.put("id", chapter.id());
            if ("locked".equals(chapterState) && _book.isHidden(chapter.id())) {
                // Out of sight until it opens: the journey map leaves it off
                c.put("hidden", true);
                c.put("state", chapterState);
                chapters.add(c);
                continue;
            }
            c.put("title", chapter.title());
            c.put("location", chapter.location());
            c.put("state", chapterState);
            if (!"locked".equals(chapterState)) {
                c.put("variant", chapter.variant().getName());
                c.put("art", CampaignBook.webPath(chapter.art()));
                c.put("arrival", arrivalPages(chapterIndex, chapter));
                if ("done".equals(chapterState) && chapter.prizeTitle() != null) {
                    Map<String, Object> prize = new LinkedHashMap<>();
                    prize.put("title", chapter.prizeTitle());
                    prize.put("text", chapter.prizeText());
                    c.put("prize", prize);
                }
                List<Map<String, Object>> opponents = new ArrayList<>();
                for (CampaignBook.Opponent opponent : chapter.opponents()) {
                    SabaccDealers.Dealer dealer = dealerFor(opponent, state);
                    String key = CampaignState.key(chapter.id(), opponent.dealerId());
                    boolean beaten = state.beaten.contains(key);
                    boolean met = requirementsMet(state, chapter, opponent);
                    Map<String, Object> o = new LinkedHashMap<>();
                    o.put("dealerId", dealer != null ? dealer.getId() : opponent.dealerId());
                    o.put("name", dealer != null ? dealer.getName() : opponent.dealerId());
                    o.put("portrait", dealer != null ? "images/sabacc/" + dealer.getArt() : null);
                    o.put("side", dealer != null ? dealer.getSide() : null);
                    o.put("role", opponent.role());
                    o.put("blurb", opponent.blurb());
                    o.put("bank", opponent.bank());
                    o.put("bankLeft", beaten ? 0 : bankLeft(state, chapter, opponent));
                    o.put("minBet", opponent.minBet());
                    o.put("maxBet", opponent.maxBet());
                    o.put("state", beaten ? "beaten" : met ? "open" : "locked");
                    Map<String, Object> requires = new LinkedHashMap<>();
                    List<String> names = new ArrayList<>();
                    for (String needed : opponent.requiresBeaten()) {
                        CampaignBook.Opponent other = chapter.opponent(needed);
                        SabaccDealers.Dealer d = other != null ? dealerFor(other, state) : _dealers.byId(needed);
                        names.add(d != null ? d.getName() : needed);
                    }
                    requires.put("beaten", names);
                    requires.put("any", opponent.requiresAny());
                    requires.put("purse", opponent.requiresPurse());
                    o.put("requires", requires);
                    int need = beaten ? opponent.minBet() : Math.max(opponent.minBet(), opponent.requiresPurse());
                    boolean canSit = state.started && state.activeGameId == null && state.prologueGameId == null && !state.inPrologue() && met && state.purse >= need && dealer != null;
                    o.put("canSit", canSit);
                    if (!canSit)
                        o.put("why", !met ? (opponent.requiresAny() > 0 ? "Beat any " + opponent.requiresAny() + " gamblers here first"
                                : "Beat " + String.join(" and ", names) + " first")
                                : state.purse < need ? "You need " + need + " credits" : state.activeGameId != null ? "You're at a table" : "Not yet");
                    opponents.add(o);
                }
                c.put("opponents", opponents);
            }
            chapters.add(c);
        }
        body.put("chapters", chapters);
        return body;
    }

    /** Dark Lando's finale keeps his own face and casino. Light Side Lobot stays, as the ending asks. */
    private static Map<String, Object> storyPage(CampaignState state, CampaignBook.Page page) {
        Map<String, Object> json = page.toJson();
        if (!"lando-dark".equals(state.landoDealer) || page.id() == null)
            return json;
        if (!page.id().startsWith("cloudcity-outro") && !page.id().startsWith("epilogue") && !page.id().startsWith("bad-ending"))
            return json;
        Object beats = json.get("beats");
        if (beats instanceof JSONArray) {
            JSONArray copy = JSON.parseArray(JSON.toJSONString(beats));
            darken(copy);
            json.put("beats", copy);
        }
        return json;
    }

    private static void darken(Object node) {
        if (node instanceof JSONArray) {
            for (Object child : (JSONArray) node)
                darken(child);
        } else if (node instanceof JSONObject) {
            JSONObject object = (JSONObject) node;
            for (String key : new ArrayList<>(object.keySet())) {
                Object value = object.get(key);
                if (value instanceof String) {
                    String text = (String) value;
                    if (text.contains("casino-light.jpg"))
                        object.put(key, text.replace("casino-light.jpg", "casino-dark.jpg"));
                    else if (text.contains("lando-light.jpg"))
                        object.put(key, text.replace("lando-light.jpg", "lando-dark.jpg"));
                } else {
                    darken(value);
                }
            }
        }
    }

    /** The full road into this chapter: the previous outro, or this chapter's own arrival, then this intro. */
    private List<Map<String, Object>> arrivalPages(int chapterIndex, CampaignBook.Chapter chapter) {
        List<CampaignBook.Page> pages = new ArrayList<>();
        if (chapter.arrival() != null && !chapter.arrival().isEmpty())
            pages.addAll(chapter.arrival());
        else if (chapterIndex > 0)
            pages.addAll(_book.chapters().get(chapterIndex - 1).outro());
        pages.addAll(chapter.intro());
        List<Map<String, Object>> arrival = new ArrayList<>();
        for (CampaignBook.Page page : pages)
            arrival.add(page.toJson());
        return arrival;
    }
}
