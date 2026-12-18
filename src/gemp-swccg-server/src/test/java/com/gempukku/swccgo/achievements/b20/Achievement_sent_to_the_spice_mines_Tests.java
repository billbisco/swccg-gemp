package com.gempukku.swccgo.achievements.b20;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Sent To The Spice Mines (sent-to-the-spice-mines), Force, 3 points, Dark Side.
 * Catalog wording: "Your Spice Mines Of Kessel retrieves Force."
 * <p>
 * Played with real cards in SpiceMinesTable: a Stormtrooper escorts a captive Rebel Trooper aboard Vader's Personal
 * Shuttle from Tatooine to Kessel, where Spice Mines Of Kessel targets them.
 */
public class Achievement_sent_to_the_spice_mines_Tests {
    private static final String ID = "sent-to-the-spice-mines";

    @Test
    public void SentToTheSpiceMinesCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Sent To The Spice Mines", row.name());
        assertEquals("Your Spice Mines Of Kessel retrieves Force.", row.description());
        assertEquals(3, row.points());
        assertEquals("Force", row.group());
        assertEquals("Dark Side", row.side());
    }

    @Test
    public void TheEscortReachingKesselEarnsItForDarkOnly() {
        var scn = SpiceMinesTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        SpiceMinesTable.deploySpiceMines(scn);
        awards.AssertNobodyEarned(ID);

        SpiceMinesTable.reachKessel(scn);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
        assertEquals(1, awards.Count(scn.DS, ID));
    }

    @Test
    public void TheEscortStayingAtTatooineDoesNotEarnIt() {
        var scn = SpiceMinesTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        SpiceMinesTable.deploySpiceMines(scn);
        scn.SkipToLSTurn();

        // Nothing has reached Kessel: the 5 cards are still in Dark's Lost Pile.
        assertEquals(5, scn.GetDSLostPileCount());
        awards.AssertNobodyEarned(ID);
    }
}
