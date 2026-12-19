package com.gempukku.swccgo.achievements.b33;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Got Him! I Got Him! (got-him-i-got-him), Ships and places, 3 points, Generic.
 * Catalog wording: "Your X-wing Laser Cannon or SFS L-s9.3 Laser Cannons makes an opponent's starfighter lost, or your
 * Power Pivot or Relentless Pursuit places an opponent's just-hit starship in the Lost Pile."
 * <p>
 * At Kashyyyk (2_64) Light's X-wing (1_146, maneuver 4) carries an X-wing Laser Cannon (7_162) and Dark's TIE
 * Interceptor (9_175) carries SFS L-s9.3 Laser Cannons (7_324); Dark also has a TIE Fighter (1_304, maneuver 3). Both
 * cannons: "May target a starfighter using X Force, where X = 0 to 3. Draw destiny. If destiny + X > defense value,
 * target hit (lost instead if X = 3)." Power Pivot (7_98) and Relentless Pursuit (7_260): "Place one opponent's
 * starship just 'hit' in Lost Pile." The near miss is a plain hit (X = 0) with no Interrupt played.
 */
public class Achievement_got_him_i_got_him_Tests {
    private static final String ID = "got-him-i-got-him";

    private static VirtualTableScenario ready() {
        var scn = B33Table.open(
                Map.of("kashyyyk", "2_64", "xwing", "1_146", "cannon", "7_162", "pivot", "7_98"),
                Map.of("tie", "1_304", "interceptor", "9_175", "sfs", "7_324", "pursuit", "7_260"));
        scn.StartGame();
        var kashyyyk = scn.GetLSCard("kashyyyk");
        scn.MoveLocationToTable(kashyyyk);
        scn.MoveCardsToLocation(kashyyyk, scn.GetLSCard("xwing"), scn.GetDSCard("tie"), scn.GetDSCard("interceptor"));
        scn.AttachCardsTo(scn.GetLSCard("xwing"), scn.GetLSCard("cannon"));
        scn.AttachCardsTo(scn.GetDSCard("interceptor"), scn.GetDSCard("sfs"));
        scn.MoveCardsToLSHand(scn.GetLSCard("pivot"));
        scn.MoveCardsToDSHand(scn.GetDSCard("pursuit"));
        return scn;
    }

    /** Light fires the X-wing Laser Cannon at the TIE Fighter with {@code x}, drawing {@code destiny}. */
    private static void lightFiresCannon(VirtualTableScenario scn, int x, int destiny) {
        B33Table.lightBattles(scn, scn.GetLSCard("kashyyyk"));
        scn.PrepareLSDestiny(destiny);
        scn.LSUseCardAction(scn.GetLSCard("cannon"));
        scn.LSChooseCard(scn.GetDSCard("tie"));
        scn.LSExpectDecision("Choose number for X");
        scn.LSDecided(x);
    }

    /** Dark fires the SFS L-s9.3 Laser Cannons at the X-wing with {@code x}, drawing {@code destiny}. */
    private static void darkFiresCannons(VirtualTableScenario scn, int x, int destiny) {
        B33Table.darkBattles(scn, scn.GetLSCard("kashyyyk"));
        scn.PrepareDSDestiny(destiny);
        scn.DSUseCardAction(scn.GetDSCard("sfs"));
        scn.DSChooseCard(scn.GetLSCard("xwing"));
        scn.DSExpectDecision("Choose number for X");
        scn.DSDecided(x);
    }

