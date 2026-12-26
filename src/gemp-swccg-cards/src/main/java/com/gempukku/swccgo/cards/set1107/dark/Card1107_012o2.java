package com.gempukku.swccgo.cards.set1107.dark;

import com.gempukku.swccgo.cards.conditions.AtCondition;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.logic.conditions.Condition;

import java.time.LocalDate;

/**
 * Set: Virtual Set 7: Shadows Of The Empire
 * Title: Bane Malar (V)
 * Text state: o2 (slip of 12 October 2004; docs/legacy-versions.md "Text states")
 * <p>
 * As the first slip (Card1107_012o), but the Force drains are protected only while Bane is at a battleground.
 */
public class Card1107_012o2 extends Card1107_012o {
    public Card1107_012o2() {
        super();
        setGameText("Once per game, you may add X to a Force drain, where X = the value of X on Firepower (V). While at a battleground, your Force drains and Force drain bonuses at same and related planet sites may not be canceled. Blaster Rifle is a \"matching weapon\" for Bane. Immune to attrition < 3.");
        setTextState(new TextState("1107_12", "PC-E1",
                "Revised Virtual Set 7 slip (12 October 2004)",
                LocalDate.of(2004, 10, 12), LocalDate.of(2006, 12, 4)));
    }

    @Override
    protected Condition getForceDrainCondition(PhysicalCard self) {
        return new AtCondition(self, Filters.battleground);
    }
}
