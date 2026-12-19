package com.gempukku.swccgo.achievements.b24;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * Sharpshooter (sharpshooter), Battle, 3 points, Generic.
 * Catalog wording: "Your weapon hits a target 1 or 2 sites away."
 * <p>
 * Played with real cards in {@link ArtilleryTable}: the battle is at the Ice Plains. Dark's AT-AT Cannon fires from
 * Blizzard 2 at North Ridge (adjacent), or, with Electro-Rangefinder, from the Defensive Perimeter (2 sites away);
 * Light's Medium Repeating Blaster Cannon fires from North Ridge. The near misses are hits at the same site.
 */
public class Achievement_sharpshooter_Tests {
    private static final String ID = "sharpshooter";

    @Test
    public void SharpshooterCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Sharpshooter", row.name());
        assertEquals("Your weapon hits a target 1 or 2 sites away.", row.description());
        assertEquals(3, row.points());
        assertEquals("Weapons & Devices", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void TheAtAtCannonHittingFromTheAdjacentSiteEarnsItForDarkOnly() {
        var scn = ArtilleryTable.table();
        scn.StartGame();
        ArtilleryTable.layOutHoth(scn);
        var blizzard2 = scn.GetDSCard("blizzard2");
        var rebel = scn.GetLSCard("rebel");
        scn.MoveCardsToLocation(scn.GetDSCard("ridge"), blizzard2);
        scn.AttachCardsTo(blizzard2, scn.GetDSCard("atat"));
        scn.MoveCardsToLocation(scn.GetDSCard("plains"), scn.GetDSCard("snow"), rebel);
        assertEquals(1, ArtilleryTable.distance(scn, blizzard2, rebel));
        var awards = AchievementRecorder.attach(scn);
        ArtilleryTable.darkBattlesAtThePlains(scn, 2);

        // Destiny 3 + 1 for a character = 4 > defense value 1.
        ArtilleryTable.darkFiresTheAtAtCannon(scn, 3);

        assertTrue(rebel.isHit());
        awards.AssertEarned(scn.DS, ID);
        assertEquals("Rebel Trooper", awards.Detail(scn.DS, ID));
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void TheAtAtCannonWithElectroRangefinderHittingFromTwoSitesAwayEarnsItForDarkOnly() {
        var scn = ArtilleryTable.table();
        scn.StartGame();
        ArtilleryTable.layOutHoth(scn);
        var blizzard2 = scn.GetDSCard("blizzard2");
        var cannon = scn.GetDSCard("atat");
        var rebel = scn.GetLSCard("rebel");
        scn.MoveCardsToLocation(scn.GetDSCard("perimeter"), blizzard2);
        scn.AttachCardsTo(blizzard2, cannon);
        scn.AttachCardsTo(cannon, scn.GetDSCard("rangefinder"));
        scn.MoveCardsToLocation(scn.GetDSCard("plains"), scn.GetDSCard("snow"), rebel);
        assertEquals(2, ArtilleryTable.distance(scn, blizzard2, rebel));
        var awards = AchievementRecorder.attach(scn);
        ArtilleryTable.darkBattlesAtThePlains(scn, 2);

        // Destiny 3 + 1 for a character = 4 > defense value 1.
        ArtilleryTable.darkFiresTheAtAtCannon(scn, 3);

        assertTrue(rebel.isHit());
        awards.AssertEarned(scn.DS, ID);
        assertEquals("Rebel Trooper", awards.Detail(scn.DS, ID));
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void TheMediumRepeatingBlasterCannonHittingFromTheAdjacentSiteEarnsItForLightOnly() {
        var scn = ArtilleryTable.table();
        scn.StartGame();
        ArtilleryTable.layOutHoth(scn);
        var ridge = scn.GetDSCard("ridge");
        var snow = scn.GetDSCard("snow");
        scn.MoveCardsToLocation(ridge, scn.GetLSCard("eg4"), scn.GetLSCard("echo"));
        ArtilleryTable.placeArtillery(scn, ridge, scn.GetLSCard("cannon"));
        scn.MoveCardsToLocation(scn.GetDSCard("plains"), scn.GetLSCard("echo2"), snow);
        assertEquals(1, ArtilleryTable.distance(scn, scn.GetLSCard("echo"), snow));
        var awards = AchievementRecorder.attach(scn);
        ArtilleryTable.lightBattlesAtThePlains(scn, 2);

        // Two destiny, 2 + 2 = 4 > the Snowtrooper's ability 1.
        ArtilleryTable.lightFiresTheCannon(scn, snow, 2, 2);

        assertTrue(snow.isHit());
        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void AHitAtTheSameSiteEarnsNothing() {
        var scn = ArtilleryTable.table();
        scn.StartGame();
        ArtilleryTable.layOutHoth(scn);
        var plains = scn.GetDSCard("plains");
        var rebel = scn.GetLSCard("rebel");
        scn.MoveCardsToLocation(plains, scn.GetDSCard("eg6"), scn.GetDSCard("snow"), rebel);
        ArtilleryTable.placeArtillery(scn, plains, scn.GetDSCard("eweb"));
        var awards = AchievementRecorder.attach(scn);
        ArtilleryTable.darkBattlesAtThePlains(scn, 2);

        // Destiny 3 + 1 = 4 > defense value 1, at the Ice Plains itself.
        ArtilleryTable.darkFiresTheEweb(scn, 3);

        assertTrue(rebel.isHit());
        awards.AssertNobodyEarned(ID);
    }
}
