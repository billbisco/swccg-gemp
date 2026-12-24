package com.gempukku.swccgo.cards.set1.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_1_273_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("one", "1_28");
                    put("one2", "1_19");
                    put("two", "2_17");
                    put("five", "2_53");
                }},
                new HashMap<>() {{
                    put("trinto", "1_273");
                    put("vader", "1_168");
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
    public void TrintoDuabaStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("trinto").getBlueprint();

        assertEquals("Trinto Duaba", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.PREMIERE, card.getExpansionSet());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Light Side's Used Pile holds two cards of destiny 1, one of 2 and one of 5. Dark Side draws the destiny. */
    private void Play(VirtualTableScenario scn, int destiny) {
        var one = scn.GetLSCard("one");
        var one2 = scn.GetLSCard("one2");
        var two = scn.GetLSCard("two");
        var five = scn.GetLSCard("five");
        var trinto = scn.GetDSCard("trinto");
        scn.StartGame();
        scn.MoveCardsToDSHand(trinto);
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToTopOfLSUsedPile(one, one2, two, five);
        scn.SkipToPhase(Phase.BATTLE);
        scn.PrepareDSDestiny(destiny);
        scn.DSPlayCard(trinto);
        scn.PassAllResponses();
        scn.DSDismissRevealedCards();
        scn.LSDismissRevealedCards();
        scn.PassAllResponses();
    }

    @Test
    public void TrintoDuabaMakesAllCardsInOpponentsUsedPileWithSameDestinyNumberLost() {
        var scn = GetScenario();
        var one = scn.GetLSCard("one");
        var one2 = scn.GetLSCard("one2");
        var two = scn.GetLSCard("two");
        var five = scn.GetLSCard("five");

        Play(scn, 5);
        assertInZone(Zone.TOP_OF_LOST_PILE, five);
        assertTrue(scn.GetLSUsedPile().containsAll(java.util.List.of(one, one2, two)));
    }

    @Test
    public void TrintoDuabaMakesSeveralCardsWithSameDestinyNumberLost() {
        var scn = GetScenario();
        var one = scn.GetLSCard("one");
        var one2 = scn.GetLSCard("one2");
        var two = scn.GetLSCard("two");
        var five = scn.GetLSCard("five");

        Play(scn, 1);
        scn.LSChooseCard(one);
        scn.PassAllResponses();
        assertTrue(scn.GetLSLostPile().containsAll(java.util.List.of(one, one2)));
        assertTrue(scn.GetLSUsedPile().containsAll(java.util.List.of(two, five)));
    }

    @Test
    public void TrintoDuabaIsNotPlayableOutsideYourBattlePhaseOrWithEmptyUsedPile() {
        var scn = GetScenario();
        var one = scn.GetLSCard("one");
        var trinto = scn.GetDSCard("trinto");
        //test1: control phase
        //test2: empty Used Pile
        scn.StartGame();
        scn.MoveCardsToDSHand(trinto);
        scn.SkipToPhase(Phase.ACTIVATE);
        scn.MoveCardsToTopOfLSUsedPile(one);
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.DSCardPlayAvailable(trinto)); //test1
        scn.MoveCardsToTopOfLSLostPile(one);
        assertEquals(0, scn.GetLSUsedPileCount());
        scn.SkipToPhase(Phase.BATTLE);
        assertTrue(scn.AwaitingDSBattlePhaseActions());
        assertFalse(scn.DSCardPlayAvailable(trinto)); //test2
    }
}
