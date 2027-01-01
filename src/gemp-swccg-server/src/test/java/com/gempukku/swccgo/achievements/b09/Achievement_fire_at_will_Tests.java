package com.gempukku.swccgo.achievements.b09;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * Fire At Will (fire-at-will), Plays, 3 points, Generic.
 * Catalog wording: "You deploy a weapon during a battle."
 * <p>
 * A Corellian Corvette and Devastator face off at Kessel. When a battle there was just initiated, Rapid Fire (Light)
 * or Heavy Fire Zone (Dark) deploys a starship weapon from hand on the player's participating starship.
 */
public class Achievement_fire_at_will_Tests {
    private static final String ID = "fire-at-will";

    private static VirtualTableScenario table() {
        return B09Table.open(
                new HashMap<>() {{
                    put("kessel", "1_126");     // Kessel system
                    put("corvette", "1_140");   // Corellian Corvette, permanent pilot
                    put("quad", "1_159");       // Quad Laser Cannon: deploys on a Corellian Corvette
                    put("rapidFire", "7_100");  // Rapid Fire
                }},
                new HashMap<>() {{
                    put("devastator", "1_301"); // Devastator, permanent pilot
                    put("turbolaser", "1_323"); // Turbolaser Battery: deploys on a Star Destroyer
                    put("heavyFire", "7_251");  // Heavy Fire Zone
                }});
    }

    @Test
    public void FireAtWillCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Fire At Will", row.name());
        assertEquals("You deploy a weapon during a battle.", row.description());
        assertEquals(3, row.points());
        assertEquals("Weapons & Devices", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void RapidFireDeployingQuadLaserCannonInABattleEarnsItForLightOnly() {
        var scn = table();
        var kessel = scn.GetLSCard("kessel");
        var corvette = scn.GetLSCard("corvette");
        var quad = scn.GetLSCard("quad");
        var awards = atKessel(scn);
        scn.MoveCardsToLSHand(quad, scn.GetLSCard("rapidFire"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSActivateForceCheat(1);

        scn.LSInitiateBattle(kessel);
        scn.LSPlayCard(scn.GetLSCard("rapidFire"), "Deploy weapon from hand");
        // The only weapon in hand that fits goes onto the Corvette, for free.
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(corvette, quad));

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void HeavyFireZoneDeployingTurbolaserBatteryInABattleEarnsItForDarkOnly() {
        var scn = table();
        var kessel = scn.GetLSCard("kessel");
        var devastator = scn.GetDSCard("devastator");
        var turbolaser = scn.GetDSCard("turbolaser");
        var awards = atKessel(scn);
        scn.MoveCardsToDSHand(turbolaser, scn.GetDSCard("heavyFire"));
        scn.DSActivateForceCheat(1);
        scn.SkipToPhase(Phase.BATTLE);

        scn.DSInitiateBattle(kessel);
        scn.DSPlayCard(scn.GetDSCard("heavyFire"), "Deploy weapon from hand");
        // The only weapon in hand that fits goes onto Devastator, for free.
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(devastator, turbolaser));

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void TurbolaserBatteryDeployedInTheDeployPhaseDoesNotEarnIt() {
        var scn = table();
        var devastator = scn.GetDSCard("devastator");
        var turbolaser = scn.GetDSCard("turbolaser");
        var awards = atKessel(scn);

        // Use 3 Force to deploy it the ordinary way, with no battle going on.
        B09Table.darkDeploys(scn, turbolaser, devastator, 3);
        assertTrue(scn.IsAttachedTo(devastator, turbolaser));

        awards.AssertNobodyEarned(ID);
    }

    private static AchievementRecorder atKessel(VirtualTableScenario scn) {
        var kessel = scn.GetLSCard("kessel");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveLocationToTable(kessel);
        scn.MoveCardsToLocation(kessel, scn.GetLSCard("corvette"), scn.GetDSCard("devastator"));
        return awards;
    }
}
