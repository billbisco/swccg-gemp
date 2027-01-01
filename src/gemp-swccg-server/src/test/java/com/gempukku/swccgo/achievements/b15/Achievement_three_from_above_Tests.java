package com.gempukku.swccgo.achievements.b15;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Three From Above (three-from-above), Ships and places, 5 points, Generic.
 * Catalog wording: "Your starship weapons hit 3 or more starships in one battle."
 * Dark: an Imperial-Class Star Destroyer (1_302) carrying three Turbolaser Batteries (1_323) fires each at one of three
 * Light Corellian Corvettes (1_140, armor 4) at Kashyyyk (2_64): 4 + 3 - 2 = 5 hits each.
 * Light: a Mon Calamari Star Cruiser (9_79) carrying three Heavy Turbolaser Batteries (9_89) fires each at one of three
 * Imperial-Class Star Destroyers (armor 6): 4 + 4 - 1 = 7 hits each.
 * Window: two hits in one battle and the third in the next battle at Tatooine (1_127) do not earn it.
 */
public class Achievement_three_from_above_Tests {
    private static final String ID = "three-from-above";

    /** Kashyyyk: Dark's Star Destroyer with three Turbolaser Batteries against three Light Corvettes. */
    private static VirtualTableScenario darkReady() {
        var scn = B15Harness.scenario(
                Map.of("kashyyyk", "2_64", "c1", "1_140", "c2", "1_140", "c3", "1_140"),
                Map.of("destroyer", "1_302", "b1", "1_323", "b2", "1_323", "b3", "1_323"));
        scn.StartGame();
        var kashyyyk = scn.GetLSCard("kashyyyk");
        scn.MoveLocationToTable(kashyyyk);
        scn.MoveCardsToLocation(kashyyyk, scn.GetLSCard("c1"), scn.GetLSCard("c2"), scn.GetLSCard("c3"), scn.GetDSCard("destroyer"));
        scn.AttachCardsTo(scn.GetDSCard("destroyer"), scn.GetDSCard("b1"), scn.GetDSCard("b2"), scn.GetDSCard("b3"));
        return scn;
    }

