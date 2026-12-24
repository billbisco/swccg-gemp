package com.gempukku.swccgo.cards.set4.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_4_097o_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("speeder", "8_83");
                    put("trooper", "1_28");
                    put("luke", "1_19");
                    put("clearing", "8_72");
                }},
                new HashMap<>() {{
                    put("commanderNemet", "4_97o");
                    put("devastator", "1_301");
                    put("system", "1_289");
                    put("tie", "1_304");
                    put("village", "8_164");
                    put("stormtrooper", "1_194");
                }},
                20, 20,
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
        var card = scn.GetDSCard("commanderNemet").getBlueprint();

        assertEquals("Commander Nemet", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.IMPERIAL);
            add(Icon.PILOT);
            add(Icon.DAGOBAH);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.COMMANDER);
        }});
    }

    /** Battle at Forest Clearing with a piloted speeder bike at the adjacent Dense Forest. */
    private void SetUpReact(VirtualTableScenario scn, PhysicalCardImpl initiator) {
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("village"));
        scn.MoveLocationToTable(scn.GetLSCard("clearing"));
        assertTrue(scn.IsAdjacentTo(scn.GetDSCard("village"), scn.GetLSCard("clearing")));
        scn.MoveCardsToLocation(scn.GetDSCard("village"), initiator, scn.GetLSCard("trooper"));
        scn.MoveCardsToLocation(scn.GetLSCard("clearing"), scn.GetLSCard("speeder"));
        scn.BoardAsPilot(scn.GetLSCard("speeder"), scn.GetLSCard("luke"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.EnsureLSForcePile(4);
        scn.DSUseCardAction(scn.GetDSCard("village"), "Initiate battle");
        scn.PassForceUseResponses();
        scn.LSExpectDecision("BATTLE_INITIATED");
    }

    @Test
    public void CommanderNemetAddsOneToPowerAndManeuverOfAnyStarshipHePilots() {
        var scn = GetScenario();
        var system = scn.GetDSCard("system");
        var tie = scn.GetDSCard("tie");
        var commanderNemet = scn.GetDSCard("commanderNemet");

        scn.StartGame();
        scn.MoveLocationToTable(system);
        scn.MoveCardsToLocation(system, tie);
        int power = scn.GetPower(tie);
        int maneuver = scn.GetManeuver(tie);
        scn.BoardAsPilot(tie, commanderNemet);
        assertEquals(power + 1, scn.GetPower(tie));
        assertEquals(maneuver + 1, scn.GetManeuver(tie));
    }

    @Test
    public void CommanderNemetKeepsOpponentFromReactingToSameLocation() {
        var scn = GetScenario();
        var commanderNemet = scn.GetDSCard("commanderNemet");

        SetUpReact(scn, commanderNemet);
        assertFalse(scn.LSActionAvailable("react"));
    }

    @Test
    public void CommanderNemetMustBeThereToKeepOpponentFromReacting() {
        var scn = GetScenario();
        var stormtrooper = scn.GetDSCard("stormtrooper");

        SetUpReact(scn, stormtrooper);
        assertTrue(scn.LSActionAvailable("react"));
    }
}
