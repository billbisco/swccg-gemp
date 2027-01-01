package com.gempukku.swccgo.cards.set219.light;

import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.logic.modifiers.DeployCostModifier;

import java.time.LocalDate;

/**
 * Set: Set 19
 * Type: Objective
 * Title: Zero Hour / Liberation Of Lothal
 * Text state: o (as first published)
 * Superseded by the Players Committee rules post 1388631 (19 September 2022).
 */
public class Card219_048o extends Card219_048 {
    public Card219_048o() {
        setGameText("Deploy Lothal system and a Lothal site. For remainder of game, Menace Fades and Projection Of A Skywalker are canceled. Jedi (except Ahsoka and Kanan), Resistance characters, and [Resistance] starships are deploy +1. Chopper, Ezra, Hera, Kanan, Sabine, and Zeb gain Phoenix Squadron. Once per turn, may [download] a Lothal site. Flip this card if Rebels control three Lothal locations (or you occupy three Lothal locations with Phoenix Squadron characters) and opponent controls no Lothal locations.");
        setTextState(new TextState("219_48", "Printed",
                "PC card image, 10 August 2022",
                LocalDate.of(2022, 8, 10), LocalDate.of(2022, 9, 19)));
    }

    @Override
    protected DeployCostModifier getDeployCostModifier(PhysicalCard self, String playerId) {
        return new DeployCostModifier(self, Filters.or(Filters.and(Filters.Jedi, Filters.except(Filters.or(Filters.Ahsoka, Filters.Kanan))), Filters.Resistance_character, Filters.and(Icon.RESISTANCE, Filters.starship)), 1);
    }
}
