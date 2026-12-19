package com.gempukku.swccgo.achievements.b08;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Quick, Jam Their Comlink (quick-jam-their-comlink), Battle, 3 points, Generic.
 * Catalog wording: "You win a battle with your speeder bike piloted by a character."
 * <p>
 * At Endor: Great Forest (8_165): Dark's Speeder Bike (8_169) with a Biker Scout Trooper (8_92, adds 3 to power of
 * any speeder bike he pilots) against Light's Speeder Bike (8_83) with Paploo (8_24, may pilot speeder bikes).
 * No battle destiny is drawn.
 */
public class Achievement_quick_jam_their_comlink_Tests {
    private static final String ID = "quick-jam-their-comlink";

    @Test
    public void QuickJamTheirComlinkCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Quick, Jam Their Comlink", row.name());
        assertEquals("You win a battle with your speeder bike piloted by a character.", row.description());
        assertEquals(3, row.points());
        assertEquals("Vehicles", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void DarkWinningWithAPilotedSpeederBikeEarnsItForDarkOnly() {
        var scn = scenario();
        scn.StartGame();
        var forest = scn.GetDSCard("forest");
        scn.MoveLocationToTable(forest);
        scn.MoveCardsToLocation(forest, scn.GetDSCard("bike"), scn.GetLSCard("trooper"));
        scn.BoardAsPilot(scn.GetDSCard("bike"), scn.GetDSCard("biker"));
        var awards = AchievementRecorder.attach(scn);

        scn.DSActivateForceCheat(2);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(forest);
        scn.SkipToDamageSegment(false);
        assertTrue(scn.DSWonBattle());
        scn.LSPayRemainingBattleDamageFromReserveDeck();
        scn.PassAllResponses();
        assertFalse(scn.IsActiveBattle());

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void LightWinningWithAPilotedSpeederBikeEarnsItForLightOnly() {
        var scn = scenario();
        scn.StartGame();
        var forest = scn.GetDSCard("forest");
        scn.MoveLocationToTable(forest);
        scn.MoveCardsToLocation(forest, scn.GetLSCard("bike"), scn.GetDSCard("imperial"));
        scn.BoardAsPilot(scn.GetLSCard("bike"), scn.GetLSCard("paploo"));
        var awards = AchievementRecorder.attach(scn);

        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(forest);
        scn.SkipToDamageSegment(false);
        assertTrue(scn.LSWonBattle());
        scn.DSPayRemainingBattleDamageFromReserveDeck();
        scn.PassAllResponses();
        assertFalse(scn.IsActiveBattle());

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void WinningWithTheBikerScoutOnFootEarnsNothing() {
        var scn = scenario();
        scn.StartGame();
        var forest = scn.GetDSCard("forest");
        scn.MoveLocationToTable(forest);
        // The Speeder Bike is there but nobody pilots it; the Biker Scout fights on foot.
        scn.MoveCardsToLocation(forest, scn.GetDSCard("bike"), scn.GetDSCard("biker"), scn.GetDSCard("biker2"), scn.GetLSCard("trooper"));
        var awards = AchievementRecorder.attach(scn);

        scn.DSActivateForceCheat(2);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(forest);
        scn.SkipToDamageSegment(false);
        assertTrue(scn.DSWonBattle());
        scn.LSPayRemainingBattleDamageFromReserveDeck();
        scn.PassAllResponses();
        assertFalse(scn.IsActiveBattle());

        awards.AssertNobodyEarned(ID);
    }

    private static VirtualTableScenario scenario() {
        return GroundWar.table(
                new HashMap<>() {{
                    put("bike", "8_83");
                    put("paploo", "8_24");
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("forest", "8_165");
                    put("bike", "8_169");
                    put("biker", "8_92");
                    put("biker2", "8_92");
                    put("imperial", "1_180");
                }});
    }
}
