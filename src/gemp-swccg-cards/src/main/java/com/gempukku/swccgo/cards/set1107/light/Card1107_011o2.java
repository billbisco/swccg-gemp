package com.gempukku.swccgo.cards.set1107.light;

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
import com.gempukku.swccgo.logic.effects.RetrieveForceEffect;
import com.gempukku.swccgo.logic.effects.choose.DeployCardFromReserveDeckEffect;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

/**
 * Title: Uh-oh! (V)
 * Text state: o2 (Players Committee card gallery (by 19 November 2007); docs/legacy-versions.md "Text states")
 * <p>
 * As the remastered slip, but the deployment from Reserve Deck has no limit per deploy phase.
 */
public class Card1107_011o2 extends Card1107_011 {
    public Card1107_011o2() {
        super();
        setGameText("Deploy on table. While you control Clak'dor VII, your musicians are power and forfeit +2. During your control phase, may retrieve 1 Force for each battleground site you control with a musician. May [download] one Clak'dor VII, Neb Dulo, or a musician. [Immune to Alter]");
        setTextState(new TextState("1107_11", "PC-E2",
                "Players Committee card gallery (by 19 November 2007)",
                LocalDate.of(2007, 11, 19), LocalDate.of(2009, 10, 2)));
    }

    @Override
    protected List<TopLevelGameTextAction> getGameTextTopLevelActions(final String playerId, SwccgGame game, final PhysicalCard self, int gameTextSourceCardId) {
        List<TopLevelGameTextAction> actions = new LinkedList<TopLevelGameTextAction>();

        GameTextActionId deployId = GameTextActionId.OVS__UH_OH__DEPLOY_CLAKDOR_OR_MUSICIAN;
        Filter deployFilter = Filters.or(Filters.Clakdor_VII_system, Filters.title("Neb Dulo"), Filters.musician);

        // No time frame is given, so there is no limit (Advanced Rulebook, the One Rule).
        if (GameConditions.canDeployCardFromReserveDeck(game, playerId, self, deployId)) {

            final TopLevelGameTextAction action = new TopLevelGameTextAction(self, gameTextSourceCardId, deployId);
            action.setText("Deploy card from Reserve Deck");
            action.setActionMsg("Deploy Clak'dor VII, Neb Dulo, or a musician from Reserve Deck");
            action.appendEffect(
                    new DeployCardFromReserveDeckEffect(action, deployFilter, true));
            actions.add(action);
        }

        if (GameConditions.isOnceDuringYourPhase(game, self, playerId, gameTextSourceCardId, Phase.CONTROL)) {
            final int amount = Filters.countTopLocationsOnTable(game, Filters.and(Filters.battleground_site, Filters.controlsWith(playerId, self, Filters.musician)));
            if (amount > 0) {
                final TopLevelGameTextAction action = new TopLevelGameTextAction(self, gameTextSourceCardId);
                action.setText("Retrieve " + amount + " Force");
                action.appendUsage(
                        new OncePerPhaseEffect(action));
                action.appendEffect(
                        new RetrieveForceEffect(action, playerId, amount));
                actions.add(action);
            }
        }

        return actions;
    }
}
