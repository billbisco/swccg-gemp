package com.gempukku.swccgo.bugreport;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.serializer.SerializerFeature;
import com.gempukku.swccgo.db.BugReportDAO;
import com.gempukku.swccgo.db.PlayerDAO;
import com.gempukku.swccgo.game.Player;
import com.gempukku.swccgo.game.SwccgCardBlueprint;
import com.gempukku.swccgo.game.SwccgCardBlueprintLibrary;
import com.gempukku.swccgo.game.SwccgGameMediator;
import com.gempukku.swccgo.game.SwccgGameParticipant;
import com.gempukku.swccgo.game.capture.GameCapture;
import com.gempukku.swccgo.logic.vo.SwccgDeck;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Date;
import java.util.Deque;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.LongSupplier;

/**
 * "Report a problem" in a game. The player sends a few words; the server itself adds the last lines of the game's log and
 * the decks, and the replays once the game has ended. None of that ever goes back to the player: only admins read reports.
 * "Report a Player" in the Game Hall is kept with them: who, a reason, and a few words. The reported player is not told.
 */
public class BugReports {
    private static final Logger LOG = LogManager.getLogger(BugReports.class);
    public static final int NOTE_LENGTH = 2000;
    static final int LOG_LINES = 80;
    private static final int LINE_LENGTH = 1000;
    static final int PER_HOUR = 6;
    /** A guest is known by a cookie only, which is easily thrown away, so guests also share a limit. */
    static final int GUESTS_PER_HOUR = 40;
    /** Guests from one address, which a family or a club can share. */
    static final int ADDRESS_PER_HOUR = 12;
    private static final long HOUR = 60 * 60 * 1000L, DAY = 24 * HOUR;
    private static final long LOG_WAIT_MILLIS = 3000;
    private static final String ALL_GUESTS = "guests";

    static final int PLAYERS_PER_DAY = 5;
    /** With the words that are added to a report, and with deleted ones. */
    static final int SENT_PER_DAY = 10;
    private static final int NOTES_LENGTH = 8000;
    /** Of a moment; js/gemp-016/feedbackButton.js cuts the lines there too. */
    private static final int LOG_LINE = 160;
    /** Why a player is reported, as stored. js/gemp-016/reportPlayer.js has the words for them. */
    public static final List<String> REASONS = List.of("cheating", "abuse", "stalling", "name", "other");

    public enum Answer { SAVED, EMPTY, TOO_MANY, NOT_AVAILABLE, BLOCKED, NO_SUCH_PLAYER, YOURSELF }

    private final BugReportDAO _reports;
    private final PlayerDAO _players;
    private final SwccgCardBlueprintLibrary _library;
    private final LongSupplier _clock;
    private final Map<String, Deque<Long>> _sent = new HashMap<>();

    public BugReports(BugReportDAO reports, PlayerDAO players, SwccgCardBlueprintLibrary library) {
        this(reports, players, library, System::currentTimeMillis);
    }

    public BugReports(BugReportDAO reports, PlayerDAO players, SwccgCardBlueprintLibrary library, LongSupplier clock) {
        _reports = reports;
        _players = players;
        _library = library;
        _clock = clock;
    }

    /**
     * @param account the reporter's account, or null for a guest
     * @param guestId who the guest is; only counted in memory, never stored
     * @param moment  what moment() made, or null
     */
    public Answer report(SwccgGameMediator game, Integer account, String guestId, String words, String moment) {
        return report(game, account, guestId, words, moment, null);
    }

    /** @param card the card that it is about, or null */
    public Answer report(SwccgGameMediator game, Integer account, String guestId, String words, String moment, String card) {
        String note = cut(clean(words), NOTE_LENGTH);
        if (note.isEmpty())
            return Answer.EMPTY;
        if (!_reports.isAvailable())
            return Answer.NOT_AVAILABLE;
        if (account != null && _reports.isBlocked(account))
            return Answer.BLOCKED;
        if (!mayReport(account, guestId, null))
            return Answer.TOO_MANY;

        Set<Integer> accounts = new LinkedHashSet<>();
        if (account != null)
            accounts.add(account);
        List<Map<String, Object>> decks = new ArrayList<>();
        for (SwccgGameParticipant participant : game.getPlayersPlaying()) {
            String name = participant.getPlayerId();
            Player player = Player.isBot(name) ? null : _players.getPlayer(name);
            if (player != null)
                accounts.add(player.getId());
            decks.add(describe(name, player, participant.getDeck()));
        }
        List<String> log = game.getLastMessages(LOG_LINES, LOG_WAIT_MILLIS);
        String gameId = game.getGameId();
        long reportId = _reports.add(new BugReportDAO.Report(0, new Date(_clock.getAsLong()), true, account, null, gameId,
                game.getFormat() == null ? null : cut(game.getFormat().getName(), 255), note, log == null ? null : clean(join(log)),
                plain(JSON.toJSONString(decks, SerializerFeature.DisableCircularReferenceDetect)), List.of(), new ArrayList<>(accounts), moment, cardId(card)));
        // The game itself, to play it again up to here (docs/errors.md)
        game.capture(GameCapture.REPORT + "-" + reportId, GameCapture.REPORT, null, moment);
        // Asked for after the report is stored: a game that ends in between is not missed
        game.keepReplaysForReport();
        List<String> replays = game.getReplayIds();
        if (!replays.isEmpty())
            replaysKept(gameId, replays);
        return Answer.SAVED;
    }

