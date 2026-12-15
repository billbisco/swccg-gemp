package com.gempukku.swccgo.achievements.battle;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

/**
 * I Have You Now (i-have-you-now), Battle group, 3 points.
 * Catalog wording: "You do 20 or more battle damage in one battle."
 * <p>
 * Power at one site, no battle destiny, damage paid from the Reserve Deck.
 * Dark 21 against 1 is 20. Light 21 against 1 is 20. One less power is 19.
 */
public class Achievement_i_have_you_now_Tests {
    private static final String ID = "i-have-you-now";

    /**
     * Dark: Kitik 8, Vader 6, Tarkin 4, Motti 3, DS-61-2 2.
     * Light: Obi-Wan 5, Luke 3, Leia 3, Han 3, Biggs 2, Dutch 2, Dodonna 2, Momaw 1.
     * Victims: Leesub 1 and Labria 1.
     */
    private VirtualTableScenario scenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("leesub", "1_016");
                    put("obiwan", "1_021");
                    put("luke", "1_019");
                    put("leia", "1_017");
                    put("han", "1_011");
                    put("biggs", "1_003");
                    put("dutch", "1_008");
                    put("dodonna", "1_010");
                    put("momaw", "1_020");
                }},
                new HashMap<>() {{
                    put("kitik", "1_183");
                    put("vader", "1_168");
                    put("tarkin", "1_179");
                    put("motti", "1_164");
                    put("ds612", "1_173");
                    put("labria", "1_184");
                }},
                50, 50,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void IHaveYouNowCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("I Have You Now", row.name());
        assertEquals("You do 20 or more battle damage in one battle.", row.description());
        assertEquals(3, row.points());
        assertEquals("Battle", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void TwentyBattleDamageByDarkSideEarnsItForDarkSideOnly() {
        var scn = scenario();
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        // 8 + 6 + 4 + 3 = 21 against 1: Light owes exactly 20.
        scn.MoveCardsToLocation(site, scn.GetDSCard("kitik"), scn.GetDSCard("vader"), scn.GetDSCard("tarkin"),
                scn.GetDSCard("motti"), scn.GetLSCard("leesub"));
        scn.DSActivateForceCheat(1);

        darkBattlesAndLightPays(scn, site, 20);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void NineteenBattleDamageDoesNotEarnIt() {
        var scn = scenario();
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        // 8 + 6 + 4 + 2 = 20 against 1: Light owes 19, one short.
        scn.MoveCardsToLocation(site, scn.GetDSCard("kitik"), scn.GetDSCard("vader"), scn.GetDSCard("tarkin"),
                scn.GetDSCard("ds612"), scn.GetLSCard("leesub"));
        scn.DSActivateForceCheat(1);

        darkBattlesAndLightPays(scn, site, 19);

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void TwentyBattleDamageByLightSideEarnsItForLightSideOnly() {
        var scn = scenario();
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        // 5 + 3 + 3 + 3 + 2 + 2 + 2 + 1 = 21 against 1: Dark owes exactly 20.
        scn.MoveCardsToLocation(site, scn.GetLSCard("obiwan"), scn.GetLSCard("luke"), scn.GetLSCard("leia"),
                scn.GetLSCard("han"), scn.GetLSCard("biggs"), scn.GetLSCard("dutch"), scn.GetLSCard("dodonna"),
                scn.GetLSCard("momaw"), scn.GetDSCard("labria"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSActivateForceCheat(1);

        scn.LSInitiateBattle(site);
        scn.SkipToDamageSegment(false);
        assertEquals(20, scn.GetUnpaidDSBattleDamage());
        scn.DSPayRemainingBattleDamageFromReserveDeck();
        scn.PassAllResponses();
        assertFalse(scn.IsActiveBattle());

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void TwoBattlesOfTwentyEachAreReportedOncePerBattle() {
        var scn = scenario();
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetDSCard("kitik"), scn.GetDSCard("vader"), scn.GetDSCard("tarkin"),
                scn.GetDSCard("motti"), scn.GetLSCard("leesub"));
        scn.DSActivateForceCheat(1);
        darkBattlesAndLightPays(scn, site, 20);

        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSActivateForceCheat(1);
        // Same 21 against 1. The damage came from the Reserve Deck, so Leesub is still there.
        scn.DSInitiateBattle(site);
        scn.SkipToDamageSegment(false);
        assertEquals(20, scn.GetUnpaidLSBattleDamage());
        scn.LSPayRemainingBattleDamageFromReserveDeck();
        scn.PassAllResponses();

        assertEquals(2, awards.Count(scn.DS, ID));
        awards.AssertNotEarned(scn.LS, ID);
    }

    private static void darkBattlesAndLightPays(VirtualTableScenario scn, com.gempukku.swccgo.game.PhysicalCardImpl site, int expectedDamage) {
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.SkipToDamageSegment(false);
        assertEquals(expectedDamage, scn.GetUnpaidLSBattleDamage());
        scn.LSPayRemainingBattleDamageFromReserveDeck();
        scn.PassAllResponses();
        assertFalse(scn.IsActiveBattle());
    }
}
