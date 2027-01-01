package com.gempukku.swccgo.cards.set12.light;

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

/** A Tragedy Has Occurred (printed) */
public class Card_12_037o_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "12_37o"); // ?
                }},
                new HashMap<>() {{
                    put("first", "1_262"); // Ommni Box
                    put("second", "1_262"); // Ommni Box
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void ATragedyHasOccurredPrintedStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("A Tragedy Has Occurred", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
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
        scn.MoveCardsToSideOfTable(scn.GetLSCard("card"));
        scn.MoveCardsToDSHand(scn.GetDSCard("first"));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.EnsureDSForcePile(3);
        scn.EnsureLSForcePile(2);
        scn.DSPlayCard(scn.GetDSCard("first"));
        scn.DSChooseCard(scn.GetTopOfLSReserveDeck());
        return scn;
    }

    @Test
    public void ATragedyHasOccurredPrintedUsesOneForceToStackJustPlayedInterruptAndMakesNextCopyCostMore() {
        var scn = GetPlayed();
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(scn.GetLSCard("card"), "'Grab'");
        scn.PassAllResponses();
        assertTrue(scn.IsStackedOn(scn.GetLSCard("card"), scn.GetDSCard("first")));
        assertEquals(force - 1, scn.GetLSForcePileCount());
        scn.MoveCardsToDSHand(scn.GetDSCard("second"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.EnsureDSForcePile(3);
        int opponents = scn.GetDSForcePileCount();
        scn.DSPlayCard(scn.GetDSCard("second"));
        scn.DSChooseCard(scn.GetTopOfLSReserveDeck());
        scn.PassAllResponses();
        assertTrue(scn.IsStackedOn(scn.GetLSCard("card"), scn.GetDSCard("second")));
        assertEquals(opponents - 2, scn.GetDSForcePileCount());
    }

    @Test
    public void ATragedyHasOccurredPrintedLeavesInterruptAloneWhenDeclined() {
        var scn = GetPlayed();
        assertTrue(scn.LSCardActionAvailable(scn.GetLSCard("card"), "'Grab'"));
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_USED_PILE, scn.GetDSCard("first"));
    }

    @Test
    public void ATragedyHasOccurredPrintedIsImmuneToAlter() {
        var scn = GetScenario();
        scn.StartGame();
        assertTrue(scn.GetLSCard("card").getBlueprint().isImmuneToCardTitle(Title.Alter));
    }
}
