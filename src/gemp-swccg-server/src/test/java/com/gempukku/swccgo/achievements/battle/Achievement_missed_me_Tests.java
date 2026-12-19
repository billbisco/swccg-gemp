package com.gempukku.swccgo.achievements.battle;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Missed Me (missed-me), Battle group, 1 point.
 * Catalog wording: "An opponent's Sniper or Sorry About The Mess misses your character."
 * The target's owner earns it when the shot misses. A hit does not.
 */
public class Achievement_missed_me_Tests {
    private static final String ID = "missed-me";

    private VirtualTableScenario scenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("rebel", "1_028");
                    put("rifle", "1_153");
                    put("sorry", "2_057");
                    put("sorrycombo", "10_23");   // Sorry About The Mess & Blaster Proficiency
                }},
                new HashMap<>() {{
                    put("trooper", "1_194");
                    put("drifle", "1_312");
                    put("sniper", "2_139");
                    put("snipercombo", "10_47");  // Sniper & Dark Strike
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void MissedMeCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Missed Me", row.name());
        assertEquals("An opponent's Sniper or Sorry About The Mess misses your character.", row.description());
        assertEquals(1, row.points());
        assertEquals("Weapons & Devices", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void SniperMissingARebelEarnsItForLightSideOnly() {
        var scn = scenario();
        var rebel = scn.GetLSCard("rebel");

        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        // Destiny 0 + 1 = 1, which is not greater than defense 1.
        fireSniper(scn, rebel, 0);
        assertFalse(rebel.isHit());

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void SorryAboutTheMessMissingAStormtrooperEarnsItForDarkSideOnly() {
        var scn = scenario();
        var trooper = scn.GetDSCard("trooper");

        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        fireSorry(scn, trooper, 0);
        assertFalse(trooper.isHit());

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void SniperHittingARebelDoesNotEarnIt() {
        var scn = scenario();
        var rebel = scn.GetLSCard("rebel");

        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        // Destiny 1 + 1 = 2, greater than defense 1, and Sniper loses the hit character.
        fireSniper(scn, rebel, 1);
        assertTrue(scn.GetLSLostPile().contains(rebel));

        awards.AssertNobodyEarned(ID);
    }


    @Test
    public void SniperAndDarkStrikeMissingARebelEarnsItForLightSideOnly() {
        var scn = scenario();
        var rebel = scn.GetLSCard("rebel");

        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        // The combo card fires as Sniper. Destiny 0 + 1 = 1, which is not greater than defense 1.
        fireSniper(scn, "snipercombo", rebel, 0);
        assertFalse(rebel.isHit());

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void SorryAboutTheMessAndBlasterProficiencyMissingAStormtrooperEarnsItForDarkSideOnly() {
        var scn = scenario();
        var trooper = scn.GetDSCard("trooper");

        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        // The combo card fires as Sorry About The Mess. Destiny 0 + 1 = 1, not greater than defense 1.
        fireSorry(scn, "sorrycombo", trooper, 0);
        assertFalse(trooper.isHit());

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    private static void fireSniper(VirtualTableScenario scn, PhysicalCardImpl target, int destiny) {
        fireSniper(scn, "sniper", target, destiny);
    }

    /** {@code sniperKey} is Sniper or the combo card Sniper &amp; Dark Strike, whose fire half is the same text. */
    private static void fireSniper(VirtualTableScenario scn, String sniperKey, PhysicalCardImpl target, int destiny) {
        var site = scn.GetDSStartingLocation();
        var rifle = scn.GetDSCard("drifle");
        var sniper = scn.GetDSCard(sniperKey);
        scn.MoveCardsToLocation(site, scn.GetDSCard("trooper"), target);
        scn.AttachCardsTo(scn.GetDSCard("trooper"), rifle);
        scn.MoveCardsToHand(sniper);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSActivateForceCheat(2);
        scn.PrepareDSDestiny(destiny);
        scn.DSPlayCard(sniper);
        scn.DSChooseCard(rifle);
        scn.PassAllResponses();
        scn.PassWeaponFireWithDestinyDraw();
        scn.PassAllResponses();
    }

    private static void fireSorry(VirtualTableScenario scn, PhysicalCardImpl target, int destiny) {
        fireSorry(scn, "sorry", target, destiny);
    }

    /** {@code sorryKey} is Sorry About The Mess or the combo card Sorry About The Mess &amp; Blaster Proficiency (same fire text). */
    private static void fireSorry(VirtualTableScenario scn, String sorryKey, PhysicalCardImpl target, int destiny) {
        var site = scn.GetDSStartingLocation();
        var rifle = scn.GetLSCard("rifle");
        var sorry = scn.GetLSCard(sorryKey);
        scn.MoveCardsToLocation(site, scn.GetLSCard("rebel"), target);
        scn.AttachCardsTo(scn.GetLSCard("rebel"), rifle);
        scn.MoveCardsToHand(sorry);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSActivateForceCheat(2);
        scn.PrepareLSDestiny(destiny);
        scn.LSPlayCard(sorry);
        scn.LSChooseCard(rifle);
        scn.PassAllResponses();
        scn.PassWeaponFireWithDestinyDraw();
        scn.PassAllResponses();
    }
}
