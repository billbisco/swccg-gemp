package com.gempukku.swccgo.cards.set1.dark;

import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.actions.PlayInterruptAction;

import java.time.LocalDate;
import java.util.List;

/**
 * Set: Premiere
 * Title: Precise Attack
 * Text state: o (as printed, December 1995; docs/legacy-versions.md "Text states")
 * <p>
 * Text from the wiki article [[Precise Attack]] and its image (Premiere-D-preciseattack-decipher-archive.gif);
 * superseded by the Players Committee Advanced Rulebook 1.7.1, Appendix A (6 July 2007; the errata can be older). As
 * printed, the battle must be at a site; the errata allows any battle (e.g. vehicles at a cloud sector). Otherwise
 * this state plays as the bare card (Card1_265).
 */
public class Card1_265o extends Card1_265 {
    public Card1_265o() {
        super();
        setGameText("During a battle at any site, target one character or vehicle by combining the destiny draws of two or more of your weapons at same site.");
        setTextState(new TextState("1_265", "Printed", "Premiere (December 1995)",
                LocalDate.of(1995, 12, 1), LocalDate.of(2007, 7, 6)));
    }

    @Override
    protected List<PlayInterruptAction> getGameTextTopLevelActions(final String playerId, final SwccgGame game, final PhysicalCard self) {
        if (!GameConditions.isDuringBattleAt(game, Filters.site)) {
            return null;
        }
        return super.getGameTextTopLevelActions(playerId, game, self);
    }
}
