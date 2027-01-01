package com.gempukku.swccgo.cards.set2.dark;

import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;

import java.time.LocalDate;
import java.util.Set;

/**
 * Set: A New Hope
 * Title: Ghhhk
 * Text state: o (as printed, July 1996; docs/legacy-versions.md "Text states")
 * <p>
 * Text from swccg.com/wiki [[Ghhhk]]; superseded by the Decipher Glossary Supplement errata (29 January 2002).
 * You must have forfeited your cards in that battle: if they were all lost before the damage segment, or one that may not be
 * forfeited is left, it may not be played (the current text only asks that no card is left that can be forfeited).
 */
public class Card2_132o extends Card2_132 {
    public Card2_132o() {
        super();
        setLore("Dejarik hologram of creature from Clak'dor VII. Ghhhk rise with the dawn, screeching their mating calls across the jungle. Locals use their skin oils as a healing salve.");
        setGameText("If you just lost a battle and after having forfeited all cards from the battle location still have battle damage remaining, cancel all the remaining battle damage. (Immune to Sense.) OR Cancel Nightfall.");
        setTextState(new TextState("2_132", "Printed",
                "A New Hope printing (Decipher, July 1996)",
                LocalDate.of(1996, 7, 1), LocalDate.of(2002, 1, 29)));
    }

    /**
     * As printed you must have forfeited your cards ("after having forfeited all cards"): at least one card forfeited
     * and none of your characters, starships or vehicles left in the battle, also none that may not be forfeited.
     */
    @Override
    protected boolean hasNoCardsLeftToForfeit(SwccgGame game, PhysicalCard self, String playerId) {
        PhysicalCard battleLocation = game.getGameState().getBattleLocation();
        Set<PhysicalCard> forfeited = game.getModifiersQuerying().getForfeitedFromLocationsThisTurn().get(battleLocation);
        return forfeited != null && Filters.canSpot(forfeited, game, Filters.your(self))
                && !GameConditions.canSpot(game, self, Filters.and(Filters.your(self), Filters.participatingInBattle,
                        Filters.or(Filters.character, Filters.starship, Filters.vehicle)));
    }
}
