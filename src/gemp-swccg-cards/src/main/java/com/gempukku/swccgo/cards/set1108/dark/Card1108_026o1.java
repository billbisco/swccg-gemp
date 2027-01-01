package com.gempukku.swccgo.cards.set1108.dark;

import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.cards.effects.usage.OncePerTurnEffect;
import com.gempukku.swccgo.common.GameTextActionId;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.effects.choose.TakeCardIntoHandFromReserveDeckEffect;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

/**
 * Title: All Wrapped Up (V)
 * Text state: o1 (Players Committee errata post (9 November 2005); docs/legacy-versions.md "Text states")
 * <p>
 * Takes only Bounty from Reserve Deck, not any Effect with "Bounty" in its title.
 */
public class Card1108_026o1 extends Card1108_026o {
    public Card1108_026o1() {
        super();
        setGameText("Deploy on table. Your bounty hunter present may capture a just forfeited character. Once per turn, may [upload] Bounty, which may deploy on captives at non-prison sites. Whenever you collect a bounty, may take one retrieved card into hand; place bounty Effect out of play. Double Back is a Used Interrupt. [Immune to Alter]");
        setTextState(new TextState("1108_26", "PC-E1",
                "Players Committee errata post (9 November 2005)",
                LocalDate.of(2005, 11, 9), LocalDate.of(2006, 12, 4)));
    }

    @Override
    protected List<TopLevelGameTextAction> getGameTextTopLevelActions(final String playerId, SwccgGame game, final PhysicalCard self, int gameTextSourceCardId) {
        GameTextActionId gameTextActionId = GameTextActionId.LEGACY__ALL_WRAPPED_UP_V__TAKE_BOUNTY;
        if (GameConditions.isOncePerTurn(game, self, playerId, gameTextSourceCardId, gameTextActionId)
                && GameConditions.canTakeCardsIntoHandFromReserveDeck(game, playerId, self, gameTextActionId)) {
            final TopLevelGameTextAction action = new TopLevelGameTextAction(self, playerId, gameTextSourceCardId, gameTextActionId);
            action.setText("Take Bounty into hand from Reserve Deck");
            action.appendUsage(
                    new OncePerTurnEffect(action));
            action.appendEffect(
                    new TakeCardIntoHandFromReserveDeckEffect(action, playerId, Filters.Bounty, true));
            return Collections.singletonList(action);
        }
        return null;
    }
}
