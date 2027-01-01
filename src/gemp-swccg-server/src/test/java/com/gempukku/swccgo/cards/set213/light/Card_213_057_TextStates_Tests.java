package com.gempukku.swccgo.cards.set213.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.time.LocalDate;

import static com.gempukku.swccgo.cards.textstates.ModernTextStateSupport.*;
import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

/** Older Players Committee text of 213_57 against the current card. */
public class Card_213_057_TextStates_Tests {
    @Test
    public void KesselPrintedTextStateInfoAndStats() {
        var scn = unstarted(cards("card", "213_57o"), cards());
        var card = scn.GetLSCard("card").getBlueprint();
        assertTextState(card, "213_57", "Printed", LocalDate.of(2020, 11, 9),
                null);
        assertEquals("For remainder of game, while you occupy Kessel, Force drain +1 there and Kessel Run may not be canceled.", card.getLocationLightSideGameText());
        assertEquals("If you control, Kessel Run is prevented (canceled).", card.getLocationDarkSideGameText());
        assertEquals(2, card.getIconCount(Icon.DARK_FORCE));
        assertEquals(1, card.getIconCount(Icon.LIGHT_FORCE));
        assertTrue(card.hasVirtualSuffix());
    }

    private static VirtualTableScenario kesselRunOnTable(String kessel) {
        var scn = started(cards("kessel", kessel, "run", "213_46", "xwing", "1_146", "han", "1_11", "tibrin", "6_87"), cards("tie", "1_304"));
        scn.MoveLocationToTable(scn.GetLSCard("kessel"));
        scn.MoveLocationToTable(scn.GetLSCard("tibrin"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("han"));
        return scn;
    }

    @Test
    public void KesselPrintedAddsOneToYourForceDrainWhileYouOccupy() {
        for (String id : new String[]{"213_57o", "213_57"}) {
            var scn = kesselRunOnTable(id);
            scn.MoveCardsToLocation(scn.GetLSCard("kessel"), scn.GetLSCard("xwing"));
            stepTo(scn, LS, Phase.CONTROL);
            assertEquals(3, drain(scn, LS, scn.GetLSCard("kessel")));
        }
    }

    @Test
    public void KesselPrintedCancelsKesselRunIfDarkSideControls() {
        for (String id : new String[]{"213_57o", "213_57"}) {
            var scn = kesselRunOnTable(id);
            stepTo(scn, LS, Phase.CONTROL);
            scn.AttachCardsTo(scn.GetLSCard("kessel"), scn.GetLSCard("run"));
            scn.MoveCardsToLocation(scn.GetLSCard("kessel"), scn.GetDSCard("tie"));
            stepTo(scn, DS, Phase.CONTROL);
            assertEquals(id.equals("213_57o"), scn.GetLSCard("run").getZone() != Zone.ATTACHED);
        }
    }

    @Test
    public void KesselPrintedProtectsKesselRunOnlyWhileYouOccupyAndNotFromAlter() {
        for (String id : new String[]{"213_57o", "213_57"}) {
            var scn = kesselRunOnTable(id);
            scn.AttachCardsTo(scn.GetLSCard("kessel"), scn.GetLSCard("run"));
            stepTo(scn, LS, Phase.CONTROL);
            var modifiers = scn.game().getModifiersQuerying();
            assertEquals(id.equals("213_57o"), !modifiers.mayNotBeCanceled(scn.gameState(), scn.GetLSCard("run")));
            assertEquals(id.equals("213_57"), modifiers.isImmuneToCardTitle(scn.gameState(), scn.GetLSCard("run"), Title.Alter));
            scn.MoveCardsToLocation(scn.GetLSCard("kessel"), scn.GetLSCard("xwing"));
            assertTrue(modifiers.mayNotBeCanceled(scn.gameState(), scn.GetLSCard("run")));
        }
    }
}
