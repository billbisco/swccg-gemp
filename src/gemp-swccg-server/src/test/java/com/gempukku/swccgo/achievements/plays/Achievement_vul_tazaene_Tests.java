package com.gempukku.swccgo.achievements.plays;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Vul Tazaene (vul-tazaene), Plays group, 3 points.
 * Catalog wording: "You add 2 to a destiny of 2 with Vul Tazaene."
 * <p>
 * Vul Tazaene adds 2 to Light's battle destiny of 2 at Kiffex with three of Light's starships there (see {@link Vul}). Adding 4 to a 4 at Kiffex is the
 * Superstar row, not this one.
 */
public class Achievement_vul_tazaene_Tests {
    private static final String ID = "vul-tazaene";

    @Test
    public void VulTazaeneCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Vul Tazaene", row.name());
        assertEquals("You add 2 to a destiny of 2 with Vul Tazaene.", row.description());
        assertEquals(3, row.points());
        assertEquals("Characters", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void VulAddingTwoToADestinyOfTwoEarnsItForLightOnly() {
        var scn = Vul.scenario();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        Vul.addsTwoToTwo(scn);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void VulAddingFourToAFourAtKiffexDoesNotEarnIt() {
        var scn = Vul.scenario();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        Vul.doubledAddsFourToFour(scn);

        awards.AssertNobodyEarned(ID);
    }
}
