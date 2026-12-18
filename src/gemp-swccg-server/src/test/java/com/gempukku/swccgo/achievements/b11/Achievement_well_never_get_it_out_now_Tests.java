package com.gempukku.swccgo.achievements.b11;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * We'll Never Get It Out Now (well-never-get-it-out-now), Ships and places, 1 point, Generic.
 * Catalog wording: "Your starship or vehicle sinks at Dagobah: Swamp."
 * <p>
 * Dagobah: Swamp (4_87): "At end of your turn, your starships and vehicles here 'sink'" (Light side: to Used Pile;
 * Dark side: to bottom of Lost Pile). Light's Snowspeeder (3_69) and Dark's Speeder Bike (8_169) are put there.
 * Detected by a report-only hook in Card4_087 ("sunk-at-dagobah-swamp").
 */
public class Achievement_well_never_get_it_out_now_Tests {
    private static final String ID = "well-never-get-it-out-now";

    @Test
    public void WellNeverGetItOutNowCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("We'll Never Get It Out Now", row.name());
        assertEquals("Your starship or vehicle sinks at Dagobah: Swamp.", row.description());
        assertEquals(1, row.points());
        assertEquals("Ships and places", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void LightsSnowspeederSinkingEarnsItForLightOnly() {
        var scn = scenario();
        scn.StartGame();
        var swamp = scn.GetLSCard("swamp");
        var snowspeeder = scn.GetLSCard("snowspeeder");
        scn.MoveLocationToTable(swamp);
        scn.MoveCardsToLocation(swamp, snowspeeder);
        var awards = AchievementRecorder.attach(scn);

        // Through the end of Light's first turn.
        scn.SkipToLSTurn();
        endTurn(scn);
        assertEquals(scn.DS, scn.gameState().getCurrentPlayerId());

        assertTrue(scn.GetLSUsedPile().contains(snowspeeder));
        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void DarksSpeederBikeSinkingEarnsItForDarkOnly() {
        var scn = scenario();
        scn.StartGame();
        var swamp = scn.GetLSCard("swamp");
        var bike = scn.GetDSCard("bike");
        scn.MoveLocationToTable(swamp);
        scn.MoveCardsToLocation(swamp, bike);
        var awards = AchievementRecorder.attach(scn);

        // Through the end of Dark's first turn.
        endTurn(scn);

        assertEquals(scn.LS, scn.gameState().getCurrentPlayerId());
        assertTrue(scn.GetDSLostPile().contains(bike));
        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void LightsSnowspeederAtTheSwampAtTheEndOfDarksTurnEarnsNothing() {
        var scn = scenario();
        scn.StartGame();
        var swamp = scn.GetLSCard("swamp");
        var snowspeeder = scn.GetLSCard("snowspeeder");
        scn.MoveLocationToTable(swamp);
        scn.MoveCardsToLocation(swamp, snowspeeder);
        var awards = AchievementRecorder.attach(scn);

        // Only Dark's turn ends: Light's vehicles sink only at the end of Light's own turn.
        endTurn(scn);
        assertEquals(scn.LS, scn.gameState().getCurrentPlayerId());

        assertTrue(snowspeeder.getZone().isInPlay());
        awards.AssertNobodyEarned(ID);
    }

    /** The current player draws nothing and ends the turn; the sinking (and its responses) happens at end of turn. */
    private static void endTurn(VirtualTableScenario scn) {
        scn.SkipToPhase(Phase.DRAW);
        scn.PassDrawActions();
        scn.PassAllResponses();
    }

    private static VirtualTableScenario scenario() {
        return B11Table.open(
                new HashMap<>() {{
                    put("swamp", "4_87");
                    put("snowspeeder", "3_69");
                }},
                new HashMap<>() {{
                    put("bike", "8_169");
                }});
    }
}
