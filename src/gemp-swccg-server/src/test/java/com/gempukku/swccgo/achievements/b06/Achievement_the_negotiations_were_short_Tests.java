package com.gempukku.swccgo.achievements.b06;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * The Negotiations Were Short (the-negotiations-were-short), People, 3 points, Light Side.
 * Catalog wording: "You win a battle in which your Qui-Gon and your Obi-Wan both take part."
 * <p>
 * Qui-Gon Jinn and Obi-Wan Kenobi, Padawan Learner battle a Stormtrooper at Cloud City: Chasm Walkway. Light
 * declines its battle destiny, so power alone decides.
 */
public class Achievement_the_negotiations_were_short_Tests {
    private static final String ID = "the-negotiations-were-short";

    private static VirtualTableScenario table() {
        return B06Table.open(
                new HashMap<>() {{
                    put("quigon", "11_10");     // Qui-Gon Jinn
                    put("obiwan", "11_6");      // Obi-Wan Kenobi, Padawan Learner
                    put("rebel", "1_28");
                }},
                new HashMap<>() {{
                    put("trooper", "1_194");
                }});
    }

    @Test
    public void TheNegotiationsWereShortCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("The Negotiations Were Short", row.name());
        assertEquals("You win a battle in which your Qui-Gon and your Obi-Wan both take part.", row.description());
        assertEquals(3, row.points());
        assertEquals("Characters", row.group());
        assertEquals("Light Side", row.side());
    }

    @Test
    public void QuiGonAndObiWanWinningABattleEarnItForLightOnly() {
        var scn = table();
        var walkway = scn.GetLSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(walkway, scn.GetLSCard("quigon"), scn.GetLSCard("obiwan"), scn.GetDSCard("trooper"));

        // Qui-Gon 6 + Obi-Wan 6 = 12 against 1.
        B06Table.lightBattlesAndWins(scn, walkway, 11);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void QuiGonWithARebelTrooperWinningDoesNotEarnIt() {
        var scn = table();
        var walkway = scn.GetLSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(walkway, scn.GetLSCard("quigon"), scn.GetLSCard("rebel"), scn.GetDSCard("trooper"));
        // Obi-Wan is on table, but at Tatooine: Marketplace, away from the battle.
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("obiwan"));

        // Qui-Gon 6 + Rebel Trooper 1 = 7 against 1.
        B06Table.lightBattlesAndWins(scn, walkway, 6);

        awards.AssertNobodyEarned(ID);
    }
}
