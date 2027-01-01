package com.gempukku.swccgo.achievements;

import java.util.ArrayList;
import java.util.List;

/**
 * People rows after missing, eating, and Disarm.
 * A null player earns nothing for that seat.
 */
public final class PeopleMoreAwards {
    public static final String DRAGON = "the-dragon";
    public static final String DRAGON_BONES = "dragon-bones";
    public static final String CHOKE = "i-find-your-lack-of-faith-disturbing";
    public static final String HKK = "hkk";
    public static final String TAKE_HER = "take-her-away";
    public static final String TRAITOR = "a-traitor";
    public static final String BOUNTY = "hes-all-yours-bounty-hunter";
    public static final String PRICE = "the-price-on-your-head";
    public static final String UNDERCOVER = "undercover";
    public static final String BREAK_COVER = "break-cover";
    public static final String BLOWN_COVER = "blown-cover";
    public static final String DONT_ACT_SO_SURPRISED = "dont-act-so-surprised";
    public static final String STRANGLE = "wookiee-strangle";
    public static final String STRANGLED = "let-the-wookiee-win";
    public static final String THREE_CAPTIVES = "three-captives";
    public static final String FIVE_CAPTIVES = "five-captives";
    public static final String THREE_YOURS = "three-of-yours";
    public static final String FIVE_YOURS = "five-of-yours";
    public static final String CAPTIVE_FURY = "captive-fury";
    public static final String THEY_ROSE = "they-rose";
    public static final String HUMAN_SHIELD = "human-shield";
    public static final String IN_FRONT = "in-front";
    public static final String MINDSCAN = "mindscan";
    public static final String WAITING = "waiting-for-you";
    public static final String THREATENED = "going-somewhere-solo";
    public static final String TAKEN_BY_MAUL = "taken-by-maul";
    public static final String AMIDALA_CAPTURED = "amidala-captured";
    public static final String GONE = "gone";
    public static final String NO_LONGER = "no-longer-on-the-table";
    public static final String FULL_POWER = "full-power-of-the-dark-side";
    public static final String DESTROYED = "you-will-be-destroyed";
    public static final String FATHER_PLEASE = "father-please";

    public static final String KRAYT = "Krayt Dragon";
    public static final String VADER_CHOKE = "Darth Vader, Dark Lord Of The Sith";
    /** Hoth interrupt: an opponent's leader is lost if Vader is on table (Vader chokes Ozzel). */
    public static final String FAILED_ME = "You Have Failed Me For The Last Time";
    public static final String WOOKIEE_STRANGLE = "Wookiee Strangle";
    public static final String BOUNTY_CARD = "Bounty";
    public static final String HUMAN_SHIELD_CARD = "Human Shield";
    public static final String FORCE_LIGHTNING = "Force Lightning";
    public static final String GREEDO = "Greedo";
    public static final String BANE_MALAR = "Bane Malar";
    public static final String MAUL = "Maul";
    public static final String AMIDALA = "Amidala";

    private PeopleMoreAwards() {
    }

    public static List<EarnedAchievement> dragon(String winner, String owner, String title) {
        List<EarnedAchievement> awards = new ArrayList<>();
        if (title == null || !title.contains(KRAYT))
            return awards;
        if (winner != null)
            awards.add(new EarnedAchievement(winner, DRAGON, null));
        if (owner != null)
            awards.add(new EarnedAchievement(owner, DRAGON_BONES, null));
        return awards;
    }

    /**
     * A Vader chokes a character (Bill, 21 Dec 2026: any Vader card, any choke). {@code vaderOwner} is the owner of
     * the Vader who chokes; the watcher decides that it was a choke (null when it was not). Vader's owner earns I Find
     * Your Lack Of Faith Disturbing for any victim, his own characters included; an opponent's victim earns —Hkk!.
     */
    public static List<EarnedAchievement> choke(String vaderOwner, String victimOwner) {
        List<EarnedAchievement> awards = new ArrayList<>();
        if (vaderOwner == null)
            return awards;
        awards.add(new EarnedAchievement(vaderOwner, CHOKE, null));
        if (victimOwner != null && !victimOwner.equals(vaderOwner))
            awards.add(new EarnedAchievement(victimOwner, HKK, null));
        return awards;
    }

    public static List<EarnedAchievement> captured(String capturer, String owner) {
        List<EarnedAchievement> awards = new ArrayList<>();
        if (capturer != null && owner != null && !capturer.equals(owner))
            awards.add(new EarnedAchievement(capturer, TAKE_HER, null));
        if (owner != null)
            awards.add(new EarnedAchievement(owner, TRAITOR, null));
        return awards;
    }

    public static List<EarnedAchievement> maulAmidala(String capturer, String owner, String seizedByTitle, String capturedTitle) {
        List<EarnedAchievement> awards = new ArrayList<>();
        if (seizedByTitle == null || capturedTitle == null || !seizedByTitle.contains(MAUL) || !capturedTitle.contains(AMIDALA))
            return awards;
        if (capturer != null)
            awards.add(new EarnedAchievement(capturer, TAKEN_BY_MAUL, null));
        if (owner != null)
            awards.add(new EarnedAchievement(owner, AMIDALA_CAPTURED, null));
        return awards;
    }

    /** {@code victim} is the character's owner when the result has one. */
    public static List<EarnedAchievement> bounty(String hunter, String victim, String sourceTitle) {
        List<EarnedAchievement> awards = new ArrayList<>();
        if (!BOUNTY_CARD.equals(sourceTitle))
            return awards;
        if (hunter != null)
            awards.add(new EarnedAchievement(hunter, BOUNTY, null));
        if (victim != null && !victim.equals(hunter))
            awards.add(new EarnedAchievement(victim, PRICE, null));
        return awards;
    }

