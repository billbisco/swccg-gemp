package com.gempukku.swccgo.cards.set4.light;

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

/** Egregious Pilot Error */
public class Card_4_050_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("dest", "1_28"); // Rebel Trooper
                    put("card", "4_50"); // Egregious Pilot Error
                }},
                new HashMap<>() {{
                    put("isd", "1_302"); // Imperial-Class Star Destroyer
                    put("isd2", "1_302"); // Imperial-Class Star Destroyer
                    put("vic", "2_155"); // Victory-Class Star Destroyer
                    put("tie", "1_304"); // TIE Fighter
                    put("p1", "1_180"); // Imperial Pilot
                    put("p2", "1_180"); // Imperial Pilot
                }},
                20, 20,
                StartingSetup.DefaultLSSpaceSystem, StartingSetup.DefaultDSSpaceSystem,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void EgregiousPilotErrorStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Egregious Pilot Error", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(4, card.getDestiny(), VirtualTableScenario.epsilon);
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DAGOBAH);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
        }});
    }

    /** Dark Side's control phase: two capital starships together at a system, a third one alone. */
    private VirtualTableScenario Play(int destiny) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("isd"), scn.GetDSCard("isd2"), scn.GetDSCard("tie"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("vic"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPass();
        scn.PrepareLSDestiny(destiny);
        scn.LSPlayCard(scn.GetLSCard("card"));
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetLSStartingLocation()));
        scn.LSChooseCard(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        return scn;
    }

    /** Destiny - 1 must be less than two starships. */
    @Test
    public void EgregiousPilotErrorStopsTheCapitalStarshipsUntilTheEndOfYourNextTurn() {
        var scn = Play(2);
        scn.SkipToPhase(Phase.MOVE);
        scn.LSPass();
        scn.EnsureDSForcePile(4);
        assertFalse(scn.DSMoveAvailable(scn.GetDSCard("isd")));
        assertFalse(scn.DSMoveAvailable(scn.GetDSCard("isd2")));
        assertTrue(scn.DSMoveAvailable(scn.GetDSCard("vic")));
        scn.SkipToLSTurn();
        scn.SkipToDSTurn(Phase.MOVE);
        scn.EnsureDSForcePile(4);
        assertTrue(scn.DSMoveAvailable(scn.GetDSCard("isd")));
    }

    @Test
    public void EgregiousPilotErrorFailsIfDestinyMinusOneIsNotLessThanTheStarships() {
        var scn = Play(3);
        scn.SkipToPhase(Phase.MOVE);
        scn.LSPass();
        scn.EnsureDSForcePile(4);
        assertTrue(scn.DSMoveAvailable(scn.GetDSCard("isd")));
    }

    @Test
    public void EgregiousPilotErrorIsPlayableOnlyInOpponentsControlPhase() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("isd"), scn.GetDSCard("isd2"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSPass();
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("card")));
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("card")));
    }
}
