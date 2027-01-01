package com.gempukku.swccgo.cards.set1.light;

import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;

import java.time.LocalDate;

/**
 * Set: Premiere
 * Title: Hyper Escape
 * Text state: o (as printed, December 1995; docs/legacy-versions.md "Text states")
 * <p>
 * Text from the wiki article [[Hyper Escape]] and its image (Premiere-L-hyperescape-decipher-archive.gif); superseded by Decipher's Glossary Version 2.0 errata (November 1998).
 * As printed, it cancels the battle, works only at a system and moves only starships; the errata added sectors and vehicles, and the current card no longer cancels the battle.
 * Otherwise this state plays as the bare card (Card1_088).
 */
public class Card1_088o extends Card1_088 {
    public Card1_088o() {
        super();
        setGameText("Cancel a battle just initiated at any system by moving all your starships there away (at normal use of the Force).");
        setTextState(new TextState("1_88", "Printed", "Premiere (December 1995)",
                LocalDate.of(1995, 12, 1), LocalDate.of(1998, 11, 1)));
    }

    @Override
    protected Filter getBattleLocationFilter() {
        return Filters.system;
    }

    @Override
    protected Filter getCardsToMoveAwayFilter() {
        return Filters.starship;
    }

    @Override
    protected boolean cancelsBattle() {
        return true;
    }
}
