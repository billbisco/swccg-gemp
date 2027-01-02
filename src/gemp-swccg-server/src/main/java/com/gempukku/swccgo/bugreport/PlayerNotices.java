package com.gempukku.swccgo.bugreport;

import com.gempukku.swccgo.db.NoticeDAO;
import com.gempukku.swccgo.game.SwccgGameMediator;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * The small notices that a player reads in the hall. Thanking somebody after a finished game: only fixed words, so that nobody can write something unkind; only the player
 * who is thanked reads them, with the sender's name. There is no count for others to see.
 */
public class PlayerNotices {
    private static final Logger LOG = LogManager.getLogger(PlayerNotices.class);
    /** What can be said, as stored. js/gemp-016/feedback.js has the words for them. */
    public static final List<String> WORDS = List.of("sport", "learn", "game", "deck");
    private static final int WORDS_SHOWN = 120;
    private static final int LAST_GAMES = 20, MOST_SHOWN = 100;

    public enum Answer { SENT, NOT_AVAILABLE, NO_SUCH_WORDS, NO_SUCH_GAME, ONCE_ALREADY }

    private final NoticeDAO _notices;
    /** The hall asks for every player at every refresh, so the number of new ones is kept. */
    private final Map<Integer, Integer> _unseen = new ConcurrentHashMap<>();

    public PlayerNotices(NoticeDAO notices) {
        _notices = notices;
    }

    /**
     * Whom this account can thank, for which game.
     * @param game only for this game, which is over; null for the last ones
     */
    public List<NoticeDAO.Partner> partners(int account, SwccgGameMediator game) {
        if (!_notices.isAvailable())
            return List.of();
        List<NoticeDAO.Partner> partners = _notices.partners(account, LAST_GAMES);
        if (game == null)
            return partners;
        // Replay ids are "<account>$<replay>"
        List<String> replays = game.getReplayIds();
        return partners.stream().filter(partner -> replays.contains(account + "$" + partner.game())).toList();
    }

    public Answer thank(int account, String game, int other, String words) {
        if (!_notices.isAvailable())
            return Answer.NOT_AVAILABLE;
        if (!WORDS.contains(words))
            return Answer.NO_SUCH_WORDS;
        if (game == null || account == other || !_notices.playedTogether(account, game, other))
            return Answer.NO_SUCH_GAME;
        if (!_notices.addThanks(account, other, game, words, new Date()))
            return Answer.ONCE_ALREADY;
        _unseen.remove(other);
        return Answer.SENT;
    }

    /**
     * What this player reported is fixed.
     * @param card  the title of the card it was about, or null
     * @param words what the player wrote; the start of it tells which report this is
     * @return false when there is no place for notices, or the player knows already
     */
    public boolean fixed(int account, long reportId, String card, String words) {
        if (!_notices.isAvailable())
            return false;
        String start = words.replaceAll("\\s+", " ").trim();
        if (start.length() > WORDS_SHOWN)
            start = start.substring(0, WORDS_SHOWN).trim() + "...";
        boolean told = _notices.addFixed(account, reportId, card == null ? start : card + ": " + start, new Date());
        _unseen.remove(account);
        return told;
    }

    /** Whether gifts can be told of: without that, none are sold. */
    public boolean canTellGifts() {
        return _notices.isAvailable();
    }

    /**
     * Notes a gift for the player who gets it (#2003), in the transaction that pays for it.
     *
     * @param words the code of a message, and the item's id
     * @return false when the account gave the other one this item already
     */
    public boolean gift(int from, int to, String item, String words) {
        return _notices.addGift(from, to, item, words, new Date());
    }

    public int giftsSince(int from, Date since) {
        return _notices.giftsSince(from, since);
    }

    /** There is something new for this account. */
    public void changed(int account) {
        _unseen.remove(account);
    }

    public List<NoticeDAO.Notice> to(int account) {
        return _notices.isAvailable() ? _notices.to(account, MOST_SHOWN) : List.of();
    }

    /** How many this account has not read. Never fails: the hall must not depend on it. */
    public int unseen(int account) {
        try {
            return _notices.isAvailable() ? _unseen.computeIfAbsent(account, _notices::countUnseen) : 0;
        } catch (RuntimeException exp) {
            LOG.warn("The new notices of account " + account + " can't be counted", exp);
            return 0;
        }
    }

    public void read(int account) {
        if (!_notices.isAvailable())
            return;
        _notices.setSeen(account);
        _unseen.remove(account);
    }
}
