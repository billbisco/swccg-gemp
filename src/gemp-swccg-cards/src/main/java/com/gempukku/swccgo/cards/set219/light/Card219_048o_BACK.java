package com.gempukku.swccgo.cards.set219.light;

import com.gempukku.swccgo.common.TextState;

import java.time.LocalDate;

/**
 * Set: Set 19
 * Type: Objective
 * Title: Zero Hour / Liberation Of Lothal
 * Text state: o (as first published): the destiny change is not limited to a battle
 * Superseded by the Players Committee rules post 1388631 (19 September 2022).
 */
public class Card219_048o_BACK extends Card219_048_BACK {
    public Card219_048o_BACK() {
        setGameText("While this side up, if you Force drained at a battleground this turn, your other Force drains at battlegrounds are +1. Once per turn, may add or subtract X from a just drawn battle destiny (or opponent's weapon destiny), where X = number of battlegrounds you occupy with Phoenix Squadron characters. At Lothal system, the number of battle destiny draws may not be limited for either player. Flip this card if opponent controls more Lothal locations than you.");
        setTextState(new TextState("219_48_BACK", "Printed",
                "PC card image, 10 August 2022",
                LocalDate.of(2022, 8, 10), LocalDate.of(2022, 9, 19)));
    }

    @Override
    protected boolean isDestinyChangeOnlyDuringBattle() {
        return false;
    }
}
