package com.gempukku.swccgo.cards.set1.dark;

import com.gempukku.swccgo.common.PlayCardOptionId;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;

import java.time.LocalDate;

/**
 * Set: Premiere
 * Title: Fusion Generator Supply Tanks
 * Text state: o (as printed, December 1995; docs/legacy-versions.md "Text states")
 * <p>
 * Text from the wiki article [[Fusion Generator Supply Tanks]] and its image (Premiere-D-fusiongeneratorsupplydark-decipher-archive.gif); superseded by Decipher's Glossary Version 2.0 errata (November 1998).
 * As printed, the starship must be at a system (sectors came later; the errata added them). "Any starship" is your own: "any" on a device is read as on the printed weapons (Decipher Glossary 2.0, "weapons - deploying and carrying").
 * Otherwise this state plays as the bare card (Card1_203).
 */
public class Card1_203o extends Card1_203 {
    public Card1_203o() {
        super();
        setLore("Installed at many facilities throughout the Empire to provide power to the Imperial spacefleet. Supplies starships with energy necessary for sub-light and hyperspace travel.");
        setGameText("Deploy on any starship at a system where a related docking bay site is on table. Adds 1 to hyperspeed, power and maneuver.");
        setTextState(new TextState("1_203", "Printed", "Premiere (December 1995)",
                LocalDate.of(1995, 12, 1), LocalDate.of(1998, 11, 1)));
    }

    @Override
    protected Filter getGameTextValidDeployTargetFilter(SwccgGame game, PhysicalCard self, PlayCardOptionId playCardOptionId, boolean asReact) {
        return Filters.and(Filters.your(self), Filters.starship, Filters.at(Filters.and(Filters.system, Filters.relatedLocationTo(self, Filters.docking_bay))));
    }
}
