package com.gempukku.swccgo.cards.set3.dark;

import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.TriggerConditions;
import com.gempukku.swccgo.logic.timing.EffectResult;

import java.time.LocalDate;

/**
 * Mournful Roar as printed (Hoth): canceled only when Han is deployed or found.
 */
public class Card3_108o extends Card3_108 {
    public Card3_108o() {
        super();
        setGameText("Deploy on Chewie just after Han is lost or missing. Opponent cannot play Let The Wookiee Win or Wookiee Roar. Opponent must also lose 1 Force at end of every player's turn. Effect canceled if Han is deployed again or found.");
        setTextState(new TextState("3_108", "Printed",
                "Hoth printing (Decipher, November 1996)",
                LocalDate.of(1996, 11, 1), LocalDate.of(2013, 4, 16)));
    }

    @Override
    protected boolean isHanBack(SwccgGame game, EffectResult effectResult, PhysicalCard self) {
        return TriggerConditions.justDeployed(game, effectResult, Filters.Han)
                || TriggerConditions.missingCharacterFound(game, effectResult, Filters.Han);
    }
}
