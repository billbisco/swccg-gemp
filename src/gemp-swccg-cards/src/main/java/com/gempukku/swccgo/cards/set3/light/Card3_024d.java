package com.gempukku.swccgo.cards.set3.light;

import com.gempukku.swccgo.common.TextState;

import java.time.LocalDate;

/**
 * WED-1016 'Techie' Droid, Decipher's 1998 errata: related cloud sectors too, and not only when forfeited.
 */
public class Card3_024d extends Card3_024 {
    public Card3_024d() {
        super();
        setGameText("While at an exterior planet site or docking bay, once per turn may lose 1 Force to place a 'hit' starship or vehicle at same site, adjacent site, related system or related cloud sector in Used Pile instead of Lost Pile.");
        setTextState(new TextState("3_24", "D-E1",
                "Decipher Glossary 2.0 (November 1998)",
                LocalDate.of(1998, 11, 1), LocalDate.of(2020, 11, 25)));
    }

    @Override
    protected boolean savesOnlyWhenForfeited() {
        return false;
    }
}
