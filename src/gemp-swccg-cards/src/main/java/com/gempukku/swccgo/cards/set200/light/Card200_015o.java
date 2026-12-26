package com.gempukku.swccgo.cards.set200.light;

import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.modifiers.DeployCostToLocationModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;

import java.time.LocalDate;
import java.util.List;

/**
 * Set: Set 0
 * Type: Character
 * Title: Harc Seff (V)
 * Text state: o, as first published (docs/legacy-versions.md "Text states")
 * <p>
 * Also "Your leaders are deploy -2 to same site"; the errata of 25 September 2017 removed it.
 */
public class Card200_015o extends Card200_015 {
    public Card200_015o() {
        super();
        setGameText("[Pilot] 2. For each of opponent's non-battleground locations on table, your Force generation is +1. Your leaders are deploy -2 to same site. Once per game, may [upload] an Immediate Effect.");
        setTextState(new TextState("200_15", "Printed",
                "Players Committee release sheet Set-0.pdf, Internet Archive capture of 6 August 2016",
                LocalDate.of(2014, 9, 24), LocalDate.of(2017, 9, 25)));
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, final PhysicalCard self) {
        List<Modifier> modifiers = super.getGameTextWhileActiveInPlayModifiers(game, self);
        modifiers.add(new DeployCostToLocationModifier(self, Filters.and(Filters.your(self), Filters.leader), -2, Filters.sameSite(self)));
        return modifiers;
    }
}
