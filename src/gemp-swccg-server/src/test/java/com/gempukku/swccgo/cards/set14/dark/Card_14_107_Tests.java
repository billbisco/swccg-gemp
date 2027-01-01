package com.gempukku.swccgo.cards.set14.dark;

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

public class Card_14_107_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("sense", "1_109");
                }},
                new HashMap<>() {{
                    put("there", "14_107");
                    put("infantry1", "14_80");
                    put("infantry2", "14_80");
                    put("tank", "14_92");
                    put("officer", "14_73");
                    put("unique", "14_69");
                    put("starfighter", "12_181");
                    put("naboo", "12_170");
                    put("trooper", "1_194");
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
    public void ThereTheyAreStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("there").getBlueprint();

        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.THEED_PALACE, card.getExpansionSet());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.THEED_PALACE);
            add(Icon.EPISODE_I);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    /** Passes responses until the condition holds. */
    private void PassResponsesUntil(VirtualTableScenario scn, BooleanSupplier condition) {
        for (int i = 0; i < 40 && !condition.getAsBoolean(); i++) {
            assertTrue(scn.GetCurrentDecision().getText().contains("esponses"));
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        assertTrue(condition.getAsBoolean());
    }

    private void PlayWhenBattleWasJustInitiated(VirtualTableScenario scn) {
        var there = scn.GetDSCard("there");
        scn.DSPlayCard(there);
        scn.PassAllResponses();
    }

    @Test
    public void ThereTheyAreAddsOnePowerToYourNonUniqueBattleDroidsInBattleUntilEndOfThatBattle() {
        var scn = GetScenario();
        //test1: every non-unique battle droid in the battle
        //test2: not a unique battle droid, another character or a battle droid elsewhere
        //test3: only for the remainder of battle
        var luke = scn.GetLSCard("luke");
        var there = scn.GetDSCard("there");
        var infantry2 = scn.GetDSCard("infantry2");
        var tank = scn.GetDSCard("tank");
        var officer = scn.GetDSCard("officer");
        var unique = scn.GetDSCard("unique");
        var trooper = scn.GetDSCard("trooper");

        scn.StartGame();
        scn.MoveCardsToDSHand(there);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), tank, officer, unique, trooper, luke);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), infantry2);
        int first = scn.GetPower(tank);
        int second = scn.GetPower(officer);
        int other = scn.GetPower(unique);
        int elsewhere = scn.GetPower(infantry2);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(scn.GetDSStartingLocation());
        PassResponsesUntil(scn, () -> scn.DSAnyDecisionsAvailable() && scn.DSCardPlayAvailable(there));
        PlayWhenBattleWasJustInitiated(scn);
        assertEquals(first + 1, scn.GetPower(tank)); //test1
        assertEquals(second + 1, scn.GetPower(officer));
        assertEquals(other, scn.GetPower(unique)); //test2
        assertEquals(1, scn.GetPower(trooper));
        assertEquals(elsewhere, scn.GetPower(infantry2));
        assertInZone(Zone.USED_PILE, there);
        scn.SkipToDamageSegment(false);
        scn.LSPayRemainingBattleDamageFromReserveDeck();
        scn.PassAllResponses();
        assertFalse(scn.IsActiveBattle());
        assertEquals(Phase.BATTLE, scn.GetCurrentPhase());
        assertEquals(first, scn.GetPower(tank)); //test3
        assertEquals(second, scn.GetPower(officer));
    }

    @Test
    public void ThereTheyAreMayBePlayedWhenOpponentInitiatedBattle() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var there = scn.GetDSCard("there");
        var infantry1 = scn.GetDSCard("infantry1");

        scn.StartGame();
        scn.MoveCardsToDSHand(there);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), infantry1, luke);
        int first = scn.GetPower(infantry1);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(scn.GetDSStartingLocation());
        PassResponsesUntil(scn, () -> scn.DSAnyDecisionsAvailable() && scn.DSCardPlayAvailable(there));
        PlayWhenBattleWasJustInitiated(scn);
        assertEquals(first + 1, scn.GetPower(infantry1));
    }

    @Test
    public void ThereTheyAreCannotAddPowerWithoutNonUniqueBattleDroidInBattle() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var there = scn.GetDSCard("there");
        var infantry1 = scn.GetDSCard("infantry1");
        var unique = scn.GetDSCard("unique");
        var trooper = scn.GetDSCard("trooper");

        scn.StartGame();
        scn.MoveCardsToDSHand(there);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), unique, trooper, luke);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), infantry1);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSUseCardAction(scn.GetDSStartingLocation(), "Initiate battle");
        PassResponsesUntil(scn, () -> scn.DSDecisionAvailable("BATTLE_INITIATED"));
        assertFalse(scn.DSCardPlayAvailable(there));
    }

    private void PlayAgainstSenseAt(VirtualTableScenario scn, PhysicalCardImpl site) {
        var luke = scn.GetLSCard("luke");
        var sense = scn.GetLSCard("sense");
        var there = scn.GetDSCard("there");
        var infantry1 = scn.GetDSCard("infantry1");
        scn.MoveCardsToDSHand(there);
        scn.MoveCardsToLSHand(sense);
        scn.MoveCardsToLocation(site, infantry1, luke);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        PassResponsesUntil(scn, () -> scn.DSAnyDecisionsAvailable() && scn.DSCardPlayAvailable(there));
        scn.DSPlayCard(there);
        assertTrue(scn.LSAnyDecisionsAvailable());
    }

    @Test
    public void ThereTheyAreIsImmuneToSenseIfBattleAtNabooSite() {
        var scn = GetScenario();
        var sense = scn.GetLSCard("sense");
        var naboo = scn.GetDSCard("naboo");

        scn.StartGame();
        scn.MoveLocationToTable(naboo);
        PlayAgainstSenseAt(scn, naboo);
        assertFalse(scn.LSCardPlayAvailable(sense));
    }

    @Test
    public void ThereTheyAreMayBeSensedIfBattleAtOtherSite() {
        var scn = GetScenario();
        var sense = scn.GetLSCard("sense");

        scn.StartGame();
        PlayAgainstSenseAt(scn, scn.GetDSStartingLocation());
        assertTrue(scn.LSCardPlayAvailable(sense));
    }

    @Test
    public void ThereTheyAreTakesNonUniqueBattleDroidOrDroidStarfighterIntoHand() {
        var scn = GetScenario();
        //test1: a non-unique battle droid or droid starfighter, but no unique battle droid
        var there = scn.GetDSCard("there");
        var infantry1 = scn.GetDSCard("infantry1");
        var infantry2 = scn.GetDSCard("infantry2");
        var tank = scn.GetDSCard("tank");
        var officer = scn.GetDSCard("officer");
        var unique = scn.GetDSCard("unique");
        var starfighter = scn.GetDSCard("starfighter");

        scn.StartGame();
        scn.MoveCardsToDSHand(there);
        scn.MoveCardsToBottomOfDSReserveDeck(infantry1, infantry2, officer, tank, unique, starfighter);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPlayCard(there, "Take card into hand");
        scn.PassAllResponses();
        assertEquals(5, scn.DSGetSelectableCount()); //test1
        assertTrue(scn.DSHasCardChoicesAvailable(infantry1, infantry2, officer, tank, starfighter));
        scn.DSChooseCard(starfighter);
        scn.PassAllResponses();
        assertInHand(starfighter);
        assertInZone(Zone.USED_PILE, there);
    }
}
