package com.gempukku.swccgo.achievements.battle;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.achievements.FormatLadder;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

/**
 * Got Him! (got-him), Battle group, 1 point.
 * Catalog wording: "You do 10 or more battle damage in one battle."
 * <p>
 * Every earn here is a real battle: real characters at a real site, battle initiated through the action,
 * no battle destiny, damage paid through the payment prompts. Power decides the damage, so each test
 * names the powers that make the total.
 */
public class Achievement_got_him_Tests {
    private static final String ID = "got-him";

    /**
     * Dark: Kitik Keed'kak (power 8) and DS-61-3 (power 3).
     * Light: Leesub Sirln (power 1), Obi-Wan Kenobi (power 5), Luke Skywalker (power 3), Leia Organa (power 3).
     * Dark: Labria (power 1), DS-61-2 (power 2).
     */
    private VirtualTableScenario GetScenario(String format) {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("leesub", "1_016");
                    put("obiwan", "1_021");
                    put("luke", "1_019");
                    put("leia", "1_017");
                }},
                new HashMap<>() {{
                    put("kitik", "1_183");
                    put("ds613", "1_174");
                    put("ds612", "1_173");
                    put("labria", "1_184");
                }},
                20,
                20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                format
        );
    }

    @Test
    public void GotHimCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Got Him!", row.name());
        assertEquals("You do 10 or more battle damage in one battle.", row.description());
        assertEquals(1, row.points());
        assertEquals("Battle", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void TenBattleDamageByDarkSideEarnsGotHimForDarkSideOnly() {
        var scn = GetScenario(FormatLadder.CLOUD_CITY);
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        // 8 + 3 = 11 against 1: Light owes exactly 10.
        scn.MoveCardsToLocation(site, scn.GetDSCard("kitik"), scn.GetDSCard("ds613"), scn.GetLSCard("leesub"));
        scn.DSActivateForceCheat(2);

        darkBattlesAndLightPays(scn, site, 10);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void NineBattleDamageDoesNotEarnGotHim() {
        var scn = GetScenario(FormatLadder.CLOUD_CITY);
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        // 8 + 2 = 10 against 1: Light owes 9, one short.
        scn.MoveCardsToLocation(site, scn.GetDSCard("kitik"), scn.GetDSCard("ds612"), scn.GetLSCard("leesub"));
        scn.DSActivateForceCheat(2);

        darkBattlesAndLightPays(scn, site, 9);

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void TenBattleDamageByLightSideEarnsGotHimForLightSideOnly() {
        var scn = GetScenario(FormatLadder.CLOUD_CITY);
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        // 5 + 3 + 3 = 11 against 1: Dark owes exactly 10.
        scn.MoveCardsToLocation(site, scn.GetLSCard("obiwan"), scn.GetLSCard("luke"), scn.GetLSCard("leia"),
                scn.GetDSCard("labria"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSActivateForceCheat(2);

        scn.LSInitiateBattle(site);
        scn.SkipToDamageSegment(false);
        assertEquals(10, scn.GetUnpaidDSBattleDamage());
        scn.DSPayRemainingBattleDamageFromReserveDeck();
        scn.PassAllResponses();
        assertFalse(scn.IsActiveBattle());

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void PayingTheDamageByForfeitingStillEarnsGotHim() {
        var scn = GetScenario(FormatLadder.CLOUD_CITY);
        var site = scn.GetDSStartingLocation();
        var leesub = scn.GetLSCard("leesub");

        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetDSCard("kitik"), scn.GetDSCard("ds613"), leesub);
        scn.DSActivateForceCheat(2);
        scn.SkipToPhase(Phase.BATTLE);

        scn.DSInitiateBattle(site);
        scn.SkipToDamageSegment(false);
        assertEquals(10, scn.GetUnpaidLSBattleDamage());
        scn.LSPayBattleDamageFromCardInPlay(leesub);
        scn.LSPayRemainingBattleDamageFromReserveDeck();
        scn.PassAllResponses();
        assertFalse(scn.IsActiveBattle());

        awards.AssertEarned(scn.DS, ID);
    }

    @Test
    public void TwoBattlesOfTenEachEarnGotHimInEachBattle() {
        var scn = GetScenario(FormatLadder.CLOUD_CITY);
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetDSCard("kitik"), scn.GetDSCard("ds613"), scn.GetLSCard("leesub"));
        scn.DSActivateForceCheat(2);
        darkBattlesAndLightPays(scn, site, 10);

        // Next Dark turn, Leesub is still there (the damage came from the Reserve Deck): a second battle of 10.
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSActivateForceCheat(2);
        // 8 + 3 = 11 against 1: Light owes 10 again.
        scn.DSInitiateBattle(site);
        scn.SkipToDamageSegment(false);
        assertEquals(10, scn.GetUnpaidLSBattleDamage());
        scn.LSPayRemainingBattleDamageFromReserveDeck();
        scn.PassAllResponses();

        // The watcher reports each battle. The mediator keeps one award per game, so the board still shows one.
        assertEquals(2, awards.Count(scn.DS, ID));
    }

    @Test
    public void OpenFormatEarnsItToo() {
        var scn = GetScenario(VirtualTableScenario.Open);
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetDSCard("kitik"), scn.GetDSCard("ds613"), scn.GetLSCard("leesub"));
        scn.DSActivateForceCheat(2);

        darkBattlesAndLightPays(scn, site, 10);

        // Every format earns every achievement; Open is the scenario default.
        awards.AssertEarned(scn.DS, ID);
    }

    /** Dark initiates at {@code site} in its battle phase, nobody draws destiny, Light pays from Reserve Deck. */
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