    /**
     * What a player likes, an idea, or something broken outside a game: only the words are kept.
     * @param account   the sender's account, or null for a guest
     * @param guestId   who the guest is, or null; like the address only counted in memory, never stored
     * @param address   where a guest sends from: a cookie is easily thrown away
     * @param mayQuote  only counts for something the player likes
     * @param card      the card that is broken, or null
     */
    public Answer feedback(String kind, Integer account, String guestId, String address, String words, boolean mayQuote, String card) {
        String note = cut(clean(words), NOTE_LENGTH);
        boolean broken = BugReportDAO.BROKEN.equals(kind), like = BugReportDAO.LIKE.equals(kind);
        if (note.isEmpty() || !broken && !like && !BugReportDAO.IDEA.equals(kind))
            return Answer.EMPTY;
        if (!_reports.isAvailable() || !broken && !_reports.takesFeedback())
            return Answer.NOT_AVAILABLE;
        if (account != null && _reports.isBlocked(account))
            return Answer.BLOCKED;
        if (!mayReport(account, guestId != null ? guestId : "at " + address, address))
            return Answer.TOO_MANY;
        _reports.add(BugReportDAO.Report.feedback(new Date(_clock.getAsLong()), kind, account, note, like && mayQuote, broken ? cardId(card) : null));
        return Answer.SAVED;
    }

    /**
     * One player reports another one. A second report about the same player within a day adds its words to the first. New
     * reports are counted in the database, so a restart does not start the limit anew; deleted ones and added words in memory.
     * @param game the game it is about, or null
     */
    public synchronized Answer reportPlayer(Player reporter, String name, String reason, String words, SwccgGameMediator game) {
        String note = cut(clean(words), NOTE_LENGTH);
        if (note.isEmpty() || !REASONS.contains(reason))
            return Answer.EMPTY;
        Player reported = name == null || name.isBlank() || Player.isBot(name.trim()) ? null : _players.getPlayer(name.trim());
        if (reported == null)
            return Answer.NO_SUCH_PLAYER;
        if (reported.getId() == reporter.getId())
            return Answer.YOURSELF;
        if (!_reports.isAvailable() || !_reports.takesPlayerReports())
            return Answer.NOT_AVAILABLE;
        if (_reports.isBlocked(reporter.getId()))
            return Answer.BLOCKED;

        long now = _clock.getAsLong();
        Date dayAgo = new Date(now - DAY);
        String who = "about players " + reporter.getId();
        if (sentSince(who, now - DAY) >= SENT_PER_DAY)
            return Answer.TOO_MANY;
        List<String> games = game == null ? List.of() : List.of(game.getGameId());
        BugReportDAO.Report before = _reports.findPlayerReport(reporter.getId(), reported.getId(), dayAgo);
        if (before != null) {
            String all = before.note() + "\n\n" + note;
            if (all.length() > NOTES_LENGTH)
                return Answer.TOO_MANY;
            if (!_reports.changePlayerReport(before.id(), all, both(before.reasons(), List.of(reason)), fitting(both(before.games(), games))))
                before = null;
        }
        if (before == null) {
            if (_reports.countPlayerReports(reporter.getId(), dayAgo) >= PLAYERS_PER_DAY)
                return Answer.TOO_MANY;
            _reports.add(BugReportDAO.Report.player(new Date(now), reporter.getId(), reported.getId(), reason, note, games));
        }
        _sent.computeIfAbsent(who, key -> new ArrayDeque<>()).addLast(now);
        // Asked for after the report is stored: a game that ends in between is not missed
        if (game != null && !game.getReplayIds().isEmpty())
            replaysKept(game.getGameId(), game.getReplayIds());
        return Answer.SAVED;
    }

    /**
     * A place in the log of a game. Every seat's replay has the same log, so it is found in all of them.
     * @param turn  the line that starts the turn, as "Start of Leia's turn #3"; empty before the first one
     * @param after how many lines after that one
     * @param line  the line itself
     * @return JSON, or null for no moment
     */
    public static String moment(String turn, String after, String line) {
        String text = cut(clean(line).replace('\n', ' '), LOG_LINE), start = cut(clean(turn).replace('\n', ' '), LOG_LINE);
        if (text.isEmpty() || after == null || !after.matches("\\d{1,5}"))
            return null;
        JSONObject moment = new JSONObject(true);
        moment.put("turn", start);
        moment.put("after", Integer.parseInt(after));
        moment.put("line", text);
        String json = moment.toJSONString();
        return json.length() <= 500 ? json : null;
    }

