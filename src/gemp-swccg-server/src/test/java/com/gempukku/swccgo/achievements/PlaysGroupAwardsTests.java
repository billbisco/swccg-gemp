package com.gempukku.swccgo.achievements;

import org.junit.Test;

import java.util.List;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Plays group steps. */
public class PlaysGroupAwardsTests {
    @Test
    public void senseCancelingAnOpponentsInterruptEarnsBothSides() {
        List<EarnedAchievement> awards = PlaysGroupAwards.senseAlter("Luke", "Vader", PlaysGroupAwards.SENSE, PlaysGroupAwards.INTERRUPT, false);

        assertTrue(ids(awards, "Luke").contains(PlaysGroupAwards.I_SENSE_SOMETHING));
        assertTrue(ids(awards, "Vader").contains(PlaysGroupAwards.THE_WEAK_MINDED));
        assertTrue(PlaysGroupAwards.senseAlter(null, "Vader", PlaysGroupAwards.SENSE, PlaysGroupAwards.INTERRUPT, false).stream()
                .noneMatch(a -> a.playerId() == null));
    }

    @Test
    public void alterCancelingYourOwnEffectIsAlteringTheDeal() {
        List<EarnedAchievement> awards = PlaysGroupAwards.senseAlter("Vader", "Vader", PlaysGroupAwards.ALTER, PlaysGroupAwards.EFFECT, true);

        assertTrue(ids(awards, "Vader").contains(PlaysGroupAwards.I_AM_ALTERING));
        assertFalse(ids(awards, "Vader").contains(PlaysGroupAwards.STRONG_INFLUENCE));
        assertFalse(ids(awards, "Vader").contains(PlaysGroupAwards.THE_WEAK_MINDED));
    }

    @Test
    public void senseCancelingYourOwnInterruptIsAlteringTheDeal() {
        List<EarnedAchievement> awards = PlaysGroupAwards.senseAlter("Luke", "Luke", PlaysGroupAwards.SENSE, PlaysGroupAwards.INTERRUPT, true);

        assertTrue(ids(awards, "Luke").contains(PlaysGroupAwards.I_AM_ALTERING));
        assertFalse(ids(awards, "Luke").contains(PlaysGroupAwards.A_PRESENCE));
        assertFalse(ids(awards, "Luke").contains(PlaysGroupAwards.I_SENSE_SOMETHING));
        assertFalse(ids(awards, "Luke").contains(PlaysGroupAwards.THE_WEAK_MINDED));
    }

    @Test
    public void houjixCancelingTenEarnsBothSides() {
        List<EarnedAchievement> awards = PlaysGroupAwards.beast("Luke", "Vader", PlaysGroupAwards.HOUJIX, 10);

        assertTrue(ids(awards, "Luke").contains(PlaysGroupAwards.LOYAL_BEAST));
        assertTrue(ids(awards, "Vader").contains(PlaysGroupAwards.SPARED));
        assertTrue(PlaysGroupAwards.beast("Luke", "Vader", PlaysGroupAwards.HOUJIX, 9).isEmpty());
        assertTrue(PlaysGroupAwards.beast(null, null, PlaysGroupAwards.HOUJIX, 10).isEmpty());
    }

    @Test
    public void perfectSabaccEarnsLuckyAndGamblersLuck() {
        List<EarnedAchievement> awards = PlaysGroupAwards.sabacc("Lando", "Han", true, false, false);

        assertTrue(ids(awards, "Lando").contains(PlaysGroupAwards.LUCKY));
        assertTrue(ids(awards, "Lando").contains(PlaysGroupAwards.GAMBLERS_LUCK));
    }

    @Test
    public void perfectSabaccWithLandoIsCheatingNotGamblersLuck() {
        List<EarnedAchievement> awards = PlaysGroupAwards.sabacc("Lando", "Han", true, false, true);

        assertTrue(ids(awards, "Lando").contains(PlaysGroupAwards.CHEATER));
        assertTrue(ids(awards, "Lando").contains(PlaysGroupAwards.LUCKY));
        assertFalse(ids(awards, "Lando").contains(PlaysGroupAwards.GAMBLERS_LUCK));
    }

    @Test
    public void losingToPerfectSabaccEarnsBadLuckAndFolly() {
        List<EarnedAchievement> awards = PlaysGroupAwards.sabacc("Lando", "Han", true, false, false);

        assertTrue(ids(awards, "Han").contains(PlaysGroupAwards.BAD_LUCK));
        assertTrue(ids(awards, "Han").contains(PlaysGroupAwards.GAMBLERS_FOLLY));
    }

    @Test
    public void threeGrabsEarnsGrabbedAndThreeGrabs() {
        List<EarnedAchievement> awards = PlaysGroupAwards.grab("Boba", "Han", 3);

        assertTrue(ids(awards, "Boba").contains(PlaysGroupAwards.GRABBED));
        assertTrue(ids(awards, "Boba").contains(PlaysGroupAwards.THREE_GRABS));
        assertFalse(ids(PlaysGroupAwards.grab("Boba", "Han", 2), "Boba").contains(PlaysGroupAwards.THREE_GRABS));
    }

    @Test
    public void twoFaceDownCardsEarnNothing() {
        assertTrue(PlaysGroupAwards.faceDown("Luke", 2).isEmpty());
        assertTrue(PlaysGroupAwards.faceDown(null, 3).isEmpty());
    }

    @Test
    public void theChainNeedsAllThreeTitles() {
        assertTrue(PlaysGroupAwards.chain("Han", "Vader", true, true, false).isEmpty());
        assertTrue(PlaysGroupAwards.chain("Han", "Vader", true, false, true).isEmpty());
        assertTrue(PlaysGroupAwards.chain("Han", "Vader", false, true, true).isEmpty());

        List<EarnedAchievement> awards = PlaysGroupAwards.chain("Han", "Vader", true, true, true);

        assertTrue(ids(awards, "Han").contains(PlaysGroupAwards.IM_WITH_YOU_TOO));
        assertTrue(ids(awards, "Vader").contains(PlaysGroupAwards.THEIR_CHAIN));
    }

    @Test
    public void sixJediEarnTheCouncilAndFiveEarnsNothing() {
        assertTrue(PlaysGroupAwards.jediCouncil("Luke", "Vader", 5).isEmpty());

        List<EarnedAchievement> awards = PlaysGroupAwards.jediCouncil("Luke", "Vader", 6);

        assertTrue(ids(awards, "Luke").contains(PlaysGroupAwards.THE_COUNCIL));
        assertTrue(ids(awards, "Vader").contains(PlaysGroupAwards.THEIR_COUNCIL));
    }

    private static List<String> ids(List<EarnedAchievement> awards, String player) {
        return awards.stream().filter(a -> player.equals(a.playerId())).map(EarnedAchievement::achievementId).toList();
    }
}
