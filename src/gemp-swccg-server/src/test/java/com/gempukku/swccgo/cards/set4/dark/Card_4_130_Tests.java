package com.gempukku.swccgo.cards.set4.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_4_130_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146");
                    put("bigOneLight", "4_82");
                }},
                new HashMap<>() {{
                    put("fieldA", "4_155");
                    put("anoat", "4_154");
                    put("bigOne", "4_156");
                    put("tie", "1_304");
                    put("asteroid", "4_130");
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
    public void RogueAsteroidStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var bp = scn.GetDSCard("asteroid").getBlueprint();

        assertEquals("Rogue Asteroid", bp.getTitle());
        assertEquals(Side.DARK, bp.getSide());
        assertEquals(Uniqueness.DIAMOND_1, bp.getUniqueness());
        assertEquals(4, bp.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(bp, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        assertEquals(CardSubtype.MOBILE, bp.getCardSubtype());
        scn.BlueprintIconCheck(bp, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.DAGOBAH);
        }});
        scn.BlueprintKeywordCheck(bp, new ArrayList<>());
    }

    private void DeployAsteroid(VirtualTableScenario scn, PhysicalCardImpl asteroid, PhysicalCardImpl sector) {
        scn.MoveCardsToDSHand(asteroid);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(asteroid);
        scn.DSChooseCard(sector);
        scn.PassAllResponses();
        scn.DSChoose("Left");
        scn.PassAllResponses();
    }

    @Test
    public void RogueAsteroidMovesToNextAsteroidSectorEveryMovePhase() {
        var scn = GetScenario();
        var fieldA = scn.GetDSCard("fieldA");
        var anoat = scn.GetDSCard("anoat");
        var bigOne = scn.GetDSCard("bigOne");
        var asteroid = scn.GetDSCard("asteroid");

        scn.StartGame();
        //test1: moves in your move phase; test2: moves again, reversing direction, in opponent's
        scn.MoveLocationToTable(anoat);
        scn.MoveLocationToTable(fieldA);
        scn.MoveLocationToTable(bigOne);
        DeployAsteroid(scn, asteroid, fieldA);
        scn.SkipToPhase(Phase.MOVE);
        scn.DSUseCardAction(asteroid, "Move to next sector");
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(bigOne, asteroid)); //test1
        scn.SkipToLSTurn(Phase.MOVE);
        scn.SkipToPhase(Phase.DRAW);
        assertTrue(scn.IsAttachedTo(fieldA, asteroid)); //test2
    }

    @Test
    public void RogueAsteroidAddsTwoToAsteroidDestinyWherePresent() {
        var scn = GetScenario();
        var xwing = scn.GetLSCard("xwing");
        var fieldA = scn.GetDSCard("fieldA");
        var anoat = scn.GetDSCard("anoat");
        var asteroid = scn.GetDSCard("asteroid");

        scn.StartGame();
        //test1: 3 + 2 > maneuver 4
        scn.MoveLocationToTable(anoat);
        scn.MoveLocationToTable(fieldA);
        scn.MoveCardsToLocation(fieldA, xwing);
        scn.AttachCardsTo(fieldA, asteroid);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.PrepareDSDestiny(3);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, xwing); //test1
    }

    @Test
    public void RogueAsteroidDoesNotAddToAsteroidDestinyAtOtherSectors() {
        var scn = GetScenario();
        var xwing = scn.GetLSCard("xwing");
        var fieldA = scn.GetDSCard("fieldA");
        var anoat = scn.GetDSCard("anoat");
        var bigOne = scn.GetDSCard("bigOne");
        var asteroid = scn.GetDSCard("asteroid");

        scn.StartGame();
        scn.MoveLocationToTable(anoat);
        scn.MoveLocationToTable(fieldA);
        scn.MoveLocationToTable(bigOne);
        scn.MoveCardsToLocation(fieldA, xwing);
        scn.AttachCardsTo(bigOne, asteroid);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.PrepareDSDestiny(3);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.PassAllResponses();
        assertAtLocation(fieldA, xwing);
    }
}
