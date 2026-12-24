package com.gempukku.swccgo.cards.set14.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.function.BooleanSupplier;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_14_47_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("whoooo", "14_47");
                    put("bravo1", "14_53");
                    put("bravo2", "14_54");
                    put("xwing", "1_146");
                    put("system", "1_127");
                }},
                new HashMap<>() {{
                    put("droidfighter1", "12_181");
                    put("droidfighter2", "12_181");
                    put("droidfighter3", "12_181");
                    put("tie", "1_304");
                    put("hoth", "3_143");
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
    public void WhooooStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("whoooo").getBlueprint();

        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.THEED_PALACE, card.getExpansionSet());
        assertEquals(4, card.getDestiny(), scn.epsilon);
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

    @Test
    public void WhooooTakesUniqueN1StarfighterIntoHand() {
        var scn = GetScenario();
        var whoooo = scn.GetLSCard("whoooo");
        var bravo1 = scn.GetLSCard("bravo1");
        var bravo2 = scn.GetLSCard("bravo2");
        var xwing = scn.GetLSCard("xwing");

        scn.StartGame();
        scn.MoveCardsToLSHand(whoooo);
        scn.MoveCardsToBottomOfLSReserveDeck(bravo1, bravo2, xwing);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayCard(whoooo, "Take card into hand");
        scn.PassAllResponses();
        assertTrue(scn.LSHasCardChoicesAvailable(bravo1, bravo2));
        assertEquals(2, scn.LSGetSelectableCount());
        scn.LSChooseCard(bravo1);
        scn.PassAllResponses();
        assertInHand(bravo1);
        assertInZone(Zone.USED_PILE, whoooo);
    }

    @Test
    public void WhooooMakesDroidStarfightersAtBattleSystemPowerMinusOneForRemainderOfTurn() {
        var scn = GetScenario();
        //test1: all droid starfighters there, but no other starship
        //test2: not one at another system
        //test3: until the end of the turn, not of the battle
        var whoooo = scn.GetLSCard("whoooo");
        var xwing = scn.GetLSCard("xwing");
        var system = scn.GetLSCard("system");
        var droidfighter1 = scn.GetDSCard("droidfighter1");
        var droidfighter2 = scn.GetDSCard("droidfighter2");
        var droidfighter3 = scn.GetDSCard("droidfighter3");
        var tie = scn.GetDSCard("tie");
        var hoth = scn.GetDSCard("hoth");

        scn.StartGame();
        scn.MoveLocationToTable(system);
        scn.MoveLocationToTable(hoth);
        scn.MoveCardsToLocation(system, droidfighter1, droidfighter2, tie, xwing);
        scn.MoveCardsToLocation(hoth, droidfighter3);
        scn.MoveCardsToLSHand(whoooo);
        int power = scn.GetPower(droidfighter1);
        int elsewhere = scn.GetPower(droidfighter3);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSUseCardAction(system, "Initiate battle");
        PassResponsesUntil(scn, () -> scn.LSAnyDecisionsAvailable() && scn.LSCardPlayAvailable(whoooo, "power -1"));
        scn.LSPlayCard(whoooo, "power -1");
        scn.PassAllResponses();
        assertEquals(power - 1, scn.GetPower(droidfighter1)); //test1
        assertEquals(power - 1, scn.GetPower(droidfighter2));
        assertEquals(1, scn.GetPower(tie));
        assertEquals(elsewhere, scn.GetPower(droidfighter3)); //test2
        scn.SkipToDamageSegment(false);
        scn.LSPayRemainingBattleDamageFromReserveDeck();
        scn.PassAllResponses();
        scn.SkipToPhase(Phase.MOVE);
        assertEquals(power - 1, scn.GetPower(droidfighter1)); //test3
        scn.SkipToPhase(Phase.DRAW);
        scn.PassDrawActions();
        scn.PassAllResponses();
        assertEquals(scn.LS, scn.GetCurrentPlayer());
        assertEquals(power, scn.GetPower(droidfighter1));
    }

    @Test
    public void WhooooCannotReducePowerWhenOpponentHasNoDroidStarfighterAtBattle() {
        var scn = GetScenario();
        var whoooo = scn.GetLSCard("whoooo");
        var xwing = scn.GetLSCard("xwing");
        var system = scn.GetLSCard("system");
        var droidfighter3 = scn.GetDSCard("droidfighter3");
        var tie = scn.GetDSCard("tie");
        var hoth = scn.GetDSCard("hoth");

        scn.StartGame();
        scn.MoveLocationToTable(system);
        scn.MoveLocationToTable(hoth);
        scn.MoveCardsToLocation(system, tie, xwing);
        scn.MoveCardsToLocation(hoth, droidfighter3);
        scn.MoveCardsToLSHand(whoooo);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSUseCardAction(system, "Initiate battle");
        PassResponsesUntil(scn, () -> scn.LSDecisionAvailable("BATTLE_INITIATED"));
        assertFalse(scn.LSCardPlayAvailable(whoooo));
    }
}
