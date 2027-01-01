package com.gempukku.swccgo.cards.set4.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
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

public class Card_4_097_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("rebel", "1_28");
                    put("bike", "8_83");
                    put("scout", "1_11");
                }},
                new HashMap<>() {{
                    put("nemet", "4_97");
                    put("tie", "1_304");
                    put("tatooine", "1_289");
                    put("trooper", "1_194");
                    put("mosEisley", "1_295");
                    put("elsewhere", "1_290");
                }},
                20,
                20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void CommanderNemetStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("nemet").getBlueprint();

        assertEquals("Commander Nemet", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(1, card.getLandspeed(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.IMPERIAL);
            add(Icon.DAGOBAH);
            add(Icon.PILOT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.COMMANDER);
        }});
    }

    @Test
    public void CommanderNemetAddsOneToPowerAndManeuverOfAnythingPiloted() {
        var scn = GetScenario();
        var nemet = scn.GetDSCard("nemet");
        var tie = scn.GetDSCard("tie");
        var tatooine = scn.GetDSCard("tatooine");

        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(tatooine, tie);
        scn.BoardAsPilot(tie, nemet);
        assertEquals(2, scn.GetPower(tie));
        assertEquals(4, scn.GetManeuver(tie));
    }

    private boolean SpeederBikeMayReactWithNemetAt(String place) {
        var scn = GetScenario();
        var rebel = scn.GetLSCard("rebel");
        var bike = scn.GetLSCard("bike");
        var scout = scn.GetLSCard("scout");
        var nemet = scn.GetDSCard("nemet");
        var trooper = scn.GetDSCard("trooper");
        var mosEisley = scn.GetDSCard("mosEisley");
        var elsewhere = scn.GetDSCard("elsewhere");
        var dsSite = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveLocationToTable(elsewhere);
        scn.MoveLocationToTable(mosEisley);
        scn.MoveCardsToLocation(dsSite, bike);
        scn.BoardAsPilot(bike, scout);
        scn.MoveCardsToLocation(mosEisley, trooper, rebel);
        scn.MoveCardsToLocation(scn.GetDSCard(place), nemet);
        scn.LSActivateForceCheat(3);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSUseCardAction(mosEisley, "Initiate battle");
        scn.PassForceUseResponses();
        scn.DSPass();
        scn.LSExpectDecision("attle");
        return scn.LSCardActionAvailable(bike);
    }

    @Test
    public void CommanderNemetPreventsOpponentFromReactingToOrFromSameLocation() {
        //test1: Nemet elsewhere; test2: at the battle; test3: at the Speeder Bike
        assertTrue(SpeederBikeMayReactWithNemetAt("elsewhere"));
        assertFalse(SpeederBikeMayReactWithNemetAt("mosEisley")); //test2
        assertFalse(SpeederBikeMayReactWithNemetAt("starting-location")); //test3
    }
}
