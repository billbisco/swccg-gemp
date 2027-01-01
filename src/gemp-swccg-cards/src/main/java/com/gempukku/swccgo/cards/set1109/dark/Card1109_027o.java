package com.gempukku.swccgo.cards.set1109.dark;

import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.modifiers.ForfeitModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;
import com.gempukku.swccgo.logic.modifiers.PowerModifier;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

/**
 * Title: Aratech Corporation (V)
 * Text state: o (Original Virtual Set 9 slip (May 2005); docs/legacy-versions.md "Text states")
 * <p>
 * Only piloted AT-STs and Speeder Bikes are power and forfeit +1.
 */
public class Card1109_027o extends Card1109_027 {
    public Card1109_027o() {
        super();
        setGameText("Deploy on table. During your deploy phase you may reveal one unique (•) Imperial pilot of ability < 3 from hand to take any Speeder Bike or AT-ST from Reserve Deck (or vice versa) and deploy both simultaneously. Piloted AT-STs or Speeder Bikes are power and forfeit +1. [Immune to Alter]");
        setTextState(new TextState("1109_27", "Printed",
                "Original Virtual Set 9 slip (May 2005)",
                LocalDate.of(2005, 5, 1), LocalDate.of(2006, 12, 4)));
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, final PhysicalCard self) {
        List<Modifier> modifiers = new LinkedList<Modifier>();
        Filter piloted = Filters.and(Filters.piloted, Filters.or(Filters.AT_ST, Filters.speeder_bike));
        modifiers.add(new PowerModifier(self, piloted, 1));
        modifiers.add(new ForfeitModifier(self, piloted, 1));
        return modifiers;
    }
}
