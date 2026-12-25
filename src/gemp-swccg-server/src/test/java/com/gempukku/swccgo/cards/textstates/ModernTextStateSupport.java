package com.gempukku.swccgo.cards.textstates;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import com.gempukku.swccgo.game.SwccgCardBlueprint;
import com.gempukku.swccgo.logic.decisions.AwaitingDecisionType;
import com.gempukku.swccgo.logic.modifiers.CancelsGameTextOnSideOfLocationModifier;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.function.BooleanSupplier;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/** Shared steps for the tests of older Virtual Modern texts (docs/legacy-versions.md, "Text states"). */
public final class ModernTextStateSupport {
    public static final String LS = VirtualTableScenario.LS;
    public static final String DS = VirtualTableScenario.DS;

    private ModernTextStateSupport() {
    }

    /** Deck contents from name/id pairs: cards("rey", "204_9", "finn", "204_6"). */
    public static HashMap<String, String> cards(String... namesAndIds) {
        HashMap<String, String> cards = new HashMap<>();
        for (int i = 0; i < namesAndIds.length; i += 2)
            cards.put(namesAndIds[i], namesAndIds[i + 1]);
        return cards;
    }

    public static VirtualTableScenario table(HashMap<String, String> light, HashMap<String, String> dark, StartingSetup lightStart, StartingSetup darkStart) {
        return new VirtualTableScenario(light, dark, 30, 30, lightStart, darkStart,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, "anything_goes");
    }

    /** The cards without a started game, to look at their printed values. */
    public static VirtualTableScenario unstarted(HashMap<String, String> light, HashMap<String, String> dark) {
        return table(light, dark, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation);
    }

    /** A started game at the default ground locations. */
    public static VirtualTableScenario started(HashMap<String, String> light, HashMap<String, String> dark) {
        var scn = table(light, dark, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation);
        scn.StartGame();
        return scn;
    }

    /** The text state's metadata and its exact game text (null for a location, whose two sides are compared apart). */
    public static void assertTextState(SwccgCardBlueprint card, String currentId, String label, LocalDate printedOn, String gameText) {
        TextState state = card.getTextState();
        assertEquals(currentId, state.currentId());
        assertEquals(label, state.label());
        assertEquals(printedOn, state.printedOn());
        if (gameText != null)
            assertEquals(gameText, card.getGameText());
    }

    /** Answers the pending decision with the least consequence and goes on (never uses an optional action). */
    public static void step(VirtualTableScenario scn) {
        String decider = scn.GetDecidingPlayer();
        var decision = scn.GetAwaitingDecision(decider);
        String prompt = decision.getText();
        boolean dark = decider.equals(DS);
        if (prompt.contains("battle destiny?")) scn.PlayerChooseYes(decider);
        else if (prompt.startsWith("Choose Activate action")) {
            // -1: all Force was activated before
            if ((dark ? scn.DSActivateMaxForceAndPass() : scn.LSActivateMaxForceAndPass()) == -1)
                scn.PlayerPass(decider);
        }
        else if (prompt.contains("Required responses")) scn.PlayerDecided(decider, "0");
        else if (prompt.startsWith("Choose Force to lose or a card from battle") && dark) scn.DSPayBattleDamageFromReserveDeck();
        else if (prompt.startsWith("Choose Force to lose or a card from battle")) scn.LSPayBattleDamageFromReserveDeck();
        else if (prompt.startsWith("Choose Force to lose") && dark) scn.DSPayForceLossFromReserveDeck();
        else if (prompt.startsWith("Choose Force to lose")) scn.LSPayForceLossFromReserveDeck();
        else if (prompt.startsWith("Choose a card from battle to forfeit") && !prompt.contains("if desired"))
            scn.PlayerDecided(decider, scn.GetADParamAsList(decider, "cardId").getFirst());
        else if (decision.getDecisionType() == AwaitingDecisionType.MULTIPLE_CHOICE) scn.PlayerDecided(decider, "0");
        else if (decision.getDecisionType() == AwaitingDecisionType.CARD_SELECTION && !scn.GetADParamAsList(decider, "min").getFirst().equals("0"))
            scn.PlayerDecided(decider, scn.GetADParamAsList(decider, "cardId").getFirst());
        else if (decision.getDecisionType() == AwaitingDecisionType.ARBITRARY_CARDS && !scn.GetADParamAsList(decider, "min").getFirst().equals("0"))
            scn.PlayerDecided(decider, scn.GetADParamAsList(decider, "cardId").get(scn.GetADParamAsList(decider, "selectable").indexOf("true")));
        else scn.PlayerPass(decider);
    }

    public static boolean offered(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        var decision = scn.GetAwaitingDecision(player);
        return decision != null && decision.getDecisionParameters().containsKey("actionId") && scn.ActionAvailable(player, card, text);
    }

