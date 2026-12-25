package com.gempukku.swccgo.cards.set1.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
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

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;

public class Card_1_177_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("garindan", "1_177");
                    put("vader", "1_168");
                    put("stormtrooper", "1_194");
                    put("camp", "1_292");
                    put("fozec", "6_103");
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
    public void GarindanStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("garindan").getBlueprint();

        assertEquals("Garindan", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.PREMIERE, card.getExpansionSet());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.ALIEN);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SPY);
        }});
    }

    private VirtualTableScenario GetGarindanScenario(String rebel) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("camp"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("garindan"), scn.GetLSCard(rebel));
        return scn;
    }

    private int ForceUsedToDeploy(String rebel, String card, boolean sameSite) {
        var scn = GetGarindanScenario(rebel);
        scn.MoveCardsToDSHand(scn.GetDSCard(card));
        scn.EnsureDSForcePile(8);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCardAndPassResponses(scn.GetDSCard(card), sameSite ? scn.GetDSStartingLocation() : scn.GetDSCard("camp"));
        return force - scn.GetDSForcePileCount();
    }

    @Test
    public void GarindanMakesImperialsDeployMinusOneWhereHeIsWithRebelOfAbilityGreaterThanTwo() {
        assertEquals(5, ForceUsedToDeploy("luke", "vader", true));
        assertEquals(6, ForceUsedToDeploy("luke", "vader", false));
        assertEquals(6, ForceUsedToDeploy("trooper", "vader", true));
        assertEquals(2, ForceUsedToDeploy("luke", "fozec", true));
    }

    @Test
    public void GarindanLetsImperialsAtAdjacentSiteMoveThereForFree() {
        for (String rebel : new String[]{"luke", "trooper"}) {
            var scn = GetGarindanScenario(rebel);
            scn.MoveCardsToLocation(scn.GetDSCard("camp"), scn.GetDSCard("stormtrooper"));
            scn.EnsureDSForcePile(3);
            scn.SkipToPhase(Phase.MOVE);
            int force = scn.GetDSForcePileCount();
            scn.DSMoveCard(scn.GetDSCard("stormtrooper"), scn.GetDSStartingLocation());
            scn.PassAllResponses();
            assertAtLocation(scn.GetDSStartingLocation(), scn.GetDSCard("stormtrooper"));
            assertEquals(rebel.equals("luke") ? force : force - 1, scn.GetDSForcePileCount());
        }
    }
}
