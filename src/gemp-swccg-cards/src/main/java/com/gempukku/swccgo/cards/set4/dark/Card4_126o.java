package com.gempukku.swccgo.cards.set4.dark;

import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.cards.effects.usage.OncePerPhaseEffect;
import com.gempukku.swccgo.common.GameTextActionId;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.TriggerConditions;
import com.gempukku.swccgo.logic.actions.RequiredGameTextTriggerAction;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.effects.LoseForceEffect;
import com.gempukku.swccgo.logic.modifiers.querying.Force;
import com.gempukku.swccgo.logic.timing.EffectResult;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

/**
 * Set: Dagobah
 * Title: Location, Location, Location
 * Text state: o (as printed; docs/legacy-versions.md "Text states")
 * <p>
 * As printed each player "must choose to either deploy a location or lose 1 Force" during their deploy phase, so
 * that player may lose the 1 Force at any time during the phase; it is lost at the end of the phase if they have
 * done neither. On the current card (Card4_126) it is lost only at the end of the phase.
 */
public class Card4_126o extends Card4_126 {
    public Card4_126o() {
        super();
        setGameText("Deploy on table. During each player's deploy phase, that player must choose to either deploy a location or lose 1 Force. Effect canceled if any player deploys three or more locations in a single turn.");
        setTextState(new TextState("4_126", "Printed",
                "Dagobah printing (Decipher, April 1997)",
                LocalDate.of(1997, 4, 1), LocalDate.of(2013, 4, 16)));
    }

    @Override
    protected List<TopLevelGameTextAction> getGameTextTopLevelActions(final String playerId, SwccgGame game, final PhysicalCard self, int gameTextSourceCardId) {
        return getLoseForceAction(playerId, game, self, gameTextSourceCardId);
    }

    @Override
    protected List<TopLevelGameTextAction> getOpponentsCardGameTextTopLevelActions(final String playerId, SwccgGame game, final PhysicalCard self, int gameTextSourceCardId) {
        return getLoseForceAction(playerId, game, self, gameTextSourceCardId);
    }

    private List<TopLevelGameTextAction> getLoseForceAction(String playerId, SwccgGame game, PhysicalCard self, int gameTextSourceCardId) {
        GameTextActionId gameTextActionId = GameTextActionId.OTHER_CARD_ACTION_1;

        // Check condition(s)
        if (GameConditions.isOnceDuringYourPhase(game, self, playerId, gameTextSourceCardId, gameTextActionId, Phase.DEPLOY)
                && !GameConditions.hasDeployedAtLeastXCardsThisTurn(game, playerId, 1, Filters.location)) {

            TopLevelGameTextAction action = new TopLevelGameTextAction(self, playerId, gameTextSourceCardId, gameTextActionId);
            action.setText("Lose 1 Force");
            action.setActionMsg("Lose 1 Force instead of deploying a location");
            // Update usage limit(s)
            action.appendUsage(
                    new OncePerPhaseEffect(action));
            // Perform result(s)
            action.appendEffect(
                    new LoseForceEffect(action, playerId, 1));
            return Collections.singletonList(action);
        }
        return null;
    }

    @Override
    protected List<RequiredGameTextTriggerAction> getGameTextRequiredAfterTriggers(final SwccgGame game, EffectResult effectResult, final PhysicalCard self, int gameTextSourceCardId) {
        String currentPlayer = game.getGameState().getCurrentPlayerId();

        // Check condition(s)
        // The player already chose to lose 1 Force during this deploy phase
        if (TriggerConditions.isEndOfPlayersPhase(game, effectResult, Phase.DEPLOY, currentPlayer)
                && !GameConditions.isOnceDuringYourPhase(game, self, currentPlayer, gameTextSourceCardId, GameTextActionId.OTHER_CARD_ACTION_1, Phase.DEPLOY)) {
            return null;
        }
        return super.getGameTextRequiredAfterTriggers(game, effectResult, self, gameTextSourceCardId);
    }
}
