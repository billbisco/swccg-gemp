package com.gempukku.swccgo.watch;

import com.gempukku.swccgo.achievements.BattleAchievementWatcher;
import com.gempukku.swccgo.achievements.BattleDamageAwards;
import com.gempukku.swccgo.achievements.FormatLadder;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.SwccgGame;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

/**
 * The 30 battle-damage scenario on a VirtualTableScenario.
 * The live Test seat runs this same {@link BattleDamage30Scenario#deal}.
 */
public class ThirtyBattleDamageScenarioTests {
    @Test
    public void NineBattleDamageEarnsNoDamageStep() {
        assertEquals(List.of(), damageSteps(9f));
    }

    @Test
    public void TenBattleDamageEarnsOnlyGotHim() {
        assertEquals(List.of(BattleDamageAwards.GOT_HIM), damageSteps(10f));
    }

    @Test
    public void TwentyBattleDamageEarnsGotHimAndIHaveYouNow() {
        assertEquals(List.of(BattleDamageAwards.GOT_HIM, BattleDamageAwards.I_HAVE_YOU_NOW), damageSteps(20f));
    }

    @Test
    public void ThirtyBattleDamageEarnsGotHimThenIHaveYouNowThenIntensify() {
        assertEquals(List.of(
                BattleDamageAwards.GOT_HIM,
                BattleDamageAwards.I_HAVE_YOU_NOW,
                BattleDamageAwards.INTENSIFY), damageSteps(30f));
    }

    private static List<String> damageSteps(float damage) {
        VirtualTableScenario scn = new VirtualTableScenario(new HashMap<>(), new HashMap<>(), 10, 10,
                StartingSetup.LSStartingLocation("5_079"),
                StartingSetup.DSStartingLocation("1_282"),
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                FormatLadder.CLOUD_CITY);
        scn.StartGame();
        SwccgGame game = scn.game();
        assertFalse(game.getGameState().getTopLocations().isEmpty());

        String dealer = game.getDarkPlayer();
        List<String> dealt = new ArrayList<>();
        game.setAchievementListener(new BattleAchievementWatcher((playerId, achievementId, detail) -> {
            if (dealer.equals(playerId))
                dealt.add(achievementId);
        }));

        BattleDamage30Scenario.deal(game, dealer, damage);

        List<String> steps = new ArrayList<>();
        for (String id : dealt) {
            if (BattleDamageAwards.GOT_HIM.equals(id)
                    || BattleDamageAwards.I_HAVE_YOU_NOW.equals(id)
                    || BattleDamageAwards.INTENSIFY.equals(id))
                steps.add(id);
        }
        return steps;
    }
}
