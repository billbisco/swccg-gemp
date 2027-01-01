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
 * Blasted (blasted), Battle group, 1 point.
 * Catalog wording: "Your character is hit by a weapon."
 * The character's owner earns it. Destiny 0 + 1 is not greater than defense 1, so that shot misses.
 */
public class Achievement_blasted_Tests {
    private static final String ID = "blasted";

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
    public void BlastedCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Blasted", row.name());
        assertEquals("Your character is hit by a weapon.", row.description());
        assertEquals(1, row.points());
        assertEquals("Weapons & Devices", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void AStormtrooperHitByHansBlasterEarnsItForDarkSideOnly() {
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

        scn.LSUseCardAction(rifle, "Fire");
        scn.LSChooseCard(trooper);
        scn.PassWeaponFireWithDestinyDraw();
        scn.PassAllResponses();
        assertTrue(trooper.isHit());

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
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
    public void ARebelHitByAStormtrooperBlasterEarnsItForLightSideOnly() {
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
        scn.PrepareDSDestiny(1);

        scn.DSUseCardAction(rifle, "Fire");
        scn.DSChooseCard(rebel);
        scn.PassWeaponFireWithDestinyDraw();
        scn.PassAllResponses();
        assertTrue(rebel.isHit());

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }
}
