package com.gempukku.swccgo.cards.set2.dark;

import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;

import java.time.LocalDate;

/**
 * Set: A New Hope
 * Title: Death Star Tractor Beam
 * Text state: o (as printed, July 1996; docs/legacy-versions.md "Text states")
 * <p>
 * Text from swccg.com/wiki [[Death Star Tractor Beam]]; superseded by the Decipher Glossary Version 2.0 errata (November 1998).
 * As printed it targets "a starship there", also one in the cargo bay of another starship at the Death Star system (the
 * errata: "present"). "Armor or maneuver" is a starship's defense value.
 */
public class Card2_111o extends Card2_111 {
    public Card2_111o() {
        super();
        setGameText("Use 2 Force to deploy on Docking Bay 327. At the end of a battle at Death Star system, may target a starship there (except Mon Calamari Star Cruiser) using 2 Force. Draw two destiny. Starship captured if total destiny > armor or maneuver.");
        setTextState(new TextState("2_111", "Printed",
                "A New Hope printing (Decipher, July 1996)",
                LocalDate.of(1996, 7, 1), LocalDate.of(1998, 11, 1)));
    }

    @Override
    protected Filter getTargetFilter(PhysicalCard self) {
        return Filters.and(Filters.opponents(self), Filters.starship, Filters.at(Filters.Death_Star_system), Filters.not(Filters.Star_Cruiser), Filters.not(Filters.captured_starship));
    }
}
