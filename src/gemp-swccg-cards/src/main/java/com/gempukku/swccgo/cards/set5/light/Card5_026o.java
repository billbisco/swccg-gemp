package com.gempukku.swccgo.cards.set5.light;

import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.TriggerConditions;
import com.gempukku.swccgo.logic.actions.OptionalGameTextTriggerAction;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.effects.LookAtUsedPileEffect;
import com.gempukku.swccgo.logic.timing.EffectResult;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

/**
 * Set: Cloud City
 * Title: Hindsight
 * Text state: o (as printed; docs/legacy-versions.md "Text states")
 * <p>
 * As printed, Hindsight lets you examine your Used Pile at the end of every turn (either player's), not once during each
 * draw phase.
 */
public class Card5_026o extends Card5_026 {
    public Card5_026o() {
        super();
        setGameText("Deploy on C-3PO. Eyes In The Dark, The Professor, Mantellian Savrip and Hopping Mad are immune to Alter. Also, at the end of every turn, unless C-3PO is present with a Wookiee, you may examine the cards in your Used Pile. (Immune to Alter.)");
        setTextState(new TextState("5_26", "Printed",
                "Cloud City printing (Decipher, November 1997)",
                LocalDate.of(1997, 11, 1), LocalDate.of(2002, 1, 29)));
    }

    @Override
    protected List<TopLevelGameTextAction> getGameTextTopLevelActions(final String playerId, SwccgGame game, final PhysicalCard self, int gameTextSourceCardId) {
        // As printed: at the end of every turn (trigger below), not during the draw phase
        return null;
    }

    @Override
    protected List<OptionalGameTextTriggerAction> getGameTextOptionalAfterTriggers(final String playerId, SwccgGame game, EffectResult effectResult, final PhysicalCard self, int gameTextSourceCardId) {
        // Check condition(s): the end of the draw phase is the last moment before the players re-circulate at the end of the turn
        if (TriggerConditions.isEndOfEachPhase(game, effectResult, Phase.DRAW)
                && GameConditions.hasUsedPile(game, playerId)
                && !GameConditions.isPresentWith(game, self, Filters.Wookiee)) {

            final OptionalGameTextTriggerAction action = new OptionalGameTextTriggerAction(self, gameTextSourceCardId);
            action.setText("Examine Used Pile");
            // Perform result(s)
            action.appendEffect(
                    new LookAtUsedPileEffect(action, playerId, playerId));
            return Collections.singletonList(action);
        }
        return null;
    }
}
