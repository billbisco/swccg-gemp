package com.gempukku.swccgo.achievements.ships;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * I Did It! (i-did-it), Ships and places, 5 points, Generic.
 * Catalog wording: "You win Boonta Eve Podrace."
 * The winner is the player whose race total is more than 24 and more than the opponent's, found in a move phase.
 */
public class Achievement_i_did_it_Tests {
    private static final String ID = "i-did-it";

    @Test
    public void IDidItCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("I Did It!", row.name());
        assertEquals("You win Boonta Eve Podrace.", row.description());
        assertEquals(5, row.points());
        assertEquals("Podracing & Sabacc", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void AnakinsPodracerWinningWith25EarnsItForLightOnly() {
        var scn = PodraceHarness.ready(false);
        var awards = AchievementRecorder.attach(scn);

        // 7 + 7 + 6 + 5 = 25, more than 24 and more than Dark's 0.
        PodraceHarness.lightRacesTo25(scn);
        PodraceHarness.lightWinsInDarksMovePhase(scn);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void SebulbasPodracerWinningWith29EarnsItForDarkOnly() {
        var scn = PodraceHarness.ready(true);
        var awards = AchievementRecorder.attach(scn);

        // (7 + 3) + (7 + 3) + (6 + 3) = 29.
        PodraceHarness.darkRacesTo29(scn);
        PodraceHarness.darkWinsInDarksMovePhase(scn);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void ARaceTotalOf24WinsNothing() {
        var scn = PodraceHarness.ready(false);
        var awards = AchievementRecorder.attach(scn);

        // 7 + 7 + 6 + 4 = 24, not more than 24: the race goes on.
        PodraceHarness.lightRacesTo24(scn);
        PodraceHarness.nobodyWinsInDarksMovePhase(scn);

        awards.AssertNobodyEarned(ID);
    }
}
