package com.gempukku.swccgo.cards.set1.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

/** Leia's Back */
public class Card_1_094_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("leiasBack", "1_94");
                    put("leia", "1_17"); // Leia Organa
                    put("leia2", "110_1"); // Boushh
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{ }},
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
    public void LeiasBackStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("leiasBack").getBlueprint();
        
        assertEquals("Leia's Back", card.getTitle());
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
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void LeiasBackRetrievesLeiaFromLostPileForOneForce() {
        var scn = GetScenario();
        //test1: Leia only
        var leiasBack = scn.GetLSCard("leiasBack");
        var leia = scn.GetLSCard("leia");
        var luke = scn.GetLSCard("luke");
        scn.StartGame();
        scn.MoveCardsToLSHand(leiasBack);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(1);
        scn.DrainLSForcePileTo(1);
        scn.MoveCardsToTopOfLSLostPile(leia, luke);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.LSPlayCard(leiasBack, "Retrieve");
        scn.PassAllResponses();
        assertEquals(1, scn.LSGetSelectableCount());
        scn.LSChooseCard(leia);
        scn.PassAllResponses();
        assertInZone(Zone.USED_PILE, leia); //test1
        assertInZone(Zone.LOST_PILE, luke, leiasBack);
        assertEquals(0, scn.GetLSForcePileCount());
    }

    @Test
    public void LeiasBackTakesLeiaIntoHandFromReserveDeckForThreeForce() {
        var scn = GetScenario();
        //test1: Leia (either card) only
        var leiasBack = scn.GetLSCard("leiasBack");
        var leia = scn.GetLSCard("leia");
        var leia2 = scn.GetLSCard("leia2");
        var luke = scn.GetLSCard("luke");
        scn.StartGame();
        scn.MoveCardsToLSHand(leiasBack);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(3);
        scn.MoveCardsToTopOfLSReserveDeck(leia, leia2, luke);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSPlayCard(leiasBack, "into hand");
        scn.PassAllResponses();
        assertTrue(scn.LSHasCardChoiceAvailable(leia));
        assertEquals(2, scn.LSGetSelectableCount()); // Leia and Boushh
        scn.LSChooseCard(leia);
        scn.PassAllResponses();
        assertInHand(leia);
        assertEquals(force - 3, scn.GetLSForcePileCount());
    }
}
