package com.gempukku.swccgo.cards.set200.dark;

import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.SwccgGame;

import java.time.LocalDate;

/**
 * Set: Set 0
 * Type: Effect
 * Title: Knowledge And Defense (V)
 * Text state: o, as first published (docs/legacy-versions.md "Text states")
 * <p>
 * At most 15 cards (in today's games: Defensive Shields) here, and only a Defensive Shield may be played from here. The
 * errata of 16 November 2016 changed it to any number of Defensive Shields and "a card".
 */
public class Card200_110o extends Card200_110 {
    public Card200_110o() {
        super();
        setGameText("Deploy on table with up to 15 cards from outside your deck face-down under here. Four times per game, may play a Defensive Shield from here (as if from hand). Unless canceling your Interrupt, opponent may not play Recoil In Fear until the end of your first turn.");
        setTextState(new TextState("200_110", "Printed",
                "Players Committee release sheet Set-0.pdf, Internet Archive capture of 6 August 2016",
                LocalDate.of(2014, 9, 24), LocalDate.of(2016, 11, 16)));
    }

    @Override
    protected int mostShields(SwccgGame game) {
        return GameConditions.startingEffectShieldCap(game, 15);
    }

    @Override
    protected Filter playableFromHere() {
        return Filters.Defensive_Shield;
    }
}
