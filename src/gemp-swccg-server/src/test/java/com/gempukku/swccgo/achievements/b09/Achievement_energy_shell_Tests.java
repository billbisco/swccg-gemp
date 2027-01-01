package com.gempukku.swccgo.achievements.b09;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Energy Shell (energy-shell), Battle, 3 points, Dark Side.
 * Catalog wording: "Your Energy Shell Launchers hits a target."
 * <p>
 * AAT Assault Leader, piloted by a Battle Droid Pilot, carries Energy Shell Launchers at Tatooine: Marketplace. It
 * targets a Rebel Trooper (destiny number 1): the target is hit if the weapon destiny equals 1 (Dark may subtract 1;
 * it doesn't here).
 */
public class Achievement_energy_shell_Tests {
    private static final String ID = "energy-shell";

    private static VirtualTableScenario table() {
        return B09Table.open(
                new HashMap<>() {{
                    put("rebel", "1_28");       // Rebel Trooper, destiny 1
                }},
                new HashMap<>() {{
                    put("aat", "14_120");       // AAT Assault Leader
                    put("pilot", "14_74");      // Battle Droid Pilot
                    put("launchers", "14_128"); // Energy Shell Launchers
                }});
    }

    @Test
    public void EnergyShellCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Energy Shell", row.name());
        assertEquals("Your Energy Shell Launchers hits a target.", row.description());
        assertEquals(3, row.points());
        assertEquals("Weapons & Devices", row.group());
        assertEquals("Dark Side", row.side());
    }

    @Test
    public void DestinyOneHittingTheRebelTrooperEarnsItForDarkOnly() {
        var scn = table();
        var awards = fire(scn, 1);
        assertTrue(scn.GetLSCard("rebel").isHit());

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void DestinyThreeMissingTheRebelTrooperDoesNotEarnIt() {
        var scn = table();
        var awards = fire(scn, 3);
        // 3 is not the Rebel Trooper's destiny number 1 (and 3 - 1 = 2 would not be either).
        assertFalse(scn.GetLSCard("rebel").isHit());

        awards.AssertNobodyEarned(ID);
    }

    /** Dark battles at the Marketplace and fires Energy Shell Launchers at the Rebel Trooper, drawing {@code destiny}. */
    private static AchievementRecorder fire(VirtualTableScenario scn, int destiny) {
        var site = scn.GetDSStartingLocation();
        var aat = scn.GetDSCard("aat");
        var launchers = scn.GetDSCard("launchers");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, aat, scn.GetLSCard("rebel"));
        scn.BoardAsPilot(aat, scn.GetDSCard("pilot"));
        scn.AttachCardsTo(aat, launchers);
        scn.DSActivateForceCheat(2);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);

        scn.DSUseCardAction(launchers, "Fire");
        scn.DSChooseCard(scn.GetLSCard("rebel"));
        scn.PrepareDSDestiny(destiny);
        scn.PassWeaponFireWithDestinyDraw();
        scn.PassAllResponses();
        return awards;
    }
}
