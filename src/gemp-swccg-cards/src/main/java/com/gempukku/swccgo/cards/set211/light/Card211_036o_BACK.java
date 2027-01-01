package com.gempukku.swccgo.cards.set211.light;

import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;

import java.time.LocalDate;

/**
 * Set: Set 11
 * Type: Objective
 * Title: The Galaxy May Need A Legend / We Need Luke Skywalker
 * Text state: o (Printed, 2 August 2019; docs/legacy-versions.md "Text states")
 * <p>
 * The 7 side of 211_36o. As first printed: only opponent may not fire weapons, opponent's immunity to attrition is
 * limited to < 5 (the current card: < 6), and once per turn during any battle an opponent's destiny may be
 * canceled and redrawn.
 */
public class Card211_036o_BACK extends Card211_036_BACK {
    public Card211_036o_BACK() {
        super();
        setGameText("Immediately place Luke out of play (ignore [Death Star II] objective restrictions, if any). For remainder of battle, opponent may not fire weapons. While this side up, opponent's immunity to attrition is limited to < 5. Your Force drains are +1 where you have two unique (•) Resistance characters. Once during your turn, may peek at the top card of your Force Pile and Reserve Deck; place both cards (in any order) on top of one of those piles. Once per turn during battle, may cancel an opponent's just drawn destiny to cause a re-draw.");
        setTextState(new TextState("211_36_BACK", "Printed",
                "PC card image, 2 August 2019 (Virtual Set 11 release); same words on the playtest image of 1 August 2019",
                LocalDate.of(2019, 8, 2), LocalDate.of(2020, 10, 15)));
    }

    @Override
    protected Filter weaponsThatMayNotBeFired(PhysicalCard self) {
        return Filters.opponents(self);
    }

    @Override
    protected int opponentsImmunityToAttritionLimit() {
        return 5;
    }

    @Override
    protected boolean mayCancelDestinyInThisBattle(SwccgGame game, PhysicalCard self) {
        return true;
    }
}
