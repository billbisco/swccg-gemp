package com.gempukku.swccgo.achievements.b28;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Tail Gunner (tail-gunner), Battle, 3 points, Generic.
 * Catalog wording: "Your starship or vehicle weapon hits a starship or vehicle while your gunner is aboard the starship
 * or vehicle that fired it."
 * <p>
 * At Kashyyyk, Dark's Turbolaser Battery (1_323, on an Imperial-Class Star Destroyer 1_302, armor 6) fires at Light's
 * Corellian Corvette (1_140, armor 4): "Draw two destiny. Subtract 2 if targeting a capital starship." Light's Heavy
 * Turbolaser Battery (9_89, on a Mon Calamari Star Cruiser 9_79) fires at the Star Destroyer: "Subtract 1 when targeting
 * a capital starship." Imperial Gunner / Rogue Gunner (Hoth): "Adds 1 to weapon destiny draws of anything he is aboard as
 * a passenger."
 */
public class Achievement_tail_gunner_Tests {
    private static final String ID = "tail-gunner";

    private static VirtualTableScenario ready(boolean gunnersAboard) {
        var scn = ShipTable.scenario(
                Map.of("kashyyyk", "2_64", "corvette", "1_140", "cruiser", "9_79", "heavy", "9_89", "gunner", "3_17"),
                Map.of("destroyer", "1_302", "battery", "1_323", "gunner", "3_88"));
        scn.StartGame();
        var kashyyyk = scn.GetLSCard("kashyyyk");
        scn.MoveLocationToTable(kashyyyk);
        scn.MoveCardsToLocation(kashyyyk, scn.GetLSCard("corvette"), scn.GetLSCard("cruiser"), scn.GetDSCard("destroyer"));
        scn.AttachCardsTo(scn.GetLSCard("cruiser"), scn.GetLSCard("heavy"));
        scn.AttachCardsTo(scn.GetDSCard("destroyer"), scn.GetDSCard("battery"));
        if (gunnersAboard) {
            scn.BoardAsPassenger(scn.GetDSCard("destroyer"), scn.GetDSCard("gunner"));
            scn.BoardAsPassenger(scn.GetLSCard("cruiser"), scn.GetLSCard("gunner"));
        }
        else {
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("gunner"));
            scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("gunner"));
        }
        return scn;
    }

    @Test
    public void TailGunnerCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Tail Gunner", row.name());
        assertEquals("Your starship or vehicle weapon hits a starship or vehicle while your gunner is aboard the starship or vehicle that fired it.", row.description());
        assertEquals(3, row.points());
        assertEquals("Weapons & Devices", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void TurbolaserBatteryHitWithTheImperialGunnerAboardEarnsItForDarkOnly() {
        var scn = ready(true);
        var awards = AchievementRecorder.attach(scn);

        // 4 + 3 - 2 = 5, plus the gunner's bonus, beats the Corvette's armor 4.
        ShipTable.darkFiresInBattle(scn, scn.GetLSCard("kashyyyk"), scn.GetDSCard("battery"), scn.GetLSCard("corvette"), 4, 3);

        assertTrue(scn.GetLSCard("corvette").isHit());
        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void HeavyTurbolaserBatteryHitWithTheRogueGunnerAboardEarnsItForLightOnly() {
        var scn = ready(true);
        var awards = AchievementRecorder.attach(scn);

        // 4 + 4 - 1 = 7, plus the gunner's bonus, beats the Star Destroyer's armor 6.
        ShipTable.lightFiresInBattle(scn, scn.GetLSCard("kashyyyk"), scn.GetLSCard("heavy"), scn.GetDSCard("destroyer"), 4, 4);

        assertTrue(scn.GetDSCard("destroyer").isHit());
        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void HitWithTheGunnerOffTheStarDestroyerDoesNotEarnIt() {
        var scn = ready(false);
        var awards = AchievementRecorder.attach(scn);

        // 4 + 3 - 2 = 5 > armor 4: a hit, but the Imperial Gunner waits on Tatooine.
        ShipTable.darkFiresInBattle(scn, scn.GetLSCard("kashyyyk"), scn.GetDSCard("battery"), scn.GetLSCard("corvette"), 4, 3);

        assertTrue(scn.GetLSCard("corvette").isHit());
        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void MissWithTheGunnerAboardDoesNotEarnIt() {
        var scn = ready(true);
        var awards = AchievementRecorder.attach(scn);

        // 1 + 1 - 2 = 0, even with the gunner's bonus, is not more than armor 4.
        ShipTable.darkFiresInBattle(scn, scn.GetLSCard("kashyyyk"), scn.GetDSCard("battery"), scn.GetLSCard("corvette"), 1, 1);

        assertFalse(scn.GetLSCard("corvette").isHit());
        awards.AssertNobodyEarned(ID);
    }
}
