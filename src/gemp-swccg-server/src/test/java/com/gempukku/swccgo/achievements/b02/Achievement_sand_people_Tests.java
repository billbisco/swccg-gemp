package com.gempukku.swccgo.achievements.b02;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Sand People (sand-people), People, 3 points, Dark Side.
 * Catalog wording: "You win a battle in which all your characters are Tusken Raiders (your banthas may take part
 * too)."
 * <p>
 * Tusken Raiders battle a Rebel Trooper at Tatooine: Marketplace (exterior). Nobody draws battle destiny, so power
 * alone decides. A Bantha is a creature vehicle, not a character, so it never breaks the "all Tusken Raiders" check.
 */
public class Achievement_sand_people_Tests {
    private static final String ID = "sand-people";

    private static VirtualTableScenario table() {
        return B02Table.open(
                new HashMap<>() {{
                    put("rebel", "1_028");
                }},
                new HashMap<>() {{
                    put("tusken1", "1_196");
                    put("tusken2", "1_196");
                    put("bantha", "1_307");
                    put("trooper", "1_194");
                }});
    }

    @Test
    public void SandPeopleCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Sand People", row.name());
        assertEquals("You win a battle in which all your characters are Tusken Raiders (your banthas may take part too).", row.description());
        assertEquals(3, row.points());
        assertEquals("Species", row.group());
        assertEquals("Dark Side", row.side());
    }

    @Test
    public void TwoTuskenRaidersAndABanthaWinningEarnItForDarkOnly() {
        var scn = table();
        var marketplace = scn.GetDSStartingLocation();
        var tusken1 = scn.GetDSCard("tusken1");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(marketplace, tusken1, scn.GetDSCard("tusken2"), scn.GetDSCard("bantha"), scn.GetLSCard("rebel"));
        // Tusken Raider: 1, +1 with another non-unique Tusken Raider present, +1 from the Bantha at this exterior site.
        assertEquals(3, scn.GetPower(tusken1), 0.001);
        // 3 + 3 + the Bantha's 1 = 7 against 1: Light owes 6.
        B02Table.darkBattlesAndWins(scn, marketplace, 6);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void ATuskenRaiderAndAStormtrooperWinningDoNotEarnIt() {
        var scn = table();
        var marketplace = scn.GetDSStartingLocation();
        var tusken1 = scn.GetDSCard("tusken1");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(marketplace, tusken1, scn.GetDSCard("trooper"), scn.GetLSCard("rebel"));
        // A lone non-unique Tusken Raider: power 1. 1 + 1 = 2 against 1: Dark wins, but the Stormtrooper is no
        // Tusken Raider. Light owes 1.
        assertEquals(1, scn.GetPower(tusken1), 0.001);
        B02Table.darkBattlesAndWins(scn, marketplace, 1);

        awards.AssertNobodyEarned(ID);
    }
}
