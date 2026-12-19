package com.gempukku.swccgo.achievements.b32;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * Defending The Power Generators (defending-the-power-generators), Battle, 3 points, Light Side.
 * Catalog wording: "Your artillery weapon at Hoth: Main Power Generators hits a target."
 * <p>
 * Played with real cards in {@link HothGunTable}: Light's Medium Repeating Blaster Cannon at Hoth: Main Power
 * Generators, powered by the site itself ("Your artillery weapons here are powered"), with no power droid or generator.
 * Near miss: the same cannon at the Ice Plains, powered by EG-4.
 */
public class Achievement_defending_the_power_generators_Tests {
    private static final String ID = "defending-the-power-generators";

    @Test
    public void DefendingThePowerGeneratorsCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Defending The Power Generators", row.name());
        assertEquals("Your artillery weapon at Hoth: Main Power Generators hits a target.", row.description());
        assertEquals(3, row.points());
        assertEquals("Weapons & Devices", row.group());
        assertEquals("Light Side", row.side());
    }

    @Test
    public void TheCannonAtTheMainPowerGeneratorsHittingEarnsItForLightOnly() {
        var scn = HothGunTable.table();
        var generators = HothGunTable.generators(scn);
        scn.MoveLocationToTable(generators);
        scn.MoveCardsToLocation(generators, scn.GetLSCard("echo"), scn.GetDSCard("snow"));
        scn.AttachCardsTo(generators, scn.GetLSCard("cannon"));
        var awards = AchievementRecorder.attach(scn);
        HothGunTable.lightBattlesAt(scn, generators);

        // Two destiny, 2 + 2 = 4 > the Snowtrooper's defense value 1.
        HothGunTable.lightFiresTheCannon(scn, 2, 2);

        assertTrue(scn.GetDSCard("snow").isHit());
        awards.AssertEarned(scn.LS, ID);
        assertEquals("Medium Repeating Blaster Cannon", awards.Detail(scn.LS, ID));
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void TheCannonAtTheIcePlainsHittingEarnsNothing() {
        var scn = HothGunTable.table();
        var plains = HothGunTable.plains(scn);
        scn.MoveLocationToTable(HothGunTable.generators(scn));
        scn.MoveCardsToLocation(plains, scn.GetLSCard("echo"), scn.GetLSCard("eg4"), scn.GetDSCard("snow"));
        scn.AttachCardsTo(plains, scn.GetLSCard("cannon"));
        var awards = AchievementRecorder.attach(scn);
        HothGunTable.lightBattlesAt(scn, plains);

        HothGunTable.lightFiresTheCannon(scn, 2, 2);

        assertTrue(scn.GetDSCard("snow").isHit());
        awards.AssertNobodyEarned(ID);
    }
}
