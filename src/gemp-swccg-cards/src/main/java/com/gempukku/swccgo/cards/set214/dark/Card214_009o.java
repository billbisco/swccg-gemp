package com.gempukku.swccgo.cards.set214.dark;

import com.gempukku.swccgo.cards.conditions.AloneCondition;
import com.gempukku.swccgo.cards.conditions.AtCondition;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.conditions.AndCondition;
import com.gempukku.swccgo.logic.modifiers.ForceIconsEqualizedModifier;
import com.gempukku.swccgo.logic.modifiers.ImmuneToAttritionLessThanModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

/**
 * Set 14: Steadfast
 * Text state: o (as first published) (docs/legacy-versions.md "Text states")
 */
public class Card214_009o extends Card214_009 {
    public Card214_009o() {
        super();
        setGameText("May add 6 pilots, 8 passengers, and 2 starfighters. Permanent pilot provides ability of 2. While alone at a battleground, adds Force icons to equalize them for both sides here. Immune to attrition < 4.");
        setTextState(new TextState("214_9", "Printed",
                "PC card image, 18 March 2021",
                LocalDate.of(2021, 3, 18), LocalDate.of(2022, 8, 15)));
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, final PhysicalCard self) {
        List<Modifier> modifiers = new LinkedList<>();
        modifiers.add(new ForceIconsEqualizedModifier(self, Filters.sameLocation(self), new AndCondition(new AloneCondition(self), new AtCondition(self, Filters.battleground))));
        modifiers.add(new ImmuneToAttritionLessThanModifier(self, 4));
        return modifiers;
    }
}
