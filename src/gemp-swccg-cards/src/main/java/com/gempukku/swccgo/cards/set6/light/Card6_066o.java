package com.gempukku.swccgo.cards.set6.light;

import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;

import java.time.LocalDate;
import java.util.Collection;

/**
 * Set: Jabba's Palace
 * Title: Fallen Portal
 * Text state: o (as printed; docs/legacy-versions.md "Text states")
 * <p>
 * As printed, characters are compared to their total ability (not defense value, so armor does not count and a droid is 0),
 * and the targets are characters that just initiated the battle or attack, not only those present (e.g. also aboard an
 * enclosed vehicle there).
 */
public class Card6_066o extends Card6_066 {
    public Card6_066o() {
        super();
        setGameText("Target one creature or up to two characters that just initiated an attack or battle against you at Back Door, Rancor Pit, Tatooine: Jabba's Palace or any docking bay. Draw destiny. Target(s) immediately lost if destiny +2 > defense value or total ability.");
        setTextState(new TextState("6_66", "Printed",
                "Jabba's Palace printing (Decipher, 29 April 1998)",
                LocalDate.of(1998, 4, 29), LocalDate.of(2002, 1, 29)));
    }

    @Override
    protected Filter getCharacterFilter(PhysicalCard self, Filter presentFilter) {
        // As printed: characters that initiated the battle or attack, not only those "present"
        return Filters.and(Filters.opponents(self), Filters.character, Filters.or(presentFilter, Filters.participatingInBattle));
    }

    @Override
    protected float getTotalToExceed(SwccgGame game, Collection<PhysicalCard> characters) {
        float total = 0;
        for (PhysicalCard target : characters) {
            total += game.getModifiersQuerying().getAbility(game.getGameState(), target);
        }
        return total;
    }

    @Override
    protected String getTotalToExceedName() {
        return "Total ability";
    }
}
