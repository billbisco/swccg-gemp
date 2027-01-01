package com.gempukku.swccgo.cards.set205.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_205_004_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("suit", "205_4");
                    put("luke", "1_19"); // Rebel pilot
                    put("poe", "204_8"); // Resistance pilot
                    put("trooper", "1_28"); // Rebel Trooper (not a pilot)
                    put("wioslea", "1_15"); // Kal'Falnl C'ndros (alien pilot)
                    put("xwing", "1_146");
                    put("rogue", "3_66"); // Rogue 1 (combat vehicle)
                    put("landspeeder", "1_149"); // Luke's X-34 Landspeeder (driven, not piloted)
                    put("tibrin", "6_87");
                }},
                new HashMap<>() {{
                    put("tie", "1_304"); // TIE Fighter
                    put("tie2", "1_304");
                    put("power", "7_246"); // All Power To Weapons
                    put("power2", "7_246");
                    put("sacrifice", "7_261"); // Sacrifice (Immune to Sense)
                    put("st1", "1_194");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void RebelFlightSuitStatsAreCorrect() {
        /**
         * Title: Rebel Flight Suit
         * Side: Light
         * Type: Device
         * Uniqueness: UNRESTRICTED
         * Destiny: 5
         * Icons: Device, Dagobah, Virtual Set 5
         * Keywords: Deploys On Characters
         * Set: Virtual Set 5
         * Lore: Pilot fatigues feature digital technology which can be customized for particular starfighters. Increases interface efficiency with a newly assigned craft.
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("suit").getBlueprint();

        assertEquals("Rebel Flight Suit", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals("Pilot fatigues feature digital technology which can be customized for particular starfighters. Increases interface efficiency with a newly assigned craft.", card.getLore());
        assertEquals(ExpansionSet.SET_5, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DEVICE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEVICE);
            add(Icon.DAGOBAH);
            add(Icon.VIRTUAL_SET_5);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_CHARACTERS);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    @Test
    public void RebelFlightSuitDeploysOnlyOnRebelOrResistancePilot() {
        var scn = Start();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetLSCard("poe"), scn.GetLSCard("trooper"), scn.GetLSCard("wioslea"));
        scn.MoveCardsToLSHand(scn.GetLSCard("suit"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(scn.GetLSCard("suit"));
        assertTrue(scn.LSHasCardChoicesAvailable(scn.GetLSCard("luke"), scn.GetLSCard("poe")));
        assertTrue(scn.LSHasCardChoicesNotAvailable(scn.GetLSCard("trooper"), scn.GetLSCard("wioslea")));
    }

    @Test
    public void RebelFlightSuitAddsTwoToPowerOfStarfighterOrVehicleCharacterPilots() {
        //test1: starfighter; test2: vehicle; test3: not while only a passenger; test4: not while driving a transport vehicle
        var scn = Start();
        var site = scn.GetDSStartingLocation();
        scn.MoveLocationToTable(scn.GetLSCard("tibrin"));
        scn.MoveCardsToLocation(scn.GetLSCard("tibrin"), scn.GetLSCard("xwing"));
        scn.MoveCardsToLocation(site, scn.GetLSCard("rogue"), scn.GetLSCard("trooper"));
        scn.BoardAsPilot(scn.GetLSCard("xwing"), scn.GetLSCard("poe"));
        int xwing = scn.GetPower(scn.GetLSCard("xwing"));
        scn.AttachCardsTo(scn.GetLSCard("poe"), scn.GetLSCard("suit"));
        assertEquals(xwing + 2, scn.GetPower(scn.GetLSCard("xwing"))); //test1
        scn.MoveCardsToLSHand(scn.GetLSCard("suit"), scn.GetLSCard("poe"));
        scn.BoardAsPilot(scn.GetLSCard("rogue"), scn.GetLSCard("poe"));
        int rogue = scn.GetPower(scn.GetLSCard("rogue"));
        scn.AttachCardsTo(scn.GetLSCard("poe"), scn.GetLSCard("suit"));
        assertEquals(rogue + 2, scn.GetPower(scn.GetLSCard("rogue"))); //test2
        scn.MoveCardsToLSHand(scn.GetLSCard("suit"), scn.GetLSCard("poe"));
        scn.BoardAsPassenger(scn.GetLSCard("rogue"), scn.GetLSCard("poe"));
        rogue = scn.GetPower(scn.GetLSCard("rogue"));
        scn.AttachCardsTo(scn.GetLSCard("poe"), scn.GetLSCard("suit"));
        assertEquals(rogue, scn.GetPower(scn.GetLSCard("rogue"))); //test3
        scn.MoveCardsToLSHand(scn.GetLSCard("suit"), scn.GetLSCard("poe"));
        scn.MoveCardsToLocation(site, scn.GetLSCard("landspeeder"));
        scn.BoardAsPilot(scn.GetLSCard("landspeeder"), scn.GetLSCard("poe"));
        int landspeeder = scn.GetPower(scn.GetLSCard("landspeeder"));
        scn.AttachCardsTo(scn.GetLSCard("poe"), scn.GetLSCard("suit"));
        assertEquals(landspeeder, scn.GetPower(scn.GetLSCard("landspeeder"))); //test4
    }

    @Test
    public void RebelFlightSuitPresentAtSiteMayBePlacedInUsedPileForOneForce() {
        //test1: costs 1 Force; test2: the character stays
        var scn = Start();
        var suit = scn.GetLSCard("suit");
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"));
        scn.AttachCardsTo(scn.GetLSCard("luke"), suit);
        scn.SkipToLSTurn(Phase.CONTROL);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(suit, "Place in Used Pile");
        scn.PassAllResponses();
        assertEquals(force - 1, scn.GetLSForcePileCount()); //test1
        assertEquals(Zone.TOP_OF_USED_PILE, suit.getZone());
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke")); //test2
    }

    @Test
    public void RebelFlightSuitMayNotBePlacedInUsedPileWithoutForceOrAboardStarship() {
        var scn = Start();
        var suit = scn.GetLSCard("suit");
        scn.MoveLocationToTable(scn.GetLSCard("tibrin"));
        scn.MoveCardsToLocation(scn.GetLSCard("tibrin"), scn.GetLSCard("xwing"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"));
        scn.AttachCardsTo(scn.GetLSCard("luke"), suit);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.DrainLSForcePileTo(0);
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.LSCardActionAvailable(suit, "Place in Used Pile"));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.LSActivateForceCheat(3);
        scn.DSPass();
        assertTrue(scn.LSCardActionAvailable(suit, "Place in Used Pile"));
        scn.BoardAsPilot(scn.GetLSCard("xwing"), scn.GetLSCard("luke"));
        scn.SkipToDSTurn(Phase.MOVE);
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(suit, "Place in Used Pile"));
    }

    private VirtualTableScenario SpaceBattle(boolean piloting) {
        var scn = Start();
        var tibrin = scn.GetLSCard("tibrin");
        scn.MoveLocationToTable(tibrin);
        scn.MoveCardsToLocation(tibrin, scn.GetLSCard("xwing"), scn.GetDSCard("tie"));
        if (piloting) {
            scn.BoardAsPilot(scn.GetLSCard("xwing"), scn.GetLSCard("luke"));
        } else {
            scn.BoardAsPilot(scn.GetLSCard("xwing"), scn.GetLSCard("poe"));
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"));
        }
        scn.AttachCardsTo(scn.GetLSCard("luke"), scn.GetLSCard("suit"));
        scn.MoveCardsToDSHand(scn.GetDSCard("power"), scn.GetDSCard("power2"), scn.GetDSCard("sacrifice"), scn.GetDSCard("tie2"));
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSInitiateBattle(tibrin);
        scn.PassResponses("Force - Optional");
        scn.DSPlayCard(scn.GetDSCard("power"));
        return scn;
    }

    @Test
    public void RebelFlightSuitMayCancelInterruptWhileCharacterPilotsInBattleOncePerGame() {
        //test1: canceled, so the TIE is not power +2; test2: only once per game
        var scn = SpaceBattle(true);
        int tie = scn.GetPower(scn.GetDSCard("tie"));
        PassUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("suit"), "Cancel");
        scn.LSUseCardAction(scn.GetLSCard("suit"), "Cancel");
        PassUntil(scn, VirtualTableScenario.DS, scn.GetDSCard("power2"), "");
        assertEquals(tie, scn.GetPower(scn.GetDSCard("tie"))); //test1
        scn.DSPlayCard(scn.GetDSCard("power2"));
        for (int i = 0; i < 10 && scn.GetPower(scn.GetDSCard("tie")) == tie; i++) {
            assertFalse(Offered(scn, VirtualTableScenario.LS, scn.GetLSCard("suit"), "Cancel")); //test2
            Step(scn);
        }
        assertEquals(tie + 2, scn.GetPower(scn.GetDSCard("tie")));
    }

    @Test
    public void RebelFlightSuitMayNotCancelInterruptWhileCharacterNotPilotingInBattle() {
        var scn = SpaceBattle(false);
        int tie = scn.GetPower(scn.GetDSCard("tie"));
        for (int i = 0; i < 10 && scn.GetPower(scn.GetDSCard("tie")) == tie; i++) {
            assertFalse(Offered(scn, VirtualTableScenario.LS, scn.GetLSCard("suit"), "Cancel"));
            Step(scn);
        }
        assertEquals(tie + 2, scn.GetPower(scn.GetDSCard("tie")));
    }

    @Test
    public void RebelFlightSuitMayNotCancelInterruptImmuneToSense() {
        var scn = Start();
        var tibrin = scn.GetLSCard("tibrin");
        scn.MoveLocationToTable(tibrin);
        scn.MoveCardsToLocation(tibrin, scn.GetLSCard("xwing"), scn.GetDSCard("tie"));
        scn.BoardAsPilot(scn.GetLSCard("xwing"), scn.GetLSCard("poe"));
        scn.AttachCardsTo(scn.GetLSCard("poe"), scn.GetLSCard("suit"));
        scn.MoveCardsToDSHand(scn.GetDSCard("sacrifice"), scn.GetDSCard("tie2"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(tibrin);
        PassUntil(scn, VirtualTableScenario.DS, scn.GetDSCard("sacrifice"), "");
        int damage = scn.GetUnpaidDSBattleDamage();
        scn.DSPlayCard(scn.GetDSCard("sacrifice"));
        for (int i = 0; i < 10 && scn.GetUnpaidDSBattleDamage() == damage; i++) {
            assertFalse(Offered(scn, VirtualTableScenario.LS, scn.GetLSCard("suit"), "Cancel"));
            Step(scn);
        }
        assertTrue(scn.GetUnpaidDSBattleDamage() < damage);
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
        else scn.PlayerPass(decider);
    }

    private boolean Offered(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        var decision = scn.GetAwaitingDecision(player);
        return decision != null && decision.getDecisionParameters().containsKey("actionId") && scn.ActionAvailable(player, card, text);
    }

    private void PassUntil(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        for (int i = 0; i < 40 && !Offered(scn, player, card, text); i++) {
            Step(scn);
        }
        assertTrue(Offered(scn, player, card, text));
    }
}
