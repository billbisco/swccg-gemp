package com.gempukku.swccgo.achievements;

import org.junit.Test;

import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/** swccg-guild/work#1447: a finished two-human game stores silver or gold, once. */
public class AchievementGrantTests {
    private static final Set<String> KNOWN = Set.of("test-got-him");
    private static final Map<String, Integer> ACCOUNTS = Map.of("Luke", 10, "Vader", 20);

    private static List<EarnedAchievement> gotHim() {
        return List.of(new EarnedAchievement("Luke", "test-got-him", "30"));
    }

    @Test
    public void casualGameStoresSilverWithNoEvent() {
        List<AchievementAward> awards = AchievementGrants.decide(10, 20, "", "", 7, 1000L, gotHim(), ACCOUNTS, KNOWN);

        assertEquals(1, awards.size());
        AchievementAward award = awards.get(0);
        assertEquals(10, award.playerId());
        assertEquals("test-got-him", award.achievementId());
        assertEquals(7, award.gameId());
        assertNull(award.eventKey());
        assertEquals(AchievementGrants.SILVER, award.metal());
        assertEquals("30", award.detail());
    }

    @Test
    public void casualHallLabelStaysSilver() {
        List<AchievementAward> awards = AchievementGrants.decide(10, 20, "Casual", "", 7, 1000L, gotHim(), ACCOUNTS, KNOWN);

        assertNull(awards.get(0).eventKey());
        assertEquals(AchievementGrants.SILVER, awards.get(0).metal());
        assertEquals(AchievementGrants.SILVER, AchievementGrants.metal("Casual (Private)", null));
        assertEquals(AchievementGrants.SILVER, AchievementGrants.metal("Playtesting", null));
    }

    @Test
    public void tournamentGameStoresGold() {
        List<AchievementAward> awards = AchievementGrants.decide(10, 20, "Mega", "", 8, 1000L, gotHim(), ACCOUNTS, KNOWN);

        assertEquals(AchievementGrants.GOLD, awards.get(0).metal());
        assertEquals("Mega", awards.get(0).eventKey());
    }

    @Test
    public void leagueGameStoresGoldWhenTheTournamentNameIsBlank() {
        List<AchievementAward> awards = AchievementGrants.decide(10, 20, "", "premieres", 9, 1000L, gotHim(), ACCOUNTS, KNOWN);

        assertEquals(AchievementGrants.GOLD, awards.get(0).metal());
        assertEquals("premieres", awards.get(0).eventKey());
    }

    @Test
    public void savingTheSameGameAgainDoesNotAddARow() {
        MemoryAchievementAwardDAO dao = new MemoryAchievementAwardDAO();
        List<AchievementAward> awards = AchievementGrants.decide(10, 20, "", "", 7, 1000L, gotHim(), ACCOUNTS, KNOWN);
        dao.insertIgnore(awards);
        dao.insertIgnore(awards);

        assertEquals(1, dao.rows().size());
    }

    @Test
    public void aLaterCasualEarnDoesNotWipeGold() {
        AchievementAward gold = new AchievementAward(10, "test-got-him", 1, "Mega", AchievementGrants.GOLD, "30", 1L);
        AchievementAward silver = new AchievementAward(10, "test-got-him", 2, null, AchievementGrants.SILVER, "30", 2L);

        assertEquals(AchievementGrants.GOLD, AchievementGrants.bestMetal(List.of(gold, silver)));
        assertEquals(AchievementGrants.GOLD, AchievementGrants.bestMetal(List.of(silver, gold)));
    }

    @Test
    public void botOrGuestGameStoresNothing() {
        assertTrue(AchievementGrants.decide(null, 20, "", "", 7, 1000L, gotHim(), ACCOUNTS, KNOWN).isEmpty());
        assertTrue(AchievementGrants.decide(10, null, "Mega", "", 7, 1000L, gotHim(), ACCOUNTS, KNOWN).isEmpty());
    }

    @Test
    public void theSameAccountOnBothSeatsStoresNothing() {
        assertTrue(AchievementGrants.decide(10, 10, "", "", 7, 1000L, gotHim(), ACCOUNTS, KNOWN).isEmpty());
    }

    @Test
    public void anUnknownAchievementIsDropped() {
        List<EarnedAchievement> earned = List.of(new EarnedAchievement("Luke", "not-in-the-catalog", "1"));

        assertTrue(AchievementGrants.decide(10, 20, "", "", 7, 1000L, earned, ACCOUNTS, KNOWN).isEmpty());
    }

    @Test
    public void theCatalogLoadsTheTestAward() {
        assertTrue(AchievementCatalog.ids().contains("test-got-him"));
    }
}
