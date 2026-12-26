package com.gempukku.swccgo.cards.set211.light;

import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.logic.modifiers.DeployCostToLocationModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;

import java.time.LocalDate;

/**
 * Set: Set 11
 * Type: Effect
 * Title: Make Ten Men Feel Like A Hundred
 * Text state: o1 (PC-E1, 22 March 2020; docs/legacy-versions.md "Text states")
 * <p>
 * PC-E1: as printed (Card211_029o), but Rebel spies deploy -1 only to Scarif.
 */
public class Card211_029o1 extends Card211_029o {
    public Card211_029o1() {
        super();
        setGameText("If Stardust on table, deploy on table. Saw is a Resistance Agent and spy. Once per game, may [download] Saw. Rebel spies deploy -1 to Scarif. Once per battle, if you just drew a Rebel spy for destiny, may retrieve 1 Force. Nightfall is canceled. [Immune to Alter.]");
        setTextState(new TextState("211_29", "PC-E1",
                "Players Committee \"Current Rulings and Errata\", 22 March 2020 (Tweak Set); the card image is of 12 July 2020",
                LocalDate.of(2020, 3, 22), LocalDate.of(2020, 10, 15)));
    }

    @Override
    protected Modifier rebelSpiesDeployModifier(PhysicalCard self) {
        return new DeployCostToLocationModifier(self, Filters.and(Filters.Rebel, Filters.spy), -1, Filters.Scarif_location);
    }
}
