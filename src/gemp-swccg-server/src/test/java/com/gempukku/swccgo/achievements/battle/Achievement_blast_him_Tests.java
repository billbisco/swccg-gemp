package com.gempukku.swccgo.achievements.battle;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Blast Him! (blast-him), Battle group, 3 points.
 * Catalog wording: "Your weapon hits a character."
 * A blaster rifle hits when destiny + 1 is greater than defense. Defense of these troopers is ability 1.
 * Destiny 1 hits (2 greater than 1). Destiny 0 misses (1 is not greater than 1).
 */
public class Achievement_blast_him_Tests {
    private static final String ID = "blast-him";

    private VirtualTableScenario scenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("han", "1_011");
                    put("rebel", "1_028");
                    put("rifle", "1_153");
                }},
                new HashMap<>() {{
                    put("trooper", "1_194");
                    put("drifle", "1_312");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void BlastHimCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Blast Him!", row.name());
        assertEquals("Your weapon hits a character.", row.description());
        assertEquals(3, row.points());
        assertEquals("Weapons & Devices", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void HansBlasterHittingAStormtrooperEarnsItForLightSideOnly() {
        var scn = scenario();
        var site = scn.GetDSStartingLocation();
        var trooper = scn.GetDSCard("trooper");
        var rifle = scn.GetLSCard("rifle");

        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetLSCard("han"), trooper);
        scn.AttachCardsTo(scn.GetLSCard("han"), rifle);
        scn.LSActivateForceCheat(3);
        scn.LSStartBattleAndSkipToWeaponsSegment(site);
        // Destiny 1 + 1 = 2, greater than defense 1.
        scn.PrepareLSDestiny(1);

        assertTrue(scn.LSCardActionAvailable(rifle, "Fire"));
        scn.LSUseCardAction(rifle, "Fire");
        scn.LSChooseCard(trooper);
        scn.PassWeaponFireWithDestinyDraw();
        scn.PassAllResponses();
        assertTrue(trooper.isHit());

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void TheSameShotMissingDoesNotEarnIt() {
        var scn = scenario();
        var site = scn.GetDSStartingLocation();
        var trooper = scn.GetDSCard("trooper");
        var rifle = scn.GetLSCard("rifle");

        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetLSCard("han"), trooper);
        scn.AttachCardsTo(scn.GetLSCard("han"), rifle);
        scn.LSActivateForceCheat(3);
        scn.LSStartBattleAndSkipToWeaponsSegment(site);
        // Destiny 0 + 1 = 1, which is not greater than defense 1.
        scn.PrepareLSDestiny(0);

        scn.LSUseCardAction(rifle, "Fire");
        scn.LSChooseCard(trooper);
        scn.PassWeaponFireWithDestinyDraw();
        scn.PassAllResponses();
        assertFalse(trooper.isHit());

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void AStormtrooperBlasterHittingARebelEarnsItForDarkSideOnly() {
        var scn = scenario();
        var site = scn.GetDSStartingLocation();
        var rebel = scn.GetLSCard("rebel");
        var rifle = scn.GetDSCard("drifle");

        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetDSCard("trooper"), rebel);
        scn.AttachCardsTo(scn.GetDSCard("trooper"), rifle);
        scn.DSActivateForceCheat(3);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        // Destiny 1 + 1 = 2, greater than the Rebel Trooper's defense 1.
        scn.PrepareDSDestiny(1);

        assertTrue(scn.DSCardActionAvailable(rifle, "Fire"));
        scn.DSUseCardAction(rifle, "Fire");
        scn.DSChooseCard(rebel);
        scn.PassWeaponFireWithDestinyDraw();
        scn.PassAllResponses();
        assertTrue(rebel.isHit());

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }
}
