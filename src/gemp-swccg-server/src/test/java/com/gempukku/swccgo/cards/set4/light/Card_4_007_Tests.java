package com.gempukku.swccgo.cards.set4.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_4_007_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("jungle", "1_137");
                    put("hothRidge", "3_62");
                    put("trooper", "1_28");
                    put("r2", "2_15");
                    put("luke", "1_19");
                    put("snake", "4_7");
                }},
                new HashMap<>() {{
                    put("stormtrooper", "1_194");
                    put("vader", "1_168");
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
    public void VineSnakeStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var bp = scn.GetLSCard("snake").getBlueprint();

        assertEquals("Vine Snake", bp.getTitle());
        assertEquals(Side.LIGHT, bp.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, bp.getUniqueness());
        assertEquals(3, bp.getDestiny(), scn.epsilon);
        assertEquals(2, bp.getDeployCost(), scn.epsilon);
        assertEquals(0, bp.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(bp, new ArrayList<>() {{
            add(CardType.CREATURE);
        }});
        scn.BlueprintIconCheck(bp, new ArrayList<>() {{
            add(Icon.CREATURE);
            add(Icon.DAGOBAH);
            add(Icon.SELECTIVE_CREATURE);
        }});
        scn.BlueprintKeywordCheck(bp, new ArrayList<>() {{
            add(Keyword.PARASITE);
        }});
    }

    @Test
    public void VineSnakeDeploysToPlanetSiteExceptHoth() {
        var scn = GetScenario();
        var jungle = scn.GetLSCard("jungle");
        var hothRidge = scn.GetLSCard("hothRidge");
        var snake = scn.GetLSCard("snake");

        scn.StartGame();
        //test1: planet site; test2: not a Hoth site; test3: not a site off a planet
        scn.MoveLocationToTable(jungle);
        scn.MoveLocationToTable(hothRidge);
        scn.MoveCardsToLSHand(snake);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(snake);
        assertTrue(scn.LSHasCardChoiceAvailable(jungle)); //test1
        assertTrue(scn.LSHasCardChoicesNotAvailable(hothRidge, scn.GetLSStartingLocation())); //test2 test3
        scn.LSChooseCard(jungle);
        scn.PassAllResponses();
        assertAtLocation(jungle, snake);
    }

    private void AttackDarkSide(VirtualTableScenario scn, PhysicalCardImpl snake) {
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSUseCardAction(snake, "attack");
        scn.PassAllResponses();
        scn.PassWeaponsSegmentActions();
        scn.PassAllResponses();
    }

    @Test
    public void VineSnakeEatsHostWhosePowerReachesZero() {
        var scn = GetScenario();
        var jungle = scn.GetLSCard("jungle");
        var snake = scn.GetLSCard("snake");
        var stormtrooper = scn.GetDSCard("stormtrooper");

        scn.StartGame();
        scn.MoveLocationToTable(jungle);
        scn.MoveCardsToLocation(jungle, snake, stormtrooper);
        AttackDarkSide(scn, snake);
        assertTrue(scn.IsAttachedTo(stormtrooper, snake));
        scn.SkipToPhase(Phase.MOVE);
        scn.PrepareLSDestiny(2);
        scn.LSUseCardAction(snake, "Draw destiny");
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, stormtrooper);
        assertAtLocation(jungle, snake);
    }

    @Test
    public void VineSnakeAttachesToHostAndSapsItsPowerEveryMovePhaseUntilItIsEaten() {
        var scn = GetScenario();
        var jungle = scn.GetLSCard("jungle");
        var snake = scn.GetLSCard("snake");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        //test1: attached with X = 0; test2: destiny > ability adds 1 to X; test3: destiny = ability does not; test4: eaten at power 0
        scn.MoveLocationToTable(jungle);
        scn.MoveCardsToLocation(jungle, snake, vader);
        AttackDarkSide(scn, snake);
        assertTrue(scn.IsAttachedTo(vader, snake)); //test1
        assertEquals(6, scn.GetPower(vader));

        scn.SkipToPhase(Phase.MOVE);
        scn.PrepareLSDestiny(7);
        scn.LSUseCardAction(snake, "Draw destiny");
        scn.PassAllResponses();
        assertEquals(5, scn.GetPower(vader)); //test2

        scn.SkipToDSTurn(Phase.MOVE);
        scn.PrepareLSDestiny(6);
        scn.DSPass();
        scn.LSUseCardAction(snake, "Draw destiny");
        scn.PassAllResponses();
        assertEquals(5, scn.GetPower(vader)); //test3
    }
}
