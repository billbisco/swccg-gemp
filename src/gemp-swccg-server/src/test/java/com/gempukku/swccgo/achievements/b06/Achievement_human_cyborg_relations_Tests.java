package com.gempukku.swccgo.achievements.b06;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Human-Cyborg Relations (human-cyborg-relations), People, 3 points, Generic.
 * Catalog wording: "You win a battle in which 2 or more of your droids and 2 or more of your other characters take part."
 * <p>
 * Light: R2-D2 and WED-9-M1 'Bantha' Droid with Rebel Troopers at Cloud City: Chasm Walkway. Dark: EG-6 and MSE-6
 * 'Mouse' Droid with Stormtroopers at Tatooine: Marketplace. Nobody draws battle destiny.
 */
public class Achievement_human_cyborg_relations_Tests {
    private static final String ID = "human-cyborg-relations";

    private static VirtualTableScenario table() {
        return B06Table.open(
                new HashMap<>() {{
                    put("r2", "2_14");          // R2-D2 (Artoo-Detoo)
                    put("wed", "1_32");         // WED-9-M1 'Bantha' Droid
                    put("rebel1", "1_28");
                    put("rebel2", "1_28");
                }},
                new HashMap<>() {{
                    put("eg6", "1_175");        // EG-6 (Eegee-Six)
                    put("mouse", "1_188");      // MSE-6 'Mouse' Droid
                    put("trooper1", "1_194");
                    put("trooper2", "1_194");
                }});
    }

    @Test
    public void HumanCyborgRelationsCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Human-Cyborg Relations", row.name());
        assertEquals("You win a battle in which 2 or more of your droids and 2 or more of your other characters take part.", row.description());
        assertEquals(3, row.points());
        assertEquals("Professions & Droids", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void TwoDroidsAndTwoRebelsWinningEarnItForLightOnly() {
        var scn = table();
        var site = scn.GetLSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetLSCard("r2"), scn.GetLSCard("wed"), scn.GetLSCard("rebel1"), scn.GetLSCard("rebel2"),
                scn.GetDSCard("trooper1"));

        // R2-D2 1 + 'Bantha' Droid 1 + Rebel Troopers 1 + 1 = 4 against 1.
        B06Table.lightBattlesAndWins(scn, site, 3);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void TwoDroidsAndTwoStormtroopersWinningEarnItForDarkOnly() {
        var scn = table();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetDSCard("eg6"), scn.GetDSCard("mouse"), scn.GetDSCard("trooper1"), scn.GetDSCard("trooper2"),
                scn.GetLSCard("rebel1"));

        // EG-6 0 + 'Mouse' Droid 0 (+1 from EG-6) + Stormtroopers 1 + 1 = 3 against 1.
        B06Table.darkBattlesAndWins(scn, site, 2);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void TwoDroidsAndOneRebelWinningDoNotEarnIt() {
        var scn = table();
        var site = scn.GetLSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetLSCard("r2"), scn.GetLSCard("wed"), scn.GetLSCard("rebel1"), scn.GetDSCard("trooper1"));

        // 1 + 1 + 1 = 3 against 1: only one other character.
        B06Table.lightBattlesAndWins(scn, site, 2);

        awards.AssertNobodyEarned(ID);
    }
}
