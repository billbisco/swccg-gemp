package com.gempukku.swccgo.cards.set11.dark;

import com.gempukku.swccgo.cards.ResponseSteps;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Dud Bolt's Podracer */
public class Card_11_096_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("arena", "11_44"); // Tatooine: Podrace Arena
                    put("podracer", "11_47"); // Anakin's Podracer
                    put("neck", "11_38"); // Neck And Neck
                    put("track", "11_37"); // Losing Track
                    put("two", "2_17"); // Rebel Commander
                }},
                new HashMap<>() {{
                    put("race", "11_79"); // Boonta Eve Podrace
                    put("sebulba", "11_97"); // Sebulba's Podracer
                    put("one", "1_194"); // Stormtrooper
                    put("card", "11_96"); // Dud Bolt's Podracer
                }},
                60, 60,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void DudBoltsPodracerStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Dud Bolt's Podracer", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(3, card.getDestiny(), VirtualTableScenario.epsilon);
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EPISODE_I);
            add(Icon.PODRACER);
            add(Icon.TATOOINE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
        }});
    }

    /** A Podrace is on: Light Side has a race destiny of 2, and this Podracer has one of 1 (and adds 1). */
    private VirtualTableScenario Race(boolean sebulba) {
        var scn = GetScenario();
        scn.StartGame();
        var arena = scn.GetLSCard("arena");
        scn.MoveLocationToTable(arena);
        scn.AttachCardsTo(arena, scn.GetDSCard("race"), scn.GetLSCard("podracer"), scn.GetDSCard("card"));
        if (sebulba)
            scn.AttachCardsTo(arena, scn.GetDSCard("sebulba"));
        scn.MoveCardsToLSHand(scn.GetLSCard("neck"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSUseCardAction(scn.GetDSCard("race"), "Initiate a Podrace");
        scn.PassAllResponses();
        scn.StackCardsOn(scn.GetLSCard("podracer"), scn.GetLSCard("two"));
        scn.GetLSCard("two").setRaceDestinyForPlayer(scn.LS);
        scn.StackCardsOn(scn.GetDSCard("card"), scn.GetDSCard("one"));
        scn.GetDSCard("one").setRaceDestinyForPlayer(scn.DS);
        scn.SkipToLSTurn(Phase.DEPLOY);
        return scn;
    }

    @Test
    public void DudBoltsPodracerAddsOneToRaceDestinyHere() {
        var scn = Race(false);
        assertEquals(1 + 1, scn.game().getModifiersQuerying().getHighestRaceTotal(scn.gameState(), scn.DS), VirtualTableScenario.epsilon);
    }

    @Test
    public void DudBoltsPodracerMayBeLostToCancelNeckAndNeckWithSebulbasPodracerOnTable() {
        var scn = Race(true);
        // Losing 1 Force is the cost of Neck And Neck
        scn.LSPlayCard(scn.GetLSCard("neck"));
        scn.PassAllResponses();
        scn.LSPayRemainingForceLossFromReserveDeck();
        ResponseSteps.passUntilOffered(scn, scn.GetDSCard("card"));
        scn.DSUseCardAction(scn.GetDSCard("card"));
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("card"));
        assertInZone(Zone.USED_PILE, scn.GetDSCard("one"));
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("neck"));
        // Dark Side draws race destiny in its next control phase
        scn.SkipToDSTurn(Phase.CONTROL);
        assertTrue(scn.DSCardActionAvailable(scn.GetDSCard("race"), "Draw race destiny"));
        var without = Race(false);
        without.LSPlayCard(without.GetLSCard("neck"));
        without.PassAllResponses();
        without.LSPayRemainingForceLossFromReserveDeck();
        assertFalse(ResponseSteps.isOfferedInResponses(without, without.GetDSCard("card")));
    }

    @Test
    public void DudBoltsPodracerMayBeLostToCancelLosingTrack() {
        var scn = Race(true);
        scn.MoveCardsToLSHand(scn.GetLSCard("track"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.LSPlayCard(scn.GetLSCard("track"), "damaged");
        scn.LSChooseCard(scn.GetDSCard("sebulba"));
        ResponseSteps.passUntilOffered(scn, scn.GetDSCard("card"));
        scn.DSUseCardAction(scn.GetDSCard("card"));
        scn.PassAllResponses();
        assertFalse(scn.GetDSCard("sebulba").isDamaged());
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("card"));
        assertInZone(Zone.USED_PILE, scn.GetDSCard("one"));
    }
}
