package com.gempukku.swccgo.cards.set13.light;

import com.gempukku.swccgo.cards.ResponseSteps;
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

/** Diversionary Tactics */
public class Card_13_014_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("red", "1_146"); // X-wing
                    put("luke", "1_19"); // Luke Skywalker
                    put("xwing", "1_146"); // X-wing
                    put("sense", "1_109"); // Sense
                    put("card", "13_14"); // Diversionary Tactics
                }},
                new HashMap<>() {{
                    put("tie", "1_304"); // TIE Fighter
                    put("tie2", "1_304"); // TIE Fighter
                    put("pilot", "1_180"); // Imperial Pilot
                    put("sense", "1_267"); // Sense
                }},
                20, 20,
                StartingSetup.DefaultLSSpaceSystem, StartingSetup.DefaultDSSpaceSystem,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void DiversionaryTacticsStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Diversionary Tactics", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(4, card.getDestiny(), VirtualTableScenario.epsilon);
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.REFLECTIONS_III);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
        }});
    }

    /** A battle at a system: Luke pilots the X-wing; the Imperial Pilot is in one of the two TIEs. */
    private VirtualTableScenario GetBattle(boolean withEmptyTie) {
        var scn = GetScenario();
        scn.StartGame();
        var system = scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(system, scn.GetLSCard("red"), scn.GetDSCard("tie"));
        if (withEmptyTie)
            scn.MoveCardsToLocation(system, scn.GetDSCard("tie2"));
        scn.BoardAsPilot(scn.GetLSCard("red"), scn.GetLSCard("luke"));
        scn.BoardAsPilot(scn.GetDSCard("tie"), scn.GetDSCard("pilot"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.MoveCardsToDSHand(scn.GetDSCard("sense"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(system);
        scn.PassAllResponses();
        return scn;
    }

    @Test
    public void DiversionaryTacticsMakesBothStarfightersPowerZeroAndTheTargetForfeitZero() {
        var scn = GetBattle(true);
        assertTrue(scn.GetPower(scn.GetLSCard("red")) > 0);
        scn.EnsureDSForcePile(2);
        scn.LSPlayCard(scn.GetLSCard("card"));
        scn.LSChooseCard(scn.GetLSCard("red"));
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetDSCard("tie")));
        scn.LSChooseCard(scn.GetDSCard("tie2"));
        // Immune to Sense
        assertFalse(ResponseSteps.isOfferedInResponses(scn, scn.GetDSCard("sense")));
        assertEquals(0, scn.GetPower(scn.GetLSCard("red")));
        assertEquals(0, scn.GetPower(scn.GetDSCard("tie2")));
        assertEquals(0, scn.GetForfeit(scn.GetDSCard("tie2")));
        assertTrue(scn.GetForfeit(scn.GetLSCard("red")) > 0);
        assertTrue(scn.GetPower(scn.GetDSCard("tie")) > 0);
    }

    @Test
    public void DiversionaryTacticsNeedsAnOpponentsStarfighterWithoutACharacterAboard() {
        var scn = GetBattle(false);
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("card")));
    }
}