    @Test
    public void ThreeTurbolaserHitsInOneBattleEarnItForDarkOnly() {
        var scn = darkReady();
        var awards = AchievementRecorder.attach(scn);
        var kashyyyk = scn.GetLSCard("kashyyyk");

        // Each shot: 4 + 3 - 2 = 5 > the Corvette's armor 4: hit. Light passes its weapons segment action between shots.
        B15Harness.darkFiresInBattle(scn, kashyyyk, scn.GetDSCard("b1"), scn.GetLSCard("c1"), 4, 3);
        scn.LSPass();
        B15Harness.darkFiresAgain(scn, scn.GetDSCard("b2"), scn.GetLSCard("c2"), 4, 3);
        awards.AssertNotEarned(scn.DS, ID);
        scn.LSPass();
        B15Harness.darkFiresAgain(scn, scn.GetDSCard("b3"), scn.GetLSCard("c3"), 4, 3);

        assertTrue(scn.GetLSCard("c1").isHit());
        assertTrue(scn.GetLSCard("c2").isHit());
        assertTrue(scn.GetLSCard("c3").isHit());
        assertEquals(1, awards.Count(scn.DS, ID));
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void ThreeHeavyTurbolaserHitsInOneBattleEarnItForLightOnly() {
        var scn = B15Harness.scenario(
                Map.of("kashyyyk", "2_64", "cruiser", "9_79", "h1", "9_89", "h2", "9_89", "h3", "9_89"),
                Map.of("d1", "1_302", "d2", "1_302", "d3", "1_302"));
        scn.StartGame();
        var kashyyyk = scn.GetLSCard("kashyyyk");
        scn.MoveLocationToTable(kashyyyk);
        scn.MoveCardsToLocation(kashyyyk, scn.GetLSCard("cruiser"), scn.GetDSCard("d1"), scn.GetDSCard("d2"), scn.GetDSCard("d3"));
        scn.AttachCardsTo(scn.GetLSCard("cruiser"), scn.GetLSCard("h1"), scn.GetLSCard("h2"), scn.GetLSCard("h3"));
        var awards = AchievementRecorder.attach(scn);

        // Each shot: 4 + 4 - 1 = 7 > the Star Destroyer's armor 6: hit. Dark passes between shots.
        B15Harness.lightFiresInBattle(scn, kashyyyk, scn.GetLSCard("h1"), scn.GetDSCard("d1"), 4, 4);
        scn.DSPass();
        B15Harness.lightFiresAgain(scn, scn.GetLSCard("h2"), scn.GetDSCard("d2"), 4, 4);
        scn.DSPass();
        B15Harness.lightFiresAgain(scn, scn.GetLSCard("h3"), scn.GetDSCard("d3"), 4, 4);

        assertTrue(scn.GetDSCard("d1").isHit());
        assertTrue(scn.GetDSCard("d2").isHit());
        assertTrue(scn.GetDSCard("d3").isHit());
        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void TwoHitsInOneBattleAndOneInTheNextEarnNothing() {
        var scn = B15Harness.scenario(
                Map.of("kashyyyk", "2_64", "tatooine", "1_127", "c1", "1_140", "c2", "1_140", "c3", "1_140"),
                Map.of("d1", "1_302", "d2", "1_302", "d3", "1_302", "b1", "1_323", "b2", "1_323", "b3", "1_323"));
        scn.StartGame();
        var kashyyyk = scn.GetLSCard("kashyyyk");
        var tatooine = scn.GetLSCard("tatooine");
        scn.MoveLocationToTable(kashyyyk);
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(kashyyyk, scn.GetLSCard("c1"), scn.GetLSCard("c2"), scn.GetDSCard("d1"), scn.GetDSCard("d2"));
        scn.MoveCardsToLocation(tatooine, scn.GetLSCard("c3"), scn.GetDSCard("d3"));
        scn.AttachCardsTo(scn.GetDSCard("d1"), scn.GetDSCard("b1"), scn.GetDSCard("b2"));
        scn.AttachCardsTo(scn.GetDSCard("d3"), scn.GetDSCard("b3"));
        var awards = AchievementRecorder.attach(scn);

        // Battle at Kashyyyk: two hits (4 + 3 - 2 = 5 > 4 each).
        B15Harness.darkFiresInBattle(scn, kashyyyk, scn.GetDSCard("b1"), scn.GetLSCard("c1"), 4, 3);
        scn.LSPass();
        B15Harness.darkFiresAgain(scn, scn.GetDSCard("b2"), scn.GetLSCard("c2"), 4, 3);
        // No battle destiny: power 16 against 10, so Light owes 6. Light forfeits the hit Corvettes (forfeit 8 each).
        scn.SkipToDamageSegment(false);
        assertTrue(scn.DSWonBattle());
        assertEquals(6, scn.GetUnpaidLSBattleDamage());
        scn.LSChooseCard(scn.GetLSCard("c1"));
        scn.PassAllResponses();
        scn.LSExpectDecision("Choose a card from battle to forfeit");
        scn.LSChooseCard(scn.GetLSCard("c2"));
        scn.PassAllResponses();
        assertFalse(scn.IsActiveBattle());
        // Battle at Tatooine: the third hit.
        scn.LSPass();
        scn.DSInitiateBattle(tatooine);
        B15Harness.darkFiresAgain(scn, scn.GetDSCard("b3"), scn.GetLSCard("c3"), 4, 3);

        assertTrue(scn.GetLSCard("c3").isHit());
        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void ThreeFromAboveCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Three From Above", row.name());
        assertEquals("Your starship weapons hit 3 or more starships in one battle.", row.description());
        assertEquals(5, row.points());
        assertEquals("Capital Ships & Space", row.group());
        assertEquals("Generic", row.side());
    }
}
