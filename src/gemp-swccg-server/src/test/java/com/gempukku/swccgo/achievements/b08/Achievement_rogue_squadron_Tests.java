package com.gempukku.swccgo.achievements.b08;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Rogue Squadron (rogue-squadron), Ships and places, 5 points, Light Side.
 * Catalog wording: "You have Rogue 1, Rogue 2, Rogue 3 and Rogue 4 on table at once, each of them piloted."
 * <p>
 * Rogue 1 (3_66), Rogue 2 (3_67), Rogue 3 (3_68) and Rogue 4 (7_154) have no permanent pilots. Rogue 1-3 are piloted
 * by Commander Luke Skywalker (3_3), Zev Senesca (3_27) and Derek 'Hobbie' Klivian (3_5); Light then deploys a
 * Rebel Pilot (1_27) as the pilot of Rogue 4 (or, for the near miss, aboard Rogue 3).
 */
public class Achievement_rogue_squadron_Tests {
    private static final String ID = "rogue-squadron";

    @Test
    public void RogueSquadronCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Rogue Squadron", row.name());
        assertEquals("You have Rogue 1, Rogue 2, Rogue 3 and Rogue 4 on table at once, each of them piloted.", row.description());
        assertEquals(5, row.points());
        assertEquals("Ships and places", row.group());
        assertEquals("Light Side", row.side());
    }

    @Test
    public void PilotingRogue4EarnsItForLightOnly() {
        var scn = scenario();
        var awards = setUp(scn);
        var rogue4 = scn.GetLSCard("rogue4");
        assertFalse(Filters.piloted.accepts(scn.game(), rogue4));

        lightDeploysThePilotAboard(scn, rogue4);

        assertTrue(Filters.piloted.accepts(scn.game(), rogue4));
        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void Rogue4StillUnpilotedEarnsNothing() {
        var scn = scenario();
        var awards = setUp(scn);

        lightDeploysThePilotAboard(scn, scn.GetLSCard("rogue3"));

        assertFalse(Filters.piloted.accepts(scn.game(), scn.GetLSCard("rogue4")));
        awards.AssertNobodyEarned(ID);
    }

    private static AchievementRecorder setUp(VirtualTableScenario scn) {
        scn.StartGame();
        var ridge = scn.GetLSCard("ridge");
        scn.MoveLocationToTable(ridge);
        scn.MoveCardsToLocation(ridge, scn.GetLSCard("rogue1"), scn.GetLSCard("rogue2"), scn.GetLSCard("rogue3"), scn.GetLSCard("rogue4"));
        scn.BoardAsPilot(scn.GetLSCard("rogue1"), scn.GetLSCard("luke"));
        scn.BoardAsPilot(scn.GetLSCard("rogue2"), scn.GetLSCard("zev"));
        scn.BoardAsPilot(scn.GetLSCard("rogue3"), scn.GetLSCard("hobbie"));
        return AchievementRecorder.attach(scn);
    }

    private static void lightDeploysThePilotAboard(VirtualTableScenario scn, com.gempukku.swccgo.game.PhysicalCardImpl vehicle) {
        var pilot = scn.GetLSCard("pilot");
        scn.MoveCardsToLSHand(pilot);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(pilot);
        scn.LSChooseCard(vehicle);
        scn.LSExpectDecision("capacity slot");
        scn.LSChoose("Pilot");
        scn.PassAllResponses();
        assertEquals(vehicle, pilot.getAttachedTo());
    }

    private static VirtualTableScenario scenario() {
        return GroundWar.table(
                new HashMap<>() {{
                    put("ridge", "3_62");
                    put("rogue1", "3_66");
                    put("rogue2", "3_67");
                    put("rogue3", "3_68");
                    put("rogue4", "7_154");
                    put("luke", "3_3");
                    put("zev", "3_27");
                    put("hobbie", "3_5");
                    put("pilot", "1_27");
                }},
                new HashMap<>());
    }
}
