package com.gempukku.swccgo.achievements.b28;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

/**
 * Guards Of The Senate (guards-of-the-senate), People, 3 points, Generic.
 * Catalog wording: "You are in a senate majority while 2 or more of your Coruscant Guards are at Galactic Senate."
 * <p>
 * One senator and one Coruscant Guard wait at Coruscant: Galactic Senate; a second Coruscant Guard is deployed there
 * (see {@link SenateGuards}). A lone senator holds the majority: the other side has no politics there.
 */
public class Achievement_guards_of_the_senate_Tests {
    private static final String ID = "guards-of-the-senate";

    @Test
    public void GuardsOfTheSenateCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Guards Of The Senate", row.name());
        assertEquals("You are in a senate majority while 2 or more of your Coruscant Guards are at Galactic Senate.", row.description());
        assertEquals(3, row.points());
        assertEquals("Professions & Droids", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void SecondDarkCoruscantGuardWithAksMoeHoldingTheMajorityEarnsItForDarkOnly() {
        var scn = SenateGuards.table();
        var senate = scn.GetDSCard("senate");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveLocationToTable(senate);
        scn.MoveCardsToLocation(senate, scn.GetDSCard("senator"), scn.GetDSCard("guard1"));

        B28Table.darkDeploys(scn, scn.GetDSCard("guard2"), senate, 4);

        assertEquals(scn.DS, SenateGuards.majority(scn));
        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void SecondLightCoruscantGuardWithTendauBendonHoldingTheMajorityEarnsItForLightOnly() {
        var scn = SenateGuards.table();
        var senate = scn.GetDSCard("senate");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveLocationToTable(senate);
        scn.MoveCardsToLocation(senate, scn.GetLSCard("senator"), scn.GetLSCard("guard1"));

        B28Table.lightDeploys(scn, scn.GetLSCard("guard2"), senate, 4);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void TwoCoruscantGuardsWithoutASenatorDoNotEarnIt() {
        var scn = SenateGuards.table();
        var senate = scn.GetDSCard("senate");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveLocationToTable(senate);
        scn.MoveCardsToLocation(senate, scn.GetDSCard("guard1"));

        // No politics on either side: nobody has the majority.
        B28Table.darkDeploys(scn, scn.GetDSCard("guard2"), senate, 4);

        assertNull(SenateGuards.majority(scn));
        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void TwoCoruscantGuardsWhileTheOtherSideHoldsTheMajorityDoNotEarnIt() {
        var scn = SenateGuards.table();
        var senate = scn.GetDSCard("senate");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveLocationToTable(senate);
        scn.MoveCardsToLocation(senate, scn.GetLSCard("senator"), scn.GetDSCard("guard1"));

        B28Table.darkDeploys(scn, scn.GetDSCard("guard2"), senate, 4);

        assertEquals(scn.LS, SenateGuards.majority(scn));
        awards.AssertNobodyEarned(ID);
    }
}
