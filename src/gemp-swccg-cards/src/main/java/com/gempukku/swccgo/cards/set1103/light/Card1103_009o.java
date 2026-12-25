package com.gempukku.swccgo.cards.set1103.light;

import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.cards.effects.usage.OncePerGameEffect;
import com.gempukku.swccgo.common.GameTextActionId;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.effects.ExchangeCardFromLostPileWithStackedCardEffect;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

/**
 * Title: For Luck (V)
 * Text state: o (Original Virtual Set 3 slip (by 4 February 2003); docs/legacy-versions.md "Text states")
 * <p>
 * Once per game, also exchanges a card in opponent's Lost Pile with one on their Colo Claw Fish.
 */
public class Card1103_009o extends Card1103_009 {
    public Card1103_009o() {
        super();
        setGameText("Deploy on table. Once during your control phase, if opponent occupies a non-battleground location, may peek at the top two cards of your Reserve Deck and take one into hand. Once per game, may exchange one card in opponent's Lost Pile with a card on their Colo Claw Fish. [Immune to Alter]");
        setTextState(new TextState("1103_9", "Printed",
                "Original Virtual Set 3 slip (by 4 February 2003)",
                LocalDate.of(2003, 2, 4), LocalDate.of(2006, 12, 4)));
    }

    @Override
    protected List<TopLevelGameTextAction> getGameTextTopLevelActions(final String playerId, SwccgGame game, final PhysicalCard self, int gameTextSourceCardId) {
        List<TopLevelGameTextAction> actions = new LinkedList<TopLevelGameTextAction>();
        List<TopLevelGameTextAction> peek = super.getGameTextTopLevelActions(playerId, game, self, gameTextSourceCardId);
        if (peek != null)
            actions.addAll(peek);
        String opponent = game.getOpponent(playerId);
        GameTextActionId exchangeId = GameTextActionId.EARLIER_VERSION__ONCE_PER_GAME_1;
        // Check condition(s)
        if (GameConditions.isOncePerGame(game, self, exchangeId)
                && GameConditions.hasLostPile(game, opponent)
                && GameConditions.canSpot(game, self, Filters.and(Filters.opponents(self), Filters.Colo_Claw_Fish))) {
            final TopLevelGameTextAction action = new TopLevelGameTextAction(self, playerId, gameTextSourceCardId, exchangeId);
            action.setText("Exchange Lost Pile card with Colo Claw Fish");
            action.setActionMsg("Exchange a card in opponent's Lost Pile with a card on their Colo Claw Fish");
            action.appendUsage(
                    new OncePerGameEffect(action));
            action.appendEffect(
                    new ExchangeCardFromLostPileWithStackedCardEffect(action, opponent, Filters.any,
                            Filters.and(Filters.opponents(self), Filters.Colo_Claw_Fish), Filters.any, true));
            actions.add(action);
        }
        return actions;
    }
}
