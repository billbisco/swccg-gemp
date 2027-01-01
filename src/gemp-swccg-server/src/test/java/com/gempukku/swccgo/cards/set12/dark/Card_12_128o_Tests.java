package com.gempukku.swccgo.cards.set12.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/** Allegations Of Corruption (printed) */
public class Card_12_128o_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("first", "1_115"); // The Bith Shuffle
                    put("second", "1_115"); // The Bith Shuffle
                }},
                new HashMap<>() {{
                    put("card", "12_128o"); // ?
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void AllegationsOfCorruptionPrintedStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Allegations Of Corruption", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.CORUSCANT);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }
    /** The opponent has just played a shuffling Interrupt and this player may respond. */
    private VirtualTableScenario GetPlayed() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToSideOfTable(scn.GetDSCard("card"));
        scn.MoveCardsToLSHand(scn.GetLSCard("first"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(3);
        scn.EnsureDSForcePile(2);
        scn.LSPlayCard(scn.GetLSCard("first"));
        scn.LSChooseCard(scn.GetTopOfDSReserveDeck());
        return scn;
    }

    @Test
    public void AllegationsOfCorruptionPrintedUsesOneForceToStackJustPlayedInterruptAndMakesNextCopyCostMore() {
        var scn = GetPlayed();
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(scn.GetDSCard("card"), "'Grab'");
        scn.PassAllResponses();
        assertTrue(scn.IsStackedOn(scn.GetDSCard("card"), scn.GetLSCard("first")));
        assertEquals(force - 1, scn.GetDSForcePileCount());
        scn.MoveCardsToLSHand(scn.GetLSCard("second"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.EnsureLSForcePile(3);
        int opponents = scn.GetLSForcePileCount();
        scn.LSPlayCard(scn.GetLSCard("second"));
        scn.LSChooseCard(scn.GetTopOfDSReserveDeck());
        scn.PassAllResponses();
        assertTrue(scn.IsStackedOn(scn.GetDSCard("card"), scn.GetLSCard("second")));
        assertEquals(opponents - 2, scn.GetLSForcePileCount());
    }

    @Test
    public void AllegationsOfCorruptionPrintedLeavesInterruptAloneWhenDeclined() {
        var scn = GetPlayed();
        assertTrue(scn.DSCardActionAvailable(scn.GetDSCard("card"), "'Grab'"));
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_USED_PILE, scn.GetLSCard("first"));
    }

    @Test
    public void AllegationsOfCorruptionPrintedIsImmuneToAlter() {
        var scn = GetScenario();
        scn.StartGame();
        assertTrue(scn.GetDSCard("card").getBlueprint().isImmuneToCardTitle(Title.Alter));
    }
}
