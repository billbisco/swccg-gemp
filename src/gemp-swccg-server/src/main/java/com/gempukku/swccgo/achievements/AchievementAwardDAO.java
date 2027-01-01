package com.gempukku.swccgo.achievements;

import java.util.Collection;
import java.util.List;

/** Stores award rows. A second insert of the same account, achievement, and game does nothing. */
public interface AchievementAwardDAO {
    void insertIgnore(List<AchievementAward> awards);

    /** Every earn stored for this account. Empty when the player has none. */
    List<PlayerEarn> listForPlayer(int playerId);

    /** Every earn stored for this event. Empty when {@code eventKey} is null or blank, or the event has none. */
    List<EventEarn> listForEvent(String eventKey);

    /** Earns whose event key is one of {@code eventKeys}, with the replay id when the history row has one. */
    List<TournamentEarn> listForEvents(Collection<String> eventKeys);

    /** Achievement ids this account already has a row for. Empty when the player has none. */
    java.util.Set<String> ownedAchievementIds(int playerId);

    /**
     * Keeps what a visitor without an account earned, under their guest id, for as long as their cookie lasts
     * (swccg-guild/work#1990). Each achievement once.
     */
    void keepForGuest(String guestId, Collection<String> achievementIds, long now);

    /** What waits for this visitor, oldest first. */
    List<String> waitingForGuest(String guestId);

    /** The visitor made this account: what they earned is the account's now, as from hall games. */
    void adoptGuest(String guestId, int playerId);
}
