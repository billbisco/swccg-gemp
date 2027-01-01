package com.gempukku.swccgo.cards.set203.dark;

import com.gempukku.swccgo.cards.conditions.AtCondition;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.conditions.Condition;
import com.gempukku.swccgo.logic.modifiers.DeployCostModifier;
import com.gempukku.swccgo.logic.modifiers.ForfeitModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

/**
 * Set: Set 3
 * Text state: 203_28o (docs/legacy-versions.md "Text states")
 * <p>
 * Ortugg (V) as first published: while he is at a Jabba's Palace site, all your other Gamorreans (unique ones too) are deploy
 * -1 and forfeit +3; nothing for being your Rep.
 */
public class Card203_028o extends Card203_028 {
    public Card203_028o() {
        setGameText("While at a Jabba's Palace site, your other Gamorreans are deploy -1 and forfeit +3. Permanent weapon is •Ortugg's Ax (may target a character or creature for free; draw destiny; target hit, and its forfeit = 0, if destiny +1 > defense value).");
        setTextState(new TextState("203_28", "Printed",
                "PC card image uploaded by 8 July 2018 (Holotable 022435b); Virtual Set 3 released 4 December 2015",
                LocalDate.of(2015, 12, 4), LocalDate.of(2024, 12, 30)));
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, final PhysicalCard self) {
        Condition atJabbasPalaceSite = new AtCondition(self, Filters.Jabbas_Palace_site);
        Filter yourOtherGamorreans = Filters.and(Filters.your(self), Filters.other(self), Filters.Gamorrean);

        List<Modifier> modifiers = new LinkedList<>();
        modifiers.add(new DeployCostModifier(self, yourOtherGamorreans, atJabbasPalaceSite, -1));
        modifiers.add(new ForfeitModifier(self, yourOtherGamorreans, atJabbasPalaceSite, 3));
        return modifiers;
    }
}
