package com.gempukku.swccgo.cards.set208.dark;

import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;

import java.time.LocalDate;

/**
 * Set: Set 8
 * Type: Objective
 * Title: I Want That Map / And Now You'll Give It To Me
 * Text state: o (Printed, 8 July 2018; docs/legacy-versions.md "Text states")
 * <p>
 * As first printed the opponent reveals a unique (•) Resistance character as the Resistance Agent (droids too, but
 * nobody outside the Resistance); PC-E2 made it a unique character with ability except Luke or a Jedi.
 */
public class Card208_057o extends Card208_057 {
    public Card208_057o() {
        super();
        setGameText("Deploy Tuanul Village, any other [Episode VII] location, and I Will Finish What You Started. Opponent may reveal a unique (•) Resistance character from Reserve Deck; that card is a Resistance Agent. Otherwise, Luke is a Resistance Agent and loses immunity to attrition. For remainder of game, non-[Episode VII] Dark Jedi are lost and Resistance Agents are immune to Set For Stun. Flip this card if your First Order characters control two battlegrounds and a Resistance Agent is not present at a battleground site.");
        setTextState(new TextState("208_57", "Printed",
                "PC card image by 8 July 2018 (Virtual Set 8); same words on the PC-E1 image of 23 March 2022",
                LocalDate.of(2018, 7, 8), LocalDate.of(2022, 6, 29)));
    }

    @Override
    protected Filter resistanceAgentFilter() {
        return Filters.and(Filters.unique, Filters.Resistance_character);
    }
}
