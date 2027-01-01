package com.gempukku.swccgo.cards.set217.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import org.junit.Test;

import java.time.LocalDate;

import static com.gempukku.swccgo.cards.textstates.ModernTextStateSupport.*;
import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

/** Older Players Committee text of 217_21 against the current card. */
public class Card_217_021_TextStates_Tests {
    @Test
    public void RiseOfTheSithPrintedTextStateInfoAndStats() {
        var scn = unstarted(cards(), cards("card", "217_21o"));
        var card = scn.GetDSCard("card").getBlueprint();
        assertTextState(card, "217_21", "Printed", LocalDate.of(2021, 12, 21),
                "LOST: Raise your converted location to the top. STARTING: If your starting location was a battleground, deploy Revenge Of The Sith and up to three Effects that deploy for free and are always immune to Alter. Place Interrupt in hand.");
        assertEquals(3, card.getDestiny(), 0.01);
        assertEquals(CardSubtype.LOST_OR_STARTING, card.getCardSubtype());
        assertEquals(Uniqueness.RESTRICTED_2, card.getUniqueness());
    }

    @Test
    public void RiseOfTheSithPrintedMayStartWithAPalaceBattleground() {
        for (String id : new String[]{"217_21o", "217_21"}) {
            // Jabba's Palace: Lower Passages is a battleground
            var scn = table(cards(), cards("rise", id, "revenge", "217_20", "castle", "209_50"), StartingSetup.DefaultLSSpaceSystem, StartingSetup.DSStartingLocation("112_12"));
            scn.DSDecided("0");
            scn.LSDecided("0");
            scn.DSChooseCard(scn.GetDSCard("starting-location"));
            scn.LSChooseCard(scn.GetLSCard("starting-location"));
            boolean palace = scn.DSDecisionAvailable("Choose starting interrupt") && mayChoose(scn, DS, scn.GetDSCard("rise"));
            assertEquals(id.equals("217_21o"), palace);
            if (palace) {
                scn.DSChooseCard(scn.GetDSCard("rise"));
                for (int i = 0; i < 40 && !scn.AwaitingDSActivatePhaseActions(); i++) {
                    if (scn.DSDecisionAvailable("apprentice") && scn.DSChoiceAvailable("Vader")) scn.DSChoose("Vader");
                    else step(scn);
                }
                assertInZone(Zone.SIDE_OF_TABLE, scn.GetDSCard("revenge"));
                assertInHand(scn.GetDSCard("rise"));
            }
        }
    }
}
