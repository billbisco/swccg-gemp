package com.gempukku.swccgo.achievements;

import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.state.actions.DefaultActionsEnvironment;
import com.gempukku.swccgo.logic.timing.EffectResult;
import com.gempukku.swccgo.logic.timing.results.BattleEndedResult;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/** swccg-guild/work#1578 */
public class BattleDetectorTests {
    @Test
    public void thirtyDamageEarnsEveryDealtAndTakenStep() {
        List<EarnedAchievement> awards = BattleDamageAwards.from("Vader", "Luke", 0f, 30f);

        assertTrue(ids(awards, "Vader").contains(BattleDamageAwards.GOT_HIM));
        assertTrue(ids(awards, "Vader").contains(BattleDamageAwards.I_HAVE_YOU_NOW));
        assertTrue(ids(awards, "Vader").contains(BattleDamageAwards.INTENSIFY));
        assertTrue(ids(awards, "Luke").contains(BattleDamageAwards.IM_HIT));
        assertTrue(ids(awards, "Luke").contains(BattleDamageAwards.CANT_SHAKE));
        assertTrue(ids(awards, "Luke").contains(BattleDamageAwards.PROBLEM));
    }

    @Test
    public void nineDamageEarnsNothing() {
        assertTrue(BattleDamageAwards.from("Vader", "Luke", 9f, 0f).isEmpty());
    }

    @Test
    public void fiveDrawsEarnTheLowerDestinyStepsAndASevenEarnsBothPlayers() {
        List<EarnedAchievement> awards = BattleDestinyAwards.from("Luke", "Vader", 5, List.of(7f, 2f), 2, List.of(3f));

        assertTrue(ids(awards, "Luke").contains(BattleDestinyAwards.DONT_GET_COCKY));
        assertTrue(ids(awards, "Luke").contains(BattleDestinyAwards.FORCE_IS_STRONG));
        assertTrue(ids(awards, "Luke").contains(BattleDestinyAwards.MOST_IMPRESSIVE));
        assertTrue(ids(awards, "Luke").contains(BattleDestinyAwards.SEVEN));
        assertTrue(ids(awards, "Vader").contains(BattleDestinyAwards.THEIR_SEVEN));
        assertFalse(ids(awards, "Vader").contains(BattleDestinyAwards.DONT_GET_COCKY));
    }

    @Test
    public void twoDrawsEarnNoCountRow() {
        assertTrue(BattleDestinyAwards.from("Luke", "Vader", 2, List.of(4f, 4f), 1, List.of(1f)).isEmpty());
    }

    @Test
    public void theFourthBattleEarnsThreeAndFour() {
        List<EarnedAchievement> awards = BattlesStartedAwards.from("Luke", 4);

        assertEquals(2, awards.size());
        assertTrue(ids(awards, "Luke").contains(BattlesStartedAwards.THREE));
        assertTrue(ids(awards, "Luke").contains(BattlesStartedAwards.FOUR));
    }

    @Test
    public void theSecondBattleEarnsNeither() {
        assertTrue(BattlesStartedAwards.from("Luke", 2).isEmpty());
    }

    @Test
    public void everyFormatAllowsEveryRow() {
        assertTrue(FormatLadder.allows(FormatLadder.CLOUD_CITY, FormatLadder.REFLECTIONS_GOLD));
        assertTrue(FormatLadder.allows("open", FormatLadder.CLOUD_CITY));
        assertTrue(FormatLadder.allows(null, FormatLadder.DEATH_STAR_II));
        assertTrue(FormatLadder.isLadderFormat(FormatLadder.JPSD));
        assertFalse(FormatLadder.isLadderFormat("open"));
    }

    @Test
    public void aMarginOfFiveEarnsTheBlowoutAndATieEarnsNothing() {
        List<EarnedAchievement> blowout = LightsaberAwards.from("Luke", "Maul", 12f, 4f, true);
        assertTrue(ids(blowout, "Luke").contains(LightsaberAwards.HIGHER));
        assertTrue(ids(blowout, "Luke").contains(LightsaberAwards.DIFFERENCE_IS_5));
        assertTrue(ids(blowout, "Maul").contains(LightsaberAwards.LOWEST));
        List<EarnedAchievement> survived = LightsaberAwards.from("Luke", "Maul", 12f, 4f, false);
        assertTrue(ids(survived, "Luke").contains(LightsaberAwards.HIGHER));
        assertFalse(ids(survived, "Luke").contains(LightsaberAwards.DIFFERENCE_IS_5));
        assertTrue(ids(survived, "Maul").contains(LightsaberAwards.LOWEST));
        assertTrue(LightsaberAwards.from(null, null, 0f, 0f, true).isEmpty());
    }

    @Test
    public void deathStarGoesToThePlayerWhoFiredAndTheOwner() {
        List<EarnedAchievement> awards = DeathStarAwards.from("Luke", "Vader", true, false, "Attack Run");

        assertTrue(ids(awards, "Luke").contains(DeathStarAwards.GREAT_SHOT));
        assertTrue(ids(awards, "Vader").contains(DeathStarAwards.OUR_MOMENT));
        assertFalse(ids(awards, "Luke").contains(DeathStarAwards.YEE_HAAA));
    }

    @Test
    public void deathStarIIYeeHaaaRequiresThatThingsOperational() {
        List<EarnedAchievement> plain = DeathStarAwards.from("Luke", "Vader", false, true, "Attack Run");
        assertTrue(ids(plain, "Vader").contains(DeathStarAwards.FULLY_ARMED));
        assertFalse(ids(plain, "Luke").contains(DeathStarAwards.YEE_HAAA));

        List<EarnedAchievement> operational = DeathStarAwards.from("Luke", "Vader", false, true, DeathStarAwards.THAT_THINGS_OPERATIONAL);
        assertTrue(ids(operational, "Luke").contains(DeathStarAwards.YEE_HAAA));
    }

    @Test
    public void hothIsNotTheDeathStar() {
        assertTrue(DeathStarAwards.from("Vader", "Luke", false, false, "Commence Primary Ignition").isEmpty());
    }

    @Test
    public void aThrowingListenerStillQueuesTheResult() {
        SwccgGame game = mock(SwccgGame.class);
        when(game.getAchievementListener()).thenReturn((ignoredGame, ignoredResult) -> {
            throw new RuntimeException("detector failed");
        });
        DefaultActionsEnvironment environment = new DefaultActionsEnvironment(game, null);
        EffectResult result = mock(BattleEndedResult.class);
        when(result.getType()).thenReturn(EffectResult.Type.BATTLE_ENDED);

        environment.emitEffectResult(result);

        assertTrue(environment.consumeEffectResults().contains(result));
    }

    private static List<String> ids(List<EarnedAchievement> awards, String player) {
        return awards.stream().filter(award -> player.equals(award.playerId())).map(EarnedAchievement::achievementId).toList();
    }
}
