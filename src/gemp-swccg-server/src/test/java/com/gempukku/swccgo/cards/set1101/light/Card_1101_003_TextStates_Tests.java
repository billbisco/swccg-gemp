package com.gempukku.swccgo.cards.set1101.light;

import com.gempukku.swccgo.common.Phase;
import org.junit.Test;

import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.scenario;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.again;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

/** Gold 1 (V), printed text of the slip: Force Pile card for 1 Force, free with Dutch aboard. */
public class Card_1101_003_TextStates_Tests {
    @Test
    public void Gold1PrintedTextTakesAForcePileCardForOneForceOrFreeWithDutchAboard() {
        // Without Dutch: 1 Force and the card taken. With Dutch as passenger: only the card taken
        for (boolean dutchAboard : new boolean[]{false, true}) {
            for (String id : new String[]{"1101_3o", "1101_3"}) {
                var scn = scenario("L:gold1=" + id, "L:luke=1_19", "L:dutch=1_8", "L:tatooine=1_127", "D:x=1_194");
                var gold1 = scn.GetLSCard("gold1");
                scn.StartGame();
                scn.MoveLocationToTable(scn.GetLSCard("tatooine"));
                scn.MoveCardsToLocation(scn.GetLSCard("tatooine"), gold1);
                scn.BoardAsPilot(gold1, scn.GetLSCard("luke"));
                if (dutchAboard)
                    scn.BoardAsPassenger(gold1, scn.GetLSCard("dutch"));
                scn.SkipToLSTurn(Phase.CONTROL);
                boolean original = id.endsWith("o");
                assertEquals(id, original, scn.LSCardActionAvailable(gold1, "Force Pile into hand"));
                if (!original)
                    continue;
                int force = scn.GetLSForcePileCount();
                int hand = scn.GetLSHandCount();
                scn.LSUseCardAction(gold1, "Force Pile into hand");
                again(scn, scn.LS);
                assertEquals(force - (dutchAboard ? 1 : 2), scn.GetLSForcePileCount());
                assertEquals(hand + 1, scn.GetLSHandCount());
                // once per control phase
                assertFalse(scn.LSCardActionAvailable(gold1, "Force Pile into hand"));
            }
        }
    }
}
