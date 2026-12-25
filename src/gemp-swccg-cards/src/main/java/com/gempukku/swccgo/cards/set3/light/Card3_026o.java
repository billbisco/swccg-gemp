package com.gempukku.swccgo.cards.set3.light;

import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.common.GameTextActionId;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;

import java.time.LocalDate;

/**
 * Set: Hoth
 * Title: Wyron Serper
 * Text state: o (as printed, November 1996; docs/legacy-versions.md "Text states")
 * <p>
 * Text from swccg.com/wiki [[Wyron Serper]]; superseded by the Decipher Glossary Version 2.0 errata (November 1998).
 * As printed there is no "once during each of your control phases" limit (as 2_126o).
 */
public class Card3_026o extends Card3_026 {
    public Card3_026o() {
        super();
        setGameText("During your control phase, may glance at X cards randomly selected from opponent's hand, where X = number of [Dark Side Force] icons at same site. Also, when you are drawing destiny, any card with 'scan' in the title is destiny +2.");
        setTextState(new TextState("3_26", "Printed",
                "Hoth printing (Decipher, November 1996)",
                LocalDate.of(1996, 11, 1), LocalDate.of(1998, 11, 1)));
    }

    @Override
    protected boolean isPeekAvailable(SwccgGame game, PhysicalCard self, String playerId, int gameTextSourceCardId) {
        return GameConditions.isDuringYourPhaseNoLimit(game, self, playerId, GameTextActionId.OTHER_CARD_ACTION_DEFAULT, Phase.CONTROL);
    }

    @Override
    protected void appendPeekUsageLimit(TopLevelGameTextAction action) {
        // Printed text: no "once during each of your control phases" limit.
    }
}
