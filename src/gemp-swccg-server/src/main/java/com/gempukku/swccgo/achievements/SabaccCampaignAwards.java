package com.gempukku.swccgo.achievements;

import java.util.Map;
import java.util.Set;

/**
 * The Sabacc campaign's achievements (swccg-guild/work#1660, Epic #1802). Rows are in catalog-b90.json. They are earned
 * at a campaign table by the punter only, and saved with the table's other awards when the game ends.
 */
public final class SabaccCampaignAwards {
    public static final String RKIK = "sabacc-campaign-rkik";
    public static final String JABBA = "sabacc-campaign-jabba";
    public static final String TREIDUM = "sabacc-campaign-treidum";
    public static final String DERLIN = "sabacc-campaign-derlin";
    public static final String LANDO = "sabacc-campaign-lando";
    public static final String FINISHED = "sabacc-campaign-finished";
    public static final String NEVER_BROKE = "sabacc-campaign-never-broke";
    /**
     * Prologue hooks for the scripted prologue table (swccg-guild/work#1802 prologue engine): award these with
     * {@code SabaccCampaign.Sitting#earn(String)} (or {@code SwccgGameMediator#earnAchievement}) when the prologue's
     * last scene is reached by playing (not by Skip), and when the player calls Lando's cheat in the finale.
     */
    public static final String FLEECED = "sabacc-campaign-fleeced";
    public static final String CALLED_IT = "sabacc-campaign-called-it";

    /** Every campaign achievement: the only other ones (besides the sabacc set) a campaign table may give. */
    public static final Set<String> ALL = Set.of(RKIK, JABBA, TREIDUM, DERLIN, LANDO, FINISHED, NEVER_BROKE, FLEECED, CALLED_IT);

    /** The boss achievement for each chapter of campaign.json, by chapter id. */
    private static final Map<String, String> BOSS_BY_CHAPTER = Map.of(
            "tatooine", RKIK,
            "palace", JABBA,
            "deathstar", TREIDUM,
            "echobase", DERLIN,
            "cloudcity", LANDO);

    private SabaccCampaignAwards() {
    }

    /** The achievement for breaking this chapter's boss's bank, or null if the chapter has none. */
    public static String forBoss(String chapterId) {
        return chapterId == null ? null : BOSS_BY_CHAPTER.get(chapterId);
    }
}
