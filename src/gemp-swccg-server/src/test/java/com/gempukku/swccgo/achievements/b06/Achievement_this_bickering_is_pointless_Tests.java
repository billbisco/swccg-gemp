package com.gempukku.swccgo.achievements.b06;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * This Bickering Is Pointless (this-bickering-is-pointless), People, 3 points, Dark Side.
 * Catalog wording: "You have Grand Moff Tarkin, Admiral Motti and General Tagge at the same site."
 * <p>
 * Grand Moff Tarkin and Admiral Motti wait at Tatooine: Marketplace; General Tagge is deployed.
 */
public class Achievement_this_bickering_is_pointless_Tests {
    private static final String ID = "this-bickering-is-pointless";

    private static VirtualTableScenario table() {
        return B06Table.open(
                new HashMap<>() {{
                }},
                new HashMap<>() {{
                    put("tarkin", "1_179");     // Grand Moff Tarkin
                    put("motti", "1_164");      // Admiral Motti
                    put("tagge", "1_178");      // General Tagge
                    put("bay", "1_285");        // Death Star: Docking Bay 327 (Dark)
                    put("trooper", "1_194");
                }});
    }

    @Test
    public void ThisBickeringIsPointlessCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("This Bickering Is Pointless", row.name());
        assertEquals("You have Grand Moff Tarkin, Admiral Motti and General Tagge at the same site.", row.description());
        assertEquals(3, row.points());
        assertEquals("Characters", row.group());
        assertEquals("Dark Side", row.side());
    }

    @Test
    public void TaggeDeployedBesideTarkinAndMottiEarnsItForDarkOnly() {
        var scn = table();
        var marketplace = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(marketplace, scn.GetDSCard("tarkin"), scn.GetDSCard("motti"));

        B06Table.darkDeploys(scn, scn.GetDSCard("tagge"), marketplace, 4);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void TaggeDeployedToAnotherSiteDoesNotEarnIt() {
        var scn = table();
        var marketplace = scn.GetDSStartingLocation();
        var bay = scn.GetDSCard("bay");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveLocationToTable(bay);
        scn.MoveCardsToLocation(marketplace, scn.GetDSCard("tarkin"), scn.GetDSCard("motti"));

        B06Table.darkDeploys(scn, scn.GetDSCard("tagge"), bay, 4);

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void TarkinAndMottiWithAStormtrooperDoNotEarnIt() {
        var scn = table();
        var marketplace = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(marketplace, scn.GetDSCard("tarkin"), scn.GetDSCard("motti"));

        B06Table.darkDeploys(scn, scn.GetDSCard("trooper"), marketplace, 2);

        awards.AssertNobodyEarned(ID);
    }
}
