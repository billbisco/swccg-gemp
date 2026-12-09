package com.gempukku.swccgo.achievements;

import org.junit.Test;

import java.util.List;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Force group steps. */
public class ForceGroupAwardsTests {
    @Test
    public void aDrainOfSixEarnsEveryDealtAndTakenStep() {
        List<EarnedAchievement> awards = ForceGroupAwards.drain("Vader", "Luke", 6);

        assertTrue(ids(awards, "Vader").contains(ForceGroupAwards.WEAK));
        assertTrue(ids(awards, "Vader").contains(ForceGroupAwards.DONT_UNDERESTIMATE));
        assertTrue(ids(awards, "Vader").contains(ForceGroupAwards.POWER));
        assertTrue(ids(awards, "Luke").contains(ForceGroupAwards.CURSE));
        assertTrue(ids(awards, "Luke").contains(ForceGroupAwards.DISTURBANCE));
        assertTrue(ids(awards, "Luke").contains(ForceGroupAwards.SILENCED));
    }

    @Test
    public void aDrainOfTwoEarnsNone() {
        assertTrue(ForceGroupAwards.drain("Vader", "Luke", 2).isEmpty());
    }

    @Test
    public void sixLocationsEarnEveryLocationStep() {
        List<EarnedAchievement> awards = ForceGroupAwards.locations("Vader", "Luke", 6);

        assertTrue(ids(awards, "Vader").contains(ForceGroupAwards.THREE_LOCATIONS));
        assertTrue(ids(awards, "Vader").contains(ForceGroupAwards.FIVE_LOCATIONS));
        assertTrue(ids(awards, "Vader").contains(ForceGroupAwards.SIX_LOCATIONS));
        assertTrue(ids(awards, "Luke").contains(ForceGroupAwards.DRAINED_AT_THREE));
        assertTrue(ids(awards, "Luke").contains(ForceGroupAwards.DRAINED_AT_SIX));
    }

    @Test
    public void twoLocationsEarnNone() {
        assertTrue(ForceGroupAwards.locations("Vader", "Luke", 2).isEmpty());
    }

    @Test
    public void leavingABattleEarnsBothSides() {
        List<EarnedAchievement> awards = ForceGroupAwards.leftBattle("Luke", "Vader");

        assertTrue(ids(awards, "Luke").contains(ForceGroupAwards.NOT_THIS_FIGHT));
        assertTrue(ids(awards, "Vader").contains(ForceGroupAwards.THEY_SLIPPED_AWAY));
        assertFalse(ForceGroupAwards.leftBattle(null, "Vader").stream().anyMatch(a -> "Vader".equals(a.playerId()) && ForceGroupAwards.NOT_THIS_FIGHT.equals(a.achievementId())));
    }

    @Test
    public void aDisturbanceResolvesAsMillionsOfVoices() {
        List<EarnedAchievement> awards = ForceGroupAwards.insertResolved("Vader", "Luke", ForceGroupAwards.DISTURBANCE_CARD, false);

        assertTrue(ids(awards, "Vader").contains(ForceGroupAwards.MILLIONS));
        assertTrue(ForceGroupAwards.insertResolved("Vader", "Luke", "Surprise Assault", true).isEmpty());
    }

    @Test
    public void angerResolvesOnlyInTheLaterPool() {
        assertTrue(ForceGroupAwards.insertResolved("Luke", "Vader", ForceGroupAwards.ANGER_CARD, false).isEmpty());
        List<EarnedAchievement> awards = ForceGroupAwards.insertResolved("Luke", "Vader", ForceGroupAwards.ANGER_CARD, true);

        assertTrue(ids(awards, "Luke").contains(ForceGroupAwards.DARK_SIDE));
        assertTrue(ids(awards, "Vader").contains(ForceGroupAwards.CONSUME));
    }

    @Test
    public void cancelingAnInsertNamesBothPlayers() {
        assertTrue(ForceGroupAwards.insertCanceled("Luke", "Vader", false).isEmpty());
        List<EarnedAchievement> awards = ForceGroupAwards.insertCanceled("Luke", "Vader", true);

        assertTrue(ids(awards, "Luke").contains(ForceGroupAwards.LOST_IN_SHUFFLE));
        assertTrue(ids(awards, "Vader").contains(ForceGroupAwards.NEVER_FIRED));
    }

    @Test
    public void oddsAndAtrocityUseTheSourceTitle() {
        List<EarnedAchievement> odds = ForceGroupAwards.numbers("Luke", "Vader", ForceGroupAwards.ODDS_CARD);
        assertTrue(ids(odds, "Luke").contains(ForceGroupAwards.NUMBERS));
        assertTrue(ids(odds, "Vader").contains(ForceGroupAwards.POSSIBILITY));
        assertTrue(ForceGroupAwards.numbers("Luke", "Vader", "Surprise Assault").isEmpty());

        List<EarnedAchievement> lost = ForceGroupAwards.atrocity("Luke", "Vader", ForceGroupAwards.ATROCITY_CARD);
        assertTrue(ids(lost, "Luke").contains(ForceGroupAwards.ATROCITY));
        assertTrue(ids(lost, "Vader").contains(ForceGroupAwards.BROADCAST));
    }

    @Test
    public void worseNamesThePlayerWhoPlayedItAndTheOpponent() {
        assertTrue(ids(ForceGroupAwards.couldBeWorse("Luke"), "Luke").contains(ForceGroupAwards.COULD_BE_WORSE));
        List<EarnedAchievement> raised = ForceGroupAwards.itsWorse("Vader", "Luke");

        assertTrue(ids(raised, "Vader").contains(ForceGroupAwards.ITS_WORSE));
        assertTrue(ids(raised, "Luke").contains(ForceGroupAwards.IT_SOON_WAS));
        assertTrue(ForceGroupAwards.couldBeWorse(null).isEmpty());
    }

    private static List<String> ids(List<EarnedAchievement> awards, String player) {
        return awards.stream().filter(a -> player.equals(a.playerId())).map(EarnedAchievement::achievementId).toList();
    }
}
