package com.gempukku.swccgo.cards.set102.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

/** Luke's T-16 Skyhopper */
public class Card_102_004_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                    put("leia", "1_17"); // Leia Organa
                    put("trooper", "1_28"); // Rebel Trooper
                    put("cruiser", "9_74"); // Home One
                    put("system", "1_127"); // Tatooine
                    put("card", "102_4"); // Luke's T-16 Skyhopper
                }},
                new HashMap<>() {{
                    put("rat", "7_215"); // Womp Rat
                    put("rat2", "7_215"); // Womp Rat
                    put("storm", "1_194"); // Stormtrooper
                    put("mos", "1_295"); // Tatooine: Mos Eisley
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
    public void LukesT16SkyhopperStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Luke's T-16 Skyhopper", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.JEDI_PACK, card.getExpansionSet());
        assertEquals(CardSubtype.SHUTTLE, card.getCardSubtype());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        assertEquals(5, card.getManeuver(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.VEHICLE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.PREMIUM);
            add(Icon.VEHICLE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.ENCLOSED);
        }});
        scn.BlueprintModelTypeCheck(card, new ArrayList<>() {{
            add(ModelType.T_16);
        }});
    }
    @Test
    public void LukesT16SkyhopperHasLandspeedFourAndRoomForOnePilotAndOnePassenger() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("card"));
        scn.MoveCardsToLSHand(scn.GetLSCard("luke"), scn.GetLSCard("leia"), scn.GetLSCard("trooper"));
        scn.EnsureLSForcePile(10);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(scn.GetLSCard("leia"));
        assertTrue(scn.LSHasCardChoiceAvailable(scn.GetLSCard("card")));
        scn.LSChooseCard(scn.GetLSCard("card"));
        scn.PassAllResponses();
        assertTrue(scn.IsAboardAsPassenger(scn.GetLSCard("card"), scn.GetLSCard("leia")));
        scn.DSPass();
        scn.LSDeployCard(scn.GetLSCard("luke"));
        scn.LSChooseCard(scn.GetLSCard("card"));
        scn.PassAllResponses();
        assertTrue(scn.IsAboardAsPilot(scn.GetLSCard("card"), scn.GetLSCard("luke")));
        assertEquals(4, scn.GetLandspeed(scn.GetLSCard("card")));
        scn.DSPass();
        scn.LSDeployCard(scn.GetLSCard("trooper"));
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetLSCard("card")));
    }

    @Test
    public void LukesT16SkyhopperBullseyesOneWompRatPerTurn() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("card"), scn.GetDSCard("rat"), scn.GetDSCard("rat2"));
        scn.BoardAsPilot(scn.GetLSCard("card"), scn.GetLSCard("luke"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSUseCardAction(scn.GetLSCard("card"), "Bullseye");
        scn.LSChooseCard(scn.GetDSCard("rat"));
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetDSCard("rat"));
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetDSCard("rat2"));
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("card"), "Bullseye"));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSPass();
        assertTrue(scn.LSCardActionAvailable(scn.GetLSCard("card"), "Bullseye"));
    }

    @Test
    public void LukesT16SkyhopperMayNotBullseyeWithoutPilotOrAtAnotherSite() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("mos"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("card"), scn.GetDSCard("rat"));
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("card"), "Bullseye"));
        scn.BoardAsPilot(scn.GetLSCard("card"), scn.GetLSCard("luke"));
        scn.MoveCardsToLocation(scn.GetDSCard("mos"), scn.GetDSCard("rat"));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("card"), "Bullseye"));
    }

    @Test
    public void LukesT16SkyhopperMovesAsReactToBattleAtAdjacentSite() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("mos"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("card"));
        scn.BoardAsPilot(scn.GetLSCard("card"), scn.GetLSCard("luke"));
        scn.MoveCardsToLocation(scn.GetDSCard("mos"), scn.GetLSCard("trooper"), scn.GetDSCard("storm"));
        scn.EnsureLSForcePile(5);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSUseCardAction(scn.GetDSCard("mos"), "Initiate battle");
        scn.PassForceUseResponses();
        assertTrue(scn.LSCardActionAvailable(scn.GetLSCard("card"), "react"));
        scn.LSUseCardAction(scn.GetLSCard("card"), "react");
        scn.LSChooseCard(scn.GetDSCard("mos"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSCard("mos"), scn.GetLSCard("card"));
    }

    @Test
    public void LukesT16SkyhopperShuttlesCharacterForFree() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("system"));
        scn.MoveCardsToLocation(scn.GetLSCard("system"), scn.GetLSCard("cruiser"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("card"));
        scn.BoardAsPilot(scn.GetLSCard("card"), scn.GetLSCard("luke"));
        scn.BoardAsPassenger(scn.GetLSCard("card"), scn.GetLSCard("leia"));
        scn.MoveLocationToTable(scn.GetDSCard("mos"));
        scn.SkipToLSTurn(Phase.MOVE);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(scn.GetLSCard("card"), "Shuttle characters from here");
        scn.LSChooseCard(scn.GetLSCard("cruiser"));
        scn.PassAllResponses();
        assertTrue(scn.IsAboard(scn.GetLSCard("cruiser"), scn.GetLSCard("leia")));
        assertEquals(force, scn.GetLSForcePileCount());
        //landspeed or shuttling, not both
        scn.DSPass();
        assertFalse(scn.LSMoveAvailable(scn.GetLSCard("card")));
    }
}
