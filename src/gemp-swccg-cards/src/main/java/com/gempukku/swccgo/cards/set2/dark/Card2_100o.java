package com.gempukku.swccgo.cards.set2.dark;

import com.gempukku.swccgo.cards.conditions.AtCondition;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.modifiers.HyperspeedModifier;
import com.gempukku.swccgo.logic.modifiers.ImmuneToAttritionLessThanModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;
import com.gempukku.swccgo.logic.modifiers.PowerModifier;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

/**
 * Set: A New Hope
 * Title: R3-T6 (Arthree-Teesix)
 * Text state: o (as printed, July 1996; docs/legacy-versions.md "Text states")
 * <p>
 * Text from swccg.com/wiki [[R3-T6 (Arthree-Teesix)]]; superseded by the Decipher Glossary Supplement errata (29 January 2002).
 * As printed the Death Star's hyperspeed is +1, not = 2, while he is at Death Star: Central Core.
 */
public class Card2_100o extends Card2_100 {
    public Card2_100o() {
        super();
        setGameText("When aboard a capital starship, adds 1 to power and 2 to hyperspeed, and that starship is immune to attrition < 4. When at Death Star: Central Core, adds 1 to hyperspeed of Death Star system.");
        setTextState(new TextState("2_100", "Printed",
                "A New Hope printing (Decipher, July 1996)",
                LocalDate.of(1996, 7, 1), LocalDate.of(2002, 1, 29)));
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, final PhysicalCard self) {
        Filter capitalStarshipAboard = Filters.and(Filters.capital_starship, Filters.hasAboard(self));

        List<Modifier> modifiers = new LinkedList<Modifier>();
        modifiers.add(new PowerModifier(self, capitalStarshipAboard, 1));
        modifiers.add(new HyperspeedModifier(self, capitalStarshipAboard, 2));
        modifiers.add(new ImmuneToAttritionLessThanModifier(self, capitalStarshipAboard, 4));
        modifiers.add(new HyperspeedModifier(self, Filters.Death_Star_system, new AtCondition(self, Filters.Death_Star_Central_Core), 1));
        return modifiers;
    }
}
