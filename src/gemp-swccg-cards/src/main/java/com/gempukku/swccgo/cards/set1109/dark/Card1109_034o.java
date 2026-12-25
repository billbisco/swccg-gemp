package com.gempukku.swccgo.cards.set1109.dark;

import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.cards.effects.usage.OncePerTurnEffect;
import com.gempukku.swccgo.common.GameTextActionId;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.effects.choose.DeployCardFromReserveDeckEffect;
import com.gempukku.swccgo.logic.timing.Effect;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

/**
 * Title: Establish Secret Base (V)
 * Text state: o (Original Virtual Set 9 slip (May 2005); docs/legacy-versions.md "Text states")
 * <p>
 * Also deploys Dyer, Hewex, Renz, Empire's New Order, Relentless Tracking or Well-earned Command.
 */
public class Card1109_034o extends Card1109_034 {
    public Card1109_034o() {
        super();
        setGameText("Deploy on Endor system if you control Bunker. At each Endor site you control with an AT-ST or Biker Scout, opponent's Force generation is canceled. Once per turn, you may [download] Dyer, Hewex, Renz, Aratech Corporation, Empire's New Order, Relentless Tracking, Well-earned Command, or an Effect with \"Endor\" in the lore or game text. [Immune to Alter]");
        setTextState(new TextState("1109_34", "Printed",
                "Original Virtual Set 9 slip (May 2005)",
                LocalDate.of(2005, 5, 1), LocalDate.of(2006, 12, 4)));
    }

    @Override
    protected List<TopLevelGameTextAction> getGameTextTopLevelActions(final String playerId, SwccgGame game, final PhysicalCard self, int gameTextSourceCardId) {
        GameTextActionId gameTextActionId = GameTextActionId.LEGACY__ESTABLISH_SECRET_BASE_V__DEPLOY_CARD;

        // Check condition(s)
        if (GameConditions.isOncePerTurn(game, self, playerId, gameTextSourceCardId, gameTextActionId)
                && GameConditions.canDeployCardFromReserveDeck(game, playerId, self, gameTextActionId)) {

            final TopLevelGameTextAction action = new TopLevelGameTextAction(self, gameTextSourceCardId, gameTextActionId);
            action.setText("Deploy card from Reserve Deck");
            action.setActionMsg("Deploy Dyer, Hewex, Renz, one of the named Effects, or an Effect with 'Endor' in lore or game text");
            // Update usage limit(s)
            action.appendUsage(
                    new OncePerTurnEffect(action));
            // Perform result(s)
            action.appendEffect(
                    new DeployCardFromReserveDeckEffect(action, Filters.or(Filters.title("Aratech Corporation"), Filters.titleContains("Dyer"), Filters.titleContains("Hewex"), Filters.titleContains("Renz"), Filters.Empires_New_Order, Filters.title("Relentless Tracking"), Filters.title("Well-earned Command"), Filters.and(Filters.Effect, Filters.or(Filters.loreContains("Endor"), Filters.loreContains("Endors"), Filters.gameTextContains("Endor"), Filters.gameTextContains("Endors")))), true));
            return Collections.singletonList(action);
        }
        return null;
    }
}
