package com.gempukku.swccgo.cards.set217.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_217_014_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("kid", "2_45"); // Blast The Door, Kid!
                    put("escape", "1_98"); // Narrow Escape
                    put("barrier", "1_105"); // Rebel Barrier
                    put("trap", "5_55"); // It's A Trap!
                    put("blues", "5_56");
                    put("han", "1_11");
                    put("dash", "10_6");
                }},
                new HashMap<>() {{
                    put("controls", "217_14");
                    put("vader", "1_168");
                    put("st1", "1_194");
                    put("cantina", "1_290"); // Tatooine: Cantina (interior)
                    put("eisley", "1_295"); // Tatooine: Mos Eisley (exterior)
                    put("wastes", "1_293"); // Tatooine: Jundland Wastes
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void BlastDoorControlsStatsAreCorrect() {
        /**
         * Title: Blast Door Controls
         * Side: Dark
         * Type: Effect
         * Subtype: NORMAL
         * Uniqueness: UNIQUE
         * Destiny: 5
         * Icons: Effect, Virtual Set 17
         * Set: Virtual Set 17
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("controls").getBlueprint();

        assertEquals("Blast Door Controls", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(ExpansionSet.SET_17, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.VIRTUAL_SET_17);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario StartWithEffect() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("controls"));
        for (String site : new String[]{"eisley", "cantina", "wastes"}) scn.MoveLocationToTable(scn.GetDSCard(site));
        return scn;
    }

    @Test
    public void BlastDoorControlsDeploysOnTable() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSHand(scn.GetDSCard("controls"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSPlayCard(scn.GetDSCard("controls"));
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetDSCard("controls"));
    }

    private VirtualTableScenario BattleAt(String site, String rebel, String interrupt) {
        var scn = StartWithEffect();
        scn.MoveCardsToLocation(scn.GetDSCard(site), scn.GetLSCard(rebel), scn.GetDSCard("vader"));
        scn.MoveCardsToLSHand(scn.GetLSCard(interrupt));
        scn.SkipToPhase(Phase.BATTLE);
        scn.LSActivateForceCheat(4);
        scn.DSInitiateBattle(scn.GetDSCard(site));
        PassUntil(scn, VirtualTableScenario.LS, scn.GetLSCard(interrupt), "");
        scn.LSPlayCard(scn.GetLSCard(interrupt));
        return scn;
    }

    @Test
    public void BlastDoorControlsCancelsBlastTheDoorKidAndNarrowEscape() {
        for (String interrupt : new String[]{"kid", "escape"}) {
            var scn = BattleAt("cantina", "luke", interrupt);
            scn.PassAllResponses();
            assertInZone(Zone.LOST_PILE, scn.GetLSCard(interrupt));
            assertTrue(scn.IsActiveBattle());
            assertAtLocation(scn.GetDSCard("cantina"), scn.GetLSCard("luke"));
        }
    }

    @Test
    public void BlastDoorControlsCancelsRebelBarrier() {
        var scn = StartWithEffect();
        scn.MoveCardsToLocation(scn.GetDSCard("cantina"), scn.GetLSCard("luke"));
        scn.MoveCardsToDSHand(scn.GetDSCard("st1"));
        scn.MoveCardsToLSHand(scn.GetLSCard("barrier"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSActivateForceCheat(8);
        scn.LSActivateForceCheat(4);
        scn.DSDeployCard(scn.GetDSCard("st1"));
        scn.DSChooseCard(scn.GetDSCard("cantina"));
        PassUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("barrier"), "");
        scn.LSPlayCard(scn.GetLSCard("barrier"));
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("barrier"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(scn.GetDSCard("cantina"));
        assertTrue(scn.IsActiveBattle());
    }

    @Test
    public void BlastDoorControlsMakesOpponentLoseOneForceAfterCancelingBattle() {
        var scn = BattleAt("cantina", "luke", "trap");
        int lost = scn.GetLSLostPileCount();
        for (int i = 0; i < 10 && !scn.AwaitingLSForceLossPayment(); i++) Step(scn);
        scn.LSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertFalse(scn.IsActiveBattle());
        assertEquals(lost + 2, scn.GetLSLostPileCount()); //the Force and It's A Trap!
    }

    @Test
    public void BlastDoorControlsMakesOpponentLoseOneForceAfterMovingCharacterAwayFromBattle() {
        //Han leaves, the battle goes on with Dash
        var scn = StartWithEffect();
        scn.MoveCardsToLocation(scn.GetDSCard("cantina"), scn.GetLSCard("han"), scn.GetLSCard("dash"), scn.GetDSCard("vader"));
        scn.MoveCardsToLSHand(scn.GetLSCard("blues"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.LSActivateForceCheat(4);
        scn.DSInitiateBattle(scn.GetDSCard("cantina"));
        PassUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("blues"), "Move characters");
        scn.LSPlayCard(scn.GetLSCard("blues"), "Move characters");
        scn.PassResponses();

        scn.LSChooseCard(scn.GetLSCard("han"));
        for (int i = 0; i < 10 && !scn.AwaitingLSForceLossPayment(); i++) {  Step(scn); }
        scn.LSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertFalse(scn.AwaitingLSForceLossPayment()); //just 1
        assertTrue(scn.IsActiveBattle());
        assertFalse(scn.CardsAtLocation(scn.GetDSCard("cantina"), scn.GetLSCard("han")));
    }

    @Test
    public void BlastDoorControlsDoesNothingAfterOrdinaryMove() {
        var scn = StartWithEffect();
        scn.MoveCardsToLocation(scn.GetDSCard("cantina"), scn.GetLSCard("luke"), scn.GetDSCard("vader"));
        scn.SkipToLSTurn(Phase.MOVE);
        int lost = scn.GetLSLostPileCount();
        scn.LSMoveCard(scn.GetLSCard("luke"), scn.GetDSCard("eisley"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSCard("eisley"), scn.GetLSCard("luke"));
        assertEquals(lost, scn.GetLSLostPileCount());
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
