package com.gempukku.swccgo.cards.set5.dark;

import com.gempukku.swccgo.cards.set5.light.Card5_050o;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.actions.PlayInterruptAction;
import com.gempukku.swccgo.logic.timing.EffectResult;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

/**
 * Set: Cloud City
 * Title: End This Destructive Conflict
 * Text state: o (as printed; docs/legacy-versions.md "Text states")
 * <p>
 * As printed, the LOST function cancels one of opponent's battle destiny draws before battle destiny is drawn, instead of
 * one just drawn (see Higher Ground, Card5_050o).
 */
public class Card5_139o extends Card5_139 {
    public Card5_139o() {
        super();
        setGameText("USED: During a battle at a site, instead of firing one character weapon, cause one opponent's character present to be power -4 until end of turn. LOST: During a battle at a site, before battle destiny is drawn, use 3 Force to cancel one battle destiny.");
        setTextState(new TextState("5_139", "Printed",
                "Cloud City printing (Decipher, November 1997)",
                LocalDate.of(1997, 11, 1), LocalDate.of(1998, 11, 1)));
    }

    @Override
    protected List<PlayInterruptAction> getGameTextTopLevelActions(final String playerId, SwccgGame game, final PhysicalCard self) {
        List<PlayInterruptAction> actions = new LinkedList<PlayInterruptAction>();
        List<PlayInterruptAction> usedActions = super.getGameTextTopLevelActions(playerId, game, self);
        if (usedActions != null) {
            actions.addAll(usedActions);
        }
        PlayInterruptAction lostAction = Card5_050o.getCancelBattleDestinyBeforeDrawnAction(playerId, game, self);
        if (lostAction != null) {
            actions.add(lostAction);
        }
        return actions;
    }

    @Override
    protected List<PlayInterruptAction> getGameTextOptionalAfterActions(final String playerId, SwccgGame game, EffectResult effectResult, final PhysicalCard self) {
        // As printed: one battle destiny is canceled before battle destiny is drawn, not a battle destiny just drawn
        return null;
    }
}
