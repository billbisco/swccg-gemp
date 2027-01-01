package com.gempukku.swccgo.achievements.b16;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Torpedoes Away (torpedoes-away), Plays, 3 points, Generic.
 * Catalog wording: "Your Let's Go Left or Nothing Can Get Through Our Shield makes an opponent lose 2 Force when your
 * Proton Torpedoes or Droid Starfighter Laser Cannons hit their starship."
 * Setup in {@link ForceLossHarness}. Light: Let's Go Left (14_2) on table, Proton Torpedoes hit Dark's TIE: Dark loses 2.
 * Dark: Nothing Can Get Through Our Shield (14_67) on table, Droid Starfighter Laser Cannons hit Light's X-wing: Light
 * loses 2.
 * Near miss: with Let's Go Left on table, Light's A-wing Cannon hits the TIE instead: Dark loses only 1.
 */
public class Achievement_torpedoes_away_Tests {
    private static final String ID = "torpedoes-away";

    @Test
    public void ProtonTorpedoesWithLetsGoLeftEarnItForLightOnly() {
        var scn = ForceLossHarness.ready();
        var awards = AchievementRecorder.attach(scn);

        // Destiny 4 > the TIE's defense value 3: hit; Let's Go Left: Dark loses 2.
        ForceLossHarness.lightHitsWithLetsGoLeft(scn, "torpedoes", 2);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void LaserCannonsWithTheShieldEarnItForDarkOnly() {
        var scn = ForceLossHarness.ready();
        var awards = AchievementRecorder.attach(scn);

        // Destiny 5 > the X-wing's defense value 4: hit; Nothing Can Get Through Our Shield: Light loses 2.
        ForceLossHarness.darkHitsWithTheShield(scn);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void AnotherWeaponCostingOneForceEarnsNothing() {
        var scn = ForceLossHarness.ready();
        var awards = AchievementRecorder.attach(scn);

        // Destiny 4 + maneuver 5 = 9 > twice the TIE's defense value 3: hit; not Proton Torpedoes, so Dark loses 1.
        ForceLossHarness.lightHitsWithLetsGoLeft(scn, "awingCannon", 1);

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void TorpedoesAwayCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Torpedoes Away", row.name());
        assertEquals("Your Let's Go Left or Nothing Can Get Through Our Shield makes an opponent lose 2 Force when your Proton Torpedoes or Droid Starfighter Laser Cannons hit their starship.", row.description());
        assertEquals(3, row.points());
        assertEquals("Starfighters", row.group());
        assertEquals("Generic", row.side());
    }
}
