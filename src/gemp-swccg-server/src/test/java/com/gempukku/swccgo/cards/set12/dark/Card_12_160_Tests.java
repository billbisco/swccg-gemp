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

public class Card_12_160_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("yarua", "12_34");
                    put("bendon", "12_32");
                    put("sache", "12_26");
                    put("luke", "1_19");
                    put("sense", "1_109");
                }},
                new HashMap<>() {{
                    put("conceded", "12_160");
                    put("senate", "12_167");
                    put("aks", "12_97");
                    put("vader", "1_168");
                    put("tikkes", "12_122");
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
    public void ThePointIsConcededStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("conceded").getBlueprint();

        assertEquals("The Point Is Conceded", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.CORUSCANT, card.getExpansionSet());
        assertEquals(6, card.getDestiny(), scn.epsilon);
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

    /** The senators are at the Galactic Senate; Dark Side holds the Interrupt in its control phase and Light Side holds Sense. */
    private void Setup(VirtualTableScenario scn, PhysicalCardImpl... atSenate) {
        var luke = scn.GetLSCard("luke");
        var sense = scn.GetLSCard("sense");
        var conceded = scn.GetDSCard("conceded");
        var senate = scn.GetDSCard("senate");
        var vader = scn.GetDSCard("vader");
        scn.StartGame();
        scn.MoveLocationToTable(senate);
        scn.MoveCardsToLocation(senate, atSenate);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), luke, vader);
        scn.MoveCardsToDSHand(conceded);
        scn.MoveCardsToLSHand(sense);
        scn.SkipToPhase(Phase.CONTROL);
    }

    @Test
    public void ThePointIsConcededActivatesOneForceWithSenateMajority() {
        var scn = GetScenario();
        var sense = scn.GetLSCard("sense");
        var conceded = scn.GetDSCard("conceded");
        //test1: only this function is offered
        //test2: immune to Sense
        Setup(scn, scn.GetDSCard("aks"), scn.GetLSCard("bendon"));
        assertFalse(scn.DSCardPlayAvailable(conceded, "Place character")); //test1
        int force = scn.GetDSForcePileCount();
        scn.DSPlayCard(conceded, "Activate 1 Force");
        assertFalse(scn.LSCardPlayAvailable(sense)); //test2
        scn.PassAllResponses();
        assertEquals(force + 1, scn.GetDSForcePileCount());
        assertInZone(Zone.TOP_OF_USED_PILE, conceded);
    }

    @Test
    public void ThePointIsConcededPlacesYourSenatorAndOpponentsCharacterPresentInUsedPileWhenOpponentHasSenateMajority() {
        var scn = GetScenario();
        var yarua = scn.GetLSCard("yarua");
        var bendon = scn.GetLSCard("bendon");
        var sache = scn.GetLSCard("sache");
        var luke = scn.GetLSCard("luke");
        var sense = scn.GetLSCard("sense");
        var conceded = scn.GetDSCard("conceded");
        var aks = scn.GetDSCard("aks");
        //test1: only this function is offered
        //test2: a character at the Galactic Senate, senator or not
        //test3: immune to Sense
        //test4: both are placed in their owner's Used Pile
        Setup(scn, scn.GetDSCard("aks"), scn.GetLSCard("bendon"), scn.GetLSCard("yarua"), scn.GetLSCard("sache"));
        assertFalse(scn.DSCardPlayAvailable(conceded, "Activate")); //test1
        scn.DSPlayCard(conceded, "Place character in Used Pile");
        scn.DSChooseCard(aks);
        assertTrue(scn.DSHasCardChoicesAvailable(yarua, bendon, sache)); //test2
        assertTrue(scn.DSHasCardChoiceNotAvailable(luke));
        scn.DSChooseCard(sache);
        assertFalse(scn.LSCardPlayAvailable(sense)); //test3
        scn.PassAllResponses();
        assertInZone(Zone.USED_PILE, aks); //test4
        assertInZone(Zone.TOP_OF_USED_PILE, sache);
    }

    @Test
    public void ThePointIsConcededIsNotPlayableWithoutSenateMajority() {
        var scn = GetScenario();
        var conceded = scn.GetDSCard("conceded");
        //test1: 2 politics each
        Setup(scn, scn.GetDSCard("tikkes"), scn.GetLSCard("bendon"));
        assertFalse(scn.DSCardPlayAvailable(conceded)); //test1
    }
}
