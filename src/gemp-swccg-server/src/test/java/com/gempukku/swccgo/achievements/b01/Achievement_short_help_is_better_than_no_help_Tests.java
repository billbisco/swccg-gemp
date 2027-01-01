package com.gempukku.swccgo.achievements.b01;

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
 * Short Help Is Better Than No Help (short-help-is-better-than-no-help), People, 3 points, Light Side.
 * Catalog wording: "Your Ewok Rescue is successful: it releases a captive, or your Ewoks move as a 'react'."
 * <p>
 * Ewok Rescue: "If your Ewok is present with an escorted captive, draw destiny. Add 2 if Ewok is a scout. If total
 * destiny &gt; escort's defense value, captive is released. OR If your Ewok is defending a battle, up to three of your
 * Ewoks at one exterior site may move as a 'react' (for free)." The escort is a Stormtrooper (defense value 1) and the
 * Ewok Spearman is no scout.
 */
public class Achievement_short_help_is_better_than_no_help_Tests {
    private static final String ID = "short-help-is-better-than-no-help";

    private static VirtualTableScenario table() {
        return B01Table.open(
                new HashMap<>() {{
                    put("rescue", "8_049");     // Ewok Rescue
                    put("spearman", "8_012");   // Ewok Spearman, not a scout
                    put("sentry", "8_011");     // Ewok Sentry
                    put("rebel", "1_028");
                }},
                new HashMap<>() {{
                    put("escort", "1_194");     // Stormtrooper
                    put("db94", "1_291");       // Tatooine: Docking Bay 94, an exterior site next to the Marketplace
                }});
    }

    /** The Spearman tries to free the Rebel Trooper escorted by the Stormtrooper, with {@code destiny} on top. */
    private static void spearmanAttemptsRelease(VirtualTableScenario scn, int destiny) {
        var site = scn.GetDSStartingLocation();
        var rebel = scn.GetLSCard("rebel");
        scn.MoveCardsToLSHand(scn.GetLSCard("rescue"));
        scn.MoveCardsToLocation(site, scn.GetLSCard("spearman"), scn.GetDSCard("escort"), rebel);
        scn.CaptureCardWith(scn.GetDSCard("escort"), rebel);
        assertTrue(rebel.isCaptive());
        scn.SkipToLSTurn(Phase.CONTROL);

        scn.LSPlayCard(scn.GetLSCard("rescue"), "Attempt to release captive");
        scn.LSChooseCard(scn.GetLSCard("spearman"));
        scn.LSChooseCard(rebel);
        scn.PrepareLSDestiny(destiny);
    }

    @Test
    public void ShortHelpIsBetterThanNoHelpCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Short Help Is Better Than No Help", row.name());
        assertEquals("Your Ewok Rescue is successful: it releases a captive, or your Ewoks move as a 'react'.", row.description());
        assertEquals(3, row.points());
        assertEquals("Species", row.group());
        assertEquals("Light Side", row.side());
    }

    @Test
    public void EwokRescueReleasingACaptiveEarnsItForLightOnly() {
        var scn = table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        // Destiny 7 > the Stormtrooper's defense value 1: released.
        spearmanAttemptsRelease(scn, 7);
        scn.PassAllResponsesUntil("Choose release option");
        scn.LSChooseRally();
        scn.PassAllResponses();
        assertFalse(scn.GetLSCard("rebel").isCaptive());

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void EwokRescueThatFailsToReleaseEarnsNothing() {
        var scn = table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        // Destiny 1 is not > defense value 1: the captive stays.
        spearmanAttemptsRelease(scn, 1);
        scn.PassAllResponsesUntil("Choose Control action or Pass");
        assertTrue(scn.GetLSCard("rebel").isCaptive());

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void EwokRescueMovingAnEwokAsAReactEarnsItForLightOnly() {
        var scn = table();
        var site = scn.GetDSStartingLocation();
        var db94 = scn.GetDSCard("db94");
        var spearman = scn.GetLSCard("spearman");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveLocationToTable(db94);
        assertTrue(scn.IsAdjacentTo(db94, site));
        scn.MoveCardsToLSHand(scn.GetLSCard("rescue"));
        // The Sentry defends the Marketplace; the Spearman waits at the next exterior site.
        scn.MoveCardsToLocation(site, scn.GetLSCard("sentry"), scn.GetDSCard("escort"));
        scn.MoveCardsToLocation(db94, spearman);
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSActivateForceCheat(1);

        scn.DSUseCardAction(site, "Initiate battle");
        scn.PassForceUseResponses();
        scn.LSExpectDecision("Battle just initiated");
        scn.LSPlayCard(scn.GetLSCard("rescue"), "Move Ewoks as 'react'");
        scn.LSChooseCard(spearman);
        scn.PassAllResponsesUntil("weapons segment");
        assertEquals(site, spearman.getAtLocation());

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }
}
