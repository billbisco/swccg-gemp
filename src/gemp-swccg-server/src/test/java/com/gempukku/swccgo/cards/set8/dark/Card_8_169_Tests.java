package com.gempukku.swccgo.cards.set8.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Card_8_169_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("rebel", "1_28");
                    put("luke", "1_19");
                    put("chewie", "2_3");
                }},
                new HashMap<>() {{
                    put("bike", "8_169");
                    put("scout", "8_92");
                    put("trooper", "1_194");
                    put("mosEisley", "1_295");
                }},
                20,
                20,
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
    public void SpeederBikeStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("bike").getBlueprint();

        assertEquals("Speeder Bike", card.getTitle());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(CardSubtype.COMBAT, card.getCardSubtype());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(1, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(5, card.getManeuver(), scn.epsilon);
        assertEquals(5, card.getLandspeed(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.VEHICLE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VEHICLE);
            add(Icon.ENDOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void SpeederBikePilotedVehicleAndScoutsAboardAreImmuneToAttritionLessThanFour() {
        var scn = GetScenario();
        var bike = scn.GetDSCard("bike");
        var scout = scn.GetDSCard("scout");
        var trooper = scn.GetDSCard("trooper");
        var lsSite = scn.GetLSStartingLocation();

        scn.StartGame();
        //test1: without a pilot; test2: vehicle and scout; test3: a passenger who is not a scout; test4: pilot's power
        scn.MoveCardsToLocation(lsSite, bike);
        assertEquals(0, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), bike), scn.epsilon); //test1
        scn.BoardAsPilot(bike, scout);
        scn.BoardAsPassenger(bike, trooper);
        assertEquals(4, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), bike), scn.epsilon); //test2
        assertEquals(4, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), scout), scn.epsilon); //test2
        assertEquals(0, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), trooper), scn.epsilon); //test3
        assertEquals(0, scn.GetPower(scout)); //test4
        assertEquals(1, scn.GetPower(trooper));
        assertEquals(1, bike.getBlueprint().getPilotCapacity());
        assertEquals(1, bike.getBlueprint().getPassengerCapacity());
    }

    @Test
    public void SpeederBikeLetsCharactersAboardJumpOffIfLost() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var chewie = scn.GetLSCard("chewie");
        var bike = scn.GetDSCard("bike");
        var scout = scn.GetDSCard("scout");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, bike, luke, chewie);
        scn.BoardAsPilot(bike, scout);
        scn.LSStartBattleAndSkipToWeaponsSegment(dsSite);
        scn.SkipToDamageSegment(false);
        scn.DSChooseCard(bike);
        scn.DSChooseAction("Jump off");
        scn.PassAllResponses();
        assertAtLocation(dsSite, scout);
        assertTrue(scn.GetDSLostPile().contains(bike));
    }

    @Test
    public void SpeederBikeMayMoveAsReact() {
        var scn = GetScenario();
        var rebel = scn.GetLSCard("rebel");
        var bike = scn.GetDSCard("bike");
        var scout = scn.GetDSCard("scout");
        var trooper = scn.GetDSCard("trooper");
        var mosEisley = scn.GetDSCard("mosEisley");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(mosEisley);
        scn.MoveCardsToLocation(dsSite, bike);
        scn.BoardAsPilot(bike, scout);
        scn.MoveCardsToLocation(mosEisley, trooper, rebel);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.EnsureDSForcePile(3);
        scn.LSUseCardAction(mosEisley, "Initiate battle");
        scn.PassForceUseResponses();
        for (int i = 0; i < 30 && !(scn.DSAnyDecisionsAvailable() && scn.DSCardActionAvailable(bike)); ++i)
            scn.PlayerPass(scn.GetDecidingPlayer());
        scn.DSUseCardAction(bike, "as a 'react'");
        scn.DSChooseCard(mosEisley);
        scn.PassAllResponses();
        assertAtLocation(mosEisley, bike);
        assertTrue(scn.IsAboardAsPilot(bike, scout));
        assertTrue(scn.IsParticipatingInBattle(bike));
    }
}
