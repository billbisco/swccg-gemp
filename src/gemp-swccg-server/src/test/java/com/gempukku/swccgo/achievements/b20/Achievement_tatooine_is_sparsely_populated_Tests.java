package com.gempukku.swccgo.achievements.b20;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Tatooine Is Sparsely Populated (tatooine-is-sparsely-populated), Force, 1 points, Generic.
 * Catalog wording: "An opponent uses Force from your Force Pile."
 * <p>
 * Played with real cards in CreditTable: Light's Beggar on Tatooine: Marketplace, or Dark's If The Trace Was Correct
 * while Maul escorts Padme Naberrie. With an empty Force Pile, a deploy cost of 1 is paid from the opponent's Force
 * Pile.
 * The player whose Force is used earns it.
 */
public class Achievement_tatooine_is_sparsely_populated_Tests {
    private static final String ID = "tatooine-is-sparsely-populated";

    @Test
    public void TatooineIsSparselyPopulatedCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Tatooine Is Sparsely Populated", row.name());
        assertEquals("An opponent uses Force from your Force Pile.", row.description());
        assertEquals(1, row.points());
        assertEquals("Force", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void LightUsingDarksForceWithBeggarEarnsItForDarkOnly() {
        var scn = CreditTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        CreditTable.beggarReady(scn);

        CreditTable.lightDeploysWithDarksForce(scn);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
        assertEquals(1, awards.Count(scn.DS, ID));
    }

    @Test
    public void DarkUsingLightsForceWithIfTheTraceWasCorrectEarnsItForLightOnly() {
        var scn = CreditTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        CreditTable.traceReady(scn);

        CreditTable.darkDeploysWithLightsForce(scn);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void LightPayingWithItsOwnForceWhileBeggarIsOnTableDoesNotEarnIt() {
        var scn = CreditTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        CreditTable.beggarReady(scn);

        CreditTable.lightDeploysWithItsOwnForce(scn);

        awards.AssertNobodyEarned(ID);
    }
}
