package com.gempukku.swccgo.achievements.b33;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Ewok Archers (ewok-archers), Battle, 3 points, Light Side.
 * Catalog wording: "Your Ewok Bow hits a target."
 * <p>
 * Wicket (8_32) armed with an Ewok Bow (8_87, "May target a character or creature using 1 Force. Draw destiny. Add 1 for
 * each other Ewok present who is armed with an Ewok Bow. Target hit if total destiny > defense value") battles Dark's
 * Stormtrooper (1_194, defense value 1: its ability) at Tatooine: Marketplace. The near miss fires an Endor Scout Trooper's BlasTech E-11B
 * Blaster Rifle (8_85) instead.
 */
public class Achievement_ewok_archers_Tests {
    private static final String ID = "ewok-archers";

    private static VirtualTableScenario ready() {
        var scn = B33Table.open(
                Map.of("wicket", "8_32", "bow", "8_87", "scout", "8_10", "e11b", "8_85"),
                Map.of("trooper", "1_194"));
        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard("wicket"), scn.GetLSCard("scout"), scn.GetDSCard("trooper"));
        scn.AttachCardsTo(scn.GetLSCard("wicket"), scn.GetLSCard("bow"));
        scn.AttachCardsTo(scn.GetLSCard("scout"), scn.GetLSCard("e11b"));
        return scn;
    }

    @Test
    public void EwokArchersCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Ewok Archers", row.name());
        assertEquals("Your Ewok Bow hits a target.", row.description());
        assertEquals(3, row.points());
        assertEquals("Weapons & Devices", row.group());
        assertEquals("Light Side", row.side());
    }

    @Test
    public void EwokBowHittingTheStormtrooperEarnsItForLightOnly() {
        var scn = ready();
        var awards = AchievementRecorder.attach(scn);
        var trooper = scn.GetDSCard("trooper");

        B33Table.lightBattles(scn, scn.GetDSStartingLocation());
        // Destiny 5 > the Stormtrooper's defense value 1: hit.
        B33Table.lightFires(scn, scn.GetLSCard("bow"), trooper, 5);

        assertTrue(trooper.isHit());
        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void EwokBowMissingDoesNotEarnIt() {
        var scn = ready();
        var awards = AchievementRecorder.attach(scn);
        var trooper = scn.GetDSCard("trooper");

        B33Table.lightBattles(scn, scn.GetDSStartingLocation());
        // Destiny 1 is not more than defense value 1 (no other Ewok adds to it): a miss.
        B33Table.lightFires(scn, scn.GetLSCard("bow"), trooper, 1);

        assertFalse(trooper.isHit());
        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void BlasTechRifleHitDoesNotEarnIt() {
        var scn = ready();
        var awards = AchievementRecorder.attach(scn);
        var trooper = scn.GetDSCard("trooper");

        B33Table.lightBattles(scn, scn.GetDSStartingLocation());
        // Destiny 5 > defense value 1: a hit, but by the scout's BlasTech E-11B, not an Ewok Bow.
        B33Table.lightFires(scn, scn.GetLSCard("e11b"), trooper, 5);

        assertTrue(trooper.isHit());
        awards.AssertNobodyEarned(ID);
    }
}
