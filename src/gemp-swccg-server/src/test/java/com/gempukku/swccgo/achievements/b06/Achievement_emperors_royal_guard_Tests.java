package com.gempukku.swccgo.achievements.b06;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Emperor's Royal Guard (emperors-royal-guard), People, 3 points, Dark Side.
 * Catalog wording: "You have the Emperor at the same site as 2 or more of your Royal Guards."
 * <p>
 * Royal Guard: "Deploys only on Coruscant or to Emperor's site (or related site)." The Emperor (Reflections Gold) and
 * one Royal Guard wait at Tatooine: Marketplace; a second Royal Guard (non-unique) is deployed to the Emperor's site.
 */
public class Achievement_emperors_royal_guard_Tests {
    private static final String ID = "emperors-royal-guard";

    private static VirtualTableScenario table() {
        return B06Table.open(
                new HashMap<>() {{
                }},
                new HashMap<>() {{
                    put("emperor", "15_160");   // Emperor (Reflections Gold)
                    put("sidious", "14_78");    // Darth Sidious: the Sith Lord, not an Emperor card
                    put("senate", "12_167");    // Coruscant: Galactic Senate (Dark)
                    put("guard1", "9_119");     // Royal Guard
                    put("guard2", "9_119");
                }});
    }

    @Test
    public void EmperorsRoyalGuardCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Emperor's Royal Guard", row.name());
        assertEquals("You have the Emperor at the same site as 2 or more of your Royal Guards.", row.description());
        assertEquals(3, row.points());
        assertEquals("Characters", row.group());
        assertEquals("Dark Side", row.side());
    }

    @Test
    public void SecondRoyalGuardDeployedToTheEmperorsSiteEarnsItForDarkOnly() {
        var scn = table();
        var marketplace = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(marketplace, scn.GetDSCard("emperor"), scn.GetDSCard("guard1"));

        B06Table.darkDeploys(scn, scn.GetDSCard("guard2"), marketplace, 4);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void DarthSidiousWithTwoRoyalGuardsDoesNotEarnIt() {
        var scn = table();
        var senate = scn.GetDSCard("senate");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveLocationToTable(senate);
        scn.MoveCardsToLocation(senate, scn.GetDSCard("sidious"), scn.GetDSCard("guard1"));

        // On Coruscant the Royal Guard may deploy without an Emperor there.
        B06Table.darkDeploys(scn, scn.GetDSCard("guard2"), senate, 4);

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void TheEmperorWithOneRoyalGuardDoesNotEarnIt() {
        var scn = table();
        var marketplace = scn.GetDSStartingLocation();
        var senate = scn.GetDSCard("senate");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveLocationToTable(senate);
        scn.MoveCardsToLocation(marketplace, scn.GetDSCard("emperor"), scn.GetDSCard("guard1"));

        // The second Royal Guard goes to Coruscant, away from the Emperor.
        B06Table.darkDeploys(scn, scn.GetDSCard("guard2"), senate, 4);

        awards.AssertNobodyEarned(ID);
    }
}
