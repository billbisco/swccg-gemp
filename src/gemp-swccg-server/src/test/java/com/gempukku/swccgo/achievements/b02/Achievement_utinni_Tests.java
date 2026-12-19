package com.gempukku.swccgo.achievements.b02;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Utinni! (utinni), People, 3 points, Generic.
 * Catalog wording: "You win a battle in which all your characters are Jawas."
 * <p>
 * Jawas (power 1 each) battle at Dark's Tatooine: Marketplace. Nobody draws battle destiny, so power alone decides.
 */
public class Achievement_utinni_Tests {
    private static final String ID = "utinni";

    private static VirtualTableScenario table() {
        return B02Table.open(
                new HashMap<>() {{
                    put("jawa1", "1_012");
                    put("jawa2", "1_012");
                    put("jawa3", "1_012");
                    put("rebel", "1_028");
                }},
                new HashMap<>() {{
                    put("jawa1", "1_182");
                    put("jawa2", "1_182");
                    put("jawa3", "1_182");
                    put("trooper", "1_194");
                }});
    }

    @Test
    public void UtinniCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Utinni!", row.name());
        assertEquals("You win a battle in which all your characters are Jawas.", row.description());
        assertEquals(3, row.points());
        assertEquals("Species", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void ThreeLightJawasWinningABattleEarnItForLightOnly() {
        var scn = table();
        var marketplace = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(marketplace, scn.GetLSCard("jawa1"), scn.GetLSCard("jawa2"), scn.GetLSCard("jawa3"), scn.GetDSCard("trooper"));
        // 1 + 1 + 1 = 3 against 1: Dark owes 2.
        B02Table.lightBattlesAndWins(scn, marketplace, 2);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void ThreeDarkJawasWinningABattleEarnItForDarkOnly() {
        var scn = table();
        var marketplace = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(marketplace, scn.GetDSCard("jawa1"), scn.GetDSCard("jawa2"), scn.GetDSCard("jawa3"), scn.GetLSCard("rebel"));
        // 1 + 1 + 1 = 3 against 1: Light owes 2.
        B02Table.darkBattlesAndWins(scn, marketplace, 2);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void TwoJawasAndARebelTrooperWinningDoNotEarnIt() {
        var scn = table();
        var marketplace = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(marketplace, scn.GetLSCard("jawa1"), scn.GetLSCard("jawa2"), scn.GetLSCard("rebel"), scn.GetDSCard("trooper"));
        // 1 + 1 + 1 = 3 against 1: Light wins, but the Rebel Trooper is no Jawa. Dark owes 2.
        B02Table.lightBattlesAndWins(scn, marketplace, 2);

        awards.AssertNobodyEarned(ID);
    }
}
