package com.gempukku.swccgo.cards;

import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import com.gempukku.swccgo.game.SwccgCardBlueprint;
import com.gempukku.swccgo.game.SwccgCardBlueprintLibrary;
import com.gempukku.swccgo.logic.GameUtils;
import com.gempukku.swccgo.logic.modifiers.querying.ModifiersQuerying;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.function.BooleanSupplier;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

/**
 * Shared steps of the tests for older texts (text states) of Virtual Modern cards. A test plays the older text and,
 * where the difference matters, the bare card in the same position.
 */
public abstract class ModernTextStateSupport {
    protected static final String DS = VirtualTableScenario.DS;
    protected static final String LS = VirtualTableScenario.LS;
    protected static final double E = VirtualTableScenario.epsilon;
    protected static final SwccgCardBlueprintLibrary LIBRARY = new SwccgCardBlueprintLibrary();

    /** A list of "name=blueprintId" as deck cards. */
    protected static HashMap<String, String> cards(String... entries) {
        var map = new HashMap<String, String>();
        for (String entry : entries) map.put(entry.split("=")[0], entry.split("=")[1]);
        return map;
    }

    protected static VirtualTableScenario table(HashMap<String, String> light, HashMap<String, String> dark) {
        return table(light, dark, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation, StartingSetup.NoLSShields, StartingSetup.NoDSShields);
    }

    protected static VirtualTableScenario table(HashMap<String, String> light, HashMap<String, String> dark,
            StartingSetup lightStart, StartingSetup darkStart, StartingSetup lightOutside, StartingSetup darkOutside) {
        var scn = new VirtualTableScenario(light, dark, 30, 30, lightStart, darkStart,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts, lightOutside, darkOutside, VirtualTableScenario.Open);
        scn.StartGame();
        return scn;
    }

    /** Cards outside the deck (objectives brought in by the test, not used for setup). */
    protected static StartingSetup outside(String... entries) {
        return new StartingSetup() {
            @Override
            public HashMap<String, String> Cards() { return cards(entries); }

            @Override
            public void Setup(VirtualTableScenario scn) { }
        };
    }

    /** The state is the bare card with exactly this text and label, and has these icons. */
    protected static SwccgCardBlueprint identity(String id, String label, String text, Icon... icons) {
        var state = LIBRARY.getSwccgoCardBlueprint(id);
        var bare = LIBRARY.getSwccgoCardBlueprint(state.getTextState().currentId());
        assertEquals(id.replaceAll("o\\d?", ""), state.getTextState().currentId());
        assertEquals(label, state.getTextState().label());
        assertTrue(state.getTextState().printedOn().isBefore(state.getTextState().supersededOn()));
        assertTrue(GameUtils.getFullName(state).endsWith(" [" + label + "]"));
        assertEquals(bare.getTitle(), state.getTitle());
        assertEquals(bare.hasVirtualSuffix(), state.hasVirtualSuffix());
        assertEquals(bare.getDestiny(), state.getDestiny());
        if (text != null) {
            assertEquals(text, state.getGameText());
            assertNotEquals(text, bare.getGameText());
        }
        var allowed = new ArrayList<>(List.of(icons));
        for (Icon icon : Icon.values()) assertEquals(icon.toString(), allowed.contains(icon), state.hasIcon(icon));
        return state;
    }

    protected static void characterStats(SwccgCardBlueprint card, float deploy, float power, float ability, float forfeit) {
        assertEquals(deploy, card.getDeployCost(), E);
        assertEquals(power, card.getPower(), E);
        assertEquals(ability, card.getAbility(), E);
        assertEquals(forfeit, card.getForfeit(), E);
    }

    protected static ModifiersQuerying querying(VirtualTableScenario scn) { return scn.game().getModifiersQuerying(); }

    protected static float immunity(VirtualTableScenario scn, PhysicalCardImpl card) {
        return querying(scn).getImmunityToAttritionLessThan(scn.gameState(), card);
    }

    protected static float drain(VirtualTableScenario scn, PhysicalCardImpl location, String player) {
        return querying(scn).getForceDrainAmount(scn.gameState(), location, player);
    }

    protected static float deployCost(VirtualTableScenario scn, PhysicalCardImpl card, PhysicalCardImpl target) {
        return querying(scn).getDeployCost(scn.gameState(), card, card, target, false, null, false, 0, null, false);
    }

    protected static boolean mayChoose(VirtualTableScenario scn, String player, PhysicalCardImpl card) {
        return DeckSearchChoices.mayChoose(scn, player, card);
    }

    protected static void choose(VirtualTableScenario scn, String player, PhysicalCardImpl card) {
        if (player.equals(LS)) scn.LSChooseCard(card);
        else scn.DSChooseCard(card);
    }

