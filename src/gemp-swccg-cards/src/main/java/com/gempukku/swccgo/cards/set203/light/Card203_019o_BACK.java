package com.gempukku.swccgo.cards.set203.light;

import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.cards.effects.usage.OncePerTurnEffect;
import com.gempukku.swccgo.common.GameTextActionId;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.effects.choose.DeployCardFromReserveDeckEffect;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

/**
 * Set: Set 3
 * Text state: 203_19o_BACK (docs/legacy-versions.md "Text states")
 * <p>
 * A Weakness Can Be Found as first published: downloads only a Tatooine battleground site (not Alderaan), with its own once
 * per turn limit (the 27 July 2016 errata made it one limit for both sides).
 */
public class Card203_019o_BACK extends Card203_019_BACK {
    public Card203_019o_BACK() {
        setGameText("While this side up, your total battle destiny is +X, where X = number of battlegrounds occupied by Rebels of ability < 4. Once per turn, may deploy a Tatooine battleground site from Reserve Deck; reshuffle. Once per turn, if you just won a battle, may retrieve 1 Force. Flip this card if you do not occupy a battleground site and a battleground system (or you do not control any locations).");
        setTextState(new TextState("203_19_BACK", "Printed",
                "Virtual Set 3, by 7 December 2015 (Set 3 design blog); Virtual Card Slips Master List, 6 August 2016",
                LocalDate.of(2015, 12, 7), LocalDate.of(2016, 7, 27)));
    }

    @Override
    protected List<TopLevelGameTextAction> getGameTextTopLevelActions(final String playerId, SwccgGame game, final PhysicalCard self, int gameTextSourceCardId) {
        GameTextActionId gameTextActionId = GameTextActionId.A_WEAKNESS_CAN_BE_FOUND__DOWNLOAD_TATOOINE_BATTLEGROUND_SITE;

        // Check condition(s)
        if (GameConditions.isOncePerTurn(game, self, playerId, gameTextSourceCardId, gameTextActionId)
                && GameConditions.canDeployCardFromReserveDeck(game, playerId, self, gameTextActionId)) {

            final TopLevelGameTextAction action = new TopLevelGameTextAction(self, gameTextSourceCardId, gameTextActionId);
            action.setText("Deploy card from Reserve Deck");
            action.setActionMsg("Deploy a Tatooine battleground site from Reserve Deck");
            // Update usage limit(s)
            action.appendUsage(
                    new OncePerTurnEffect(action));
            // Perform result(s)
            action.appendEffect(
                    new DeployCardFromReserveDeckEffect(action, Filters.Tatooine_site, Filters.battleground, true));
            return Collections.singletonList(action);
        }
        return null;
    }
}
