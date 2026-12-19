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
 * Prepare To Open Shield (prepare-to-open-shield), Ships and places, 3 points, Light Side.
 * Catalog wording: "Your Planet Defender Ion Cannon hits a capital starship."
 * <p>
 * The cannon sits on Hoth: Main Power Generators, an exterior Rebel Base site. During a battle at the related Hoth
 * system it targets Devastator (armor 6): if destiny + 3 is greater than 6, Devastator's power and hyperspeed drop to 0.
 */
public class Achievement_prepare_to_open_shield_Tests {
    private static final String ID = "prepare-to-open-shield";

    private static VirtualTableScenario table() {
        return B09Table.open(
                new HashMap<>() {{
                    put("hoth", "3_55");        // Hoth system
                    put("generators", "3_61");  // Hoth: Main Power Generators (1st Marker)
                    put("pdic", "3_78");        // Planet Defender Ion Cannon
                    put("corvette", "1_140");   // Corellian Corvette
                }},
                new HashMap<>() {{
                    put("devastator", "1_301"); // Devastator, armor 6
                }});
    }

    @Test
    public void PrepareToOpenShieldCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Prepare To Open Shield", row.name());
        assertEquals("Your Planet Defender Ion Cannon hits a capital starship.", row.description());
        assertEquals(3, row.points());
        assertEquals("Capital Ships & Space", row.group());
        assertEquals("Light Side", row.side());
    }

    @Test
    public void DestinyFourIonizingDevastatorEarnsItForLightOnly() {
        var scn = table();
        var awards = fireAtDevastator(scn, 4);
        // 4 + 3 = 7 > armor 6: Devastator's power is now 0.
        assertEquals(0, scn.GetPower(scn.GetDSCard("devastator")));

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void DestinyThreeMissingDevastatorDoesNotEarnIt() {
        var scn = table();
        var awards = fireAtDevastator(scn, 3);
        // 3 + 3 = 6 is not greater than armor 6.
        assertEquals(9, scn.GetPower(scn.GetDSCard("devastator")));

        awards.AssertNobodyEarned(ID);
    }

    /** Light battles at the Hoth system and fires the cannon at Devastator, drawing {@code destiny}. */
    private static AchievementRecorder fireAtDevastator(VirtualTableScenario scn, int destiny) {
        var hoth = scn.GetLSCard("hoth");
        var generators = scn.GetLSCard("generators");
        var pdic = scn.GetLSCard("pdic");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveLocationToTable(hoth);
        scn.MoveLocationToTable(generators);
        scn.AttachCardsTo(generators, pdic);
        scn.MoveCardsToLocation(hoth, scn.GetLSCard("corvette"), scn.GetDSCard("devastator"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSActivateForceCheat(3);
        scn.LSInitiateBattle(hoth);

        scn.LSUseCardAction(pdic, "Fire");
        scn.LSChooseCard(scn.GetDSCard("devastator"));
        scn.PrepareLSDestiny(destiny);
        scn.PassWeaponFireWithDestinyDraw();
        scn.PassAllResponses();
        return awards;
    }
}
