package com.gempukku.swccgo.cards.set1104.dark;

import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.modifiers.AddsPowerToPilotedBySelfModifier;
import com.gempukku.swccgo.logic.modifiers.DeployCostToLocationModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;
import com.gempukku.swccgo.logic.modifiers.PowerModifier;
import com.gempukku.swccgo.logic.modifiers.ReplaceAbility1PermanentPilotsModifier;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

/**
 * Title: Captain Lennox (V)
 * Text state: o (Original Virtual Set 4 slip (by 4 February 2003); docs/legacy-versions.md "Text states")
 * <p>
 * The power bonus and the better permanent pilots work everywhere, not only at Lennox's location.
 */
public class Card1104_032o extends Card1104_032 {
    public Card1104_032o() {
        super();
        setGameText("[Pilot] 3: any Star Destroyer. Tyrant and •••Death Squadron Star Destroyers are power + 1, deploy - 3 to Lennox's location, and their permanent pilots have ability of 2.");
        setTextState(new TextState("1104_32", "Printed",
                "Original Virtual Set 4 slip (by 4 February 2003)",
                LocalDate.of(2003, 2, 4), LocalDate.of(2006, 12, 4)));
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, final PhysicalCard self) {
        Filter tyrantAndDeathSquadronStarDestroyers = Filters.or(Filters.Tyrant, Filters.and(Filters.Star_Destroyer, Keyword.DEATH_SQUADRON));
        Filter thoseShipsHere = Filters.and(tyrantAndDeathSquadronStarDestroyers, Filters.here(self));

        List<Modifier> modifiers = new LinkedList<Modifier>();
        modifiers.add(new AddsPowerToPilotedBySelfModifier(self, 3, Filters.Star_Destroyer));
        modifiers.add(new DeployCostToLocationModifier(self, tyrantAndDeathSquadronStarDestroyers, -3, Filters.here(self)));
        modifiers.add(new PowerModifier(self, tyrantAndDeathSquadronStarDestroyers, 1));
        modifiers.add(new ReplaceAbility1PermanentPilotsModifier(self, tyrantAndDeathSquadronStarDestroyers, 2));
        return modifiers;
    }
}