    /** A card's id without the marks of a deck list and of its back side, or null: "7_12^*" is card 7_12. */
    public static String cardId(String id) {
        String plain = id == null ? "" : id.replaceAll("[*^~]", "").replace("_BACK", "");
        return plain.matches("\\d{1,5}_\\d{1,5}[A-Za-z]{0,4}") ? plain : null;
    }

    private static List<String> both(List<String> first, List<String> second) {
        Set<String> all = new LinkedHashSet<>(first);
        all.addAll(second);
        return new ArrayList<>(all);
    }

    /** The games that fit the column, the first ones. */
    private static List<String> fitting(List<String> games) {
        List<String> kept = new ArrayList<>(games);
        while (String.join(" ", kept).length() > 250)
            kept.remove(kept.size() - 1);
        return kept;
    }

    /** The game has ended, and these are its replays. Never fails: the end of a game must not depend on this. */
    public void replaysKept(String gameId, List<String> replays) {
        try {
            if (!replays.isEmpty() && _reports.isAvailable())
                // A game that was put away and went on later has the replays of both parts
                _reports.setReplays(gameId, both(_reports.replaysOf(gameId), replays));
        } catch (RuntimeException exp) {
            LOG.warn("The replays of game " + gameId + " were not added to its bug reports", exp);
        }
    }

    /** Whether a report names this replay; also true when that can't be told, so that nothing is deleted by mistake. */
    public boolean isReplayReported(String replay) {
        return !_reports.isAvailable() || _reports.hasReplay(replay);
    }

    private synchronized boolean mayReport(Integer account, String guestId, String address) {
        long now = _clock.getAsLong();
        String who = account != null ? "account " + account : "guest " + guestId;
        String from = "address " + address;
        boolean addressCounts = account == null && address != null;
        if (addressCounts && sentSince(from, now - HOUR) >= ADDRESS_PER_HOUR)
            return false;
        if (sentSince(who, now - HOUR) >= PER_HOUR || account == null && sentSince(ALL_GUESTS, now - HOUR) >= GUESTS_PER_HOUR)
            return false;
        _sent.computeIfAbsent(who, key -> new ArrayDeque<>()).addLast(now);
        if (addressCounts)
            _sent.computeIfAbsent(from, key -> new ArrayDeque<>()).addLast(now);
        if (account == null)
            _sent.computeIfAbsent(ALL_GUESTS, key -> new ArrayDeque<>()).addLast(now);
        return true;
    }

    /** What is older than a day is forgotten here, for everybody. */
    private int sentSince(String who, long since) {
        long dayAgo = _clock.getAsLong() - DAY;
        _sent.values().removeIf(times -> {
            while (!times.isEmpty() && times.peekFirst() <= dayAgo)
                times.removeFirst();
            return times.isEmpty();
        });
        return (int) _sent.getOrDefault(who, new ArrayDeque<>()).stream().filter(time -> time > since).count();
    }

    private Map<String, Object> describe(String name, Player player, SwccgDeck deck) {
        Map<String, Object> shown = new LinkedHashMap<>();
        shown.put("player", name);
        // The folder of this player's replays, to tell which replay is whose
        shown.put("replays", player != null ? String.valueOf(player.getId()) : name);
        if (deck != null) {
            shown.put("deck", deck.getDeckName());
            shown.put("cards", count(deck.getCards()));
            shown.put("outside", count(deck.getCardsOutsideDeck()));
        }
        return shown;
    }

    /** "2x 1_19 Luke Skywalker" for each different card, in the order of the deck. */
    private List<String> count(List<String> cards) {
        Map<String, Integer> counts = new LinkedHashMap<>();
        for (String card : cards)
            counts.merge(card, 1, Integer::sum);
        List<String> lines = new ArrayList<>();
        counts.forEach((card, count) -> lines.add(count + "x " + card + title(card)));
        return lines;
    }

    private String title(String card) {
        try {
            SwccgCardBlueprint blueprint = _library == null ? null : _library.getSwccgoCardBlueprint(card);
            return blueprint == null || blueprint.getTitle() == null ? "" : " " + blueprint.getTitle();
        } catch (RuntimeException exp) {
            return "";
        }
    }

    private static String join(List<String> lines) {
        StringBuilder text = new StringBuilder();
        for (String line : lines)
            text.append(cut(line, LINE_LENGTH).replace('\n', ' ')).append('\n');
        return text.toString();
    }

    private static String clean(String text) {
        if (text == null)
            return "";
        return plain(text.replace("\r\n", "\n")).replaceAll("[\\p{Cntrl}&&[^\n\t]]", "").strip();
    }

    /** The database's text columns take no characters beyond the first Unicode plane, such as emoji. */
    private static String plain(String text) {
        return text.replaceAll("[^\\x{0}-\\x{D7FF}\\x{E000}-\\x{FFFF}]", "?");
    }

    private static String cut(String text, int length) {
        return text == null || text.length() <= length ? text : text.substring(0, length);
    }
}
