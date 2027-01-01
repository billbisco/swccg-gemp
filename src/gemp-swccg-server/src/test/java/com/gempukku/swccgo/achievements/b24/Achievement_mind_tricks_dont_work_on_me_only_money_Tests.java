package com.gempukku.swccgo.achievements.b24;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Mind Tricks Don't Work On Me. Only Money. (mind-tricks-dont-work-on-me-only-money), Ships and places, 3 points, Dark Side.
 * Catalog wording: "You win a Podrace as the dark side."
 * <p>
 * Played with real cards in {@link PodraceTable}: Boonta Eve Podrace with Anakin's Podracer (Light, draws 2 race
 * destiny) and Sebulba's Podracer (Dark, adds 3 to each race destiny). A race total over 24 and over the opponent's
 * wins in the next move phase.
 */
public class Achievement_mind_tricks_dont_work_on_me_only_money_Tests {
    private static final String ID = "mind-tricks-dont-work-on-me-only-money";

    @Test
    public void MindTricksDontWorkOnMeCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Mind Tricks Don't Work On Me. Only Money.", row.name());
        assertEquals("You win a Podrace as the dark side.", row.description());
        assertEquals(3, row.points());
        assertEquals("Podracing & Sabacc", row.group());
        assertEquals("Dark Side", row.side());
    }

    @Test
    public void LightWinningThePodraceEarnsNothing() {
        var scn = PodraceTable.ready(false);
        var awards = AchievementRecorder.attach(scn);

        // 7 + 7 + 6 + 5 = 25, more than 24 and more than Dark's 0.
        PodraceTable.lightRacesTo25(scn);
        PodraceTable.lightWinsInDarksMovePhase(scn);

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void DarkWinningThePodraceEarnsItForDarkOnly() {
        var scn = PodraceTable.ready(true);
        var awards = AchievementRecorder.attach(scn);

        // (7 + 3) + (7 + 3) + (6 + 3) = 29.
        PodraceTable.darkRacesTo29(scn);
        PodraceTable.darkWinsInDarksMovePhase(scn);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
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
