package com.gempukku.swccgo.cards.set7.dark;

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

public class Card_7_246_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146");
                    put("yavin", "1_135");
                }},
                new HashMap<>() {{
                    put("power", "7_246");
                    put("tie1", "1_303");
                    put("tie2", "1_304");
                    put("tie3", "1_304");
                    put("tie4", "1_304");
                    put("black2", "1_299");
                    put("destroyer", "2_155");
                    put("alderaan", "1_281");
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
    public void AllPowerToWeaponsStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("power").getBlueprint();

        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED_OR_LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SPECIAL_EDITION);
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

    @Test
    public void AllPowerToWeaponsUsedMakesYourTiesPresentPowerPlusTwoAndImmuneToAttritionForRemainderOfTurn() {
        var scn = GetScenario();
        //test1: both TIEs in the battle; the Star Destroyer there and a TIE elsewhere are unchanged
        //test2: gone next turn
        var xwing = scn.GetLSCard("xwing");
        var yavin = scn.GetLSCard("yavin");
        var power = scn.GetDSCard("power");
        var tie1 = scn.GetDSCard("tie1");
        var tie2 = scn.GetDSCard("tie2");
        var tie3 = scn.GetDSCard("tie3");
        var destroyer = scn.GetDSCard("destroyer");
        var alderaan = scn.GetDSCard("alderaan");

        scn.StartGame();
        scn.MoveLocationToTable(yavin);
        scn.MoveLocationToTable(alderaan);
        scn.MoveCardsToDSHand(power);
        scn.MoveCardsToLocation(yavin, xwing, tie1, tie2, destroyer);
        scn.MoveCardsToLocation(alderaan, tie3);
        scn.SkipToDSTurn(Phase.BATTLE);
        int[] before = {scn.GetPower(tie1), scn.GetPower(tie2), scn.GetPower(tie3), scn.GetPower(destroyer)};
        scn.DSUseCardAction(yavin, "Initiate battle");
        scn.PassForceUseResponses();
        PassResponsesUntil(scn, () -> scn.DSAnyDecisionsAvailable() && scn.DSCardPlayAvailable(power, "USED"));
        scn.DSPlayUsedInterrupt(power);
        scn.PassAllResponses();
        assertEquals(before[0] + 2, scn.GetPower(tie1)); //test1
        assertEquals(before[1] + 2, scn.GetPower(tie2));
        assertEquals(before[2], scn.GetPower(tie3));
        assertEquals(before[3], scn.GetPower(destroyer));
        assertTrue(scn.game().getModifiersQuerying().hasAnyImmunityToAttrition(scn.gameState(), tie1));
        assertTrue(scn.game().getModifiersQuerying().hasAnyImmunityToAttrition(scn.gameState(), tie2));
        assertFalse(scn.game().getModifiersQuerying().hasAnyImmunityToAttrition(scn.gameState(), tie3));
        assertFalse(scn.game().getModifiersQuerying().hasAnyImmunityToAttrition(scn.gameState(), destroyer));
        assertInZone(Zone.USED_PILE, power);
        scn.SkipToDamageSegment(false);
        scn.LSPayRemainingBattleDamageFromReserveDeck();
        scn.PassAllResponses();
        scn.SkipToLSTurn();
        assertEquals(before[0], scn.GetPower(tie1)); //test2
        assertFalse(scn.game().getModifiersQuerying().hasAnyImmunityToAttrition(scn.gameState(), tie1));
    }

    @Test
    public void AllPowerToWeaponsUsedAlsoWorksWhenOpponentInitiatedTheBattle() {
        var scn = GetScenario();
        var xwing = scn.GetLSCard("xwing");
        var yavin = scn.GetLSCard("yavin");
        var power = scn.GetDSCard("power");
        var tie1 = scn.GetDSCard("tie1");

        scn.StartGame();
        scn.MoveLocationToTable(yavin);
        scn.MoveCardsToDSHand(power);
        scn.MoveCardsToLocation(yavin, xwing, tie1);
        scn.SkipToLSTurn(Phase.BATTLE);
        int before = scn.GetPower(tie1);
        scn.LSUseCardAction(yavin, "Initiate battle");
        scn.PassForceUseResponses();
        PassResponsesUntil(scn, () -> scn.DSAnyDecisionsAvailable() && scn.DSCardPlayAvailable(power, "USED"));
        scn.DSPlayUsedInterrupt(power);
        scn.PassAllResponses();
        assertEquals(before + 2, scn.GetPower(tie1));
    }

    @Test
    public void AllPowerToWeaponsUsedIsNotPlayableWithoutATieInTheBattle() {
        var scn = GetScenario();
        var xwing = scn.GetLSCard("xwing");
        var yavin = scn.GetLSCard("yavin");
        var power = scn.GetDSCard("power");
        var destroyer = scn.GetDSCard("destroyer");

        scn.StartGame();
        scn.MoveLocationToTable(yavin);
        scn.MoveCardsToDSHand(power);
        scn.MoveCardsToLocation(yavin, xwing, destroyer);
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSUseCardAction(yavin, "Initiate battle");
        scn.PassForceUseResponses();
        PassResponsesUntil(scn, () -> scn.DSAnyDecisionsAvailable());
        assertFalse(scn.DSCardPlayAvailable(power, "USED"));
    }

    @Test
    public void AllPowerToWeaponsUsedIsNotPlayableInTheWeaponsSegment() {
        var scn = GetScenario();
        var xwing = scn.GetLSCard("xwing");
        var yavin = scn.GetLSCard("yavin");
        var power = scn.GetDSCard("power");
        var tie1 = scn.GetDSCard("tie1");

        scn.StartGame();
        scn.MoveLocationToTable(yavin);
        scn.MoveCardsToDSHand(power);
        scn.MoveCardsToLocation(yavin, xwing, tie1);
        scn.DSStartBattleAndSkipToWeaponsSegment(yavin);
        assertFalse(scn.DSCardPlayAvailable(power, "USED"));
    }

    /** Plays the Lost function with four non-unique TIEs and Black 2 in Reserve Deck, and pays its cost. */
    private void PlayLost(VirtualTableScenario scn) {
        var power = scn.GetDSCard("power");
        var tie1 = scn.GetDSCard("tie1");
        var tie2 = scn.GetDSCard("tie2");
        var tie3 = scn.GetDSCard("tie3");
        var tie4 = scn.GetDSCard("tie4");
        var black2 = scn.GetDSCard("black2");
        scn.MoveCardsToDSHand(power);
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfDSReserveDeck(tie1, tie2, tie3, tie4, black2);
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSFiller(1));
        int lost = scn.GetDSLostPileCount();
        scn.DSPlayLostInterrupt(power);
        scn.PassAllResponses();
        scn.DSPayForceLossFromReserveDeck();
        assertEquals(lost + 1, scn.GetDSLostPileCount());
        scn.PassAllResponses();
    }

    @Test
    public void AllPowerToWeaponsLostTakesUpToThreeNonUniqueTiesIntoHandForOneForceLost() {
        var scn = GetScenario();
        //test1: four TIEs may be chosen, Black 2 may not
        //test2: at most three are taken
        var power = scn.GetDSCard("power");
        var tie1 = scn.GetDSCard("tie1");
        var tie2 = scn.GetDSCard("tie2");
        var tie3 = scn.GetDSCard("tie3");

        scn.StartGame();
        PlayLost(scn);
        assertEquals(4, scn.DSGetSelectableCount()); //test1
        int hand = scn.GetDSHandCount();
        for (var tie : new PhysicalCardImpl[]{tie1, tie2, tie3}) {
            scn.DSChooseCard(tie);
            scn.PassAllResponses();
        }
        assertTrue(scn.AwaitingLSControlPhaseActions()); //test2
        assertEquals(hand + 3, scn.GetDSHandCount());
        assertInHand(tie1);
        assertInZone(Zone.LOST_PILE, power);
    }

    @Test
    public void AllPowerToWeaponsLostMayTakeFewerThanThreeTies() {
        var scn = GetScenario();
        var tie1 = scn.GetDSCard("tie1");

        scn.StartGame();
        PlayLost(scn);
        int hand = scn.GetDSHandCount();
        scn.DSChooseCard(tie1);
        scn.PassAllResponses();
        scn.DSPass();
        scn.PassAllResponses();
        assertTrue(scn.AwaitingLSControlPhaseActions());
        assertInHand(tie1);
        assertEquals(hand + 1, scn.GetDSHandCount());
    }
}
