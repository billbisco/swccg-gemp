package com.gempukku.swccgo.achievements;

import org.junit.Test;

import java.util.List;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** People rows after missing, eating, and Disarm. */
public class PeopleMoreAwardsTests {
    @Test
    public void aKraytDragonNamesBothPlayers() {
        List<EarnedAchievement> awards = PeopleMoreAwards.dragon("Luke", "Vader", "Krayt Dragon");

        assertTrue(ids(awards, "Luke").contains(PeopleMoreAwards.DRAGON));
        assertTrue(ids(awards, "Vader").contains(PeopleMoreAwards.DRAGON_BONES));
        assertTrue(PeopleMoreAwards.dragon("Luke", "Vader", "Rancor").isEmpty());
    }

    @Test
    public void vaderChokeNamesVadersOwnerAndAnOpponentVictim() {
        List<EarnedAchievement> choke = PeopleMoreAwards.choke("Vader", "Luke");

        assertTrue(ids(choke, "Vader").contains(PeopleMoreAwards.CHOKE));
        assertTrue(ids(choke, "Luke").contains(PeopleMoreAwards.HKK));
        // Vader chokes one of his own: only I Find Your Lack Of Faith Disturbing.
        List<EarnedAchievement> own = PeopleMoreAwards.choke("Vader", "Vader");
        assertTrue(ids(own, "Vader").contains(PeopleMoreAwards.CHOKE));
        assertTrue(!ids(own, "Vader").contains(PeopleMoreAwards.HKK));
        assertTrue(PeopleMoreAwards.choke(null, "Luke").isEmpty());
        assertTrue(ids(PeopleMoreAwards.strangle("Chewie", "Vader", PeopleMoreAwards.WOOKIEE_STRANGLE), "Chewie")
                .contains(PeopleMoreAwards.STRANGLE));
    }

    @Test
    public void captureBountyCoverAndMaul() {
        assertTrue(ids(PeopleMoreAwards.captured("Vader", "Leia"), "Vader").contains(PeopleMoreAwards.TAKE_HER));
        assertTrue(ids(PeopleMoreAwards.captured("Vader", "Leia"), "Leia").contains(PeopleMoreAwards.TRAITOR));
        assertTrue(ids(PeopleMoreAwards.bounty("Boba", null, PeopleMoreAwards.BOUNTY_CARD), "Boba").contains(PeopleMoreAwards.BOUNTY));
        assertTrue(PeopleMoreAwards.bounty("Boba", "Han", "Payment").isEmpty());

        assertTrue(ids(PeopleMoreAwards.coverBroken("Luke", "Luke"), "Luke").contains(PeopleMoreAwards.BREAK_COVER));
        assertTrue(ids(PeopleMoreAwards.coverBroken("Vader", "Luke"), "Luke").contains(PeopleMoreAwards.BLOWN_COVER));
        assertTrue(ids(PeopleMoreAwards.coverBroken("Vader", "Luke"), "Vader").contains(PeopleMoreAwards.DONT_ACT_SO_SURPRISED));
        assertFalse(ids(PeopleMoreAwards.coverBroken("Luke", "Luke"), "Luke").contains(PeopleMoreAwards.DONT_ACT_SO_SURPRISED));

        List<EarnedAchievement> maul = PeopleMoreAwards.maulAmidala("Maul", "Amidala", "Darth Maul", "Queen Amidala");
        assertTrue(ids(maul, "Maul").contains(PeopleMoreAwards.TAKEN_BY_MAUL));
        assertTrue(ids(maul, "Amidala").contains(PeopleMoreAwards.AMIDALA_CAPTURED));
        assertTrue(PeopleMoreAwards.maulAmidala("Maul", "Leia", "Darth Maul", "Leia").isEmpty());
    }

    @Test
    public void fiveCaptivesEarnTheLowerStep() {
        List<EarnedAchievement> awards = PeopleMoreAwards.captives("Vader", "Luke", 5, 5);

        assertTrue(ids(awards, "Vader").contains(PeopleMoreAwards.THREE_CAPTIVES));
        assertTrue(ids(awards, "Vader").contains(PeopleMoreAwards.FIVE_CAPTIVES));
        assertTrue(ids(awards, "Luke").contains(PeopleMoreAwards.FIVE_YOURS));
        assertTrue(PeopleMoreAwards.captives("Vader", "Luke", 2, 2).isEmpty());
    }

    @Test
    public void outOfPlayLightningAndGreedo() {
        List<EarnedAchievement> gone = PeopleMoreAwards.placedOut("Vader", "Luke");
        assertTrue(ids(gone, "Vader").contains(PeopleMoreAwards.GONE));
        assertTrue(ids(gone, "Luke").contains(PeopleMoreAwards.NO_LONGER));
        assertTrue(ids(PeopleMoreAwards.lightningLost("Emperor", "Luke", PeopleMoreAwards.FORCE_LIGHTNING), "Emperor")
                .contains(PeopleMoreAwards.DESTROYED));
        assertTrue(ids(PeopleMoreAwards.greedo("Greedo", "Greedo"), "Greedo").contains(PeopleMoreAwards.WAITING));
        assertTrue(ids(PeopleMoreAwards.mindscan("Bane", "Bane Malar"), "Bane").contains(PeopleMoreAwards.MINDSCAN));
    }

    private static List<String> ids(List<EarnedAchievement> awards, String player) {
        return awards.stream().filter(a -> player.equals(a.playerId())).map(EarnedAchievement::achievementId).toList();
    }
}
