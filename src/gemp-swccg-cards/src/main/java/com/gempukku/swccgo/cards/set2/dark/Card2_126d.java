package com.gempukku.swccgo.cards.set2.dark;

import com.gempukku.swccgo.common.GameTextActionId;
import com.gempukku.swccgo.common.PlayCardOptionId;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;

import java.time.LocalDate;

/**
 * Set: A New Hope
 * Title: Swilla Corey
 * Text state: d (Decipher Glossary Version 2.0, November 1998; docs/legacy-versions.md "Text states")
 * <p>
 * Once during each of your control phases, as the current text, but it still deploys on "any" non-thief, so also on
 * opponent's (Card2_126o explains how that plays). Decipher changed "any" to "your" only on its twin, Merc Sunlet.
 */
public class Card2_126d extends Card2_126 {
    public Card2_126d() {
        super();
        setGameText("Deploy on any non-thief to give that character thief skill. Once during each of your control phases, may target one device at same site. Draw destiny. If destiny < target's destiny number, it is stolen. OR Deploy on a weapon to prevent theft. (Immune to Alter.)");
        setTextState(new TextState("2_126", "D-E1",
                "Decipher Glossary Version 2.0, November 1998",
                LocalDate.of(1998, 11, 1), LocalDate.of(2013, 4, 16)));
    }

    /** "Any" non-thief, so it may also deploy on an opponent's character. */
    @Override
    protected Filter getGameTextValidDeployTargetFilter(SwccgGame game, PhysicalCard self, PlayCardOptionId playCardOptionId, boolean asReact) {
        if (playCardOptionId == PlayCardOptionId.PLAY_CARD_OPTION_1) {
            return Filters.and(Filters.character, Filters.not(Filters.thief));
        }
        return super.getGameTextValidDeployTargetFilter(game, self, playCardOptionId, asReact);
    }

    @Override
    protected boolean isControlPhaseUseAvailable(SwccgGame game, PhysicalCard self, String playerId, int gameTextSourceCardId, GameTextActionId gameTextActionId) {
        return super.isControlPhaseUseAvailable(game, self, playerId, gameTextSourceCardId, gameTextActionId)
                && Filters.your(self).accepts(game, self.getAttachedTo());
    }
}
