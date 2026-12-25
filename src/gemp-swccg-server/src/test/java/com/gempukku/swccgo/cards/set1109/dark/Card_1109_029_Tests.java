package com.gempukku.swccgo.cards.set1109.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.game.PhysicalCardImpl;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;
import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1109_029_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("han", "108_1");
                    put("leia", "1_17");
                    put("speeder", "1_151");
                }},
                new HashMap<>() {{
                    put("igar", "1109_29");
                    put("blizzard", "3_155");
                    put("jundland", "1_293");
                    put("trooper", "1_194");
                    put("cantina", "1_290");
                    put("black3", "1_300");
                    put("system", "1_282");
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
    public void CommanderIgarStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("igar").getBlueprint();

        assertEquals("Commander Igar", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(3, card.getAbility(), scn.epsilon);
        assertEquals(6, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.LEADER);
            add(Keyword.COMMANDER);
        }});
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{

        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.IMPERIAL);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.ENDOR);        }});
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_9, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void CommanderIgarAddsThreeToCombatVehicleAndTwoToAnythingElse() {
        var scn = GetScenario();
        var blizzard = scn.GetDSCard("blizzard");
        var black3 = scn.GetDSCard("black3");
        var igar = scn.GetDSCard("igar");
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("system"));
        scn.MoveCardsToLocation(scn.GetDSCard("system"), black3);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), blizzard);
        assertEquals(6, scn.GetPower(blizzard));
        scn.BoardAsPilot(blizzard, igar);
        assertEquals(9, scn.GetPower(blizzard));
        scn.MoveCardsToDSHand(igar);
        scn.BoardAsPilot(black3, igar);
        assertEquals(3, scn.GetPower(black3));
    }

    private VirtualTableScenario SecondBattleDestiny(boolean piloting, int force) {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        var igar = scn.GetDSCard("igar");
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetLSCard("han"), scn.GetDSCard("blizzard"));
        if (piloting)
            scn.BoardAsPilot(scn.GetDSCard("blizzard"), igar);
        else
            scn.MoveCardsToLocation(site, igar);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSStartBattleAndSkipToWeaponsSegment(site);
        scn.DrainDSForcePileTo(0);
        scn.EnsureDSForcePile(force);
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSDestiny(5));
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSDestiny(3));
        scn.SkipToPowerSegment();
        scn.LSExpectDecision("battle destiny");
        scn.LSChooseYes();
        scn.PassResponses("COST_TO_DRAW_DESTINY_CARD");
        scn.PassResponses("ABOUT_TO_DRAW_DESTINY_CARD");
        assertFalse(scn.DSCardActionAvailable(igar));
        scn.PassDestinyDrawResponses();
        scn.PassResponses("COST_TO_DRAW_DESTINY_CARD");
        scn.PassResponses("ABOUT_TO_DRAW_DESTINY_CARD");
        return scn;
    }

    @Test
    public void CommanderIgarMayCancelOpponentsSecondBattleDestiny() {
        var scn = SecondBattleDestiny(true, 1);
        scn.DSUseCardAction(scn.GetDSCard("igar"), "Cancel battle destiny");
        scn.PassAllResponses();
        assertEquals(3, scn.GetLSTotalDestiny());
        assertEquals(0, scn.GetDSForcePileCount());
    }

    @Test
    public void CommanderIgarMayDeclineToCancelSecondBattleDestiny() {
        var scn = SecondBattleDestiny(true, 1);
        assertTrue(scn.DSCardActionAvailable(scn.GetDSCard("igar"), "Cancel battle destiny"));
        scn.PassAllResponses();
        assertEquals(8, scn.GetLSTotalDestiny());
        assertEquals(1, scn.GetDSForcePileCount());
    }

    @Test
    public void CommanderIgarCannotCancelBattleDestinyWithoutForce() {
        var scn = SecondBattleDestiny(true, 0);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("igar")));
    }

    @Test
    public void CommanderIgarCannotCancelBattleDestinyWhenNotPilotingCombatVehicle() {
        var scn = SecondBattleDestiny(false, 1);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("igar")));
    }

    private VirtualTableScenario ReactTo(String igarAt, String battleAt) {
        var scn = GetScenario();
        var cantina = scn.GetDSCard("cantina");
        var blizzard = scn.GetDSCard("blizzard");
        var speeder = scn.GetLSCard("speeder");
        scn.StartGame();
        scn.MoveLocationToTable(cantina);
        scn.MoveLocationToTable(scn.GetDSCard("jundland"));
        scn.MoveCardsToLocation(cantina, speeder);
        scn.BoardAsPilot(speeder, scn.GetLSCard("luke"));
        scn.MoveCardsToLocation(scn.GetDSCard(igarAt), blizzard);
        scn.BoardAsPilot(blizzard, scn.GetDSCard("igar"));
        scn.MoveCardsToLocation(scn.GetDSCard(battleAt), scn.GetLSCard("leia"), scn.GetDSCard("trooper"));
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.EnsureLSForcePile(3);
        scn.EnsureDSForcePile(2);
        scn.DSInitiateBattle(scn.GetDSCard(battleAt));
        scn.LSUseCardAction(speeder, "react");
        scn.LSChooseCard(scn.GetDSCard(battleAt));
        return scn;
    }

    @Test
    public void CommanderIgarMayCancelReactFromRelatedSiteToHisSite() {
        var scn = ReactTo("starting-location", "starting-location");
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(scn.GetDSCard("igar"), "Cancel 'react'");
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSCard("cantina"), scn.GetLSCard("speeder"));
        assertEquals(force - 1, scn.GetDSForcePileCount());
    }

    @Test
    public void CommanderIgarMayDeclineToCancelReact() {
        var scn = ReactTo("starting-location", "starting-location");
        assertTrue(scn.DSCardActionAvailable(scn.GetDSCard("igar"), "Cancel 'react'"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetLSCard("speeder"));
    }

    @Test
    public void CommanderIgarDoesNotCancelReactToAnotherSite() {
        var scn = ReactTo("jundland", "starting-location");
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("igar")));
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetLSCard("speeder"));
    }

    protected VirtualTableScenario GetScenarioWithOtherCards() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("bike", "8_83");
                    put("mando", "227_26");
                    put("luke", "1_19");
                    put("leia", "1261_69");
                }},
                new HashMap<>() {{
                    put("igar", "1109_29");
                    put("walker", "8_172");
                    put("ship", "1_301");
                    put("swoop", "7_314");
                    put("clearing", "8_164");
                    put("stormtrooper", "1_194");
                    put("dark", "8_161");
                    put("ancient", "8_158");
                    put("dantooine", "1_282");
                }},
                40, 40,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    private void passToSecondDestiny(VirtualTableScenario scn) {
        scn.PassDestinyDrawResponses();
        scn.PassResponses("COST_TO_DRAW_DESTINY_CARD");
        scn.PassResponses("ABOUT_TO_DRAW_DESTINY_CARD");
        scn.DSExpectDecision("DESTINY_DRAWN");
    }

    private void startBattleWithSpeederBikeNextDoor(VirtualTableScenario scn, PhysicalCardImpl vehicle) {
        var igar = scn.GetDSCard("igar");
        var bike = scn.GetLSCard("bike");
        var dark = scn.GetDSCard("dark");
        var ancient = scn.GetDSCard("ancient");

        scn.StartGame();
        scn.MoveLocationToTable(dark);
        scn.MoveLocationToTable(ancient);
        scn.MoveCardsToLocation(dark, vehicle, scn.GetLSCard("mando"));
        scn.BoardAsPilot(vehicle, igar);
        scn.MoveCardsToLocation(ancient, bike);
        scn.BoardAsPilot(bike, scn.GetLSCard("leia"));
        scn.LSActivateForceCheat(3);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(dark);
        scn.LSExpectDecision("Battle just initiated");
    }

    @Test
    public void CommanderIgarCannotCancelBattleDestinyAtARelatedSite() {
        var scn = GetScenarioWithOtherCards();
        var igar = scn.GetDSCard("igar");
        var walker = scn.GetDSCard("walker");
        var dark = scn.GetDSCard("dark");
        var ancient = scn.GetDSCard("ancient");
        var stormtrooper = scn.GetDSCard("stormtrooper");
        var mando = scn.GetLSCard("mando");

        scn.StartGame();
        scn.MoveLocationToTable(dark);
        scn.MoveLocationToTable(ancient);
        scn.MoveCardsToLocation(dark, walker);
        scn.BoardAsPilot(walker, igar);
        scn.MoveCardsToLocation(ancient, stormtrooper, mando);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(ancient);
        scn.PassAllResponses();
        scn.SkipToPowerSegment();
        scn.LSChooseYes();
        passToSecondDestiny(scn);
        assertFalse(scn.DSCardActionAvailable(igar));
    }

    @Test
    public void CommanderIgarCannotCancelAReactWhilePilotingANonCombatVehicle() {
        var scn = GetScenarioWithOtherCards();
        var igar = scn.GetDSCard("igar");
        var swoop = scn.GetDSCard("swoop");
        var bike = scn.GetLSCard("bike");
        startBattleWithSpeederBikeNextDoor(scn, swoop);
        scn.LSUseCardAction(bike);
        scn.LSChooseCard(scn.GetDSCard("dark"));
        scn.PassResponses("Use 1 Force");
        scn.DSExpectDecision("as a 'react'");
        assertFalse(scn.DSCardActionAvailable(igar));
    }

    @Test
    public void CommanderIgarCancelsOnlyOneThingPerTurn() {
        var scn = GetScenarioWithOtherCards();
        var igar = scn.GetDSCard("igar");
        var walker = scn.GetDSCard("walker");
        var bike = scn.GetLSCard("bike");
        startBattleWithSpeederBikeNextDoor(scn, walker);
        scn.LSUseCardAction(bike);
        scn.LSChooseCard(scn.GetDSCard("dark"));
        scn.PassResponses("Use 1 Force");
        scn.DSUseCardAction(igar, "Cancel 'react'");
        scn.PassAllResponses();
        scn.DSActivateForceCheat(3);
        scn.SkipToPowerSegment();
        scn.PassResponses("BATTLE_DESTINY_DRAWS_COMPLETE_FOR_PLAYER");
        scn.LSChooseYes();
        passToSecondDestiny(scn);
        assertTrue(scn.GetDSForcePileCount() > 0);
        assertFalse(scn.DSCardActionAvailable(igar));
    }
}
