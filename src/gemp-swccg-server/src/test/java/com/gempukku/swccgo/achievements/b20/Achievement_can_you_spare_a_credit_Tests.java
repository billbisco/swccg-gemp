package com.gempukku.swccgo.achievements.b20;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Can You Spare A Credit? (can-you-spare-a-credit), Force, 3 points, Generic.
 * Catalog wording: "You use Force from an opponent's Force Pile with If The Trace Was Correct or Beggar."
 * Changed by Bill 21 Dec 2026: the wording names only Beggar; the Beggar &amp; Revolution combo card still counts as Beggar.
 * <p>
 * Played with real cards in CreditTable: Light's Beggar on Tatooine: Marketplace, or Dark's If The Trace Was Correct
 * while Maul escorts Padme Naberrie. With an empty Force Pile, a deploy cost of 1 is paid from the opponent's Force
 * Pile.
 */
public class Achievement_can_you_spare_a_credit_Tests {
    private static final String ID = "can-you-spare-a-credit";

    @Test
    public void CanYouSpareACreditCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Can You Spare A Credit?", row.name());
        assertEquals("You use Force from an opponent's Force Pile with If The Trace Was Correct or Beggar.", row.description());
        assertEquals(3, row.points());
        assertEquals("Force", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void LightUsingDarksForceWithBeggarEarnsItForLightOnly() {
        var scn = CreditTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        CreditTable.beggarReady(scn);

        CreditTable.lightDeploysWithDarksForce(scn);

        awards.AssertEarned(scn.LS, ID);
        assertEquals("Beggar", awards.Detail(scn.LS, ID));
        awards.AssertNotEarned(scn.DS, ID);
        assertEquals(1, awards.Count(scn.LS, ID));
    }

    @Test
    public void DarkUsingLightsForceWithIfTheTraceWasCorrectEarnsItForDarkOnly() {
        var scn = CreditTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        CreditTable.traceReady(scn);

        CreditTable.darkDeploysWithLightsForce(scn);

        awards.AssertEarned(scn.DS, ID);
        assertEquals("If The Trace Was Correct", awards.Detail(scn.DS, ID));
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void PayingWithYourOwnForceWhileBeggarIsOnTableDoesNotEarnIt() {
        var scn = CreditTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        CreditTable.beggarReady(scn);

        CreditTable.lightDeploysWithItsOwnForce(scn);

        awards.AssertNobodyEarned(ID);
    }
}
