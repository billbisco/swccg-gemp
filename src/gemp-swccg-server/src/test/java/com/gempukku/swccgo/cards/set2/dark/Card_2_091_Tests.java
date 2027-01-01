package com.gempukku.swccgo.cards.set2.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.*;

public class Card_2_091_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>(),
                new HashMap<>() {{
                    put("commander", "2_91");
                    put("commander2", "2_91");
                    put("motti", "1_164");
                    put("myo", "1_189");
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
    public void ImperialCommanderStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("commander").getBlueprint();

        assertEquals("Imperial Commander", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.A_NEW_HOPE, card.getExpansionSet());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(2, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.A_NEW_HOPE);
            add(Icon.IMPERIAL);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.COMMANDER);
            add(Keyword.LEADER);
        }});
    }

    @Test
    public void ImperialCommanderAddsOneToForfeitOfOtherNonLeaderImperialsAtSameSite() {
        var scn = GetScenario();
        //test1: a Stormtrooper +1, wherever leaders and aliens stay the same
        //test2: not himself, not one at another site
        var commander = scn.GetDSCard("commander");
        var motti = scn.GetDSCard("motti");
        var myo = scn.GetDSCard("myo");

        scn.StartGame();
        var dsLocation = scn.GetDSStartingLocation();
        var lsLocation = scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(dsLocation, scn.GetDSFiller(1), myo, motti, commander);
        scn.MoveCardsToLocation(lsLocation, scn.GetDSFiller(2));
        int trooper = scn.GetDSFiller(1).getBlueprint().getForfeit().intValue();
        assertEquals(trooper + 1, scn.GetForfeit(scn.GetDSFiller(1))); //test1
        assertEquals(myo.getBlueprint().getForfeit(), scn.GetForfeit(myo), scn.epsilon);
        assertEquals(motti.getBlueprint().getForfeit(), scn.GetForfeit(motti), scn.epsilon);
        assertEquals(2, scn.GetForfeit(commander)); //test2
        assertEquals(trooper, scn.GetForfeit(scn.GetDSFiller(2)));
    }

    @Test
    public void ImperialCommanderDoesNotAddToForfeitOfAnotherLeader() {
        var scn = GetScenario();
        var commander = scn.GetDSCard("commander");
        var commander2 = scn.GetDSCard("commander2");

        scn.StartGame();
        var dsLocation = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(dsLocation, commander, commander2);
        assertEquals(2, scn.GetForfeit(commander));
        assertEquals(2, scn.GetForfeit(commander2));
    }
}
