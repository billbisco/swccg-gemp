package com.gempukku.swccgo.cards.set5.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_5_043_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("dash", "5_43");
                    put("luke", "1_19");
                    put("scout", "3_16");
                    put("chamber", "5_78");
                    put("kaadu", "14_61");
                    put("speeder", "3_69");
                    put("han", "1_11");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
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
    public void DashStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("dash").getBlueprint();

        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.CLOUD_CITY, card.getExpansionSet());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CLOUD_CITY);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void DashIncreasesLandspeedByOneForRemainderOfTurn() {
        var scn = GetScenario();
        //test1: any character or creature vehicle may be chosen, another vehicle may not
        //test2: costs 2 Force
        //test3: landspeed 2 this turn, 1 again next turn
        var dash = scn.GetLSCard("dash");
        var luke = scn.GetLSCard("luke");
        var kaadu = scn.GetLSCard("kaadu");
        var speeder = scn.GetLSCard("speeder");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), luke, kaadu, speeder, vader);
        scn.MoveCardsToLSHand(dash);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSPlayCard(dash);
        assertTrue(scn.LSHasCardChoicesAvailable(luke, kaadu, vader)); //test1
        assertFalse(scn.LSHasCardChoiceAvailable(speeder));
        scn.LSChooseCard(luke);
        scn.PassAllResponses();
        assertEquals(force - 2, scn.GetLSForcePileCount()); //test2
        assertEquals(2, scn.GetLandspeed(luke)); //test3
        assertInZone(Zone.USED_PILE, dash);
        scn.SkipToDSTurn();
        assertEquals(1, scn.GetLandspeed(luke));
    }

    @Test
    public void DashCannotIncreaseLandspeedWithoutTwoForce() {
        var scn = GetScenario();
        var dash = scn.GetLSCard("dash");
        var luke = scn.GetLSCard("luke");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), luke);
        scn.MoveCardsToLSHand(dash);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.DrainLSForcePileTo(1);
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.LSCardPlayAvailable(dash));
    }

    /** Dark Side battles Han next to the site where the other character stands. */
    private void VaderBattlesHanWithNeighbour(VirtualTableScenario scn, PhysicalCardImpl neighbour, int force) {
        var dash = scn.GetLSCard("dash");
        var han = scn.GetLSCard("han");
        var chamber = scn.GetLSCard("chamber");
        var vader = scn.GetDSCard("vader");
        scn.MoveLocationToTable(chamber);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), han, vader);
        scn.MoveCardsToLocation(chamber, neighbour);
        scn.MoveCardsToLSHand(dash);
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DrainLSForcePileTo(force);
        scn.DSUseCardAction(scn.GetLSStartingLocation(), "Initiate battle");
        scn.PassForceUseResponses();
        scn.DSPass();
    }

    @Test
    public void DashMovesYourCharacterAsReactForThreeForce() {
        var scn = GetScenario();
        var dash = scn.GetLSCard("dash");
        var luke = scn.GetLSCard("luke");

        scn.StartGame();
        VaderBattlesHanWithNeighbour(scn, luke, 3);
        scn.LSPlayCard(dash, "react");
        scn.LSChooseCard(luke);
        scn.PassAllResponses();
        assertEquals(0, scn.GetLSForcePileCount());
        assertTrue(scn.IsParticipatingInBattle(luke));
        assertInZone(Zone.USED_PILE, dash);
    }

    @Test
    public void DashCannotMoveCharacterWhoIsNoScoutWithoutThreeForce() {
        var scn = GetScenario();
        var dash = scn.GetLSCard("dash");
        var luke = scn.GetLSCard("luke");

        scn.StartGame();
        VaderBattlesHanWithNeighbour(scn, luke, 2);
        scn.LSExpectDecision("BATTLE_INITIATED");
        assertFalse(scn.LSCardPlayAvailable(dash));
    }

    @Test
    public void DashMovesYourScoutAsReactForFree() {
        var scn = GetScenario();
        var dash = scn.GetLSCard("dash");
        var scout = scn.GetLSCard("scout");

        scn.StartGame();
        VaderBattlesHanWithNeighbour(scn, scout, 0);
        scn.LSPlayCard(dash, "react");
        scn.LSChooseCard(scout);
        scn.PassAllResponses();
        assertTrue(scn.IsParticipatingInBattle(scout));
    }

    @Test
    public void DashMovesYourCharacterAsReactToForceDrain() {
        var scn = GetScenario();
        var dash = scn.GetLSCard("dash");
        var scout = scn.GetLSCard("scout");
        var chamber = scn.GetLSCard("chamber");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        scn.MoveLocationToTable(chamber);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), vader);
        scn.MoveCardsToLocation(chamber, scout);
        scn.MoveCardsToLSHand(dash);
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSForceDrainAt(scn.GetLSStartingLocation());
        scn.LSPlayCard(dash, "react");
        scn.LSChooseCard(scout);
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSStartingLocation(), scout);
        assertFalse(scn.IsActiveForceDrain());
    }

    @Test
    public void DashCannotReactWhenYouInitiatedTheBattle() {
        var scn = GetScenario();
        var dash = scn.GetLSCard("dash");
        var scout = scn.GetLSCard("scout");
        var chamber = scn.GetLSCard("chamber");
        var han = scn.GetLSCard("han");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        scn.MoveLocationToTable(chamber);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), han, vader);
        scn.MoveCardsToLocation(chamber, scout);
        scn.MoveCardsToLSHand(dash);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSUseCardAction(scn.GetLSStartingLocation(), "Initiate battle");
        scn.PassForceUseResponses();
        scn.DSPass();
        scn.LSExpectDecision("BATTLE_INITIATED");
        assertFalse(scn.LSCardPlayAvailable(dash));
    }
}
