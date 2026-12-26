package com.gempukku.swccgo.cards.set217.light;

import com.gempukku.swccgo.cards.conditions.HereCondition;
import com.gempukku.swccgo.cards.conditions.OccupiesCondition;
import com.gempukku.swccgo.common.Persona;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.conditions.UnlessCondition;
import com.gempukku.swccgo.logic.modifiers.DeployCostToLocationModifier;
import com.gempukku.swccgo.logic.modifiers.ForceDrainModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

/**
 * Set: Set 17
 * Type: Location (Site)
 * Title: Kef Bir: Oceanic Wreckage
 * Text state: o (as first published)
 * Superseded by the Players Committee errata sheet (30 December 2024).
 */
public class Card217_039o extends Card217_039 {
    public Card217_039o() {
        setLocationDarkSideGameText("Unless you occupy, Kylo and Sidious deploy -1 here.");
        setLocationLightSideGameText("Unless Ben Solo, Han, or Rey here, Force drain -1 here.");
        setTextState(new TextState("217_39", "Printed",
                "PC card image, 21 December 2021",
                LocalDate.of(2021, 12, 21), LocalDate.of(2024, 12, 30)));
    }

    @Override
    protected List<Modifier> getGameTextDarkSideWhileActiveModifiers(String playerOnDarkSideOfLocation, SwccgGame game, PhysicalCard self) {
        List<Modifier> modifiers = new LinkedList<>();
        modifiers.add(new DeployCostToLocationModifier(self, Filters.or(Filters.Kylo, Filters.Sidious), new UnlessCondition(new OccupiesCondition(playerOnDarkSideOfLocation, self)), -1, self));
        return modifiers;
    }

    @Override
    protected List<Modifier> getGameTextLightSideWhileActiveModifiers(String playerOnLightSideOfLocation, SwccgGame game, PhysicalCard self) {
        List<Modifier> modifiers = new LinkedList<>();
        modifiers.add(new ForceDrainModifier(self, new UnlessCondition(new HereCondition(self, Filters.or(Filters.Rey, Filters.Han, Filters.persona(Persona.BEN_SOLO)))), -1, playerOnLightSideOfLocation));
        return modifiers;
    }
}
