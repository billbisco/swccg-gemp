package com.gempukku.swccgo.cards.set204.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Persona;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Finn */
public class Card_204_006_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "204_6"); // Finn
                    put("falcon", "1_143"); // Millennium Falcon
                    put("car", "5_88"); // Cloud Car
                    put("wedge", "2_23"); // Wedge Antilles
                    put("poe", "204_8"); // Poe Dameron
                    put("proficiency", "5_35"); // Blaster Proficiency
                    put("luke", "1_19"); // Luke Skywalker
                    put("rebel", "1_28"); // Rebel Trooper
                    put("pilot", "1_27"); // Rebel Pilot
                }},
                new HashMap<>() {{
                    put("trooper", "1_194"); // Stormtrooper
                    put("tatooine", "1_289"); // Tatooine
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
    public void FinnStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Finn", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(ExpansionSet.SET_4, card.getExpansionSet());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getPower(), scn.epsilon);
        assertEquals(3, card.getAbility(), scn.epsilon);
        assertEquals(6, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.RESISTANCE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.RESISTANCE);
            add(Icon.VIRTUAL_SET_4);
            add(Icon.WARRIOR);
            add(Icon.EPISODE_VII);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.GUNNER);
            add(Keyword.STORMTROOPER);
        }});
        assertTrue(card.hasPersona(Persona.FINN));
    }

    @Test
    public void FinnAddsThreeToPowerOfStarshipOrEnclosedVehicleAsPassenger() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");
        var falcon = scn.GetLSCard("falcon");
        var pilot = scn.GetLSCard("pilot");
        var tatooine = scn.GetDSCard("tatooine");

        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(tatooine, falcon);
        scn.BoardAsPilot(falcon, pilot);
        int power = scn.GetPower(falcon);
        scn.BoardAsPassenger(falcon, card);
        assertEquals(power + 3, scn.GetPower(falcon));
        assertEquals(4, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), card), scn.epsilon);
    }

    @Test
    public void FinnAddsThreeToPowerOfEnclosedVehicleAsPassenger() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");
        var car = scn.GetLSCard("car");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, car);
        scn.BoardAsPassenger(car, card);
        assertEquals(2 + 3, scn.GetPower(car));
    }

    @Test
    public void FinnDeploysAsReactToLocationOfYourPilot() {
        var scn = GetScenario();


        assertEquals(3, ForceUsedToReact(scn, "wedge"));
    }

    @Test
    public void FinnDeploysAsReactForFreeToLocationOfPoe() {
        var scn = GetScenario();


        assertEquals(0, ForceUsedToReact(scn, "poe"));
    }

    @Test
    public void FinnDoesNotReactWithoutYourPilot() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");
        var rebel = scn.GetLSCard("rebel");
        var trooper = scn.GetDSCard("trooper");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, rebel, trooper);
        scn.MoveCardsToLSHand(card);
        scn.EnsureLSForcePile(5);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(dsSite);
        scn.PassForceUseResponses();
        assertTrue(scn.AwaitingDSWeaponsSegmentActions()); // no response was offered
    }

    @Test
    public void FinnTakesBlasterProficiencyIntoHandOncePerGame() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");
        var proficiency = scn.GetLSCard("proficiency");
        var luke = scn.GetLSCard("luke");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, card);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfOwnReserveDeck(proficiency, luke);
        scn.LSUseCardAction(card, "into hand");
        scn.PassAllResponses();
        scn.LSChooseCard(proficiency);
        scn.PassAllResponses();
        assertInHand(proficiency);
        scn.DSPass();
        assertTrue(scn.AwaitingLSControlPhaseActions());
        assertFalse(scn.LSCardActionAvailable(card));
    }

    private int ForceUsedToReact(VirtualTableScenario scn, String pilotName) {
        var card = scn.GetLSCard("card");
        var dsSite = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, scn.GetLSCard(pilotName), scn.GetDSCard("trooper"));
        scn.MoveCardsToLSHand(card);
        scn.EnsureLSForcePile(5);
        scn.SkipToPhase(Phase.BATTLE);
        int force = scn.GetLSForcePileCount();
        scn.DSInitiateBattle(dsSite);
        scn.PassForceUseResponses();
        scn.LSUseCardAction(card);
        scn.LSChooseCard(dsSite);
        scn.PassAllResponses();
        assertAtLocation(dsSite, card);
        return force - scn.GetLSForcePileCount();
    }
}
