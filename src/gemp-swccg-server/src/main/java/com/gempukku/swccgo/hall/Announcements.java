package com.gempukku.swccgo.hall;

import com.gempukku.swccgo.db.PlayerGameSettingsDAO;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.LongSupplier;

/**
 * The announcement that everybody in the Game Hall gets as a pop-up, after the one of the LOTR hall. There is one at a
 * time, with a start and an end. A player who has read it never gets it again; one who wants to be reminded gets it
 * again after an hour. It is in the table of the saved game settings, player_game_settings, under the form
 * "announcement": the announcement itself for player 0, which no account has, and each player's answer with the player.
 */
public final class Announcements {
    private static final Logger LOG = LogManager.getLogger(Announcements.class);
    private static final String FORM = "announcement", CURRENT = "current", ANSWER = "answer";
    private static final int NOBODY = 0;
    private static final long MINUTE = 60_000, HOUR = 60 * MINUTE;
    public static final int LONGEST_TITLE = 80, LONGEST_TEXT = 1000;
    public static final long LONGEST_TIME = 60 * 24 * HOUR, REMIND_AFTER = HOUR;

    /** Shown from start until just before end, both in milliseconds since 1970. */
    public record Announcement(String id, String title, String text, long start, long end) {
        boolean isShownAt(long now) {
            return start <= now && now < end;
        }
    }

    /** What a player answered to the announcement of that id: not again before then. */
    private record Answer(String id, long notBefore) {
        static final Answer NONE = new Answer("", 0);
    }

    private final PlayerGameSettingsDAO _dao;
    private final LongSupplier _clock;
    /** The hall asks for every player at every refresh, so all of this is kept in memory. */
    private final Map<Integer, Answer> _answers = new ConcurrentHashMap<>();
    private volatile Announcement _current;
    private volatile long _readAgainAt;

    public Announcements(PlayerGameSettingsDAO dao) {
        this(dao, System::currentTimeMillis);
    }

    Announcements(PlayerGameSettingsDAO dao, LongSupplier clock) {
        _dao = dao;
        _clock = clock;
    }

    /**
     * Checks what an administrator typed, without showing it to anybody.
     *
     * @param start 0 for now
     * @throws IllegalArgumentException with what is wrong, in words for the administrator
     */
    public Announcement check(String title, String text, long start, long end) {
        long now = _clock.getAsLong();
        String cleanTitle = title == null ? "" : title.replaceAll("\\s+", " ").trim();
        String cleanText = text == null ? "" : text.replace("\r\n", "\n").trim();
        if (cleanTitle.isEmpty() || cleanText.isEmpty())
            throw new IllegalArgumentException("An announcement needs a title and a text.");
        if (cleanTitle.length() > LONGEST_TITLE || cleanText.length() > LONGEST_TEXT)
            throw new IllegalArgumentException("The title can have " + LONGEST_TITLE + " characters and the text " + LONGEST_TEXT + ".");
        long from = start <= 0 ? now : start;
        if (end <= now || end <= from)
            throw new IllegalArgumentException("The end must be after the start, and not in the past.");
        if (end - now > LONGEST_TIME)
            throw new IllegalArgumentException("The end can be 60 days from now at most.");
        return new Announcement(Long.toString(now, 36), cleanTitle, cleanText, from, end);
    }

    /** Puts an announcement in place of the current one; the players who had read that one get the new one. */
    public synchronized Announcement post(String title, String text, long start, long end) {
        Announcement before = current(), checked = check(title, text, start, end);
        Announcement announcement = before != null && before.id().equals(checked.id())
                ? new Announcement(checked.id() + "x", checked.title(), checked.text(), checked.start(), checked.end()) : checked;
        JsonObject json = new JsonObject();
        json.addProperty("id", announcement.id());
        json.addProperty("title", announcement.title());
        json.addProperty("text", announcement.text());
        json.addProperty("start", announcement.start());
        json.addProperty("end", announcement.end());
        _dao.save(NOBODY, FORM, CURRENT, ascii(json));
        _answers.clear();
        _current = announcement;
        return announcement;
    }

    /** Takes the current announcement away before its end. */
    public synchronized void end() {
        _dao.save(NOBODY, FORM, CURRENT, null);
        _current = null;
        _readAgainAt = Long.MAX_VALUE;
    }

    /** The announcement that is shown or will be; null if there is none. */
    public Announcement current() {
        long now = _clock.getAsLong();
        if (_current == null && now >= _readAgainAt)
            read(now);
        Announcement current = _current;
        return current != null && now < current.end() ? current : null;
    }

    /** The announcement this player should see now, or null. */
    public Announcement forPlayer(int playerId) {
        Announcement current = current();
        long now = _clock.getAsLong();
        if (current == null || !current.isShownAt(now))
            return null;
        Answer answer = _answers.computeIfAbsent(playerId, this::readAnswer);
        return answer.id().equals(current.id()) && now < answer.notBefore() ? null : current;
    }

    /** The player has read it. An answer to an announcement that is no longer the current one changes nothing. */
    public void dismiss(int playerId, String id) {
        answer(playerId, id, Long.MAX_VALUE);
    }

    /** The player wants to see it again in an hour. */
    public void remindLater(int playerId, String id) {
        answer(playerId, id, _clock.getAsLong() + REMIND_AFTER);
    }

    private void answer(int playerId, String id, long notBefore) {
        Announcement current = current();
        if (current == null || !current.id().equals(id))
            return;
        _answers.put(playerId, new Answer(id, notBefore));
        JsonObject json = new JsonObject();
        json.addProperty("id", id);
        json.addProperty("notBefore", notBefore);
        _dao.save(playerId, FORM, ANSWER, ascii(json));
    }

    private synchronized void read(long now) {
        if (_current != null || now < _readAgainAt)
            return;
        try {
            String stored = _dao.load(NOBODY).get(FORM + "|" + CURRENT);
            _readAgainAt = Long.MAX_VALUE;
            if (stored != null) {
                JsonObject json = JsonParser.parseString(stored).getAsJsonObject();
                _current = new Announcement(json.get("id").getAsString(), json.get("title").getAsString(), json.get("text").getAsString(),
                        json.get("start").getAsLong(), json.get("end").getAsLong());
            }
        } catch (RuntimeException exp) {
            LOG.warn("The announcement can't be read; the next try is in a minute", exp);
            _readAgainAt = now + MINUTE;
        }
    }

    private Answer readAnswer(int playerId) {
        try {
            String stored = _dao.load(playerId).get(FORM + "|" + ANSWER);
            if (stored == null)
                return Answer.NONE;
            JsonObject json = JsonParser.parseString(stored).getAsJsonObject();
            return new Answer(json.get("id").getAsString(), json.get("notBefore").getAsLong());
        } catch (RuntimeException exp) {
            LOG.warn("The answer of player " + playerId + " to the announcement can't be read", exp);
            return Answer.NONE;
        }
    }

    /** The column can't hold every character, such as emoji; JSON can say them all in plain ones. */
    private static String ascii(JsonObject json) {
        StringBuilder result = new StringBuilder();
        for (char c : json.toString().toCharArray())
            result.append(c < 128 ? String.valueOf(c) : String.format("\\u%04x", (int) c));
        return result.toString();
    }
}
