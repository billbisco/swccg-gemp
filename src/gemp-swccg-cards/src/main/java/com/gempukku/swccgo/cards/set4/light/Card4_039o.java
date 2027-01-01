package com.gempukku.swccgo.cards.set4.light;

import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.timing.EffectResult;

import java.time.LocalDate;

/**
 * Set: Dagobah
 * Title: Stone Pile
 * Text state: o (as printed; docs/legacy-versions.md "Text states")
 * <p>
 * As printed the cards return to opponent's hand only "if Effect canceled"; if Stone Pile leaves table another way
 * (e.g. it is lost), the cards beneath it do not return. The Players Committee changed it to "if Effect leaves
 * table" (the current card, Card4_039).
 */
public class Card4_039o extends Card4_039 {
    public Card4_039o() {
        super();
        setLore("'Use the Force. Yes. . . Now, the stone. Feel it.'");
        setGameText("Use 2 Force to deploy on any Dagobah site. Randomly select two cards from opponent's hand and place them, unseen, face down beneath Stone Pile. If opponent occupies this site, Effect canceled. If Effect canceled, cards return to opponent's hand.");
        setTextState(new TextState("4_39", "Printed",
                "Dagobah printing (Decipher, April 1997)",
                LocalDate.of(1997, 4, 1), LocalDate.of(2013, 4, 16)));
    }

    @Override
    protected boolean doStackedCardsReturnToHand(SwccgGame game, EffectResult effectResult, PhysicalCard self) {
        return effectResult.getType() == EffectResult.Type.ABOUT_TO_BE_CANCELED_ON_TABLE
                && super.doStackedCardsReturnToHand(game, effectResult, self);
    }
}
