package com.gempukku.swccgo.achievements.b32;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * Fully Charged (fully-charged), Battle, 3 points, Generic.
 * Catalog wording: "Your warrior with a Portable Fusion Generator fires a blaster rifle or an artillery weapon and hits a
 * target."
 * <p>
 * Played with real cards in {@link HothGunTable} at the Ice Plains: a Snowtrooper (Dark) or an Echo Base Trooper
 * (Light) carrying a Blaster Rifle and a Portable Fusion Generator fires the rifle.
 */
public class Achievement_fully_charged_Tests {
    private static final String ID = "fully-charged";

    @Test
    public void FullyChargedCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Fully Charged", row.name());
        assertEquals("Your warrior with a Portable Fusion Generator fires a blaster rifle or an artillery weapon and hits a target.", row.description());
        assertEquals(3, row.points());
        assertEquals("Weapons & Devices", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void TheSnowtroopersRifleHittingWithTheGeneratorEarnsItForDarkOnly() {
        var scn = HothGunTable.table();
        var snow = scn.GetDSCard("snow");
        scn.MoveCardsToLocation(HothGunTable.plains(scn), snow, scn.GetLSCard("rebel"));
        scn.AttachCardsTo(snow, scn.GetDSCard("rifle"), scn.GetDSCard("pfg"));
        var awards = AchievementRecorder.attach(scn);
        HothGunTable.darkBattlesAt(scn, HothGunTable.plains(scn));

        // Destiny 0, +1 from the generator: 1 + 1 = 2 > defense value 1.
        HothGunTable.darkFiresTheRifle(scn, 0);

        assertTrue(scn.GetLSCard("rebel").isHit());
        awards.AssertEarned(scn.DS, ID);
        assertEquals("Blaster Rifle", awards.Detail(scn.DS, ID));
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void TheEchoBaseTroopersRifleHittingWithTheGeneratorEarnsItForLightOnly() {
        var scn = HothGunTable.table();
        var echo = scn.GetLSCard("echo");
        scn.MoveCardsToLocation(HothGunTable.plains(scn), echo, scn.GetDSCard("snow"));
        scn.AttachCardsTo(echo, scn.GetLSCard("rifle"), scn.GetLSCard("pfg"));
        var awards = AchievementRecorder.attach(scn);
        HothGunTable.lightBattlesAt(scn, HothGunTable.plains(scn));

        // Destiny 0, +1 from the generator: 1 + 1 = 2 > the Snowtrooper's defense value 1.
        HothGunTable.lightFiresTheRifle(scn, 0);

        assertTrue(scn.GetDSCard("snow").isHit());
        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void TheRifleHittingWithoutAGeneratorEarnsNothing() {
        var scn = HothGunTable.table();
        var snow = scn.GetDSCard("snow");
        scn.MoveCardsToLocation(HothGunTable.plains(scn), snow, scn.GetLSCard("rebel"));
        scn.AttachCardsTo(snow, scn.GetDSCard("rifle"));
        var awards = AchievementRecorder.attach(scn);
        HothGunTable.darkBattlesAt(scn, HothGunTable.plains(scn));

        // Destiny 1: 1 + 1 = 2 > 1, a hit, but the Snowtrooper carries no generator.
        HothGunTable.darkFiresTheRifle(scn, 1);

        assertTrue(scn.GetLSCard("rebel").isHit());
        awards.AssertNobodyEarned(ID);
    }
}