    @Test
    public void GotHimCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Got Him! I Got Him!", row.name());
        assertEquals("Your X-wing Laser Cannon or SFS L-s9.3 Laser Cannons makes an opponent's starfighter lost, or your Power Pivot or Relentless Pursuit places an opponent's just-hit starship in the Lost Pile.", row.description());
        assertEquals(3, row.points());
        assertEquals("Ships and places", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void XwingLaserCannonWithXThreeMakingTheTieLostEarnsItForLightOnly() {
        var scn = ready();
        var awards = AchievementRecorder.attach(scn);

        // 1 + 3 = 4 > the TIE Fighter's maneuver 3, and X = 3: lost instead of hit.
        assertEquals(3, scn.GetDefense(scn.GetDSCard("tie")));
        lightFiresCannon(scn, 3, 1);
        scn.PassAllResponses();
        scn.DSExpectDecision("Choose weapons segment action to play or Pass");

        assertEquals(Zone.TOP_OF_LOST_PILE, scn.GetDSCard("tie").getZone());
        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void SfsLaserCannonsWithXThreeMakingTheXwingLostEarnsItForDarkOnly() {
        var scn = ready();
        var awards = AchievementRecorder.attach(scn);

        // 2 + 3 = 5 > the X-wing's maneuver 4, and X = 3: lost instead of hit.
        assertEquals(4, scn.GetDefense(scn.GetLSCard("xwing")));
        darkFiresCannons(scn, 3, 2);
        scn.PassAllResponses();
        // The X-wing and its cannon go to Light's Lost Pile in the order Light chooses.
        scn.LSExpectDecision("Choose card to put on Lost Pile");
        scn.LSChooseCard(scn.GetLSCard("xwing"));
        scn.PassAllResponses();
        // Light has nothing left in the battle, so it ends.
        assertFalse(scn.IsActiveBattle());

        assertEquals(Zone.LOST_PILE, scn.GetLSCard("xwing").getZone());
        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void PowerPivotPlacingTheJustHitTieInTheLostPileEarnsItForLightOnly() {
        var scn = ready();
        var awards = AchievementRecorder.attach(scn);
        var tie = scn.GetDSCard("tie");

        // X = 0: 5 > maneuver 3, a hit. Light answers the 'hit' with Power Pivot.
        lightFiresCannon(scn, 0, 5);
        B33Table.passUntilJustHit(scn, scn.LS, "Use 0 Force", "X-wing Laser Cannon");
        scn.LSPlayCard(scn.GetLSCard("pivot"));
        scn.LSExpectDecision("Target starship");
        scn.LSChooseCard(tie);
        scn.PassAllResponses();
        scn.DSExpectDecision("Choose weapons segment action to play or Pass");

        assertEquals(Zone.TOP_OF_LOST_PILE, tie.getZone());
        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void RelentlessPursuitPlacingTheJustHitXwingInTheLostPileEarnsItForDarkOnly() {
        var scn = ready();
        var awards = AchievementRecorder.attach(scn);
        var xwing = scn.GetLSCard("xwing");

        // X = 0: 5 > maneuver 4, a hit. Dark answers the 'hit' with Relentless Pursuit.
        darkFiresCannons(scn, 0, 5);
        B33Table.passUntilJustHit(scn, scn.DS, "Use 0 Force", "SFS L-s9.3 Laser Cannons");
        scn.DSPlayCard(scn.GetDSCard("pursuit"));
        scn.DSExpectDecision("Target starship");
        scn.DSChooseCard(xwing);
        scn.PassAllResponses();
        scn.LSExpectDecision("Choose card to put on Lost Pile");
        scn.LSChooseCard(xwing);
        scn.PassAllResponses();
        // Light has nothing left in the battle, so it ends.
        assertFalse(scn.IsActiveBattle());

        assertEquals(Zone.LOST_PILE, xwing.getZone());
        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void PlainHitWithXZeroDoesNotEarnIt() {
        var scn = ready();
        var awards = AchievementRecorder.attach(scn);
        var tie = scn.GetDSCard("tie");

        // X = 0: 5 > maneuver 3, a hit; the TIE stays on the table.
        lightFiresCannon(scn, 0, 5);
        scn.PassAllResponses();
        scn.DSExpectDecision("Choose weapons segment action to play or Pass");

        assertTrue(tie.isHit());
        assertEquals(Zone.AT_LOCATION, tie.getZone());
        awards.AssertNobodyEarned(ID);
    }
}
