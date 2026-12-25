package com.gempukku.swccgo.cards.set207.light;

import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.modifiers.Modifier;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

/**
 * Set: Set 7
 * Text state: 207_17o (docs/legacy-versions.md "Text states")
 * <p>
 * Ghost as first published: no deploy -2 to Lothal.
 */
public class Card207_017o extends Card207_017 {
    public Card207_017o() {
        setGameText("May add 2 pilots, 3 passengers, and Phantom. Has ship-docking capability. May deploy Phantom here from Reserve Deck; reshuffle. While Hera piloting, immune to attrition < 5 (may not be canceled).");
        setTextState(new TextState("207_17", "Printed",
                "PC card image uploaded by 8 July 2018 (Holotable 022435b); Virtual Set 7 released 13 July 2017",
                LocalDate.of(2017, 7, 13), LocalDate.of(2024, 12, 30)));
    }

    @Override
    protected List<Modifier> getGameTextAlwaysOnModifiers(SwccgGame game, final PhysicalCard self) {
        return new LinkedList<>();
    }
}