    /** Goes on until the player may choose this card, and chooses it. */
    protected static void pick(VirtualTableScenario scn, String player, PhysicalCardImpl card) {
        for (int i = 0; i < 60 && !mayChoose(scn, player, card); i++) step(scn);
        assertTrue(mayChoose(scn, player, card));
        choose(scn, player, card);
    }

    protected static boolean offered(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        var decision = scn.GetAwaitingDecision(player);
        return decision != null && decision.getDecisionParameters().containsKey("actionId") && scn.ActionAvailable(player, card, text);
    }

    protected static boolean offeredUntil(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text, BooleanSupplier end) {
        for (int i = 0; i < 300 && !end.getAsBoolean(); i++) {
            if (offered(scn, player, card, text)) return true;
            step(scn);
        }
        assertTrue(end.getAsBoolean());
        return false;
    }

    protected static void passUntil(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        assertTrue(offeredUntil(scn, player, card, text, () -> offered(scn, player, card, text)) || offered(scn, player, card, text));
    }

    protected static void use(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        if (player.equals(LS)) scn.LSUseCardAction(card, text);
        else scn.DSUseCardAction(card, text);
    }

    protected static void stepUntil(VirtualTableScenario scn, BooleanSupplier reached) {
        for (int i = 0; i < 400 && !reached.getAsBoolean(); i++) step(scn);
        assertTrue(reached.getAsBoolean());
    }

    /** On to this player's own action in this phase of their (next) turn. */
    protected static void stepTo(VirtualTableScenario scn, String player, Phase phase) {
        stepUntil(scn, () -> scn.GetCurrentPlayer().equals(player) && scn.GetCurrentPhase() == phase
                && player.equals(scn.GetDecidingPlayer()) && scn.DecisionAvailable(player, " action or Pass"));
    }

    protected static void settle(VirtualTableScenario scn) {
        for (int i = 0; i < 80 && !scn.GetAwaitingDecision(scn.GetDecidingPlayer()).getText().contains("ction or Pass")
                && !scn.GetAwaitingDecision(scn.GetDecidingPlayer()).getText().contains("segment action"); i++) step(scn);
    }

    /** The highest battle destiny total this player reaches before the damage segment. */
    protected static int battleDestiny(VirtualTableScenario scn, String player) {
        int best = 0;
        for (int i = 0; i < 80 && scn.IsActiveBattle() && !scn.IsReachedDamageSegment(); i++) {
            step(scn);
            if (scn.IsActiveBattle()) best = Math.max(best, player.equals(LS) ? scn.GetLSTotalDestiny() : scn.GetDSTotalDestiny());
        }
        return best;
    }

    /** Answers the current decision in the plainest way: draw destinies, pay from Reserve Deck, otherwise pass. */
    protected static void step(VirtualTableScenario scn) {
        String decider = scn.GetDecidingPlayer();
        String prompt = scn.GetAwaitingDecision(decider).getText();
        var parameters = scn.GetAwaitingDecisionParams(decider);
        boolean dark = decider.equals(DS);
        if (prompt.contains("battle destiny?") || prompt.contains("still want to forfeit")) scn.PlayerChooseYes(decider);
        else if (prompt.startsWith("Choose Activate action") && dark) scn.DSActivateMaxForceAndPass();
        else if (prompt.startsWith("Choose Activate action")) scn.LSActivateMaxForceAndPass();
        else if (prompt.contains("Required responses")) scn.PlayerDecided(decider, "0");
        else if (prompt.startsWith("Choose Force to lose or a card from battle") && dark) scn.DSPayBattleDamageFromReserveDeck();
        else if (prompt.startsWith("Choose Force to lose or a card from battle")) scn.LSPayBattleDamageFromReserveDeck();
        else if (prompt.startsWith("Choose Force to lose") && dark) scn.DSPayForceLossFromReserveDeck();
        else if (prompt.startsWith("Choose Force to lose")) scn.LSPayForceLossFromReserveDeck();
        else if (parameters.containsKey("results")) scn.PlayerDecided(decider, "0");
        else if (parameters.containsKey("cardId") && !prompt.contains("if desired")
                && (prompt.startsWith("Choose a card from battle to forfeit") || prompt.startsWith("Choose card to put on Lost Pile")
                || parameters.containsKey("min") && !parameters.get("min")[0].equals("0"))) {
            var selectable = parameters.get("selectable");
            int first = selectable == null ? 0 : List.of(selectable).indexOf("true");
            scn.PlayerDecided(decider, parameters.get("cardId")[first]);
        }
        else scn.PlayerPass(decider);
    }

    protected static void refuse(boolean offered) { assertFalse(offered); }
}
