package com.gempukku.swccgo.cards.set219.dark;

import com.gempukku.swccgo.cards.conditions.HereCondition;
import com.gempukku.swccgo.cards.conditions.OccupiesCondition;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.conditions.UnlessCondition;
import com.gempukku.swccgo.logic.modifiers.ForceDrainModifier;
import com.gempukku.swccgo.logic.modifiers.IconModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

/**
 * Set: Set 19
 * Type: Location (System)
 * Title: Lothal
 * Text state: o2 (Players Committee errata E2)
 * Superseded by the Players Committee errata sheet (30 December 2024).
 */
public class Card219_010o2 extends Card219_010 {
    public Card219_010o2() {
        setLocationDarkSideGameText("While you occupy, gains one [Dark Side] icon.");
        setLocationLightSideGameText("While you occupy, gains one [Light Side] icon. Unless Ghost or Phantom piloted here, Force drain -1 here.");
        setTextState(new TextState("219_10", "PC-E2",
                "Players Committee errata (E2), 6 March 2023",
                LocalDate.of(2023, 3, 6), LocalDate.of(2024, 12, 30)));
    }

    @Override
    protected List<Modifier> getGameTextLightSideWhileActiveModifiers(String playerOnLightSideOfLocation, final SwccgGame game, final PhysicalCard self) {
        List<Modifier> modifiers = new LinkedList<>();
        modifiers.add(new IconModifier(self, new OccupiesCondition(playerOnLightSideOfLocation, self), Icon.LIGHT_FORCE, 1));
        modifiers.add(new ForceDrainModifier(self, new UnlessCondition(new HereCondition(self, Filters.and(Filters.piloted, Filters.or(Filters.Ghost, Filters.Phantom)))), -1, playerOnLightSideOfLocation));
        return modifiers;
    }
}
