package com.gempukku.swccgo.achievements.b16;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.assertEquals;

/**
 * Admiral's Command (admirals-command), Battle, 3 points, Generic.
 * Catalog wording: "Your admiral adds a battle destiny at a system with Imperial Command or Rebel Leadership."
 * Dark: Admiral Chiraneau (9_97) pilots an Imperial-Class Star Destroyer (1_302) in a battle at Tatooine (1_289) against
 * an X-wing (1_146), and Dark plays Imperial Command (9_137) to add one battle destiny. Light: Admiral Ackbar (9_6) pilots
 * a Mon Calamari Star Cruiser (9_79) in a battle at Kashyyyk (2_64) against a TIE Fighter (1_304), and Light plays Rebel
 * Leadership (9_54) to add one battle destiny.
 * Near miss: in the same Dark battle, Imperial Command is played for its other choice, limiting Light to one battle destiny.
 */
public class Achievement_admirals_command_Tests {
    private static final String ID = "admirals-command";

    private static VirtualTableScenario ready() {
        var scn = OrdersHarness.scenario(
                Map.of("kashyyyk", "2_64", "cruiser", "9_79", "ackbar", "9_6", "leadership", "9_54", "xwing", "1_146"),
                Map.of("tatooine", "1_289", "isd", "1_302", "chiraneau", "9_97", "command", "9_137", "tie", "1_304"));
        scn.StartGame();
        var tatooine = scn.GetDSCard("tatooine");
        var kashyyyk = scn.GetLSCard("kashyyyk");
        scn.MoveLocationToTable(tatooine);
        scn.MoveLocationToTable(kashyyyk);
        scn.MoveCardsToLocation(tatooine, scn.GetDSCard("isd"), scn.GetLSCard("xwing"));
        scn.BoardAsPilot(scn.GetDSCard("isd"), scn.GetDSCard("chiraneau"));
        scn.MoveCardsToLocation(kashyyyk, scn.GetLSCard("cruiser"), scn.GetDSCard("tie"));
        scn.BoardAsPilot(scn.GetLSCard("cruiser"), scn.GetLSCard("ackbar"));
        scn.MoveCardsToDSHand(scn.GetDSCard("command"));
        scn.MoveCardsToLSHand(scn.GetLSCard("leadership"));
        return scn;
    }

    /** Dark battles at Tatooine and, at its first battle action, plays Imperial Command for {@code choice}. */
    private static void darkBattlesAndPlaysImperialCommand(VirtualTableScenario scn, String choice) {
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSActivateForceCheat(2);
        scn.DSInitiateBattle(scn.GetDSCard("tatooine"));
        scn.PassBattleStartResponses();
        scn.DSPlayCard(scn.GetDSCard("command"), choice);
        scn.PassAllResponses();
    }

    @Test
    public void ImperialCommandAddingADestinyForChiraneauEarnsItForDarkOnly() {
        var scn = ready();
        var awards = AchievementRecorder.attach(scn);

        darkBattlesAndPlaysImperialCommand(scn, "Add one battle destiny");

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void RebelLeadershipAddingADestinyForAckbarEarnsItForLightOnly() {
        var scn = ready();
        var awards = AchievementRecorder.attach(scn);

        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSActivateForceCheat(2);
        scn.LSInitiateBattle(scn.GetLSCard("kashyyyk"));
        scn.PassBattleStartResponses();
        scn.LSPlayCard(scn.GetLSCard("leadership"), "Add one battle destiny");
        scn.PassAllResponses();

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void ImperialCommandLimitingTheOpponentEarnsNothing() {
        var scn = ready();
        var awards = AchievementRecorder.attach(scn);

        darkBattlesAndPlaysImperialCommand(scn, "Limit opponent to one battle destiny");

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void AdmiralsCommandCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Admiral's Command", row.name());
        assertEquals("Your admiral adds a battle destiny at a system with Imperial Command or Rebel Leadership.", row.description());
        assertEquals(3, row.points());
        assertEquals("Battle", row.group());
        assertEquals("Generic", row.side());
    }
}
