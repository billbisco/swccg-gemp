package com.gempukku.swccgo.cards.set10.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_10_038_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("revolution", "1_62");
                    put("revolution2", "1_62");
                    put("trooper1", "1_28");
                    put("trooper2", "1_28");
                    put("luke", "1_19");
                    put("han", "1_11");
                }},
                new HashMap<>() {{
                    put("combo", "10_38");
                    put("combo2", "10_38");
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
    public void EvaderAndMonnokStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("combo").getBlueprint();

        assertEquals("Evader & Monnok", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.REFLECTIONS_II, card.getExpansionSet());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED_OR_LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.REFLECTIONS_II);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    private void GiveLightCards(VirtualTableScenario scn, int count) {
        while (scn.GetLSHandCount() < count) {
            scn.DrawCardsFromReserve(scn.LS, 1);
        }
    }

    @Test
    public void EvaderAndMonnokUsedCancelsAllRevolutions() {
        var scn = GetScenario();
        var revolution = scn.GetLSCard("revolution");
        var revolution2 = scn.GetLSCard("revolution2");
        var combo = scn.GetDSCard("combo");

        scn.StartGame();
        scn.MoveCardsToDSHand(combo);
        scn.SkipToPhase(Phase.CONTROL);
        scn.AttachCardsTo(scn.GetDSStartingLocation(), revolution);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.AttachCardsTo(scn.GetLSStartingLocation(), revolution2);
        scn.SkipToPhase(Phase.BATTLE);
        int lost = scn.GetLSLostPileCount();
        scn.DSPlayUsedInterrupt(combo);
        scn.PassAllResponses();
        scn.DSChooseCard(revolution);
        scn.PassAllResponses();
        assertTrue(scn.GetLSLostPile().contains(revolution));
        assertTrue(scn.GetLSLostPile().contains(revolution2));
        assertEquals(lost + 2, scn.GetLSLostPileCount());
        assertTrue(scn.GetDSUsedPile().contains(combo));
    }

    @Test
    public void EvaderAndMonnokUsedPlacesAllButEightCardsInUsedPileWhenOpponentHasThirteen() {
        var scn = GetScenario();
        var combo = scn.GetDSCard("combo");

        scn.StartGame();
        scn.MoveCardsToDSHand(combo);
        GiveLightCards(scn, 13);
        scn.SkipToPhase(Phase.CONTROL);
        assertEquals(13, scn.GetLSHandCount());
        int used = scn.GetLSUsedPileCount();
        scn.DSPlayUsedInterrupt(combo);
        scn.PassAllResponses();
        assertEquals(8, scn.GetLSHandCount());
        assertEquals(used + 5, scn.GetLSUsedPileCount());
    }

    @Test
    public void EvaderAndMonnokUsedCannotBePlayedWhenOpponentHasTwelveCards() {
        var scn = GetScenario();
        var combo = scn.GetDSCard("combo");

        scn.StartGame();
        scn.MoveCardsToDSHand(combo);
        GiveLightCards(scn, 12);
        scn.SkipToPhase(Phase.CONTROL);
        assertEquals(12, scn.GetLSHandCount());
        assertTrue(scn.AwaitingDSControlPhaseActions());
        assertFalse(scn.DSPlayUsedInterruptAvailable(combo));
    }

    @Test
    public void EvaderAndMonnokLostLosesDuplicatesInOpponentsHandForFourForce() {
        var scn = GetScenario();
        //test1: 4 Force
        //test2: both copies are lost, the others stay
        var trooper1 = scn.GetLSCard("trooper1");
        var trooper2 = scn.GetLSCard("trooper2");
        var luke = scn.GetLSCard("luke");
        var han = scn.GetLSCard("han");
        var combo = scn.GetDSCard("combo");

        scn.StartGame();
        scn.MoveCardsToDSHand(combo);
        scn.MoveCardsToLSHand(trooper1, trooper2, luke, han);
        scn.DSActivateForceCheat(5);
        scn.SkipToPhase(Phase.CONTROL);
        int force = scn.GetDSForcePileCount();
        scn.DSPlayLostInterrupt(combo);
        scn.PassAllResponses();
        scn.DSDismissRevealedCards();
        scn.PassAllResponses();
        scn.LSChooseCard(trooper1);
        scn.PassAllResponses();
        assertEquals(force - 4, scn.GetDSForcePileCount()); //test1
        assertTrue(scn.GetLSLostPile().contains(trooper1)); //test2
        assertTrue(scn.GetLSLostPile().contains(trooper2));
        assertInHand(luke, han);
    }
}
