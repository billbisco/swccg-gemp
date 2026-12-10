package com.gempukku.swccgo.achievements;

import java.util.List;

/** Stores award rows. A second insert of the same account, achievement, and game does nothing. */
public interface AchievementAwardDAO {
    void insertIgnore(List<AchievementAward> awards);

    /** Every earn stored for this account. Empty when the player has none. */
    List<PlayerEarn> listForPlayer(int playerId);

    /** Achievement ids this account already has a row for. Empty when the player has none. */
    java.util.Set<String> ownedAchievementIds(int playerId);
}
