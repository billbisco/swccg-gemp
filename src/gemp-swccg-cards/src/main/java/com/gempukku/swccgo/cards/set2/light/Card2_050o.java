package com.gempukku.swccgo.cards.set2.light;

import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;

import java.time.LocalDate;
import java.util.Set;

/**
 * Set: A New Hope
 * Title: Houjix
 * Text state: o (as printed, July 1996; docs/legacy-versions.md "Text states")
 * <p>
 * Text from swccg.com/wiki [[Houjix]]; superseded by the Decipher Glossary Version 2.0 errata (November 1998).
 * You must have forfeited your cards in that battle: if they were all lost before the damage segment, or one that may not be
 * forfeited is left, it may not be played (the current text only asks that no card is left that can be forfeited).
 */
public class Card2_050o extends Card2_050 {
    public Card2_050o() {
        super();
        setLore("Dejarik hologram creature. These ferocious-looking beasts are gentle, loyal, and often domesticated as guard animals or pets on Kinyen, the Gran homeworld.");
        setGameText("If you just lost a battle and after having forfeited all cards from the battle location still have battle damage remaining, cancel all the remaining battle damage. (Immune to Sense.) OR Cancel Sunsdown.");
        setTextState(new TextState("2_50", "Printed",
                "A New Hope printing (Decipher, July 1996)",
                LocalDate.of(1996, 7, 1), LocalDate.of(1998, 11, 1)));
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
