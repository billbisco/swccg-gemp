package com.gempukku.swccgo.achievements.b16;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Nothing Gets Off The System (nothing-gets-off-the-system), Plays, 3 points, Generic.
 * Catalog wording: "Your Capital Support or We're In Attack Position Now makes an opponent lose Force."
 * Setup in {@link ForceLossHarness}. Light's Capital Support (9_1): General Dodonna controls Tatooine: Mos Eisley, related
 * to Tatooine where Light has an X-wing, so Dark loses 1 Force in Light's control phase. Dark's We're In Attack Position
 * Now (9_96): General Veers controls Tatooine: Marketplace, so Light loses 1.
 * Near miss: Light's Let's Go Left (another Admiral's Order) makes Dark lose 2 Force.
 */
public class Achievement_nothing_gets_off_the_system_Tests {
    private static final String ID = "nothing-gets-off-the-system";

    @Test
    public void CapitalSupportDrainingDarkEarnsItForLightOnly() {
        var scn = ForceLossHarness.ready();
        var awards = AchievementRecorder.attach(scn);

        ForceLossHarness.lightCapitalSupport(scn);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void WereInAttackPositionNowDrainingLightEarnsItForDarkOnly() {
        var scn = ForceLossHarness.ready();
        var awards = AchievementRecorder.attach(scn);

        ForceLossHarness.darkAttackPosition(scn);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void ForceLossFromLetsGoLeftEarnsNothing() {
        var scn = ForceLossHarness.ready();
        var awards = AchievementRecorder.attach(scn);

        // Proton Torpedoes hit the TIE: Let's Go Left makes Dark lose 2.
        ForceLossHarness.lightHitsWithLetsGoLeft(scn, "torpedoes", 2);

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void NothingGetsOffTheSystemCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Nothing Gets Off The System", row.name());
        assertEquals("Your Capital Support or We're In Attack Position Now makes an opponent lose Force.", row.description());
        assertEquals(3, row.points());
        assertEquals("Capital Ships & Space", row.group());
        assertEquals("Generic", row.side());
    }
}
