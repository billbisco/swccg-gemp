package com.gempukku.swccgo.achievements;

import java.util.List;

/** Stores award rows. A second insert of the same account, achievement, and game does nothing. */
public interface AchievementAwardDAO {
    void insertIgnore(List<AchievementAward> awards);

    /** Every earn stored for this account. Empty when the player has none. */
    List<PlayerEarn> listForPlayer(int playerId);

    /** Every earn stored for this event. Empty when {@code eventKey} is null or blank, or the event has none. */
    List<EventEarn> listForEvent(String eventKey);

    /** Achievement ids this account already has a row for. Empty when the player has none. */
    java.util.Set<String> ownedAchievementIds(int playerId);
}
