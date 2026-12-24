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

/** Baseless Accusations */
public class Card_12_056_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("baselessAccusations", "12_56");
                    put("horox", "12_8"); // Horox Ryyder
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("senate", "12_167"); // Galactic Senate
                    put("aks", "12_97"); // Aks Moe
                    put("baskol", "12_98"); // Baskol Yeesrim
                    put("vader", "1_168"); // Darth Vader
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
    public void BaselessAccusationsStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("baselessAccusations").getBlueprint();
        
        assertEquals("Baseless Accusations", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.CORUSCANT, card.getExpansionSet());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CORUSCANT);
            add(Icon.INTERRUPT);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    private float GetPolitics(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().getPolitics(scn.gameState(), card);
    }

    @Test
    public void BaselessAccusationsCancelsGameTextAndResetsPoliticsOfOpponentsSenatorForRemainderOfTurn() {
        var scn = GetScenario();
        //test1: during opponent's control phase, opponent's senators at the Senate only
        //test2: until end of turn
        var baselessAccusations = scn.GetLSCard("baselessAccusations");
        var horox = scn.GetLSCard("horox");
        var senate = scn.GetDSCard("senate");
        var aks = scn.GetDSCard("aks");
        var baskol = scn.GetDSCard("baskol");
        var vader = scn.GetDSCard("vader");
        var dstart = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveLocationToTable(senate);
        scn.MoveCardsToLSHand(baselessAccusations);
        scn.MoveCardsToLocation(senate, horox, aks, vader);
        scn.MoveCardsToLocation(dstart, baskol);
        float politics = GetPolitics(scn, aks);
        assertTrue(politics > 0);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPass();
        scn.LSPlayCard(baselessAccusations);
        assertTrue(scn.LSHasCardChoiceAvailable(aks)); //test1
        assertTrue(scn.LSHasCardChoicesNotAvailable(baskol, vader, horox));
        scn.LSChooseCard(aks);
        scn.PassAllResponses();
        assertEquals(0, GetPolitics(scn, aks), scn.epsilon);
        assertTrue(aks.isGameTextCanceled());
        assertInZone(Zone.LOST_PILE, baselessAccusations);
        scn.SkipToPhase(Phase.DRAW);
        scn.PassDrawActions();
        scn.PassAllResponses();
        assertEquals(scn.LS, scn.GetCurrentPlayer());
        assertEquals(politics, GetPolitics(scn, aks), scn.epsilon); //test2
        assertFalse(aks.isGameTextCanceled());
    }

    @Test
    public void BaselessAccusationsRequiresYourCharacterWithPoliticsPresent() {
        var scn = GetScenario();
        var baselessAccusations = scn.GetLSCard("baselessAccusations");
        var luke = scn.GetLSCard("luke");
        var senate = scn.GetDSCard("senate");
        var aks = scn.GetDSCard("aks");
        scn.StartGame();
        scn.MoveLocationToTable(senate);
        scn.MoveCardsToLSHand(baselessAccusations);
        scn.MoveCardsToLocation(senate, luke, aks);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardPlayAvailable(baselessAccusations));
    }

    @Test
    public void BaselessAccusationsMayNotBePlayedOutsideAControlPhase() {
        var scn = GetScenario();
        var baselessAccusations = scn.GetLSCard("baselessAccusations");
        var horox = scn.GetLSCard("horox");
        var senate = scn.GetDSCard("senate");
        var aks = scn.GetDSCard("aks");
        scn.StartGame();
        scn.MoveLocationToTable(senate);
        scn.MoveCardsToLSHand(baselessAccusations);
        scn.MoveCardsToLocation(senate, horox, aks);
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertFalse(scn.LSCardPlayAvailable(baselessAccusations));
    }
}
