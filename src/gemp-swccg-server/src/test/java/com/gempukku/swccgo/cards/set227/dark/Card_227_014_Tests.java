package com.gempukku.swccgo.cards.set227.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.effects.LoseCardFromTableEffect;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.function.BooleanSupplier;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_227_014_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146");
                }},
                new HashMap<>() {{
                    put("droid", "227_14");
                    put("droid2", "227_14");
                    put("separatist", "227_9"); // Geonosis ([Separatist] system)
                    put("dantooine", "1_282");
                    put("racks", "14_96"); // Droid Racks
                    put("tie", "1_304");
                    put("fighters", "7_262"); // Short Range Fighters
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void SwarmingVultureDroidStatsAreCorrect() {
        /**
         * Title: Swarming Vulture Droid
         * Side: Dark
         * Type: Starship
         * Subtype: STARFIGHTER
         * Uniqueness: RESTRICTED_6
         * Destiny: 0
         * Deploy: 1
         * Maneuver: 3
         * Forfeit: 3
         * Icons: Starship, Episode I, Separatist, Trade Federation, Pilot, Presence, Virtual Set 27
         * Keywords: No Hyperdrive
         * Set: Virtual Set 27
         * Lore: Tactical support starfighter that utilizes learning subroutines to maximize the effectiveness of droid starfighter offensive strategies.
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("droid").getBlueprint();

        assertEquals("Swarming Vulture Droid", card.getTitle());
        assertEquals(Uniqueness.RESTRICTED_6, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(CardSubtype.STARFIGHTER, card.getCardSubtype());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(1, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getManeuver(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        assertEquals("Tactical support starfighter that utilizes learning subroutines to maximize the effectiveness of droid starfighter offensive strategies.", card.getLore());
        assertEquals(ExpansionSet.SET_27, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.STARSHIP);
            add(Icon.EPISODE_I);
            add(Icon.SEPARATIST);
            add(Icon.TRADE_FEDERATION);
            add(Icon.PILOT);
            add(Icon.PRESENCE);
            add(Icon.VIRTUAL_SET_27);
        }});
        scn.BlueprintModelTypeCheck(card, new ArrayList<>() {{
            add(ModelType.DROID_STARFIGHTER);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.NO_HYPERDRIVE);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    private VirtualTableScenario Space() {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetDSCard("dantooine"));
        scn.MoveCardsToLocation(scn.GetDSCard("dantooine"), scn.GetDSCard("droid"));
        return scn;
    }

    @Test
    public void SwarmingVultureDroidHasPowerEqualToNumberOfSeparatistSystemsOnTable() {
        var scn = Space();
        assertEquals(0, scn.GetPower(scn.GetDSCard("droid")));
        scn.MoveLocationToTable(scn.GetDSCard("separatist"));
        assertEquals(1, scn.GetPower(scn.GetDSCard("droid")));
    }

    @Test
    public void SwarmingVultureDroidDoesNotForceDrainWhileAlone() {
        for (String other : List.of("none", "droid2", "tie")) {
            var scn = Space();
            if (!other.equals("none")) scn.MoveCardsToLocation(scn.GetDSCard("dantooine"), scn.GetDSCard(other));
            scn.SkipToPhase(Phase.CONTROL);
            assertEquals(!other.equals("none"), scn.DSForceDrainAvailable(scn.GetDSCard("dantooine")));
        }
    }

    private VirtualTableScenario Lost(boolean racks) {
        var scn = Space();
        if (racks) scn.MoveCardsToSideOfTable(scn.GetDSCard("racks"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSExecuteAdHocEffect(scn.GetDSCard("droid"), new LoseCardFromTableEffect(new TopLevelGameTextAction(scn.GetDSCard("droid"), 1), scn.GetDSCard("droid")));
        return scn;
    }

    @Test
    public void SwarmingVultureDroidMayStackOnDroidRacksIfJustLost() {
        for (boolean stack : new boolean[]{true, false}) {
            var scn = Lost(true);
            PassUntil(scn, VirtualTableScenario.DS, scn.GetDSCard("droid"), "Stack");
            if (stack) scn.DSUseCardAction(scn.GetDSCard("droid"), "Stack");
            else scn.DSPass();
            Settle(scn);
            assertEquals(stack, scn.IsStackedOn(scn.GetDSCard("racks"), scn.GetDSCard("droid")));
            if (!stack) assertInZone(Zone.LOST_PILE, scn.GetDSCard("droid"));
        }
    }

    @Test
    public void SwarmingVultureDroidIsNotStackedWithoutDroidRacks() {
        var scn = Lost(false);
        assertFalse(OfferedUntil(scn, VirtualTableScenario.DS, scn.GetDSCard("droid"), "Stack", scn::AwaitingLSControlPhaseActions));
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("droid"));
    }

    @Test
    public void SwarmingVultureDroidIsImmuneToShortRangeFighters() {
        var scn = Space();
        scn.MoveCardsToLocation(scn.GetDSCard("dantooine"), scn.GetDSCard("tie"));
        assertTrue(ImmuneTo(scn, scn.GetDSCard("droid"), "Short Range Fighters"));
        assertFalse(ImmuneTo(scn, scn.GetDSCard("tie"), "Short Range Fighters"));
    }

    private boolean ImmuneTo(VirtualTableScenario scn, PhysicalCardImpl card, String title) {
        return scn.game().getModifiersQuerying().isImmuneToCardTitle(scn.gameState(), card, title);
    }

    private void Settle(VirtualTableScenario scn) {
        for (int i = 0; i < 60 && !scn.GetAwaitingDecision(scn.GetDecidingPlayer()).getText().contains("ction or Pass")
                && !scn.GetAwaitingDecision(scn.GetDecidingPlayer()).getText().contains("segment action"); i++) Step(scn);
    }

    private boolean OfferedUntil(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text, BooleanSupplier end) {
        for (int i = 0; i < 100 && !end.getAsBoolean(); i++) {
            if (Offered(scn, player, card, text)) return true;
            Step(scn);
        }
        assertTrue(end.getAsBoolean());
        return false;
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
}
