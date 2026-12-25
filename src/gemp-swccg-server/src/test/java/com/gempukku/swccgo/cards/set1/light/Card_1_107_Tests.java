package com.gempukku.swccgo.cards.set1.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_1_107_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("jedi", "1_107");
                    put("obi", "1_21");
                    put("luke", "1_19");
                }},
                new HashMap<>(),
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
    public void ReturnOfAJediStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("jedi").getBlueprint();

        assertEquals("Return Of A Jedi", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.PREMIERE, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void ReturnOfAJediRetrievesObiWanFromLostPileForOneForce() {
        var scn = GetScenario();
        //test1: only Obi-Wan; he goes to the Used Pile
        var jedi = scn.GetLSCard("jedi");
        var obi = scn.GetLSCard("obi");
        var luke = scn.GetLSCard("luke");

        scn.StartGame();
        scn.MoveCardsToLSHand(jedi);
        scn.MoveCardsToTopOfLSLostPile(obi, luke);
        scn.EnsureLSForcePile(5);
        scn.SkipToLSTurn(Phase.CONTROL);
        int force = scn.GetLSForcePileCount();
        scn.LSPlayCard(jedi, "Retrieve Obi-Wan");
        scn.PassAllResponses();
        assertEquals(1, scn.LSGetSelectableCount());
        scn.LSChooseCard(obi);
        scn.PassAllResponses();
        assertEquals(force - 1, scn.GetLSForcePileCount());
        assertInZone(Zone.USED_PILE, obi); //test1
        assertInZone(Zone.LOST_PILE, luke, jedi);
    }

    @Test
    public void ReturnOfAJediTakesObiWanIntoHandFromReserveDeckForThreeForce() {
        var scn = GetScenario();
        var jedi = scn.GetLSCard("jedi");
        var obi = scn.GetLSCard("obi");
        var luke = scn.GetLSCard("luke");

        scn.StartGame();
        scn.MoveCardsToLSHand(jedi);
        scn.EnsureLSForcePile(5);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfLSReserveDeck(obi, luke);
        int force = scn.GetLSForcePileCount();
        scn.LSPlayCard(jedi, "Take Obi-Wan into hand from Reserve Deck");
        scn.PassAllResponses();
        assertEquals(1, scn.LSGetSelectableCount());
        scn.LSChooseCard(obi);
        scn.PassAllResponses();
        assertEquals(force - 3, scn.GetLSForcePileCount());
        assertInHand(obi);
        assertInZone(Zone.LOST_PILE, jedi);
    }

    @Test
    public void ReturnOfAJediMayNotTakeObiWanIntoHandWithTwoForce() {
        var scn = GetScenario();
        var jedi = scn.GetLSCard("jedi");
        var luke = scn.GetLSCard("luke");

        scn.StartGame();
        scn.MoveCardsToLSHand(jedi);
        scn.MoveCardsToTopOfLSLostPile(luke);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.DrainLSForcePileTo(2);
        assertFalse(scn.LSCardPlayAvailable(jedi, "Retrieve Obi-Wan")); // Obi-Wan is not in Lost Pile
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("obi"));
        scn.LSPass();
        scn.DSPass();
        assertTrue(scn.LSCardPlayAvailable(jedi, "Retrieve Obi-Wan"));
        assertFalse(scn.LSCardPlayAvailable(jedi, "Take Obi-Wan into hand from Reserve Deck"));
    }
}
