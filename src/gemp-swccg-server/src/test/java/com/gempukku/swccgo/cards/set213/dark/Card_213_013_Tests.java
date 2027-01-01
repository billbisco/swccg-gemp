package com.gempukku.swccgo.cards.set213.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.effects.AddUntilEndOfBattleModifierEffect;
import com.gempukku.swccgo.logic.modifiers.AddsBattleDestinyModifier;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Card_213_013_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("pile", "4_39"); // Stone Pile
                    put("swamp", "4_87"); // Dagobah: Swamp
                    put("projection", "15_47"); // (reduces Force drains)
                    put("domain", "4_76"); // Domain Of Evil (Jedi Test)
                    put("luke", "1_19");
                    put("obiwan", "1_21");
                    put("tibrin", "6_87");
                }},
                new HashMap<>() {{
                    put("shield", "213_13");
                    put("storm", "1_194");
                    put("vader", "1_168");
                    put("tarkin", "1_179");
                    put("piett", "3_85");
                }},
                30, 30, StartingSetup.LSStartingLocation("1_138"), StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void FailureAtTheCaveStatsAreCorrect() {
        /**
         * Title: Failure At The Cave
         * Side: Dark
         * Type: Defensive Shield
         * Uniqueness: UNIQUE
         * Destiny: 0
         * Icons: Defensive Shield, Virtual Defensive Shield
         * Set: Virtual Set D
         * Lore: 'That place is strong with the dark side of the Force. A domain of evil it is. In you must go.'
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("shield").getBlueprint();

        assertEquals("Failure At The Cave", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals("'That place is strong with the dark side of the Force. A domain of evil it is. In you must go.'", card.getLore());
        assertEquals(ExpansionSet.SET_13, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DEFENSIVE_SHIELD);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEFENSIVE_SHIELD);
            add(Icon.VIRTUAL_DEFENSIVE_SHIELD);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    @Test
    public void FailureAtTheCaveCancelsStonePileOnTableAndBeingPlayed() {
        for (boolean onTable : new boolean[]{true, false}) {
            var scn = Start();
            scn.MoveLocationToTable(scn.GetLSCard("swamp"));
            scn.MoveCardsToSideOfTable(scn.GetDSCard("shield"));
            if (onTable) scn.AttachCardsTo(scn.GetLSCard("swamp"), scn.GetLSCard("pile"));
            else scn.MoveCardsToHand(scn.GetLSCard("pile"));
            LSReady(scn, 4);
            if (!onTable) {
                int hand = scn.GetDSHandCount();
                scn.LSDeployCard(scn.GetLSCard("pile"));
                for (int i = 0; i < 3 && LSMayChoose(scn, "swamp"); i++) scn.LSChooseCard(scn.GetLSCard("swamp"));
                Settle(scn);
                assertEquals(hand, scn.GetDSHandCount());
            }
            assertInZone(Zone.LOST_PILE, scn.GetLSCard("pile"));
        }
    }

    private int Drain(boolean jediTest, boolean shield) {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("swamp"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("storm"));
        scn.AttachCardsTo(scn.GetDSStartingLocation(), scn.GetLSCard("projection"));
        if (jediTest) {
            scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("luke"));
            scn.AttachCardsTo(scn.GetLSCard("luke"), scn.GetLSCard("domain"));
            scn.GetLSCard("domain").setJediTestStatus(JediTestStatus.COMPLETED);
        }
        if (shield) scn.MoveCardsToSideOfTable(scn.GetDSCard("shield"));
        StepTo(scn, VirtualTableScenario.DS, Phase.CONTROL);
        return DSDrain(scn, scn.GetDSStartingLocation());
    }

    @Test
    public void FailureAtTheCaveStopsOpponentReducingYourForceDrainsWhileJediTestOnTable() {
        int reduced = Drain(true, false);
        assertEquals(reduced + 1, Drain(true, true));
        assertEquals(reduced, Drain(false, true));
    }

    private int TimesDomainUsed(boolean shield, boolean battleground) {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"), scn.GetLSCard("obiwan"), scn.GetDSCard("tarkin"), scn.GetDSCard("piett"), scn.GetDSCard("vader"));
        scn.AttachCardsTo(scn.GetLSCard("luke"), scn.GetLSCard("domain"));
        scn.GetLSCard("domain").setJediTestStatus(JediTestStatus.COMPLETED);
        if (shield) scn.MoveCardsToSideOfTable(scn.GetDSCard("shield"));
        if (battleground) {
            scn.MoveCardsToHand(scn.GetLSCard("tibrin"));
            LSReady(scn, 3);
            scn.LSDeployLocation(scn.GetLSCard("tibrin"));
        }
        StepTo(scn, VirtualTableScenario.DS, Phase.BATTLE);
        scn.DSInitiateBattle(scn.GetDSStartingLocation());
        scn.DSExecuteAdHocEffect(scn.GetDSCard("tarkin"), new AddUntilEndOfBattleModifierEffect(new TopLevelGameTextAction(scn.GetDSCard("tarkin"), 1), new AddsBattleDestinyModifier(scn.GetDSCard("tarkin"), 1), "adds one battle destiny"));
        int uses = 0;
        for (int i = 0; i < 90 && scn.IsActiveBattle() && !scn.IsReachedDamageSegment(); i++) {
            if (Offered(scn, VirtualTableScenario.LS, scn.GetLSCard("domain"), "Subtract 1")) {
                scn.LSUseCardAction(scn.GetLSCard("domain"), "Subtract 1");
                uses++;
            } else Step(scn);
        }
        return uses;
    }

    @Test
    public void FailureAtTheCaveLimitsDomainOfEvilToOncePerBattleUnlessOpponentHasDeployedBattleground() {
        assertEquals(2, TimesDomainUsed(false, false));
        assertEquals(1, TimesDomainUsed(true, false));
        assertEquals(2, TimesDomainUsed(true, true));
    }

    private boolean LSMayChoose(VirtualTableScenario scn, String card) {
        return mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard(card));
    }

    private void Settle(VirtualTableScenario scn) {
        for (int i = 0; i < 60 && !scn.GetAwaitingDecision(scn.GetDecidingPlayer()).getText().contains("ction or Pass")
                && !scn.GetAwaitingDecision(scn.GetDecidingPlayer()).getText().contains("segment action"); i++) Step(scn);
    }

    private int DSDrain(VirtualTableScenario scn, PhysicalCardImpl location) {
        scn.DSForceDrainAt(location);
        scn.PassResponses("FORCE_DRAIN_INITIATED");
        int amount = scn.GetForceDrainTotal();
        scn.PassAllResponses();
        while (scn.AwaitingLSForceLossPayment()) {
            scn.LSPayForceLossFromReserveDeck();
            scn.PassAllResponses();
        }
        return amount;
    }

    private void LSReady(VirtualTableScenario scn, int force) {
        scn.SkipToLSTurn();
        scn.SkipToPhase(Phase.CONTROL);
        scn.LSActivateForceCheat(force);
        scn.SkipToPhase(Phase.DEPLOY);
    }

    private void StepTo(VirtualTableScenario scn, String player, Phase phase) {
        for (int i = 0; i < 300 && !(scn.GetCurrentPlayer().equals(player) && scn.GetCurrentPhase() == phase
                && player.equals(scn.GetDecidingPlayer()) && scn.DecisionAvailable(player, " action or Pass")); i++) Step(scn);
        assertEquals(player, scn.GetCurrentPlayer());
        assertEquals(phase, scn.GetCurrentPhase());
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
}
