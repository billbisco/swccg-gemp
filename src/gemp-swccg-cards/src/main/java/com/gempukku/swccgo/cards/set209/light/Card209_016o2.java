package com.gempukku.swccgo.cards.set209.light;

import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.SwccgGame;

import java.time.LocalDate;

/**
 * Set: Set 9
 * Type: Effect
 * Title: A Brave Resistance
 * Text state: o2 (PC-E2, 19 March 2021; docs/legacy-versions.md "Text states")
 * <p>
 * PC-E2: as PC-E1 (Card209_016o1), but Jakku must be on table to deploy it. The images of 10 July 2022 print the
 * same words.
 */
public class Card209_016o2 extends Card209_016o1 {
    public Card209_016o2() {
        super();
        setGameText("If Jakku on table, deploy on table. Your Force generation is +1 at Jakku battlegrounds you occupy. During your deploy phase, may place a Resistance character from hand on top of Used Pile to [upload] a Resistance character of equal or lesser ability. [Immune to Alter.]");
        setTextState(new TextState("209_16", "PC-E2",
                "PC errata sheet, 19 March 2021; PC card image, 28 March 2021",
                LocalDate.of(2021, 3, 19), LocalDate.of(2023, 9, 30)));
    }

    @Override
    protected boolean requiredLocationOnTable(String playerId, SwccgGame game) {
        return GameConditions.canSpotLocation(game, Filters.Jakku_system);
    }
}
