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
 * Title: Blaster Scope
 * Text state: d (Decipher's errata; docs/legacy-versions.md "Text states")
 * <p>
 * Text from the wiki article [[Blaster Scope (Decipher Errata 1998)]] and its image (Premiere-D-blasterscope-Decipher-Errata-1998-glossary.png); superseded by the Players Committee errata "Deploy on your blaster".
 * Decipher's text deploys only on an Imperial Blaster or Blaster Rifle card; later texts allow any blaster.
 * Otherwise this state plays as the bare card (Card1_199).
 * The errata: Players Committee Advanced Rulebook 1.7.1, Appendix A (6 July 2007; the errata can be older).
 */
public class Card1_199d extends Card1_199 {
    public Card1_199d() {
        super();
        setGameText("Deploy on your Imperial Blaster or Blaster Rifle. Scope allows that weapon to target at an adjacent site.");
        setTextState(new TextState("1_199", "D-E1", "Decipher Glossary Version 2.0 (November 1998)",
                LocalDate.of(1998, 11, 1), LocalDate.of(2007, 7, 6)));
    }

    @Override
    protected Filter getGameTextValidDeployTargetFilter(SwccgGame game, PhysicalCard self, PlayCardOptionId playCardOptionId, boolean asReact) {
        return Filters.and(Filters.your(self), Filters.or(Filters.title("Imperial Blaster"), Filters.title("Blaster Rifle")));
    }
}
