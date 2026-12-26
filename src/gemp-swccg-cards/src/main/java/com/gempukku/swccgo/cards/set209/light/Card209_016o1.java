package com.gempukku.swccgo.cards.set209.light;

import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;

import java.time.LocalDate;

/**
 * Set: Set 9
 * Type: Effect
 * Title: A Brave Resistance
 * Text state: o1 (PC-E1, 8 December 2019; docs/legacy-versions.md "Text states")
 * <p>
 * PC-E1: as printed (Card209_016o), but the character taken into hand must have ability equal to or less than that
 * of the character placed on Used Pile.
 */
public class Card209_016o1 extends Card209_016o {
    public Card209_016o1() {
        super();
        setGameText("If your [Episode VII] location on table, deploy on table. Your Force generation is +1 at Jakku battlegrounds you occupy. During your deploy phase, may place a Resistance character from hand on top of Used Pile to [upload] a Resistance character of equal or lesser ability. [Immune to Alter.]");
        setTextState(new TextState("209_16", "PC-E1",
                "Players Committee \"December 2019 Errata\" sheet, 8 December 2019, effective immediately; the card image is of 12 July 2020",
                LocalDate.of(2019, 12, 8), LocalDate.of(2021, 3, 19)));
    }

    @Override
    protected Filter takenCharacterFilter(SwccgGame game, PhysicalCard placedCharacter) {
        return Filters.abilityLessThanOrEqualTo(game.getModifiersQuerying().getAbility(game.getGameState(), placedCharacter));
    }
}
