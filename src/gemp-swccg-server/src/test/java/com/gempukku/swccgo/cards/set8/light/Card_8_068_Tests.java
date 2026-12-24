package com.gempukku.swccgo.cards.set8.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_8_068_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("endor", "8_68");
                    put("xwing", "1_146");
                    put("sullust", "9_60");
                    put("rendezvous", "7_123");
                    put("kessel", "1_126");
                }},
                new HashMap<>() {{
                    put("tie", "1_304");
                    put("trooper", "1_194");
                    put("forest", "8_158");
                    put("star", "1_302");
                }},
                20, 20,
                StartingSetup.DefaultLSSpaceSystem,
                StartingSetup.DefaultDSSpaceSystem,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void EndorStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("endor").getBlueprint();

        assertEquals("Endor", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.ENDOR, card.getExpansionSet());
        assertArrayEquals(new int[]{2, 2}, new int[]{card.getIconCount(Icon.DARK_FORCE), card.getIconCount(Icon.LIGHT_FORCE)});
        assertEquals(8, card.getParsec());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ENDOR);
            add(Icon.PLANET);
            add(Icon.DARK_FORCE);
            add(Icon.LIGHT_FORCE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    private float Drain(VirtualTableScenario scn, String player) {
        return scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), scn.GetLSCard("endor"), player);
    }

    @Test
    public void EndorLightSideForceDrainIsMinusOneHere() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("endor"));
        scn.MoveCardsToLocation(scn.GetLSCard("endor"), scn.GetLSCard("xwing"));
        assertEquals(2 - 1, Drain(scn, VirtualTableScenario.LS), scn.epsilon);
    }

    @Test
    public void EndorDarkSideForceDrainIsMinusOneWithoutImperialsOnEndor() {
        var scn = GetScenario();
        //test1: none; test2: one elsewhere; test3: one at an Endor site
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("endor"));
        scn.MoveLocationToTable(scn.GetDSCard("forest"));
        scn.MoveCardsToLocation(scn.GetLSCard("endor"), scn.GetDSCard("tie"));
        assertEquals(2 - 1, Drain(scn, VirtualTableScenario.DS), scn.epsilon); //test1
        scn.MoveCardsToLocation(scn.GetDSCard("forest"), scn.GetDSCard("trooper"));
        assertEquals(2, Drain(scn, VirtualTableScenario.DS), scn.epsilon); //test3
    }

    private int ForceUsedToMoveFrom(String system) {
        var scn = GetScenario();
        var xwing = scn.GetLSCard("xwing");
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("endor"));
        scn.MoveLocationToTable(scn.GetLSCard(system));
        scn.MoveCardsToLocation(scn.GetLSCard(system), xwing);
        scn.SkipToLSTurn(Phase.MOVE);
        int force = scn.GetLSForcePileCount();
        scn.LSMoveCard(xwing, scn.GetLSCard("endor"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSCard("endor"), xwing);
        return force - scn.GetLSForcePileCount();
    }

    @Test
    public void EndorYourStarshipMovesHereFromSullustOrRendezvousPointForOneForceLess() {
        assertEquals(0, ForceUsedToMoveFrom("sullust"));
        assertEquals(0, ForceUsedToMoveFrom("rendezvous"));
        assertEquals(1, ForceUsedToMoveFrom("kessel"));
    }
}
