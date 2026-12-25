package com.gempukku.swccgo.cards.set14.dark;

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

/** DFS-1308 */
public class Card_14_117_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146"); // X-wing
                    put("luke", "1_19"); // Luke Skywalker
                    put("cruiser", "9_74"); // Home One
                    put("ackbar", "9_10"); // Corporal Marmor
                    put("kessel", "1_126"); // Kessel
                }},
                new HashMap<>() {{
                    put("battleship", "12_184"); // Trade Federation Battleship
                    put("other", "14_118"); // DFS-327
                    put("card", "14_117"); // DFS-1308
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void DFS1308StatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("DFS-1308", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(2, card.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(2, card.getPower(), VirtualTableScenario.epsilon);
        assertEquals(3, card.getDeployCost(), VirtualTableScenario.epsilon);
        assertEquals(3, card.getForfeit(), VirtualTableScenario.epsilon);
        assertEquals(2, card.getManeuver(), VirtualTableScenario.epsilon);
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EPISODE_I);
            add(Icon.PILOT);
            add(Icon.PRESENCE);
            add(Icon.STARSHIP);
            add(Icon.THEED_PALACE);
            add(Icon.TRADE_FEDERATION);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DFS_SQUADRON);
            add(Keyword.NO_HYPERDRIVE);
        }});
    }

    private int Cost(boolean battleship) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("kessel"));
        if (battleship)
            scn.MoveCardsToLocation(scn.GetLSCard("kessel"), scn.GetDSCard("battleship"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(scn.GetDSCard("card"));
        scn.DSChooseCard(scn.GetLSCard("kessel"));
        scn.PassAllResponses();
        return force - scn.GetDSForcePileCount();
    }

    @Test
    public void DFS1308DeploysForOneLessWithYourBattleship() {
        assertEquals(3, Cost(false));
        assertEquals(3 - 1, Cost(true));
    }

    @Test
    public void DFS1308LimitsOpponentToOneBattleDestinyWithAnotherDroidStarfighter() {
        for (boolean other : new boolean[] {false, true}) {
            var scn = GetScenario();
            scn.StartGame();
            var system = scn.GetLSCard("kessel");
            scn.MoveLocationToTable(system);
            scn.MoveCardsToLocation(system, scn.GetDSCard("card"), scn.GetLSCard("xwing"));
            if (other)
                scn.MoveCardsToLocation(system, scn.GetDSCard("other"));
            scn.EnsureDSForcePile(3);
            scn.SkipToPhase(Phase.BATTLE);
            scn.DSInitiateBattle(system);
            scn.PassAllResponses();
            assertEquals(other ? 1 : Integer.MAX_VALUE, scn.GetLSBattleDestinyLimit());
        }
    }
}
