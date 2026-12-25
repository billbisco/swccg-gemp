package com.gempukku.swccgo.cards.set11.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.*;

public class Card_11_038_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("neck", "11_38");
                    put("arena", "11_44");
                    put("podracer", "11_47");
                    put("two", "2_17");
                    put("five", "2_53");
                }},
                new HashMap<>() {{
                    put("race", "11_79");
                    put("dspodracer", "11_97");
                    put("dsone", "1_194");
                    put("dsfive", "1_318");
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
    public void NeckAndNeckStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("neck").getBlueprint();

        assertEquals("Neck And Neck", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.TATOOINE, card.getExpansionSet());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.TATOOINE);
            add(Icon.EPISODE_I);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** A Podrace is on and both Podracers have the given race destinies in Light Side's deploy phase. */
    private void Race(VirtualTableScenario scn, String lightSide, String darkSide) {
        var neck = scn.GetLSCard("neck");
        var arena = scn.GetLSCard("arena");
        var podracer = scn.GetLSCard("podracer");
        var race = scn.GetDSCard("race");
        var dspodracer = scn.GetDSCard("dspodracer");
        scn.StartGame();
        scn.MoveLocationToTable(arena);
        scn.AttachCardsTo(arena, race, podracer, dspodracer);
        scn.MoveCardsToLSHand(neck);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSUseCardAction(race, "Initiate a Podrace");
        scn.PassAllResponses();
        scn.StackCardsOn(podracer, scn.GetLSCard(lightSide));
        scn.GetLSCard(lightSide).setRaceDestinyForPlayer(VirtualTableScenario.LS);
        scn.StackCardsOn(dspodracer, scn.GetDSCard(darkSide));
        scn.GetDSCard(darkSide).setRaceDestinyForPlayer(VirtualTableScenario.DS);
        scn.SkipToLSTurn(Phase.DEPLOY);
    }

    @Test
    public void NeckAndNeckKeepsOpponentFromDrawingRaceDestinyNextControlPhaseIfDifferenceIsLessThanFour() {
        var scn = GetScenario();
        var neck = scn.GetLSCard("neck");
        var race = scn.GetDSCard("race");
        //test1: race totals 2 and 1 + 3; it costs 1 Force
        //test2: Dark Side may not draw race destiny in the next control phase, Light Side may
        //test3: Dark Side may again in its following control phase
        Race(scn, "two", "dsone");
        int lost = scn.GetLSLostPileCount();
        scn.LSPlayCard(neck);
        scn.PassAllResponses();
        scn.LSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(lost + 2, scn.GetLSLostPileCount()); //test1
        scn.SkipToDSTurn(Phase.CONTROL);
        assertFalse(scn.DSCardActionAvailable(race, "Draw race destiny")); //test2
        scn.DSPass();
        assertTrue(scn.LSCardActionAvailable(race, "Draw race destiny"));
        scn.SkipToLSTurn();
        scn.SkipToDSTurn(Phase.CONTROL);
        assertTrue(scn.DSCardActionAvailable(race, "Draw race destiny")); //test3
    }

    @Test
    public void NeckAndNeckIsNotPlayableIfDifferenceIsFourOrMore() {
        var scn = GetScenario();
        var neck = scn.GetLSCard("neck");

        Race(scn, "two", "dsfive");
        assertTrue(scn.AwaitingLSDeployPhaseActions());
        assertFalse(scn.LSCardPlayAvailable(neck));
    }

    /** Cards are lost until each player has the given Life Force; Light Side holds the Interrupt in its control phase. */
    private void ReduceLifeForce(VirtualTableScenario scn, int lightSide, int darkSide) {
        var neck = scn.GetLSCard("neck");
        scn.StartGame();
        scn.MoveCardsToLSHand(neck);
        scn.SkipToLSTurn(Phase.CONTROL);
        while (scn.GetLSLifeForceRemaining() > lightSide) scn.MoveCardsToTopOfLSLostPile(scn.GetTopOfLSReserveDeck());
        while (scn.GetDSLifeForceRemaining() > darkSide) scn.MoveCardsToTopOfDSLostPile(scn.GetTopOfDSReserveDeck());
        scn.SkipToPhase(Phase.DEPLOY);
    }

    @Test
    public void NeckAndNeckMakesBothPlayersRetrieveFourForceIfBothHaveLessThanTenLifeForce() {
        var scn = GetScenario();
        var neck = scn.GetLSCard("neck");

        ReduceLifeForce(scn, 9, 9);
        int lostLS = scn.GetLSLostPileCount();
        int lostDS = scn.GetDSLostPileCount();
        scn.LSPlayCard(neck);
        scn.PassAllResponses();
        assertEquals(lostLS - 4 + 1, scn.GetLSLostPileCount());
        assertEquals(lostDS - 4, scn.GetDSLostPileCount());
    }

    @Test
    public void NeckAndNeckDoesNotMakePlayersRetrieveForceIfOneHasTenLifeForce() {
        var scn = GetScenario();
        var neck = scn.GetLSCard("neck");

        ReduceLifeForce(scn, 9, 10);
        assertTrue(scn.AwaitingLSDeployPhaseActions());
        assertFalse(scn.LSCardPlayAvailable(neck));
    }

    @Test
    public void NeckAndNeckPlayedDuringAControlPhaseDoesNotStopRaceDestinyInThatPhase() {
        var scn = GetScenario();
        var race = scn.GetDSCard("race");
        Race(scn, "two", "dsone");
        scn.SkipToDSTurn(Phase.CONTROL);
        assertTrue(scn.DSCardActionAvailable(race, "Draw race destiny"));
        scn.DSPass();
        scn.LSPlayCard(scn.GetLSCard("neck"));
        scn.PassAllResponses();
        scn.LSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertTrue(scn.DSCardActionAvailable(race, "Draw race destiny"));
    }
}
