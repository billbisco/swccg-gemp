package com.gempukku.swccgo.cards.set4.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/** Voyeur */
public class Card_4_153_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("alter", "1_71");
                    put("alter2", "1_71");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("card", "4_153");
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
    public void VoyeurStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Voyeur", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.RESTRICTED_2, card.getUniqueness());
        assertEquals(ExpansionSet.DAGOBAH, card.getExpansionSet());
        assertEquals(Rarity.C, card.getRarity());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED_OR_LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.DAGOBAH);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Dark Side names Alter while two copies and Luke are in Light Side's Used Pile, then chooses this option. */
    private VirtualTableScenario GetPlayed(String option) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.MoveCardsToTopOfLSUsedPile(scn.GetLSCard("luke"), scn.GetLSCard("alter"), scn.GetLSCard("alter2"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPlayCard(scn.GetDSCard("card"));
        scn.DSChooseOption(scn.GetLSCard("alter").getBlueprint().getTitle());
        scn.PassAllResponses();
        scn.DSDismissRevealedCards();
        scn.LSDismissRevealedCards();
        scn.PassAllResponses();
        scn.DSChooseOption(option);
        scn.PassAllResponses();
        return scn;
    }

    @Test
    public void VoyeurUsedMakesOpponentLoseOneForceForEachCopy() {
        var scn = GetPlayed("Used");
        scn.LSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(2, scn.GetLSLostPileCount());
        assertTrue(scn.GetLSUsedPile().contains(scn.GetLSCard("alter")));
        assertTrue(scn.GetLSUsedPile().contains(scn.GetLSCard("alter2")));
        assertTrue(scn.GetDSUsedPile().contains(scn.GetDSCard("card")));
    }

    @Test
    public void VoyeurLostMakesEachCopyLost() {
        var scn = GetPlayed("Lost");
        scn.LSChooseCard(scn.GetLSCard("alter"));
        scn.PassAllResponses();
        assertTrue(scn.GetLSLostPile().contains(scn.GetLSCard("alter")));
        assertTrue(scn.GetLSLostPile().contains(scn.GetLSCard("alter2")));
        assertTrue(scn.GetLSUsedPile().contains(scn.GetLSCard("luke")));
        assertTrue(scn.GetDSLostPile().contains(scn.GetDSCard("card")));
    }
}
