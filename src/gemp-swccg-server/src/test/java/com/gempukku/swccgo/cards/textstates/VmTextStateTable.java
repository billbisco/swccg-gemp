package com.gempukku.swccgo.cards.textstates;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import com.gempukku.swccgo.game.SwccgCardBlueprint;
import com.gempukku.swccgo.logic.GameUtils;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.function.Consumer;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/** Shared table and step helpers of the Virtual Modern text-state tests (Card_*_TextStates_Tests, sets 208 to 211). */
public final class VmTextStateTable {
    public static final String LS = VirtualTableScenario.LS;
    public static final String DS = VirtualTableScenario.DS;

    private VmTextStateTable() {
    }

    /** "name=id name=id ..." */
    private static HashMap<String, String> cards(String cards) {
        HashMap<String, String> result = new HashMap<>();
        for (String card : cards.trim().split("\\s+")) {
            if (!card.isEmpty())
                result.put(card.split("=")[0], card.split("=")[1]);
        }
        return result;
    }

    public static StartingSetup setup(String cards, Consumer<VirtualTableScenario> choices) {
        return new StartingSetup() {
            @Override
            public HashMap<String, String> Cards() {
                return cards(cards);
            }

            @Override
            public void Setup(VirtualTableScenario scn) {
                choices.accept(scn);
            }
        };
    }

    /** A table of an Anything Goes game (the only format of text states), before the start of the game. */
    public static VirtualTableScenario table(String light, String dark, StartingSetup lightStart, StartingSetup darkStart) {
        return new VirtualTableScenario(cards(light), cards(dark), 30, 30, lightStart, darkStart,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, "anything_goes");
    }

    /** The default starting locations, game started. */
    public static VirtualTableScenario start(String light, String dark) {
        var scn = table(light, dark, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation);
        scn.StartGame();
        return scn;
    }

    /** Label, date and game text of a text state, and that the bare card is not one. */
    public static void assertState(SwccgCardBlueprint state, String currentId, String label, LocalDate printedOn, String gameText) {
        TextState info = state.getTextState();
        assertEquals(currentId, info.currentId());
        assertEquals(label, info.label());
        assertEquals(printedOn, info.printedOn());
        assertTrue(GameUtils.getFullName(state).endsWith(" [" + label + "]"));
        assertEquals(gameText, state.getGameText());
    }

    public static boolean offered(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        var decision = scn.GetAwaitingDecision(player);
        return decision != null && decision.getDecisionParameters().containsKey("actionId") && scn.ActionAvailable(player, card, text);
    }

    /**
     * Answers the pending decision in the simplest way: passes, says yes, draws battle destiny, pays from Reserve Deck,
     * and takes the first choice where one must be made.
     */
    public static void step(VirtualTableScenario scn) {
        String decider = scn.GetDecidingPlayer();
        var decision = scn.GetAwaitingDecision(decider);
        String prompt = decision.getText();
        var params = decision.getDecisionParameters();
        boolean dark = decider.equals(DS);
        try {
            if (prompt.startsWith("Choose Activate action") && dark) scn.DSActivateMaxForceAndPass();
            else if (prompt.startsWith("Choose Activate action")) scn.LSActivateMaxForceAndPass();
            else if (prompt.contains("Required responses")) scn.PlayerDecided(decider, "0");
            else if (prompt.startsWith("Choose Force to lose or a card from battle") && dark) scn.DSPayBattleDamageFromReserveDeck();
            else if (prompt.startsWith("Choose Force to lose or a card from battle")) scn.LSPayBattleDamageFromReserveDeck();
            else if (prompt.startsWith("Choose Force to lose") && dark) scn.DSPayForceLossFromReserveDeck();
            else if (prompt.startsWith("Choose Force to lose")) scn.LSPayForceLossFromReserveDeck();
            else if (params.containsKey("results")) {
                if (List.of(params.get("results")).contains("Yes")) scn.PlayerChooseYes(decider);
                else scn.PlayerDecided(decider, "0");
            }
            else if (params.containsKey("cardId") && !params.containsKey("actionId") && (!"0".equals(first(params.get("min"))) || prompt.contains("click 'Done' to cancel")) && !prompt.contains("if desired"))
                scn.PlayerDecided(decider, firstSelectable(params.get("cardId"), params.get("selectable")));
            else scn.PlayerPass(decider);
        } catch (RuntimeException e) {
            throw new RuntimeException("Not answered: " + prompt + " " + params.keySet() + " min " + first(params.get("min")), e);
        }
    }

    private static String first(String[] values) {
        return values == null || values.length == 0 ? "" : values[0];
    }

    private static String firstSelectable(String[] ids, String[] selectable) {
        for (int i = 0; i < ids.length; i++) {
            if (selectable == null || Boolean.parseBoolean(selectable[i]))
                return ids[i];
        }
        return "";
    }

    /** Steps through the responses to the card just played until the card's action is offered to the player. */
    public static boolean responds(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        for (int i = 0; i < 12 && !offered(scn, player, card, text); i++) {
            if (scn.GetAwaitingDecision(scn.GetDecidingPlayer()).getText().matches("Choose .*action.* or Pass"))
                return false;
            step(scn);
        }
        return offered(scn, player, card, text);
    }

    /** Named cards may have been activated or drawn: puts them back in their owner's Reserve Deck, at the bottom. */
    public static void inReserveDeck(VirtualTableScenario scn, PhysicalCardImpl... cards) {
        scn.MoveCardsToBottomOfOwnReserveDeck(cards);
    }

    public static void stepTo(VirtualTableScenario scn, String player, Phase phase) {
        for (int i = 0; i < 300 && !(scn.GetCurrentPlayer().equals(player) && scn.GetCurrentPhase() == phase
                && player.equals(scn.GetDecidingPlayer()) && scn.DecisionAvailable(player, " action or Pass")); i++)
            step(scn);
        assertEquals(player, scn.GetCurrentPlayer());
        assertEquals(phase, scn.GetCurrentPhase());
    }

    /** Steps until the card's action is offered to the player (at most 60 decisions), and says whether it was. */
    public static boolean passUntil(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        for (int i = 0; i < 60 && !offered(scn, player, card, text); i++) {
            String decider = scn.GetDecidingPlayer();
            if (scn.DecisionAvailable(decider, " action or Pass") && !scn.IsActiveBattle() && i > 0)
                return false;
            step(scn);
        }
        return offered(scn, player, card, text);
    }

    public static void finishBattle(VirtualTableScenario scn) {
        for (int i = 0; i < 120 && scn.IsActiveBattle(); i++)
            step(scn);
        assertTrue(!scn.IsActiveBattle());
    }

    public static float immunity(VirtualTableScenario scn, PhysicalCard card) {
        return scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), card);
    }

    public static boolean inLostPile(PhysicalCard card) {
        return card.getZone() == Zone.LOST_PILE || card.getZone() == Zone.TOP_OF_LOST_PILE;
    }
}
