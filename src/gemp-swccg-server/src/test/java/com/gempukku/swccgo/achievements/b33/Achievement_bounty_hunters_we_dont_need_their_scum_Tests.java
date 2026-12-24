package com.gempukku.swccgo.achievements.b33;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Bounty Hunters! We Don't Need Their Scum (bounty-hunters-we-dont-need-their-scum), Battle, 3 points, Dark Side.
 * Catalog wording: "Your IG-88's Pulse Cannon hits 2 or more characters with one shot."
 * <p>
 * At Tatooine: Marketplace IG-88 (4_101) carries IG-88's Pulse Cannon (4_178: "May target X non-droid characters or
 * creatures using X Force. Draw destiny for each. If destiny -1 > defense value, target hit") against two Rebel
 * Troopers (1_28, defense value 1: their ability). Near misses: one of the two draws misses; a one-target shot (X = 1)
 * hits one trooper.
 */
public class Achievement_bounty_hunters_we_dont_need_their_scum_Tests {
    private static final String ID = "bounty-hunters-we-dont-need-their-scum";

    private static VirtualTableScenario ready() {
        var scn = B33Table.open(
                Map.of("rebel1", "1_28", "rebel2", "1_28"),
                Map.of("ig88", "4_101", "cannon", "4_178"));
        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetDSCard("ig88"), scn.GetLSCard("rebel1"), scn.GetLSCard("rebel2"));
        scn.AttachCardsTo(scn.GetDSCard("ig88"), scn.GetDSCard("cannon"));
        return scn;
    }

    /** In Dark's weapons segment the Pulse Cannon fires at both Rebel Troopers (X = 2); one destiny is drawn for each. */
    private static void fireAtBoth(VirtualTableScenario scn, int first, int second) {
        scn.PrepareDSDestiny(second);
        scn.PrepareDSDestiny(first);
        scn.DSUseCardAction(scn.GetDSCard("cannon"), "at 2 targets");
        scn.DSExpectDecision("Choose targets");
        scn.DSChooseCards(scn.GetLSCard("rebel1"), scn.GetLSCard("rebel2"));
        scn.PassAllResponses();
        scn.DSChooseCard(scn.GetLSCard("rebel1"));
        scn.PassAllResponses();
        scn.LSExpectDecision("Choose weapons segment action to play or Pass");
    }

    @Test
    public void BountyHuntersCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Bounty Hunters! We Don't Need Their Scum", row.name());
        assertEquals("Your IG-88's Pulse Cannon hits 2 or more characters with one shot.", row.description());
        assertEquals(3, row.points());
        assertEquals("Weapons & Devices", row.group());
        assertEquals("Dark Side", row.side());
    }

    @Test
    public void PulseCannonHittingBothRebelTroopersEarnsItForDarkOnly() {
        var scn = ready();
        var awards = AchievementRecorder.attach(scn);

        B33Table.darkBattles(scn, scn.GetDSStartingLocation());
        // 5 - 1 = 4 > defense value 1, twice: both troopers hit by one shot.
        fireAtBoth(scn, 5, 5);

        assertTrue(scn.GetLSCard("rebel1").isHit());
        assertTrue(scn.GetLSCard("rebel2").isHit());
        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void PulseCannonHittingOnlyOneOfTwoTargetsDoesNotEarnIt() {
        var scn = ready();
        var awards = AchievementRecorder.attach(scn);

        B33Table.darkBattles(scn, scn.GetDSStartingLocation());
        // The first draw 5 - 1 = 4 > 1 hits; the second 2 - 1 = 1 is not more than 1 and misses.
        fireAtBoth(scn, 5, 2);

        assertEquals(1, (scn.GetLSCard("rebel1").isHit() ? 1 : 0) + (scn.GetLSCard("rebel2").isHit() ? 1 : 0));
        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void OneTargetShotHittingOneTrooperDoesNotEarnIt() {
        var scn = ready();
        var awards = AchievementRecorder.attach(scn);
        var rebel1 = scn.GetLSCard("rebel1");
        var rebel2 = scn.GetLSCard("rebel2");

        B33Table.darkBattles(scn, scn.GetDSStartingLocation());
        // X = 1: 5 - 1 = 4 > 1 hits the first trooper.
        B33Table.darkFires(scn, scn.GetDSCard("cannon"), rebel1, 5);
        assertTrue(rebel1.isHit());
        scn.LSExpectDecision("Choose weapons segment action to play or Pass");

        assertFalse(rebel2.isHit());
        awards.AssertNobodyEarned(ID);
    }
}
