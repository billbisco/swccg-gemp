package com.gempukku.swccgo.achievements.b24;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Who Needs A Podracer? (who-needs-a-podracer), Ships and places, 3 points, Generic.
 * Catalog wording: "You win a Podrace without a Podracer of your own."
 * <p>
 * Played with real cards in {@link PodraceTable}. Boonta Eve Podrace: "Each player may place any drawn race destiny on
 * their Podracer (or on Podrace Arena if they have none)". The winner races with no Podracer, stacking each race
 * destiny on Tatooine: Podrace Arena; the opponent has a Podracer and draws none.
 */
public class Achievement_who_needs_a_podracer_Tests {
    private static final String ID = "who-needs-a-podracer";

    @Test
    public void WhoNeedsAPodracerCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Who Needs A Podracer?", row.name());
        assertEquals("You win a Podrace without a Podracer of your own.", row.description());
        assertEquals(3, row.points());
        assertEquals("Podracing & Sabacc", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void DarkWinningOnTheArenaEarnsItForDarkOnly() {
        // Light has Anakin's Podracer; Dark has none.
        var scn = PodraceTable.ready(true, false, new HashMap<>(), new HashMap<>());
        var awards = AchievementRecorder.attach(scn);

        // 7 + 7 + 6 + 5 = 25 on the arena.
        PodraceTable.darkRacesTo25WithoutAPodracer(scn);
        PodraceTable.darkWinsWithoutAPodracerInDarksMovePhase(scn);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void LightWinningOnTheArenaEarnsItForLightOnly() {
        // Dark has Sebulba's Podracer; Light has none.
        var scn = PodraceTable.ready(false, true, new HashMap<>(), new HashMap<>());
        var awards = AchievementRecorder.attach(scn);

        // 7 + 7 + 6 + 5 = 25 on the arena.
        PodraceTable.lightRacesTo25WithoutAPodracer(scn);
        PodraceTable.lightWinsWithoutAPodracerInDarksMovePhase(scn);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void WinningWithAnakinsPodracerEarnsNothing() {
        var scn = PodraceTable.ready(false);
        var awards = AchievementRecorder.attach(scn);

        // 7 + 7 + 6 + 5 = 25 on Anakin's Podracer.
        PodraceTable.lightRacesTo25(scn);
        PodraceTable.lightWinsInDarksMovePhase(scn);

        awards.AssertEarned(scn.LS, "youve-never-won-a-race");
        awards.AssertNobodyEarned(ID);
    }
}
