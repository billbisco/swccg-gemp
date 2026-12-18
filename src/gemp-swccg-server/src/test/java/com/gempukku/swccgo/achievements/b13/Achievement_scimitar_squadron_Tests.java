package com.gempukku.swccgo.achievements.b13;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.assertEquals;

/**
 * Scimitar Squadron (scimitar-squadron), Ships and places, 3 points, Dark Side.
 * Dark's TIE Bomber (4_173) and three Scimitar Squadron TIEs (9_168, all TIE/sa) beat Light's X-wing (1_146) at
 * Kashyyyk (2_64). Near miss: a TIE Fighter (1_304) in place of the third Scimitar Squadron TIE.
 */
public class Achievement_scimitar_squadron_Tests {
    private static final String ID = "scimitar-squadron";

    private static VirtualTableScenario ready(String fourth) {
        var scn = TieHarness.scenario(
                Map.of("kashyyyk", "2_64", "xwing", "1_146"),
                Map.of("bomber", "4_173", "scimitar1", "9_168", "scimitar2", "9_168", "scimitar3", "9_168", "tie", "1_304"));
        scn.StartGame();
        var kashyyyk = scn.GetLSCard("kashyyyk");
        scn.MoveLocationToTable(kashyyyk);
        scn.MoveCardsToLocation(kashyyyk, scn.GetLSCard("xwing"), scn.GetDSCard("bomber"), scn.GetDSCard("scimitar1"),
                scn.GetDSCard("scimitar2"), scn.GetDSCard(fourth));
        return scn;
    }

    @Test
    public void ScimitarSquadronCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Scimitar Squadron", row.name());
        assertEquals("You win a battle at a system or sector in which all your starships are TIE Bombers (TIE/sa).", row.description());
        assertEquals(3, row.points());
        assertEquals("Ships and places", row.group());
        assertEquals("Dark Side", row.side());
    }
    @Test
    public void FourTieBombersWinningAtKashyyykEarnItForDarkOnly() {
        var scn = ready("scimitar3");
        var awards = AchievementRecorder.attach(scn);

        // TIE Bomber 1 + three Scimitar Squadron TIEs 1 each = 4 against the X-wing's 3: Light owes 1.
        TieHarness.darkWinsBattle(scn, scn.GetLSCard("kashyyyk"), 1);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void ATieFighterAmongTheWinnersEarnsNothing() {
        var scn = ready("tie");
        var awards = AchievementRecorder.attach(scn);

        // TIE Bomber 1 + two Scimitar Squadron TIEs 1 each + TIE Fighter 1 = 4 against the X-wing's 3: Light owes 1.
        TieHarness.darkWinsBattle(scn, scn.GetLSCard("kashyyyk"), 1);

        awards.AssertNobodyEarned(ID);
    }
}
