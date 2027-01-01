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

public class Card_3_141_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("t1", "1_28");
                    put("t2", "1_28");
                    put("t3", "1_28");
                    put("luke", "1_19");
                    put("ridge", "3_62");
                }},
                new HashMap<>() {{
                    put("wall", "3_141");
                    put("walker", "3_155");
                    put("perimeter", "3_144");
                    put("plains", "3_148");
                    put("dstrooper", "1_194");
                    put("empty", "3_157");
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
    public void WallOfFireStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("wall").getBlueprint();

        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.HOTH, card.getExpansionSet());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.HOTH);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    /** The AT-AT is at the Defensive Perimeter with two Rebel troopers and Luke; a third trooper is at the adjacent site. */
    private void WalkerAtPerimeter(VirtualTableScenario scn, PhysicalCardImpl atat) {
        var t1 = scn.GetLSCard("t1");
        var t2 = scn.GetLSCard("t2");
        var t3 = scn.GetLSCard("t3");
        var luke = scn.GetLSCard("luke");
        var ridge = scn.GetLSCard("ridge");
        var wall = scn.GetDSCard("wall");
        var perimeter = scn.GetDSCard("perimeter");
        var plains = scn.GetDSCard("plains");
        var dstrooper = scn.GetDSCard("dstrooper");
        scn.MoveLocationToTable(perimeter);
        scn.MoveLocationToTable(ridge);
        scn.MoveLocationToTable(plains);
        scn.MoveCardsToLocation(perimeter, atat, t1, t2, luke, dstrooper);
        scn.MoveCardsToLocation(ridge, t3);
        scn.MoveCardsToDSHand(wall);
        scn.SkipToPhase(Phase.CONTROL);
    }

    @Test
    public void WallOfFireMakesTargetedTroopersAtSameOrAdjacentExteriorSiteLostWhenDestinyExceedsTheirNumber() {
        var scn = GetScenario();
        //test1: any number of the opponent's troopers, not Luke or a stormtrooper
        //test2: 4 against three of them
        var t1 = scn.GetLSCard("t1");
        var t2 = scn.GetLSCard("t2");
        var t3 = scn.GetLSCard("t3");
        var luke = scn.GetLSCard("luke");
        var ridge = scn.GetLSCard("ridge");
        var wall = scn.GetDSCard("wall");
        var walker = scn.GetDSCard("walker");
        var perimeter = scn.GetDSCard("perimeter");
        var dstrooper = scn.GetDSCard("dstrooper");

        scn.StartGame();
        WalkerAtPerimeter(scn, walker);
        assertTrue(scn.IsAdjacentTo(perimeter, ridge));
        scn.DSPlayCard(wall);
        scn.DSChooseCard(walker);
        scn.PrepareDSDestiny(4);
        assertTrue(scn.DSHasCardChoicesAvailable(t1, t2, t3));
        assertTrue(scn.DSHasCardChoicesNotAvailable(luke, dstrooper)); //test1
        assertEquals(3, scn.DSGetChoiceMax());
        scn.DSChooseCards(t1, t2, t3);
        scn.PassAllResponsesUntil("lost");
        scn.DSChooseCard(t1);
        scn.PassAllResponsesUntil("lost");
        scn.DSChooseCard(t2);
        scn.PassAllResponsesUntil("");
        assertInZone(Zone.LOST_PILE, t1, t2, t3, wall); //test2
    }

    @Test
    public void WallOfFireDoesNothingWhenDestinyEqualsNumberOfTroopers() {
        var scn = GetScenario();
        //test1: 2 against two of them
        var t1 = scn.GetLSCard("t1");
        var t2 = scn.GetLSCard("t2");
        var wall = scn.GetDSCard("wall");
        var walker = scn.GetDSCard("walker");
        var perimeter = scn.GetDSCard("perimeter");

        scn.StartGame();
        WalkerAtPerimeter(scn, walker);
        scn.DSPlayCard(wall);
        scn.DSChooseCard(walker);
        scn.PrepareDSDestiny(2);
        scn.DSChooseCards(t1, t2);
        scn.PassAllResponsesUntil("");
        assertAtLocation(perimeter, t1, t2); //test1
    }

    @Test
    public void WallOfFireCannotBePlayedWithUnpilotedAtAt() {
        var scn = GetScenario();
        var wall = scn.GetDSCard("wall");
        var empty = scn.GetDSCard("empty");

        scn.StartGame();
        WalkerAtPerimeter(scn, empty);
        assertFalse(scn.DSCardPlayAvailable(wall));
    }

    @Test
    public void WallOfFireCannotTargetTroopersTwoSitesAway() {
        var scn = GetScenario();
        var t1 = scn.GetLSCard("t1");
        var ridge = scn.GetLSCard("ridge");
        var wall = scn.GetDSCard("wall");
        var walker = scn.GetDSCard("walker");
        var perimeter = scn.GetDSCard("perimeter");
        var plains = scn.GetDSCard("plains");

        scn.StartGame();
        scn.MoveLocationToTable(perimeter);
        scn.MoveLocationToTable(ridge);
        scn.MoveLocationToTable(plains);
        scn.MoveCardsToLocation(perimeter, walker);
        scn.MoveCardsToLocation(plains, t1);
        scn.MoveCardsToDSHand(wall);
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.IsAdjacentTo(perimeter, plains));
        assertFalse(scn.DSCardPlayAvailable(wall));
    }
}
