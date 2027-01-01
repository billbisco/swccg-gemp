package com.gempukku.swccgo.achievements.plays;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Vul Tazaene: Superstar (vul-tazaene-superstar), Plays group, 5 points.
 * Catalog wording: "You add 4 to a destiny of 4 with Vul Tazaene while Kiffex is on table."
 * <p>
 * Kiffex (occupied by exactly two of Light's starships) doubles Vul Tazaene: he adds 4 to a battle destiny of 4
 * (see {@link Vul}).
 */
public class Achievement_vul_tazaene_superstar_Tests {
    private static final String ID = "vul-tazaene-superstar";

    @Test
    public void VulTazaeneSuperstarCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Vul Tazaene: Superstar", row.name());
        assertEquals("You add 4 to a destiny of 4 with Vul Tazaene while Kiffex is on table.", row.description());
        assertEquals(5, row.points());
        assertEquals("Characters", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void VulAddingFourToAFourAtKiffexEarnsItForLightOnly() {
        var scn = Vul.scenario();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        Vul.doubledAddsFourToFour(scn);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void VulAddingTwoToATwoWithThreeStarshipsDoesNotEarnIt() {
        var scn = Vul.scenario();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        Vul.addsTwoToTwo(scn);

        awards.AssertNobodyEarned(ID);
    }
}
