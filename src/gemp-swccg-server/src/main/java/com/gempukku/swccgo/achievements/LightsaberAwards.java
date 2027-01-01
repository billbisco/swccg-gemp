package com.gempukku.swccgo.achievements;

import java.util.ArrayList;
import java.util.List;

/** Lightsaber combat totals. A tie awards nothing. A margin of 5 earns the blowout only when the losing character was lost. */
public final class LightsaberAwards {
    public static final String HIGHER = "higher-total";
    public static final String LOWEST = "lowest-total";
    public static final String DIFFERENCE_IS_5 = "the-difference-is-5";
    /** What {@link #round} can give. */
    private static final java.util.Set<String> AT_THE_TABLE = java.util.Set.of(HIGHER, LOWEST,
            SpecialBattleAwards.MAUL_STRIKES, SpecialBattleAwards.NO_MATCH_FOR_A_SITH, IconicAwards.FULL_OF_SURPRISES,
            IconicAwards.OBI_WAN_HAS_TAUGHT_YOU_WELL, IconicAwards.NOW_I_AM_THE_MASTER, ReachAwards.OBI_WAN);

    private LightsaberAwards() {
    }

    public static List<EarnedAchievement> from(String winner, String loser, float winnerTotal, float loserTotal, boolean losingCharacterLost) {
        List<EarnedAchievement> awards = new ArrayList<>();
        if (winner == null || loser == null)
            return awards;
        awards.add(new EarnedAchievement(winner, HIGHER, null));
        awards.add(new EarnedAchievement(loser, LOWEST, null));
        if (losingCharacterLost && winnerTotal - loserTotal >= 5f)
            awards.add(new EarnedAchievement(winner, DIFFERENCE_IS_5, null));
        return awards;
    }

    /**
     * A round of Lightsaber Combat Dueling won by lightsaber combat ("combat") or by a duel ("duel"); a strike that hits
     * is neither. Only what winning or losing one gives in any game: nobody is lost there, and it is no Epic Duel.
     *
     * @param winningCharacter the title of the winner's character
     * @param losingCharacter  the title of the loser's character
     */
    public static List<EarnedAchievement> round(String kind, String winner, String winningCharacter, String loser, String losingCharacter) {
        List<EarnedAchievement> awards = new ArrayList<>();
        boolean duel = "duel".equals(kind);
        if (!duel && !"combat".equals(kind))
            return awards;
        awards.addAll(SpecialBattleAwards.fromDuel(winningCharacter, winner, loser, true));
        if (duel) {
            awards.addAll(IconicAwards.duel(winner, loser, isObiWan(losingCharacter) ? "Obi-Wan" : losingCharacter));
            if (isObiWan(winningCharacter))
                awards.addAll(ReachAwards.obiWan(winner));
        } else
            awards.addAll(from(winner, loser, 0, 0, false));
        return awards;
    }

    /** May this player earn this achievement here? Anywhere but at a Lightsaber Combat Dueling table, yes; there only the
     *  person who plays, and only for winning or losing a duel or lightsaber combat. */
    public static boolean atLightsaberTable(com.gempukku.swccgo.logic.lightsaber.LightsaberTable table, String playerId, String achievementId) {
        if (table == null)
            return true;
        com.gempukku.swccgo.logic.lightsaber.Duelist duelist = table.getDuelist(playerId);
        return duelist != null && !duelist.isAi() && AT_THE_TABLE.contains(achievementId);
    }

    private static boolean isObiWan(String title) {
        return title != null && (title.contains("Obi-Wan") || title.contains("Ben Kenobi"));
    }
}
