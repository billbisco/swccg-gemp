package com.gempukku.swccgo.cards.set1105.dark;

import org.junit.Test;

import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.scenario;
import static org.junit.Assert.assertEquals;

/** Desilijic Tattoo (V), printed text of the slip: only unique Independent starships. */
public class Card_1105_035_TextStates_Tests {
    @Test
    public void DesilijicTattooPrintedTextRaisesOnlyYourUniqueIndependentStarships() {
        for (String id : new String[]{"1105_35o", "1105_35"}) {
            var scn = scenario("D:tattoo=" + id, "D:stinger=10_49", "D:raider=1115_57", "D:tatooine=1_289", "L:x=1_28");
            var tatooine = scn.GetDSCard("tatooine");
            scn.StartGame();
            scn.MoveLocationToTable(tatooine);
            scn.MoveCardsToLocation(tatooine, scn.GetDSCard("stinger"), scn.GetDSCard("raider"));
            int[] before = {scn.GetForfeit(scn.GetDSCard("stinger")), scn.GetForfeit(scn.GetDSCard("raider")), scn.GetDefense(scn.GetDSCard("stinger")), scn.GetDefense(scn.GetDSCard("raider"))};
            scn.MoveCardsToDSSideOfTable(scn.GetDSCard("tattoo"));
            assertEquals(before[0] + 2, scn.GetForfeit(scn.GetDSCard("stinger")));
            assertEquals(before[2] + 1, scn.GetDefense(scn.GetDSCard("stinger")));
            assertEquals(id, before[1] + (id.endsWith("o") ? 0 : 2), scn.GetForfeit(scn.GetDSCard("raider")));
            assertEquals(id, before[3] + (id.endsWith("o") ? 0 : 1), scn.GetDefense(scn.GetDSCard("raider")));
        }
    }
}
