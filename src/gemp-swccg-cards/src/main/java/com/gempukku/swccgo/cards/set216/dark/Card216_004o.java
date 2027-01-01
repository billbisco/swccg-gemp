package com.gempukku.swccgo.cards.set216.dark;

import com.gempukku.swccgo.cards.conditions.OnTableCondition;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.conditions.Condition;
import com.gempukku.swccgo.logic.modifiers.ForceDrainModifier;
import com.gempukku.swccgo.logic.modifiers.IconModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

/**
 * Set 16: Coruscant: The Works
 * Text state: o (as first published; the [Special Edition] objective text is Light Side text) (docs/legacy-versions.md "Text states")
 * Superseded by the Players Committee rules post 1366279 (25 January 2022).
 */
public class Card216_004o extends Card216_004 {
    public Card216_004o() {
        super();
        setLocationDarkSideGameText("May [download] non-[Theed Palace] Sidious here.");
        setLocationLightSideGameText("If opponent's [Special Edition] objective on table, gains one [Light Side] icon and Force drain +2 here.");
        setTextState(new TextState("216_4", "Printed",
                "PC card image, 3 September 2021",
                LocalDate.of(2021, 9, 3), LocalDate.of(2022, 1, 25)));
    }

    @Override
    protected List<Modifier> getGameTextDarkSideWhileActiveModifiers(String playerOnDarkSideOfLocation, SwccgGame game, PhysicalCard self) {
        return null;
    }

    @Override
    protected List<Modifier> getGameTextLightSideWhileActiveModifiers(String playerOnLightSideOfLocation, SwccgGame game, PhysicalCard self) {
        Condition opponentsObjective = new OnTableCondition(self, Filters.and(Filters.opponents(playerOnLightSideOfLocation), Filters.Objective, Filters.icon(Icon.SPECIAL_EDITION)));
        List<Modifier> modifiers = new LinkedList<>();
        modifiers.add(new IconModifier(self, self, opponentsObjective, Icon.LIGHT_FORCE));
        modifiers.add(new ForceDrainModifier(self, self, opponentsObjective, 2, playerOnLightSideOfLocation));
        return modifiers;
    }
}
