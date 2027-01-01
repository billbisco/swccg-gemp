package com.gempukku.swccgo.cards.set216.light;

import com.gempukku.swccgo.common.*;
import org.junit.Test;

import java.time.LocalDate;
import java.util.List;

import static com.gempukku.swccgo.cards.textstates.ModernTextStateSupport.*;
import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

/** Older Players Committee text of 216_28 against the current card. */
public class Card_216_028_TextStates_Tests {
    @Test
    public void FreeRideAndEndorCelebrationPrintedTextStateInfoAndStats() {
        var scn = unstarted(cards("card", "216_28o"), cards());
        var card = scn.GetLSCard("card").getBlueprint();
        assertTextState(card, "216_28", "Printed", LocalDate.of(2021, 9, 3),
                "Cancel Cloud City Occupation, Rebel Base Occupation, or Tatooine Occupation. [Immune to Sense.] OR During your turn, target opponent's spy (or unpiloted combat vehicle) at a site you control; target is lost. OR Cancel an attempt to deploy or move a combat vehicle as a 'react.' OR Cancel a 'react' to or from same site as Leia or Luke.");
        assertEquals(5, card.getDestiny(), 0.01);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        assertTrue(card.hasVirtualSuffix());
        scn.BlueprintIconCheck(card, List.of(Icon.INTERRUPT, Icon.CORUSCANT, Icon.VIRTUAL_SET_16));
    }

    /** A Dark Side character at the next site reacts to a battle; may the combo cancel that 'react'? */
    private static boolean mayCancelCharacterReact(String id, boolean lukeAtDestination, boolean lukeAtOrigin) {
        var scn = started(cards("combo", id, "luke", "1_19", "wedge", "15_16", "trooperLS", "1_28", "cantina", "1_128", "eisley", "1_133"), cards("fett", "15_157", "trooper", "1_194", "imperial", "1_168"));
        var cantina = scn.GetLSCard("cantina");
        var eisley = scn.GetLSCard("eisley");
        var fett = scn.GetDSCard("fett");
        scn.MoveLocationToTable(cantina);
        scn.MoveLocationToTable(eisley);
        scn.MoveCardsToLocation(cantina, scn.GetLSCard("wedge"), scn.GetDSCard("trooper"));
        scn.MoveCardsToLocation(eisley, fett);
        if (lukeAtDestination) scn.MoveCardsToLocation(cantina, scn.GetLSCard("luke"));
        else if (lukeAtOrigin) scn.MoveCardsToLocation(eisley, scn.GetLSCard("luke"));
        else scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("luke"));
        scn.MoveCardsToHand(scn.GetLSCard("combo"));
        scn.ApplyAdHocModifier(new com.gempukku.swccgo.logic.modifiers.MayMoveAsReactToLocationModifier(fett, cantina));
        ready(scn, DS, 5, Phase.DRAW);
        ready(scn, LS, 5, Phase.BATTLE);
        scn.LSInitiateBattle(cantina);
        passUntil(scn, DS, fett, "react");
        scn.DSUseCardAction(fett, "react");
        boolean canceled = false;
        for (int i = 0; i < 40 && !scn.AwaitingLSWeaponsSegmentActions() && !scn.AwaitingDSWeaponsSegmentActions(); i++) {
            if (offered(scn, LS, scn.GetLSCard("combo"), "react")) {
                scn.LSPlayCard(scn.GetLSCard("combo"), "react");
                canceled = true;
            }
            else if (mayChoose(scn, DS, cantina)) scn.DSChooseCard(cantina);
            else step(scn);
        }
        assertEquals(canceled, scn.CardsAtLocation(eisley, fett));
        return canceled;
    }

    @Test
    public void FreeRideAndEndorCelebrationPrintedCancelsAnyReactToOrFromTheSameSiteAsLuke() {
        assertTrue(mayCancelCharacterReact("216_28o", true, false));
        assertTrue(mayCancelCharacterReact("216_28o", false, true));
        assertFalse(mayCancelCharacterReact("216_28o", false, false));
        // The current text cancels only the 'react' of a combat vehicle
        assertFalse(mayCancelCharacterReact("216_28", true, false));
    }

    @Test
    public void FreeRideAndEndorCelebrationPrintedDoesNotCancelForceLightningOrSuspendEffects() {
        for (String id : new String[]{"216_28o", "216_28"}) {
            var scn = started(cards("combo", id, "wedge", "15_16"), cards("emperor", "9_109", "lightning", "9_136", "voices", "11_68"));
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("emperor"), scn.GetLSCard("wedge"));
            scn.MoveCardsToSideOfTable(scn.GetDSCard("voices"));
            scn.MoveCardsToHand(scn.GetLSCard("combo"), scn.GetDSCard("lightning"));
            ready(scn, DS, 5, Phase.CONTROL);
            scn.DSPlayCard(scn.GetDSCard("lightning"));
            for (int i = 0; i < 6 && mayChoose(scn, DS, scn.GetLSCard("wedge")); i++)
                scn.DSChooseCard(scn.GetLSCard("wedge"));
            assertEquals(id.equals("216_28"), offeredUntil(scn, LS, scn.GetLSCard("combo"), "ancel", () -> scn.LSDecisionAvailable("Control action") || scn.DSDecisionAvailable("Control action")));
            if (id.equals("216_28o")) {
                stepTo(scn, LS, Phase.CONTROL);
                assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("combo"), "Suspend"));
            }
        }
    }

    @Test
    public void FreeRideAndEndorCelebrationPrintedSpyFunctionIsNotImmuneToOhSwitchOff() {
        for (String id : new String[]{"216_28o", "216_28"}) {
            var scn = started(cards("combo", id, "wedge", "15_16"), cards("droid", "1_163", "switchOff", "3_130"));
            scn.MoveCardsToHand(scn.GetLSCard("combo"), scn.GetDSCard("switchOff"));
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("wedge"), scn.GetDSCard("droid"));
            stepTo(scn, LS, Phase.CONTROL);
            scn.LSPlayCard(scn.GetLSCard("combo"), "Make spy");
            scn.LSChooseCard(scn.GetDSCard("droid"));
            assertEquals(id.equals("216_28o"), offeredUntil(scn, DS, scn.GetDSCard("switchOff"), "", () -> scn.LSDecisionAvailable("Control action") || scn.DSDecisionAvailable("Control action")));
        }
    }
}
