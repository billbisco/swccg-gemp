package com.gempukku.swccgo.cards.set5.dark;

import com.gempukku.swccgo.cards.set5.light.Card5_065o;
import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.actions.PlayInterruptAction;
import com.gempukku.swccgo.logic.timing.Effect;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

/**
 * Set: Cloud City
 * Title: Force Field
 * Text state: o (as printed; docs/legacy-versions.md "Text states")
 * <p>
 * As printed, the LOST function "refers to anything that targets one of your characters during battle (not just weapons)"
 * (Decipher Glossary 2.0; the 2002 Glossary Supplement limited it to weapons). See Put That Down, Card5_065o.
 */
public class Card5_142o extends Card5_142 {
    public Card5_142o() {
        super();
        setGameText("USED: Cancel an attempt to target a Dark Jedi with a character weapon. LOST: If one of your characters was just targeted during a battle, use 3 Force to cancel the targeting.");
        setTextState(new TextState("5_142", "Printed",
                "Cloud City printing (Decipher, November 1997)",
                LocalDate.of(1997, 11, 1), LocalDate.of(2002, 1, 29)));
    }

    @Override
    protected List<PlayInterruptAction> getGameTextOptionalBeforeActions(final String playerId, SwccgGame game, final Effect effect, final PhysicalCard self) {
        List<PlayInterruptAction> actions = new LinkedList<PlayInterruptAction>(super.getGameTextOptionalBeforeActions(playerId, game, effect, self));
        PlayInterruptAction action = Card5_065o.getCancelTargetingAction(playerId, game, effect, self, CardSubtype.LOST);
        if (action != null) {
            actions.add(action);
        }
        return actions;
    }
}
