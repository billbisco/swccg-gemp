package com.gempukku.swccgo.cards.set15.dark;

import com.gempukku.swccgo.cards.AbstractCapitalStarship;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.ModelType;
import com.gempukku.swccgo.common.Persona;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.common.Uniqueness;

import java.time.LocalDate;

/**
 * Set: Reflections Gold
 * Text state: o (the original 2001 playtest card; docs/legacy-versions.md "Text states")
 * <p>
 * The third statistic is printed "LANDSPEED 2" and the card has no hyperspeed, so as printed this Executor cannot move
 * using hyperspeed. The bare card has hyperspeed 2.
 * Source: the scan RG-C1-Star-Destroyer-Executor.jpg on wiki.swccg.com.
 */
public class Card15_309o extends AbstractCapitalStarship {
    public Card15_309o() {
        super(Side.DARK, 3, 9, 9, 12, null, null, 12, "Star Destroyer Executor", Uniqueness.UNIQUE, ExpansionSet.REFLECTIONS_GOLD, Rarity.UNKNOWN);
        setLore("Command ship at the Battle of Endor. Given orders to stay out of combat during the battle because the Emperor had something special planned for them.");
        setGameText("");
        addIcons(Icon.REFLECTIONS_GOLD);
        addModelType(ModelType.IMPERIAL_CLASS_STAR_DESTROYER);
        addPersona(Persona.EXECUTOR);
        setTextState(new TextState("15_309", "Printed",
                "Reflections Gold playtest card (Decipher, December 2001; the set was never released)",
                LocalDate.of(2001, 12, 12), LocalDate.of(2021, 9, 9)));
    }

    @Override
    public boolean hasLandspeedAttribute() {
        return true;
    }

    @Override
    public Float getLandspeed() {
        return 2f;
    }
}
