package com.gempukku.swccgo.achievements.b33;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Go For The Legs (go-for-the-legs), Battle, 3 points, Generic.
 * Catalog wording: "Your weapon hits or crashes an opponent's vehicle."
 * <p>
 * At Tatooine: Marketplace (an exterior site). Dark: Boba Fett (5_91) with Boba Fett's Blaster Rifle (5_179: "May target a
 * character, creature or vehicle using 2 Force. Draw destiny. Add 1 if targeting a vehicle. Target hit if total destiny >
 * defense value"), a Stormtrooper (1_194) and Blizzard Scout 1 (3_156, armor 4). Light: a Rebel Trooper (1_28, defense
 * value 1) with Leia's Blaster Rifle (7_161: "May target a character, creature or vehicle using 1 Force. Draw destiny.
 * Target hit if destiny +1 > defense value"), an Atgar Laser Cannon (3_72, artillery) powered by EG-4 (3_8), and a
 * Snowspeeder (3_69, maneuver 4).
 */
public class Achievement_go_for_the_legs_Tests {
    private static final String ID = "go-for-the-legs";

    private static VirtualTableScenario ready() {
        var scn = B33Table.open(
                Map.of("rebel", "1_28", "leiaRifle", "7_161", "eg4", "3_8", "atgar", "3_72", "snowspeeder", "3_69"),
                Map.of("boba", "5_91", "bobaRifle", "5_179", "trooper", "1_194", "scout", "3_156"));
        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetDSCard("boba"), scn.GetDSCard("trooper"), scn.GetDSCard("scout"),
                scn.GetLSCard("rebel"), scn.GetLSCard("eg4"), scn.GetLSCard("snowspeeder"));
        scn.AttachCardsTo(scn.GetDSCard("boba"), scn.GetDSCard("bobaRifle"));
        scn.AttachCardsTo(scn.GetLSCard("rebel"), scn.GetLSCard("leiaRifle"));
        scn.AttachCardsTo(site, scn.GetLSCard("atgar"));
        return scn;
    }

    @Test
    public void GoForTheLegsCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Go For The Legs", row.name());
        assertEquals("Your weapon hits or crashes an opponent's vehicle.", row.description());
        assertEquals(3, row.points());
        assertEquals("Weapons & Devices", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void BobaFettsRifleHittingTheSnowspeederEarnsItForDarkOnly() {
        var scn = ready();
        var awards = AchievementRecorder.attach(scn);
        var snowspeeder = scn.GetLSCard("snowspeeder");

        B33Table.darkBattles(scn, scn.GetDSStartingLocation());
        // 4 + 1 (a vehicle) = 5 > the Snowspeeder's maneuver 4: hit.
        assertEquals(4, scn.GetDefense(snowspeeder));
        B33Table.darkFires(scn, scn.GetDSCard("bobaRifle"), snowspeeder, 4);
        scn.DSExpectDecision("Do you want to repeatedly fire");
        scn.DSChooseNo();

        assertTrue(snowspeeder.isHit());
        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void LeiasBlasterRifleHittingBlizzardScoutOneEarnsItForLightOnly() {
        var scn = ready();
        var awards = AchievementRecorder.attach(scn);
        var scout = scn.GetDSCard("scout");

        B33Table.lightBattles(scn, scn.GetDSStartingLocation());
        // 4 + 1 = 5 > Blizzard Scout 1's armor 4: hit.
        assertEquals(4, scn.GetDefense(scout));
        B33Table.lightFires(scn, scn.GetLSCard("leiaRifle"), scout, 4);

        assertTrue(scout.isHit());
        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void AtgarCrashingBlizzardScoutOneEarnsItForLightOnly() {
        var scn = ready();
        var awards = AchievementRecorder.attach(scn);
        var site = scn.GetDSStartingLocation();
        var scout = scn.GetDSCard("scout");

        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSActivateForceCheat(3);
        scn.LSInitiateBattle(site);
        // The Rebel Trooper (a warrior present) fires the Atgar, powered by EG-4.
        scn.LSUseCardAction(scn.GetLSCard("atgar"), "Fire");
        scn.LSChooseCard(scn.GetLSCard("rebel"));
        scn.LSChooseCard(scout);
        // 3 + 2 = 5 > armor 4: Blizzard Scout 1 crashes.
        scn.PrepareLSDestiny(3);
        scn.PassWeaponFireWithDestinyDraw();
        scn.PassAllResponses();

        assertTrue(scout.isCrashed());
        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void BobaFettsRifleHittingACharacterDoesNotEarnIt() {
        var scn = ready();
        var awards = AchievementRecorder.attach(scn);
        var rebel = scn.GetLSCard("rebel");

        B33Table.darkBattles(scn, scn.GetDSStartingLocation());
        // 4 > the Rebel Trooper's defense value 1: hit, but a character is no vehicle.
        B33Table.darkFires(scn, scn.GetDSCard("bobaRifle"), rebel, 4);
        scn.DSExpectDecision("Do you want to repeatedly fire");
        scn.DSChooseNo();

        assertTrue(rebel.isHit());
        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void BobaFettsRifleMissingTheSnowspeederDoesNotEarnIt() {
        var scn = ready();
        var awards = AchievementRecorder.attach(scn);
        var snowspeeder = scn.GetLSCard("snowspeeder");

        B33Table.darkBattles(scn, scn.GetDSStartingLocation());
        // 3 + 1 = 4 is not more than maneuver 4: a miss.
        B33Table.darkFires(scn, scn.GetDSCard("bobaRifle"), snowspeeder, 3);
        scn.DSExpectDecision("Do you want to repeatedly fire");
        scn.DSChooseNo();

        assertFalse(snowspeeder.isHit());
        awards.AssertNobodyEarned(ID);
    }
}
