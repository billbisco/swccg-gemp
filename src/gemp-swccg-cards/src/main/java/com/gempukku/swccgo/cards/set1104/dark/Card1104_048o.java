package com.gempukku.swccgo.cards.set1104.dark;

import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.cards.effects.usage.OncePerTurnEffect;
import com.gempukku.swccgo.common.GameTextActionId;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.effects.choose.DeployCardToLocationFromReserveDeckEffect;
import com.gempukku.swccgo.logic.modifiers.querying.ModifiersQuerying;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

/**
 * Title: Stalker (V)
 * Text state: o (Original Virtual Set 4 slip (by 4 February 2003); docs/legacy-versions.md "Text states")
 * <p>
 * Any Probe Droid.
 */
public class Card1104_048o extends Card1104_048 {
    public Card1104_048o() {
        super();
        setGameText("May add 6 pilots, 8 passengers, 2 vehicles and 4 TIEs. Has ship-docking capability. Permanent pilot provides ability of 2. Once per turn, may [download] Probe Droid to a related site.");
        setTextState(new TextState("1104_48", "Printed",
                "Original Virtual Set 4 slip (by 4 February 2003)",
                LocalDate.of(2003, 2, 4), LocalDate.of(2006, 12, 4)));
    }

    @Override
    protected List<TopLevelGameTextAction> getGameTextTopLevelActions(final String playerId, SwccgGame game, final PhysicalCard self, int gameTextSourceCardId) {
        GameTextActionId gameTextActionId = GameTextActionId.OVS__STALKER__DEPLOY_PROBE_DROID;

        Filter virtualProbeDroid = new Filter() {
            @Override
            public boolean accepts(GameState gameState, ModifiersQuerying modifiersQuerying, PhysicalCard physicalCard) {
                return physicalCard.getBlueprint() != null
                        &&  Filters.probe_droid.accepts(gameState, modifiersQuerying, physicalCard);
            }
        };

        if (GameConditions.isOncePerTurn(game, self, playerId, gameTextSourceCardId, gameTextActionId)
                && GameConditions.canDeployCardFromReserveDeck(game, playerId, self, gameTextActionId)) {

            final TopLevelGameTextAction action = new TopLevelGameTextAction(self, gameTextSourceCardId, gameTextActionId);
            action.setText("Deploy Probe Droid from Reserve Deck");
            action.setActionMsg("Deploy a [Virtual] Probe Droid to a related site from Reserve Deck");
            action.appendUsage(
                    new OncePerTurnEffect(action));
            action.appendEffect(
                    new DeployCardToLocationFromReserveDeckEffect(action,
                            virtualProbeDroid,
                            Filters.relatedSite(self), true));
            return Collections.singletonList(action);
        }
        return null;
    }
}
