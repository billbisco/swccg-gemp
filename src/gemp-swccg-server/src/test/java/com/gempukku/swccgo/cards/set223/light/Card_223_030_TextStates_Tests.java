package com.gempukku.swccgo.cards.set223.light;

import com.gempukku.swccgo.cards.textstates.ModernTextStateTestBase;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.effects.LoseCardFromTableEffect;
import org.junit.Test;

import java.time.LocalDate;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** A Close Race (V) (223_30): older texts.  */
public class Card_223_030_TextStates_Tests extends ModernTextStateTestBase {
    private VirtualTableScenario start(String id) {
        var scn = game(cards("shield", id, "spy", "1_17"), cards("st", "1_194"));
        scn.StartGame();
        scn.MoveCardsToSideOfTable(scn.GetLSCard("shield"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("spy"));
        scn.MakeCardGoUndercover(scn.GetLSCard("spy"));
        return scn;
    }

    @Test
    public void ACloseRacePrintedText() {
        var shield = start("223_30o").GetLSCard("shield");
        assertTextState(shield, "223_30", "Printed", LocalDate.of(2024, 7, 20));
        assertGameText("Plays on table. You lose no Force to Boonta Eve Podrace. While you occupy three battlegrounds, Watto's Box is suspended. Nevar Yalnal may not target opponent's Undercover spies. If an Undercover spy was just lost, it is placed out of play.", shield);
    }

    /** An Undercover spy is lost; true if it went to the Lost Pile before it was placed out of play. */
    private boolean goesToLostPileFirst(String id) {
        var scn = start(id);
        var spy = scn.GetLSCard("spy");
        scn.SkipToPhase(Phase.CONTROL);
        scn.ExecuteAdHocEffect(DS, spy, new LoseCardFromTableEffect(new TopLevelGameTextAction(spy, DS, spy.getCardId()), spy));
        boolean lost = false;
        for (int i = 0; i < 20 && spy.getZone() != Zone.OUT_OF_PLAY; i++) {
            lost |= spy.getZone() == Zone.LOST_PILE || spy.getZone() == Zone.TOP_OF_LOST_PILE;
            step(scn);
        }
        assertInZone(Zone.OUT_OF_PLAY, spy);
        return lost;
    }

    @Test
    public void ACloseRacePrintedPlacesUndercoverSpyOutOfPlayOnlyAfterItWasLost() {
        assertTrue(goesToLostPileFirst("223_30o"));
        assertFalse(goesToLostPileFirst("223_30"));
    }

    @Test
    public void ACloseRacePrintedLeavesOtherLostCharactersInLostPile() {
        var scn = start("223_30o");
        var st = scn.GetDSCard("st");
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), st);
        scn.SkipToPhase(Phase.CONTROL);
        scn.ExecuteAdHocEffect(DS, st, new LoseCardFromTableEffect(new TopLevelGameTextAction(st, DS, st.getCardId()), st));
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, st);
    }
}
