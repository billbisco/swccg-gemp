package com.gempukku.swccgo.cards.set3.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

/** Exhaustion */
public class Card_3_123_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                    put("leia", "1_17"); // Leia Organa
                    put("han", "1_11"); // Han Solo
                    put("tatooine", "1_127"); // Tatooine
                    put("nightfall", "1_56"); // Nightfall
                }},
                new HashMap<>() {{
                    put("storm", "1_194"); // Stormtrooper
                    put("card", "3_123"); // Exhaustion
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
    public void ExhaustionStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Exhaustion", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.HOTH, card.getExpansionSet());
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.HOTH);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }
    @Test
    public void ExhaustionMakesOpponentLoseOneForceForEachMissingCharacter() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"), scn.GetLSCard("leia"), scn.GetLSCard("han"), scn.GetDSCard("storm"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.MakeCardGoMissing(scn.GetLSCard("luke"));
        scn.MakeCardGoMissing(scn.GetLSCard("leia"));
        scn.MakeCardGoMissing(scn.GetDSCard("storm"));
        scn.SkipToPhase(Phase.CONTROL);
        int life = scn.GetLSLifeForceRemaining();
        scn.DSPlayCard(scn.GetDSCard("card"), "opponent lose");
        scn.PassAllResponses();
        scn.LSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(life - 2, scn.GetLSLifeForceRemaining());
        assertTrue(scn.GetDSLostPile().contains(scn.GetDSCard("card")));
    }

    @Test
    public void ExhaustionMakesMissingCharacterUnderNighttimeConditionsLost() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("tatooine"));
        scn.AttachCardsTo(scn.GetLSCard("tatooine"), scn.GetLSCard("nightfall"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"), scn.GetLSCard("leia"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("han"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.MakeCardGoMissing(scn.GetLSCard("luke"));
        scn.MakeCardGoMissing(scn.GetLSCard("han"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPlayCard(scn.GetDSCard("card"), "Make missing");
        assertTrue(scn.DSHasCardChoiceAvailable(scn.GetLSCard("luke")));
        assertFalse(scn.DSHasCardChoiceAvailable(scn.GetLSCard("leia")));
        assertFalse(scn.DSHasCardChoiceAvailable(scn.GetLSCard("han")));
        scn.DSChooseCard(scn.GetLSCard("luke"));
        scn.PassAllResponses();
        assertTrue(scn.GetLSLostPile().contains(scn.GetLSCard("luke")));
    }

    @Test
    public void ExhaustionMayNotBePlayedWithoutMissingCharacter() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("card")));
        scn.MakeCardGoMissing(scn.GetLSCard("luke"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPass();
        assertTrue(scn.DSCardPlayAvailable(scn.GetDSCard("card"), "opponent lose"));
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("card"), "Make missing"));
    }
}
