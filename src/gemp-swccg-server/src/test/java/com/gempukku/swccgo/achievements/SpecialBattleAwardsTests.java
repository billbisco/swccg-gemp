package com.gempukku.swccgo.achievements;

import org.junit.Test;

import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/** Sniper, Sorry About The Mess, and a Maul duel. No full game. */
public class SpecialBattleAwardsTests {
    @Test
    public void aSniperMissOfAnOpponentsCharacterEarnsBadAimAndMissedMe() {
        List<EarnedAchievement> awards = SpecialBattleAwards.fromMiss(SpecialBattleAwards.SNIPER, "Vader", "Luke");

        assertEquals(List.of(SpecialBattleAwards.BAD_AIM, SpecialBattleAwards.MISSED_ME), ids(awards));
        assertEquals("Vader", awards.get(0).playerId());
        assertEquals("Luke", awards.get(1).playerId());
        assertNull(awards.get(0).detail());
    }

    @Test
    public void sorryAboutTheMessMissesTheSameWay() {
        List<EarnedAchievement> awards = SpecialBattleAwards.fromMiss(SpecialBattleAwards.SORRY_ABOUT_THE_MESS, "Luke", "Vader");

        assertEquals(List.of(SpecialBattleAwards.BAD_AIM), ids(awards, "Luke"));
        assertEquals(List.of(SpecialBattleAwards.MISSED_ME), ids(awards, "Vader"));
    }

    @Test
    public void aMissThatIsNotACharacterEarnsOnlyBadAim() {
        List<EarnedAchievement> awards = SpecialBattleAwards.fromMiss(SpecialBattleAwards.SNIPER, "Vader", null);

        assertEquals(List.of(SpecialBattleAwards.BAD_AIM), ids(awards));
    }

    @Test
    public void missingYourOwnCharacterIsNotMissedMe() {
        List<EarnedAchievement> awards = SpecialBattleAwards.fromMiss(SpecialBattleAwards.SNIPER, "Vader", "Vader");

        assertEquals(List.of(SpecialBattleAwards.BAD_AIM), ids(awards));
    }

    @Test
    public void anotherWeaponMissEarnsNothing() {
        assertTrue(SpecialBattleAwards.fromMiss("Blaster Rifle", "Vader", "Luke").isEmpty());
        assertTrue(SpecialBattleAwards.fromMiss("Sniper & Dark Strike", "Vader", "Luke").isEmpty());
        assertTrue(SpecialBattleAwards.fromMiss(SpecialBattleAwards.SNIPER, null, "Luke").isEmpty());
    }

    @Test
    public void aSniperHitOfAnOpponentsCharacterEarnsTheyreLostForTheWeaponOwner() {
        List<EarnedAchievement> awards = SpecialBattleAwards.fromHit(SpecialBattleAwards.SNIPER, "Vader", "Vader", "Luke");

        assertEquals(1, awards.size());
        assertEquals("Vader", awards.get(0).playerId());
        assertEquals(SpecialBattleAwards.THEYRE_LOST, awards.get(0).achievementId());
        assertNull(awards.get(0).detail());
    }

    @Test
    public void sorryAboutTheMessCreditsTheWeaponOwnerWhenThatOwnerDiffers() {
        List<EarnedAchievement> awards = SpecialBattleAwards.fromHit(
                SpecialBattleAwards.SORRY_ABOUT_THE_MESS, "Luke", "Han", "Vader");

        assertEquals(List.of(SpecialBattleAwards.THEYRE_LOST), ids(awards, "Han"));
        assertTrue(ids(awards, "Luke").isEmpty());
    }

    @Test
    public void hittingYourOwnCharacterOrAnotherCardEarnsNothing() {
        assertTrue(SpecialBattleAwards.fromHit(SpecialBattleAwards.SNIPER, "Vader", "Vader", "Vader").isEmpty());
        assertTrue(SpecialBattleAwards.fromHit("Blaster Rifle", "Vader", "Vader", "Luke").isEmpty());
        assertTrue(SpecialBattleAwards.fromHit(SpecialBattleAwards.SNIPER, "Vader", "Vader", null).isEmpty());
        assertTrue(SpecialBattleAwards.fromHit(SpecialBattleAwards.SNIPER, "Vader", null, "Luke").isEmpty());
    }

    @Test
    public void maulWinningADuelEarnsBothSides() {
        List<EarnedAchievement> awards = SpecialBattleAwards.fromDuel("Darth Maul", "Maul", "Qui-Gon", true);

        assertEquals(List.of(SpecialBattleAwards.MAUL_STRIKES), ids(awards, "Maul"));
        assertEquals(List.of(SpecialBattleAwards.NO_MATCH_FOR_A_SITH), ids(awards, "Qui-Gon"));
        assertNull(awards.get(0).detail());
    }

    @Test
    public void aTitleThatContainsMaulCountsAndALightsaberCombatDoesNot() {
        List<EarnedAchievement> lord = SpecialBattleAwards.fromDuel("Lord Maul", "Maul", "Obi-Wan", true);
        assertEquals(List.of(SpecialBattleAwards.MAUL_STRIKES, SpecialBattleAwards.NO_MATCH_FOR_A_SITH), ids(lord));

        assertEquals(List.of(SpecialBattleAwards.MAUL_STRIKES), ids(SpecialBattleAwards.fromDuel("Maul", "Maul", null, true)));
        assertTrue(SpecialBattleAwards.fromDuel("Darth Maul", "Maul", "Qui-Gon", false).isEmpty());
        assertTrue(SpecialBattleAwards.fromDuel("Qui-Gon Jinn", "Qui-Gon", "Maul", true).isEmpty());
        assertTrue(SpecialBattleAwards.fromDuel(null, null, null, true).isEmpty());
    }

    private static List<String> ids(List<EarnedAchievement> awards) {
        return awards.stream().map(EarnedAchievement::achievementId).toList();
    }

    private static List<String> ids(List<EarnedAchievement> awards, String player) {
        return awards.stream().filter(award -> player.equals(award.playerId())).map(EarnedAchievement::achievementId).toList();
    }
}
