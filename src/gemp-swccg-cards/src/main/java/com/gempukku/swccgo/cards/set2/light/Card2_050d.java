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
 * Text state: d (Decipher's errata, Glossary Version 2.0, November 1998; docs/legacy-versions.md "Text states")
 * <p>
 * Text from swccg.com/wiki [[Houjix (Decipher Errata 1998)]]; superseded by the current text.
 * You must have forfeited your cards in that battle: if they were all lost before the damage segment, or one that may not be
 * forfeited is left, it may not be played (the current text only asks that no card is left that can be forfeited).
 * The errata: Players Committee Advanced Rulebook 1.7.1, Appendix A (6 July 2007; the errata can be older).
 */
public class Card2_050d extends Card2_050 {
    public Card2_050d() {
        super();
        setGameText("If you just forfeited all your cards that participated in a battle you lost, cancel all remaining battle damage. (Immune to Sense.) OR Cancel Sunsdown.");
        setTextState(new TextState("2_50", "D-E1",
                "Decipher Glossary Version 2.0, November 1998",
                LocalDate.of(1998, 11, 1), LocalDate.of(2007, 7, 6)));
    }

    /**
     * "If you just forfeited all your cards that participated in a battle you lost": at least one card forfeited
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
