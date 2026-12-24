package com.gempukku.swccgo.cards.set12.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_12_162_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("bendon", "12_32");
                    put("yarua", "12_34");
                }},
                new HashMap<>() {{
                    put("vote", "12_162");
                    put("senate", "12_167");
                    put("aks", "12_97");
                    put("lott", "12_110");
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
    public void VoteNowStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("vote").getBlueprint();

        assertEquals("Vote Now!", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.CORUSCANT, card.getExpansionSet());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CORUSCANT);
            add(Icon.EPISODE_I);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** The senators are at the Galactic Senate; Dark Side plays the Interrupt in its control phase and draws the destiny. */
    private void Play(VirtualTableScenario scn, int destiny, PhysicalCardImpl... senators) {
        var vote = scn.GetDSCard("vote");
        var senate = scn.GetDSCard("senate");
        scn.StartGame();
        scn.MoveLocationToTable(senate);
        scn.MoveCardsToLocation(senate, senators);
        scn.MoveCardsToDSHand(vote);
        scn.SkipToPhase(Phase.CONTROL);
        scn.PrepareDSDestiny(destiny);
        scn.DSPlayCard(vote);
        scn.PassAllResponses();
    }

    @Test
    public void VoteNowDrawsCardsUpToDifferenceInPoliticsIfDestinyIsMoreThanTwo() {
        var scn = GetScenario();
        var vote = scn.GetDSCard("vote");
        //test1: X = 4 - 2, destiny 3
        //test2: cards are drawn
        Play(scn, 3, scn.GetDSCard("lott"), scn.GetLSCard("bendon"));
        int hand = scn.GetDSHandCount();
        scn.DSExpectDecision("Choose number of cards to draw");
        assertEquals(4 - 2, scn.DSGetChoiceMax()); //test1
        scn.DSDecided(2);
        scn.PassAllResponses();
        assertEquals(hand + 2, scn.GetDSHandCount()); //test2
        assertInZone(Zone.USED_PILE, vote);
    }

    @Test
    public void VoteNowDrawsNoMoreThanFourCards() {
        var scn = GetScenario();
        //test1: X = 4 + 3
        Play(scn, 3, scn.GetDSCard("lott"), scn.GetDSCard("aks"));
        scn.DSExpectDecision("Choose number of cards to draw");
        assertEquals(4, scn.DSGetChoiceMax()); //test1
    }

    @Test
    public void VoteNowDrawsNothingIfDestinyIsTwo() {
        var scn = GetScenario();
        Play(scn, 2, scn.GetDSCard("lott"));
        assertTrue(scn.AwaitingLSControlPhaseActions());
    }

    @Test
    public void VoteNowDrawsNothingWithoutMorePoliticsThanOpponent() {
        var scn = GetScenario();
        //test1: 3 against 4
        Play(scn, 5, scn.GetDSCard("aks"), scn.GetLSCard("bendon"), scn.GetLSCard("yarua"));
        assertTrue(scn.AwaitingLSControlPhaseActions()); //test1
    }

    @Test
    public void VoteNowIsNotPlayableOutsideYourControlPhase() {
        var scn = GetScenario();
        var vote = scn.GetDSCard("vote");
        var senate = scn.GetDSCard("senate");
        var lott = scn.GetDSCard("lott");

        scn.StartGame();
        scn.MoveLocationToTable(senate);
        scn.MoveCardsToLocation(senate, lott);
        scn.MoveCardsToDSHand(vote);
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(scn.AwaitingDSDeployPhaseActions());
        assertFalse(scn.DSCardPlayAvailable(vote));
    }
}
