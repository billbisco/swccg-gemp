package com.gempukku.swccgo.cards.set14.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_14_033_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("pilot", "14_33");
                    put("bravo", "14_58");
                    put("defense", "12_90");
                    put("radiant", "12_92");
                    put("xwing", "1_146");
                    put("naboo", "12_78");
                    put("tatooine", "1_127");
                }},
                new HashMap<>() {{
                    put("tie", "1_304");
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
    public void ItsOnAutomaticPilotStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("pilot").getBlueprint();

        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.THEED_PALACE, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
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

    /** The Effect on table with an N-1 at Naboo and another at Tatooine. */
    private void PilotOnTable(VirtualTableScenario scn) {
        var pilot = scn.GetLSCard("pilot");
        var bravo = scn.GetLSCard("bravo");
        var defense = scn.GetLSCard("defense");
        var naboo = scn.GetLSCard("naboo");
        var tatooine = scn.GetLSCard("tatooine");
        scn.MoveLocationToTable(naboo);
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(naboo, bravo);
        scn.MoveCardsToLocation(tatooine, defense);
        scn.MoveCardsToLSSideOfTable(pilot);
    }

    @Test
    public void ItsOnAutomaticPilotMakesYourN1StarfightersForfeitPlusTwo() {
        var scn = GetScenario();
        //test1: not the Radiant VII or an X-wing
        var bravo = scn.GetLSCard("bravo");
        var defense = scn.GetLSCard("defense");
        var radiant = scn.GetLSCard("radiant");
        var xwing = scn.GetLSCard("xwing");
        var naboo = scn.GetLSCard("naboo");

        scn.StartGame();
        PilotOnTable(scn);
        scn.MoveCardsToLocation(naboo, xwing, radiant);
        assertEquals(3 + 2, scn.GetForfeit(bravo));
        assertEquals(3 + 2, scn.GetForfeit(defense));
        assertEquals(7, scn.GetForfeit(radiant)); //test1
        assertEquals(4, scn.GetForfeit(xwing));
    }

    private void DSLosesOneForce(VirtualTableScenario scn) {
        int lost = scn.GetDSLostPileCount();
        scn.DSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(lost + 1, scn.GetDSLostPileCount());
    }

    @Test
    public void ItsOnAutomaticPilotOpponentLosesOneForceOnceDuringEachDrawPhase() {
        var scn = GetScenario();
        //test1: in the opponent's draw phase
        //test2: in your draw phase, once
        var pilot = scn.GetLSCard("pilot");

        scn.StartGame();
        PilotOnTable(scn);
        scn.SkipToPhase(Phase.DRAW);
        scn.DSPass();
        scn.LSUseCardAction(pilot);
        scn.PassAllResponses();
        DSLosesOneForce(scn); //test1
        scn.SkipToLSTurn(Phase.DRAW);
        scn.LSUseCardAction(pilot);
        scn.PassAllResponses();
        DSLosesOneForce(scn); //test2
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(pilot));
    }

    @Test
    public void ItsOnAutomaticPilotOpponentLosesForceAtEndOfDrawPhaseIfNotAskedBefore() {
        var scn = GetScenario();

        scn.StartGame();
        PilotOnTable(scn);
        scn.SkipToPhase(Phase.DRAW);
        scn.PassDrawActions();
        scn.PassAllResponses();
        DSLosesOneForce(scn);
    }

    @Test
    public void ItsOnAutomaticPilotOpponentLosesNothingWhileTheyOccupyABattlegroundSystem() {
        var scn = GetScenario();
        var pilot = scn.GetLSCard("pilot");
        var naboo = scn.GetLSCard("naboo");
        var tie = scn.GetDSCard("tie");

        scn.StartGame();
        PilotOnTable(scn);
        scn.MoveCardsToLocation(naboo, tie);
        scn.SkipToPhase(Phase.DRAW);
        scn.DSPass();
        scn.LSExpectDecision("Choose Draw action");
        assertFalse(scn.LSCardActionAvailable(pilot));
        int lost = scn.GetDSLostPileCount();
        scn.LSPass();
        scn.PassAllResponses();
        assertTrue(scn.AwaitingLSActivatePhaseActions());
        assertEquals(lost, scn.GetDSLostPileCount());
    }

    @Test
    public void ItsOnAutomaticPilotIsLostWhenYouDoNotOccupyTwoBattlegroundSystemsWithRepublicStarships() {
        var scn = GetScenario();
        //test1: still there with two
        //test2: an X-wing at the second system is no [Republic] starship
        var pilot = scn.GetLSCard("pilot");
        var defense = scn.GetLSCard("defense");
        var xwing = scn.GetLSCard("xwing");
        var naboo = scn.GetLSCard("naboo");
        var tatooine = scn.GetLSCard("tatooine");

        scn.StartGame();
        PilotOnTable(scn);
        scn.MoveCardsToLocation(tatooine, xwing);
        scn.SkipToPhase(Phase.CONTROL);
        assertInZone(Zone.SIDE_OF_TABLE, pilot); //test1
        scn.MoveCardsToLocation(naboo, defense);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, pilot); //test2
    }
}
