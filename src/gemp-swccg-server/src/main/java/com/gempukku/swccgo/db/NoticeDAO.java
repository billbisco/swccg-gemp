package com.gempukku.swccgo.db;

import java.util.Date;
import java.util.List;

/**
 * Small notices that a player reads in the hall. Thanks from another player after a game: fixed words, once for each game.
 */
public interface NoticeDAO {
    /**
     * Somebody this account has finished a game with.
     *
     * @param game the account's own replay of that game; it names the game
     */
    record Partner(String game, int playerId, String player, String formatName, Date end) {
    }

    String THANKS = "thanks";
    /** Something that the player reported is fixed; the words are the player's own. */
    String FIXED = "fixed";

    /** @param from the sender's name now; null when it comes from the server */
    record Notice(long id, Date created, String kind, String from, String words, boolean seen) {
    }

    /** False when the database has no place for them. */
    boolean isAvailable();

    /** With whom this account finished its last games, newest first, without those it has thanked. No bots and no guests. */
    List<Partner> partners(int account, int games);

    /** Whether both accounts sat in this finished game, which is the first one's own replay. */
    boolean playedTogether(int account, String game, int other);

    /** @return false when this account has thanked the other one for this game already */
    boolean addThanks(int from, int to, String game, String words, Date now);

    /** @return false when the player has been told about this report already */
    boolean addFixed(int to, long reportId, String words, Date now);

    /** Newest first. */
    List<Notice> to(int account, int most);

    int countUnseen(int account);

    void setSeen(int account);
}
