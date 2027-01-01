package com.gempukku.swccgo.achievements.b25;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Starfaring Explorers (starfaring-explorers), People, 3 points, Generic.
 * Catalog wording: "You have 3 or more H'nemthe on table."
 * <p>
 * The first cards wait at Dark's Tatooine: Marketplace (put there before the moment); the last one is deployed there
 * from hand, which is when the board is checked.
 */
public class Achievement_starfaring_explorers_Tests {
    private static final String ID = "starfaring-explorers";

    private static VirtualTableScenario table() {
        return B25Table.open(
                new HashMap<>() {{
                    put("hnemthe1", "6_18"); // H'nemthe
                    put("hnemthe2", "6_18"); // H'nemthe
                    put("anoat", "7_2"); // Anoat Operative (H'nemthe)
                    put("rebel", "1_28"); // Rebel Trooper (Alderaanian)
                }},
                new HashMap<>() {{
                    put("miiyoom", "1_187"); // M'iiyoom Onith (H'nemthe)
                    put("nalhutta1", "7_190"); // Nal Hutta Operative (H'nemthe)
                    put("nalhutta2", "7_190"); // Nal Hutta Operative (H'nemthe)
                    put("rodian", "2_104"); // Rodian
                }});
    }

    @Test
    public void StarfaringExplorersCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Starfaring Explorers", row.name());
        assertEquals("You have 3 or more H'nemthe on table.", row.description());
        assertEquals(3, row.points());
        assertEquals("Species", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void ANalHuttaOperativeAsTheThirdHnemtheEarnsItForDarkOnly() {
        var scn = table();
        var marketplace = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(marketplace, scn.GetDSCard("miiyoom"), scn.GetDSCard("nalhutta1"));
        awards.AssertNobodyEarned(ID);

        // M'iiyoom Onith and a Nal Hutta Operative on table; a 2nd Nal Hutta Operative is the 3rd H'nemthe.
        B25Table.darkDeploys(scn, scn.GetDSCard("nalhutta2"), marketplace, 8);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
        assertEquals(1, awards.Count(scn.DS, ID));
    }

    @Test
    public void AnAnoatOperativeAsTheThirdHnemtheEarnsItForLightOnly() {
        var scn = table();
        var marketplace = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(marketplace, scn.GetLSCard("hnemthe1"), scn.GetLSCard("hnemthe2"));
        awards.AssertNobodyEarned(ID);

        // 2 H'nemthe on table; the Anoat Operative is an H'nemthe too.
        B25Table.lightDeploys(scn, scn.GetLSCard("anoat"), marketplace, 8);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
        assertEquals(1, awards.Count(scn.LS, ID));
    }

    @Test
    public void TwoHnemtheAndARodianDoNotEarnIt() {
        var scn = table();
        var marketplace = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(marketplace, scn.GetDSCard("miiyoom"), scn.GetDSCard("nalhutta1"));
        awards.AssertNobodyEarned(ID);

        // 2 H'nemthe; the 3rd character is a Rodian.
        B25Table.darkDeploys(scn, scn.GetDSCard("rodian"), marketplace, 8);

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void TwoHnemtheAndAnOpponentsHnemtheDoNotEarnIt() {
        var scn = table();
        var marketplace = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(marketplace, scn.GetLSCard("hnemthe1"), scn.GetDSCard("miiyoom"));
        awards.AssertNobodyEarned(ID);

        // Light's H'nemthe and Anoat Operative make 2; Dark's M'iiyoom Onith is an H'nemthe, but not Light's.
        B25Table.lightDeploys(scn, scn.GetLSCard("anoat"), marketplace, 8);

        awards.AssertNobodyEarned(ID);
    }
}
