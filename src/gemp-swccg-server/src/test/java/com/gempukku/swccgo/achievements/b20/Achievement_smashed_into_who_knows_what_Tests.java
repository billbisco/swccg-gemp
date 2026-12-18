package com.gempukku.swccgo.achievements.b20;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Smashed Into Who-Knows-What (smashed-into-who-knows-what), Force, 1 points, Light Side.
 * Catalog wording: "Your captive is lost to an opponent's Spice Mines Of Kessel."
 * <p>
 * Played with real cards in SpiceMinesTable: a Stormtrooper escorts a captive Rebel Trooper aboard Vader's Personal
 * Shuttle from Tatooine to Kessel, where Spice Mines Of Kessel targets them.
 * The captive's owner (Light) earns it.
 */
public class Achievement_smashed_into_who_knows_what_Tests {
    private static final String ID = "smashed-into-who-knows-what";

    @Test
    public void SmashedIntoWhoKnowsWhatCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Smashed Into Who-Knows-What", row.name());
        assertEquals("Your captive is lost to an opponent's Spice Mines Of Kessel.", row.description());
        assertEquals(1, row.points());
        assertEquals("Force", row.group());
        assertEquals("Light Side", row.side());
    }

    @Test
    public void YourCaptiveLostAtKesselEarnsItForLightOnly() {
        var scn = SpiceMinesTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        SpiceMinesTable.deploySpiceMines(scn);

        SpiceMinesTable.reachKessel(scn);

        awards.AssertEarned(scn.LS, ID);
        assertEquals("Rebel Trooper", awards.Detail(scn.LS, ID));
        awards.AssertNotEarned(scn.DS, ID);
        assertEquals(1, awards.Count(scn.LS, ID));
    }

    @Test
    public void TheCaptiveStillAtTatooineDoesNotEarnIt() {
        var scn = SpiceMinesTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        SpiceMinesTable.deploySpiceMines(scn);
        scn.SkipToLSTurn();

        assertEquals(Zone.ATTACHED, scn.GetLSCard("rebel").getZone()); // still held by its escort
        awards.AssertNobodyEarned(ID);
    }
}
