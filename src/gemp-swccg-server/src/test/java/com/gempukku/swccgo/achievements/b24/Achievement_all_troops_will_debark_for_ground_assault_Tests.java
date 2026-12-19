package com.gempukku.swccgo.achievements.b24;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * All Troops Will Debark For Ground Assault (all-troops-will-debark-for-ground-assault), Plays, 3 points, Generic.
 * Catalog wording: "Your character carries a backpack and a utility belt at once."
 * <p>
 * Played with real cards in {@link LoadoutTable}: an Echo Base Trooper with Echo Trooper Backpack gets a Tatooine
 * Utility Belt (a mixed kit); a Stormtrooper with Stormtrooper Utility Belt gets Stormtrooper Backpack.
 */
public class Achievement_all_troops_will_debark_for_ground_assault_Tests {
    private static final String ID = "all-troops-will-debark-for-ground-assault";

    @Test
    public void AllTroopsWillDebarkForGroundAssaultCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("All Troops Will Debark For Ground Assault", row.name());
        assertEquals("Your character carries a backpack and a utility belt at once.", row.description());
        assertEquals(3, row.points());
        assertEquals("Weapons & Devices", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void ATatooineUtilityBeltOnTheEchoBaseTroopersBackpackKitEarnsItForLightOnly() {
        var scn = LoadoutTable.table();
        var awards = AchievementRecorder.attach(scn);
        var echo = scn.GetLSCard("echo");
        LoadoutTable.carrying(scn, echo, scn.GetLSCard("echoBackpack"));

        LoadoutTable.lightDeploysOn(scn, scn.GetLSCard("tatooineBelt"), echo);

        awards.AssertEarned(scn.LS, ID);
        assertEquals("Echo Base Trooper", awards.Detail(scn.LS, ID));
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void AStormtrooperBackpackOnTheBeltedStormtrooperEarnsItForDarkOnly() {
        var scn = LoadoutTable.table();
        var awards = AchievementRecorder.attach(scn);
        var stormtrooper = scn.GetDSCard("stormtrooper");
        LoadoutTable.carrying(scn, stormtrooper, scn.GetDSCard("stormBelt"));

        LoadoutTable.darkDeploysOn(scn, scn.GetDSCard("stormBackpack"), stormtrooper);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void ABackpackAndAComlinkEarnNothing() {
        var scn = LoadoutTable.table();
        var awards = AchievementRecorder.attach(scn);
        var stormtrooper = scn.GetDSCard("stormtrooper");
        LoadoutTable.carrying(scn, stormtrooper, scn.GetDSCard("stormBackpack"));

        LoadoutTable.darkDeploysOn(scn, scn.GetDSCard("comlink"), stormtrooper);

        awards.AssertNobodyEarned(ID);
    }
}
