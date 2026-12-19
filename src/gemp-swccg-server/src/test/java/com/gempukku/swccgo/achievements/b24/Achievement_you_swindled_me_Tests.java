package com.gempukku.swccgo.achievements.b24;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * You Swindled Me! (you-swindled-me), Ships and places, 1 point, Dark Side.
 * Catalog wording: "You lose a Podrace to the light side."
 * <p>
 * Played with real cards in {@link PodraceTable}: Boonta Eve Podrace with Anakin's Podracer (Light, draws 2 race
 * destiny) and Sebulba's Podracer (Dark, adds 3 to each race destiny). A race total over 24 and over the opponent's
 * wins in the next move phase.
 */
public class Achievement_you_swindled_me_Tests {
    private static final String ID = "you-swindled-me";

    @Test
    public void YouSwindledMeCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("You Swindled Me!", row.name());
        assertEquals("You lose a Podrace to the light side.", row.description());
        assertEquals(1, row.points());
        assertEquals("Podracing & Sabacc", row.group());
        assertEquals("Dark Side", row.side());
    }

    @Test
    public void DarkLosingThePodraceToLightEarnsItForDarkOnly() {
        var scn = PodraceTable.ready(false);
        var awards = AchievementRecorder.attach(scn);

        // 7 + 7 + 6 + 5 = 25, more than 24 and more than Dark's 0.
        PodraceTable.lightRacesTo25(scn);
        PodraceTable.lightWinsInDarksMovePhase(scn);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void LightLosingThePodraceToDarkEarnsNothing() {
        var scn = PodraceTable.ready(true);
        var awards = AchievementRecorder.attach(scn);

        // (7 + 3) + (7 + 3) + (6 + 3) = 29.
        PodraceTable.darkRacesTo29(scn);
        PodraceTable.darkWinsInDarksMovePhase(scn);

        awards.AssertNobodyEarned(ID);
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
