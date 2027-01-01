package com.gempukku.swccgo.cards.set9.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_9_081_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("red1", "9_81");
                    put("wedge", "9_31");
                    put("oldwedge", "2_23");
                    put("luke", "1_19");
                    put("endor", "8_68");
                    put("roche", "7_124");
                }},
                new HashMap<>() {{
                    put("roll", "1_270");
                    put("tie", "1_304");
                    put("combo", "10_35");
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
    public void RedSquadron1StatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("red1").getBlueprint();

        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.DEATH_STAR_II, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(4, card.getManeuver(), scn.epsilon);
        assertEquals(5, card.getHyperspeed(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEATH_STAR_II);
            add(Icon.NAV_COMPUTER);
            add(Icon.SCOMP_LINK);
            add(Icon.STARSHIP);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.RED_SQUADRON);
        }});
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{ add(Persona.RED_2); }});
        scn.BlueprintModelTypeCheck(card, new ArrayList<>() {{ add(ModelType.X_WING); }});
    }

    @Test
    public void RedSquadron1DeathStarIIWedgeDeploysTwoLessAboardAndFreeAtEndor() {
        var scn = GetScenario();
        //test1: Wedge (3) costs 1 to deploy aboard at another system
        //test2: he deploys free aboard at Endor
        var red1 = scn.GetLSCard("red1");
        var wedge = scn.GetLSCard("wedge");
        var endor = scn.GetLSCard("endor");
        var roche = scn.GetLSCard("roche");

        scn.StartGame();
        scn.MoveLocationToTable(endor);
        scn.MoveLocationToTable(roche);
        scn.MoveCardsToLocation(roche, red1);
        scn.MoveCardsToLSHand(wedge);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.EnsureLSForcePile(3);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(wedge);
        scn.LSChooseCard(red1);
        scn.PassAllResponses();
        assertTrue(scn.IsAboard(red1, wedge));
        assertEquals(force - 1, scn.GetLSForcePileCount()); //test1

        scn.MoveCardsToLSHand(wedge);
        scn.MoveCardsToLocation(endor, red1);
        scn.SkipToDSTurn();
        scn.SkipToLSTurn(Phase.DEPLOY);
        force = scn.GetLSForcePileCount();
        scn.LSDeployCard(wedge);
        scn.LSChooseCard(red1);
        scn.PassAllResponses();
        assertTrue(scn.IsAboard(red1, wedge));
        assertEquals(force, scn.GetLSForcePileCount()); //test2
    }

    @Test
    public void RedSquadron1AnotherWedgeGetsNoDeployDiscount() {
        var scn = GetScenario();
        var red1 = scn.GetLSCard("red1");
        var oldwedge = scn.GetLSCard("oldwedge");
        var roche = scn.GetLSCard("roche");

        scn.StartGame();
        scn.MoveLocationToTable(roche);
        scn.MoveCardsToLocation(roche, red1);
        scn.MoveCardsToLSHand(oldwedge);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.EnsureLSForcePile(3);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(oldwedge);
        scn.LSChooseCard(red1);
        scn.PassAllResponses();

        assertTrue(scn.IsAboard(red1, oldwedge));
        assertEquals(force - 2, scn.GetLSForcePileCount());
    }

    @Test
    public void RedSquadron1IsImmuneToAttritionLessThanFiveOnlyWhenWedgePiloting() {
        var scn = GetScenario();
        var red1 = scn.GetLSCard("red1");
        var oldwedge = scn.GetLSCard("oldwedge");
        var luke = scn.GetLSCard("luke");
        var roche = scn.GetLSCard("roche");

        scn.StartGame();
        scn.MoveLocationToTable(roche);
        scn.MoveCardsToLocation(roche, red1);
        scn.MoveCardsToLSHand(oldwedge, luke);
        var query = scn.game().getModifiersQuerying();
        scn.BoardAsPilot(red1, luke);
        assertEquals(0, query.getImmunityToAttritionLessThan(scn.gameState(), red1), scn.epsilon);
        scn.MoveCardsToLSHand(luke);
        scn.BoardAsPilot(red1, oldwedge);
        assertEquals(5, query.getImmunityToAttritionLessThan(scn.gameState(), red1), scn.epsilon);
    }

        /** TIE Fighter (power 1, maneuver 3, destiny 7) against Red Squadron 1 (power 3 and its pilot's 3, destiny 1). */
        private void TallonRoll(VirtualTableScenario scn, PhysicalCardImpl interrupt, PhysicalCardImpl pilot, int darkDestiny, int lightDestiny) {
            var roche = scn.GetLSCard("roche");
            var red1 = scn.GetLSCard("red1");
            scn.MoveLocationToTable(roche);
            scn.MoveCardsToLocation(roche, red1, scn.GetDSCard("tie"));
            scn.MoveCardsToLSHand(pilot);
            scn.BoardAsPilot(red1, pilot);
            assertEquals(6, scn.GetPower(red1));
            scn.MoveCardsToDSHand(interrupt);
            scn.SkipToDSTurn(Phase.CONTROL);
            scn.PrepareDSDestiny(darkDestiny);
            scn.PrepareLSDestiny(lightDestiny);
            scn.DSPlayCard(interrupt, "two starfighters");
            scn.DSChooseCard(scn.GetDSCard("tie"));
            scn.DSChooseCard(red1);
            scn.PassAllResponses();
        }

    @Test
    public void RedSquadron1AddsSixToTotalWhenTargetedByTallonRollWithWedgePiloting() {
        var scn = GetScenario();
        //test1: 1 + 6 + 6 = 13 beats the TIE's 7 + 4 = 11
        var red1 = scn.GetLSCard("red1");
        var oldwedge = scn.GetLSCard("oldwedge");
        var roche = scn.GetLSCard("roche");
        var roll = scn.GetDSCard("roll");
        var tie = scn.GetDSCard("tie");

        scn.StartGame();
        TallonRoll(scn, roll, oldwedge, 7, 1);
        assertInZone(Zone.TOP_OF_LOST_PILE, tie); //test1
        assertAtLocation(roche, red1);
    }

    @Test
    public void RedSquadron1AddsSixToTotalWhenTargetedByDarkManeuversAndTallonRoll() {
        var scn = GetScenario();
        var red1 = scn.GetLSCard("red1");
        var oldwedge = scn.GetLSCard("oldwedge");
        var roche = scn.GetLSCard("roche");
        var combo = scn.GetDSCard("combo");
        var tie = scn.GetDSCard("tie");

        scn.StartGame();
        TallonRoll(scn, combo, oldwedge, 7, 1);
        assertInZone(Zone.TOP_OF_LOST_PILE, tie);
        assertAtLocation(roche, red1);
    }

    @Test
    public void RedSquadron1AddsNothingToTallonRollTotalWithAnotherPilot() {
        var scn = GetScenario();
        //test1: 1 + 6 = 7 loses to the TIE's 7 + 4 = 11
        var red1 = scn.GetLSCard("red1");
        var luke = scn.GetLSCard("luke");
        var roll = scn.GetDSCard("roll");
        var tie = scn.GetDSCard("tie");

        scn.StartGame();
        TallonRoll(scn, roll, luke, 7, 1);
        scn.LSChooseCard(red1);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, red1); //test1
        assertEquals(Zone.AT_LOCATION, tie.getZone());
    }
}
