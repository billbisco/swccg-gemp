package com.gempukku.swccgo.cards.set204.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_204_056_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                }},
                new HashMap<>() {{
                    put("barge", "204_56");
                    put("deck", "6_167"); // Jabba's Sail Barge: Passenger Deck
                    put("skiff", "6_173"); // Skiff
                    put("ponda", "1_190");
                    put("storm", "1_194");
                    put("cannon", "6_174"); // Antipersonnel Laser Cannon (printed cost 3)
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void JabbasSailBargeStatsAreCorrect() {
        /**
         * Title: Jabba's Sail Barge
         * Side: Dark
         * Type: Vehicle
         * Subtype: TRANSPORT
         * Uniqueness: UNIQUE
         * Destiny: 3
         * Deploy: 4
         * Power: 4
         * Armor: 5
         * Forfeit: 6
         * Icons: Vehicle, Jabbas Palace, Scomp Link, Virtual Set 4
         * Keywords: Barge
         * Persona: Jabbas Sail Barge
         * Set: Virtual Set 4
         * Lore: Ubrikkian sail barge. Custom built for Jabba with an armored hull and weaponry. Top speed of 100 kph. Used by the Hutt crimelord on his many trips to Mos Eisley.
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("barge").getBlueprint();

        assertEquals("Jabba's Sail Barge", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(CardSubtype.TRANSPORT, card.getCardSubtype());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getPower(), scn.epsilon);
        assertEquals(5, card.getArmor(), scn.epsilon);
        assertEquals(6, card.getForfeit(), scn.epsilon);
        assertEquals("Ubrikkian sail barge. Custom built for Jabba with an armored hull and weaponry. Top speed of 100 kph. Used by the Hutt crimelord on his many trips to Mos Eisley.", card.getLore());
        assertTrue(card.hasPersona(Persona.JABBAS_SAIL_BARGE));
        assertEquals(ExpansionSet.SET_4, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.VEHICLE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VEHICLE);
            add(Icon.JABBAS_PALACE);
            add(Icon.SCOMP_LINK);
            add(Icon.VIRTUAL_SET_4);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.BARGE);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    @Test
    public void JabbasSailBargeMayAddOneAlienDriverAndEightPassengers() {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("barge"));
        var barge = scn.GetDSCard("barge").getBlueprint();
        assertEquals(1, barge.getPilotCapacity());
        assertEquals(8, barge.getPassengerCapacity());
        assertTrue(barge.getValidPilotFilter(VirtualTableScenario.DS, scn.game(), scn.GetDSCard("barge"), true).accepts(scn.game(), scn.GetDSCard("ponda")));
        assertFalse(barge.getValidPilotFilter(VirtualTableScenario.DS, scn.game(), scn.GetDSCard("barge"), true).accepts(scn.game(), scn.GetDSCard("storm")));
        assertTrue(barge.getValidPassengerFilter(VirtualTableScenario.DS, scn.game(), scn.GetDSCard("barge"), true).accepts(scn.game(), scn.GetDSCard("storm")));
    }

    @Test
    public void JabbasSailBargeLetsYourVehicleWeaponsDeployFreeAboard() {
        //test1: free aboard; test2: not aboard another vehicle
        for (String vehicle : List.of("barge", "skiff")) {
            var scn = Start();
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard(vehicle));
            scn.MoveCardsToDSHand(scn.GetDSCard("cannon"));
            DSReady(scn, 6);
            assertEquals(vehicle.equals("barge") ? 0 : 3, DSPays(scn, "cannon", scn.GetDSCard(vehicle))); //test1, test2
            assertTrue(scn.IsAttachedTo(scn.GetDSCard(vehicle), scn.GetDSCard("cannon")));
        }
    }

    private VirtualTableScenario Searching() {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("barge"));
        DSReady(scn, 6);
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("deck"), scn.GetDSCard("skiff"), scn.GetDSCard("storm"));
        scn.DSUseCardAction(scn.GetDSCard("barge"), "Reserve Deck");
        for (int i = 0; i < 10 && !DSMayChoose(scn, "skiff"); i++) Step(scn);
        return scn;
    }

    @Test
    public void JabbasSailBargeDeploysSkiffHereFromReserveDeckOncePerTurn() {
        //test1: a skiff for its deploy cost, only here; test2: once per turn; test3: again next turn
        var scn = Searching();
        assertTrue(DSOnlySees(scn, "storm"));
        int force = scn.GetDSForcePileCount();
        scn.DSChooseCard(scn.GetDSCard("skiff"));
        for (int i = 0; i < 10 && scn.GetDSCard("skiff").getZone() != Zone.AT_LOCATION; i++) {
            assertTrue(!mayChoose(scn, VirtualTableScenario.DS, scn.GetLSStartingLocation()));
            Step(scn);
        }
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetDSCard("skiff")); //test1
        assertEquals(3 - 1, force - scn.GetDSForcePileCount());
        Settle(scn);
        StepTo(scn, VirtualTableScenario.DS, Phase.DEPLOY);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("barge"), "Reserve Deck")); //test2
        StepTo(scn, VirtualTableScenario.LS, Phase.CONTROL);
        StepTo(scn, VirtualTableScenario.DS, Phase.DEPLOY);
        assertTrue(scn.DSCardActionAvailable(scn.GetDSCard("barge"), "Reserve Deck")); //test3
    }

    @Test
    public void JabbasSailBargeDeploysPassengerDeckFromReserveDeck() {
        var scn = Searching();
        scn.DSChooseCard(scn.GetDSCard("deck"));
        for (int i = 0; i < 10 && scn.GetDSCard("deck").getZone() != Zone.LOCATIONS; i++) Step(scn);
        assertInZone(Zone.LOCATIONS, scn.GetDSCard("deck"));
    }

    private int Drain(boolean tatooine, boolean skiff) {
        var scn = Start();
        var site = tatooine ? scn.GetDSStartingLocation() : scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetDSCard("barge"), scn.GetDSCard("storm"));
        scn.BoardAsPilot(scn.GetDSCard("barge"), scn.GetDSCard("ponda"));
        if (skiff) scn.MoveCardsToLocation(site, scn.GetDSCard("skiff"));
        scn.SkipToPhase(Phase.CONTROL);
        return DSDrain(scn, site);
    }

    @Test
    public void JabbasSailBargeAddsOneToForceDrainWhileOnTatooineWithSkiff() {
        assertEquals(Drain(true, false) + 1, Drain(true, true));
        assertEquals(Drain(false, false), Drain(false, true));
    }

    private boolean DSOnlySees(VirtualTableScenario scn, String card) {
        return !mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard(card))
                && scn.GetADParamAsList(VirtualTableScenario.DS, "blueprintId").contains(scn.GetDSCard(card).getBlueprintId(true));
    }

    private boolean DSMayChoose(VirtualTableScenario scn, String card) {
        return mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard(card));
    }

    private void Settle(VirtualTableScenario scn) {
        for (int i = 0; i < 60 && !scn.GetAwaitingDecision(scn.GetDecidingPlayer()).getText().contains("ction or Pass")
                && !scn.GetAwaitingDecision(scn.GetDecidingPlayer()).getText().contains("segment action"); i++) Step(scn);
    }

    private int DSDrain(VirtualTableScenario scn, PhysicalCardImpl location) {
        scn.DSForceDrainAt(location);
        scn.PassResponses("FORCE_DRAIN_INITIATED");
        int amount = scn.GetForceDrainTotal();
        scn.PassAllResponses();
        while (scn.AwaitingLSForceLossPayment()) {
            scn.LSPayForceLossFromReserveDeck();
            scn.PassAllResponses();
        }
        return amount;
    }

    private void DSReady(VirtualTableScenario scn, int force) {
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSActivateForceCheat(force);
        scn.SkipToPhase(Phase.DEPLOY);
    }

    private int DSPays(VirtualTableScenario scn, String card, PhysicalCardImpl target) {
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(scn.GetDSCard(card));
        scn.DSChooseCard(target);
        scn.PassAllResponses();
        return force - scn.GetDSForcePileCount();
    }

    private void StepTo(VirtualTableScenario scn, String player, Phase phase) {
        for (int i = 0; i < 300 && !(scn.GetCurrentPlayer().equals(player) && scn.GetCurrentPhase() == phase
                && player.equals(scn.GetDecidingPlayer()) && scn.DecisionAvailable(player, " action or Pass")); i++) Step(scn);
        assertEquals(player, scn.GetCurrentPlayer());
        assertEquals(phase, scn.GetCurrentPhase());
    }

    private void Step(VirtualTableScenario scn) {
        String decider = scn.GetDecidingPlayer();
        String prompt = scn.GetAwaitingDecision(decider).getText();
        boolean dark = decider.equals(VirtualTableScenario.DS);
        if (prompt.contains("battle destiny?")) scn.PlayerChooseYes(decider);
        else if (prompt.startsWith("Choose Activate action") && dark) scn.DSActivateMaxForceAndPass();
        else if (prompt.startsWith("Choose Activate action")) scn.LSActivateMaxForceAndPass();
        else if (prompt.contains("Required responses")) scn.PlayerDecided(decider, "0");
        else if (prompt.startsWith("Choose Force to lose or a card from battle") && dark) scn.DSPayBattleDamageFromReserveDeck();
        else if (prompt.startsWith("Choose Force to lose or a card from battle")) scn.LSPayBattleDamageFromReserveDeck();
        else if (prompt.startsWith("Choose Force to lose") && dark) scn.DSPayForceLossFromReserveDeck();
        else if (prompt.startsWith("Choose Force to lose")) scn.LSPayForceLossFromReserveDeck();
        else if (prompt.startsWith("Choose a card from battle to forfeit") && !prompt.contains("if desired"))
            scn.PlayerDecided(decider, scn.GetADParamAsList(decider, "cardId").getFirst());
        else if (prompt.startsWith("Choose card to put on Lost Pile")) scn.PlayerDecided(decider, scn.GetADParamAsList(decider, "cardId").getFirst());
        else if (scn.GetAwaitingDecisionParams(decider).containsKey("results")) scn.PlayerDecided(decider, "0");
        else if (scn.GetAwaitingDecisionParams(decider).containsKey("cardId") && scn.GetAwaitingDecisionParams(decider).containsKey("min")
                && !scn.GetADParam(decider, "min")[0].equals("0")) {
            var selectable = scn.GetAwaitingDecisionParams(decider).get("selectable");
            int first = selectable == null ? 0 : List.of(selectable).indexOf("true");
            scn.PlayerDecided(decider, scn.GetADParam(decider, "cardId")[first]);
        } else scn.PlayerPass(decider);
    }
}
