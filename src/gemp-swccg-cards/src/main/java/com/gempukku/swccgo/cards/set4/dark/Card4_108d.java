package com.gempukku.swccgo.cards.set4.dark;

import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;

import java.time.LocalDate;

/**
 * Set: Dagobah
 * Title: Bog-wing
 * Text state: d (Decipher errata; docs/legacy-versions.md "Text states")
 * <p>
 * Decipher Glossary Supplement (29 January 2002): the habitat is exterior sites on Dagobah only, and the character
 * is carried as far as possible: two sites away if it can be. The current card (Card4_108) has any Dagobah site as
 * habitat and lets the opponent of the victim choose a site one or two sites away.
 */
public class Card4_108d extends Card4_108 {
    public Card4_108d() {
        super();
        setLore("Avian jungle-dweller. Fiercely territorial. Uses powerful talons to pick up and bear off victims. Carries up to nine times its own body weight. Feeds primarily on root lizards and vine snakes.");
        setGameText("Ferocity = destiny -1. Habitat: exterior sites on Dagobah. Attacks a character by grabbing and carrying it as far as possible (up to two sites away).");
        setTextState(new TextState("4_108", "D-E1",
                "Decipher Glossary Supplement, 29 January 2002",
                LocalDate.of(2002, 1, 29), LocalDate.of(2013, 4, 16)));
    }

    @Override
    protected Filter getGameTextHabitatFilter(String playerId, final SwccgGame game, final PhysicalCard self) {
        return Filters.and(Filters.exterior_site, Filters.Dagobah_site);
    }

    @Override
    protected Filter getSitesToRelocateTo(SwccgGame game, PhysicalCard self, Filter withinTwoSites, Filter selfCanRelocateTo, Filter hostCanRelocateTo) {
        // "as far as possible (up to two sites away)": two sites away, unless no site that far is possible
        Filter possibleSites = super.getSitesToRelocateTo(game, self, withinTwoSites, selfCanRelocateTo, hostCanRelocateTo);
        Filter twoSitesAway = Filters.and(possibleSites, Filters.not(Filters.siteWithinDistance(self, 1)));
        return GameConditions.canSpot(game, self, twoSitesAway) ? twoSitesAway : possibleSites;
    }
}
