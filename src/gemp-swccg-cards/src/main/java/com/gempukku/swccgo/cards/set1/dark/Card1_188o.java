package com.gempukku.swccgo.cards.set1.dark;

import com.gempukku.swccgo.common.PlayCardOptionId;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;

import java.time.LocalDate;

/**
 * Set: Premiere
 * Title: MSE-6 'Mouse' Droid
 * Text state: o (as printed, December 1995; docs/legacy-versions.md "Text states")
 * <p>
 * Text from the wiki article [[MSE-6 'Mouse' Droid]] and its image (Premiere-D-mse6mousedroid-decipher-archive.gif); superseded by the Players Committee errata (upper bound: Advanced Rulebook 2023 Appendix A, 30 July 2023).
 * As printed, "any character targeted by an Utinni Effect" has no Kessel Run exception, and the droid deploys on that character, so it may also deploy aboard the starship or vehicle that character is aboard.
 * Otherwise this state plays as the bare card (Card1_188).
 */
public class Card1_188o extends Card1_188 {
    public Card1_188o() {
        super();
        setGameText("Deploy on any character targeted by an Utinni Effect. Move 'mouse' droid, instead of that character, to pick up Utinni Effect and bring back to be fulfilled or canceled. Landspeed = 3. Upon delivery, 'mouse' droid returns to your hand.");
        setTextState(new TextState("1_188", "Printed", "Premiere (December 1995)",
                LocalDate.of(1995, 12, 1), LocalDate.of(2023, 7, 30)));
    }

    @Override
    protected Filter getMouseReachableUtinniFilter(boolean forDeploy) {
        return Filters.Utinni_Effect;
    }

    @Override
    protected Filter getGameTextValidDeployTargetFilter(SwccgGame game, PhysicalCard self, PlayCardOptionId playCardOptionId, boolean asReact) {
        Filter characterTargetedByUtinni = Filters.and(Filters.character, Filters.targetedByCardOnTable(getMouseReachableUtinniFilter(true)));
        return Filters.or(super.getGameTextValidDeployTargetFilter(game, self, playCardOptionId, asReact),
                Filters.and(Filters.or(Filters.starship, Filters.vehicle), Filters.hasAboard(self, characterTargetedByUtinni)));
    }
}
