package com.gempukku.swccgo.cards.set12.light;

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

public class Card_12_037_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "12_37");
                }},
                new HashMap<>() {{
                    put("first", "11_91");
                    put("second", "11_91");
                    put("alter", "1_234");
                    put("vader", "1_168");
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
    public void ATragedyHasOccurredStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals(Side.LIGHT, card.getSide());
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
    private void PassUntilLSMayPlay(VirtualTableScenario scn, PhysicalCardImpl card) {
        for (int i = 0; i < 40 && !(scn.LSGetDecision() instanceof CardActionSelectionDecision && scn.LSCardActionAvailable(card)); ++i) {
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        assertTrue(scn.LSCardActionAvailable(card));
    }

    /** Light Side's choice for You Swindled Me!, with nothing to retrieve. */
    private void LSLetsBothRetrieve(VirtualTableScenario scn) {
        System.out.println("DBG3 " + scn.DescribeDecision(VirtualTableScenario.LS)+scn.LSGetMultipleChoices());
        scn.LSChoose("retrieve");
        scn.PassAllResponses();
    }

    /** The opponent plays the Interrupt on its own turn. */
    private void OpponentPlays(VirtualTableScenario scn, PhysicalCardImpl interrupt) {
        scn.MoveCardsToDSHand(interrupt);
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.EnsureDSForcePile(5);
        scn.EnsureLSForcePile(3);
        scn.DSPlayCard(interrupt);
    }

    @Test
    public void ATragedyHasOccurredUsesOneForceToGrabJustPlayedInterruptOncePerGame() {
        var scn = GetScenario();
        //test1: uses 1 Force and stacks the Interrupt here
        //test2: the next copy is stacked here too, without the once-per-game action
        //test3: and it cost 1 more for each Interrupt then in the stack
        var card = scn.GetLSCard("card");
        var first = scn.GetDSCard("first");
        var second = scn.GetDSCard("second");
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(card);
        OpponentPlays(scn, first);
        PassUntilLSMayPlay(scn, card);
        int used = scn.GetLSUsedPileCount();
        scn.LSUseCardAction(card);
        scn.PassAllResponses();
        assertTrue(scn.IsStackedOn(card, first)); //test1
        LSLetsBothRetrieve(scn);
        assertEquals(used + 1, scn.GetLSUsedPileCount());
        scn.MoveCardsToDSHand(second);
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.EnsureDSForcePile(5);
        used = scn.GetDSUsedPileCount();
        scn.DSPlayCard(second);
        scn.PassAllResponses();
        assertEquals(used + 2, scn.GetDSUsedPileCount()); //test3
        assertTrue(scn.IsStackedOn(card, second)); //test2
    }

    @Test
    public void ATragedyHasOccurredLeavesInterruptAloneWhenDeclined() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");
        var first = scn.GetDSCard("first");
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(card);
        OpponentPlays(scn, first);
        PassUntilLSMayPlay(scn, card);
        scn.LSPass();
        scn.PassAllResponses();
        assertFalse(scn.IsStackedOn(card, first));
        LSLetsBothRetrieve(scn);
        assertInZone(Zone.LOST_PILE, first);
    }

    @Test
    public void ATragedyHasOccurredIsImmuneToAlter() {
        var scn = GetScenario();
        var alter = scn.GetDSCard("alter");
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("card"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"));
        scn.MoveCardsToDSHand(alter);
        scn.SkipToDSTurn(Phase.CONTROL);
        assertFalse(scn.DSCardPlayAvailable(alter));
    }
}
