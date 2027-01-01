package com.gempukku.swccgo.cards.set2.dark;

import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.common.PlayCardOptionId;
import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.common.GameTextActionId;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;

import java.time.LocalDate;

/**
 * Set: A New Hope
 * Title: Swilla Corey
 * Text state: o (as printed, 1996; docs/legacy-versions.md "Text states")
 * <p>
 * Printed text from wiki.swccg.com [[Swilla Corey]] (Decipher archive scan); superseded by the Players Committee errata, wiki [[Swilla Corey (PC Errata)]] (Advanced Rulebook Appendix A), which reads "Once during each of your control phases".
 * Printed "During your control phase, may" had no per-phase limit (Bill, 12 Nov 2026: nothing in the Premiere / A New
 * Hope rules limited it; the limit came only with the Glossary 2.0 errata), so this state may use the action any
 * number of times in each of your control phases, each use paying its costs. It overrides only that limit; all other
 * behaviour is the bare card's (Card2_126).
 * Printed "Deploy on any non-thief" is either player's: the rule about opponent's characters is for weapons and devices
 * only, and Effects "deploy according to their game text" (Decipher Rulebook 2.0; as Rycar Ryjerd, Card1_063o). On
 * opponent's character it only gives thief skill: you have no use of opponent's character to steal with.
 * The errata: Decipher Glossary, Version 2.0 (November 1998).
 */
public class Card2_126o extends Card2_126 {
    public Card2_126o() {
        super();
        setGameText("Deploy on any non-thief to give that character thief skill. During your control phase, may target one device at same site. Draw destiny. If destiny < target's destiny number, it is 'stolen.' OR Deploy on a weapon to prevent theft. (Immune to Alter.)");
        setTextState(new TextState("2_126", "Printed",
                "A New Hope printing (Decipher, July 1996)",
                LocalDate.of(1996, 7, 1), LocalDate.of(1998, 11, 1)));
    }

    /** As printed: "any" non-thief, so it may also deploy on an opponent's character. */
    @Override
    protected Filter getGameTextValidDeployTargetFilter(SwccgGame game, PhysicalCard self, PlayCardOptionId playCardOptionId, boolean asReact) {
        if (playCardOptionId == PlayCardOptionId.PLAY_CARD_OPTION_1) {
            return Filters.and(Filters.character, Filters.not(Filters.thief));
        }
        return super.getGameTextValidDeployTargetFilter(game, self, playCardOptionId, asReact);
    }

    @Override
    protected boolean isControlPhaseUseAvailable(SwccgGame game, PhysicalCard self, String playerId, int gameTextSourceCardId, GameTextActionId gameTextActionId) {
        return GameConditions.isDuringYourPhaseNoLimit(game, self, playerId, gameTextActionId, Phase.CONTROL)
                && Filters.your(self).accepts(game, self.getAttachedTo());
    }

    @Override
    protected void appendControlPhaseUsageLimit(TopLevelGameTextAction action) {
        // Printed text: no "once during each of your control phases" limit.
    }
}
