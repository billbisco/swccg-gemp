package com.gempukku.swccgo.cards.set12.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

/** Tendau Bendon */
public class Card_12_032_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("senate", "12_75"); // Coruscant: Galactic Senate
                    put("luke", "1_19"); // Luke Skywalker
                    put("leia", "1_17"); // Leia Organa
                    put("card", "12_32"); // Tendau Bendon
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
    public void TendauBendonStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Tendau Bendon", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.CORUSCANT, card.getExpansionSet());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        assertEquals(Species.ITHORIAN, card.getSpecies());
        assertEquals(2, card.getPolitics(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REPUBLIC);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CORUSCANT);
            add(Icon.EPISODE_I);
            add(Icon.REPUBLIC);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SENATOR);
        }});
    }
    @Test
    public void TendauBendonHasAgendasJusticeAndPeace() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("card"));
        assertTrue(scn.game().getModifiersQuerying().hasAgenda(scn.gameState(), scn.GetLSCard("card"), Agenda.JUSTICE));
        assertTrue(scn.game().getModifiersQuerying().hasAgenda(scn.gameState(), scn.GetLSCard("card"), Agenda.PEACE));
    }

    @Test
    public void TendauBendonPlacesHandInUsedPileToDrawUpToFourCardsWhileInSenateMajority() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("senate"));
        scn.MoveCardsToLocation(scn.GetLSCard("senate"), scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.ACTIVATE);
        for (var card : new ArrayList<>(scn.GetLSHand())) scn.MoveCardsToBottomOfOwnReserveDeck((PhysicalCardImpl) card);
        scn.MoveCardsToLSHand(scn.GetLSCard("luke"), scn.GetLSCard("leia"));
        scn.SkipToPhase(Phase.CONTROL);
        int used = scn.GetLSUsedPileCount();
        scn.LSUseCardAction(scn.GetLSCard("card"));
        scn.LSChooseCard(scn.GetLSCard("luke"));
        scn.PassAllResponses();
        scn.LSExpectDecision("Choose number of cards to draw");
        assertEquals("4", scn.LSGetFirstADParam("max"));
        scn.LSDecided(3);
        scn.PassAllResponses();
        assertEquals(3, scn.GetLSHandCount());
        assertEquals(used + 2, scn.GetLSUsedPileCount());
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("card")));
    }

    @Test
    public void TendauBendonMayNotReplaceHandOutsideSenateMajority() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("card"));
        scn.MoveCardsToLSHand(scn.GetLSCard("luke"), scn.GetLSCard("leia"));
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("card")));
    }
}
