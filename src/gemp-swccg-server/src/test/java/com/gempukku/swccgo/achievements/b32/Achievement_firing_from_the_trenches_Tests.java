package com.gempukku.swccgo.achievements.b32;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * Firing From The Trenches (firing-from-the-trenches), Battle, 3 points, Light Side.
 * Catalog wording: "Your warrior with Artillery Remote fires an artillery weapon that is not at its site, and the weapon
 * hits."
 * <p>
 * Artillery Remote (3_28): "Warrior may fire artillery weapons anywhere on same planet regardless of being present.
 * Once during your control phase, warrior may fire an artillery weapon on same planet." A Golan Laser Battery (3_75:
 * "Draw destiny. Add 2 if targeting a creature or character. Target hit if total destiny &gt; defense value") sits at
 * Tatooine: Docking Bay 94 (1_291) with EG-4 (3_8) to power it and a Stormtrooper (1_194, defense value 1). The Rebel
 * Trooper with the remote is at Tatooine: Cantina (1_128) or at the docking bay.
 */
public class Achievement_firing_from_the_trenches_Tests {
    private static final String ID = "firing-from-the-trenches";

    @Test
    public void FiringFromTheTrenchesCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Firing From The Trenches", row.name());
        assertEquals("Your warrior with Artillery Remote fires an artillery weapon that is not at its site, and the weapon hits.", row.description());
        assertEquals(3, row.points());
        assertEquals("Weapons & Devices", row.group());
        assertEquals("Light Side", row.side());
    }

    private static VirtualTableScenario table() {
        var scn = B32Table.open(
                Map.of("remote", "3_28", "golan", "3_75", "rebel", "1_28", "eg4", "3_8", "cantina", "1_128"),
                Map.of("db94", "1_291", "storm", "1_194"));
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("db94"));
        scn.MoveLocationToTable(scn.GetLSCard("cantina"));
        scn.MoveCardsToLocation(scn.GetDSCard("db94"), scn.GetDSCard("storm"), scn.GetLSCard("eg4"));
        scn.AttachCardsTo(scn.GetDSCard("db94"), scn.GetLSCard("golan"));
        return scn;
    }

    /** In Light's control phase the Rebel Trooper uses the remote to fire the Golan at the Stormtrooper, destiny 1. */
    private static void fireTheGolanWithTheRemote(VirtualTableScenario scn) {
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSActivateForceCheat(2);
        // Destiny 1 + 2 = 3 > defense value 1: hit.
        scn.PrepareLSDestiny(1);
        scn.LSUseCardAction(scn.GetLSCard("remote"), "Fire");
        scn.LSChooseCard(scn.GetLSCard("golan"));
        // The Stormtrooper is the only target: it is chosen for Light.
        scn.LSChooseCard(scn.GetLSCard("rebel"));
        scn.PassAllResponses();
    }

    private static void rebelWithTheRemoteAt(VirtualTableScenario scn, PhysicalCardImpl site) {
        scn.MoveCardsToLocation(site, scn.GetLSCard("rebel"));
        scn.AttachCardsTo(scn.GetLSCard("rebel"), scn.GetLSCard("remote"));
    }

    @Test
    public void FiringTheGolanFromTheCantinaEarnsItForLightOnly() {
        var scn = table();
        rebelWithTheRemoteAt(scn, scn.GetLSCard("cantina"));
        var awards = AchievementRecorder.attach(scn);

        fireTheGolanWithTheRemote(scn);

        // Hit during the control phase: the Stormtrooper is lost at once.
        assertTrue(scn.GetDSLostPile().contains(scn.GetDSCard("storm")));
        awards.AssertEarned(scn.LS, ID);
        assertEquals("Golan Laser Battery", awards.Detail(scn.LS, ID));
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void FiringTheGolanFromItsOwnSiteEarnsNothing() {
        var scn = table();
        rebelWithTheRemoteAt(scn, scn.GetDSCard("db94"));
        var awards = AchievementRecorder.attach(scn);

        fireTheGolanWithTheRemote(scn);

        assertTrue(scn.GetDSLostPile().contains(scn.GetDSCard("storm")));
        awards.AssertNobodyEarned(ID);
    }
}
