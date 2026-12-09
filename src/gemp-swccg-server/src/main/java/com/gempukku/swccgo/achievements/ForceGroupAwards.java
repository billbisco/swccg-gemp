package com.gempukku.swccgo.achievements;

import java.util.ArrayList;
import java.util.List;

/** Force drains, drain locations, and leaving a battle. swccg-guild/work remaining groups. */
public final class ForceGroupAwards {
    public static final String WEAK = "your-powers-are-weak-old-man";
    public static final String DONT_UNDERESTIMATE = "dont-underestimate-the-force";
    public static final String POWER = "the-power-of-the-force";
    public static final String CURSE = "curse-my-metal-body";
    public static final String DISTURBANCE = "i-felt-a-great-disturbance";
    public static final String SILENCED = "suddenly-silenced";
    public static final String THREE_LOCATIONS = "three-locations";
    public static final String FIVE_LOCATIONS = "five-locations";
    public static final String SIX_LOCATIONS = "six-locations";
    public static final String DRAINED_AT_THREE = "drained-at-three";
    public static final String DRAINED_AT_FIVE = "drained-at-five";
    public static final String DRAINED_AT_SIX = "drained-at-six";
    public static final String NOT_THIS_FIGHT = "not-this-fight";
    public static final String THEY_SLIPPED_AWAY = "they-slipped-away";
    public static final String COULD_BE_WORSE = "it-could-be-worse";
    public static final String ITS_WORSE = "its-worse";
    public static final String IT_SOON_WAS = "it-soon-was";
    public static final String MILLIONS = "millions-of-voices";
    public static final String NEVER_FOR_ATTACK = "never-for-attack";
    public static final String DARK_SIDE = "the-dark-side-are-they";
    public static final String CONSUME = "consume-you-it-will";
    public static final String NUMBERS = "numbers";
    public static final String POSSIBILITY = "the-possibility";
    public static final String LOST_IN_SHUFFLE = "lost-in-the-shuffle";
    public static final String NEVER_FIRED = "it-never-fired";
    public static final String ATROCITY = "atrocity";
    public static final String BROADCAST = "the-broadcast";

    public static final String DISTURBANCE_CARD = "A Disturbance In The Force";
    public static final String TREMOR_CARD = "A Tremor In The Force";
    public static final String KNOWLEDGE_CARD = "Knowledge And Defense";
    public static final String ANGER_CARD = "Anger, Fear, Aggression";
    public static final String ODDS_CARD = "Never Tell Me The Odds";
    public static final String TO_ONE_CARD = "3,720 To 1";
    public static final String ATROCITY_CARD = "Imperial Atrocity";
    public static final String PROPAGANDA_CARD = "Imperial Propaganda";

    private ForceGroupAwards() {
    }

    /** {@code amount} is Force the victim lost to one drain. The drainer dealt it. */
    public static List<EarnedAchievement> drain(String drainer, String victim, int amount) {
        List<EarnedAchievement> awards = new ArrayList<>();
        add(awards, drainer, amount, 3, WEAK);
        add(awards, drainer, amount, 5, DONT_UNDERESTIMATE);
        add(awards, drainer, amount, 6, POWER);
        add(awards, victim, amount, 3, CURSE);
        add(awards, victim, amount, 5, DISTURBANCE);
        add(awards, victim, amount, 6, SILENCED);
        return awards;
    }

    /** {@code count} is distinct locations that player drained this turn. */
    public static List<EarnedAchievement> locations(String drainer, String victim, int count) {
        List<EarnedAchievement> awards = new ArrayList<>();
        add(awards, drainer, count, 3, THREE_LOCATIONS);
        add(awards, drainer, count, 5, FIVE_LOCATIONS);
        add(awards, drainer, count, 6, SIX_LOCATIONS);
        add(awards, victim, count, 3, DRAINED_AT_THREE);
        add(awards, victim, count, 5, DRAINED_AT_FIVE);
        add(awards, victim, count, 6, DRAINED_AT_SIX);
        return awards;
    }

