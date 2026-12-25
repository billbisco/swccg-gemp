package com.gempukku.swccgo.cards.set4.dark;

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
 * Title: TIE Avenger
 * Text state: o1 (Revised Dagobah, white border (Decipher, December 1999); docs/legacy-versions.md "Text states")
 * <p>
 * The deploy bonus is at any location (a sector or docking bay too), and only with your own Imperial capital starship.
 */
public class Card4_172o1 extends Card4_172 {
    public Card4_172o1() {
        super();
        setGameText("Deploys -1 to same location as your Imperial capital starship. May add 1 pilot. Boosted TIE Cannon may deploy aboard.");
        setTextState(new TextState("4_172", "D-E1",
                "Revised Dagobah, white border (Decipher, December 1999)",
                LocalDate.of(1999, 12, 1), LocalDate.of(2018, 7, 8)));
    }

    @Override
    protected List<Modifier> getGameTextAlwaysOnModifiers(SwccgGame game, PhysicalCard self) {
        List<Modifier> modifiers = new LinkedList<Modifier>();
        modifiers.add(new DeployCostToLocationModifier(self, -1, Filters.sameLocationAs(self,
                Filters.and(Filters.your(self), Filters.Imperial_starship, Filters.capital_starship))));
        return modifiers;
    }
}
