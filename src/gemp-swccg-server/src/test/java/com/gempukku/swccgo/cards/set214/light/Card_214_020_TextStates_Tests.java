package com.gempukku.swccgo.cards.set214.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.time.LocalDate;
import java.util.HashMap;

import static com.gempukku.swccgo.cards.textstates.ModernTextStateSupport.*;
import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

/** Older Players Committee text of 214_20 against the current card. */
public class Card_214_020_TextStates_Tests {
    @Test
    public void OurOnlyHopePrintedTextStateInfoAndStats() {
        var scn = unstarted(cards("card", "214_20o"), cards());
        var card = scn.GetLSCard("card").getBlueprint();
        assertTextState(card, "214_20", "Printed", LocalDate.of(2021, 3, 18),
                "Relocate Prophecy Of The Force to a site. OR If He Is The Chosen One or He Will Bring Balance on table, [upload] Yoda's Hut or a Death Star II site.");
        assertEquals(4, card.getDestiny(), 0.01);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        assertTrue(card.hasVirtualSuffix());
    }

    private static final StartingSetup HE_IS_THE_CHOSEN_ONE = new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() {
            return cards("chosen", "208_25", "pyre", "217_34", "prophecy", "208_14", "village", "208_23", "conflict", "9_34");
        }

        @Override
        public void Setup(VirtualTableScenario scn) {
            for (int i = 0; i < 20 && scn.LSAnyDecisionsAvailable() && !scn.LSGetDecision().getText().contains("Activate"); i++)
                step(scn);
        }
    };

    @Test
    public void OurOnlyHopePrintedTakesASiteWhileHeIsTheChosenOneOnTable() {
        for (String id : new String[]{"214_20o", "214_20"}) {
            for (boolean chosenOne : new boolean[]{true, false}) {
                var scn = table(cards("hope", id, "father", "202_5", "chasm", "213_56"), cards(),
                        chosenOne ? HE_IS_THE_CHOSEN_ONE : StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation);
                scn.StartGame();
                if (!chosenOne)
                    scn.MoveCardsToSideOfTable(scn.GetLSCard("father"));
                scn.MoveCardsToHand(scn.GetLSCard("hope"));
                stepTo(scn, LS, Phase.CONTROL);
                boolean works = id.equals("214_20o") == chosenOne;
                assertEquals(id + " " + chosenOne, works, scn.LSCardPlayAvailable(scn.GetLSCard("hope"), "Take site"));
                if (works) {
                    scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("chasm"));
                    scn.LSPlayCard(scn.GetLSCard("hope"), "Take site");
                    choose(scn, LS, scn.GetLSCard("chasm"));
                    settle(scn);
                    assertInHand(scn.GetLSCard("chasm"));
                }
            }
        }
    }
}
