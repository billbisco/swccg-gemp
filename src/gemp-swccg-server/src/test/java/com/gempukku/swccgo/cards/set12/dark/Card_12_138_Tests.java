package com.gempukku.swccgo.cards.set12.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_12_138_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("trooper", "1_28");
                    put("fallback", "3_42");
                    put("arcona", "2_1");
                    put("cantina", "1_128");
                    put("obiwan", "1_21");
                }},
                new HashMap<>() {{
                    put("blockade", "12_138");
                    put("yeesrim", "12_98");
                    put("other", "12_105");
                    put("vader", "1_168");
                    put("tarkin", "1_179");
                    put("stormtrooper", "1_194");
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
    public void OurBlockadeIsPerfectlyLegalStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("blockade").getBlueprint();

        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.CORUSCANT, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.POLITICAL, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CORUSCANT);
            add(Icon.EFFECT);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    /** The Effect on table, a senator and a stormtrooper in hand; Dark Side starts a battle and draws 2 for battle destiny. */
    private void TarkinBattlesLuke(VirtualTableScenario scn) {
        var luke = scn.GetLSCard("luke");
        var blockade = scn.GetDSCard("blockade");
        var yeesrim = scn.GetDSCard("yeesrim");
        var tarkin = scn.GetDSCard("tarkin");
        var stormtrooper = scn.GetDSCard("stormtrooper");
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToDSSideOfTable(blockade);
        scn.MoveCardsToDSHand(yeesrim, stormtrooper);
        scn.MoveCardsToLocation(site, tarkin, scn.GetDSFiller(1), luke);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        scn.PrepareDSDestiny(2);
        scn.SkipToPowerSegment();
        scn.DSChooseYes();
    }

    private void PassUntilDarkSideMayUseBlockade(VirtualTableScenario scn) {
        var blockade = scn.GetDSCard("blockade");
        for (int i = 0; i < 20 && !(scn.DSAnyDecisionsAvailable() && scn.DSCardActionAvailable(blockade)); i++)
        scn.PlayerPass(scn.GetDecidingPlayer());
    }

    @Test
    public void OurBlockadeIsPerfectlyLegalPlacesSenatorHereFromHandToAddThreeToBattleDestinyJustDrawn() {
        var scn = GetScenario();
        //test1: only the senator may be placed
        var blockade = scn.GetDSCard("blockade");
        var yeesrim = scn.GetDSCard("yeesrim");
        var stormtrooper = scn.GetDSCard("stormtrooper");

        scn.StartGame();
        TarkinBattlesLuke(scn);
        PassUntilDarkSideMayUseBlockade(scn);
        scn.DSUseCardAction(blockade);
        scn.PassAllResponsesUntil("");
        assertTrue(scn.IsStackedOn(blockade, yeesrim));
        assertInHand(stormtrooper); //test1
        assertEquals(2 + 3, scn.GetDSTotalDestiny());
    }

    @Test
    public void OurBlockadeIsPerfectlyLegalDeclinedLeavesBattleDestinyAlone() {
        var scn = GetScenario();

        scn.StartGame();
        TarkinBattlesLuke(scn);
        scn.PassAllResponsesUntil("");
        assertEquals(2, scn.GetDSTotalDestiny());
    }

    @Test
    public void OurBlockadeIsPerfectlyLegalCannotAddToBattleDestinyWithASenatorAlreadyHere() {
        var scn = GetScenario();
        var blockade = scn.GetDSCard("blockade");
        var other = scn.GetDSCard("other");

        scn.StartGame();
        scn.StackCardsOn(blockade, other);
        TarkinBattlesLuke(scn);
        for (int i = 0; i < 20 && scn.GetCurrentDecision().getText().contains("ptional responses"); i++) {
            assertFalse(scn.DSAnyDecisionsAvailable() && scn.DSCardActionAvailable(blockade));
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        assertEquals(2, scn.GetDSTotalDestiny());
    }

    /** With the senator on the Effect, Dark Side starts a battle at the Marketplace, next to the Cantina, with much more power. */
    private void DSStartsBattle(VirtualTableScenario scn, PhysicalCardImpl senator) {
        var trooper = scn.GetLSCard("trooper");
        var fallback = scn.GetLSCard("fallback");
        var arcona = scn.GetLSCard("arcona");
        var cantina = scn.GetLSCard("cantina");
        var blockade = scn.GetDSCard("blockade");
        var vader = scn.GetDSCard("vader");
        var tarkin = scn.GetDSCard("tarkin");
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToDSSideOfTable(blockade);
        scn.StackCardsOn(blockade, senator);
        scn.MoveLocationToTable(cantina);
        scn.MoveCardsToLocation(site, vader, tarkin, trooper, arcona);
        scn.MoveCardsToLSHand(fallback);
        scn.EnsureLSForcePile(4);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSUseCardAction(site, "Initiate battle");
        scn.PassForceUseResponses();
    }

    @Test
    public void OurBlockadeIsPerfectlyLegalCancelsOpponentsAttemptToMoveAwayFromBattleWithBlockadeAgendaHere() {
        var scn = GetScenario();
        //test1: the trooper has to stay
        //test2: only once in the turn, so the Arcona gets away
        var trooper = scn.GetLSCard("trooper");
        var fallback = scn.GetLSCard("fallback");
        var arcona = scn.GetLSCard("arcona");
        var cantina = scn.GetLSCard("cantina");
        var blockade = scn.GetDSCard("blockade");
        var yeesrim = scn.GetDSCard("yeesrim");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        DSStartsBattle(scn, yeesrim);
        scn.LSPlayCard(fallback);
        scn.LSChooseCard(cantina);
        scn.PassForceUseResponses();
        scn.PassAllResponses();
        scn.LSChooseCard(trooper);
        scn.PassResponses("Playing");
        scn.DSUseCardAction(blockade, "Cancel");
        scn.PassAllResponses();
        assertAtLocation(site, trooper); //test1
        assertAtLocation(cantina, arcona); //test2
    }

    @Test
    public void OurBlockadeIsPerfectlyLegalCancelsOpponentsReactWithBlockadeAgendaHere() {
        var scn = GetScenario();
        var trooper = scn.GetLSCard("trooper");
        var arcona = scn.GetLSCard("arcona");
        var cantina = scn.GetLSCard("cantina");
        var blockade = scn.GetDSCard("blockade");
        var yeesrim = scn.GetDSCard("yeesrim");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        DSStartsBattle(scn, yeesrim);
        scn.LSUseCardAction(arcona);
        scn.LSChooseCard(cantina);
        scn.PassForceUseResponses();
        scn.DSUseCardAction(blockade, "Cancel 'react'");
        scn.PassAllResponses();
        assertAtLocation(site, trooper, arcona);
    }

    @Test
    public void OurBlockadeIsPerfectlyLegalCannotCancelReactWithoutBlockadeAgendaHere() {
        var scn = GetScenario();
        var arcona = scn.GetLSCard("arcona");
        var cantina = scn.GetLSCard("cantina");
        var blockade = scn.GetDSCard("blockade");
        var other = scn.GetDSCard("other");

        scn.StartGame();
        DSStartsBattle(scn, other);
        scn.LSUseCardAction(arcona);
        scn.LSChooseCard(cantina);
        scn.PassForceUseResponses();
        scn.DSExpectDecision("ptional responses");
        assertFalse(scn.DSCardActionAvailable(blockade));
        scn.PassAllResponses();
        assertAtLocation(cantina, arcona);
    }

    @Test
    public void OurBlockadeIsPerfectlyLegalDoesNotCancelYourOwnCharacterMovingAwayFromBattle() {
        var scn = GetScenario();
        //test1: Obi-Wan makes a stormtrooper move away and Dark Side may not use the Effect to stop that
        var cantina = scn.GetLSCard("cantina");
        var obiwan = scn.GetLSCard("obiwan");
        var blockade = scn.GetDSCard("blockade");
        var yeesrim = scn.GetDSCard("yeesrim");
        var vader = scn.GetDSCard("vader");
        var stormtrooper = scn.GetDSCard("stormtrooper");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToDSSideOfTable(blockade);
        scn.StackCardsOn(blockade, yeesrim);
        scn.MoveLocationToTable(cantina);
        scn.MoveCardsToLocation(site, vader, stormtrooper, obiwan);
        scn.EnsureLSForcePile(2);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSUseCardAction(site, "Initiate battle");
        scn.PassForceUseResponses();
        scn.LSUseCardAction(obiwan);
        scn.LSChooseCard(stormtrooper);
        scn.PassAllResponsesUntil("move away");
        scn.DSChooseYes();
        for (int i = 0; i < 20 && scn.GetCurrentDecision().getText().contains("ptional responses"); i++) {
            assertFalse(scn.DSAnyDecisionsAvailable() && scn.DSCardActionAvailable(blockade)); //test1
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        assertAtLocation(cantina, stormtrooper);
    }
}
