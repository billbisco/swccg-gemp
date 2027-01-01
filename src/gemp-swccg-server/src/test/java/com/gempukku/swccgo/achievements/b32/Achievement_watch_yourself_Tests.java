package com.gempukku.swccgo.achievements.b32;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * Watch Yourself (watch-yourself), Battle, 3 points, Generic.
 * Catalog wording: "Your weapon that was deployed during a battle fires in that battle."
 * <p>
 * A Corellian Corvette (1_140) and Devastator (1_301) face off at Kessel (1_126). When a battle there was just
 * initiated, Rapid Fire (7_100, Light) or Heavy Fire Zone (7_251, Dark) deploys a starship weapon from hand on the
 * player's participating starship: Quad Laser Cannon (1_159) on the Corvette, Turbolaser Battery (1_323) on Devastator.
 * The weapon then fires in the weapons segment of the same battle.
 */
public class Achievement_watch_yourself_Tests {
    private static final String ID = "watch-yourself";

    @Test
    public void WatchYourselfCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Watch Yourself", row.name());
        assertEquals("Your weapon that was deployed during a battle fires in that battle.", row.description());
        assertEquals(3, row.points());
        assertEquals("Weapons & Devices", row.group());
        assertEquals("Generic", row.side());
    }

    private static VirtualTableScenario atKessel() {
        var scn = B32Table.open(
                Map.of("kessel", "1_126", "corvette", "1_140", "quad", "1_159", "rapidFire", "7_100"),
                Map.of("devastator", "1_301", "turbolaser", "1_323", "heavyFire", "7_251"));
        scn.StartGame();
        var kessel = scn.GetLSCard("kessel");
        scn.MoveLocationToTable(kessel);
        scn.MoveCardsToLocation(kessel, scn.GetLSCard("corvette"), scn.GetDSCard("devastator"));
        return scn;
    }

    @Test
    public void TheTurbolaserBatteryDeployedByHeavyFireZoneFiringEarnsItForDarkOnly() {
        var scn = atKessel();
        var devastator = scn.GetDSCard("devastator");
        var turbolaser = scn.GetDSCard("turbolaser");
        scn.MoveCardsToDSHand(turbolaser, scn.GetDSCard("heavyFire"));
        var awards = AchievementRecorder.attach(scn);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSActivateForceCheat(3);

        scn.DSInitiateBattle(scn.GetLSCard("kessel"));
        scn.DSPlayCard(scn.GetDSCard("heavyFire"), "Deploy weapon from hand");
        // The only weapon in hand that fits goes onto Devastator, for free.
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(devastator, turbolaser));
        darkFiresTheTurbolaser(scn);

        awards.AssertEarned(scn.DS, ID);
        assertEquals("Turbolaser Battery", awards.Detail(scn.DS, ID));
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void TheQuadLaserCannonDeployedByRapidFireFiringEarnsItForLightOnly() {
        var scn = atKessel();
        var corvette = scn.GetLSCard("corvette");
        var quad = scn.GetLSCard("quad");
        scn.MoveCardsToLSHand(quad, scn.GetLSCard("rapidFire"));
        var awards = AchievementRecorder.attach(scn);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSActivateForceCheat(2);

        scn.LSInitiateBattle(scn.GetLSCard("kessel"));
        scn.LSPlayCard(scn.GetLSCard("rapidFire"), "Deploy weapon from hand");
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(corvette, quad));
        // 1 Force: the Quad Laser Cannon fires at Devastator; hit or miss does not matter.
        scn.LSExpectDecision("Choose weapons segment action to play or Pass");
        scn.PrepareLSDestiny(3);
        scn.LSUseCardAction(quad);
        scn.LSChooseCard(scn.GetDSCard("devastator"));
        scn.PassAllResponses();

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void TheTurbolaserBatteryDeployedBeforeTheBattleEarnsNothing() {
        var scn = atKessel();
        var devastator = scn.GetDSCard("devastator");
        var turbolaser = scn.GetDSCard("turbolaser");
        scn.MoveCardsToDSHand(turbolaser);
        var awards = AchievementRecorder.attach(scn);
        // Use 3 Force to deploy it the ordinary way, in the deploy phase.
        scn.DSActivateForceCheat(3);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(turbolaser);
        scn.DSChooseCard(devastator);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(devastator, turbolaser));

        scn.SkipToPhase(Phase.BATTLE);
        scn.DSActivateForceCheat(3);
        scn.DSInitiateBattle(scn.GetLSCard("kessel"));
        scn.PassAllResponses();
        darkFiresTheTurbolaser(scn);

        awards.AssertNobodyEarned(ID);
    }

    /** 2 Force: Devastator's Turbolaser Battery fires at the Corvette; hit or miss does not matter. */
    private static void darkFiresTheTurbolaser(VirtualTableScenario scn) {
        scn.DSExpectDecision("Choose weapons segment action to play or Pass");
        scn.PrepareDSDestiny(3);
        scn.PrepareDSDestiny(3);
        scn.DSUseCardAction(scn.GetDSCard("turbolaser"));
        scn.DSChooseCard(scn.GetLSCard("corvette"));
        scn.PassAllResponses();
        scn.LSExpectDecision("Choose weapons segment action to play or Pass");
    }
}
