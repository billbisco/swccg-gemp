package com.gempukku.swccgo.cards.set3.light;

import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;

import java.time.LocalDate;

/**
 * Set: Hoth
 * Title: Infantry Mine
 * Text state: o (as printed, November 1996; docs/legacy-versions.md "Text states")
 * <p>
 * Text from swccg.com/wiki [[Infantry Mine]]; superseded by the Decipher Glossary Version 2.0 errata (November 1998), which still said "ability".
 * As printed the character is lost if destiny +2 > ability, not defense value (which may be armor).
 */
public class Card3_076o extends Card3_076 {
    public Card3_076o() {
        super();
        setGameText("Deploy at same exterior site as one of your mining droids. 'Explodes' if a character deploys or moves (without using a vehicle or starfighter) to same site. Draw destiny. Character lost if destiny +2 > ability. Infantry Mine is also lost.");
        setTextState(new TextState("3_76", "Printed",
                "Hoth printing (Decipher, November 1996)",
                LocalDate.of(1996, 11, 1), LocalDate.of(1998, 11, 1)));
    }

    @Override
    protected float getValueToExceed(SwccgGame game, PhysicalCard character) {
        return game.getModifiersQuerying().getAbility(game.getGameState(), character);
    }

    @Override
    protected String getValueToExceedText() {
        return "Ability";
    }
}
