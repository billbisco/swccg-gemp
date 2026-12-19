package com.gempukku.swccgo.achievements.b24;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Target That Gun (target-that-gun), Battle, 3 points, Generic.
 * Catalog wording: "Your artillery weapon hits."
 * <p>
 * Played with real cards in {@link ArtilleryTable}: Dark's E-web Blaster and Light's Medium Repeating Blaster Cannon,
 * each fired by a warrior present at the Ice Plains.
 */
public class Achievement_target_that_gun_Tests {
    private static final String ID = "target-that-gun";

    @Test
    public void TargetThatGunCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Target That Gun", row.name());
        assertEquals("Your artillery weapon hits.", row.description());
        assertEquals(3, row.points());
        assertEquals("Weapons & Devices", row.group());
        assertEquals("Generic", row.side());
    }

    private static com.gempukku.swccgo.framework.VirtualTableScenario darkEwebAtThePlains() {
        var scn = ArtilleryTable.table();
        scn.StartGame();
        ArtilleryTable.layOutHoth(scn);
        scn.MoveCardsToLocation(scn.GetDSCard("plains"), scn.GetDSCard("eg6"), scn.GetDSCard("snow"), scn.GetLSCard("rebel"));
        ArtilleryTable.placeArtillery(scn, scn.GetDSCard("plains"), scn.GetDSCard("eweb"));
        return scn;
    }

    @Test
    public void TheEwebHittingTheRebelTrooperEarnsItForDarkOnly() {
        var scn = darkEwebAtThePlains();
        var awards = AchievementRecorder.attach(scn);
        ArtilleryTable.darkBattlesAtThePlains(scn, 2);

        // Destiny 3 + 1 = 4 > defense value 1.
        ArtilleryTable.darkFiresTheEweb(scn, 3);

        assertTrue(scn.GetLSCard("rebel").isHit());
        awards.AssertEarned(scn.DS, ID);
        assertEquals("E-web Blaster", awards.Detail(scn.DS, ID));
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void TheEwebMissingEarnsNothing() {
        var scn = darkEwebAtThePlains();
        var awards = AchievementRecorder.attach(scn);
        ArtilleryTable.darkBattlesAtThePlains(scn, 2);

        // Destiny 0 + 1 = 1, not more than defense value 1.
        ArtilleryTable.darkFiresTheEweb(scn, 0);

        assertFalse(scn.GetLSCard("rebel").isHit());
        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void TheMediumRepeatingBlasterCannonHittingASnowtrooperEarnsItForLightOnly() {
        var scn = ArtilleryTable.table();
        scn.StartGame();
        ArtilleryTable.layOutHoth(scn);
        var snow = scn.GetDSCard("snow");
        var plains = scn.GetDSCard("plains");
        scn.MoveCardsToLocation(plains, scn.GetLSCard("eg4"), scn.GetLSCard("echo"), snow);
        ArtilleryTable.placeArtillery(scn, plains, scn.GetLSCard("cannon"));
        var awards = AchievementRecorder.attach(scn);
        ArtilleryTable.lightBattlesAtThePlains(scn, 2);

        // Two destiny, 2 + 2 = 4 > the Snowtrooper's ability 1.
        ArtilleryTable.lightFiresTheCannon(scn, snow, 2, 2);

        assertTrue(snow.isHit());
        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }
}
