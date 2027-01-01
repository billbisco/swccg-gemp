package com.gempukku.swccgo.cards.set7.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_7_212_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("onearm", "7_212");
                    put("wampa", "3_93");
                    put("wampa2", "3_93");
                    put("cave", "3_150");
                    put("perimeter", "3_144");
                    put("mynock", "4_110");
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
    public void OneArmStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("onearm").getBlueprint();

        assertEquals("One-Arm", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(6, card.getDeployCost(), scn.epsilon);
        assertEquals(0, card.getForfeit(), scn.epsilon);
        assertEquals(3, card.getFerocity(), scn.epsilon);
        scn.BlueprintModelTypeCheck(card, new ArrayList<>() {{ add(ModelType.SNOW); }});
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.CREATURE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CREATURE);
            add(Icon.SPECIAL_EDITION);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.WAMPA);
        }});
    }

    @Test
    public void OneArmDeploysOnlyToWampaCave() {
        var scn = GetScenario();
        var onearm = scn.GetDSCard("onearm");
        var cave = scn.GetDSCard("cave");
        var perimeter = scn.GetDSCard("perimeter");

        scn.StartGame();
        scn.MoveLocationToTable(perimeter);
        scn.MoveLocationToTable(cave);
        scn.MoveCardsToDSHand(onearm);
        scn.DSActivateForceCheat(8);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(onearm);
        assertTrue(scn.DSHasCardChoiceAvailable(cave));
        assertEquals(1, scn.DSGetCardChoiceCount());
        scn.DSChooseCard(cave);
        scn.PassAllResponses();
        assertAtLocation(cave, onearm);
    }

    @Test
    public void OneArmHabitatIsHothSites() {
        var scn = GetScenario();
        var onearm = scn.GetDSCard("onearm");
        var cave = scn.GetDSCard("cave");
        var perimeter = scn.GetDSCard("perimeter");

        scn.StartGame();
        scn.MoveLocationToTable(perimeter);
        scn.MoveLocationToTable(cave);
        scn.MoveCardsToLocation(cave, onearm);
        var habitat = onearm.getBlueprint().getHabitatFilter(scn.game(), onearm);
        assertTrue(habitat.accepts(scn.game(), perimeter));
        assertFalse(habitat.accepts(scn.game(), scn.GetDSStartingLocation()));
    }

    @Test
    public void OneArmMakesAllWampasSelectiveCreaturesForRemainderOfGame() {
        var scn = GetScenario();
        //test1: before
        //test2: while he is on table
        //test3: after he has left table
        var onearm = scn.GetDSCard("onearm");
        var wampa = scn.GetDSCard("wampa");
        var cave = scn.GetDSCard("cave");
        var perimeter = scn.GetDSCard("perimeter");

        scn.StartGame();
        scn.MoveLocationToTable(perimeter);
        scn.MoveLocationToTable(cave);
        scn.MoveCardsToLocation(perimeter, wampa);
        assertEquals(0, scn.GetIconCount(wampa, Icon.SELECTIVE_CREATURE)); //test1
        scn.MoveCardsToDSHand(onearm);
        scn.DSActivateForceCheat(8);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(onearm);
        scn.DSChooseCard(cave);
        scn.PassAllResponses();
        assertTrue(scn.GetIconCount(wampa, Icon.SELECTIVE_CREATURE) > 0); //test2
        assertTrue(scn.GetIconCount(onearm, Icon.SELECTIVE_CREATURE) > 0);
        scn.MoveCardsToTopOfDSLostPile(onearm);
        scn.SkipToPhase(Phase.MOVE);
        assertTrue(scn.GetIconCount(wampa, Icon.SELECTIVE_CREATURE) > 0); //test3
    }
}
