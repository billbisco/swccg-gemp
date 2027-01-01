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

public class Card_8_143_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("obiwan", "1_21");
                    put("spy", "7_5");
                    put("moseisley", "1_133");
                }},
                new HashMap<>() {{
                    put("freeze", "8_143");
                    put("trooper", "1_194");
                    put("rifle", "1_312");
                    put("tarkin", "1_179");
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

    @Test
    public void FreezeStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("freeze").getBlueprint();

        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.ENDOR, card.getExpansionSet());
        assertEquals(6, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ENDOR);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    /** A stormtrooper stands at the Marketplace, with or without a rifle; Dark Side holds Freeze! and has that Force. */
    private void TrooperAtMarketplace(VirtualTableScenario scn, boolean armed, int force) {
        var freeze = scn.GetDSCard("freeze");
        var trooper = scn.GetDSCard("trooper");
        var rifle = scn.GetDSCard("rifle");
        scn.MoveCardsToDSHand(freeze);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), trooper);
        if (armed)
            scn.AttachCardsTo(trooper, rifle);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(8);
        scn.EnsureDSForcePile(force);
        scn.DrainDSForcePileTo(force);
    }

    private void LSDeploys(VirtualTableScenario scn, PhysicalCardImpl character, PhysicalCardImpl site) {
        scn.MoveCardsToLSHand(character);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.LSDeployCard(character);
        scn.LSChooseCard(site);
    }

    private void DSPlaysFreeze(VirtualTableScenario scn, PhysicalCardImpl rebel) {
        var freeze = scn.GetDSCard("freeze");
        PassResponsesUntil(scn, () -> scn.DSAnyDecisionsAvailable() && scn.DSCardPlayAvailable(freeze));
        scn.DSPlayCard(freeze);
        scn.DSChooseCard(rebel);
        scn.PassAllResponses();
        assertInZone(Zone.USED_PILE, freeze);
    }

    private void FreezeIsNeverOffered(VirtualTableScenario scn) {
        var freeze = scn.GetDSCard("freeze");
        PassResponsesUntil(scn, () -> {
            assertFalse(scn.DSDecisionAvailable("responses") && scn.DSCardPlayAvailable(freeze));
            return scn.DSDecisionAvailable("action or Pass");
        });
    }

    @Test
    public void FreezeStopsRebelJustDeployedFromBattlingAndMovingForRemainderOfTurn() {
        var scn = GetScenario();
        //test1: uses 1 Force
        //test2: Luke is not in a battle there this turn, Obi-Wan is
        //test3: Luke may not move this turn
        //test4: he may move on the next turn
        var luke = scn.GetLSCard("luke");
        var obiwan = scn.GetLSCard("obiwan");
        var moseisley = scn.GetLSCard("moseisley");
        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveLocationToTable(moseisley);
        scn.MoveCardsToLocation(site, obiwan);
        TrooperAtMarketplace(scn, true, 1);
        LSDeploys(scn, luke, site);
        DSPlaysFreeze(scn, luke);
        assertEquals(0, scn.GetDSForcePileCount()); //test1
        scn.SkipToPhase(Phase.BATTLE);
        scn.LSInitiateBattle(site);
        assertFalse(scn.IsParticipatingInBattle(luke)); //test2
        assertTrue(scn.IsParticipatingInBattle(obiwan));
        scn.PassAllResponses();
        scn.SkipToDamageSegment(false);
        while (scn.AwaitingDSBattleDamagePayment()) {
            scn.DSPayBattleDamageFromReserveDeck();
        }
        scn.EnsureLSForcePile(3);
        scn.SkipToPhase(Phase.MOVE);
        assertFalse(scn.LSMoveAvailable(luke)); //test3
        assertTrue(scn.LSMoveAvailable(obiwan));
        scn.SkipToPhase(Phase.DRAW);
        scn.PassDrawActions();
        scn.PassAllResponses();
        scn.SkipToLSTurn(Phase.MOVE);
        assertTrue(scn.LSMoveAvailable(luke)); //test4
    }

    @Test
    public void FreezeLimitsBattleDamageAgainstYouToFourAtThatLocation() {
        var scn = GetScenario();
        //test1: the difference in power is more than 4 without Luke
        var luke = scn.GetLSCard("luke");
        var obiwan = scn.GetLSCard("obiwan");
        var spy = scn.GetLSCard("spy");
        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, obiwan, spy);
        TrooperAtMarketplace(scn, true, 1);
        LSDeploys(scn, luke, site);
        DSPlaysFreeze(scn, luke);
        scn.SkipToPhase(Phase.BATTLE);
        scn.LSInitiateBattle(site);
        scn.PassAllResponses();
        assertTrue(scn.GetLSTotalPower() - scn.GetDSTotalPower() > 4); //test1
        scn.SkipToDamageSegment(false);
        assertEquals(4, scn.GetUnpaidDSBattleDamage());
    }

    @Test
    public void FreezeIsWhatLimitsTheBattleDamage() {
        var scn = GetScenario();
        var obiwan = scn.GetLSCard("obiwan");
        var spy = scn.GetLSCard("spy");
        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, obiwan, spy);
        TrooperAtMarketplace(scn, true, 1);
        scn.SkipToPhase(Phase.BATTLE);
        scn.LSInitiateBattle(site);
        scn.PassAllResponses();
        int difference = scn.GetLSTotalPower() - scn.GetDSTotalPower();
        scn.SkipToDamageSegment(false);
        assertTrue(difference > 4);
        assertEquals(difference, scn.GetUnpaidDSBattleDamage());
    }

    @Test
    public void FreezeMayBePlayedWhenRebelJustMovedToTheSite() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var moseisley = scn.GetLSCard("moseisley");
        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveLocationToTable(moseisley);
        scn.MoveCardsToLocation(moseisley, luke);
        TrooperAtMarketplace(scn, true, 1);
        scn.SkipToPhase(Phase.MOVE);
        scn.LSMoveCard(luke, site);
        DSPlaysFreeze(scn, luke);
        assertAtLocation(site, luke);
    }

    @Test
    public void FreezeCannotBePlayedWhenTrooperPresentIsUnarmed() {
        var scn = GetScenario();
        //test1: an armed Imperial present who is no trooper does not help
        var luke = scn.GetLSCard("luke");
        var tarkin = scn.GetDSCard("tarkin");
        var rifle = scn.GetDSCard("rifle");
        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, tarkin);
        scn.AttachCardsTo(tarkin, rifle);
        TrooperAtMarketplace(scn, false, 1);
        LSDeploys(scn, luke, site);
        FreezeIsNeverOffered(scn); //test1
    }

    @Test
    public void FreezeCannotBePlayedWhenRebelDeploysToAnotherSite() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        scn.StartGame();
        TrooperAtMarketplace(scn, true, 1);
        LSDeploys(scn, luke, scn.GetLSStartingLocation());
        FreezeIsNeverOffered(scn);
    }

    @Test
    public void FreezeCannotBePlayedOnAnAlien() {
        var scn = GetScenario();
        var spy = scn.GetLSCard("spy");
        scn.StartGame();
        TrooperAtMarketplace(scn, true, 1);
        LSDeploys(scn, spy, scn.GetDSStartingLocation());
        FreezeIsNeverOffered(scn);
    }

    @Test
    public void FreezeCannotBePlayedWithoutForce() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        scn.StartGame();
        TrooperAtMarketplace(scn, true, 0);
        LSDeploys(scn, luke, scn.GetDSStartingLocation());
        FreezeIsNeverOffered(scn);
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
