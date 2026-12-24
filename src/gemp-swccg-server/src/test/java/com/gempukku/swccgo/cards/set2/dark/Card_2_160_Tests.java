package com.gempukku.swccgo.cards.set2.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

/** Leia Seeker */
public class Card_2_160_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("trooper", "1_28"); // Rebel Trooper
                    put("blaster", "1_152"); // Blaster
                    put("luke", "1_19"); // Luke Skywalker
                    put("kabe", "1_14"); // Kabe
                    put("cantina", "1_128"); // Cantina
                }},
                new HashMap<>() {{
                    put("leiaSeeker", "2_160");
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
    public void LeiaSeekerStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("leiaSeeker").getBlueprint();
        
        assertEquals("Leia Seeker", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.A_NEW_HOPE, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.WEAPON);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.A_NEW_HOPE);
            add(Icon.WEAPON);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SEEKER);
        }});
    }

    @Test
    public void LeiaSeekerDeploysForOneForceToAnUnoccupiedSiteOnly() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var cantina = scn.GetLSCard("cantina");
        var leiaSeeker = scn.GetDSCard("leiaSeeker");
        var lstart = scn.GetLSStartingLocation();
        var dstart = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveLocationToTable(cantina);
        scn.MoveCardsToLocation(lstart, luke);
        scn.MoveCardsToDSHand(leiaSeeker);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(leiaSeeker);
        assertTrue(scn.DSHasCardChoicesAvailable(dstart, cantina));
        assertTrue(scn.DSHasCardChoiceNotAvailable(lstart));
        scn.DSChooseCard(cantina);
        scn.PassAllResponses();
        assertEquals(force - 1, scn.GetDSForcePileCount());
    }

    /** The character moves from the Cantina to the Marketplace, where the Seeker is. */
    private void MovesToSeeker(VirtualTableScenario scn, PhysicalCardImpl character) {
        var cantina = scn.GetLSCard("cantina");
        var leiaSeeker = scn.GetDSCard("leiaSeeker");
        var dstart = scn.GetDSStartingLocation();
        scn.MoveLocationToTable(cantina);
        scn.MoveCardsToLocation(cantina, character);
        scn.MoveCardsToLocation(dstart, leiaSeeker);
        scn.SkipToLSTurn(Phase.MOVE);
        scn.LSMoveCard(character, dstart);
        scn.PassAllResponses();
    }

    @Test
    public void LeiaSeekerMakesAWarriorOfAbilityLessThanThreeLostWithTheSeeker() {
        var scn = GetScenario();
        var trooper = scn.GetLSCard("trooper");
        var leiaSeeker = scn.GetDSCard("leiaSeeker");
        scn.StartGame();
        MovesToSeeker(scn, trooper);
        System.out.println("DBG " + scn.DescribeDecision(scn.DS) + " || " + scn.DescribeDecision(scn.LS));
        scn.PassResponses();
        assertInZone(Zone.LOST_PILE, trooper, leiaSeeker);
    }

    @Test
    public void LeiaSeekerDoesNothingToAWarriorOfHigherAbilityOrANonWarrior() {
        var scn = GetScenario();
        //test1: Luke, ability 4
        var luke = scn.GetLSCard("luke");
        var leiaSeeker = scn.GetDSCard("leiaSeeker");
        var dstart = scn.GetDSStartingLocation();
        scn.StartGame();
        MovesToSeeker(scn, luke);
        assertAtLocation(dstart, luke, leiaSeeker); //test1
    }

    @Test
    public void LeiaSeekerDoesNothingToACharacterWhoIsNotAWarrior() {
        var scn = GetScenario();
        var kabe = scn.GetLSCard("kabe");
        var leiaSeeker = scn.GetDSCard("leiaSeeker");
        var dstart = scn.GetDSStartingLocation();
        scn.StartGame();
        MovesToSeeker(scn, kabe);
        assertAtLocation(dstart, kabe, leiaSeeker);
    }
}
