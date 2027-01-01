package com.gempukku.swccgo.cards.set4.light;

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

public class Card_4_058o_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("recoil", "4_58o");
                    put("rebel", "1_28");
                    put("rebel2", "1_28");
                }},
                new HashMap<>() {{
                    put("trooper", "1_194");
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
    public void RecoilInFearPrintedStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("recoil").getBlueprint();

        assertEquals("Recoil In Fear", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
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

    /** Light Side plays it with one other card in hand. */
    private void Redraw(VirtualTableScenario scn, boolean opponentHasHand) {
        var recoil = scn.GetLSCard("recoil");
        var rebel = scn.GetLSCard("rebel");
        var rebel2 = scn.GetLSCard("rebel2");
        var trooper = scn.GetDSCard("trooper");
        scn.StartGame();
        scn.SkipToLSTurn();
        scn.MoveCardsToLSHand(recoil, rebel);
        if (opponentHasHand)
            scn.MoveCardsToDSHand(trooper);
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToTopOfLSUsedPile(rebel2);
        int force = scn.GetLSForcePileCount();
        scn.LSPlayCard(recoil);
        scn.PassAllResponses();
        assertEquals(force - 3, scn.GetLSForcePileCount());
        assertInZone(Zone.LOST_PILE, recoil);
        assertFalse(scn.GetLSUsedPile().contains(rebel2));
        assertEquals(1, scn.GetLSHandCount());
        assertEquals(opponentHasHand ? 1 : 0, scn.GetDSHandCount());
    }

    @Test
    public void RecoilInFearPrintedMakesEachPlayerRedrawHandAndRecyclesUsedPile() {
        var scn = GetScenario();
        Redraw(scn, true);
    }

    @Test
    public void RecoilInFearPrintedMayBePlayedWhenOpponentHasNoHand() {
        var scn = GetScenario();
        Redraw(scn, false);
    }

    @Test
    public void RecoilInFearPrintedMayNotBePlayedWithTwoForce() {
        var scn = GetScenario();
        var recoil = scn.GetLSCard("recoil");
        scn.StartGame();
        scn.MoveCardsToLSHand(recoil);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertTrue(scn.LSCardPlayAvailable(recoil));
        scn.DrainLSForcePileTo(2);
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.LSCardPlayAvailable(recoil));
    }
}