    /** Goes on until the action is offered; it must be offered. */
    public static void passUntil(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        for (int i = 0; i < 60 && !offered(scn, player, card, text); i++)
            step(scn);
        assertTrue(text + " is offered", offered(scn, player, card, text));
    }

    /** True if the action is offered before the end is reached. */
    public static boolean offeredUntil(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text, BooleanSupplier end) {
        for (int i = 0; i < 80 && !end.getAsBoolean(); i++) {
            if (offered(scn, player, card, text))
                return true;
            step(scn);
        }
        assertTrue("the end was reached", end.getAsBoolean());
        return false;
    }

    /** Goes on to the next phase or battle segment decision. */
    public static void settle(VirtualTableScenario scn) {
        for (int i = 0; i < 80 && !atAction(scn); i++)
            step(scn);
        assertTrue(atAction(scn));
    }

    private static boolean atAction(VirtualTableScenario scn) {
        String text = scn.GetAwaitingDecision(scn.GetDecidingPlayer()).getText();
        return text.contains("ction or Pass") || text.contains("segment action");
    }

    /** Goes on to the player's next decision of that phase. */
    public static void stepTo(VirtualTableScenario scn, String player, Phase phase) {
        for (int i = 0; i < 400 && !(scn.GetCurrentPlayer().equals(player) && scn.GetCurrentPhase() == phase
                && player.equals(scn.GetDecidingPlayer()) && scn.DecisionAvailable(player, " action or Pass")); i++)
            step(scn);
        assertEquals("last decision: " + scn.GetAwaitingDecision(scn.GetDecidingPlayer()).getText(), player, scn.GetCurrentPlayer());
        assertEquals(phase, scn.GetCurrentPhase());
    }

    /** The player's next turn, in that phase, with at least that much Force to use. */
    public static void ready(VirtualTableScenario scn, String player, int force, Phase phase) {
        for (int i = 0; i < 400 && !(scn.GetCurrentPlayer().equals(player) && scn.GetCurrentPhase() == Phase.ACTIVATE && player.equals(scn.GetDecidingPlayer())); i++)
            step(scn);
        scn.ActivateForceCheat(player, force);
        stepTo(scn, player, phase);
    }

    /** Goes on until the player may choose this card, and chooses it. */
    public static void choose(VirtualTableScenario scn, String player, PhysicalCardImpl card) {
        for (int i = 0; i < 40 && !mayChoose(scn, player, card); i++)
            step(scn);
        if (player.equals(DS)) scn.DSChooseCard(card);
        else scn.LSChooseCard(card);
    }

    /** May the player choose this card in the pending choice (on table, in hand or from a card pile)? */
    public static boolean mayChoose(VirtualTableScenario scn, String player, PhysicalCardImpl card) {
        var decision = scn.GetAwaitingDecision(player);
        if (decision == null || (decision.getDecisionType() != AwaitingDecisionType.CARD_SELECTION && decision.getDecisionType() != AwaitingDecisionType.ARBITRARY_CARDS))
            return false;
        if (decision.getDecisionType() == AwaitingDecisionType.CARD_SELECTION)
            return scn.GetADParamAsList(player, "cardId").contains(String.valueOf(card.getCardId()));
        var shown = scn.GetADParamAsList(player, "blueprintId");
        var selectable = scn.GetADParamAsList(player, "selectable");
        for (int i = 0; i < shown.size(); i++)
            if (shown.get(i).equals(card.getBlueprintId(true)) && (selectable == null || selectable.get(i).equals("true")))
                return true;
        return false;
    }

    /** Cancels the game text on one side of the location, as some locations and Effects do. */
    public static void cancelSide(VirtualTableScenario scn, PhysicalCardImpl location, String sideOfPlayer) {
        scn.ApplyAdHocModifier(new CancelsGameTextOnSideOfLocationModifier(location, location, sideOfPlayer));
    }

    /** Force drains at the location and pays for it; returns the size of the drain. */
    public static int drain(VirtualTableScenario scn, String player, PhysicalCardImpl location) {
        if (player.equals(DS)) scn.DSForceDrainAt(location);
        else scn.LSForceDrainAt(location);
        scn.PassResponses("FORCE_DRAIN_INITIATED");
        int amount = scn.GetForceDrainTotal();
        for (int i = 0; i < 60 && scn.IsActiveForceDrain(); i++)
            step(scn);
        return amount;
    }

    /** The battle reached its damage segment or is over. */
    public static boolean battleDecided(VirtualTableScenario scn) {
        return !scn.IsActiveBattle() || scn.IsReachedDamageSegment();
    }

    /** Battle at the location, to the initiating player's first weapons segment action. */
    public static void battle(VirtualTableScenario scn, String player, PhysicalCardImpl location) {
        ready(scn, player, 4, Phase.BATTLE);
        scn.InitiateBattle(player, location);
    }
}
