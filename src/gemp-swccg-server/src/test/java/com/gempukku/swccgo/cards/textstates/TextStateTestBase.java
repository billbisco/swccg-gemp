package com.gempukku.swccgo.cards.textstates;

import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import com.gempukku.swccgo.logic.GameUtils;
import com.gempukku.swccgo.logic.decisions.ActionSelectionDecision;
import com.gempukku.swccgo.logic.decisions.AwaitingDecisionType;
import com.gempukku.swccgo.logic.decisions.CardActionSelectionDecision;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import java.util.function.BooleanSupplier;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/** Helpers for tests of older text states (docs/legacy-versions.md "Text states"), each played beside the bare card. */
public abstract class TextStateTestBase {
    protected static VirtualTableScenario table(Map<String, String> light, Map<String, String> dark, StartingSetup lightLocation, StartingSetup darkLocation) {
        return new VirtualTableScenario(new HashMap<>(light), new HashMap<>(dark), 20, 20, lightLocation, darkLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, "anything_goes");
    }

    protected static VirtualTableScenario ground(Map<String, String> light, Map<String, String> dark) {
        return table(light, dark, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation);
    }

    protected static VirtualTableScenario space(Map<String, String> light, Map<String, String> dark) {
        return table(light, dark, StartingSetup.DefaultLSSpaceSystem, StartingSetup.DefaultDSSpaceSystem);
    }

    protected static void assertTextState(PhysicalCardImpl card, String currentId, String label, String text, LocalDate printedOn, LocalDate supersededOn) {
        var blueprint = card.getBlueprint();
        assertEquals(text, blueprint.getGameText());
        TextState state = blueprint.getTextState();
        assertEquals(currentId, state.currentId());
        assertEquals(label, state.label());
        assertEquals(printedOn, state.printedOn());
        assertEquals(supersededOn, state.supersededOn());
        assertTrue(GameUtils.getFullName(blueprint).endsWith(" [" + label + "]"));
    }

    /** Light Side may use an action of this card now. */
    protected static boolean lightMay(VirtualTableScenario scn, PhysicalCardImpl card, String text) {
        return mayAct(scn, scn.LS, card, text);
    }

    /** Dark Side may use an action of this card now. */
    protected static boolean darkMay(VirtualTableScenario scn, PhysicalCardImpl card, String text) {
        return mayAct(scn, scn.DS, card, text);
    }

    private static boolean mayAct(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        var decision = scn.GetAwaitingDecision(player);
        return (decision instanceof CardActionSelectionDecision || decision instanceof ActionSelectionDecision)
                && scn.ActionAvailable(player, card, text);
    }

    protected static boolean lost(PhysicalCard card) {
        return card.getZone() == Zone.LOST_PILE || card.getZone() == Zone.TOP_OF_LOST_PILE;
    }

    /** Passes for whoever has to decide; a decision that cannot be passed is named in the failure. */
    protected static void pass(VirtualTableScenario scn) {
        String player = scn.GetDecidingPlayer();
        String decision = scn.DescribeDecision(player);
        try {
            scn.PlayerPass(player);
        } catch (RuntimeException e) {
            throw new AssertionError(player + " cannot pass: " + decision, e);
        }
    }

    /** Passes responses and answers "choose the next card" questions with the first card, until something else is asked. */
    protected static void settle(VirtualTableScenario scn) {
        for (int i = 0; i < 40 && scn.GetCurrentDecision() != null; ++i) {
            String player = scn.GetDecidingPlayer();
            var type = scn.GetCurrentDecision().getDecisionType();
            if (type == AwaitingDecisionType.CARD_SELECTION || type == AwaitingDecisionType.ARBITRARY_CARDS) {
                String[] cards = scn.GetADParam(player, "cardId");
                String[] selectable = scn.GetADParam(player, "selectable");
                int first = 0;
                while (selectable != null && !"true".equals(selectable[first])) {
                    first++;
                }
                scn.PlayerDecided(player, cards[first]);
            }
            else if (scn.GetCurrentDecision().getText().contains("to be performed first")
                    || (type == AwaitingDecisionType.ACTION_CHOICE && scn.GetCurrentDecision().getText().contains("Required responses"))) {
                scn.PlayerDecided(player, "0");
            }
            else if (scn.GetCurrentDecision().getText().toLowerCase().contains("response")) {
                pass(scn);
            }
            else {
                return;
            }
        }
    }

    /** Passes responses (either player) until the condition holds, or until something other than a response is asked. */
    protected static boolean passResponsesUntil(VirtualTableScenario scn, BooleanSupplier condition) {
        for (int i = 0; i < 60; ++i) {
            if (condition.getAsBoolean()) {
                return true;
            }
            if (scn.GetCurrentDecision() == null || !scn.GetCurrentDecision().getText().toLowerCase().contains("response")) {
                return false;
            }
            pass(scn);
        }
        return condition.getAsBoolean();
    }
}
