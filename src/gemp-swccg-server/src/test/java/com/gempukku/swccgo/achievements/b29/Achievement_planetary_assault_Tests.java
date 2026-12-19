package com.gempukku.swccgo.achievements.b29;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.assertEquals;

/**
 * Planetary Assault (planetary-assault), Ships and places, 3 points, Dark Side.
 * Catalog wording: "You win a battle at a planet site while your Victory-class Star Destroyer is at the related system."
 * Darth Vader (1_168, power 6) beats a Rebel Trooper (1_28, power 1) at Tatooine: Mos Eisley (1_295) while Dark's
 * Victory-Class Star Destroyer (2_155) is at Tatooine (1_289), the related system.
 * Near miss: the Victory-Class Star Destroyer is at Kessel (1_288) instead.
 */
public class Achievement_planetary_assault_Tests {
    private static final String ID = "planetary-assault";

    private static VirtualTableScenario ready(String systemKey) {
        var scn = B29Harness.scenario(Map.of("trooper", "1_28"),
                Map.of("tatooine", "1_289", "kessel", "1_288", "moseisley", "1_295", "vader", "1_168", "vsd", "2_155"));
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("tatooine"));
        scn.MoveLocationToTable(scn.GetDSCard("kessel"));
        scn.MoveLocationToTable(scn.GetDSCard("moseisley"));
        scn.MoveCardsToLocation(scn.GetDSCard(systemKey), scn.GetDSCard("vsd"));
        scn.MoveCardsToLocation(scn.GetDSCard("moseisley"), scn.GetDSCard("vader"), scn.GetLSCard("trooper"));
        return scn;
    }

    @Test
    public void WinningAtMosEisleyWithTheStarDestroyerAtTatooineEarnsItForDarkOnly() {
        var scn = ready("tatooine");
        var awards = AchievementRecorder.attach(scn);

        // Vader 6 + 1 (Victory-Class Star Destroyer: "adds 1 to your total power in battles at related planet sites")
        // + 1 (Tatooine: Dark controls it with 1 starship there) = 8 against 1: Light owes 7.
        B29Harness.darkWinsBattle(scn, scn.GetDSCard("moseisley"), 7);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void TheStarDestroyerAtAnotherSystemEarnsNothing() {
        var scn = ready("kessel");
        var awards = AchievementRecorder.attach(scn);

        // Vader 6 against 1: Light owes 5. Kessel is not Mos Eisley's related system.
        B29Harness.darkWinsBattle(scn, scn.GetDSCard("moseisley"), 5);

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void PlanetaryAssaultCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Planetary Assault", row.name());
        assertEquals("You win a battle at a planet site while your Victory-class Star Destroyer is at the related system.", row.description());
        assertEquals(3, row.points());
        assertEquals("Capital Ships & Space", row.group());
        assertEquals("Dark Side", row.side());
    }
}
