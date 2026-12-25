package com.gempukku.swccgo.cards.set205.dark;

import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.cards.effects.usage.OncePerGameEffect;
import com.gempukku.swccgo.common.GameTextActionId;
import com.gempukku.swccgo.common.PlayCardOptionId;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.effects.PlaceCardOutOfPlayFromTableEffect;
import com.gempukku.swccgo.logic.effects.RetrieveCardEffect;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

/**
 * Set: Set 5
 * Text state: 205_18o (docs/legacy-versions.md "Text states")
 * <p>
 * Overseeing It Personally (V) as first published: deploys on an Imperial leader only; once per game, on any of them, may be
 * placed out of play to retrieve Vader.
 */
public class Card205_018o extends Card205_018 {
    public Card205_018o() {
        setGameText("Deploy on an Imperial leader. Opponent may not cancel or reduce Force drains at same battleground. Once per game, may place this Effect out of play to retrieve Vader.");
        setTextState(new TextState("205_18", "Printed",
                "PC card image uploaded by 8 July 2018 (Holotable 022435b); Virtual Set 5 released 23 November 2016",
                LocalDate.of(2016, 11, 23), LocalDate.of(2020, 5, 12)));
    }

    @Override
    protected Filter getGameTextValidDeployTargetFilter(SwccgGame game, PhysicalCard self, PlayCardOptionId playCardOptionId, boolean asReact) {
        return Filters.Imperial_leader;
    }

    @Override
    protected Filter getGameTextValidTargetFilterToRemainAttachedToAfterCrossingOver(final SwccgGame game, final PhysicalCard self, PlayCardOptionId playCardOptionId) {
        return Filters.Imperial_leader;
    }

    @Override
    protected List<TopLevelGameTextAction> getGameTextTopLevelActions(final String playerId, final SwccgGame game, final PhysicalCard self, int gameTextSourceCardId) {
        GameTextActionId gameTextActionId = GameTextActionId.OVERSEEING_IT_PERSONALLY__PLACE_OUT_OF_PLAY_TO_RETRIEVE_VADER;

        // Check condition(s)
        if (GameConditions.isOncePerGame(game, self, gameTextActionId)
                && GameConditions.canBePlacedOutOfPlay(game, self)) {

            final TopLevelGameTextAction action = new TopLevelGameTextAction(self, gameTextSourceCardId, gameTextActionId);
            action.setText("Place out of play to retrieve Vader");
            action.setActionMsg("Retrieve Vader");
            // Update usage limit(s)
            action.appendUsage(
                    new OncePerGameEffect(action));
            // Pay cost(s)
            action.appendCost(
                    new PlaceCardOutOfPlayFromTableEffect(action, self));
            // Perform result(s)
            action.appendEffect(
                    new RetrieveCardEffect(action, playerId, Filters.Vader));
            return Collections.singletonList(action);
        }
        return null;
    }
}
