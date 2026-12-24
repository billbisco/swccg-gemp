package com.gempukku.swccgo.cards.set4.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_4_133_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>(),
                new HashMap<>() {{
                    put("path", "4_133");
                    put("vader", "1_168");
                    put("motti", "1_164");
                    put("tie", "1_304");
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
    public void DarkPathStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("path").getBlueprint();

        assertEquals("The Dark Path", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.DAGOBAH, card.getExpansionSet());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DAGOBAH);
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void DarkPathDeploysOnYourSideOfTable() {
        var scn = GetScenario();
        var path = scn.GetDSCard("path");

        scn.StartGame();
        scn.MoveCardsToDSHand(path);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSPlayCard(path);
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, path);
    }

    @Test
    public void DarkPathMayPeekAtTopThreeCardsAndPlaceTwoInLostPileOncePerTurn() {
        var scn = GetScenario();
        //test1: the top three cards; two of them must be lost
        //test2: the third stays; once per turn, also in opponent's turn
        var path = scn.GetDSCard("path");
        var vader = scn.GetDSCard("vader");
        var motti = scn.GetDSCard("motti");
        var tie = scn.GetDSCard("tie");

        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(path);
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToTopOfDSReserveDeck(tie, motti, vader);
        scn.DSUseCardAction(path);
        scn.PassAllResponses();
        assertEquals(3, scn.DSGetSelectableCount()); //test1
        assertEquals(2, scn.DSGetChoiceMin());
        assertEquals(2, scn.DSGetChoiceMax());
        scn.DSChooseCards(tie, vader);
        scn.PassAllResponses();
        scn.DSChooseCard(tie); // the order in which they are lost
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, tie, vader);
        assertSame(motti, scn.GetTopOfDSReserveDeck()); //test2
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(path));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPass();
        assertTrue(scn.DSCardActionAvailable(path));
    }
}
