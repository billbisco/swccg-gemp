package com.gempukku.swccgo.cards.set1116.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1116_037_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("shield", "1116_37");
                    put("luke", "1_19");
                    put("fire", "7_60");
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("st1", "1_194");
                    put("st2", "1_194");
                    put("cantina", "1_290");
                    put("alderaan", "1_281");
                    put("tie", "1_304");
                }},
                30, 30,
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
    public void SimpleTricksAndNonsenseStatsAndIconsMatchPrintedCard() {
        var scn = GetScenario();
        var bp = scn.GetLSCard("shield").getBlueprint();
        assertEquals("Simple Tricks And Nonsense", bp.getTitle());
        assertEquals(Side.LIGHT, bp.getSide());
        assertEquals(Uniqueness.UNIQUE, bp.getUniqueness());
        assertEquals(0, bp.getDestiny(), scn.epsilon);
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_16, bp.getExpansionSet());
        assertEquals(Rarity.V, bp.getRarity());
        scn.BlueprintCardTypeCheck(bp, new ArrayList<>() {{
            add(CardType.DEFENSIVE_SHIELD);
        }});
        scn.BlueprintIconCheck(bp, new ArrayList<>() {{
            add(Icon.DEFENSIVE_SHIELD);
            add(Icon.REFLECTIONS_III);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(bp, new ArrayList<Keyword>());
    }

    /** Dark Side is at the Alderaan system (no Dark Side icons) and occupies the given number of battlegrounds. */
    private VirtualTableScenario table(int darkBattlegrounds, boolean lightAtBattleground) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("cantina"));
        scn.MoveLocationToTable(scn.GetDSCard("alderaan"));
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("shield"));
        scn.MoveCardsToLocation(scn.GetDSCard("alderaan"), scn.GetDSCard("tie"));
        if (darkBattlegrounds > 0) {
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("st1"));
        }
        if (darkBattlegrounds > 1) {
            scn.MoveCardsToLocation(scn.GetDSCard("cantina"), scn.GetDSCard("st2"));
        }
        if (lightAtBattleground) {
            scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("luke"));
        }
        return scn;
    }

    private boolean drainHurts(VirtualTableScenario scn, PhysicalCardImpl location) {
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSForceDrainAt(location);
        scn.PassAllResponses();
        return scn.AwaitingLSForceLossPayment();
    }

    @Test
    public void SimpleTricksAndNonsenseCancelsOpponentsDrainAtNonBattleground() {
        var scn = table(1, true);
        assertFalse(drainHurts(scn, scn.GetDSCard("alderaan")));
    }

    @Test
    public void SimpleTricksAndNonsenseDoesNotCancelDrainAtBattleground() {
        var scn = table(1, true);
        assertTrue(drainHurts(scn, scn.GetDSStartingLocation()));
    }

    @Test
    public void SimpleTricksAndNonsenseDoesNotCancelDrainWhileOpponentOccupiesTwoBattlegrounds() {
        var scn = table(2, true);
        assertTrue(drainHurts(scn, scn.GetDSCard("alderaan")));
    }

    @Test
    public void SimpleTricksAndNonsenseDoesNotCancelDrainUnlessYouOccupyBattleground() {
        var scn = table(1, false);
        assertTrue(drainHurts(scn, scn.GetDSCard("alderaan")));
    }

    /** Draw Their Fire lets the player who initiates a battle retrieve 1 Force. */
    private int retrievedByDarkSide(int darkBattlegrounds) {
        var scn = table(darkBattlegrounds, true);
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("fire"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("st1"), scn.GetLSCard("trooper"));
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSFiller(1), scn.GetDSFiller(2));
        scn.DSActivateForceCheat(3);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(scn.GetDSStartingLocation());
        for (int i = 0; i < 10 && !scn.AwaitingDSWeaponsSegmentActions(); i++) {
            scn.PassAllResponses();
            if (scn.AwaitingLSForceLossPayment()) {
                scn.LSPayForceLossFromReserveDeck();
            }
        }
        assertTrue(scn.AwaitingDSWeaponsSegmentActions());
        return 2 - scn.GetDSLostPileCount();
    }

    @Test
    public void SimpleTricksAndNonsenseCancelsOpponentsForceRetrievalOnlyWhileOpponentOccupiesLessThanTwoBattlegrounds() {
        assertEquals(0, retrievedByDarkSide(1));
        assertEquals(1, retrievedByDarkSide(2));
    }
}
