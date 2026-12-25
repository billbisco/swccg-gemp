package com.gempukku.swccgo.cards.set14.light;

import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** I'll Try Spinning */
public class Card_14_001_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("bravo", "14_54"); // Bravo 2
                    put("ric", "14_29"); // Ric Olie, Bravo Leader
                    put("naboo", "12_78"); // Naboo (Light)
                    put("card", "14_1"); // I'll Try Spinning
                }},
                new HashMap<>() {{
                    put("tie", "1_304"); // TIE Fighter
                    put("pilot", "1_180"); // Imperial Pilot
                    put("landed", "1_304"); // TIE Fighter
                    put("isd", "1_302"); // Imperial-Class Star Destroyer
                    put("atst", "3_156"); // Blizzard Scout 1
                }},
                20, 20,
                StartingSetup.DefaultLSSpaceSystem, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void IllTrySpinningStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("I'll Try Spinning", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(6, card.getDestiny(), VirtualTableScenario.epsilon);
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ADMIRALS_ORDER);
            add(Icon.EPISODE_I);
            add(Icon.THEED_PALACE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
        }});
    }

    /** Bravo 2 with Ric Olie (power and maneuver 9 in total) against a TIE Fighter (power 3 with its pilot). */
    private VirtualTableScenario Fight(int lsDestiny, int dsDestiny) {
        var scn = GetScenario();
        scn.StartGame();
        var system = scn.GetLSStartingLocation();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("card"));
        scn.MoveCardsToLocation(system, scn.GetLSCard("bravo"), scn.GetDSCard("tie"));
        scn.BoardAsPilot(scn.GetLSCard("bravo"), scn.GetLSCard("ric"));
        scn.BoardAsPilot(scn.GetDSCard("tie"), scn.GetDSCard("pilot"));
        scn.SkipToLSTurn(Phase.CONTROL);
        assertEquals(9, scn.GetPower(scn.GetLSCard("bravo")) + scn.GetManeuver(scn.GetLSCard("bravo")));
        assertEquals(3, scn.GetPower(scn.GetDSCard("tie")));
        scn.PrepareLSDestiny(lsDestiny);
        scn.PrepareDSDestiny(dsDestiny);
        scn.LSUseCardAction(scn.GetLSCard("card"));
        scn.LSChooseCard(scn.GetLSCard("bravo"));
        scn.LSChooseCard(scn.GetDSCard("tie"));
        scn.PassAllResponses();
        return scn;
    }

    @Test
    public void IllTrySpinningStarshipWithTheLowestTotalIsLost() {
        var win = Fight(1, 5);
        win.DSDecided("temp0"); // the order of the TIE Fighter and its pilot in the Lost Pile
        win.PassAllResponses();
        assertFalse(win.GetDSCard("tie").getZone().isInPlay());
        assertTrue(win.GetLSCard("bravo").getZone().isInPlay());
        win.DSPass();
        assertFalse(win.LSCardActionAvailable(win.GetLSCard("card")));
        var lose = Fight(0, 7);
        lose.LSDecided("temp0");
        lose.PassAllResponses();
        assertFalse(lose.GetLSCard("bravo").getZone().isInPlay());
        assertTrue(lose.GetDSCard("tie").getZone().isInPlay());
    }

    @Test
    public void IllTrySpinningNobodyLosesAStarshipIfTheTotalsAreEqual() {
        var scn = Fight(1, 7);
        assertTrue(scn.GetLSCard("bravo").getZone().isInPlay());
        assertTrue(scn.GetDSCard("tie").getZone().isInPlay());
    }

    @Test
    public void IllTrySpinningLandedStarfightersAndVehiclesAboardStarshipsAreForfeitZero() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("landed"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("tie"), scn.GetDSCard("isd"));
        scn.BoardAsVehicle(scn.GetDSCard("isd"), scn.GetDSCard("atst"));
        assertTrue(scn.GetForfeit(scn.GetDSCard("landed")) > 0);
        assertTrue(scn.GetForfeit(scn.GetDSCard("atst")) > 0);
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("card"));
        assertEquals(0, scn.GetForfeit(scn.GetDSCard("landed")));
        assertEquals(0, scn.GetForfeit(scn.GetDSCard("atst")));
        assertTrue(scn.GetForfeit(scn.GetDSCard("tie")) > 0);
    }
}
