package com.gempukku.swccgo.cards.set3.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.function.BooleanSupplier;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_3_118_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("corridor", "3_58");
                }},
                new HashMap<>() {{
                    put("collapse", "3_118");
                    put("walker", "3_155");
                    put("defensive", "3_144");
                    put("ridge", "3_149");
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
    public void CollapsingCorridorStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("collapse").getBlueprint();

        assertEquals("Collapsing Corridor", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.HOTH, card.getExpansionSet());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.HOTH);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Passes responses until the condition holds. */
    private void PassResponsesUntil(VirtualTableScenario scn, BooleanSupplier condition) {
        for (int i = 0; i < 40 && !condition.getAsBoolean(); i++) {
            assertTrue(scn.GetCurrentDecision().getText().contains("esponses"));
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        assertTrue(condition.getAsBoolean());
    }

    /** The AT-AT moves between two marker sites; the Defensive Perimeter (3rd) is the innermost on table. */
    private void Move(VirtualTableScenario scn, PhysicalCardImpl from, PhysicalCardImpl to) {
        var collapse = scn.GetDSCard("collapse");
        var walker = scn.GetDSCard("walker");
        scn.MoveCardsToDSHand(collapse);
        scn.MoveCardsToLocation(from, walker);
        scn.SkipToPhase(Phase.MOVE);
        scn.EnsureDSForcePile(4);
        scn.DSUseCardAction(walker);
        scn.DSChooseCard(to);
        scn.PassForceUseResponses();
    }

    /** The AT-AT moves to the 3rd marker and the Interrupt targets the Echo Corridor. */
    private void TargetEchoCorridor(VirtualTableScenario scn, int destiny) {
        var corridor = scn.GetLSCard("corridor");
        var collapse = scn.GetDSCard("collapse");
        var defensive = scn.GetDSCard("defensive");
        var ridge = scn.GetDSCard("ridge");
        scn.MoveLocationToTable(corridor);
        scn.MoveLocationToTable(defensive);
        scn.MoveLocationToTable(ridge);
        Move(scn, ridge, defensive);
        PassResponsesUntil(scn, () -> scn.DSAnyDecisionsAvailable() && !scn.GetDSAvailableActions().isEmpty());
        scn.PrepareDSDestiny(destiny);
        scn.DSPlayCard(collapse);
        assertEquals(1, scn.DSGetCardChoiceCount());
        scn.DSChooseCard(corridor);
        scn.PassAllResponses();
    }

    @Test
    public void CollapsingCorridorCollapsesUndergroundHothSiteIfDestinyIsGreaterThanMarkerNumber() {
        var scn = GetScenario();
        var corridor = scn.GetLSCard("corridor");
        var collapse = scn.GetDSCard("collapse");

        scn.StartGame();
        TargetEchoCorridor(scn, 4);
        assertTrue(corridor.isCollapsed());
        assertInZone(Zone.LOST_PILE, collapse);
    }

    @Test
    public void CollapsingCorridorDoesNotCollapseSiteIfDestinyEqualsMarkerNumber() {
        var scn = GetScenario();
        var corridor = scn.GetLSCard("corridor");

        scn.StartGame();
        TargetEchoCorridor(scn, 3);
        assertFalse(corridor.isCollapsed());
    }

    @Test
    public void CollapsingCorridorMayNotBePlayedWhenATATMovesToAnotherMarker() {
        var scn = GetScenario();
        var corridor = scn.GetLSCard("corridor");
        var walker = scn.GetDSCard("walker");
        var defensive = scn.GetDSCard("defensive");
        var ridge = scn.GetDSCard("ridge");

        scn.StartGame();
        scn.MoveLocationToTable(corridor);
        scn.MoveLocationToTable(defensive);
        scn.MoveLocationToTable(ridge);
        Move(scn, defensive, ridge);
        for (int i = 0; i < 20 && scn.GetCurrentDecision().getText().contains("esponses"); i++) {
            assertFalse(scn.DSAnyDecisionsAvailable() && !scn.GetDSAvailableActions().isEmpty());
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        assertAtLocation(ridge, walker);
    }
}
