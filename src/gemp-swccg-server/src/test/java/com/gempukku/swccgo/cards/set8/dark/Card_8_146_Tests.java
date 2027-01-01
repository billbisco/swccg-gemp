package com.gempukku.swccgo.cards.set8.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.function.BooleanSupplier;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_8_146_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("x34", "1_149");
                    put("luke", "1_19");
                    put("trooper", "1_28");
                    put("wolfman", "1_30");
                    put("moseisley", "1_133");
                    put("skiff", "6_88");
                }},
                new HashMap<>() {{
                    put("pursuit", "8_146");
                    put("bike", "8_169");
                    put("elsek", "8_112");
                    put("crawler", "1_309");
                    put("vader", "1_168");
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
    public void HotPursuitStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("pursuit").getBlueprint();

        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.ENDOR, card.getExpansionSet());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED_OR_LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ENDOR);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    /** Dark Side battles the trooper at the Marketplace; Luke's landspeeder and a wolfman wait next door with the cards. */
    private void DSBattlesNextToMosEisley(VirtualTableScenario scn, PhysicalCardImpl... pursuers) {
        var x34 = scn.GetLSCard("x34");
        var luke = scn.GetLSCard("luke");
        var trooper = scn.GetLSCard("trooper");
        var wolfman = scn.GetLSCard("wolfman");
        var moseisley = scn.GetLSCard("moseisley");
        var pursuit = scn.GetDSCard("pursuit");
        var vader = scn.GetDSCard("vader");
        var site = scn.GetDSStartingLocation();
        scn.MoveLocationToTable(moseisley);
        scn.MoveCardsToDSHand(pursuit);
        scn.MoveCardsToLocation(site, vader, trooper);
        scn.MoveCardsToLocation(moseisley, x34, wolfman);
        scn.BoardAsPilot(x34, luke);
        scn.MoveCardsToLocation(moseisley, pursuers);
        scn.EnsureLSForcePile(4);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.DSPass();
    }

    private void LSReactsWith(VirtualTableScenario scn, PhysicalCardImpl card) {
        scn.LSUseCardAction(card, "react");
        scn.LSChooseCard(scn.GetDSStartingLocation());
    }

    @Test
    public void HotPursuitCancelsReactOfVehiclePresentWithYourFastVehicle() {
        var scn = GetScenario();
        //test1: the landspeeder stays where it is and is not in the battle
        //test2: played as a Used Interrupt
        var x34 = scn.GetLSCard("x34");
        var moseisley = scn.GetLSCard("moseisley");
        var pursuit = scn.GetDSCard("pursuit");
        var bike = scn.GetDSCard("bike");
        scn.StartGame();
        DSBattlesNextToMosEisley(scn, bike);
        LSReactsWith(scn, x34);
        PassResponsesUntil(scn, () -> scn.DSAnyDecisionsAvailable() && scn.DSCardPlayAvailable(pursuit));
        scn.DSPlayCard(pursuit);
        scn.PassAllResponses();
        assertAtLocation(moseisley, x34); //test1
        assertFalse(scn.IsParticipatingInBattle(x34));
        assertInZone(Zone.USED_PILE, pursuit); //test2
    }

    @Test
    public void HotPursuitCancelsReactOfCharacterPresentWithYourFastVehicle() {
        var scn = GetScenario();
        var wolfman = scn.GetLSCard("wolfman");
        var moseisley = scn.GetLSCard("moseisley");
        var pursuit = scn.GetDSCard("pursuit");
        var bike = scn.GetDSCard("bike");
        scn.StartGame();
        DSBattlesNextToMosEisley(scn, bike);
        LSReactsWith(scn, wolfman);
        PassResponsesUntil(scn, () -> scn.DSAnyDecisionsAvailable() && scn.DSCardPlayAvailable(pursuit));
        scn.DSPlayCard(pursuit);
        scn.PassAllResponses();
        assertAtLocation(moseisley, wolfman);
    }

    @Test
    public void HotPursuitCannotCancelReactPresentWithYourVehicleOfLandspeedTwo() {
        var scn = GetScenario();
        //test1: the sandcrawler has landspeed 2
        var x34 = scn.GetLSCard("x34");
        var pursuit = scn.GetDSCard("pursuit");
        var crawler = scn.GetDSCard("crawler");
        scn.StartGame();
        DSBattlesNextToMosEisley(scn, crawler);
        assertEquals(2, scn.GetLandspeed(crawler)); //test1
        LSReactsWith(scn, x34);
        PassResponsesUntil(scn, () -> {
            assertFalse(scn.DSAnyDecisionsAvailable() && scn.DSCardPlayAvailable(pursuit));
            return scn.LSDecisionAvailable("Perform a movement before regular move of the 'react'");
        });
        scn.LSPass();
        PassResponsesUntil(scn, () -> {
            assertFalse(scn.DSAnyDecisionsAvailable() && scn.DSCardPlayAvailable(pursuit));
            return scn.IsParticipatingInBattle(x34);
        });
        assertAtLocation(scn.GetDSStartingLocation(), x34);
    }

    @Test
    public void HotPursuitCannotCancelReactPresentWithOnlyOpponentsFastVehicle() {
        var scn = GetScenario();
        //test1: Luke's landspeeder is present with the wolfman, but it is not yours
        var x34 = scn.GetLSCard("x34");
        var wolfman = scn.GetLSCard("wolfman");
        var moseisley = scn.GetLSCard("moseisley");
        var pursuit = scn.GetDSCard("pursuit");
        var bike = scn.GetDSCard("bike");
        scn.StartGame();
        DSBattlesNextToMosEisley(scn);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), bike);
        assertAtLocation(moseisley, x34, wolfman); //test1
        LSReactsWith(scn, wolfman);
        PassResponsesUntil(scn, () -> {
            assertFalse(scn.DSAnyDecisionsAvailable() && scn.DSCardPlayAvailable(pursuit));
            return scn.IsParticipatingInBattle(wolfman);
        });
    }

    @Test
    public void HotPursuitCannotCancelYourOwnReact() {
        var scn = GetScenario();
        var trooper = scn.GetLSCard("trooper");
        var moseisley = scn.GetLSCard("moseisley");
        var luke = scn.GetLSCard("luke");
        var pursuit = scn.GetDSCard("pursuit");
        var bike = scn.GetDSCard("bike");
        var elsek = scn.GetDSCard("elsek");
        var vader = scn.GetDSCard("vader");
        var crawler = scn.GetDSCard("crawler");
        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveLocationToTable(moseisley);
        scn.MoveCardsToDSHand(pursuit);
        scn.MoveCardsToLocation(site, vader, trooper, luke);
        scn.MoveCardsToLocation(moseisley, bike, crawler);
        scn.BoardAsPilot(bike, elsek);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.EnsureDSForcePile(4);
        scn.LSInitiateBattle(site);
        PassResponsesUntil(scn, () -> scn.DSAnyDecisionsAvailable() && scn.DSCardActionAvailable(bike, "react"));
        scn.DSUseCardAction(bike, "react");
        scn.DSChooseCard(site);
        PassResponsesUntil(scn, () -> {
            assertFalse(scn.DSAnyDecisionsAvailable() && scn.DSCardPlayAvailable(pursuit));
            return scn.IsParticipatingInBattle(bike);
        });
    }

    @Test
    public void HotPursuitResetsPowerOfVehiclePresentToZeroForRemainderOfTurn() {
        var scn = GetScenario();
        //test1: only opponent's vehicle present with your fast vehicle may be chosen
        //test2: power is 0 this turn, whatever is added
        //test3: power is back next turn
        //test4: played as a Lost Interrupt
        var x34 = scn.GetLSCard("x34");
        var skiff = scn.GetLSCard("skiff");
        var moseisley = scn.GetLSCard("moseisley");
        var luke = scn.GetLSCard("luke");
        var pursuit = scn.GetDSCard("pursuit");
        var bike = scn.GetDSCard("bike");
        var crawler = scn.GetDSCard("crawler");
        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveLocationToTable(moseisley);
        scn.MoveCardsToDSHand(pursuit);
        scn.MoveCardsToLocation(site, bike, crawler, x34);
        scn.MoveCardsToLocation(moseisley, skiff);
        scn.BoardAsPilot(x34, luke);
        assertEquals(1, scn.GetPower(x34));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPlayCard(pursuit);
        assertTrue(scn.DSHasCardChoicesNotAvailable(skiff, crawler, bike, luke)); //test1
        scn.DSChooseCard(x34);
        scn.PassAllResponses();
        assertEquals(0, scn.GetPower(x34)); //test2
        assertInZone(Zone.LOST_PILE, pursuit); //test4
        scn.SkipToPhase(Phase.DRAW);
        assertEquals(0, scn.GetPower(x34));
        scn.SkipToLSTurn();
        assertEquals(1, scn.GetPower(x34)); //test3
    }

    @Test
    public void HotPursuitCannotResetPowerWithoutFastVehiclePresent() {
        var scn = GetScenario();
        //test1: your sandcrawler of landspeed 2 is not enough
        //test2: your speeder bike at another site does not help
        //test3: it is offered once the speeder bike is present
        var x34 = scn.GetLSCard("x34");
        var moseisley = scn.GetLSCard("moseisley");
        var pursuit = scn.GetDSCard("pursuit");
        var bike = scn.GetDSCard("bike");
        var crawler = scn.GetDSCard("crawler");
        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveLocationToTable(moseisley);
        scn.MoveCardsToDSHand(pursuit);
        scn.MoveCardsToLocation(site, crawler, x34);
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.DSCardPlayAvailable(pursuit)); //test1
        scn.MoveCardsToLocation(moseisley, bike);
        scn.DSPass();
        scn.LSPass();
        assertFalse(scn.DSCardPlayAvailable(pursuit)); //test2
        scn.MoveCardsToLocation(site, bike);
        scn.DSPass();
        scn.LSPass();
        assertTrue(scn.DSCardPlayAvailable(pursuit)); //test3
    }

    /** Passes responses until the condition holds. */
    private void PassResponsesUntil(VirtualTableScenario scn, BooleanSupplier condition) {
        for (int i = 0; i < 40 && !condition.getAsBoolean(); i++) {
            assertTrue(scn.GetCurrentDecision().getText().contains("esponses"));
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        assertTrue(condition.getAsBoolean());
    }
}
