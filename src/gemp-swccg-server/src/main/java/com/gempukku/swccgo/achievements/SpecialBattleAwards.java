package com.gempukku.swccgo.achievements;

import java.util.ArrayList;
import java.util.List;

/**
 * Sniper and Sorry About The Mess shots, and a duel won by a character whose title contains Maul.
 * The shot title is FireSingleWeaponAction.getActionSource (the interrupt), not the weapon on
 * FiredWeaponResult or HitResult. A miss is one target from FiredWeaponResult.getTargetsNotHit.
 * A hit is one HitResult. Winner and loser are DuelResultDeterminedResult or DuelEndingResult.
 * Pass duel false for lightsaber combat; those results are not duels.
 * Omitted: hidden-weapons, the-chosen-one, and operate.
 * hidden-weapons has no effect result that the interrupt resolved. Drawing destiny complete does not
 * name the card, and destiny 0-1 emits nothing. Hit, capture, and loss are only some bands.
 * the-chosen-one: PlacedCardOutOfPlayFromTableResult does not name the causing card.
 * AboutToPlaceCardOutOfPlayFromTableResult names Darth Maul's Demise and can still be prevented.
 * operate: LostCardFromTableResult does not record that the card was just hit, so a loss cannot be
 * tied to a HitResult.
 */
public final class SpecialBattleAwards {
    public static final String BAD_AIM = "bad-aim";
    public static final String THEYRE_LOST = "theyre-lost";
    public static final String MISSED_ME = "missed-me";
    public static final String MAUL_STRIKES = "maul-strikes";
    public static final String NO_MATCH_FOR_A_SITH = "no-match-for-a-sith";

    public static final String SNIPER = "Sniper";
    public static final String SORRY_ABOUT_THE_MESS = "Sorry About The Mess";

    private SpecialBattleAwards() {
    }

    public static List<EarnedAchievement> fromMiss(String sourceTitle, String sourceOwner, String missedCharacterOwner) {
        List<EarnedAchievement> awards = new ArrayList<>();
        if (!isSniperOrSorry(sourceTitle) || sourceOwner == null)
            return awards;
        awards.add(new EarnedAchievement(sourceOwner, BAD_AIM, null));
        if (missedCharacterOwner != null && !missedCharacterOwner.equals(sourceOwner))
            awards.add(new EarnedAchievement(missedCharacterOwner, MISSED_ME, null));
        return awards;
    }

    public static List<EarnedAchievement> fromHit(String sourceTitle, String sourceOwner, String weaponOwner, String characterOwner) {
        List<EarnedAchievement> awards = new ArrayList<>();
        if (!isSniperOrSorry(sourceTitle) || sourceOwner == null || weaponOwner == null || characterOwner == null)
            return awards;
        if (characterOwner.equals(sourceOwner))
            return awards;
        awards.add(new EarnedAchievement(weaponOwner, THEYRE_LOST, null));
        return awards;
    }

    public static List<EarnedAchievement> fromDuel(String winningTitle, String winningOwner, String losingOwner, boolean duel) {
        List<EarnedAchievement> awards = new ArrayList<>();
        if (!duel || winningTitle == null || !winningTitle.contains("Maul"))
            return awards;
        if (winningOwner != null)
            awards.add(new EarnedAchievement(winningOwner, MAUL_STRIKES, null));
        if (losingOwner != null)
            awards.add(new EarnedAchievement(losingOwner, NO_MATCH_FOR_A_SITH, null));
        return awards;
    }

    private static boolean isSniperOrSorry(String title) {
        return SNIPER.equals(title) || SORRY_ABOUT_THE_MESS.equals(title);
    }
}
