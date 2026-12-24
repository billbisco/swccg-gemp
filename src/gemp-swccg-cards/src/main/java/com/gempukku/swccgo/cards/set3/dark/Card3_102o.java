package com.gempukku.swccgo.cards.set3.dark;

import com.gempukku.swccgo.common.PlayCardOptionId;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;

import java.time.LocalDate;

/**
 * Set: Hoth
 * Title: Frozen Dinner
 * Text state: o (as printed; docs/legacy-versions.md "Text states")
 * <p>
 * As printed it deploys on "any character" alone at Wampa Cave, your own included. Decipher Glossary 2.0 (November
 * 1998) limited it to opponent's character (the current card, Card3_102).
 */
public class Card3_102o extends Card3_102 {
    public Card3_102o() {
        super();
        setGameText("Deploy on any character alone at Wampa Cave. Character is power = 0 and may not move. May be canceled if opponent has a lightsaber or total ability > 4 present. If character eaten by a creature, cumulatively adds 2 to ferocity.");
        setTextState(new TextState("3_102", "Printed",
                "Hoth printing (Decipher, November 1996)",
                LocalDate.of(1996, 11, 1), LocalDate.of(1998, 11, 1)));
    }

    @Override
    protected Filter getGameTextValidDeployTargetFilter(SwccgGame game, PhysicalCard self, PlayCardOptionId playCardOptionId, boolean asReact) {
        return Filters.and(Filters.character, Filters.alone, Filters.at(Filters.Wampa_Cave));
    }
}
