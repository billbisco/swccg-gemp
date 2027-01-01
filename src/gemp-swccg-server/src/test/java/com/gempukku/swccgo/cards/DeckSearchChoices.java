package com.gempukku.swccgo.cards;

import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;

/** Deck and pile searches show every card; this tells the cards that may be chosen from those that are only shown. */
public final class DeckSearchChoices {
    private DeckSearchChoices() {
    }

    /** True if the player is choosing cards now and may choose this card (or another copy of it). */
    public static boolean mayChoose(VirtualTableScenario scn, String player, PhysicalCardImpl card) {
        var decision = scn.GetAwaitingDecision(player);
        if (decision == null || decision.getDecisionParameters().get("cardId") == null) {
            return false;
        }
        String[] ids = decision.getDecisionParameters().get("cardId");
        String[] blueprints = decision.getDecisionParameters().get("blueprintId");
        String[] selectable = decision.getDecisionParameters().get("selectable");
        for (int i = 0; i < ids.length; i++) {
            boolean sameCard = blueprints == null
                    ? ids[i].equals(String.valueOf(card.getCardId()))
                    : blueprints[i].equals(card.getBlueprintId(true));
            if (sameCard && (selectable == null || Boolean.parseBoolean(selectable[i]))) {
                return true;
            }
        }
        return false;
    }
}
