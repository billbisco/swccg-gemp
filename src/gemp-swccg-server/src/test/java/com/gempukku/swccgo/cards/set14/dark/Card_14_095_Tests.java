package com.gempukku.swccgo.cards.set14.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_14_095_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146");
                }},
                new HashMap<>() {{
                    put("results", "14_95");
                    put("dfs", "14_115");
                    put("dfs2", "14_116");
                    put("landing", "14_119");
                    put("tie", "1_304");
                    put("naboo", "12_169");
                    put("tatooine", "1_289");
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
    public void AtLastWeAreGettingResultsStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("results").getBlueprint();

        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.THEED_PALACE, card.getExpansionSet());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.THEED_PALACE);
            add(Icon.EFFECT);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    /** The Effect on table with a [Trade Federation] starfighter at Naboo and another at Tatooine. */
    private void ResultsOnTable(VirtualTableScenario scn) {
        var results = scn.GetDSCard("results");
        var dfs = scn.GetDSCard("dfs");
        var dfs2 = scn.GetDSCard("dfs2");
        var naboo = scn.GetDSCard("naboo");
        var tatooine = scn.GetDSCard("tatooine");
        scn.MoveLocationToTable(naboo);
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(naboo, dfs);
        scn.MoveCardsToLocation(tatooine, dfs2);
        scn.MoveCardsToDSSideOfTable(results);
    }

    @Test
    public void AtLastWeAreGettingResultsMakesYourTradeFederationStarfightersForfeitPlusTwo() {
        var scn = GetScenario();
        //test1: not a [Trade Federation] capital starship or another starfighter
        var dfs = scn.GetDSCard("dfs");
        var landing = scn.GetDSCard("landing");
        var tie = scn.GetDSCard("tie");
        var naboo = scn.GetDSCard("naboo");

        scn.StartGame();
        ResultsOnTable(scn);
        scn.MoveCardsToLocation(naboo, landing, tie);
        assertEquals(3 + 2, scn.GetForfeit(dfs));
        assertEquals(3, scn.GetForfeit(landing)); //test1
        assertEquals(2, scn.GetForfeit(tie));
    }

    private void LSLosesOneForce(VirtualTableScenario scn) {
        int lost = scn.GetLSLostPileCount();
        scn.LSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(lost + 1, scn.GetLSLostPileCount());
    }

    @Test
    public void AtLastWeAreGettingResultsOpponentLosesOneForceOnceDuringEachDrawPhase() {
        var scn = GetScenario();
        //test1: in your draw phase, once
        //test2: in the opponent's draw phase as well
        var results = scn.GetDSCard("results");

        scn.StartGame();
        ResultsOnTable(scn);
        scn.SkipToPhase(Phase.DRAW);
        scn.DSUseCardAction(results);
        scn.PassAllResponses();
        LSLosesOneForce(scn); //test1
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(results));
        scn.SkipToLSTurn(Phase.DRAW);
        scn.LSPass();
        scn.DSUseCardAction(results);
        scn.PassAllResponses();
        LSLosesOneForce(scn); //test2
    }

    @Test
    public void AtLastWeAreGettingResultsOpponentLosesForceAtEndOfDrawPhaseIfNotAskedBefore() {
        var scn = GetScenario();

        scn.StartGame();
        ResultsOnTable(scn);
        scn.SkipToPhase(Phase.DRAW);
        scn.PassDrawActions();
        scn.PassAllResponses();
        LSLosesOneForce(scn);
    }

    @Test
    public void AtLastWeAreGettingResultsOpponentLosesNothingWhileTheyOccupyABattlegroundSystem() {
        var scn = GetScenario();
        //test1: together with Dark Side is enough
        var xwing = scn.GetLSCard("xwing");
        var results = scn.GetDSCard("results");
        var naboo = scn.GetDSCard("naboo");

        scn.StartGame();
        ResultsOnTable(scn);
        scn.MoveCardsToLocation(naboo, xwing);
        scn.SkipToPhase(Phase.DRAW);
        scn.DSExpectDecision("Choose Draw action");
        assertFalse(scn.DSCardActionAvailable(results)); //test1
        int lost = scn.GetLSLostPileCount();
        scn.PassDrawActions();
        scn.PassAllResponses();
        assertTrue(scn.AwaitingLSActivatePhaseActions());
        assertEquals(lost, scn.GetLSLostPileCount());
    }

    @Test
    public void AtLastWeAreGettingResultsIsLostWhenYouDoNotOccupyTwoBattlegroundSystemsWithTradeFederationStarships() {
        var scn = GetScenario();
        //test1: still there with two
        //test2: a TIE at the second system is no [Trade Federation] starship
        var results = scn.GetDSCard("results");
        var dfs2 = scn.GetDSCard("dfs2");
        var tie = scn.GetDSCard("tie");
        var naboo = scn.GetDSCard("naboo");
        var tatooine = scn.GetDSCard("tatooine");

        scn.StartGame();
        ResultsOnTable(scn);
        scn.MoveCardsToLocation(tatooine, tie);
        scn.SkipToPhase(Phase.CONTROL);
        assertInZone(Zone.SIDE_OF_TABLE, results); //test1
        scn.MoveCardsToLocation(naboo, dfs2);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, results); //test2
    }
}
