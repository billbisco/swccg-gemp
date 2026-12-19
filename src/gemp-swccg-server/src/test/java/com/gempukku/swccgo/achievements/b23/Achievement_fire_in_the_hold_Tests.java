package com.gempukku.swccgo.achievements.b23;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Fire In The Hold (fire-in-the-hold), Plays, 3 points, Light Side.
 * Catalog wording: "Your Fire Extinguisher cancels an exploding Program Trap, cancels a battle, or keeps its starship safe from Lateral Damage."
 * <p>
 * Fire Extinguisher (2_25, on your astromech): "Cancels an 'exploding' Program Trap here. Any starship it is aboard is
 * immune to Lateral Damage and ion cannons. If deployed on R2-D2, may lose Fire Extinguisher to cancel a battle just
 * initiated where present at a site." Program Trap (2_124) on Dark's Septoid droid "explodes" when a destiny drawn
 * matches the characters at its site; Dark's Vine Snake (4_113) on a Rebel Trooper draws that destiny in Dark's move
 * phase. Lateral Damage (1_222, Utinni Effect on a system targeting an opponent's starship) is lost when its target
 * becomes immune. See {@link SpaceTable}.
 */
public class Achievement_fire_in_the_hold_Tests {
    private static final String ID = "fire-in-the-hold";

    @Test
    public void FireInTheHoldCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Fire In The Hold", row.name());
        assertEquals("Your Fire Extinguisher cancels an exploding Program Trap, cancels a battle, or keeps its starship safe from Lateral Damage.", row.description());
        assertEquals(3, row.points());
        assertEquals("Weapons & Devices", row.group());
        assertEquals("Light Side", row.side());
    }

    @Test
    public void ExtinguisherCancelsTheExplodingProgramTrapAndEarnsItForLightOnly() {
        var scn = SpaceTable.table();
        var desert = scn.GetDSCard("desert");
        var trap = scn.GetDSCard("trap");
        var trooper = scn.GetLSCard("trooper");
        var r5d4 = scn.GetLSCard("r5d4");
        var septoid = scn.GetDSCard("septoid");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveLocationToTable(desert);
        scn.MoveCardsToLocation(desert, trooper, r5d4, septoid);
        scn.AttachCardsTo(septoid, trap);
        scn.AttachCardsTo(r5d4, scn.GetLSCard("extinguisher"));
        scn.AttachCardsTo(trooper, scn.GetDSCard("snake"));
        scn.SkipToPhase(Phase.MOVE);
        scn.PrepareDSDestiny(3);

        // Destiny 3 = three characters at the Desert (trooper, R5-D4, Septoid): the trap 'explodes' and the
        // Extinguisher cancels it.
        scn.DSUseCardAction(scn.GetDSCard("snake"), "Draw destiny");
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, trap);
        assertInZone(Zone.AT_LOCATION, r5d4);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
        assertEquals(1, awards.Count(scn.LS, ID));
    }

    @Test
    public void ExtinguisherOnArtooCancelsTheBattleAndEarnsItForLightOnly() {
        var scn = SpaceTable.table();
        var desert = scn.GetDSCard("desert");
        var r2 = scn.GetLSCard("r2");
        var extinguisher = scn.GetLSCard("extinguisher");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveLocationToTable(desert);
        scn.MoveCardsToLocation(desert, r2, scn.GetLSCard("luke"), scn.GetDSCard("stormtrooper"));
        scn.AttachCardsTo(r2, extinguisher);
        scn.SkipToPhase(Phase.BATTLE);

        scn.DSUseCardAction(desert, "Initiate battle");
        scn.PassForceUseResponses();
        scn.LSUseCardAction(extinguisher, "Cancel battle");
        scn.PassAllResponses();
        // The battle is over before it began; the Extinguisher was lost to cancel it.
        assertFalse(scn.IsActiveBattle());
        assertInZone(Zone.LOST_PILE, extinguisher);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    /** Light's X-wing (pilot, R2-D2 aboard) at Tibrin; Dark deploys Lateral Damage on Tibrin targeting it. */
    private static void lateralDamage(VirtualTableScenario scn) {
        var system = scn.GetLSStartingLocation();
        var xwing = scn.GetLSCard("xwing");
        var lateral = scn.GetDSCard("lateral");
        scn.MoveCardsToLocation(system, xwing);
        scn.BoardAsPilot(xwing, scn.GetLSCard("pilot"));
        scn.BoardAsPassenger(xwing, scn.GetLSCard("r2"));
        scn.MoveCardsToDSHand(lateral);
        scn.MoveCardsToLSHand(scn.GetLSCard("extinguisher"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.EnsureDSForcePile(6);
        scn.DSDeployCard(lateral);
        scn.DSChooseCard(system);
        scn.DSChooseCard(xwing);
        scn.PassAllResponses();
        // "Target's power and forfeit = 0."
        assertEquals(0, scn.GetPower(xwing), 0);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.EnsureLSForcePile(6);
    }

    @Test
    public void ExtinguisherAboardMakesLateralDamageLostAndEarnsItForLightOnly() {
        var scn = SpaceTable.table();
        var extinguisher = scn.GetLSCard("extinguisher");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        lateralDamage(scn);

        // Fire Extinguisher deploys on R2-D2 aboard the X-wing: the X-wing is now immune, Lateral Damage is lost.
        scn.LSDeployCard(extinguisher);
        scn.LSChooseCard(scn.GetLSCard("r2"));
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("lateral"));

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void ExtinguisherOnAnAstromechElsewhereLeavesLateralDamageAndEarnsNothing() {
        var scn = SpaceTable.table();
        var extinguisher = scn.GetLSCard("extinguisher");
        var r5d4 = scn.GetLSCard("r5d4");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), r5d4);
        lateralDamage(scn);

        // R5-D4 is not aboard the X-wing (it waits at Tibrin itself), so the X-wing stays a target.
        scn.LSDeployCard(extinguisher);
        scn.LSChooseCard(r5d4);
        scn.PassAllResponses();
        assertInZone(Zone.ATTACHED, scn.GetDSCard("lateral"));

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void ArtooLettingTheBattleGoOnEarnsNothing() {
        var scn = SpaceTable.table();
        var desert = scn.GetDSCard("desert");
        var r2 = scn.GetLSCard("r2");
        var extinguisher = scn.GetLSCard("extinguisher");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveLocationToTable(desert);
        scn.MoveCardsToLocation(desert, r2, scn.GetLSCard("luke"), scn.GetDSCard("stormtrooper"));
        scn.AttachCardsTo(r2, extinguisher);
        scn.SkipToPhase(Phase.BATTLE);

        scn.DSInitiateBattle(desert);
        assertTrue(scn.IsActiveBattle());
        assertInZone(Zone.ATTACHED, extinguisher);

        awards.AssertNobodyEarned(ID);
    }
}
