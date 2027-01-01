package com.gempukku.swccgo.cards.set4.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_4_160_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("station", "4_160");
                    put("executor", "4_167");
                    put("comm", "4_159");
                    put("holo", "4_161");
                    put("motti", "1_164");
                    put("trooper", "1_194");
                    put("tatooine", "1_289");
                    put("hoth", "3_143");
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
    public void ExecutorControlStationStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("station").getBlueprint();

        assertEquals("Executor: Control Station", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DAGOBAH);
            add(Icon.DARK_FORCE);
            add(Icon.INTERIOR_SITE);
            add(Icon.MOBILE);
            add(Icon.STARSHIP_SITE);
            add(Icon.SCOMP_LINK);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        assertEquals(1, card.getIconCount(Icon.DARK_FORCE));
        assertEquals(0, card.getIconCount(Icon.LIGHT_FORCE));
    }

    @Test
    public void ExecutorControlStationExecutorPowerPlusOneForEachExecutorSiteWithImperialLeaderHere() {
        var scn = GetScenario();
        var station = scn.GetDSCard("station");
        var executor = scn.GetDSCard("executor");
        var comm = scn.GetDSCard("comm");
        var motti = scn.GetDSCard("motti");
        var trooper = scn.GetDSCard("trooper");
        var tatooine = scn.GetDSCard("tatooine");

        //test1: no leader; test2: leader and one, then two Executor sites; test3: leader elsewhere
        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveLocationToTable(station);
        scn.MoveCardsToLocation(tatooine, executor);
        scn.MoveCardsToLocation(station, trooper);
        assertEquals(12, scn.GetPower(executor)); //test1
        scn.MoveCardsToLocation(station, motti);
        assertEquals(12 + 1, scn.GetPower(executor)); //test2
        scn.MoveLocationToTable(comm);
        assertEquals(12 + 2, scn.GetPower(executor)); //test2
        scn.MoveCardsToLocation(comm, motti);
        assertEquals(12, scn.GetPower(executor)); //test3
    }

    private VirtualTableScenario DarkSideMovePhase(boolean lightControls) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("tatooine"));
        scn.MoveLocationToTable(scn.GetDSCard("hoth"));
        scn.MoveLocationToTable(scn.GetDSCard("station"));
        scn.MoveCardsToLocation(scn.GetDSCard("tatooine"), scn.GetDSCard("executor"));
        scn.MoveCardsToLocation(scn.GetDSCard("station"), scn.GetLSCard("luke"));
        if (!lightControls) {
            scn.MoveCardsToLocation(scn.GetDSCard("station"), scn.GetDSCard("trooper"));
        }
        scn.LSActivateForceCheat(4);
        scn.SkipToPhase(Phase.MOVE);
        return scn;
    }

    @Test
    public void ExecutorControlStationLightSideMovesExecutorDuringDarkSidesMovePhaseIfControlled() {
        //test1: Dark Side may not; test2: Light Side may
        var scn = DarkSideMovePhase(true);
        var executor = scn.GetDSCard("executor");
        var hoth = scn.GetDSCard("hoth");
        assertFalse(scn.DSMoveAvailable(executor)); //test1
        scn.DSPass();
        scn.LSMoveCard(executor, hoth);
        scn.PassAllResponses();
        assertAtLocation(hoth, executor); //test2
    }

    @Test
    public void ExecutorControlStationDarkSideMovesExecutorIfLightSideDoesNotControl() {
        //test1: Dark Side may; test2: Light Side may not
        var scn = DarkSideMovePhase(false);
        var executor = scn.GetDSCard("executor");
        assertTrue(scn.DSMoveAvailable(executor)); //test1
        scn.DSPass();
        scn.LSExpectDecision("ove");
        assertFalse(scn.LSMoveAvailable(executor)); //test2
    }
}
