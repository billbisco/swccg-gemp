package com.gempukku.swccgo.cards.set208.dark;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import org.junit.Test;

import java.util.Map;

import static com.gempukku.swccgo.cards.textstates.TextStateScenarios.assertTextState;
import static com.gempukku.swccgo.cards.textstates.TextStateScenarios.isInZone;
import static com.gempukku.swccgo.cards.textstates.TextStateScenarios.offeredBefore;
import static com.gempukku.swccgo.cards.textstates.TextStateScenarios.start;
import static org.junit.Assert.assertEquals;

/**
 * Kir Kanos (V) (Virtual Set 8): 208_32o, the first printing (30 November 2017 to 15 October 2020).
 */
public class Card_208_032_TextStates_Tests {
    @Test
    public void KirKanosPrintedText() {
        assertTextState("208_32o", "When deployed, may [upload] a Royal Guard. If in battle with an Imperial, once per game may cancel a non-[Immune to Sense] Interrupt.",
                "Printed", "2017-11-30", "2020-10-15");
    }

    @Test
    public void KirKanosPrintedCancelsAnInterruptInASpaceBattleToo() {
        for (String id : new String[]{"208_32o", "208_32"}) {
            var scn = start(Map.of("xwing", "1_146", "luke", "1_19", "destiny", "1_106", "yavin4", "1_135"), Map.of("kanos", id, "vader", "1_168", "destroyer", "1_302"));
            var yavin4 = scn.GetLSCard("yavin4");
            scn.MoveLocationToTable(yavin4);
            scn.MoveCardsToLocation(yavin4, scn.GetLSCard("xwing"), scn.GetDSCard("destroyer"));
            scn.BoardAsPilot(scn.GetLSCard("xwing"), scn.GetLSCard("luke"));
            scn.BoardAsPilot(scn.GetDSCard("destroyer"), scn.GetDSCard("vader"));
            scn.BoardAsPassenger(scn.GetDSCard("destroyer"), scn.GetDSCard("kanos"));
            scn.MoveCardsToLSHand(scn.GetLSCard("destiny"));
            scn.SkipToPhase(Phase.CONTROL);
            scn.LSActivateForceCheat(5);
            scn.SkipToPhase(Phase.BATTLE);
            scn.DSStartBattleAndSkipToWeaponsSegment(yavin4);
            scn.DSPass();
            scn.LSPlayCard(scn.GetLSCard("destiny"));
            assertEquals(id, id.equals("208_32o"), offeredBefore(scn, scn.DS, scn.GetDSCard("kanos"), "Cancel", () -> !isInZone(scn.GetLSCard("destiny"), Zone.VOID) && scn.AwaitingDSWeaponsSegmentActions()));
        }
    }
}
