package com.gempukku.swccgo.achievements.b26;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.assertEquals;

/**
 * Duros Navigator (duros-navigator), People, 3 points, Light Side.
 * Catalog wording: "You win a battle in which your starship or vehicle is piloted by your character with Ellorrs
 * Madak while your Leslomy Tacema is at the Audience Chamber."
 * <p>
 * Ellorrs Madak (1_49): "Deploy on your pilot. Adds 1 to power of anything that character pilots." Leslomy Tacema
 * (6_26): "While at Audience Chamber, adds 2 to the power bonus provided by Ellorrs Madak." A Rebel Pilot (1_27)
 * flies an X-wing (1_146; power 3, +2 for the pilot) at Kashyyyk (2_64) against Dark's TIE Fighter (1_304, power 1,
 * permanent pilot). Leslomy waits at Jabba's Palace: Audience Chamber (6_81). Nobody draws battle destiny.
 */
public class Achievement_duros_navigator_Tests {
    private static final String ID = "duros-navigator";

    private static VirtualTableScenario table() {
        return B26Table.open(
                Map.of("leslomy", "6_26", "chamber", "6_81", "kashyyyk", "2_64", "xwing", "1_146", "pilot", "1_27", "ellorrs", "1_49"),
                Map.of("tie", "1_304"));
    }

    @Test
    public void DurosNavigatorCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Duros Navigator", row.name());
        assertEquals("You win a battle in which your starship or vehicle is piloted by your character with Ellorrs Madak while your Leslomy Tacema is at the Audience Chamber.", row.description());
        assertEquals(3, row.points());
        assertEquals("Characters", row.group());
        assertEquals("Light Side", row.side());
    }

    /** The Audience Chamber and Kashyyyk on table; the piloted X-wing and the TIE Fighter at Kashyyyk; Leslomy at the Audience Chamber or at Light's Chasm Walkway. */
    private static PhysicalCardImpl spaceTable(VirtualTableScenario scn, boolean leslomyAtTheChamber) {
        var kashyyyk = scn.GetLSCard("kashyyyk");
        var chamber = scn.GetLSCard("chamber");
        scn.MoveLocationToTable(chamber);
        scn.MoveLocationToTable(kashyyyk);
        scn.MoveCardsToLocation(kashyyyk, scn.GetLSCard("xwing"), scn.GetDSCard("tie"));
        scn.BoardAsPilot(scn.GetLSCard("xwing"), scn.GetLSCard("pilot"));
        scn.MoveCardsToLocation(leslomyAtTheChamber ? chamber : scn.GetLSStartingLocation(), scn.GetLSCard("leslomy"));
        return kashyyyk;
    }

    /** Light deploys Ellorrs Madak on the Rebel Pilot aboard the X-wing. */
    private static void deployEllorrsMadak(VirtualTableScenario scn) {
        scn.MoveCardsToLSHand(scn.GetLSCard("ellorrs"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSActivateForceCheat(6);
        scn.LSDeployCard(scn.GetLSCard("ellorrs"));
        scn.LSChooseCard(scn.GetLSCard("pilot"));
        scn.PassAllResponses();
        assertEquals(scn.GetLSCard("pilot"), scn.GetLSCard("ellorrs").getAttachedTo());
    }

    @Test
    public void WinningWithEllorrsMadakWhileLeslomyIsAtTheChamberEarnsItForLightOnly() {
        var scn = table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        var kashyyyk = spaceTable(scn, true);
        deployEllorrsMadak(scn);
        // X-wing 3 + pilot 2 + Ellorrs Madak 1 + Leslomy's 2 = 8.
        assertEquals(8, scn.GetPower(scn.GetLSCard("xwing")), scn.epsilon);

        // 8 against 1: Dark owes 7.
        B26Table.lightBattlesAndWins(scn, kashyyyk, 7);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
        assertEquals(1, awards.Count(scn.LS, ID));
    }

    @Test
    public void WinningWithEllorrsMadakWhileLeslomyIsElsewhereEarnsNothing() {
        var scn = table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        var kashyyyk = spaceTable(scn, false);
        deployEllorrsMadak(scn);
        // Leslomy is at Cloud City: Chasm Walkway: 3 + 2 + 1 = 6.
        assertEquals(6, scn.GetPower(scn.GetLSCard("xwing")), scn.epsilon);

        B26Table.lightBattlesAndWins(scn, kashyyyk, 5);

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void WinningWithoutEllorrsMadakEarnsNothing() {
        var scn = table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        var kashyyyk = spaceTable(scn, true);

        // 3 + 2 = 5 against 1: Dark owes 4.
        B26Table.lightBattlesAndWins(scn, kashyyyk, 4);

        awards.AssertNobodyEarned(ID);
    }
}
