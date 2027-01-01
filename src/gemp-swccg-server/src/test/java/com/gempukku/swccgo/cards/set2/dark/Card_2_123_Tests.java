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

public class Card_2_123_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("trench", "2_62");
                    put("awing", "9_62");
                    put("red5", "2_71");
                    put("luke", "1_19");
                    put("redsquadron1", "9_83");
                    put("yavinpilot", "1_27");
                }},
                new HashMap<>() {{
                    put("check", "2_123");
                    put("deathstar", "2_143");
                    put("tie", "1_304");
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
    public void ManeuverCheckStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("check").getBlueprint();

        assertEquals("Maneuver Check", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.A_NEW_HOPE, card.getExpansionSet());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.A_NEW_HOPE);
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_SITE);
        }});
    }

    @Test
    public void ManeuverCheckDeploysOnDeathStarTrench() {
        var scn = GetScenario();
        var trench = scn.GetLSCard("trench");
        var check = scn.GetDSCard("check");
        var deathstar = scn.GetDSCard("deathstar");

        scn.StartGame();
        scn.MoveLocationToTable(deathstar);
        scn.MoveLocationToTable(trench);
        scn.MoveCardsToDSHand(check);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(check);
        assertTrue(scn.DSHasCardChoiceAvailable(trench));
        assertFalse(scn.DSHasCardChoiceAvailable(scn.GetDSStartingLocation()));
    }

    /** The starfighter leaves the trench, Light Side draws the destiny. */
    private void LeaveTrench(VirtualTableScenario scn, PhysicalCardImpl starfighter, int destiny) {
        var trench = scn.GetLSCard("trench");
        var check = scn.GetDSCard("check");
        var deathstar = scn.GetDSCard("deathstar");
        scn.StartGame();
        scn.MoveLocationToTable(deathstar);
        scn.MoveLocationToTable(trench);
        scn.AttachCardsTo(trench, check);
        scn.MoveCardsToLocation(trench, starfighter);
        scn.EnsureLSForcePile(2);
        scn.SkipToLSTurn(Phase.MOVE);
        scn.PrepareLSDestiny(destiny);
        scn.LSUseCardAction(starfighter, "Take off");
        scn.LSChooseCard(deathstar);
        scn.PassAllResponses();
    }

    @Test
    public void ManeuverCheckStarfighterIsLostWhenDestinyPlusManeuverIsLessThanFive() {
        var scn = GetScenario();
        var awing = scn.GetLSCard("awing");
        //test1: 1 + 3 (A-wing maneuver 5, -2 by the Trench Rules)
        LeaveTrench(scn, scn.GetLSCard("awing"), 1);
        assertInZone(Zone.TOP_OF_LOST_PILE, awing); //test1
    }

    @Test
    public void ManeuverCheckStarfighterIsNotLostWhenDestinyPlusManeuverIsFive() {
        var scn = GetScenario();
        var awing = scn.GetLSCard("awing");
        var deathstar = scn.GetDSCard("deathstar");
        //test1: 2 + 3
        LeaveTrench(scn, scn.GetLSCard("awing"), 2);
        assertAtLocation(deathstar, awing); //test1
    }

    @Test
    public void ManeuverCheckStarfighterIsLostWhenDestinyDrawFails() {
        var scn = GetScenario();
        var trench = scn.GetLSCard("trench");
        var red5 = scn.GetLSCard("red5");
        var luke = scn.GetLSCard("luke");
        var redsquadron1 = scn.GetLSCard("redsquadron1");
        var yavinpilot = scn.GetLSCard("yavinpilot");
        var check = scn.GetDSCard("check");
        var deathstar = scn.GetDSCard("deathstar");
        //test1: maneuver 5, but there is no card to draw
        scn.StartGame();
        scn.MoveLocationToTable(deathstar);
        scn.MoveLocationToTable(trench);
        scn.AttachCardsTo(trench, check);
        scn.MoveCardsToLocation(trench, red5, redsquadron1);
        scn.BoardAsPilot(red5, luke);
        scn.BoardAsPilot(redsquadron1, yavinpilot);
        scn.SkipToLSTurn(Phase.MOVE);
        scn.LSActivateForceCheat(scn.GetLSReserveDeckCount());
        assertEquals(5, scn.GetManeuver(red5));
        scn.LSUseCardAction(red5, "Take off");
        scn.LSChooseCard(deathstar);
        scn.PassAllResponses();
        scn.LSChooseCard(luke);
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, red5); //test1
    }

    @Test
    public void ManeuverCheckDoesNotAffectYourOwnStarfighters() {
        var scn = GetScenario();
        var trench = scn.GetLSCard("trench");
        var check = scn.GetDSCard("check");
        var deathstar = scn.GetDSCard("deathstar");
        var tie = scn.GetDSCard("tie");

        scn.StartGame();
        scn.MoveLocationToTable(deathstar);
        scn.MoveLocationToTable(trench);
        scn.AttachCardsTo(trench, check);
        scn.MoveCardsToLocation(trench, tie);
        scn.EnsureDSForcePile(2);
        scn.SkipToPhase(Phase.MOVE);
        scn.PrepareDSDestiny(1);
        scn.DSUseCardAction(tie, "Take off");
        scn.DSChooseCard(deathstar);
        scn.PassAllResponses();
        assertAtLocation(deathstar, tie);
    }
}
