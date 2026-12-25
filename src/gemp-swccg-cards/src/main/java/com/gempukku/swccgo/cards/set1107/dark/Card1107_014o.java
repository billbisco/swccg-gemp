package com.gempukku.swccgo.cards.set1107.dark;

import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;

import java.time.LocalDate;
import java.util.Collection;

/**
 * Title: Flagship Operations (V)
 * Text state: o (Original Virtual Set 7 slip (16 July 2004); docs/legacy-versions.md "Text states")
 * <p>
 * Only unique TIEs count for the power bonus.
 */
public class Card1107_014o extends Card1107_014 {
    public Card1107_014o() {
        super();
        setGameText("Deploy on a system. Your TIEs may relocate (as a regular move) to a system up to 3 parsecs away. For every battleground system you control with two unique (•) TIEs piloted by Imperials, you may add 3 to your total power in battles. Opponent's Force drain is +3 here. [Immune to Alter]");
        setTextState(new TextState("1107_14", "Printed",
                "Original Virtual Set 7 slip (16 July 2004)",
                LocalDate.of(2004, 7, 16), LocalDate.of(2006, 12, 4)));
    }

    @Override
    protected int countQualifyingSystems(SwccgGame game, PhysicalCard self) {
        String playerId = self.getOwner();
        int count = 0;
        Collection<PhysicalCard> systems = Filters.filterTopLocationsOnTable(game, Filters.and(Filters.system, Filters.battleground, Filters.controls(playerId)));
        for (PhysicalCard system : systems) {
            Collection<PhysicalCard> ties = Filters.filterActive(game, self,
                    Filters.and(Filters.your(self), Filters.unique, Filters.TIE, Filters.hasPiloting(self, Filters.Imperial), Filters.at(system)));
            if (ties.size() >= 2) {
                count++;
            }
        }
        return count;
    }
}
