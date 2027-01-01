package com.gempukku.swccgo.cards.set3.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_3_104_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("first", "3_61");
                    put("second", "3_63");
                    put("third", "3_56");
                    put("trooper", "1_28");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("stormtrooper", "1_194");
                    put("cave", "3_150");
                    put("storm", "3_104");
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
    public void IceStormStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var bp = scn.GetDSCard("storm").getBlueprint();

        assertEquals("Ice Storm", bp.getTitle());
        assertEquals(Side.DARK, bp.getSide());
        assertEquals(Uniqueness.UNIQUE, bp.getUniqueness());
        assertEquals(3, bp.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(bp, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        assertEquals(CardSubtype.MOBILE, bp.getCardSubtype());
        scn.BlueprintIconCheck(bp, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.HOTH);
        }});
        scn.BlueprintKeywordCheck(bp, new ArrayList<>());
    }

    private void DeployStorm(VirtualTableScenario scn, PhysicalCardImpl storm) {
        scn.MoveCardsToDSHand(storm);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(storm);
    }

    @Test
    public void IceStormDeploysOnlyAtOutermostMarkerAndMakesAllCharactersPresentMissing() {
        var scn = GetScenario();
        var first = scn.GetLSCard("first");
        var second = scn.GetLSCard("second");
        var third = scn.GetLSCard("third");
        var trooper = scn.GetLSCard("trooper");
        var luke = scn.GetLSCard("luke");
        var stormtrooper = scn.GetDSCard("stormtrooper");
        var storm = scn.GetDSCard("storm");

        scn.StartGame();
        //test1: only the outermost marker may be chosen; test2: both players' characters there go missing; test3: characters elsewhere do not
        scn.MoveLocationToTable(first);
        scn.MoveLocationToTable(second);
        scn.MoveLocationToTable(third);
        scn.MoveCardsToLocation(third, trooper, stormtrooper);
        scn.MoveCardsToLocation(second, luke);
        DeployStorm(scn, storm);
        assertTrue(scn.DSHasCardChoiceAvailable(third)); //test1
        assertTrue(scn.DSHasCardChoicesNotAvailable(first, second));
        scn.DSChooseCard(third);
        scn.PassAllResponses();
        assertTrue(trooper.isMissing()); //test2
        assertTrue(stormtrooper.isMissing());
        assertFalse(luke.isMissing()); //test3
    }

    @Test
    public void IceStormMovesOneMarkerEachOfYourControlPhasesReversesAtInnermostAndIsLostBeyondOutermost() {
        var scn = GetScenario();
        var first = scn.GetLSCard("first");
        var second = scn.GetLSCard("second");
        var third = scn.GetLSCard("third");
        var storm = scn.GetDSCard("storm");

        scn.StartGame();
        //test1: moves inward; test2: does not move in opponent's turn; test3: reverses at innermost; test4: lost beyond outermost
        scn.MoveLocationToTable(first);
        scn.MoveLocationToTable(second);
        scn.MoveLocationToTable(third);
        DeployStorm(scn, storm);
        scn.DSChooseCard(third);
        scn.PassAllResponses();
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertTrue(scn.IsAttachedTo(third, storm)); //test2
        for (var marker : new PhysicalCardImpl[]{second, first, second, third}) {
            scn.SkipToDSTurn(Phase.CONTROL);
            scn.DSUseCardAction(storm, "Move to next marker");
            scn.PassAllResponses();
            assertTrue(scn.IsAttachedTo(marker, storm)); //test1 test3
            scn.LSPass();
            assertFalse(scn.DSCardActionAvailable(storm, "Move to next marker"));
        }
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSUseCardAction(storm, "Move to next marker");
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, storm); //test4
    }

    @Test
    public void IceStormMovesAtEndOfControlPhaseWhenYouDoNotMoveIt() {
        var scn = GetScenario();
        var second = scn.GetLSCard("second");
        var third = scn.GetLSCard("third");
        var luke = scn.GetLSCard("luke");
        var storm = scn.GetDSCard("storm");

        scn.StartGame();
        scn.MoveLocationToTable(second);
        scn.MoveLocationToTable(third);
        scn.MoveCardsToLocation(second, luke);
        DeployStorm(scn, storm);
        scn.DSChooseCard(third);
        scn.PassAllResponses();
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(scn.IsAttachedTo(second, storm));
        assertTrue(luke.isMissing());
    }

    @Test
    public void IceStormDoesNotMakeCharactersMissingAtInteriorMarkerSite() {
        var scn = GetScenario();
        var trooper = scn.GetLSCard("trooper");
        var stormtrooper = scn.GetDSCard("stormtrooper");
        var cave = scn.GetDSCard("cave");
        var storm = scn.GetDSCard("storm");

        scn.StartGame();
        scn.MoveLocationToTable(cave);
        scn.MoveCardsToLocation(cave, trooper, stormtrooper);
        DeployStorm(scn, storm);
        scn.DSChooseCard(cave);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(cave, storm));
        assertFalse(trooper.isMissing());
        assertFalse(stormtrooper.isMissing());
    }
}
