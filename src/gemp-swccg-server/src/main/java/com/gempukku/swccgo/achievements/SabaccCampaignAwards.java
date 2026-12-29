package com.gempukku.swccgo.achievements;

import java.util.List;
import java.util.Set;

/**
 * The Sabacc campaign's achievements (swccg-guild/work#1660, Epic #1802). Rows are in catalog-b90.json. They are earned
 * at a campaign table by the punter only, and saved with the table's other awards when the game ends.
 */
public final class SabaccCampaignAwards {
    public static final String RKIK = "sabacc-campaign-rkik";
    public static final String JABBA = "sabacc-campaign-jabba";
    public static final String DEATH_STAR = "sabacc-campaign-death-star";
    public static final String REBEL_BASE = "sabacc-campaign-rebel-base";
    public static final String LANDO = "sabacc-campaign-lando";
    public static final String FINISHED = "sabacc-campaign-finished";
    public static final String NEVER_BROKE = "sabacc-campaign-never-broke";
    /** Finishing the playable prologue (never for skipping it): the prologue engine's {@code prologueCompleted} event. */
    public static final String FLEECED = "sabacc-campaign-fleeced";
    /** A correct "Call the cheat" against Lando: the prologue engine's {@code cheatCalled} event. */
    public static final String CALLED_IT = "sabacc-campaign-called-it";
    /** Missing Lando's last-stand cheat: the bad ending. */
    public static final String OLD_BUDDY = "sabacc-campaign-old-buddy";

    public static final String PROLOGUE_COMPLETED = "prologueCompleted";
    public static final String CHEAT_CALLED = "cheatCalled";

    /** Every campaign achievement: the only other ones (besides the sabacc set) a campaign table may give. */
    public static final Set<String> ALL = Set.of(RKIK, JABBA, DEATH_STAR, REBEL_BASE, LANDO, FINISHED, NEVER_BROKE, FLEECED, CALLED_IT, OLD_BUDDY);

    /**
     * The boss achievements in chapter order: the boss of campaign.json's first chapter earns the first, and so on.
     * Keyed by position, not by chapter or dealer id, so a chapter can move (Hoth to Yavin 4) or change its boss.
     */
    private static final List<String> BOSS_BY_CHAPTER = List.of(RKIK, JABBA, DEATH_STAR, REBEL_BASE, LANDO);

    private SabaccCampaignAwards() {
    }

    /**
     * The achievement for breaking the boss's bank in the chapter at this position (0 = first), or null past the
     * fifth. The last chapter's boss is always Lando's, whatever the chapter count.
     */
    public static String forBoss(int chapterIndex, int chapterCount) {
        if (chapterIndex < 0)
            return null;
        if (chapterIndex == chapterCount - 1)
            return LANDO;
        return chapterIndex < BOSS_BY_CHAPTER.size() - 1 ? BOSS_BY_CHAPTER.get(chapterIndex) : null;
    }

    /** The achievement for a prologue engine event, or null for any other event (a Skip earns nothing). */
    public static String forPrologueEvent(String event) {
        if (PROLOGUE_COMPLETED.equals(event))
            return FLEECED;
        return null;
    }
}
