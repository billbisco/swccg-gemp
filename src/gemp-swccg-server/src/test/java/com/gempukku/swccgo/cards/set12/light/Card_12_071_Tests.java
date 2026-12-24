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

public class Card_12_071_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("vote", "12_71");
                    put("senate", "12_75");
                    put("palpatine", "12_28");
                    put("amedda", "12_15");
                }},
                new HashMap<>() {{
                    put("toora", "12_123");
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
        var card = scn.GetLSCard("vote").getBlueprint();

        assertEquals("Vote Now!", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.CORUSCANT, card.getExpansionSet());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.CORUSCANT);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    private void Play(VirtualTableScenario scn, int destiny, PhysicalCardImpl... senators) {
        var vote = scn.GetLSCard("vote");
        var senate = scn.GetLSCard("senate");
        scn.StartGame();
        scn.MoveLocationToTable(senate);
        scn.MoveCardsToLocation(senate, senators);
        scn.MoveCardsToLSHand(vote);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.PrepareLSDestiny(destiny);
        scn.LSPlayCard(vote);
        scn.PassAllResponses();
    }

    @Test
    public void VoteNowDrawsUpToTheDifferenceInPoliticsWhenDestinyIsMoreThanTwo() {
        var scn = GetScenario();
        //test1: 4 - 2: at most 2 cards
        var vote = scn.GetLSCard("vote");
        var palpatine = scn.GetLSCard("palpatine");
        var toora = scn.GetDSCard("toora");

        Play(scn, 3, palpatine, toora);
        assertEquals("2", scn.LSGetFirstADParam("max")); //test1
        int hand = scn.GetLSHandCount();
        scn.LSDecided(2);
        scn.PassAllResponses();
        assertEquals(hand + 2, scn.GetLSHandCount());
        assertTrue(scn.GetLSUsedPile().contains(vote));
    }

    @Test
    public void VoteNowDrawsNoMoreThanFourCards() {
        var scn = GetScenario();
        //test1: 4 + 3 - 2: 5, but at most 4
        var palpatine = scn.GetLSCard("palpatine");
        var amedda = scn.GetLSCard("amedda");
        var toora = scn.GetDSCard("toora");

        Play(scn, 3, palpatine, amedda, toora);
        assertEquals("4", scn.LSGetFirstADParam("max")); //test1
    }

    @Test
    public void VoteNowDrawsNothingWhenDestinyIsTwo() {
        var scn = GetScenario();
        var palpatine = scn.GetLSCard("palpatine");
        var toora = scn.GetDSCard("toora");

        Play(scn, 2, palpatine, toora);
        assertEquals(0, scn.GetLSHandCount());
        assertTrue(scn.AwaitingDSControlPhaseActions());
    }

    @Test
    public void VoteNowDrawsNothingWithoutMorePoliticsThanOpponent() {
        var scn = GetScenario();
        var toora = scn.GetDSCard("toora");

        Play(scn, 5, toora);
        assertEquals(0, scn.GetLSHandCount());
        assertTrue(scn.AwaitingDSControlPhaseActions());
    }

    @Test
    public void VoteNowCannotBePlayedOutsideYourControlPhase() {
        var scn = GetScenario();
        var vote = scn.GetLSCard("vote");
        var senate = scn.GetLSCard("senate");
        var palpatine = scn.GetLSCard("palpatine");

        scn.StartGame();
        scn.MoveLocationToTable(senate);
        scn.MoveCardsToLocation(senate, palpatine);
        scn.MoveCardsToLSHand(vote);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPass();
        assertTrue(scn.AwaitingLSControlPhaseActions());
        assertFalse(scn.LSCardPlayAvailable(vote));
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertFalse(scn.LSCardPlayAvailable(vote));
    }
}
