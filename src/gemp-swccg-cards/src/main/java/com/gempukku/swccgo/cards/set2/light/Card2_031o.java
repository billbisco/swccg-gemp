package com.gempukku.swccgo.cards.set2.light;

import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;

import java.time.LocalDate;
import java.util.Collection;

/**
 * Set: A New Hope
 * Title: Commence Recharging
 * Text state: o (as printed, July 1996; docs/legacy-versions.md "Text states")
 * <p>
 * Text from the wiki article [[Commence Recharging]] and its image (ANH-L-commencerecharging-decipher-archive.gif); superseded by Decipher's Glossary Version 2.0 errata (November 1998).
 * As printed, the Effect is canceled when the Superlaser is fired at anything (e.g. a starship); the errata cancels it only when fired at a system.
 * Otherwise this state plays as the bare card (Card2_031).
 */
public class Card2_031o extends Card2_031 {
    public Card2_031o() {
        super();
        setGameText("Deploy on Superlaser. To fire Superlaser at a planet, opponent must first 'charge' it by accumulating 8 Force cards here. When fired, Effect is canceled. If Effect canceled, accumulated Force is placed in Used Pile.");
        setTextState(new TextState("2_31", "Printed", "A New Hope printing (Decipher, July 1996)",
                LocalDate.of(1996, 7, 1), LocalDate.of(1998, 11, 1)));
    }

    @Override
    protected boolean isCanceledWhenFiredAt(SwccgGame game, Collection<PhysicalCard> targets) {
        return true;
    }
}
