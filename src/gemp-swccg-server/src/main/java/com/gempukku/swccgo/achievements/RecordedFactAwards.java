package com.gempukku.swccgo.achievements;

import java.util.ArrayList;
import java.util.List;

/** Rows that needed a fact recorded before they could be awarded. swccg-guild/work#1578. */
public final class RecordedFactAwards {
    public static final String NO_ABILITY = "no-ability";
    public static final String THEY_HAD_NONE = "they-had-none";
    public static final String EXPENDABLE = "expendable";
    public static final String EJECT = "eject";
    public static final String THERE_IS_NO_LUCK = "there-is-no-luck";
    public static final String HIDDEN_WEAPONS = "hidden-weapons";
    public static final String OPERATE = "operate";
    public static final String THE_CHOSEN_ONE = "the-chosen-one";
    public static final String DARTH_MAULS_DEMISE = "Darth Maul's Demise";

    private RecordedFactAwards() {
    }

    /** Winner's participating characters totaled ability 0. The loser is told they had none. */
    public static List<EarnedAchievement> abilityZero(String winner, String loser) {
        List<EarnedAchievement> awards = new ArrayList<>();
        if (winner != null)
            awards.add(new EarnedAchievement(winner, NO_ABILITY, "0"));
        if (loser != null)
            awards.add(new EarnedAchievement(loser, THEY_HAD_NONE, "0"));
        return awards;
    }

    /** A character was forfeited while attrition was still owed. */
    public static List<EarnedAchievement> attrition(String owner, String opponent) {
        List<EarnedAchievement> awards = new ArrayList<>();
        if (owner != null)
            awards.add(new EarnedAchievement(owner, EJECT, null));
        if (opponent != null && !opponent.equals(owner))
            awards.add(new EarnedAchievement(opponent, EXPENDABLE, null));
        return awards;
    }

    public static List<EarnedAchievement> substitution(String player) {
        List<EarnedAchievement> awards = new ArrayList<>();
        if (player != null)
            awards.add(new EarnedAchievement(player, THERE_IS_NO_LUCK, null));
        return awards;
    }

    public static List<EarnedAchievement> hiddenWeapons(String player) {
        List<EarnedAchievement> awards = new ArrayList<>();
        if (player != null)
            awards.add(new EarnedAchievement(player, HIDDEN_WEAPONS, null));
        return awards;
    }

    /** The player whose card made a just-hit or just-Disarmed character lost. */
    public static List<EarnedAchievement> operate(String player) {
        List<EarnedAchievement> awards = new ArrayList<>();
        if (player != null)
            awards.add(new EarnedAchievement(player, OPERATE, null));
        return awards;
    }

    public static List<EarnedAchievement> chosenOne(String player, String causeTitle, String placedTitle) {
        List<EarnedAchievement> awards = new ArrayList<>();
        if (player == null || !DARTH_MAULS_DEMISE.equals(causeTitle) || placedTitle == null || !placedTitle.contains("Maul"))
            return awards;
        awards.add(new EarnedAchievement(player, THE_CHOSEN_ONE, null));
        return awards;
    }
}
