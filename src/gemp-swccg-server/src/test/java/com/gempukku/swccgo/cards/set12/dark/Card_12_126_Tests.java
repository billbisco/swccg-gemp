package com.gempukku.swccgo.cards.set12.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

/** Yeb Yeb Adem'thorn */
public class Card_12_126_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{

                }},
                new HashMap<>() {{
                    put("senate", "12_167"); // Coruscant: Galactic Senate
                    put("card", "12_126"); // Yeb Yeb Adem'thorn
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
    public void YebYebAdemthornStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Yeb Yeb Adem'thorn", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.CORUSCANT, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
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
    public void YebYebAdemthornHasAgendasTradeAndWealth() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"));
        var modifiers = scn.game().getModifiersQuerying();
        assertTrue(modifiers.hasAgenda(scn.gameState(), scn.GetDSCard("card"), Agenda.TRADE));
        assertTrue(modifiers.hasAgenda(scn.gameState(), scn.GetDSCard("card"), Agenda.WEALTH));
    }
    private VirtualTableScenario Peek() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("senate"));
        scn.MoveCardsToLocation(scn.GetDSCard("senate"), scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSUseCardAction(scn.GetDSCard("card"));
        scn.PassAllResponses();
        scn.DSDismissRevealedCards();
        scn.PassAllResponses();
        return scn;
    }
    @Test
    public void YebYebAdemthornMayLoseForceToMakePeekedAtCardLost() {
        var scn = Peek();
        var top = scn.GetTopOfLSReserveDeck();
        int life = scn.GetDSLifeForceRemaining();
        scn.DSChooseYes();
        scn.PassAllResponses();
        scn.DSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertTrue(scn.GetLSLostPile().contains(top));
        assertEquals(life - 1, scn.GetDSLifeForceRemaining());
    }
    @Test
    public void YebYebAdemthornMayReturnPeekedAtCardOncePerTurn() {
        var scn = Peek();
        var top = scn.GetTopOfLSReserveDeck();
        int life = scn.GetDSLifeForceRemaining();
        scn.DSChooseNo();
        scn.PassAllResponses();
        assertEquals(top, scn.GetTopOfLSReserveDeck());
        assertEquals(life, scn.GetDSLifeForceRemaining());
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card")));
    }

    @Test
    public void YebYebAdemthornMayNotPeekOutsideSenateMajority() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card")));
    }
}
