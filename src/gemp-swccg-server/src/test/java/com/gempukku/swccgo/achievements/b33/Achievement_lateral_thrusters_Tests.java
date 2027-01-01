package com.gempukku.swccgo.achievements.b33;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.assertEquals;

/**
 * Lateral Thrusters (lateral-thrusters), Ships and places, 1 point, Generic.
 * Catalog wording: "Your Power Pivot or Relentless Pursuit reduces an opponent's starship's power to zero."
 * <p>
 * At Kashyyyk (2_64) Light's X-wing (1_146), piloted by Luke Skywalker (1_19), carries an X-wing Laser Cannon (7_162);
 * Dark's TIE Interceptor (9_175), piloted by an Imperial Pilot (1_180), carries SFS L-s9.3 Laser Cannons (7_324). Power
 * Pivot (7_98) and Relentless Pursuit (7_260): "If your piloted starship armed with a starship weapon is in a battle,
 * lose 1 Force to reduce the power of one opponent's starship in that battle to zero. OR Place one opponent's starship
 * just 'hit' in Lost Pile." The near miss plays Power Pivot for its other option.
 */
public class Achievement_lateral_thrusters_Tests {
    private static final String ID = "lateral-thrusters";

    private static VirtualTableScenario ready() {
        var scn = B33Table.open(
                Map.of("kashyyyk", "2_64", "xwing", "1_146", "luke", "1_19", "cannon", "7_162", "pivot", "7_98"),
                Map.of("interceptor", "9_175", "pilot", "1_180", "sfs", "7_324", "pursuit", "7_260"));
        scn.StartGame();
        var kashyyyk = scn.GetLSCard("kashyyyk");
        scn.MoveLocationToTable(kashyyyk);
        scn.MoveCardsToLocation(kashyyyk, scn.GetLSCard("xwing"), scn.GetDSCard("interceptor"));
        scn.BoardAsPilot(scn.GetLSCard("xwing"), scn.GetLSCard("luke"));
        scn.BoardAsPilot(scn.GetDSCard("interceptor"), scn.GetDSCard("pilot"));
        scn.AttachCardsTo(scn.GetLSCard("xwing"), scn.GetLSCard("cannon"));
        scn.AttachCardsTo(scn.GetDSCard("interceptor"), scn.GetDSCard("sfs"));
        scn.MoveCardsToLSHand(scn.GetLSCard("pivot"));
        scn.MoveCardsToDSHand(scn.GetDSCard("pursuit"));
        return scn;
    }

    @Test
    public void LateralThrustersCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Lateral Thrusters", row.name());
        assertEquals("Your Power Pivot or Relentless Pursuit reduces an opponent's starship's power to zero.", row.description());
        assertEquals(1, row.points());
        assertEquals("Capital Ships & Space", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void PowerPivotReducingTheInterceptorToZeroEarnsItForLightOnly() {
        var scn = ready();
        var awards = AchievementRecorder.attach(scn);
        var interceptor = scn.GetDSCard("interceptor");

        B33Table.lightBattles(scn, scn.GetLSCard("kashyyyk"));
        scn.LSPlayCard(scn.GetLSCard("pivot"));
        scn.LSExpectDecision("Choose starship");
        scn.LSChooseCard(interceptor);
        scn.PassAllResponses();
        // The cost: Light loses 1 Force.
        scn.LSExpectDecision("Choose Force to lose");
        scn.LSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        scn.DSExpectDecision("Choose weapons segment action to play or Pass");

        assertEquals(0, scn.GetPower(interceptor));
        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void RelentlessPursuitReducingTheXwingToZeroEarnsItForDarkOnly() {
        var scn = ready();
        var awards = AchievementRecorder.attach(scn);
        var xwing = scn.GetLSCard("xwing");

        B33Table.darkBattles(scn, scn.GetLSCard("kashyyyk"));
        scn.DSPlayCard(scn.GetDSCard("pursuit"));
        scn.DSExpectDecision("Choose starship");
        scn.DSChooseCard(xwing);
        scn.PassAllResponses();
        // The cost: Dark loses 1 Force.
        scn.DSExpectDecision("Choose Force to lose");
        scn.DSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        scn.LSExpectDecision("Choose weapons segment action to play or Pass");

        assertEquals(0, scn.GetPower(xwing));
        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void PowerPivotPlacingAJustHitStarshipInTheLostPileDoesNotEarnIt() {
        var scn = ready();
        var awards = AchievementRecorder.attach(scn);
        var interceptor = scn.GetDSCard("interceptor");

        // X = 0: 6 > the Interceptor's maneuver, a hit; Light answers it with Power Pivot's other option.
        B33Table.lightBattles(scn, scn.GetLSCard("kashyyyk"));
        scn.PrepareLSDestiny(6);
        scn.LSUseCardAction(scn.GetLSCard("cannon"));
        scn.LSChooseCard(interceptor);
        scn.LSExpectDecision("Choose number for X");
        scn.LSDecided(0);
        B33Table.passUntilJustHit(scn, scn.LS, "Use 0 Force", "X-wing Laser Cannon");
        scn.LSPlayCard(scn.GetLSCard("pivot"));
        scn.LSExpectDecision("Target starship");
        scn.LSChooseCard(interceptor);
        scn.PassAllResponses();

        // The Interceptor, its pilot and its cannons go to Dark's Lost Pile in the order Dark chooses.
        scn.DSExpectDecision("Choose card to put on Lost Pile");
        scn.DSChooseCard(interceptor);
        scn.PassAllResponses();

        assertEquals(Zone.TOP_OF_LOST_PILE, interceptor.getZone());
        awards.AssertNobodyEarned(ID);
    }
}
