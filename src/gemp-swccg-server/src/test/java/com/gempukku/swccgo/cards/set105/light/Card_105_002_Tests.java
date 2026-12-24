package com.gempukku.swccgo.cards.set105.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_105_002_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("run", "105_2");
                    put("xwing", "1_146");
                    put("ywing", "1_147");
                    put("kessel", "1_126");
                    put("corvette", "1_140");
                }},
                new HashMap<>() {{
                    put("destroyer", "1_302");
                }},
                20, 20,
                StartingSetup.DefaultLSSpaceSystem,
                StartingSetup.DefaultDSSpaceSystem,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void HitAndRunStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("run").getBlueprint();

        assertEquals("Hit And Run", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.FIRST_ANTHOLOGY, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.SPECIAL_EDITION);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void HitAndRunMovesAnyOrAllOfYourStarshipsAwayJustAfterWeaponsSegment() {
        var scn = GetScenario();
        //test1: not before the end of the weapons segment
        //test2: the chosen starship moves for 1 Force, the other stays in the battle
        var run = scn.GetLSCard("run");
        var xwing = scn.GetLSCard("xwing");
        var ywing = scn.GetLSCard("ywing");
        var destroyer = scn.GetDSCard("destroyer");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), xwing, ywing, destroyer);
        scn.MoveCardsToLSHand(run);
        scn.LSActivateForceCheat(6);
        scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        assertFalse(scn.LSCardPlayAvailable(run)); //test1
        scn.PassWeaponsSegmentActions();
        scn.LSPlayCard(run);
        scn.PassAllResponses();
        assertTrue(scn.LSHasCardChoicesAvailable(xwing, ywing));
        assertTrue(scn.LSHasCardChoiceNotAvailable(destroyer));
        int force = scn.GetLSForcePileCount();
        scn.LSChooseCard(xwing);
        scn.LSPass();
        scn.PassAllResponses();
        scn.LSPass();
        scn.PassAllResponses();
        assertEquals(force - 1, scn.GetLSForcePileCount());
        assertAtLocation(scn.GetLSStartingLocation(), xwing); //test2
        assertAtLocation(scn.GetDSStartingLocation(), ywing);
        assertFalse(scn.IsParticipatingInBattle(xwing));
        assertTrue(scn.IsParticipatingInBattle(ywing));
        assertInZone(Zone.TOP_OF_LOST_PILE, run);
    }
}
