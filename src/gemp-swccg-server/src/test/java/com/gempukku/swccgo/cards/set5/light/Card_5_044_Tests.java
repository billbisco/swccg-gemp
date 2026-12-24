package com.gempukku.swccgo.cards.set5.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_5_044_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("reach", "5_44");
                    put("lefty", "5_54");
                    put("blaster", "1_152");
                    put("vane", "5_30");
                    put("luke", "1_19");
                    put("han", "1_11");
                    put("plaza", "5_84");
                    put("echobay", "3_59");
                    put("marker", "3_61");
                }},
                new HashMap<>() {{
                    put("darkvane", "5_127");
                    put("vader", "1_168");
                    put("disarmed", "1_214");
                    put("rifle", "1_317");
                    put("barrier", "1_249");
                    put("doors", "3_111");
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
    public void DesperateReachStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("reach").getBlueprint();

        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.CLOUD_CITY, card.getExpansionSet());
        assertEquals(5, card.getDestiny(), scn.epsilon);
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
    public void DesperateReachRelocatesYourCharacterFromWeatherVaneToCloudCitySiteAndPreventsItMoving() {
        var scn = GetScenario();
        //test1: any Cloud City site may be chosen, no other site
        //test2: the character is at the chosen site for free
        //test3: it may not move for the remainder of the turn, while another character there may
        //test4: it may move again on your next turn
        var reach = scn.GetLSCard("reach");
        var vane = scn.GetLSCard("vane");
        var luke = scn.GetLSCard("luke");
        var han = scn.GetLSCard("han");
        var plaza = scn.GetLSCard("plaza");

        scn.StartGame();
        scn.MoveLocationToTable(plaza);
        scn.MoveCardsToLSSideOfTable(vane);
        scn.StackCardsOn(vane, luke);
        scn.MoveCardsToLocation(plaza, han);
        scn.MoveCardsToLSHand(reach);
        scn.SkipToLSTurn(Phase.MOVE);
        int force = scn.GetLSForcePileCount();

        scn.LSPlayCard(reach, "Relocate character");
        scn.LSChooseCard(luke);
        assertTrue(scn.LSHasCardChoicesAvailable(plaza, scn.GetLSStartingLocation()));
        assertTrue(scn.LSHasCardChoiceNotAvailable(scn.GetDSStartingLocation())); //test1
        scn.LSChooseCard(plaza);
        scn.PassAllResponses();
        assertAtLocation(plaza, luke); //test2
        assertEquals(force, scn.GetLSForcePileCount());
        assertInZone(Zone.TOP_OF_USED_PILE, reach);

        scn.DSPass();
        assertTrue(scn.AwaitingLSMovePhaseActions());
        assertTrue(scn.LSMoveAvailable(han)); //test3
        assertFalse(scn.LSMoveAvailable(luke));

        scn.SkipToDSTurn();
        scn.SkipToLSTurn(Phase.MOVE);
        assertTrue(scn.LSMoveAvailable(luke)); //test4
    }

    @Test
    public void DesperateReachCannotRelocateOutsideYourMovePhase() {
        var scn = GetScenario();
        var reach = scn.GetLSCard("reach");
        var vane = scn.GetLSCard("vane");
        var luke = scn.GetLSCard("luke");

        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(vane);
        scn.StackCardsOn(vane, luke);
        scn.MoveCardsToLSHand(reach);
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertFalse(scn.LSCardPlayAvailable(reach, "Relocate"));

        scn.SkipToDSTurn(Phase.MOVE);
        scn.DSPass();
        assertTrue(scn.AwaitingLSMovePhaseActions());
        assertFalse(scn.LSCardPlayAvailable(reach, "Relocate"));
    }

    @Test
    public void DesperateReachCannotRelocateOpponentsCharacter() {
        var scn = GetScenario();
        var reach = scn.GetLSCard("reach");
        var vane = scn.GetLSCard("vane");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(vane);
        scn.StackCardsOn(vane, vader);
        scn.MoveCardsToLSHand(reach);
        scn.SkipToLSTurn(Phase.MOVE);

        assertTrue(scn.AwaitingLSMovePhaseActions());
        assertFalse(scn.LSCardPlayAvailable(reach, "Relocate"));
    }

    @Test
    public void DesperateReachRelocatesYourCharacterWhenOpponentsWeatherVaneIsAlsoOnTable() {
        var scn = GetScenario();
        var reach = scn.GetLSCard("reach");
        var vane = scn.GetLSCard("vane");
        var luke = scn.GetLSCard("luke");
        var darkvane = scn.GetDSCard("darkvane");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(darkvane);
        scn.StackCardsOn(darkvane, vader);
        scn.MoveCardsToLSSideOfTable(vane);
        scn.StackCardsOn(vane, luke);
        scn.MoveCardsToLSHand(reach);
        scn.SkipToLSTurn(Phase.MOVE);

        scn.LSPlayCard(reach, "Relocate character");
        scn.LSChooseCard(luke);
        scn.LSChooseCard(scn.GetLSStartingLocation());
        scn.PassAllResponses();

        assertAtLocation(scn.GetLSStartingLocation(), luke);
    }

    @Test
    public void DesperateReachRelocatesYourCharacterFromOpponentsWeatherVaneWhenYoursIsEmpty() {
        var scn = GetScenario();
        var reach = scn.GetLSCard("reach");
        var vane = scn.GetLSCard("vane");
        var luke = scn.GetLSCard("luke");
        var darkvane = scn.GetDSCard("darkvane");

        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(vane);
        scn.MoveCardsToDSSideOfTable(darkvane);
        scn.StackCardsOn(darkvane, luke);
        scn.MoveCardsToLSHand(reach);
        scn.SkipToLSTurn(Phase.MOVE);

        scn.LSPlayCard(reach, "Relocate character");
        scn.LSChooseCard(luke);
        scn.LSChooseCard(scn.GetLSStartingLocation());
        scn.PassAllResponses();

        assertAtLocation(scn.GetLSStartingLocation(), luke);
    }

    @Test
    public void DesperateReachCancelsImperialBarrierAsItIsPlayed() {
        var scn = GetScenario();
        var reach = scn.GetLSCard("reach");
        var luke = scn.GetLSCard("luke");
        var barrier = scn.GetDSCard("barrier");

        scn.StartGame();
        scn.MoveCardsToLSHand(reach, luke);
        scn.MoveCardsToDSHand(barrier);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.EnsureLSForcePile(3);
        scn.EnsureDSForcePile(1);
        scn.LSDeployCard(luke);
        scn.LSChooseCard(scn.GetLSStartingLocation());
        scn.PassForceUseResponses();
        scn.DSPlayCard(barrier);
        scn.PassForceUseResponses();
        scn.LSPlayCard(reach, "Cancel");
        scn.PassAllResponses();

        assertInZone(Zone.TOP_OF_LOST_PILE, barrier);
        assertInZone(Zone.TOP_OF_USED_PILE, reach);
        scn.SkipToPhase(Phase.MOVE);
        assertAtLocation(scn.GetLSStartingLocation(), luke);
    }

    @Test
    public void DesperateReachCancelsTheShieldDoorsMustBeClosedOnTable() {
        var scn = GetScenario();
        var reach = scn.GetLSCard("reach");
        var echobay = scn.GetLSCard("echobay");
        var marker = scn.GetLSCard("marker");
        var doors = scn.GetDSCard("doors");

        scn.StartGame();
        scn.MoveLocationToTable(echobay);
        scn.MoveLocationToTable(marker);
        scn.MoveCardsToDSHand(doors);
        scn.MoveCardsToLSHand(reach);
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.DSDeployCard(doors);
        scn.DSChooseCard(echobay);
        scn.PassAllResponses();
        scn.SkipToLSTurn(Phase.DEPLOY);

        scn.LSPlayCard(reach, "Cancel");
        scn.LSChooseCard(doors);
        scn.PassAllResponses();

        assertInZone(Zone.TOP_OF_LOST_PILE, doors);
    }

    private VirtualTableScenario LukeRelocatedToWeatherVane(boolean disarm) {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var vader = scn.GetDSCard("vader");
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("plaza"));
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("vane"));
        scn.MoveCardsToLocation(scn.GetLSCard("plaza"), luke, vader);
        scn.AttachCardsTo(luke, scn.GetLSCard("blaster"));
        scn.AttachCardsTo(vader, scn.GetDSCard("rifle"));
        scn.MoveCardsToDSHand(scn.GetDSCard("disarmed"));
        scn.MoveCardsToLSHand(scn.GetLSCard("reach"), scn.GetLSCard("lefty"));
        scn.SkipToPhase(Phase.CONTROL);
        if (disarm) {
            scn.DSDeployCard(scn.GetDSCard("disarmed"));
            scn.DSChooseCard(luke);
            scn.PassAllResponses();
        }
        assertEquals(disarm, luke.isDisarmed());
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSPlayCard(scn.GetLSCard("lefty"), "Relocate");
        if (scn.LSHasCardChoiceAvailable(luke)) scn.LSChooseCard(luke);
        scn.PassAllResponses();
        assertEquals(scn.GetLSCard("vane"), luke.getStackedOn());
        scn.SkipToPhase(Phase.MOVE);
        return scn;
    }

    @Test
    public void DesperateReachCannotRelocateDisarmedCharacter() {
        //test1: Luke was Disarmed before he went to Weather Vane
        //test2: the same journey without Disarmed
        var disarmed = LukeRelocatedToWeatherVane(true);
        assertFalse(disarmed.LSCardPlayAvailable(disarmed.GetLSCard("reach"), "Relocate")); //test1
        var armed = LukeRelocatedToWeatherVane(false);
        assertTrue(armed.LSCardPlayAvailable(armed.GetLSCard("reach"), "Relocate")); //test2
    }
}
