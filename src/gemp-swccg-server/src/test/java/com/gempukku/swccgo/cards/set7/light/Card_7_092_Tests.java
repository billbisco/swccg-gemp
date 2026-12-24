package com.gempukku.swccgo.cards.set7.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_7_092_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("hit", "7_92");
                    put("xwing", "1_146");
                    put("xwing2", "1_146");
                }},
                new HashMap<>() {{
                    put("destroyer", "1_302");
                    put("kessel", "1_288");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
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
        var card = scn.GetLSCard("hit").getBlueprint();

        assertEquals("Hit And Run", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SPECIAL_EDITION);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void HitAndRunMovesAnyOrAllOfYourStarshipsAwayAfterWeaponsSegment() {
        var scn = GetScenario();
        //test1: not before the end of the weapons segment
        //test2: the chosen starship moves, the other stays and the battle goes on
        var hit = scn.GetLSCard("hit");
        var xwing = scn.GetLSCard("xwing");
        var xwing2 = scn.GetLSCard("xwing2");
        var destroyer = scn.GetDSCard("destroyer");
        var kessel = scn.GetDSCard("kessel");

        scn.StartGame();
        var dsLocation = scn.GetDSStartingLocation();
        scn.MoveLocationToTable(kessel);
        scn.MoveCardsToLSHand(hit);
        scn.MoveCardsToLocation(dsLocation, destroyer, xwing, xwing2);
        scn.EnsureLSForcePile(6);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(dsLocation);
        scn.PassAllResponses();
        scn.DSPass();
        assertFalse(scn.LSCardPlayAvailable(hit)); //test1
        scn.LSPass();
        scn.LSPlayCard(hit);
        scn.PassAllResponses();
        assertTrue(scn.LSHasCardChoicesAvailable(xwing, xwing2));
        assertFalse(scn.LSHasCardChoiceAvailable(destroyer));
        scn.LSChooseCard(xwing);
        scn.PassAllResponses();
        scn.LSPass();
        scn.PassAllResponses();
        assertAtLocation(kessel, xwing); //test2
        assertAtLocation(dsLocation, xwing2);
    }
}
