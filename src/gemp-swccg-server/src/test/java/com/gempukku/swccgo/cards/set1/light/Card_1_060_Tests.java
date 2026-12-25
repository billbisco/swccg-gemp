package com.gempukku.swccgo.cards.set1.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1_060_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("planners", "1_60");
                    put("warRoom", "1_139");
                    put("jungle", "1_137");
                    put("bay", "1_136");
                    put("yavin", "1_135");
                    put("dantooine", "1_122");
                    put("xwing1", "1_146");
                    put("xwing2", "1_146");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("custom", "1_306");
                    put("pilot", "1_180");
                }}
        );
    }

    @Test
    public void RebelPlannersStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("planners").getBlueprint();

        assertEquals("Rebel Planners", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_SITE);
        }});
    }

    @Test
    public void RebelPlannersDeploysForOneForceOnMassassiWarRoomOrDockingBay() {
        var scn = GetScenario();
        var planners = scn.GetLSCard("planners");
        var warRoom = scn.GetLSCard("warRoom");
        var jungle = scn.GetLSCard("jungle");
        var bay = scn.GetLSCard("bay");

        scn.StartGame();
        scn.MoveLocationToTable(warRoom);
        scn.MoveLocationToTable(jungle);
        scn.MoveLocationToTable(bay);
        scn.MoveCardsToLSHand(planners);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(planners);
        assertTrue(scn.LSHasCardChoicesAvailable(warRoom, bay));
        assertFalse(scn.LSHasCardChoiceAvailable(jungle));
        scn.LSChooseCard(bay);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(bay, planners));
        assertEquals(force - 1, scn.GetLSForcePileCount());
    }

    @Test
    public void RebelPlannersAddsNumberOfYourStarshipsAtRelatedSystem() {
        var scn = GetScenario();
        var planners = scn.GetLSCard("planners");
        var bay = scn.GetLSCard("bay");
        var yavin = scn.GetLSCard("yavin");
        var xwing1 = scn.GetLSCard("xwing1");
        var xwing2 = scn.GetLSCard("xwing2");
        var custom = scn.GetDSCard("custom");
        var pilot = scn.GetDSCard("pilot");

        scn.StartGame();
        scn.MoveLocationToTable(bay);
        scn.MoveLocationToTable(yavin);
        scn.AttachCardsTo(bay, planners);
        scn.MoveCardsToLocation(yavin, xwing1, xwing2, custom);
        scn.BoardAsPilot(custom, pilot);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSStartBattleAndSkipToWeaponsSegment(yavin);
        assertEquals(3 + 3 + 2, scn.GetLSTotalPower());
        assertEquals(2 + 2, scn.GetDSTotalPower());
    }

    @Test
    public void RebelPlannersAddsNothingAtAnotherSystem() {
        var scn = GetScenario();
        var planners = scn.GetLSCard("planners");
        var bay = scn.GetLSCard("bay");
        var dantooine = scn.GetLSCard("dantooine");
        var xwing1 = scn.GetLSCard("xwing1");
        var xwing2 = scn.GetLSCard("xwing2");
        var custom = scn.GetDSCard("custom");
        var pilot = scn.GetDSCard("pilot");

        scn.StartGame();
        scn.MoveLocationToTable(bay);
        scn.MoveLocationToTable(dantooine);
        scn.AttachCardsTo(bay, planners);
        scn.MoveCardsToLocation(dantooine, xwing1, xwing2, custom);
        scn.BoardAsPilot(custom, pilot);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSStartBattleAndSkipToWeaponsSegment(dantooine);
        assertEquals(3 + 3, scn.GetLSTotalPower());
    }
}
