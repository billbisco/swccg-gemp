package com.gempukku.swccgo.cards.set4.light;

import com.gempukku.swccgo.common.CardSubtype;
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

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

public class Card_4_086_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("jungle", "4_86");
                    put("bog", "4_85");
                    put("scurrier", "7_52");
                    put("speeder", "3_69");
                    put("luke", "1_19");
                    put("dagobah", "4_84");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                }}
        );
    }

    @Test
    public void DagobahJungleStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("jungle").getBlueprint();

        assertEquals("Dagobah: Jungle", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.LIGHT_FORCE);
            add(Icon.PLANET);
            add(Icon.EXTERIOR_SITE);
            add(Icon.DAGOBAH);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.JUNGLE);
        }});
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
    }

    @Test
    public void DagobahJungleLightSideCreaturesDeployForTwoLessHere() {
        var scn = GetScenario();
        var jungle = scn.GetLSCard("jungle");
        var scurrier = scn.GetLSCard("scurrier");

        scn.StartGame();
        scn.MoveLocationToTable(jungle);
        scn.MoveCardsToLSHand(scurrier);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(scurrier);
        scn.LSChooseCard(jungle);
        scn.PassAllResponses();
        assertAtLocation(jungle, scurrier);
        assertEquals(force, scn.GetLSForcePileCount());
    }

    @Test
    public void DagobahJungleKeepsVehiclesAndStarshipsAway() {
        var scn = GetScenario();
        var jungle = scn.GetLSCard("jungle");
        var bog = scn.GetLSCard("bog");
        var speeder = scn.GetLSCard("speeder");

        scn.StartGame();
        scn.MoveLocationToTable(jungle);
        scn.MoveLocationToTable(bog);
        scn.MoveCardsToLocation(bog, speeder);
        scn.LSActivateForceCheat(2);
        scn.SkipToLSTurn(Phase.MOVE);
        for (String p : new String[]{"Dark","Light"}) { var q = p.equals("Dark") ? scn.DSGetDecision() : scn.LSGetDecision(); if (q != null) System.out.println("DBG " + p + ": " + q.getText().replaceAll("<[scn.>]*>","") + " " + java.util.Arrays.toString(q.getDecisionParameters().get("actionText")) + java.util.Arrays.toString(q.getDecisionParameters().get("results"))+" sel="+java.util.Arrays.toString(q.getDecisionParameters().get("selectable"))+" min="+java.util.Arrays.toString(q.getDecisionParameters().get("min"))); }
        assertFalse(scn.LSMoveAvailable(speeder));
    }

    @Test
    public void DagobahJungleAddsOneToDarkSideForceGenerationWhenOccupied() {
        var scn = GetScenario();
        var jungle = scn.GetLSCard("jungle");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        scn.MoveLocationToTable(jungle);
        assertEquals(0, scn.game().getModifiersQuerying().getForceGenerationFromLocation(scn.gameState(), jungle, scn.DS), scn.epsilon);
        scn.MoveCardsToLocation(jungle, vader);
        assertEquals(1, scn.game().getModifiersQuerying().getForceGenerationFromLocation(scn.gameState(), jungle, scn.DS), scn.epsilon);
    }
}
