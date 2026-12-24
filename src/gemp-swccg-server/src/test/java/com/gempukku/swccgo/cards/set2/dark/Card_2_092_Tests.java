package com.gempukku.swccgo.cards.set2.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_2_092_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("plaza", "5_84");
                }},
                new HashMap<>() {{
                    put("leader", "2_92");
                    put("leader2", "2_92");
                    put("guard", "1_181");
                    put("vader", "1_168");
                }},
                10, 10,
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
    public void ImperialSquadLeaderStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("leader").getBlueprint();

        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.A_NEW_HOPE, card.getExpansionSet());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.A_NEW_HOPE);
            add(Icon.WARRIOR);
            add(Icon.IMPERIAL);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SANDTROOPER);
            add(Keyword.CAPTAIN);
            add(Keyword.LEADER);
        }});
    }

    @Test
    public void ImperialSquadLeaderAddsOneToForfeitOfYourOtherTroopersAtSameSite() {
        var scn = GetScenario();
        //test1: your trooper and Imperial Trooper Guard at the same site
        //test2: not the Squad Leader himself, a non-trooper, or opponent's trooper
        //test3: not a trooper at another site
        //test4: a second Squad Leader adds 1 to the first, but not again to the same trooper (not cumulative)
        var leader = scn.GetDSCard("leader");
        var leader2 = scn.GetDSCard("leader2");
        var guard = scn.GetDSCard("guard");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        var trooper = scn.GetDSFiller(1);
        var farTrooper = scn.GetDSFiller(2);
        var rebelTrooper = scn.GetLSFiller(1);
        int rebelForfeit = scn.GetForfeit(rebelTrooper);
        scn.MoveCardsToLocation(site, leader, trooper, guard, vader, rebelTrooper);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), farTrooper);
        scn.SkipToDSTurn(Phase.CONTROL);
        assertEquals(3, scn.GetForfeit(trooper)); //test1
        assertEquals(2, scn.GetForfeit(guard));
        assertEquals(3, scn.GetForfeit(leader)); //test2
        assertEquals(8, scn.GetForfeit(vader));
        assertEquals(rebelForfeit, scn.GetForfeit(rebelTrooper));
        assertEquals(2, scn.GetForfeit(farTrooper)); //test3

        scn.MoveCardsToLocation(site, leader2);
        assertEquals(3, scn.GetForfeit(trooper)); //test4
        assertEquals(4, scn.GetForfeit(leader));
    }

    @Test
    public void ImperialSquadLeaderMovesWithSquadOfExactlyThreeTroopersForOneForce() {
        var scn = GetScenario();
        //test1: no more than three of the four troopers present may be chosen
        //test2: all four move and it costs 1 Force in total
        var plaza = scn.GetLSCard("plaza");
        var leader = scn.GetDSCard("leader");

        scn.StartGame();
        var walkway = scn.GetLSStartingLocation();
        var t1 = scn.GetDSFiller(1);
        var t2 = scn.GetDSFiller(2);
        var t3 = scn.GetDSFiller(3);
        var t4 = scn.GetDSFiller(4);
        scn.MoveLocationToTable(plaza);
        scn.MoveCardsToLocation(walkway, leader, t1, t2, t3, t4);
        scn.SkipToDSTurn(Phase.MOVE);
        int force = scn.GetDSForcePileCount();
        scn.DSMoveCard(leader, plaza);
        scn.PassForceUseResponses();
        scn.LSPass();
        scn.DSUseCardAction(leader, "squad");
        assertEquals(3, scn.DSGetChoiceMax()); //test1
        scn.DSChooseCards(t1, t2, t3);
        scn.PassAllResponses();

        assertAtLocation(plaza, leader, t1, t2, t3); //test2
        assertAtLocation(walkway, t4);
        assertEquals(force - 1, scn.GetDSForcePileCount());
    }

    @Test
    public void ImperialSquadLeaderMayMoveWithoutTheSquad() {
        var scn = GetScenario();
        var plaza = scn.GetLSCard("plaza");
        var leader = scn.GetDSCard("leader");

        scn.StartGame();
        var walkway = scn.GetLSStartingLocation();
        var t1 = scn.GetDSFiller(1);
        var t2 = scn.GetDSFiller(2);
        var t3 = scn.GetDSFiller(3);
        scn.MoveLocationToTable(plaza);
        scn.MoveCardsToLocation(walkway, leader, t1, t2, t3);
        scn.SkipToDSTurn(Phase.MOVE);
        scn.DSMoveCard(leader, plaza);
        scn.PassAllResponses();

        assertAtLocation(plaza, leader);
        assertAtLocation(walkway, t1, t2, t3);
    }

    @Test
    public void ImperialSquadLeaderCannotMoveAsSquadWithOnlyTwoOtherTroopers() {
        var scn = GetScenario();
        var plaza = scn.GetLSCard("plaza");
        var leader = scn.GetDSCard("leader");

        scn.StartGame();
        var walkway = scn.GetLSStartingLocation();
        var t1 = scn.GetDSFiller(1);
        var t2 = scn.GetDSFiller(2);
        scn.MoveLocationToTable(plaza);
        scn.MoveCardsToLocation(walkway, leader, t1, t2);
        scn.SkipToDSTurn(Phase.MOVE);
        scn.DSMoveCard(leader, plaza);
        scn.PassForceUseResponses();
        scn.LSPass();
        scn.PassAllResponses();

        assertAtLocation(plaza, leader);
        assertAtLocation(walkway, t1, t2);
    }

    @Test
    public void ImperialSquadLeaderAllowsImperialTrooperGuardsAtSameSiteToMove() {
        var scn = GetScenario();
        //test1: an Imperial Trooper Guard cannot move by itself
        //test2: it may move while a Squad Leader is at the same site
        var plaza = scn.GetLSCard("plaza");
        var leader = scn.GetDSCard("leader");
        var guard = scn.GetDSCard("guard");

        scn.StartGame();
        var walkway = scn.GetLSStartingLocation();
        scn.MoveLocationToTable(plaza);
        scn.MoveCardsToLocation(walkway, guard);
        scn.MoveCardsToLocation(plaza, leader);
        scn.SkipToDSTurn(Phase.MOVE);
        assertTrue(scn.DSMoveAvailable(leader));
        assertFalse(scn.DSMoveAvailable(guard)); //test1

        scn.DSMoveCard(leader, walkway);
        scn.PassAllResponses();
        scn.LSPass();
        assertTrue(scn.DSMoveAvailable(guard)); //test2
        scn.DSMoveCard(guard, plaza);
        scn.PassAllResponses();
        assertAtLocation(plaza, guard);
    }
}
