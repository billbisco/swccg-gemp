package com.gempukku.swccgo.achievements;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Decides which award rows a finished game writes. It does not touch cards, Force, or the winner.
 * swccg-guild/work#1447.
 */
public final class AchievementGrants {
    public static final String SILVER = "silver";
    public static final String GOLD = "gold";

    private AchievementGrants() {
    }

    /** Tournament name when set, otherwise the league type, otherwise null (a hall game). */
    public static String eventKey(String tournament, String leagueType) {
        if (hasText(tournament) && !hallLabel(tournament))
            return tournament;
        if (hasText(leagueType))
            return leagueType;
        return null;
    }

    /** The hall stores these words on every casual table. They are not an event. */
    private static boolean hallLabel(String tournament) {
        return "Casual".equals(tournament) || "Casual (Private)".equals(tournament)
                || "Playtesting".equals(tournament) || "Playtesting (Private)".equals(tournament)
                || "Podrace".equals(tournament) // a race in the Hall
                || "Lightsaber Combat".equals(tournament) // a lightsaber match in the Hall
                || "Sabacc".equals(tournament); // a sabacc table in the Hall (swccg-guild/work#89)
    }

    public static String metal(String tournament, String leagueType) {
        return eventKey(tournament, leagueType) == null ? SILVER : GOLD;
    }

    /**
     * Gold if any row is gold. A later casual earn does not replace a tournament earn.
     */
    public static String bestMetal(List<AchievementAward> rows) {
        String metal = null;
        for (AchievementAward row : rows) {
            if (GOLD.equals(row.metal()))
                return GOLD;
            metal = row.metal();
        }
        return metal;
    }

    /**
     * @param winnerId account id of the winner, null for a bot or guest
     * @param loserId  account id of the loser, null for a bot or guest
     * @param accountIds seat id to account id
     * @param knownIds achievement ids from the catalog; anything else is dropped
     */
    public static List<AchievementAward> decide(Integer winnerId, Integer loserId, String tournament, String leagueType,
                                                int gameId, long earnedAt, List<EarnedAchievement> earned,
                                                Map<String, Integer> accountIds, Set<String> knownIds) {
        if (winnerId == null || loserId == null || winnerId.equals(loserId) || gameId <= 0 || earned == null || earned.isEmpty())
            return List.of();
        String metal = metal(tournament, leagueType);
        String eventKey = eventKey(tournament, leagueType);
        List<AchievementAward> awards = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        for (EarnedAchievement row : earned) {
            if (row == null || row.achievementId() == null || !knownIds.contains(row.achievementId()))
                continue;
            Integer accountId = accountIds.get(row.playerId());
            if (accountId == null || (!accountId.equals(winnerId) && !accountId.equals(loserId)))
                continue;
            if (!seen.add(accountId + "\0" + row.achievementId()))
                continue;
            awards.add(new AchievementAward(accountId, row.achievementId(), gameId, eventKey, metal, row.detail(), earnedAt));
        }
        return awards;
    }

    /**
     * The awards for one player of a game with no second account, such as a sabacc table against the house's dealer
     * (swccg-guild/work#1670): that player's earned rows only.
     */
    public static List<AchievementAward> decideForPlayer(Integer accountId, String tournament, String leagueType,
                                                         int gameId, long earnedAt, List<EarnedAchievement> earned,
                                                         Map<String, Integer> accountIds, Set<String> knownIds) {
        if (accountId == null || gameId <= 0 || earned == null || earned.isEmpty())
            return List.of();
        String metal = metal(tournament, leagueType);
        String eventKey = eventKey(tournament, leagueType);
        List<AchievementAward> awards = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        for (EarnedAchievement row : earned) {
            if (row == null || row.achievementId() == null || !knownIds.contains(row.achievementId()))
                continue;
            if (!accountId.equals(accountIds.get(row.playerId())) || !seen.add(row.achievementId()))
                continue;
            awards.add(new AchievementAward(accountId, row.achievementId(), gameId, eventKey, metal, row.detail(), earnedAt));
        }
        return awards;
    }

    private static boolean hasText(String value) {
        return value != null && !value.isBlank();
    }
}
