package com.gempukku.swccgo.achievements.ships;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * You're Bantha Fodder (youre-bantha-fodder), Ships and places, 1 point, Generic.
 * Catalog wording: "You lose Boonta Eve Podrace."
 * The mirror of I Did It!: the player who did not win the finished race earns it.
 */
public class Achievement_youre_bantha_fodder_Tests {
    private static final String ID = "youre-bantha-fodder";

    @Test
    public void YoureBanthaFodderCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("You're Bantha Fodder", row.name());
        assertEquals("You lose Boonta Eve Podrace.", row.description());
        assertEquals(1, row.points());
        assertEquals("Podracing & Sabacc", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void LosingToAnakinsPodracerEarnsItForDarkOnly() {
        var scn = PodraceHarness.ready(false);
        var awards = AchievementRecorder.attach(scn);

        // Light's 25 beats Dark's 0.
        PodraceHarness.lightRacesTo25(scn);
        PodraceHarness.lightWinsInDarksMovePhase(scn);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void LosingToSebulbasPodracerEarnsItForLightOnly() {
        var scn = PodraceHarness.ready(true);
        var awards = AchievementRecorder.attach(scn);

        // Dark's 29 beats Light's 0.
        PodraceHarness.darkRacesTo29(scn);
        PodraceHarness.darkWinsInDarksMovePhase(scn);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void ARaceThatIsNotFinishedLosesNothing() {
        var scn = PodraceHarness.ready(false);
        var awards = AchievementRecorder.attach(scn);

        // Light's 24 is not more than 24, so nobody has lost yet.
        PodraceHarness.lightRacesTo24(scn);
        PodraceHarness.nobodyWinsInDarksMovePhase(scn);

        awards.AssertNobodyEarned(ID);
    }
}
