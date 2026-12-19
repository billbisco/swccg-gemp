package com.gempukku.swccgo.achievements.b32;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * Modified For Battle (modified-for-battle), Ships and places, 1 point, Generic.
 * Catalog wording: "You have 3 or more devices on your starships, counted across all of them."
 * <p>
 * Starships at Tatooine (1_289) with Tatooine: Docking Bay 94 (1_291) on table (Fusion Generator Supply Tanks: "Deploy
 * on your starship at a system or sector where a related docking bay is on table"). Dark: Imperial-Class Star Destroyer
 * (1_302) with Tractor Beam (2_115) and Devastator (1_301) with Deflector Shield Generators (3_94); Light: Corellian
 * Corvette (1_140) with Rectenna (2_27) and a second Corellian Corvette with Targeting Computer (1_39). Each side then
 * deploys Fusion Generator Supply Tanks (1_203 Dark, 1_36 Light) as the third device.
 */
public class Achievement_modified_for_battle_Tests {
    private static final String ID = "modified-for-battle";

    @Test
    public void ModifiedForBattleCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Modified For Battle", row.name());
        assertEquals("You have 3 or more devices on your starships, counted across all of them.", row.description());
        assertEquals(1, row.points());
        assertEquals("Capital Ships & Space", row.group());
        assertEquals("Generic", row.side());
    }

    private static VirtualTableScenario table() {
        var scn = B32Table.open(
                new HashMap<>() {{
                    put("corvette", "1_140");
                    put("corvette2", "1_140");
                    put("rectenna", "2_27");
                    put("targeting", "1_39");
                    put("tanks", "1_36");
                }},
                new HashMap<>() {{
                    put("tatooine", "1_289");
                    put("db94", "1_291");
                    put("destroyer", "1_302");
                    put("devastator", "1_301");
                    put("tractorBeam", "2_115");
                    put("shieldGenerators", "3_94");
                    put("tanks", "1_203");
                }});
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("tatooine"));
        scn.MoveLocationToTable(scn.GetDSCard("db94"));
        return scn;
    }

    @Test
    public void ATankOnTheStarDestroyerMakingThreeAcrossTwoShipsEarnsItForDarkOnly() {
        var scn = table();
        var tatooine = scn.GetDSCard("tatooine");
        var destroyer = scn.GetDSCard("destroyer");
        scn.MoveCardsToLocation(tatooine, destroyer, scn.GetDSCard("devastator"));
        scn.AttachCardsTo(destroyer, scn.GetDSCard("tractorBeam"));
        scn.AttachCardsTo(scn.GetDSCard("devastator"), scn.GetDSCard("shieldGenerators"));
        var awards = AchievementRecorder.attach(scn);

        // Tractor Beam + Deflector Shield Generators + the tanks: 2 on the Star Destroyer, 1 on Devastator.
        darkDeploysTanksOn(scn, destroyer);

        awards.AssertEarned(scn.DS, ID);
        assertEquals("3", awards.Detail(scn.DS, ID));
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void ATankOnTheCorvetteMakingThreeAcrossTwoShipsEarnsItForLightOnly() {
        var scn = table();
        var tatooine = scn.GetDSCard("tatooine");
        var corvette = scn.GetLSCard("corvette");
        scn.MoveCardsToLocation(tatooine, corvette, scn.GetLSCard("corvette2"));
        scn.AttachCardsTo(corvette, scn.GetLSCard("rectenna"));
        scn.AttachCardsTo(scn.GetLSCard("corvette2"), scn.GetLSCard("targeting"));
        var awards = AchievementRecorder.attach(scn);

        scn.MoveCardsToLSHand(scn.GetLSCard("tanks"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSActivateForceCheat(4);
        scn.LSDeployCard(scn.GetLSCard("tanks"));
        scn.LSChooseCard(corvette);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(corvette, scn.GetLSCard("tanks")));

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void TwoDevicesInAllEarnNothing() {
        var scn = table();
        var tatooine = scn.GetDSCard("tatooine");
        var destroyer = scn.GetDSCard("destroyer");
        scn.MoveCardsToLocation(tatooine, destroyer, scn.GetDSCard("devastator"));
        scn.AttachCardsTo(destroyer, scn.GetDSCard("tractorBeam"));
        var awards = AchievementRecorder.attach(scn);

        // Tractor Beam + the tanks: 2 devices on Dark's starships.
        darkDeploysTanksOn(scn, destroyer);

        awards.AssertNobodyEarned(ID);
    }

    private static void darkDeploysTanksOn(VirtualTableScenario scn, com.gempukku.swccgo.game.PhysicalCardImpl starship) {
        var tanks = scn.GetDSCard("tanks");
        scn.MoveCardsToDSHand(tanks);
        scn.DSActivateForceCheat(4);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(tanks);
        scn.DSChooseCard(starship);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(starship, tanks));
    }
}
