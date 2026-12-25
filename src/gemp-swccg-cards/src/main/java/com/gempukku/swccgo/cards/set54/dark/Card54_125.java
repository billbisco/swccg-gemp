package com.gempukku.swccgo.cards.set54.dark;

import com.gempukku.swccgo.cards.set4.dark.Card4_125;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.actions.RequiredGameTextTriggerAction;
import com.gempukku.swccgo.logic.effects.AddUntilEndOfTurnModifierEffect;
import com.gempukku.swccgo.logic.modifiers.NonBattlegroundModifier;

import java.time.LocalDate;

/**
 * Set: Revised Dagobah
 * Title: Knowledge And Defense
 * Text state: white-border reprint (as reprinted; docs/legacy-versions.md "Text states")
 * <p>
 * The Revised reprint adds "(no locations are considered to be battlegrounds)" for the remainder of the turn. No
 * other text of the card has that.
 */
public class Card54_125 extends Card4_125 {
    public Card54_125() {
        super();
        setGameText("Insert in opponent's Reserve Deck. When Effect reaches top it is lost, but opponent may not initiate any battles (no locations are considered to be battlegrounds) for remainder of turn. (Immune to Alter.)");
        setTextState(new TextState("4_125", "Revised",
                "Revised Dagobah reprint (Decipher, December 1999)",
                LocalDate.of(1999, 12, 1), LocalDate.of(2002, 1, 29)));
    }

    @Override
    protected RequiredGameTextTriggerAction getGameTextInsertCardRevealed(SwccgGame game, final PhysicalCard self, final int gameTextSourceCardId) {
        RequiredGameTextTriggerAction action = super.getGameTextInsertCardRevealed(game, self, gameTextSourceCardId);
        // Perform result(s)
        action.appendEffect(
                new AddUntilEndOfTurnModifierEffect(action,
                        new NonBattlegroundModifier(self, Filters.location),
                        "Causes no locations to be considered battlegrounds"));
        return action;
    }
}
