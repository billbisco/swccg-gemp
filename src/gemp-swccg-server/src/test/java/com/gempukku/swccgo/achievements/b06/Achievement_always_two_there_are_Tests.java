package com.gempukku.swccgo.achievements.b06;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Always Two There Are (always-two-there-are), People, 3 points, Dark Side.
 * Catalog wording: "Your Maul and your Darth Sidious or Emperor take part in the same battle."
 * <p>
 * Darth Maul, Young Apprentice with Darth Sidious, or with the Emperor (Reflections Gold), at Tatooine: Marketplace against a Rebel
 * Trooper. The row asks only that both take part, so it is also earned when Light starts the battle. Nobody draws
 * battle destiny.
 */
public class Achievement_always_two_there_are_Tests {
    private static final String ID = "always-two-there-are";

    private static VirtualTableScenario table() {
        return B06Table.open(
                new HashMap<>() {{
                    put("rebel", "1_28");
                }},
                new HashMap<>() {{
                    put("maul", "12_101");      // Darth Maul, Young Apprentice
                    put("sidious", "14_78");    // Darth Sidious
                    put("emperor", "15_160");   // Emperor (Reflections Gold)
                    put("trooper", "1_194");
                }});
    }

    @Test
    public void AlwaysTwoThereAreCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Always Two There Are", row.name());
        assertEquals("Your Maul and your Darth Sidious or Emperor take part in the same battle.", row.description());
        assertEquals(3, row.points());
        assertEquals("Characters", row.group());
        assertEquals("Dark Side", row.side());
    }

    @Test
    public void MaulAndSidiousInADarkBattleEarnItForDarkOnly() {
        var scn = table();
        var marketplace = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(marketplace, scn.GetDSCard("maul"), scn.GetDSCard("sidious"), scn.GetLSCard("rebel"));

        // Maul 7 + Sidious 5 = 12 against 1.
        B06Table.darkBattlesAndWins(scn, marketplace, 11);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void MaulAndTheEmperorDefendingALightBattleEarnItForDarkOnly() {
        var scn = table();
        var marketplace = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(marketplace, scn.GetDSCard("maul"), scn.GetDSCard("emperor"), scn.GetLSCard("rebel"));

        // Light's Rebel Trooper 1 against Maul 7 + Emperor 4 = 11: Light owes 10.
        B06Table.lightBattlesAndLoses(scn, marketplace, 10);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void MaulWithAStormtrooperDoesNotEarnIt() {
        var scn = table();
        var marketplace = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(marketplace, scn.GetDSCard("maul"), scn.GetDSCard("trooper"), scn.GetLSCard("rebel"));
        // Sidious is on table at Cloud City: Chasm Walkway, out of the battle.
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("sidious"));

        // Maul 7 + Stormtrooper 1 = 8 against 1.
        B06Table.darkBattlesAndWins(scn, marketplace, 7);

        awards.AssertNobodyEarned(ID);
    }
}
