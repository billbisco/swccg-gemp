package com.gempukku.swccgo.cards.set7.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_7_283_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("corvette", "1_140");
                    put("xwing", "1_146");
                }},
                new HashMap<>() {{
                    put("fondor", "7_283");
                    put("executor", "4_167");
                    put("dantooine", "1_282");
                    put("tie", "1_304");
                    put("vader", "1_168");
                }},
                40,
                40,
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
    public void FondorStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("fondor").getBlueprint();

        assertEquals("Fondor", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DARK_FORCE);
            add(Icon.LIGHT_FORCE);
            add(Icon.PLANET);
            add(Icon.SPECIAL_EDITION);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        assertEquals(CardSubtype.SYSTEM, card.getCardSubtype());
assertEquals(6, card.getParsec());
    }

    @Test
    public void FondorExecutorDeploysForFiveLessHere() {
        var scn = GetScenario();
        var fondor = scn.GetDSCard("fondor");
        var executor = scn.GetDSCard("executor");
        var dantooine = scn.GetDSCard("dantooine");

        scn.StartGame();
        scn.MoveLocationToTable(fondor);
        scn.MoveLocationToTable(dantooine);
        scn.MoveCardsToDSHand(executor);
        scn.DSActivateForceCheat(12);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(executor);
        scn.DSChooseCard(fondor);
        scn.PassAllResponses();
        assertAtLocation(fondor, executor);
        assertEquals(force - (15 - 5), scn.GetDSForcePileCount());
    }

    @Test
    public void FondorWeakensOpponentsCorellianCorvettesWhileDarkSideOccupies() {
        var scn = GetScenario();
        var corvette = scn.GetLSCard("corvette");
        var fondor = scn.GetDSCard("fondor");
        var dantooine = scn.GetDSCard("dantooine");
        var tie = scn.GetDSCard("tie");

        scn.StartGame();
        //test1: nothing without occupying
        //test2: forfeit -4 and deploy +1
        scn.MoveLocationToTable(fondor);
        scn.MoveLocationToTable(dantooine);
        scn.MoveCardsToLocation(dantooine, corvette);
        assertEquals(8, scn.GetForfeit(corvette)); //test1
        assertEquals(4, scn.GetDeployCost(corvette)); //test1
        scn.MoveCardsToLocation(fondor, tie);
        assertEquals(8 - 4, scn.GetForfeit(corvette)); //test2
        assertEquals(4 + 1, scn.GetDeployCost(corvette)); //test2
    }

    @Test
    public void FondorSubtractsOneFromLightSideForceDrain() {
        var scn = GetScenario();
        var xwing = scn.GetLSCard("xwing");
        var fondor = scn.GetDSCard("fondor");

        scn.StartGame();
        scn.MoveLocationToTable(fondor);
        scn.MoveCardsToLocation(fondor, xwing);
        assertEquals(2 - 1, scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), fondor, scn.LS), scn.epsilon);
    }

    @Test
    public void FondorKeepsExecutorFromDeployingWhileLightSideControls() {
        var scn = GetScenario();
        var xwing = scn.GetLSCard("xwing");
        var fondor = scn.GetDSCard("fondor");
        var executor = scn.GetDSCard("executor");
        var dantooine = scn.GetDSCard("dantooine");
        var tie = scn.GetDSCard("tie");

        scn.StartGame();
        //test1: not even elsewhere while Light Side controls
        //test2: may deploy when Light Side does not control
        scn.MoveLocationToTable(fondor);
        scn.MoveLocationToTable(dantooine);
        scn.MoveCardsToLocation(fondor, xwing);
        scn.MoveCardsToDSHand(executor);
        scn.DSActivateForceCheat(16);
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.DSDeployAvailable(executor)); //test1
        scn.MoveCardsToLocation(fondor, tie);
        scn.SkipToLSTurn();
        scn.SkipToDSTurn(Phase.DEPLOY);
        assertTrue(scn.DSDeployAvailable(executor)); //test2
    }
}
