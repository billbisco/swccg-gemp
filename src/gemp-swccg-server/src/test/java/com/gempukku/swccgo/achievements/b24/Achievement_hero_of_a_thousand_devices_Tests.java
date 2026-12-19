package com.gempukku.swccgo.achievements.b24;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Hero Of A Thousand Devices (hero-of-a-thousand-devices), Plays, 3 points, Generic.
 * Catalog wording: "Your character carries 4 or more weapons and devices at once."
 * <p>
 * Played with real cards in {@link LoadoutTable}: a trooper carrying three of its kit deploys the fourth piece.
 */
public class Achievement_hero_of_a_thousand_devices_Tests {
    private static final String ID = "hero-of-a-thousand-devices";

    @Test
    public void HeroOfAThousandDevicesCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Hero Of A Thousand Devices", row.name());
        assertEquals("Your character carries 4 or more weapons and devices at once.", row.description());
        assertEquals(3, row.points());
        assertEquals("Weapons & Devices", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void TheEchoBaseTroopersFourthPieceEarnsItForLightOnly() {
        var scn = LoadoutTable.table();
        var awards = AchievementRecorder.attach(scn);
        var echo = scn.GetLSCard("echo");
        LoadoutTable.carrying(scn, echo, scn.GetLSCard("echoBackpack"), scn.GetLSCard("tatooineBelt"), scn.GetLSCard("wristComlink"));

        // Backpack, utility belt, Comlink and now the rifle: 4.
        LoadoutTable.lightDeploysOn(scn, scn.GetLSCard("echoRifle"), echo);

        awards.AssertEarned(scn.LS, ID);
        assertEquals("Echo Base Trooper", awards.Detail(scn.LS, ID));
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void TheStormtroopersFourthPieceEarnsItForDarkOnly() {
        var scn = LoadoutTable.table();
        var awards = AchievementRecorder.attach(scn);
        var stormtrooper = scn.GetDSCard("stormtrooper");
        LoadoutTable.carrying(scn, stormtrooper, scn.GetDSCard("stormBackpack"), scn.GetDSCard("stormBelt"), scn.GetDSCard("comlink"));

        // Backpack, utility belt, Comlink and now the Blaster Rifle: 4.
        LoadoutTable.darkDeploysOn(scn, scn.GetDSCard("rifle"), stormtrooper);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void AThirdPieceEarnsNothing() {
        var scn = LoadoutTable.table();
        var awards = AchievementRecorder.attach(scn);
        var stormtrooper = scn.GetDSCard("stormtrooper");
        LoadoutTable.carrying(scn, stormtrooper, scn.GetDSCard("stormBackpack"), scn.GetDSCard("stormBelt"));

        // Backpack, utility belt and now the Blaster Rifle: 3.
        LoadoutTable.darkDeploysOn(scn, scn.GetDSCard("rifle"), stormtrooper);

        awards.AssertNobodyEarned(ID);
    }
}
