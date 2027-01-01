package com.gempukku.swccgo.cards.set4.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_4_151_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("rebel", "1_28");
                }},
                new HashMap<>() {{
                    put("uncertain", "4_151");
                    put("trooper", "1_194");
                    put("trooper2", "1_194");
                }},
                20, 20,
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
    public void UncertainIsTheFutureStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("uncertain").getBlueprint();

        assertEquals("Uncertain Is The Future", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.DAGOBAH, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DAGOBAH);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    /** Dark Side plays it with one other card in hand. */
    private void Redraw(VirtualTableScenario scn, boolean opponentHasHand) {
        var uncertain = scn.GetDSCard("uncertain");
        var trooper = scn.GetDSCard("trooper");
        var trooper2 = scn.GetDSCard("trooper2");
        var rebel = scn.GetLSCard("rebel");
        scn.StartGame();
        scn.MoveCardsToDSHand(uncertain, trooper);
        if (opponentHasHand)
            scn.MoveCardsToLSHand(rebel);
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToTopOfDSUsedPile(trooper2);
        int force = scn.GetDSForcePileCount();
        scn.DSPlayCard(uncertain);
        scn.PassAllResponses();
        assertEquals(force - 3, scn.GetDSForcePileCount());
        assertInZone(Zone.LOST_PILE, uncertain);
        assertFalse(scn.GetDSUsedPile().contains(trooper2));
        assertEquals(1, scn.GetDSHandCount());
        assertEquals(opponentHasHand ? 1 : 0, scn.GetLSHandCount());
    }

    @Test
    public void UncertainIsTheFutureMakesEachPlayerRedrawHandAndRecyclesUsedPile() {
        var scn = GetScenario();
        Redraw(scn, true);
    }

    @Test
    public void UncertainIsTheFutureMayBePlayedWhenOpponentHasNoHand() {
        var scn = GetScenario();
        Redraw(scn, false);
    }

    @Test
    public void UncertainIsTheFutureMayNotBePlayedWithTwoForce() {
        var scn = GetScenario();
        var uncertain = scn.GetDSCard("uncertain");
        scn.StartGame();
        scn.MoveCardsToDSHand(uncertain);
        scn.SkipToPhase(Phase.CONTROL);
        assertTrue(scn.DSCardPlayAvailable(uncertain));
        scn.DrainDSForcePileTo(2);
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.DSCardPlayAvailable(uncertain));
    }
}
