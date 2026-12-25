package com.gempukku.swccgo.cards.set2.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

/** Incom T-16 Skyhopper */
public class Card_2_075_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("trooper", "1_28"); // Rebel Trooper
                    put("luke", "1_19"); // Luke Skywalker
                    put("leia", "1_17"); // Leia Organa
                    put("eisley", "1_133"); // Tatooine: Mos Eisley
                    put("cruiser", "9_74"); // Home One
                    put("system", "1_127"); // Tatooine
                    put("card", "2_75"); // Incom T-16 Skyhopper
                }},
                new HashMap<>() {{
                    put("storm", "1_194"); // Stormtrooper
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
    public void IncomT16SkyhopperStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Incom T-16 Skyhopper", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.A_NEW_HOPE, card.getExpansionSet());
        assertEquals(CardSubtype.SHUTTLE, card.getCardSubtype());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        assertEquals(5, card.getManeuver(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.VEHICLE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.A_NEW_HOPE);
            add(Icon.PILOT);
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
    public void IncomT16SkyhopperPermanentPilotProvidesAbilityOfOneAndLandspeedIsFour() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("card"));
        assertEquals(1, scn.GetLSAbilityAtLocation(scn.GetDSStartingLocation()));
        assertEquals(4, scn.GetLandspeed(scn.GetLSCard("card")));
    }

    @Test
    public void IncomT16SkyhopperMovesAsReact() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("eisley"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("card"));
        scn.MoveCardsToLocation(scn.GetLSCard("eisley"), scn.GetLSCard("trooper"), scn.GetDSCard("storm"));
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSUseCardAction(scn.GetLSCard("eisley"), "Initiate battle");
        scn.PassForceUseResponses();
        scn.LSUseCardAction(scn.GetLSCard("card"), "react");
        scn.LSChooseCard(scn.GetLSCard("eisley"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSCard("eisley"), scn.GetLSCard("card"));
    }

    @Test
    public void IncomT16SkyhopperShuttlesOneCharacterForFree() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("system"));
        scn.MoveCardsToLocation(scn.GetLSCard("system"), scn.GetLSCard("cruiser"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("card"));
        scn.MoveCardsToLSHand(scn.GetLSCard("luke"), scn.GetLSCard("leia"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(8);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.LSDeployCard(scn.GetLSCard("leia"));
        scn.LSChooseCard(scn.GetLSCard("card"));
        scn.PassAllResponses();
        scn.DSPass();
        scn.LSDeployCard(scn.GetLSCard("luke"));
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetLSCard("card")));
        scn.LSChooseCard(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        scn.SkipToPhase(Phase.MOVE);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(scn.GetLSCard("card"), "Shuttle characters from here");
        scn.LSChooseCard(scn.GetLSCard("cruiser"));
        scn.PassAllResponses();
        assertTrue(scn.IsAboard(scn.GetLSCard("cruiser"), scn.GetLSCard("leia")));
        assertEquals(force, scn.GetLSForcePileCount());
    }
}