    public static List<EarnedAchievement> undercover(String player) {
        List<EarnedAchievement> awards = new ArrayList<>();
        if (player != null)
            awards.add(new EarnedAchievement(player, UNDERCOVER, null));
        return awards;
    }

    /**
     * {@code breaker} is the spy's owner when that player breaks cover. When an opponent breaks it, the spy's owner
     * earns Blown Cover and the breaker earns Don't Act So Surprised (its achiever row, Bill 18 Dec 2026).
     */
    public static List<EarnedAchievement> coverBroken(String breaker, String spyOwner) {
        List<EarnedAchievement> awards = new ArrayList<>();
        boolean self = breaker != null && breaker.equals(spyOwner);
        if (self)
            awards.add(new EarnedAchievement(breaker, BREAK_COVER, null));
        if (spyOwner != null && !self)
            awards.add(new EarnedAchievement(spyOwner, BLOWN_COVER, null));
        if (breaker != null && spyOwner != null && !self)
            awards.add(new EarnedAchievement(breaker, DONT_ACT_SO_SURPRISED, null));
        return awards;
    }

    public static List<EarnedAchievement> strangle(String player, String victimOwner, String sourceTitle) {
        List<EarnedAchievement> awards = new ArrayList<>();
        if (!WOOKIEE_STRANGLE.equals(sourceTitle))
            return awards;
        if (player != null && victimOwner != null && !player.equals(victimOwner)) {
            awards.add(new EarnedAchievement(player, STRANGLE, null));
            awards.add(new EarnedAchievement(victimOwner, STRANGLED, null));
        }
        return awards;
    }

    /** {@code held} is the holder's captives. {@code ofTheirs} is how many of those belong to {@code victim}. */
    public static List<EarnedAchievement> captives(String holder, String victim, int held, int ofTheirs) {
        List<EarnedAchievement> awards = new ArrayList<>();
        add(awards, holder, held, 3, THREE_CAPTIVES);
        add(awards, holder, held, 5, FIVE_CAPTIVES);
        if (victim != null && !victim.equals(holder)) {
            add(awards, victim, ofTheirs, 3, THREE_YOURS);
            add(awards, victim, ofTheirs, 5, FIVE_YOURS);
        }
        return awards;
    }

    public static List<EarnedAchievement> captiveFury(String player, String opponent) {
        List<EarnedAchievement> awards = new ArrayList<>();
        if (player != null)
            awards.add(new EarnedAchievement(player, CAPTIVE_FURY, null));
        if (opponent != null && !opponent.equals(player))
            awards.add(new EarnedAchievement(opponent, THEY_ROSE, null));
        return awards;
    }

    public static List<EarnedAchievement> humanShield(String player, String opponent, boolean turnedOpponentHit) {
        List<EarnedAchievement> awards = new ArrayList<>();
        if (player != null)
            awards.add(new EarnedAchievement(player, HUMAN_SHIELD, null));
        if (turnedOpponentHit && opponent != null && !opponent.equals(player))
            awards.add(new EarnedAchievement(opponent, IN_FRONT, null));
        return awards;
    }

    public static List<EarnedAchievement> mindscan(String player, String sourceTitle) {
        List<EarnedAchievement> awards = new ArrayList<>();
        if (player != null && sourceTitle != null && sourceTitle.contains(BANE_MALAR))
            awards.add(new EarnedAchievement(player, MINDSCAN, null));
        return awards;
    }

    public static List<EarnedAchievement> greedo(String player, String sourceTitle) {
        return greedo(player, null, sourceTitle);
    }

    /** {@code player}'s Greedo threatened a smuggler owned by {@code victim}. */
    public static List<EarnedAchievement> greedo(String player, String victim, String sourceTitle) {
        List<EarnedAchievement> awards = new ArrayList<>();
        if (player == null || sourceTitle == null || !sourceTitle.contains(GREEDO))
            return awards;
        awards.add(new EarnedAchievement(player, WAITING, null));
        if (victim != null && !victim.equals(player))
            awards.add(new EarnedAchievement(victim, THREATENED, null));
        return awards;
    }

    public static List<EarnedAchievement> placedOut(String performer, String owner) {
        List<EarnedAchievement> awards = new ArrayList<>();
        if (owner != null)
            awards.add(new EarnedAchievement(owner, NO_LONGER, null));
        if (performer != null && owner != null && !performer.equals(owner))
            awards.add(new EarnedAchievement(performer, GONE, null));
        return awards;
    }

    public static List<EarnedAchievement> lightningTarget(String player) {
        List<EarnedAchievement> awards = new ArrayList<>();
        if (player != null)
            awards.add(new EarnedAchievement(player, FULL_POWER, null));
        return awards;
    }

    public static List<EarnedAchievement> lightningLost(String player, String victimOwner, String sourceTitle) {
        List<EarnedAchievement> awards = new ArrayList<>();
        if (!FORCE_LIGHTNING.equals(sourceTitle))
            return awards;
        if (player != null && victimOwner != null && !player.equals(victimOwner)) {
            awards.add(new EarnedAchievement(player, DESTROYED, null));
            awards.add(new EarnedAchievement(victimOwner, FATHER_PLEASE, null));
        }
        return awards;
    }

    private static void add(List<EarnedAchievement> awards, String player, int amount, int step, String id) {
        if (player != null && amount >= step)
            awards.add(new EarnedAchievement(player, id, Integer.toString(amount)));
    }
}
