package com.gempukku.swccgo.cards.set1240.dark;

import com.gempukku.swccgo.cards.set1117.dark.Card1117_018;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Title;

/**
 * Set: Virtual Block 4
 * Type: Epic Event
 * Title: If The Trace Was Correct (V)
 * Same game text as the Virtual Set 17 printing, but names Rogue Shadow instead of Galen's Fighter.
 */
public class Card1240_040 extends Card1117_018 {
    public Card1240_040() {
        setGameText("Deploy on table. Instead of firing Galen's Lightsaber, may 'throw' it to Used Pile: draw destiny; choose up to half that number (round up) of opponent's ability < 3 characters present to be hit. Rogue Shadow may deploy to sites, moves for free (unless relocating), is immune to attrition < 4, and you may use 3 Force to relocate it to a battleground site (as a regular move during your move phase). If it just moved to a site opponent occupies, may take top card of Used Pile into hand (or if it just landed, any one card in Used Pile; reshuffle).");
        addIcons(Icon.LEGACY_BLOCK_4);
        setAsLegacy(true);
    }

    @Override
    public ExpansionSet getExpansionSet() {
        return ExpansionSet.VIRTUAL_BLOCK_4;
    }

    @Override
    protected String getStarshipTitle() {
        return Title.Rogue_Shadow;
    }
}
