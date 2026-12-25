package com.gempukku.swccgo.cards.set1105.light;

import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.cards.effects.usage.OncePerPhaseEffect;
import com.gempukku.swccgo.common.GameTextActionId;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.effects.LoseForceEffect;
import com.gempukku.swccgo.logic.effects.choose.DeployCardFromReserveDeckEffect;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

/**
 * Title: Asteroids Do Not Concern Me (V)
 * Text state: o (Original Virtual Set 5 slip (30 May 2003); docs/legacy-versions.md "Text states")
 * <p>
 * Counts every battleground asteroid sector you control, not only Asteroid Fields, and deploys one card per deploy phase.
 */
public class Card1105_001o extends Card1105_001 {
    public Card1105_001o() {
        super();
        setGameText("Deploy on table. Once during each of your deploy phases, you may [download] Rycar's Run or one asteroid sector. Asteroid Sanctuary is canceled. Whenever you complete Rycar's Run, place it out of play. During your control phase, opponent loses 1 Force for each battleground asteroid sector you control (limit 3). [Immune to Alter]");
        setTextState(new TextState("1105_1", "Printed",
                "Original Virtual Set 5 slip (30 May 2003)",
                LocalDate.of(2003, 5, 30), LocalDate.of(2006, 12, 4)));
    }

    @Override
    protected List<TopLevelGameTextAction> getGameTextTopLevelActions(final String playerId, SwccgGame game, final PhysicalCard self, int gameTextSourceCardId) {
        List<TopLevelGameTextAction> actions = new LinkedList<TopLevelGameTextAction>();
        String opponent = game.getOpponent(playerId);

        if (GameConditions.isOnceDuringYourPhase(game, self, playerId, gameTextSourceCardId, Phase.CONTROL)) {
            int forceToLose = asteroidFieldForceLoss(game, playerId);
            if (forceToLose > 0) {
                TopLevelGameTextAction action = new TopLevelGameTextAction(self, gameTextSourceCardId);
                action.setText("Make opponent lose " + forceToLose + " Force");
                action.appendUsage(
                        new OncePerPhaseEffect(action));
                action.appendEffect(
                        new LoseForceEffect(action, opponent, forceToLose));
                actions.add(action);
            }
        }

        GameTextActionId deployId = GameTextActionId.LEGACY__ASTEROIDS_DO_NOT_CONCERN_ME_V__DEPLOY_RYCARS_RUN_OR_ASTEROID_SECTOR;
        Filter deployFilter = Filters.or(Filters.Rycars_Run, Filters.asteroid_sector);
        if (GameConditions.isOnceDuringYourPhase(game, self, playerId, gameTextSourceCardId, deployId, Phase.DEPLOY)
                && GameConditions.canDeployCardFromReserveDeck(game, playerId, self, deployId)) {
            TopLevelGameTextAction action = new TopLevelGameTextAction(self, playerId, gameTextSourceCardId, deployId);
            action.setText("Deploy Rycar's Run or asteroid sector");
            action.setActionMsg("Deploy a Rycar's Run or asteroid sector from Reserve Deck");
            action.appendUsage(
                    new OncePerPhaseEffect(action));
            action.appendEffect(
                    new DeployCardFromReserveDeckEffect(action, deployFilter, true));
            actions.add(action);
        }

        return actions;
    }

    protected int asteroidFieldForceLoss(SwccgGame game, String playerId) {
        return Math.min(3, Filters.countTopLocationsOnTable(game, Filters.and(Filters.asteroid_sector, Filters.battleground, Filters.controls(playerId))));
    }
}
