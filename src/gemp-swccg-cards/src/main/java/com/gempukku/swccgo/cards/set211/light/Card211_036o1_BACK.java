package com.gempukku.swccgo.cards.set211.light;

import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;

import java.time.LocalDate;

/**
 * Set: Set 11
 * Type: Objective
 * Title: The Galaxy May Need A Legend / We Need Luke Skywalker
 * Text state: o1 (PC-E1, 15 October 2020; docs/legacy-versions.md "Text states")
 * <p>
 * The 7 side of 211_36o1. PC-E1: as printed (Card211_036o_BACK), but the destiny must be drawn in a battle
 * involving two Resistance characters (unique or not).
 */
public class Card211_036o1_BACK extends Card211_036o_BACK {
    public Card211_036o1_BACK() {
        super();
        setGameText("Immediately place Luke out of play (ignore [Death Star II] objective restrictions, if any). For remainder of battle, opponent may not fire weapons. While this side up, opponent's immunity to attrition is limited to < 5. Your Force drains are +1 where you have two unique (•) Resistance characters. Once during your turn, may peek at the top card of your Force Pile and Reserve Deck; place both cards (in any order) on top of one of those piles. Once per turn during battle involving two Resistance characters, may cancel an opponent's just drawn destiny to cause a re-draw.");
        setTextState(new TextState("211_36_BACK", "PC-E1",
                "Players Committee \"Errata Sheet 2020 October\", official text as of 15 October 2020; the card image is of 14 October 2020 (7 side)",
                LocalDate.of(2020, 10, 15), LocalDate.of(2021, 3, 18)));
    }

    @Override
    protected boolean mayCancelDestinyInThisBattle(SwccgGame game, PhysicalCard self) {
        return Filters.countActive(game, self, Filters.and(Filters.Resistance_character, Filters.participatingInBattle)) >= 2;
    }
}
