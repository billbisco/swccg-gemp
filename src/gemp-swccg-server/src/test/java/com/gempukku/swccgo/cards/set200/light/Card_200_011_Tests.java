package com.gempukku.swccgo.cards.set200.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Dorme */
public class Card_200_011_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "200_11");
                    put("amidala", "12_22");
                }},
                new HashMap<>() {{
                    put("spy", "1_177");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void DormeStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Dorme", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SET_0, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REPUBLIC);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REPUBLIC);
            add(Icon.EPISODE_I);
            add(Icon.VIRTUAL_SET_0);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.FEMALE);
            add(Keyword.SPY);
            add(Keyword.HANDMAIDEN);
        }});
    }

    @Test
    public void DormeActivatesOneForceOncePerTurnIfAmidalaAtAnotherLocation() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("card"), scn.GetLSCard("amidala"));
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("card"), "Activate 1 Force"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("amidala"));
        scn.SkipToLSTurn(Phase.CONTROL);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(scn.GetLSCard("card"), "Activate 1 Force");
        scn.PassAllResponses();
        assertEquals(force + 1, scn.GetLSForcePileCount());
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("card"), "Activate 1 Force"));
    }

    /** Dorme draws these two destiny against an Undercover Garindan (ability 1) here and keeps the first. */
    private VirtualTableScenario GetDraw(int kept, int other) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("card"), scn.GetDSCard("spy"));
        scn.MakeCardGoUndercover(scn.GetDSCard("spy"));
        scn.SkipToLSTurn(Phase.MOVE);
        scn.PrepareLSDestiny(other);
        scn.PrepareLSDestiny(kept);
        var keptCard = (PhysicalCardImpl) scn.GetTopOfLSReserveDeck();
        int hand = scn.GetLSHandCount();
        scn.LSUseCardAction(scn.GetLSCard("card"), "cover");
        scn.LSChooseCard(scn.GetDSCard("spy"));
        scn.PassAllResponses();
        scn.LSChooseCard(keptCard);
        scn.PassAllResponses();
        assertEquals(hand + 1, scn.GetLSHandCount());
        return scn;
    }

    @Test
    public void DormeDrawsTwoDestinyAndChoosesOneToBreakCoverOfUndercoverSpyHere() {
        assertFalse(GetDraw(1, 0).GetDSCard("spy").isUndercover());
        assertTrue(GetDraw(0, 1).GetDSCard("spy").isUndercover());
    }
}
