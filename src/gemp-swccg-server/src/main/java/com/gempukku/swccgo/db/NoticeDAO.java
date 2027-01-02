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

    /** Somebody bought a look for the player (#2003); the words are the message's code and the item's id, as "force mat-hoth". */
    String GIFT = "gift";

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

    /** Notes a gift, in the transaction that is going on ({@link CollectionTxn}). @return false when this account gave the other one this item already */
    boolean addGift(int from, int to, String item, String words, Date now);

    /** How many gifts this account has given since then, also in the transaction that is going on. */
    int giftsSince(int from, Date since);

    /** Newest first. */
    List<Notice> to(int account, int most);

    int countUnseen(int account);

    void setSeen(int account);
}
