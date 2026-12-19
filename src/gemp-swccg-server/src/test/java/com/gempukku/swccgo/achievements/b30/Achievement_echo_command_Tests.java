package com.gempukku.swccgo.achievements.b30;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Echo Command (echo-command), Ships and places, 1 point, Light Side.
 * Catalog wording: "You control Hoth: Echo Command Center with 1 or more of your leaders there."
 * <p>
 * Hoth: Echo Command Center (War Room) (3_57; light side: "If you control, with X leaders here, your total power is +X
 * in battles at Hoth locations."). General Carlist Rieekan (3_10) is a leader; a Rebel Trooper (1_28) is not.
 */
public class Achievement_echo_command_Tests {
    private static final String ID = "echo-command";

    private static VirtualTableScenario table() {
        var scn = B30Table.open(
                new HashMap<>() {{
                    put("echo", "3_57");
                    put("rieekan", "3_10");
                    put("rebel", "1_28");
                }},
                new HashMap<>() {{
                    put("trooper", "1_194");
                }});
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("echo"));
        return scn;
    }

    @Test
    public void EchoCommandCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Echo Command", row.name());
        assertEquals("You control Hoth: Echo Command Center with 1 or more of your leaders there.", row.description());
        assertEquals(1, row.points());
        assertEquals("Ships and places", row.group());
        assertEquals("Light Side", row.side());
    }

    @Test
    public void RieekanTakingTheEmptyCommandCenterEarnsItForLightOnly() {
        var scn = table();
        var awards = AchievementRecorder.attach(scn);

        B30Table.lightDeploys(scn, scn.GetLSCard("rieekan"), scn.GetLSCard("echo"), 4);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void RieekanBesideAStormtrooperDoesNotControlIt() {
        var scn = table();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(scn.GetLSCard("echo"), scn.GetDSCard("trooper"));

        B30Table.lightDeploys(scn, scn.GetLSCard("rieekan"), scn.GetLSCard("echo"), 4);

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void ARebelTrooperAloneThereDoesNotEarnIt() {
        var scn = table();
        var awards = AchievementRecorder.attach(scn);

        B30Table.lightDeploys(scn, scn.GetLSCard("rebel"), scn.GetLSCard("echo"), 4);

        awards.AssertNobodyEarned(ID);
    }
}
