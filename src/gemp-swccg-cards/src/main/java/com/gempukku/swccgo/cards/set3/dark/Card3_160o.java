package com.gempukku.swccgo.cards.set3.dark;

import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;

import java.time.LocalDate;

/**
 * Set: Hoth
 * Title: Infantry Mine
 * Text state: o (as printed; docs/legacy-versions.md "Text states")
 * <p>
 * As printed the character is lost if destiny +2 > ability. Decipher Glossary 2.0 (November 1998) changed it to
 * defense value (the current card, Card3_160), which differs for a character with armor (docs/legacy-versions.md,
 * "Printed weapons"). A character that moves "across" the site (added later) does not stop there, so that plays as
 * the current card.
 */
public class Card3_160o extends Card3_160 {
    public Card3_160o() {
        super();
        setGameText("Deploy at same exterior site as one of your mining droids. 'Explodes' if a character deploys or moves (without using a vehicle or starfighter) to same site. Draw destiny. Character lost if destiny +2 > ability. Infantry Mine is also lost.");
        setTextState(new TextState("3_160", "Printed",
                "Hoth printing (Decipher, November 1996)",
                LocalDate.of(1996, 11, 1), LocalDate.of(1998, 11, 1)));
    }

    @Override
    protected float getValueToExceed(SwccgGame game, PhysicalCard character) {
        return game.getModifiersQuerying().getAbility(game.getGameState(), character);
    }

    @Override
    protected String getValueToExceedName() {
        return "Ability";
    }
}
