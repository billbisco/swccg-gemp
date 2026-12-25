package com.gempukku.swccgo.cards.set4.dark;

import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;

import java.time.LocalDate;

/**
 * Set: Dagobah
 * Title: Bog-wing
 * Text state: o (as printed; docs/legacy-versions.md "Text states")
 * <p>
 * As printed the habitat is exterior sites on Endor, Yavin 4 and Dagobah, and the character is carried as far as
 * possible: two sites away if it can be. The current card (Card4_108) has any Dagobah site as habitat and lets the
 * opponent of the victim choose a site one or two sites away. The December 1999 reprint already limited the
 * habitat to Dagobah.
 */
public class Card4_108o extends Card4_108d {
    public Card4_108o() {
        super();
        setLore("Avian jungle-dweller. Fiercely territorial. Uses powerful talons to pick up and bear off victims. Carries up to nine times its own body weight. Feeds primarily on root lizards and vine snakes.");
        setGameText("*Ferocity = destiny - 1. Habitat: exterior sites on Endor, Yavin 4 and Dagobah. Instead of attacking a character, grabs that character and carries it as far as possible (up to two sites away).");
        setTextState(new TextState("4_108", "Printed",
                "Dagobah printing (Decipher, April 1997)",
                LocalDate.of(1997, 4, 1), LocalDate.of(2002, 1, 29)));
    }

    @Override
    protected Filter getGameTextHabitatFilter(String playerId, final SwccgGame game, final PhysicalCard self) {
        return Filters.and(Filters.exterior_site, Filters.or(Filters.Endor_site, Filters.Yavin_4_site, Filters.Dagobah_site));
    }
}
