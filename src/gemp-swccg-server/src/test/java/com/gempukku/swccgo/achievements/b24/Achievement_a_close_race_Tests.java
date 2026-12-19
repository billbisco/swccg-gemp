package com.gempukku.swccgo.achievements.b24;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * A Close Race (a-close-race), Ships and places, 1 point, Light Side.
 * Catalog wording: "You lose a Podrace to the dark side."
 * <p>
 * Played with real cards in {@link PodraceTable}: Boonta Eve Podrace with Anakin's Podracer (Light, draws 2 race
 * destiny) and Sebulba's Podracer (Dark, adds 3 to each race destiny). A race total over 24 and over the opponent's
 * wins in the next move phase.
 */
public class Achievement_a_close_race_Tests {
    private static final String ID = "a-close-race";

    @Test
    public void ACloseRaceCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("A Close Race", row.name());
        assertEquals("You lose a Podrace to the dark side.", row.description());
        assertEquals(1, row.points());
        assertEquals("Podracing & Sabacc", row.group());
        assertEquals("Light Side", row.side());
    }

    @Test
    public void DarkLosingThePodraceToLightEarnsNothing() {
        var scn = PodraceTable.ready(false);
        var awards = AchievementRecorder.attach(scn);

        // 7 + 7 + 6 + 5 = 25, more than 24 and more than Dark's 0.
        PodraceTable.lightRacesTo25(scn);
        PodraceTable.lightWinsInDarksMovePhase(scn);

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void LightLosingThePodraceToDarkEarnsItForLightOnly() {
        var scn = PodraceTable.ready(true);
        var awards = AchievementRecorder.attach(scn);

        // (7 + 3) + (7 + 3) + (6 + 3) = 29.
        PodraceTable.darkRacesTo29(scn);
        PodraceTable.darkWinsInDarksMovePhase(scn);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void ARaceTotalOf24FinishesNothing() {
        var scn = PodraceTable.ready(false);
        var awards = AchievementRecorder.attach(scn);

        // 7 + 7 + 6 + 4 = 24, not more than 24: the race goes on.
        PodraceTable.lightRacesTo24(scn);
        PodraceTable.nobodyWinsInDarksMovePhase(scn);

        awards.AssertNobodyEarned(ID);
    }
}
