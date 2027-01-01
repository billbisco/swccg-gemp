package com.gempukku.swccgo.cards.set4.light;

import com.gempukku.swccgo.common.PlayCardOptionId;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;

import java.time.LocalDate;

/**
 * Title: Astromech Translator
 * Text state: o1 (Revised Dagobah, white border (Decipher, December 1999); docs/legacy-versions.md "Text states")
 * <p>
 * Says "your starfighter". The printed "any starfighter" is your own by rule, so both play the same.
 */
public class Card4_008o1 extends Card4_008 {
    public Card4_008o1() {
        super();
        setGameText("Deploy on your starfighter. While an astromech character is aboard: If not piloted, starfighter may move and may use power, maneuver and hyperspeed. OR If piloted, starfighter is immune to attrition < 3 (< 6 if matching pilot aboard).");
        setTextState(new TextState("4_8", "D-E1",
                "Revised Dagobah, white border (Decipher, December 1999)",
                LocalDate.of(1999, 12, 1), LocalDate.of(2018, 7, 8)));
    }

    @Override
    protected Filter getGameTextValidDeployTargetFilter(SwccgGame game, PhysicalCard self, PlayCardOptionId playCardOptionId, boolean asReact) {
        return Filters.and(Filters.your(self), Filters.starfighter);
    }
}
