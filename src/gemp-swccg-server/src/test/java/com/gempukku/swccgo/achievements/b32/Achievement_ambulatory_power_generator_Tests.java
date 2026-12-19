package com.gempukku.swccgo.achievements.b32;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * Ambulatory Power Generator (ambulatory-power-generator), Battle, 3 points, Generic.
 * Catalog wording: "Your artillery weapon or Light Repeating Blaster Rifle hits a target while your power droid is
 * present."
 * <p>
 * Played with real cards in {@link HothGunTable} at the Ice Plains: Dark's E-web Blaster powered by EG-6, Light's Medium
 * Repeating Blaster Cannon powered by EG-4. Near miss: the E-web powered by a Portable Fusion Generator instead.
 */
public class Achievement_ambulatory_power_generator_Tests {
    private static final String ID = "ambulatory-power-generator";

    @Test
    public void AmbulatoryPowerGeneratorCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Ambulatory Power Generator", row.name());
        assertEquals("Your artillery weapon or Light Repeating Blaster Rifle hits a target while your power droid is present.", row.description());
        assertEquals(3, row.points());
        assertEquals("Weapons & Devices", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void TheEwebPoweredByEG6HittingEarnsItForDarkOnly() {
        var scn = HothGunTable.table();
        var plains = HothGunTable.plains(scn);
        scn.MoveCardsToLocation(plains, scn.GetDSCard("snow"), scn.GetDSCard("eg6"), scn.GetLSCard("rebel"));
        scn.AttachCardsTo(plains, scn.GetDSCard("eweb"));
        var awards = AchievementRecorder.attach(scn);
        HothGunTable.darkBattlesAt(scn, plains);

        // Destiny 3 + 1 = 4 > defense value 1.
        HothGunTable.darkFiresTheEweb(scn, 3);

        assertTrue(scn.GetLSCard("rebel").isHit());
        awards.AssertEarned(scn.DS, ID);
        assertEquals("E-web Blaster", awards.Detail(scn.DS, ID));
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void TheCannonPoweredByEG4HittingEarnsItForLightOnly() {
        var scn = HothGunTable.table();
        var plains = HothGunTable.plains(scn);
        scn.MoveCardsToLocation(plains, scn.GetLSCard("echo"), scn.GetLSCard("eg4"), scn.GetDSCard("snow"));
        scn.AttachCardsTo(plains, scn.GetLSCard("cannon"));
        var awards = AchievementRecorder.attach(scn);
        HothGunTable.lightBattlesAt(scn, plains);

        // Two destiny, 2 + 2 = 4 > the Snowtrooper's defense value 1.
        HothGunTable.lightFiresTheCannon(scn, 2, 2);

        assertTrue(scn.GetDSCard("snow").isHit());
        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void TheEwebPoweredByAFusionGeneratorEarnsNothing() {
        var scn = HothGunTable.table();
        var plains = HothGunTable.plains(scn);
        var snow = scn.GetDSCard("snow");
        scn.MoveCardsToLocation(plains, snow, scn.GetLSCard("rebel"));
        scn.AttachCardsTo(snow, scn.GetDSCard("pfg"));
        scn.AttachCardsTo(plains, scn.GetDSCard("eweb"));
        var awards = AchievementRecorder.attach(scn);
        HothGunTable.darkBattlesAt(scn, plains);

        // Destiny 3 + 1 (+1 from the generator) = 5 > 1: a hit, but no power droid is present.
        HothGunTable.darkFiresTheEweb(scn, 3);

        assertTrue(scn.GetLSCard("rebel").isHit());
        awards.AssertNobodyEarned(ID);
    }
}
