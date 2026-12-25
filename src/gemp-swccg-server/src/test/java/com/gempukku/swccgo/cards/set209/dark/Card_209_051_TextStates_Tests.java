package com.gempukku.swccgo.cards.set209.dark;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.time.LocalDate;

import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.DS;
import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.LS;
import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.inLostPile;
import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.start;
import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.step;
import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.stepTo;
import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Xizor's Palace: Sewer as first printed (209_51o): retrieves [Reflections II] Dash, or with three battlegrounds a
 * Black Sun agent, into hand.
 */
public class Card_209_051_TextStates_Tests {
    private static VirtualTableScenario withSewer(String sewer) {
        var scn = start("dash=10_6 han=1_11 trooper=1_28", "sewer=" + sewer + " bg1=1_293 bg2=1_290 st1=1_194 st2=1_194 st3=1_194 xizor=10_45 vader=1_168");
        for (String site : new String[]{"sewer", "bg1", "bg2"})
            scn.MoveLocationToTable(scn.GetDSCard(site));
        return scn;
    }

    @Test
    public void XizorsPalaceSewerPrintedTextRetrievesDashIntoHand() {
        //test1: Dash only, not Han the Corellian; test2: into hand; test3: once per game
        var scn = withSewer("209_51o");
        var sewer = scn.GetDSCard("sewer");
        scn.MoveCardsToLocation(sewer, scn.GetLSCard("trooper"));
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("dash"), scn.GetLSCard("han"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSUseCardAction(sewer, "Retrieve");
        for (int i = 0; i < 10 && !scn.AwaitingDSControlPhaseActions(); i++) {
            if (mayChoose(scn, LS, scn.GetLSCard("dash"))) {
                assertFalse(mayChoose(scn, LS, scn.GetLSCard("han"))); //test1
                scn.LSChooseCard(scn.GetLSCard("dash"));
            }
            else
                step(scn);
        }
        assertInHand(scn.GetLSCard("dash")); //test2
        assertTrue(inLostPile(scn.GetLSCard("han")));
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(sewer, "Retrieve")); //test3
    }

    @Test
    public void XizorsPalaceSewerPrintedTextRetrievesABlackSunAgentIntoHandWithThreeBattlegrounds() {
        //test1: two battlegrounds are not enough; test2: Prince Xizor into hand, nothing given up; test3: once per game
        var scn = withSewer("209_51o");
        var sewer = scn.GetDSCard("sewer");
        scn.MoveCardsToLocation(scn.GetDSCard("bg1"), scn.GetDSCard("st1"));
        scn.MoveCardsToLocation(scn.GetDSCard("bg2"), scn.GetDSCard("st2"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSCard("xizor"), scn.GetDSCard("vader"));
        scn.DSPass();
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(sewer, "Retrieve")); //test1
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("st3"));
        stepTo(scn, DS, Phase.MOVE);
        int hand = scn.GetDSHandCount();
        scn.DSUseCardAction(sewer, "Retrieve");
        for (int i = 0; i < 10 && inLostPile(scn.GetDSCard("xizor")); i++) {
            if (mayChoose(scn, DS, scn.GetDSCard("xizor"))) {
                assertFalse(mayChoose(scn, DS, scn.GetDSCard("vader")));
                scn.DSChooseCard(scn.GetDSCard("xizor"));
            }
            else
                step(scn);
        }
        assertInHand(scn.GetDSCard("xizor")); //test2
        assertEquals(hand + 1, scn.GetDSHandCount());
        stepTo(scn, DS, Phase.DRAW);
        assertFalse(scn.DSCardActionAvailable(sewer, "Retrieve")); //test3
    }

    @Test
    public void XizorsPalaceSewerPrintedTextState() {
        var sewer = withSewer("209_51o").GetDSCard("sewer").getBlueprint();
        assertEquals("209_51", sewer.getTextState().currentId());
        assertEquals("Printed", sewer.getTextState().label());
        assertEquals(LocalDate.of(2018, 7, 6), sewer.getTextState().printedOn());
        assertEquals("Once per game, if you occupy three battlegrounds, may retrieve a Black Sun agent into hand.", sewer.getLocationDarkSideGameText());
        assertEquals("Once per game, if you control, may retrieve [Reflections II] Dash into hand.", sewer.getLocationLightSideGameText());
    }
}
