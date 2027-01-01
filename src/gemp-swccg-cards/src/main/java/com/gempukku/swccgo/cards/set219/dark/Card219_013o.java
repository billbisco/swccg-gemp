package com.gempukku.swccgo.cards.set219.dark;

import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.modifiers.DeployCostToLocationModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

/**
 * Set: Set 19
 * Type: Location (Site)
 * Title: Lothal: Imperial Complex
 * Text state: o (as first published)
 * Superseded by the Players Committee errata sheet (30 December 2024).
 */
public class Card219_013o extends Card219_013 {
    public Card219_013o() {
        setLocationLightSideGameText("Your non-Rebel characters deploy +1 here.");
        setTextState(new TextState("219_13", "Printed",
                "PC card image, 10 August 2022",
                LocalDate.of(2022, 8, 10), LocalDate.of(2024, 12, 30)));
    }

    @Override
    protected List<Modifier> getGameTextLightSideWhileActiveModifiers(String playerOnLightSideOfLocation, SwccgGame game, PhysicalCard self) {
        List<Modifier> modifiers = new LinkedList<>();
        modifiers.add(new DeployCostToLocationModifier(self, Filters.and(Filters.your(playerOnLightSideOfLocation), Filters.character, Filters.not(Filters.Rebel)),1, Filters.here(self)));
        return modifiers;
    }
}
