package com.gempukku.swccgo.cards.set11.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

/** Ben Quadinaros' Podracer */
public class Card_11_095_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("anakin", "11_47"); // Anakins Podracer
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("benQuadinarosPodracer", "11_95");
                    put("arena", "11_94"); // Podrace Arena
                    put("boonta", "11_79"); // Boonta Eve Podrace
                    put("bolt", "11_96"); // Dud Bolt's Podracer
                    put("first", "1_212"); // Dark Hours
                    put("second", "1_168"); // Darth Vader
                    put("third", "1_216"); // Fear Will Keep Them In Line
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
    public void BenQuadinarosPodracerStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("benQuadinarosPodracer").getBlueprint();
        
        assertEquals("Ben Quadinaros' Podracer", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.TATOOINE, card.getExpansionSet());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.PODRACER);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.TATOOINE);
            add(Icon.PODRACER);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void BenQuadinarosPodracerDeploysOnPodraceArena() {
        var scn = GetScenario();
        var benQuadinarosPodracer = scn.GetDSCard("benQuadinarosPodracer");
        var arena = scn.GetDSCard("arena");
        var lstart = scn.GetLSStartingLocation();
        var dstart = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveLocationToTable(arena);
        scn.MoveCardsToDSHand(benQuadinarosPodracer);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(benQuadinarosPodracer);
        assertTrue(scn.DSHasCardChoiceAvailable(arena));
        assertTrue(scn.DSHasCardChoicesNotAvailable(dstart, lstart));
        scn.DSChooseCard(arena);
        scn.PassAllResponses();
        assertAtLocation(arena, benQuadinarosPodracer);
    }

    /** Races: one race destiny on this Podracer, two on Dud Bolt's Podracer (the later one on top). */
    private void SetUpRace(VirtualTableScenario scn) {
        var benQuadinarosPodracer = scn.GetDSCard("benQuadinarosPodracer");
        var arena = scn.GetDSCard("arena");
        var boonta = scn.GetDSCard("boonta");
        var bolt = scn.GetDSCard("bolt");
        var first = scn.GetDSCard("first");
        var second = scn.GetDSCard("second");
        var third = scn.GetDSCard("third");
        scn.MoveLocationToTable(arena);
        scn.MoveCardsToLocation(arena, benQuadinarosPodracer, bolt, boonta);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSUseCardAction(boonta);
        scn.PassAllResponses();
        scn.StackCardsOn(benQuadinarosPodracer, first);
        scn.StackCardsOn(bolt, second, third);
        for (var card : new PhysicalCardImpl[]{first, second, third}) {
            card.setRaceDestinyForPlayer(scn.DS);
        }
    }

    @Test
    public void BenQuadinarosPodracerAddsOneToEachOfYourRaceDestiniesHere() {
        var scn = GetScenario();
        //test1: yours
        //test2: not opponent's
        var first = scn.GetDSCard("first");
        scn.StartGame();
        SetUpRace(scn);
        var query = scn.game().getModifiersQuerying();
        assertEquals(4, scn.GetDestiny(first));
        assertEquals(4 + 1, query.getRaceDestiny(scn.gameState(), first), scn.epsilon); //test1
        first.setRaceDestinyForPlayer(scn.LS);
        assertEquals(4, query.getRaceDestiny(scn.gameState(), first), scn.epsilon); //test2
    }

    @Test
    public void BenQuadinarosPodracerExchangesTopmostRaceDestinyOncePerControlPhaseForTwoForce() {
        var scn = GetScenario();
        //test1: the topmost one of Dud Bolt's Podracer
        //test2: once per control phase
        var benQuadinarosPodracer = scn.GetDSCard("benQuadinarosPodracer");
        var bolt = scn.GetDSCard("bolt");
        var first = scn.GetDSCard("first");
        var second = scn.GetDSCard("second");
        var third = scn.GetDSCard("third");
        scn.StartGame();
        SetUpRace(scn);
        scn.LSPass();
        int lost = scn.GetDSLostPileCount();
        scn.DSUseCardAction(benQuadinarosPodracer);
        scn.DSChooseCard(bolt);
        scn.PassAllResponses();
        scn.DSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        scn.DSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(lost + 2, scn.GetDSLostPileCount());
        assertTrue(scn.IsStackedOn(benQuadinarosPodracer, third)); //test1
        assertTrue(scn.IsStackedOn(bolt, second));
        assertTrue(scn.IsStackedOn(bolt, first));
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(benQuadinarosPodracer)); //test2
    }
}
