package com.gempukku.swccgo.cards.set3.dark;

import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.actions.PlayInterruptAction;
import com.gempukku.swccgo.logic.effects.AddUntilEndOfTurnModifierEffect;
import com.gempukku.swccgo.logic.modifiers.MayMakeAdditionalMovesModifier;
import java.time.LocalDate;

/**
 * Set: Hoth
 * Title: ComScan Detection
 * Text state: o (as printed, November 1996; docs/legacy-versions.md "Text states")
 * <p>
 * Text from the card scan, swccg.com/wiki [[ComScan Detection]]; superseded by the Players Committee errata of 16 April
 * 2013, which changed "(at normal use of the Force)" to "(as a regular move)".
 * As printed the move is not the card's regular move, as with Shawn Valdez (Card3_019o): a vehicle or starship that already
 * moved may move, and one that did not may still move later in the turn.
 */
public class Card3_119o extends Card3_119 {
    public Card3_119o() {
        super();
        setGameText("If opponent just moved a character, vehicle or starship as a 'react' to a location, you may immediately move one vehicle or starship, if within range, to that location (at normal use of the Force).");
        setTextState(new TextState("3_119", "Printed",
                "Hoth printing (Decipher, November 1996)",
                LocalDate.of(1996, 11, 1), LocalDate.of(2013, 4, 16)));
    }

    /** A card that already moved this turn makes an additional move. */
    @Override
    protected boolean isAdditionalMove(SwccgGame game, PhysicalCard cardToMove) {
        return game.getModifiersQuerying().hasPerformedRegularMoveThisTurn(cardToMove);
    }

    /** One that did not move yet keeps its regular move for later this turn. */
    @Override
    protected void beforeMove(PlayInterruptAction action, SwccgGame game, PhysicalCard self, PhysicalCard cardToMove) {
        if (!isAdditionalMove(game, cardToMove)) {
            action.appendEffect(
                    new AddUntilEndOfTurnModifierEffect(action, new MayMakeAdditionalMovesModifier(self, cardToMove, 1), null));
        }
    }
}
