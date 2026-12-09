package com.gempukku.swccgo.achievements;

import java.util.ArrayList;
import java.util.List;

/** A weapon hit a character. Sniper, misses, and "just hit, then lost" are separate. */
public final class WeaponHitAwards {
    public static final String BLAST_HIM = "blast-him";
    public static final String BLASTED = "blasted";

    private WeaponHitAwards() {
    }

    public static List<EarnedAchievement> from(String weaponOwner, String characterOwner) {
        List<EarnedAchievement> awards = new ArrayList<>();
        if (weaponOwner != null)
            awards.add(new EarnedAchievement(weaponOwner, BLAST_HIM, null));
        if (characterOwner != null)
            awards.add(new EarnedAchievement(characterOwner, BLASTED, null));
        return awards;
    }
}
