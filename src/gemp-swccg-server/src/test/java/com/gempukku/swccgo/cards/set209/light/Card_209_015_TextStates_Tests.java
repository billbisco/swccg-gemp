package com.gempukku.swccgo.cards.set209.light;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.time.LocalDate;

import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.DS;
import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.LS;
import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.assertState;
import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.inLostPile;
import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.setup;
import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.stepTo;
import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.table;
import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * There Is Another as first printed (209_15o): [Death Star II] Luke is lost, Force loss from Take Your Father's
 * Place is -1, and attempts to cross Leia over are not reduced.
 */
public class Card_209_015_TextStates_Tests {
    private static VirtualTableScenario withShield(String shield) {
        var scn = table("another=" + shield + " leia=1_17 luke=1_19 jedi=9_24 han=1_11", "vader=1_168 bait=5_128", StartingSetup.DefaultLSGroundLocation,
                setup("bhbm=9_151 throne=9_147 rebellion=9_127 destiny=9_134", s -> { }));
        scn.StartGame();
        scn.AttachCardsTo(scn.GetDSCard("destiny"), scn.GetLSCard("another"));
        return scn;
    }

    @Test
    public void ThereIsAnotherPrintedTextState() {
        var scn = withShield("209_15o");
        assertState(scn.GetLSCard("another").getBlueprint(), "209_15", "Printed", LocalDate.of(2018, 7, 8), "Plays on Your Destiny unless Leia or Luke has been deployed this game (even as a captive). [Death Star II] Luke and We're The Bait are lost. Opponent's Objective and [Death Star II] Effects target Leia instead of Luke. Force loss from Take Your Father's Place is -1.");
    }

    @Test
    public void ThereIsAnotherPrintedTextMakesDeathStarIILukeLost() {
        //test1: [Death Star II] Luke and We're The Bait; test2: not another Luke
        for (String shield : new String[]{"209_15", "209_15o"}) {
            var scn = withShield(shield);
            scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("jedi"), scn.GetLSCard("han"));
            scn.AttachCardsTo(scn.GetLSCard("han"), scn.GetDSCard("bait"));
            stepTo(scn, DS, Phase.CONTROL);
            assertEquals(shield.endsWith("o"), inLostPile(scn.GetLSCard("jedi"))); //test1
            assertTrue(inLostPile(scn.GetDSCard("bait")));
        }
        var scn = withShield("209_15o");
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("luke"));
        scn.SkipToPhase(Phase.CONTROL);
        assertAtLocation(scn.GetLSStartingLocation(), scn.GetLSCard("luke")); //test2
    }

    @Test
    public void ThereIsAnotherPrintedTextDoesNotReduceAttemptsToCrossLeiaOver() {
        for (String shield : new String[]{"209_15", "209_15o"}) {
            var scn = withShield(shield);
            scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("leia"));
            assertEquals(shield.endsWith("o") ? 10 : 8, scn.game().getModifiersQuerying().getCrossoverAttemptTotal(scn.gameState(), scn.GetLSCard("leia"), 10), scn.epsilon);
        }
    }

    @Test
    public void ThereIsAnotherPrintedTextReducesForceLossFromTakeYourFathersPlaceByOne() {
        //the Objective targets Leia, flips, and its loss of 1 Force becomes 0
        var scn = withShield("209_15o");
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("leia"), scn.GetDSCard("vader"));
        scn.SkipToPhase(Phase.DRAW);
        assertTrue(scn.GetLSCard("leia").isCaptive());
        assertTrue(scn.GetDSCard("bhbm").isFlipped());
        int lost = scn.GetDSLostPileCount();
        stepTo(scn, LS, Phase.CONTROL);
        assertEquals(lost, scn.GetDSLostPileCount());
    }
}
