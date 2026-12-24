package com.gempukku.swccgo.cards.set12.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_12_064_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("leadership", "12_64");
                    put("senate", "12_75");
                    put("palpatine", "12_28");
                    put("amedda", "12_15");
                    put("panaka", "12_2");
                    put("yarua", "12_34");
                    put("bendon", "12_32");
                }},
                new HashMap<>() {{
                    put("dod", "12_110");
                    put("toora", "12_123");
                    put("moe", "12_97");
                    put("dofine", "12_103");
                    put("vader", "1_168");
                    put("sense", "1_267");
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
    public void NewLeadershipIsNeededStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("leadership").getBlueprint();

        assertEquals("New Leadership Is Needed", card.getTitle());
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

    @Test
    public void NewLeadershipIsNeededActivatesOneForceWhileYouHaveSenateMajority() {
        var scn = GetScenario();
        var leadership = scn.GetLSCard("leadership");
        var senate = scn.GetLSCard("senate");
        var palpatine = scn.GetLSCard("palpatine");
        var toora = scn.GetDSCard("toora");

        scn.StartGame();
        scn.MoveLocationToTable(senate);
        scn.MoveCardsToLocation(senate, palpatine, toora);
        scn.MoveCardsToLSHand(leadership);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSPlayCard(leadership);
        scn.PassAllResponses();
        assertEquals(force + 1, scn.GetLSForcePileCount());
        assertInZone(Zone.TOP_OF_USED_PILE, leadership);
    }

    @Test
    public void NewLeadershipIsNeededPlacesYourCharacterWithPoliticsAndOpponentsCharacterPresentInUsedPiles() {
        var scn = GetScenario();
        //test1: yours: with politics, at the Senate
        //test2: any character of the opponent's present there
        //test3: both in Used Pile
        var leadership = scn.GetLSCard("leadership");
        var senate = scn.GetLSCard("senate");
        var amedda = scn.GetLSCard("amedda");
        var panaka = scn.GetLSCard("panaka");
        var yarua = scn.GetLSCard("yarua");
        var bendon = scn.GetLSCard("bendon");
        var dod = scn.GetDSCard("dod");
        var toora = scn.GetDSCard("toora");
        var moe = scn.GetDSCard("moe");
        var dofine = scn.GetDSCard("dofine");

        scn.StartGame();
        scn.MoveLocationToTable(senate);
        scn.MoveCardsToLocation(senate, yarua, panaka, bendon, dod, dofine, moe);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), amedda, toora);
        scn.MoveCardsToLSHand(leadership);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPass();
        scn.LSPlayCard(leadership);
        assertTrue(scn.LSHasCardChoicesAvailable(yarua, bendon)); //test1
        assertTrue(scn.LSHasCardChoicesNotAvailable(panaka, amedda));
        scn.LSChooseCard(yarua);
        assertTrue(scn.LSHasCardChoicesAvailable(dod, dofine)); //test2
        assertTrue(scn.LSHasCardChoiceNotAvailable(toora));
        scn.LSChooseCard(dod);
        scn.PassAllResponses();
        assertTrue(scn.GetLSUsedPile().contains(yarua)); //test3
        assertInZone(Zone.TOP_OF_USED_PILE, dod);
    }

    @Test
    public void NewLeadershipIsNeededCannotBePlayedWithoutSenateMajority() {
        var scn = GetScenario();
        //test1: equal politics: nobody has the majority
        var leadership = scn.GetLSCard("leadership");
        var senate = scn.GetLSCard("senate");
        var palpatine = scn.GetLSCard("palpatine");
        var dod = scn.GetDSCard("dod");

        scn.StartGame();
        scn.MoveLocationToTable(senate);
        scn.MoveCardsToLocation(senate, palpatine, dod);
        scn.MoveCardsToLSHand(leadership);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertTrue(scn.AwaitingLSControlPhaseActions());
        assertFalse(scn.LSCardPlayAvailable(leadership)); //test1
    }

    @Test
    public void NewLeadershipIsNeededIsImmuneToSense() {
        var scn = GetScenario();
        var leadership = scn.GetLSCard("leadership");
        var senate = scn.GetLSCard("senate");
        var palpatine = scn.GetLSCard("palpatine");
        var toora = scn.GetDSCard("toora");
        var vader = scn.GetDSCard("vader");
        var sense = scn.GetDSCard("sense");

        scn.StartGame();
        scn.MoveLocationToTable(senate);
        scn.MoveCardsToLocation(senate, palpatine, toora);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), vader);
        scn.MoveCardsToLSHand(leadership);
        scn.MoveCardsToDSHand(sense);
        scn.DSActivateForceCheat(3);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSPlayCard(leadership);
        assertTrue(scn.DSDecisionAvailable("optional response"));
        assertFalse(scn.DSCardPlayAvailable(sense));
    }
}
