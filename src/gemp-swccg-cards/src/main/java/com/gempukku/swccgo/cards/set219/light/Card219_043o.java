package com.gempukku.swccgo.cards.set219.light;

import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.modifiers.DeployCostModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

/**
 * Set: Set 19
 * Type: Effect
 * Title: Phoenix Squadron Operations
 * Text state: o (as first published): your Phoenix Squadron characters are deploy -1
 */
public class Card219_043o extends Card219_043 {
    public Card219_043o() {
        setGameText("If Lothal on table, deploy on table. Your Phoenix Squadron characters are deploy -1. Once per turn, may [download] Malachor, Mandalore, or Seelos (or Chopper, Wedge, Zeb, or an A-wing to a Lothal location). [Immune to Alter.]");
        setTextState(new TextState("219_43", "Printed",
                "PC card image, 10 August 2022",
                LocalDate.of(2022, 8, 10), LocalDate.of(2022, 10, 7)));
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, PhysicalCard self) {
        List<Modifier> modifiers = new LinkedList<>();
        modifiers.add(new DeployCostModifier(self, Filters.and(Filters.your(self), Filters.Phoenix_Squadron_character), -1));
        return modifiers;
    }
}
