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
 * Title: Blaster Scope
 * Text state: o1 (Players Committee E card; docs/legacy-versions.md "Text states")
 * <p>
 * Text from the wiki article [[Blaster Scope (PC Errata)]] and its image (Premiere-D-blasterscope-E-2018-07-08.gif); superseded by the current text.
 * The Players Committee's E card (by 8 July 2018) allows any blaster weapon card, but not yet 4-LOM's Concussion Rifle, which is not a blaster.
 * Otherwise this state plays as the bare card (Card1_199).
 * The errata: Players Committee rules post 1368957 (17 February 2022).
 */
public class Card1_199o1 extends Card1_199 {
    public Card1_199o1() {
        super();
        setGameText("Deploy on your non-[Permanent Weapon] blaster. Scope allows that weapon to target at an adjacent site.");
        setTextState(new TextState("1_199", "PC-E1", "Players Committee Advanced Rulebook 3.0 (18 January 2016); same words on the card image marked E (by 8 July 2018)",
                LocalDate.of(2016, 1, 18), LocalDate.of(2022, 2, 17)));
    }

    @Override
    protected Filter getGameTextValidDeployTargetFilter(SwccgGame game, PhysicalCard self, PlayCardOptionId playCardOptionId, boolean asReact) {
        return Filters.and(Filters.your(self), Filters.blaster, Filters.weapon);
    }
}
