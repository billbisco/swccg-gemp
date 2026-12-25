package com.gempukku.swccgo.cards.set3.dark;

import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import java.time.LocalDate;

/**
 * Set: Hoth
 * Title: Probe Droid
 * Text state: o (as printed, November 1996; docs/legacy-versions.md "Text states")
 * <p>
 * Text from the card scan, swccg.com/wiki [[Probe Droid]]; superseded by the Decipher Glossary Version 2.0 errata
 * (November 1998), which added "Once during each of your control phases".
 * As printed it may glance as often as you like in each of your control phases, as Swilla Corey (Card2_126o; Bill, 12 Nov
 * 2026). An action in a time frame is limited to once only where the text makes it singular, "typically by use of the word
 * 'one,' 'a' or 'an'" (Glossary 2.0, "one"); this one glances at X cards. Each glance is at newly chosen random cards.
 */
public class Card3_090o extends Card3_090 {
    public Card3_090o() {
        super();
        setGameText("May deploy only if a Star Destroyer on table. During your control phase, may glance at X cards randomly selected from opponent's hand, where X = number of [Light Side Force] icons at same site. May Force drain, initiate battle and be battled.");
        setTextState(new TextState("3_90", "Printed",
                "Hoth printing (Decipher, November 1996)",
                LocalDate.of(1996, 11, 1), LocalDate.of(1998, 11, 1)));
    }

    @Override
    protected boolean isPeekAvailable(SwccgGame game, PhysicalCard self, String playerId, int gameTextSourceCardId) {
        return GameConditions.isDuringYourPhaseNoLimit(game, self, playerId, null, Phase.CONTROL);
    }

    @Override
    protected void appendPeekUsageLimit(TopLevelGameTextAction action) {
        // As printed: no "once".
    }
}
