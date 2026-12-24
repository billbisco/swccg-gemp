package com.gempukku.swccgo.cards.set4.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_4_073_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("seek", "4_73");
                    put("yoda", "12_35");
                    put("luke", "1_19");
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
                VirtualTableScenario.Open
        );
    }

    @Test
    public void YodaYouSeekYodaStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("seek").getBlueprint();

        assertEquals("Yoda, You Seek Yoda", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.DAGOBAH, card.getExpansionSet());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.DAGOBAH);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void YodaYouSeekYodaRetrievesYodaFromLostPileForOneForce() {
        var scn = GetScenario();
        var seek = scn.GetLSCard("seek");
        var yoda = scn.GetLSCard("yoda");
        var luke = scn.GetLSCard("luke");

        scn.StartGame();
        scn.MoveCardsToLSHand(seek);
        scn.MoveCardsToTopOfLSLostPile(yoda, luke);
        scn.LSActivateForceCheat(4);
        scn.SkipToLSTurn(Phase.CONTROL);
        int force = scn.GetLSForcePileCount();
        scn.LSPlayCard(seek, "Retrieve Yoda");
        scn.PassAllResponses();
        assertEquals(1, scn.LSGetSelectableCount());
        scn.LSChooseCard(yoda);
        scn.PassAllResponses();
        assertEquals(force - 1, scn.GetLSForcePileCount());
        assertInZone(Zone.TOP_OF_USED_PILE, yoda);
        assertTrue(scn.GetLSLostPile().contains(luke));
        assertTrue(scn.GetLSLostPile().contains(seek));
    }

    @Test
    public void YodaYouSeekYodaTakesYodaIntoHandFromReserveDeckForThreeForce() {
        var scn = GetScenario();
        var seek = scn.GetLSCard("seek");
        var yoda = scn.GetLSCard("yoda");
        var luke = scn.GetLSCard("luke");

        scn.StartGame();
        scn.MoveCardsToLSHand(seek);
        scn.MoveCardsToBottomOfLSReserveDeck(yoda, luke);
        scn.LSActivateForceCheat(4);
        scn.SkipToLSTurn(Phase.CONTROL);
        int force = scn.GetLSForcePileCount();
        scn.LSPlayCard(seek, "Take Yoda into hand");
        scn.PassAllResponses();
        assertEquals(1, scn.LSGetSelectableCount());
        scn.LSChooseCard(yoda);
        scn.PassAllResponses();
        assertInHand(yoda);
        assertEquals(force - 3, scn.GetLSForcePileCount());
        assertInZone(Zone.TOP_OF_LOST_PILE, seek);
    }

    @Test
    public void YodaYouSeekYodaCannotTakeYodaIntoHandWithTwoForce() {
        var scn = GetScenario();
        var seek = scn.GetLSCard("seek");
        var yoda = scn.GetLSCard("yoda");

        scn.StartGame();
        scn.MoveCardsToLSHand(seek);
        scn.MoveCardsToTopOfLSLostPile(yoda);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSActivateForceCheat(2);
        scn.DrainLSForcePileTo(2);
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(scn.LSCardPlayAvailable(seek, "Retrieve Yoda"));
        assertFalse(scn.LSCardPlayAvailable(seek, "Take Yoda into hand"));
    }
}
