package com.gempukku.swccgo.cards.set204.light;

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
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** You Assume Too Much */
public class Card_204_016_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "204_16");
                    put("horox", "12_8");
                    put("liana", "12_11");
                    put("luke", "1_19");
                    put("truth", "12_40");
                }},
                new HashMap<>() {{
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
    public void YouAssumeTooMuchStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("You Assume Too Much", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SET_4, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.POLITICAL, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.CORUSCANT);
            add(Icon.EPISODE_I);
            add(Icon.VIRTUAL_SET_4);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void YouAssumeTooMuchPlacesOneSenatorFromHandToDrawTwoCards() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("card"));
        scn.MoveCardsToLSHand(scn.GetLSCard("liana"), scn.GetLSCard("horox"), scn.GetLSCard("luke"));
        scn.SkipToLSTurn(Phase.CONTROL);
        int hand = scn.GetLSHandCount();
        scn.LSUseCardAction(scn.GetLSCard("card"));
        assertTrue(scn.LSHasCardChoiceNotAvailable(scn.GetLSCard("luke")));
        scn.LSChooseCard(scn.GetLSCard("liana"));
        scn.PassAllResponses();
        assertTrue(scn.IsStackedOn(scn.GetLSCard("card"), scn.GetLSCard("liana")));
        assertEquals(hand - 1 + 2, scn.GetLSHandCount());
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("card")));
    }

    /** This senator is on You Assume Too Much and Liana Merian (peace, trade) on another Political Effect, in Light Side's draw phase. */
    private VirtualTableScenario GetDrawPhase(String senator) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("card"), scn.GetLSCard("truth"));
        scn.StackCardsOn(scn.GetLSCard("card"), scn.GetLSCard(senator));
        scn.StackCardsOn(scn.GetLSCard("truth"), senator.equals("horox") ? scn.GetLSCard("liana") : scn.GetLSCard("horox"));
        scn.SkipToLSTurn(Phase.DRAW);
        return scn;
    }

    @Test
    public void YouAssumeTooMuchWithOrderAgendaPlacesAllCardsOnYourPoliticalEffectsInUsedPile() {
        var scn = GetDrawPhase("horox");
        scn.LSUseCardAction(scn.GetLSCard("card"));
        scn.PassAllResponses();
        scn.LSChooseCard(scn.GetLSCard("horox"));
        scn.PassAllResponses();
        assertTrue(scn.GetLSUsedPile().contains(scn.GetLSCard("horox")));
        assertTrue(scn.GetLSUsedPile().contains(scn.GetLSCard("liana")));
        assertFalse(GetDrawPhase("liana").LSCardActionAvailable(scn.GetLSCard("card")));
    }
}
