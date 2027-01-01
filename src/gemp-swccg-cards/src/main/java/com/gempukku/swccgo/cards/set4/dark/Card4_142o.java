package com.gempukku.swccgo.cards.set4.dark;

import com.gempukku.swccgo.common.TextState;

import java.time.LocalDate;

/**
 * Set: Dagobah
 * Title: Frustration
 * Text state: o (as printed; docs/legacy-versions.md "Text states")
 * <p>
 * As printed opponent must deploy the targeted card itself, or it is lost; the current card (Card4_142) is
 * satisfied by, and takes, any card of the same title. The Glossary added "(if still in hand)" (Card4_142d): a
 * card that has gone from hand to a card pile can no longer be identified there, so that plays the same.
 * The print shows the red icon: it counts Dark Side Force icons. The Glossary of November 1998 made it Light Side.
 */
public class Card4_142o extends Card4_142d {
    public Card4_142o() {
        super();
        setGameText("During your control phase, glance at opponent's hand and target one non-Interrupt card you find there that has a deploy cost < total number of [Dark Side Force] icons on table. Opponent must deploy target by the end of your next turn, or it is lost.");
        setTextState(new TextState("4_142", "Printed",
                "Dagobah printing (Decipher, April 1997)",
                LocalDate.of(1997, 4, 1), LocalDate.of(1998, 11, 1)));
    }

    @Override
    protected boolean countsDarkSideForceIcons() {
        return true;
    }
}
