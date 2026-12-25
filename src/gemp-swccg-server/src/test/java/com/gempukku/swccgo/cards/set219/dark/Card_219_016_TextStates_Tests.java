package com.gempukku.swccgo.cards.set219.dark;

import com.gempukku.swccgo.cards.textstates.ModernTextStateTestBase;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.effects.LoseCardFromTableEffect;
import org.junit.Test;

import java.time.LocalDate;

import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;

/** No Escape (V) (219_16): older texts.  */
public class Card_219_016_TextStates_Tests extends ModernTextStateTestBase {
    private VirtualTableScenario start() {
        var scn = game(cards("claw", "4_11", "xwing", "1_146", "tibrin", "6_87"), cards("escape", "219_16o"));
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("escape"));
        scn.MoveLocationToTable(scn.GetLSCard("tibrin"));
        scn.MoveCardsToLocation(scn.GetLSCard("tibrin"), scn.GetLSCard("xwing"));
        scn.AttachCardsTo(scn.GetLSCard("xwing"), scn.GetLSCard("claw"));
        return scn;
    }

    @Test
    public void NoEscapePrintedText() {
        var escape = start().GetDSCard("escape");
        assertTextState(escape, "219_16", "Printed", LocalDate.of(2022, 8, 10));
        assertGameText("Deploy on table. When deployed, may take the top card of Lost Pile into hand. During your move phase, may cancel Landing Claw (then place it out of play from Lost Pile). Elis Helrot and Nabrun Leids are unique (•) and are Lost Interrupts. [Immune to Alter.]", escape);
    }

    @Test
    public void NoEscapePrintedPlacesLandingClawItCanceledOutOfPlay() {
        var scn = start();
        var claw = scn.GetLSCard("claw");
        scn.SkipToPhase(Phase.MOVE);
        scn.DSUseCardAction(scn.GetDSCard("escape"), "Cancel Landing Claw");
        for (int i = 0; i < 20 && claw.getZone() != Zone.OUT_OF_PLAY; i++) {
            if (mayChoose(scn, DS, claw)) scn.DSChooseCard(claw);
            else step(scn);
        }
        assertInZone(Zone.OUT_OF_PLAY, claw);
    }

    @Test
    public void NoEscapePrintedLeavesLandingClawLostForAnotherReasonInLostPile() {
        var scn = start();
        var claw = scn.GetLSCard("claw");
        scn.SkipToPhase(Phase.CONTROL);
        scn.ExecuteAdHocEffect(DS, claw, new LoseCardFromTableEffect(new TopLevelGameTextAction(claw, DS, claw.getCardId()), claw));
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, claw);
    }
}
