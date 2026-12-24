package com.gempukku.swccgo.cards.set1114.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Persona;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1114_026_Tests {
    private static final String DEPLOY = "Deploy a Dreadnaught here from under your Starting Effect";
    private static final String PEEK = "Peek at opponent's hand";

    private VirtualTableScenario scenario() {
        return new VirtualTableScenario(new HashMap<>(Map.of(
                "alien", "1_4", "luke", "1_19", "pulsar", "10_20", "privateCard", "1_109")),
                new HashMap<>(Map.ofEntries(
                        Map.entry("thrawn", "1114_26"), Map.entry("devastator", "1_301"),
                        Map.entry("deployDread", "106_13"), Map.entry("retrieveDread", "106_13"),
                        Map.entry("otherDread", "106_13"), Map.entry("hunter", "4_170"),
                        Map.entry("punishing", "4_171"), Map.entry("ig", "4_169"),
                        Map.entry("capital", "1_302"), Map.entry("system", "1_289"), Map.entry("parsecSix", "2_146"), Map.entry("startingEffect", "1115_52"),
                        Map.entry("otherSystem", "1_288"), Map.entry("related", "1_293"),
                        Map.entry("garindan", "1_177"), Map.entry("junk", "1_249"), Map.entry("tie", "1_303"))),
                15, 15, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.DeclineLSStartingInterrupt, StartingSetup.DeclineDSStartingInterrupt,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void GrandAdmiralThrawnHasPrintedStatsIconsKeywordsAndPersona() {
        var scn = scenario();
        var card = scn.GetDSCard("thrawn").getBlueprint();
        assertEquals("Grand Admiral Thrawn", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_14, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(4, card.getAbility(), scn.epsilon);
        assertEquals(7, card.getForfeit(), scn.epsilon);
        assertTrue(card.getPersonas().contains(Persona.THRAWN));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>(List.of(CardType.IMPERIAL)));
        scn.BlueprintIconCheck(card, new ArrayList<>(List.of(Icon.IMPERIAL, Icon.PILOT, Icon.WARRIOR,
                Icon.REFLECTIONS_II)));
        scn.BlueprintKeywordCheck(card, new ArrayList<>(List.of(Keyword.LEADER)));
    }

    @Test
    public void GrandAdmiralThrawnAddsThreeOnlyAsPilot() {
        verifyPilot("Pilot", 3);
        verifyPilot("Passenger", 0);
    }

    private void verifyPilot(String role, int expectedGain) {
        var scn = scenario();
        var ship = scn.GetDSCard("devastator");
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("system"));
        scn.MoveCardsToLocation(scn.GetDSCard("system"), ship);
        scn.MoveCardsToDSHand(scn.GetDSCard("thrawn"));
        scn.SkipToDSTurn(Phase.ACTIVATE);
        scn.EnsureDSForcePile(6);
        scn.SkipToPhase(Phase.DEPLOY);
        int power = scn.GetPower(ship);
        deployThrawnAboard(scn, ship, role);
        assertTrue(scn.IsAttachedTo(ship, scn.GetDSCard("thrawn")));
        assertEquals(power + expectedGain, scn.GetPower(ship));
    }

    @Test
    public void GrandAdmiralThrawnLosesYourIndependentStarshipsWhenHeDeploys() {
        var scn = scenario();
        var system = scn.GetDSCard("system");
        var ship = scn.GetDSCard("devastator");
        var hunter = scn.GetDSCard("hunter");
        var punishing = scn.GetDSCard("punishing");
        var ig = scn.GetDSCard("ig");
        var pulsar = scn.GetLSCard("pulsar");
        scn.StartGame();
        scn.MoveLocationToTable(system);
        scn.MoveCardsToLocation(system, ship, hunter, punishing, pulsar);
        scn.MoveCardsToDSHand(scn.GetDSCard("thrawn"), ig);
        scn.SkipToDSTurn(Phase.ACTIVATE);
        scn.EnsureDSForcePile(10);
        scn.SkipToPhase(Phase.DEPLOY);
        assertAtLocation(system, hunter, punishing, pulsar);
        deployThrawnAboard(scn, ship, "Pilot");
        for (int i = 0; i < 4 && scn.DSDecisionAvailable("Choose card to be lost"); i++) {
            scn.DSChooseCard(scn.DSHasCardChoiceAvailable(hunter) ? hunter : punishing);
            passOptional(scn);
        }
        assertInZone(Zone.LOST_PILE, hunter, punishing);
        assertAtLocation(system, pulsar, ship);
        assertInHand(ig);
    }

    @Test
    public void GrandAdmiralThrawnMakesYourIndependentStarshipDeployedLaterLostButNotOthers() {
        // Mist Hunter (no permanent pilot) cannot deploy unpiloted here, so it arrives by cheat while Thrawn is on
        // table; the next table change (a TIE Advanced x1 deploying) makes it lost while the TIE stays.
        var scn = scenario();
        var system = scn.GetDSCard("system");
        var ship = scn.GetDSCard("devastator");
        var hunter = scn.GetDSCard("hunter");
        var tie = scn.GetDSCard("tie");
        scn.StartGame();
        scn.MoveLocationToTable(system);
        scn.MoveCardsToLocation(system, ship);
        attachPilot(scn, scn.GetDSCard("thrawn"), ship);
        scn.MoveCardsToDSHand(tie);
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.EnsureDSForcePile(12);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.MoveCardsToLocation(system, hunter);

        scn.DSDeployCard(tie);
        scn.DSChooseCard(system);
        passOptional(scn);
        for (int i = 0; i < 4 && scn.DSDecisionAvailable("Choose card to be lost"); i++) {
            scn.DSChooseCard(hunter);
            passOptional(scn);
        }
        assertInZone(Zone.LOST_PILE, hunter);
        assertAtLocation(system, tie, ship);
    }

    /** Thrawn pilots Devastator at the given system; the cards are stacked under Knowledge And Defense (V). */
    private VirtualTableScenario atSystem(String systemName, boolean withStartingEffect, String... stacked) {
        var scn = scenario();
        scn.StartGame();
        for (String name : List.of("system", "parsecSix", "otherSystem")) {
            scn.MoveLocationToTable(scn.GetDSCard(name));
        }
        var ship = scn.GetDSCard("devastator");
        scn.MoveCardsToLocation(scn.GetDSCard(systemName), ship);
        attachPilot(scn, scn.GetDSCard("thrawn"), ship);
        if (withStartingEffect) {
            scn.MoveCardsToDSSideOfTable(scn.GetDSCard("startingEffect"));
            for (String name : stacked) {
                scn.StackCardsFaceDownOn(scn.GetDSCard("startingEffect"), scn.GetDSCard(name));
            }
        }
        return scn;
    }

    @Test
    public void GrandAdmiralThrawnDeploysDreadnaughtHereFromUnderStartingEffectForItsCost() {
        var scn = atSystem("system", true, "deployDread", "otherDread", "capital");
        var thrawn = scn.GetDSCard("thrawn");
        var dread = scn.GetDSCard("deployDread");
        var system = scn.GetDSCard("system");
        //test1: at a parsec 7 system, a Dreadnaught (not another starship) may be chosen
        //test2: it deploys here and its 5 Force is paid
        //test3: once per turn, although a second Dreadnaught is there
        //test4: again next turn
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.EnsureDSForcePile(8);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        assertEquals(7, system.getBlueprint().getParsec());
        assertTrue(scn.DSCardActionAvailable(thrawn, DEPLOY));
        scn.DSUseCardAction(thrawn, DEPLOY);
        assertFalse(scn.DSHasCardChoiceAvailable(scn.GetDSCard("capital"))); //test1
        scn.DSChooseCard(dread);
        if (scn.DSHasCardChoiceAvailable(system)) {
            scn.DSChooseCard(system);
        }
        passOptional(scn);
        assertAtLocation(system, dread); //test2
        assertEquals(force - 5, scn.GetDSForcePileCount()); //test2
        if (scn.AwaitingLSDeployPhaseActions()) {
            scn.LSPass();
        }
        assertTrue(scn.AwaitingDSDeployPhaseActions());
        assertFalse(scn.DSCardActionAvailable(thrawn, DEPLOY)); //test3
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.EnsureDSForcePile(8);
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(scn.DSCardActionAvailable(thrawn, DEPLOY)); //test4
    }

    @Test
    public void GrandAdmiralThrawnNeedsParsecAboveSixAndDreadnaughtUnderStartingEffect() {
        //test1: a parsec 6 system is not > 6
        //test2: no Dreadnaught under the Starting Effect; those in Reserve Deck and Lost Pile do not count
        //test3: no Starting Effect
        for (var scn : List.of(atSystem("parsecSix", true, "deployDread"), atSystem("system", true, "capital"), atSystem("system", false))) {
            scn.MoveCardsToTopOfDSLostPile(scn.GetDSCard("retrieveDread"));
            scn.SkipToDSTurn(Phase.CONTROL);
            scn.EnsureDSForcePile(8);
            scn.SkipToPhase(Phase.DEPLOY);
            assertTrue(scn.AwaitingDSDeployPhaseActions());
            assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("thrawn"), DEPLOY));
        }
    }

    @Test
    public void GrandAdmiralThrawnPeeksPrivatelyOncePerTurnAtSameOrRelatedLocation() {
        verifyPeek(false);
        verifyPeek(true);
    }

    private void verifyPeek(boolean related) {
        var scn = scenario();
        var thrawn = scn.GetDSCard("thrawn");
        var system = scn.GetDSCard("system");
        var site = scn.GetDSCard("related");
        var hidden = scn.GetLSCard("privateCard");
        scn.StartGame();
        scn.MoveLocationToTable(system);
        scn.MoveLocationToTable(site);
        if (related) {
            var ship = scn.GetDSCard("devastator");
            scn.MoveCardsToLocation(system, ship);
            attachPilot(scn, thrawn, ship);
        } else {
            scn.MoveCardsToLocation(site, thrawn);
        }
        scn.MoveCardsToLocation(site, scn.GetLSCard("alien"));
        scn.MoveCardsToLSHand(hidden);
        scn.SkipToDSTurn(Phase.CONTROL);
        assertTrue(scn.DSCardActionAvailable(thrawn, PEEK));
        scn.DSUseCardAction(thrawn, PEEK);
        passOptional(scn);
        assertTrue(scn.DSDecisionAvailable("Opponent's hand"));
        assertFalse(scn.LSDecisionAvailable("Opponent's hand"));
        scn.DSDecided("");
        passOptional(scn);
        assertInHand(hidden);

        if (scn.AwaitingLSControlPhaseActions()) {
            scn.LSPass();
        }
        assertTrue(scn.AwaitingDSControlPhaseActions());
        assertFalse(scn.DSCardActionAvailable(thrawn, PEEK));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPass();
        assertTrue(scn.DSCardActionAvailable(thrawn, PEEK));
    }

    @Test
    public void GrandAdmiralThrawnDoesNotPeekForHisOwnAlienOrRemoteOpponentAlien() {
        var scn = scenario();
        var thrawn = scn.GetDSCard("thrawn");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), thrawn, scn.GetDSCard("garindan"), scn.GetLSCard("luke"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("alien"));
        scn.MoveCardsToLSHand(scn.GetLSCard("privateCard"));
        scn.SkipToDSTurn(Phase.CONTROL);
        assertFalse(scn.DSCardActionAvailable(thrawn, PEEK));
    }

    private static void deployThrawnAboard(VirtualTableScenario scn, PhysicalCardImpl ship, String role) {
        scn.DSDeployCard(scn.GetDSCard("thrawn"));
        scn.DSChooseCard(ship);
        scn.DSChoose(role);
        passOptional(scn);
    }

    private static void attachPilot(VirtualTableScenario scn, PhysicalCardImpl pilot, PhysicalCardImpl ship) {
        scn.RemoveCardZone(pilot);
        scn.gameState().attachCardInPilotCapacitySlot(pilot, ship);
    }

    /** Passes every pending optional-response window (PassAllResponses stops after 20), then any remaining responses. */
    private static void passOptional(VirtualTableScenario scn) {
        for (int i = 0; i < 100; i++) {
            var decision = scn.GetCurrentDecision();
            if (decision == null || !decision.getText().toLowerCase().contains("optional response")) break;
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
    }
}
