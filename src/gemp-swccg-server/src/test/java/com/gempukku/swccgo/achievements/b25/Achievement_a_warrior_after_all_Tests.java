package com.gempukku.swccgo.achievements.b25;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * A Warrior After All (a-warrior-after-all), People, 3 points, Dark Side.
 * Catalog wording: "Your Bok Askol draws a destiny of 5 or more and is power +4 for the turn."
 * <p>
 * Bok Askol (Theed Palace), power 1: "Once during your deploy phase, may draw destiny: (0-2) no result; (3-4) Askol
 * draws one battle destiny if unable to otherwise for remainder of turn; (5+) Askol is power +4 for remainder of turn."
 */
public class Achievement_a_warrior_after_all_Tests {
    private static final String ID = "a-warrior-after-all";

    private static VirtualTableScenario table() {
        return B25Table.open(
                new HashMap<>() {{
                    put("rebel", "1_28");       // Rebel Trooper
                }},
                new HashMap<>() {{
                    put("bok", "14_75");        // Bok Askol
                }});
    }

    @Test
    public void AWarriorAfterAllCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("A Warrior After All", row.name());
        assertEquals("Your Bok Askol draws a destiny of 5 or more and is power +4 for the turn.", row.description());
        assertEquals(3, row.points());
        assertEquals("Characters", row.group());
        assertEquals("Dark Side", row.side());
    }

    /** Dark's Bok Askol, at the Marketplace, draws his destiny ({@code destiny} on top) in Dark's deploy phase. */
    private static void bokDrawsDestiny(VirtualTableScenario scn, int destiny) {
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("bok"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.PrepareDSDestiny(destiny);
        scn.DSUseCardAction(scn.GetDSCard("bok"), "Draw destiny");
        scn.PassAllResponses();
    }

    @Test
    public void ADestinyOfFiveEarnsItForDarkOnly() {
        var scn = table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        bokDrawsDestiny(scn, 5);

        // 5: power 1 + 4 = 5.
        assertEquals(5, scn.GetPower(scn.GetDSCard("bok")));
        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
        assertEquals(1, awards.Count(scn.DS, ID));
    }

    @Test
    public void ADestinyOfFourDoesNotEarnIt() {
        var scn = table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        bokDrawsDestiny(scn, 4);

        // 4: the (3-4) result, no power bonus.
        assertEquals(1, scn.GetPower(scn.GetDSCard("bok")));
        awards.AssertNobodyEarned(ID);
    }
}
