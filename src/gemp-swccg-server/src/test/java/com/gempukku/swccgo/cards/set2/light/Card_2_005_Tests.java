package com.gempukku.swccgo.cards.set2.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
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

public class Card_2_005_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("willard", "2_5");
                    put("warRoom", "1_139");
                    put("yavin", "1_135");
                    put("xwing", "1_146");
                    put("ywing", "1_147");
                    put("rebel", "1_28");
                }},
                new HashMap<>() {{
                    put("shortage", "2_116");
                    put("tatooine", "1_289");
                    put("vader", "1_168");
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
    public void CommanderVandenWillardStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("willard").getBlueprint();

        assertEquals("Commander Vanden Willard", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(1, card.getLandspeed(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REBEL);
            add(Icon.A_NEW_HOPE);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.COMMANDER);
            add(Keyword.LEADER);
            add(Keyword.SPY);
        }});
    }

    @Test
    public void CommanderVandenWillardAddsOneToPowerOfRebelStarshipsAtRelatedSystemWhenAtWarRoomYouControl() {
        var scn = GetScenario();
        var willard = scn.GetLSCard("willard");
        var warRoom = scn.GetLSCard("warRoom");
        var yavin = scn.GetLSCard("yavin");
        var xwing = scn.GetLSCard("xwing");
        var ywing = scn.GetLSCard("ywing");
        var tatooine = scn.GetDSCard("tatooine");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        //test1: at the related system; test2: at another system; test3: not while opponent is there too
        scn.MoveLocationToTable(yavin);
        scn.MoveLocationToTable(warRoom);
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(yavin, xwing);
        scn.MoveCardsToLocation(tatooine, ywing);
        assertEquals(3, scn.GetPower(xwing));
        scn.MoveCardsToLocation(warRoom, willard);
        assertEquals(4, scn.GetPower(xwing)); //test1
        assertEquals(2, scn.GetPower(ywing)); //test2
        scn.MoveCardsToLocation(warRoom, vader);
        assertEquals(3, scn.GetPower(xwing)); //test3
    }

    @Test
    public void CommanderVandenWillardMayUseOneForceToCancelAstromechShortageOnTable() {
        var scn = GetScenario();
        var willard = scn.GetLSCard("willard");
        var shortage = scn.GetDSCard("shortage");
        var lsSite = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(lsSite, willard);
        scn.MoveCardsToDSSideOfTable(shortage);
        scn.SkipToLSTurn(Phase.CONTROL);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(willard, "Cancel");
        scn.LSChooseCard(shortage);
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, shortage);
        assertEquals(force - 1, scn.GetLSForcePileCount());
    }

    @Test
    public void CommanderVandenWillardMayCancelAstromechShortageBeingDeployed() {
        var scn = GetScenario();
        var willard = scn.GetLSCard("willard");
        var shortage = scn.GetDSCard("shortage");
        var lsSite = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(lsSite, willard);
        scn.MoveCardsToDSHand(shortage);
        scn.LSActivateForceCheat(2);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(shortage);
        scn.PassForceUseResponses();
        scn.LSUseCardAction(willard, "Cancel");
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, shortage);
    }
}
