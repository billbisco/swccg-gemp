package com.gempukku.swccgo.cards.set12.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import com.gempukku.swccgo.logic.decisions.CardActionSelectionDecision;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_12_128_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("first", "1_72");
                    put("second", "1_72");
                    put("alter", "1_71");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("card", "12_128");
                }},
                15, 15,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void AllegationsOfCorruptionStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.CORUSCANT, card.getExpansionSet());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CORUSCANT);
            add(Icon.EFFECT);
            add(Icon.EPISODE_I);
            add(Icon.GRABBER);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Passes responses until the player may play the card (or use its text). */
    private void PassUntilDSMayPlay(VirtualTableScenario scn, PhysicalCardImpl card) {
        for (int i = 0; i < 40 && !(scn.DSGetDecision() instanceof CardActionSelectionDecision && scn.DSCardActionAvailable(card)); ++i) {
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        assertTrue(scn.DSCardActionAvailable(card));
    }

    /** The opponent plays the Interrupt on its own turn. */
    private void OpponentPlays(VirtualTableScenario scn, PhysicalCardImpl interrupt) {
        scn.MoveCardsToLSHand(interrupt);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(5);
        scn.EnsureDSForcePile(3);
        scn.LSPlayCard(interrupt);
    }

    @Test
    public void AllegationsOfCorruptionUsesOneForceToGrabJustPlayedInterruptOncePerGame() {
        var scn = GetScenario();
        //test1: uses 1 Force and stacks the Interrupt here
        //test2: the next copy is stacked here too, without the once-per-game action
        //test3: and it cost 1 more for each Interrupt then in the stack
        var card = scn.GetDSCard("card");
        var first = scn.GetLSCard("first");
        var second = scn.GetLSCard("second");
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(card);
        OpponentPlays(scn, first);
        PassUntilDSMayPlay(scn, card);
        int used = scn.GetDSUsedPileCount();
        scn.DSUseCardAction(card);
        scn.PassAllResponses();
        assertTrue(scn.IsStackedOn(card, first)); //test1
        assertEquals(used + 1, scn.GetDSUsedPileCount());
        scn.MoveCardsToLSHand(second);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(5);
        used = scn.GetLSUsedPileCount();
        scn.LSPlayCard(second);
        scn.PassAllResponses();
        assertEquals(used + 2, scn.GetLSUsedPileCount()); //test3
        assertTrue(scn.IsStackedOn(card, second)); //test2
    }

    @Test
    public void AllegationsOfCorruptionLeavesInterruptAloneWhenDeclined() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card");
        var first = scn.GetLSCard("first");
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(card);
        OpponentPlays(scn, first);
        PassUntilDSMayPlay(scn, card);
        scn.DSPass();
        scn.PassAllResponses();
        assertFalse(scn.IsStackedOn(card, first));
        assertInZone(Zone.LOST_PILE, first);
    }

    @Test
    public void AllegationsOfCorruptionIsImmuneToAlter() {
        var scn = GetScenario();
        var alter = scn.GetLSCard("alter");
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("card"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"));
        scn.MoveCardsToLSHand(alter);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardPlayAvailable(alter));
    }
}
