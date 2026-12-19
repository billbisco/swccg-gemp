package com.gempukku.swccgo.achievements.b29;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.assertEquals;

/**
 * Across The Dune Sea (across-the-dune-sea), Ships and places, 3 points, Generic.
 * Catalog wording: "You win a battle at a site in which your vehicle takes part with 3 or more characters aboard."
 * Dark: a Skiff (6_173) at Tatooine: Mos Eisley (1_295) with a Stormtrooper (1_194) driving and 2 more as passengers
 * beats a Rebel Trooper (1_28). Light: a Skiff (6_88) with 3 Rebel Troopers aboard beats a Stormtrooper at Tatooine: Mos
 * Eisley (1_133). Near miss: the Dark Skiff wins with only 2 Stormtroopers aboard and the third beside it at the site.
 */
public class Achievement_across_the_dune_sea_Tests {
    private static final String ID = "across-the-dune-sea";

    private static VirtualTableScenario dark(boolean thirdAboard) {
        var scn = B29Harness.scenario(Map.of("trooper", "1_28"),
                Map.of("moseisley", "1_295", "skiff", "6_173", "st1", "1_194", "st2", "1_194", "st3", "1_194"));
        scn.StartGame();
        var site = scn.GetDSCard("moseisley");
        scn.MoveLocationToTable(site);
        scn.MoveCardsToLocation(site, scn.GetDSCard("skiff"), scn.GetLSCard("trooper"));
        scn.BoardAsPilot(scn.GetDSCard("skiff"), scn.GetDSCard("st1"));
        scn.BoardAsPassenger(scn.GetDSCard("skiff"), scn.GetDSCard("st2"));
        if (thirdAboard)
            scn.BoardAsPassenger(scn.GetDSCard("skiff"), scn.GetDSCard("st3"));
        else
            scn.MoveCardsToLocation(site, scn.GetDSCard("st3"));
        return scn;
    }

    @Test
    public void ASkiffWithThreeStormtroopersAboardWinningEarnsItForDarkOnly() {
        var scn = dark(true);
        var awards = AchievementRecorder.attach(scn);

        // Skiff 3 + 3 Stormtroopers aboard (1 each) = 6 against the Rebel Trooper's 1: Light owes 5.
        B29Harness.darkWinsBattle(scn, scn.GetDSCard("moseisley"), 5);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void ASkiffWithThreeRebelTroopersAboardWinningEarnsItForLightOnly() {
        var scn = B29Harness.scenario(Map.of("moseisley", "1_133", "skiff", "6_88", "rt1", "1_28", "rt2", "1_28", "rt3", "1_28"),
                Map.of("stormtrooper", "1_194"));
        scn.StartGame();
        var site = scn.GetLSCard("moseisley");
        scn.MoveLocationToTable(site);
        scn.MoveCardsToLocation(site, scn.GetLSCard("skiff"), scn.GetDSCard("stormtrooper"));
        scn.BoardAsPilot(scn.GetLSCard("skiff"), scn.GetLSCard("rt1"));
        scn.BoardAsPassenger(scn.GetLSCard("skiff"), scn.GetLSCard("rt2"), scn.GetLSCard("rt3"));
        var awards = AchievementRecorder.attach(scn);

        // Skiff 3 + 3 Rebel Troopers aboard (1 each) = 6 against the Stormtrooper's 1: Dark owes 5.
        B29Harness.lightWinsBattle(scn, site, 5);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void ASkiffWithTwoAboardEarnsNothing() {
        var scn = dark(false);
        var awards = AchievementRecorder.attach(scn);

        // Skiff 3 + 2 Stormtroopers aboard + 1 beside it = 6 against 1: Light owes 5, but only 2 are aboard.
        B29Harness.darkWinsBattle(scn, scn.GetDSCard("moseisley"), 5);

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void AcrossTheDuneSeaCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Across The Dune Sea", row.name());
        assertEquals("You win a battle at a site in which your vehicle takes part with 3 or more characters aboard.", row.description());
        assertEquals(3, row.points());
        assertEquals("Ships and places", row.group());
        assertEquals("Generic", row.side());
    }
}
