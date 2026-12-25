package com.gempukku.swccgo.cards.textstates;

import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import com.gempukku.swccgo.game.SwccgCardBlueprint;
import com.gempukku.swccgo.logic.GameUtils;

import java.time.LocalDate;
import java.util.List;
import java.util.function.BooleanSupplier;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

/** Test helper: plays a table on by the default answer to each decision, until an action is offered or an end is reached. */
public final class TableStepper {
    private TableStepper() {
    }

    /** Checks the text-state information of a card. */
    public static void assertTextState(SwccgCardBlueprint card, String currentId, String label, LocalDate printedOn, LocalDate supersededOn) {
        TextState state = card.getTextState();
        assertNotNull(state);
        assertEquals(currentId, state.currentId());
        assertEquals(label, state.label());
        assertEquals(printedOn, state.printedOn());
        assertEquals(supersededOn, state.supersededOn());
        assertTrue(GameUtils.getFullName(card).endsWith("[" + label + "]"));
    }

    /** Answers the pending decision: draw destiny, activate, pay from Reserve Deck, forfeit what must be, else pass. */
    public static void step(VirtualTableScenario scn) {
        String decider = scn.GetDecidingPlayer();
        String prompt = scn.GetAwaitingDecision(decider).getText();
        boolean dark = decider.equals(VirtualTableScenario.DS);
        var params = scn.GetAwaitingDecisionParams(decider);
        if (prompt.contains("battle destiny?")) scn.PlayerChooseYes(decider);
        else if (prompt.startsWith("Choose Activate action") && dark) scn.DSActivateMaxForceAndPass();
        else if (prompt.startsWith("Choose Activate action")) scn.LSActivateMaxForceAndPass();
        else if (prompt.contains("Required responses")) scn.PlayerDecided(decider, "0");
        else if (prompt.startsWith("Choose Force to lose or a card from battle") && dark) scn.DSPayBattleDamageFromReserveDeck();
        else if (prompt.startsWith("Choose Force to lose or a card from battle")) scn.LSPayBattleDamageFromReserveDeck();
        else if (prompt.startsWith("Choose Force to lose") && dark) scn.DSPayForceLossFromReserveDeck();
        else if (prompt.startsWith("Choose Force to lose")) scn.LSPayForceLossFromReserveDeck();
        else if (params.containsKey("results")) scn.PlayerDecided(decider, "0");
        else if (params.containsKey("cardId") && params.containsKey("min") && !scn.GetADParam(decider, "min")[0].equals("0")) {
            var selectable = params.get("selectable");
            int first = selectable == null ? 0 : List.of(selectable).indexOf("true");
            scn.PlayerDecided(decider, scn.GetADParam(decider, "cardId")[first]);
        }
        else scn.PlayerPass(decider);
    }

    /** Is this action of this card offered to the player right now? */
    public static boolean offered(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        var decision = scn.GetAwaitingDecision(player);
        return decision != null && decision.getDecisionParameters().containsKey("actionId") && scn.ActionAvailable(player, card, text);
    }

    /** Plays on until the end is reached; was the action offered on the way? Stops as soon as it is. */
    public static boolean offeredUntil(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text, BooleanSupplier end) {
        for (int i = 0; i < 150 && !end.getAsBoolean(); ++i) {
            if (offered(scn, player, card, text))
                return true;
            step(scn);
        }
        assertTrue("The table did not get to the end of the check", end.getAsBoolean());
        return false;
    }
}
