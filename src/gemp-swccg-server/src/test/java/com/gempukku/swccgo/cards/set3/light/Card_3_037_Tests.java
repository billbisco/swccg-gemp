package com.gempukku.swccgo.cards.set3.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_3_037_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("first", "3_61");
                    put("second", "3_63");
                    put("third", "3_56");
                    put("trooper", "1_28");
                    put("luke", "1_19");
                    put("storm", "3_37");
                }},
                new HashMap<>() {{
                    put("stormtrooper", "1_194");
                    put("cave", "3_150");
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
        var bp = scn.GetLSCard("storm").getBlueprint();

        assertEquals("Ice Storm", bp.getTitle());
        assertEquals(Side.LIGHT, bp.getSide());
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
        scn.MoveCardsToLSHand(storm);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(storm);
    }

    @Test
    public void IceStormDeploysOnlyAtOutermostMarkerAndMakesAllCharactersPresentMissing() {
        var scn = GetScenario();
        var first = scn.GetLSCard("first");
        var second = scn.GetLSCard("second");
        var third = scn.GetLSCard("third");
        var trooper = scn.GetLSCard("trooper");
        var luke = scn.GetLSCard("luke");
        var storm = scn.GetLSCard("storm");
        var stormtrooper = scn.GetDSCard("stormtrooper");

        scn.StartGame();
        //test1: only the outermost marker may be chosen; test2: both players' characters there go missing; test3: characters elsewhere do not
        scn.MoveLocationToTable(first);
        scn.MoveLocationToTable(second);
        scn.MoveLocationToTable(third);
        scn.MoveCardsToLocation(third, trooper, stormtrooper);
        scn.MoveCardsToLocation(second, luke);
        DeployStorm(scn, storm);
        assertTrue(scn.LSHasCardChoiceAvailable(third)); //test1
        assertTrue(scn.LSHasCardChoicesNotAvailable(first, second));
        scn.LSChooseCard(third);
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
        var storm = scn.GetLSCard("storm");

        scn.StartGame();
        //test1: moves inward; test2: does not move in opponent's turn; test3: reverses at innermost; test4: lost beyond outermost
        scn.MoveLocationToTable(first);
        scn.MoveLocationToTable(second);
        scn.MoveLocationToTable(third);
        DeployStorm(scn, storm);
        scn.LSChooseCard(third);
        scn.PassAllResponses();
        scn.SkipToDSTurn(Phase.DEPLOY);
        assertTrue(scn.IsAttachedTo(third, storm)); //test2
        for (var marker : new PhysicalCardImpl[]{second, first, second, third}) {
            scn.SkipToLSTurn(Phase.CONTROL);
            scn.LSUseCardAction(storm, "Move to next marker");
            scn.PassAllResponses();
            assertTrue(scn.IsAttachedTo(marker, storm)); //test1 test3
            scn.DSPass();
            assertFalse(scn.LSCardActionAvailable(storm, "Move to next marker"));
        }
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSUseCardAction(storm, "Move to next marker");
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, storm); //test4
    }

    @Test
    public void IceStormMovesAtEndOfControlPhaseWhenYouDoNotMoveIt() {
        var scn = GetScenario();
        var second = scn.GetLSCard("second");
        var third = scn.GetLSCard("third");
        var luke = scn.GetLSCard("luke");
        var storm = scn.GetLSCard("storm");

        scn.StartGame();
        scn.MoveLocationToTable(second);
        scn.MoveLocationToTable(third);
        scn.MoveCardsToLocation(second, luke);
        DeployStorm(scn, storm);
        scn.LSChooseCard(third);
        scn.PassAllResponses();
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(scn.IsAttachedTo(second, storm));
        assertTrue(luke.isMissing());
    }
}
