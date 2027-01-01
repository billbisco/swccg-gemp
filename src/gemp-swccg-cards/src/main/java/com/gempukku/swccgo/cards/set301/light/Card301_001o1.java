package com.gempukku.swccgo.cards.set301.light;

import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.modifiers.DeployCostToLocationModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

/**
 * Set: Virtual Premium Set
 * Type: Character
 * Subtype: Republic
 * Title: Ahsoka Tano With Lightsabers
 * Text state: o1 (first alternate-image printing, PC card image of 10 August 2021; docs/legacy-versions.md "Text states")
 * <p>
 * The regular card always printed "Power +1 with Anakin" (the current text, 301_1); this alternate image printed
 * "Deploys +1 with Anakin" until the image of 15 January 2022. Her permanent weapon is the same weapon.
 */
public class Card301_001o1 extends Card301_001 {
    public Card301_001o1() {
        super();
        setGameText("Deploys +1 with Anakin. Permanent weapon is •Ahsoka's Lightsaber (may target a character for free, or target two characters using 1 Force; draw two destiny; target(s) hit and forfeit -2 if total destiny > total defense value).");
        setTextState(new TextState("301_1", "Printed ALT",
                "PC card image of the alternate-image printing, 10 August 2021",
                LocalDate.of(2021, 8, 10), LocalDate.of(2022, 1, 15)));
    }

    @Override
    protected List<Modifier> getGameTextAlwaysOnModifiers(SwccgGame game, PhysicalCard self) {
        return Collections.singletonList(
                new DeployCostToLocationModifier(self, 1, Filters.sameLocationAs(self, Filters.Anakin)));
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, final PhysicalCard self) {
        return Collections.emptyList();
    }
}
