package com.gempukku.swccgo.cards.set200.light;

import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.cards.set701.light.Card701_016o;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.SwccgGame;

import java.time.LocalDate;

/**
 * Set: Set 0
 * Type: Effect
 * Title: Anger, Fear, Aggression (V)
 * Text state: o, as first published (docs/legacy-versions.md "Text states")
 * <p>
 * At most 15 cards (in today's games: Defensive Shields) here, and only a Defensive Shield may be played from here. The
 * errata of 16 November 2016 changed it to any number of Defensive Shields and "a card".
 */
public class Card200_035o extends Card200_035 {
    public Card200_035o() {
        super();
        setGameText("Deploy on table with up to 15 cards from outside your deck face-down under here. Four times per game, may play a Defensive Shield from here (as if from hand). Unless canceling your Interrupt, opponent may not play Uncertain Is The Future until the end of your first turn.");
        setTextState(new TextState("200_35", "Printed",
                "Players Committee release sheet Set-0.pdf, Internet Archive capture of 6 August 2016",
                LocalDate.of(2014, 9, 24), LocalDate.of(2016, 11, 16)));
    }

    @Override
    protected int mostShields(SwccgGame game) {
        // Jabba's Prize (V) as first published counts as one of the cards
        boolean firstJabbasPrize = game.getGameState().getOutsideOfDeck(game.getLightPlayer()).stream()
                .anyMatch(card -> card.getBlueprint() instanceof Card701_016o);
        return GameConditions.startingEffectShieldCap(game, firstJabbasPrize ? 14 : 15);
    }

    @Override
    protected Filter playableFromHere() {
        return Filters.Defensive_Shield;
    }
}
