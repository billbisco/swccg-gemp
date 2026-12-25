package com.gempukku.swccgo.cards.set4.light;

import com.gempukku.swccgo.cards.textstates.TextStateScenarios;
import com.gempukku.swccgo.cards.textstates.TextStateTestBase;
import com.gempukku.swccgo.common.JediTestStatus;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.TargetId;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import java.util.Map;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

/**
 * At Peace (4_19; Players Committee D-E1 card and Advanced Rulebook 2023: may be relocated to a Jedi Test at any time) and its
 * printed text 4_19o (relocates by itself when the rest is over; docs/legacy-versions.md "Text states").
 */
public class Card_4_019_TextStates_Tests extends TextStateTestBase {
    @Test
    public void AtPeaceBareTextIsThePlayersCommitteeErrata() {
        var scn = ground(Map.of("bare", "4_19"), Map.of());
        assertEquals("Deploy on an apprentice at the beginning of your turn. Apprentice may not attempt Jedi Tests until end of your next turn. At any time, may relocate Immediate Effect from apprentice to a Jedi Test. Apprentice adds 3 to training destiny of this test. (Immune to Control.)",
                scn.GetLSCard("bare").getBlueprint().getGameText());
    }

    /** Luke is Obi-Wan's apprentice at Dagobah: Training Area; At Peace was just deployed on Luke at the start of Light's turn. */
    private static VirtualTableScenario deployed(String id) {
        var scn = ground(Map.of("peace", id, "area", "4_88", "luke", "4_1", "obiwan", "1_21", "test1", "4_77"), Map.of());
        var area = scn.GetLSCard("area");
        var luke = scn.GetLSCard("luke");
        var test1 = scn.GetLSCard("test1");
        scn.StartGame();
        scn.MoveLocationToTable(area);
        scn.MoveCardsToLocation(area, luke, scn.GetLSCard("obiwan"));
        scn.AttachCardsTo(area, test1);
        test1.setTargetedCard(TargetId.JEDI_TEST_MENTOR, null, scn.GetLSCard("obiwan"), Filters.sameCardId(scn.GetLSCard("obiwan")));
        test1.setTargetedCard(TargetId.JEDI_TEST_APPRENTICE, null, luke, Filters.sameCardId(luke));
        scn.MoveCardsToLSHand(scn.GetLSCard("peace"));
        assertTrue(playOnUntilOffered(scn, "peace", "Deploy", Phase.CONTROL));
        scn.LSPlayCard(scn.GetLSCard("peace"));
        if (scn.LSHasCardChoiceAvailable(luke)) {
            scn.LSChooseCard(luke);
        }
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(luke, scn.GetLSCard("peace")));
        return scn;
    }

    /** Plays on until Light is offered the card's action, or until Light's given phase is over without it. */
    private static boolean playOnUntilOffered(VirtualTableScenario scn, String card, String text, Phase last) {
        int turn = scn.gameState().getPlayersLatestTurnNumber(VirtualTableScenario.LS);
        int until = scn.gameState().getCurrentPlayerId().equals(VirtualTableScenario.LS) ? turn : turn + 1;
        return TextStateScenarios.offeredBefore(scn, VirtualTableScenario.LS, scn.GetLSCard(card), text,
                () -> scn.gameState().getPlayersLatestTurnNumber(VirtualTableScenario.LS) == until
                        && scn.gameState().getCurrentPhase() != Phase.BETWEEN_TURNS
                        && scn.gameState().getCurrentPhase().ordinal() > last.ordinal());
    }

    /** Relocates At Peace to Jedi Test #1 in Light's activate phase of the turn it was deployed. */
    private static void relocateNow(VirtualTableScenario scn) {
        assertTrue(playOnUntilOffered(scn, "peace", "Relocate to a Jedi Test", Phase.DEPLOY));
        scn.LSUseCardAction(scn.GetLSCard("peace"), "Relocate to a Jedi Test");
        if (scn.LSHasCardChoiceAvailable(scn.GetLSCard("test1"))) {
            scn.LSChooseCard(scn.GetLSCard("test1"));
        }
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("test1"), scn.GetLSCard("peace")));
    }

    private static boolean mayAttemptThisTurn(VirtualTableScenario scn) {
        return playOnUntilOffered(scn, "test1", "Attempt Jedi Test #1", Phase.CONTROL);
    }

    private static void finishTurn(VirtualTableScenario scn) {
        TextStateScenarios.stepUntil(scn, () -> scn.gameState().getCurrentPlayerId().equals(VirtualTableScenario.DS));
    }

    @Test
    public void AtPeaceMayBeRelocatedAtAnyTimeAndTheApprenticeStillRestsUntilTheEndOfYourNextTurn() {
        var scn = deployed("4_19");
        relocateNow(scn);
        finishTurn(scn);
        assertFalse(mayAttemptThisTurn(scn));
        finishTurn(scn);
        assertTrue(mayAttemptThisTurn(scn));

        // Destiny 5 + 3 for At Peace + Luke's ability 5 is more than 12
        scn.PrepareLSDestiny(5);
        scn.LSUseCardAction(scn.GetLSCard("test1"), "Attempt Jedi Test #1");
        scn.PassAllResponses();
        assertEquals(JediTestStatus.COMPLETED, scn.GetLSCard("test1").getJediTestStatus());
    }

    @Test
    public void AtPeaceDoesNotRelocateByItself() {
        var scn = deployed("4_19");
        finishTurn(scn);
        assertFalse(mayAttemptThisTurn(scn));
        finishTurn(scn);
        assertTrue(mayAttemptThisTurn(scn));
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("luke"), scn.GetLSCard("peace")));

        // Still on the apprentice: destiny 5 + ability 5 is not more than 12
        scn.PrepareLSDestiny(5);
        scn.LSUseCardAction(scn.GetLSCard("test1"), "Attempt Jedi Test #1");
        scn.PassAllResponses();
        assertNotEquals(JediTestStatus.COMPLETED, scn.GetLSCard("test1").getJediTestStatus());
    }

    @Test
    public void AtPeacePrintedRelocatesByItselfWhenTheRestIsOver() {
        var scn = deployed("4_19o");
        assertFalse(playOnUntilOffered(scn, "peace", "Relocate", Phase.MOVE));
        finishTurn(scn);
        assertFalse(mayAttemptThisTurn(scn));
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("luke"), scn.GetLSCard("peace")));
        finishTurn(scn);
        assertTrue(mayAttemptThisTurn(scn));
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("test1"), scn.GetLSCard("peace")));
    }
}
