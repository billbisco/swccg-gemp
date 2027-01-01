package com.gempukku.swccgo.cards.set12.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Card_12_158_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146");
                }},
                new HashMap<>() {{
                    put("combo", "12_158");
                    put("black2", "1_299");
                    put("black3", "1_300");
                    put("tie", "1_304");
                    put("motti", "1_164");
                    put("dantooine", "1_282");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void ShortRangeFightersWatchYourBackStatsAreCorrect() {
        /**
         * Title: Short Range Fighters & Watch Your Back!
         * Side: Dark
         * Type: Interrupt
         * Subtype: USED_OR_LOST
         * Uniqueness: UNIQUE
         * Destiny: 5
         * Icons: Interrupt, Coruscant
         * Set: Coruscant
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("combo").getBlueprint();

        assertEquals("Short Range Fighters & Watch Your Back!", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(CardSubtype.USED_OR_LOST, card.getCardSubtype());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(ExpansionSet.CORUSCANT, card.getExpansionSet());
        assertEquals(Rarity.R, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.CORUSCANT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    @Test
    public void ShortRangeFightersAndWatchYourBackTakesUniqueUnpilotedStarfighterIntoHand() {
        //test1: a TIE Fighter is neither unique nor unpiloted; test2: Black 2 comes to hand; test3: Used Interrupt
        var scn = Start();
        scn.MoveCardsToBottomOfDSReserveDeck(scn.GetDSCard("black2"), scn.GetDSCard("black3"), scn.GetDSCard("tie"));
        scn.MoveCardsToDSHand(scn.GetDSCard("combo"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPlayUsedInterrupt(scn.GetDSCard("combo"));
        scn.PassAllResponses();
        assertTrue(DSOnlySees(scn, "tie")); //test1
        assertTrue(DSMayChoose(scn, "black3"));
        scn.DSChooseCard(scn.GetDSCard("black2"));
        scn.PassAllResponses();
        assertInHand(scn.GetDSCard("black2")); //test2
        assertTrue(scn.GetDSUsedPile().contains(scn.GetDSCard("combo"))); //test3
    }

    private VirtualTableScenario BattleWith(String starfighter) {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetDSCard("dantooine"));
        scn.MoveCardsToLocation(scn.GetDSCard("dantooine"), scn.GetDSCard("black2"), scn.GetDSCard("tie"), scn.GetLSCard("xwing"));
        if (starfighter == null) scn.MoveCardsToDSHand(scn.GetDSCard("black2"));
        else scn.BoardAsPilot(scn.GetDSCard("black2"), scn.GetDSCard("motti"));
        scn.MoveCardsToDSHand(scn.GetDSCard("combo"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSActivateForceCheat(4);
        scn.SkipToPhase(Phase.BATTLE);
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("black3"));
        scn.DSInitiateBattle(scn.GetDSCard("dantooine"));
        return scn;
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

    private int BattleDestinyTotal(VirtualTableScenario scn, String player) {
        int best = 0;
        for (int i = 0; i < 60 && scn.IsActiveBattle() && !scn.IsReachedDamageSegment(); i++) {
            Step(scn);
            if (scn.IsActiveBattle()) best = Math.max(best, player.equals(VirtualTableScenario.LS) ? scn.GetLSTotalDestiny() : scn.GetDSTotalDestiny());
        }
        return best;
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

    private boolean Offered(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        var decision = scn.GetAwaitingDecision(player);
        return decision != null && decision.getDecisionParameters().containsKey("actionId") && scn.ActionAvailable(player, card, text);
    }

    private void PassUntil(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        for (int i = 0; i < 100 && !Offered(scn, player, card, text); i++) {
            Step(scn);
        }
        assertTrue(Offered(scn, player, card, text));
    }

    @Test
    public void ShortRangeFightersAndWatchYourBackUsesManeuverOfUniqueStarfighterForBattleDestiny() {
        //test1: Black 2's maneuver, 4, is the battle destiny; test2: Lost Interrupt
        var scn = BattleWith("black2");
        PassUntil(scn, VirtualTableScenario.DS, scn.GetDSCard("combo"), "Substitute");
        scn.DSPlayCard(scn.GetDSCard("combo"), "Substitute");
        scn.DSChooseCard(scn.GetDSCard("black2"));
        assertEquals(4, scn.GetManeuver(scn.GetDSCard("black2")));
        assertEquals(4, BattleDestinyTotal(scn, VirtualTableScenario.DS)); //test1
        Settle(scn);
        assertTrue(scn.GetDSLostPile().contains(scn.GetDSCard("combo"))); //test2
        assertTrue(scn.GetDSReserveDeck().contains(scn.GetDSCard("black3")));
    }
}
