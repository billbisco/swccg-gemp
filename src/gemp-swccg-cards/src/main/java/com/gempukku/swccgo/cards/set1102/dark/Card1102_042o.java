package com.gempukku.swccgo.cards.set1102.dark;

import com.gempukku.swccgo.cards.ForfeitedAtEndOfBattle;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.actions.RequiredGameTextTriggerAction;
import com.gempukku.swccgo.logic.timing.EffectResult;

import java.time.LocalDate;
import java.util.List;

/**
 * Title: Molator (V)
 * Text state: o (Original Virtual Set 2 slip (by 4 February 2003); docs/legacy-versions.md "Text states")
 * <p>
 * Only characters present are kept; they are forfeited (for 0) at end of battle instead of lost.
 */
public class Card1102_042o extends Card1102_042 {
    public Card1102_042o() {
        super();
        setGameText("Deploy on table. Your characters present about to be lost during battle (before the damage segment) remain in play and must be forfeited (for 0) at end of battle. Characters of ability < 5 are immune to Goo Nee Tay. [Immune to Alter]");
        setTextState(new TextState("1102_42", "Printed",
                "Original Virtual Set 2 slip (by 4 February 2003)",
                LocalDate.of(2003, 2, 4), LocalDate.of(2006, 12, 4)));
    }

    @Override
    protected List<RequiredGameTextTriggerAction> getGameTextRequiredAfterTriggers(SwccgGame game, final EffectResult effectResult, final PhysicalCard self, final int gameTextSourceCardId) {
        return ForfeitedAtEndOfBattle.actions(game, effectResult, self, gameTextSourceCardId);
    }
}