    /** The player left the battle by canceling it or hiding. */
    public static List<EarnedAchievement> leftBattle(String player, String opponent) {
        List<EarnedAchievement> awards = new ArrayList<>();
        if (player != null)
            awards.add(new EarnedAchievement(player, NOT_THIS_FIGHT, null));
        if (opponent != null && !opponent.equals(player))
            awards.add(new EarnedAchievement(opponent, THEY_SLIPPED_AWAY, null));
        return awards;
    }

    /** An insert card's text is about to run. {@code ejp} is Enhanced Jabba's Palace or later. */
    public static List<EarnedAchievement> insertResolved(String owner, String opponent, String title, boolean ejp) {
        List<EarnedAchievement> awards = new ArrayList<>();
        if (owner != null && (DISTURBANCE_CARD.equals(title) || TREMOR_CARD.equals(title)))
            awards.add(new EarnedAchievement(owner, MILLIONS, null));
        if (owner != null && KNOWLEDGE_CARD.equals(title))
            awards.add(new EarnedAchievement(owner, NEVER_FOR_ATTACK, null));
        if (ejp && ANGER_CARD.equals(title)) {
            if (owner != null)
                awards.add(new EarnedAchievement(owner, DARK_SIDE, null));
            if (opponent != null && !opponent.equals(owner))
                awards.add(new EarnedAchievement(opponent, CONSUME, null));
        }
        return awards;
    }

    /** An insert was canceled. The canceler is the player who canceled it. */
    public static List<EarnedAchievement> insertCanceled(String canceler, String owner, boolean ejp) {
        List<EarnedAchievement> awards = new ArrayList<>();
        if (!ejp)
            return awards;
        if (canceler != null && owner != null && !canceler.equals(owner))
            awards.add(new EarnedAchievement(canceler, LOST_IN_SHUFFLE, null));
        if (owner != null)
            awards.add(new EarnedAchievement(owner, NEVER_FIRED, null));
        return awards;
    }

    public static List<EarnedAchievement> couldBeWorse(String player) {
        List<EarnedAchievement> awards = new ArrayList<>();
        if (player != null)
            awards.add(new EarnedAchievement(player, COULD_BE_WORSE, null));
        return awards;
    }

    /** {@code player} used It's Worse. {@code victim} is the opponent whose loss was raised, if any. */
    public static List<EarnedAchievement> itsWorse(String player, String victim) {
        List<EarnedAchievement> awards = new ArrayList<>();
        if (player != null)
            awards.add(new EarnedAchievement(player, ITS_WORSE, null));
        if (victim != null && !victim.equals(player))
            awards.add(new EarnedAchievement(victim, IT_SOON_WAS, null));
        return awards;
    }

    /** Force lost to Never Tell Me The Odds or 3,720 To 1. */
    public static List<EarnedAchievement> numbers(String causer, String victim, String title) {
        List<EarnedAchievement> awards = new ArrayList<>();
        if (!ODDS_CARD.equals(title) && !TO_ONE_CARD.equals(title))
            return awards;
        if (causer != null && victim != null && !causer.equals(victim)) {
            awards.add(new EarnedAchievement(causer, NUMBERS, null));
            awards.add(new EarnedAchievement(victim, POSSIBILITY, null));
        }
        return awards;
    }

    /** Force lost to Imperial Atrocity or Imperial Propaganda. */
    public static List<EarnedAchievement> atrocity(String causer, String victim, String title) {
        List<EarnedAchievement> awards = new ArrayList<>();
        if (!ATROCITY_CARD.equals(title) && !PROPAGANDA_CARD.equals(title))
            return awards;
        if (causer != null && victim != null && !causer.equals(victim)) {
            awards.add(new EarnedAchievement(causer, ATROCITY, null));
            awards.add(new EarnedAchievement(victim, BROADCAST, null));
        }
        return awards;
    }

    private static void add(List<EarnedAchievement> awards, String player, int amount, int step, String id) {
        if (player != null && amount >= step)
            awards.add(new EarnedAchievement(player, id, Integer.toString(amount)));
    }
}
