package com.gempukku.swccgo.achievements.b33;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.assertEquals;

/**
 * Disintegrated (disintegrated), Battle, 3 points, Generic.
 * Catalog wording: "Your Disruptor Pistol makes an opponent's character lost."
 * <p>
 * At Tatooine: Marketplace a Rebel Trooper (1_28) carries the Light Disruptor Pistol (7_157) and a Stormtrooper
 * (1_194) carries the Dark Disruptor Pistol (7_319). Both: "May target a character or creature using 2 Force (for free
 * if on your non-unique warrior). Draw destiny. Target lost if destiny > defense value." Each trooper's defense value
 * is 1 (its ability). The near misses: a draw of 1 is not more than 1; a Blaster Rifle (1_312) 'hit' is not 'lost'.
 */
public class Achievement_disintegrated_Tests {
    private static final String ID = "disintegrated";

    private static VirtualTableScenario ready() {
        var scn = B33Table.open(
                Map.of("rebel", "1_28", "lsPistol", "7_157"),
                Map.of("trooper", "1_194", "dsPistol", "7_319", "st2", "1_194", "rifle", "1_312"));
        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard("rebel"), scn.GetDSCard("trooper"), scn.GetDSCard("st2"));
        scn.AttachCardsTo(scn.GetLSCard("rebel"), scn.GetLSCard("lsPistol"));
        scn.AttachCardsTo(scn.GetDSCard("trooper"), scn.GetDSCard("dsPistol"));
        scn.AttachCardsTo(scn.GetDSCard("st2"), scn.GetDSCard("rifle"));
        return scn;
    }

    @Test
    public void DisintegratedCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Disintegrated", row.name());
        assertEquals("Your Disruptor Pistol makes an opponent's character lost.", row.description());
        assertEquals(3, row.points());
        assertEquals("Weapons & Devices", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void LightDisruptorPistolMakingTheStormtrooperLostEarnsItForLightOnly() {
        var scn = ready();
        var awards = AchievementRecorder.attach(scn);
        var trooper = scn.GetDSCard("trooper");

        B33Table.lightBattles(scn, scn.GetDSStartingLocation());
        // Destiny 4 > the Stormtrooper's defense value 1: lost.
        B33Table.lightFires(scn, scn.GetLSCard("lsPistol"), trooper, 4);
        // The Stormtrooper and its own Disruptor Pistol go to Dark's Lost Pile in the order Dark chooses.
        scn.DSExpectDecision("Choose card to put on Lost Pile");
        scn.DSChooseCard(trooper);
        scn.PassAllResponses();
        assertEquals(Zone.LOST_PILE, trooper.getZone());
        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void DarkDisruptorPistolMakingTheRebelTrooperLostEarnsItForDarkOnly() {
        var scn = ready();
        var awards = AchievementRecorder.attach(scn);
        var rebel = scn.GetLSCard("rebel");

        B33Table.darkBattles(scn, scn.GetDSStartingLocation());
        // Destiny 4 > the Rebel Trooper's defense value 1: lost.
        B33Table.darkFires(scn, scn.GetDSCard("dsPistol"), rebel, 4);
        // The Rebel Trooper and its own Disruptor Pistol go to Light's Lost Pile in the order Light chooses.
        scn.LSExpectDecision("Choose card to put on Lost Pile");
        scn.LSChooseCard(rebel);
        scn.PassAllResponses();

        assertEquals(Zone.LOST_PILE, rebel.getZone());
        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void DisruptorPistolMissingDoesNotEarnIt() {
        var scn = ready();
        var awards = AchievementRecorder.attach(scn);
        var rebel = scn.GetLSCard("rebel");

        B33Table.darkBattles(scn, scn.GetDSStartingLocation());
        // Destiny 1 is not more than defense value 1: the Rebel Trooper stays.
        B33Table.darkFires(scn, scn.GetDSCard("dsPistol"), rebel, 1);

        assertEquals(Zone.AT_LOCATION, rebel.getZone());
        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void BlasterRifleHitIsNotDisintegration() {
        var scn = ready();
        var awards = AchievementRecorder.attach(scn);
        var rebel = scn.GetLSCard("rebel");

        B33Table.darkBattles(scn, scn.GetDSStartingLocation());
        // 4 + 1 = 5 > defense value 1: the Blaster Rifle hits the Rebel Trooper; nothing is made lost.
        B33Table.darkFires(scn, scn.GetDSCard("rifle"), rebel, 4);

        assertEquals(Zone.AT_LOCATION, rebel.getZone());
        awards.AssertNobodyEarned(ID);
    }
}
