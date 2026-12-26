package com.gempukku.swccgo.cards.set1109.light;

import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.cards.effects.usage.OncePerTurnEffect;
import com.gempukku.swccgo.common.GameTextActionId;
import com.gempukku.swccgo.common.PlayCardOptionId;
import com.gempukku.swccgo.common.SpotOverride;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.TriggerConditions;
import com.gempukku.swccgo.logic.actions.OptionalGameTextTriggerAction;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.effects.CancelDestinyEffect;
import com.gempukku.swccgo.logic.effects.LoseForceEffect;
import com.gempukku.swccgo.logic.effects.ShuffleReserveDeckEffect;
import com.gempukku.swccgo.logic.timing.EffectResult;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

/**
 * Title: I'm With You Too (V)
 * Text state: o (Original Virtual Set 9 slip (May 2005); docs/legacy-versions.md "Text states")
 * <p>
 * Any Throne Room; cancels any battle destiny, as often as you pay 3 Force; with Luke captive and Emperor here you may shuffle opponent's Reserve Deck each turn.
 * Superseded by the Players Committee sheet of Virtual Set 9 (text of 17 September 2007).
 */
public class Card1109_010o extends Card1109_010 {
    public Card1109_010o() {
        super();
        setGameText("Deploy on Luke (even if a captive) or any Throne Room; recirculate. Your duel destinies are +1. You may lose 3 Force to cancel a battle destiny. If Luke a captive and Emperor here, once per turn you may shuffle opponent's Reserve Deck.");
        setTextState(new TextState("1109_10", "Printed",
                "Original Virtual Set 9 slip (May 2005)",
                LocalDate.of(2005, 5, 1), LocalDate.of(2007, 9, 17)));
    }

    private static final Filter THRONE_ROOM = Filters.and(Filters.site, Filters.titleContains("Throne Room"));

    @Override
    protected Filter getGameTextValidDeployTargetFilter(SwccgGame game, PhysicalCard self, PlayCardOptionId playCardOptionId, boolean asReact) {
        return Filters.or(Filters.Luke, THRONE_ROOM);
    }

    @Override
    protected Filter getGameTextValidTargetFilterToRemainAttachedToAfterCrossingOver(final SwccgGame game, final PhysicalCard self, PlayCardOptionId playCardOptionId) {
        return Filters.or(Filters.Luke, THRONE_ROOM);
    }

    @Override
    protected List<OptionalGameTextTriggerAction> getGameTextOptionalAfterTriggers(final String playerId, final SwccgGame game, final EffectResult effectResult, final PhysicalCard self, int gameTextSourceCardId) {
        List<OptionalGameTextTriggerAction> actions = new LinkedList<OptionalGameTextTriggerAction>();
        GameTextActionId id1 = GameTextActionId.OTHER_CARD_ACTION_1;
        if (TriggerConditions.isBattleDestinyJustDrawn(game, effectResult) && GameConditions.canCancelDestiny(game, playerId)) {
            final OptionalGameTextTriggerAction action1 = new OptionalGameTextTriggerAction(self, gameTextSourceCardId, id1);
            action1.setText("Lose 3 Force to cancel battle destiny");
            action1.appendCost(
                    new LoseForceEffect(action1, playerId, 3, true));
            action1.appendEffect(
                    new CancelDestinyEffect(action1));
            actions.add(action1);
        }
        return actions;
    }

    @Override
    protected List<TopLevelGameTextAction> getGameTextTopLevelActions(final String playerId, final SwccgGame game, final PhysicalCard self, int gameTextSourceCardId) {
        List<TopLevelGameTextAction> actions = new LinkedList<TopLevelGameTextAction>();
        GameTextActionId id2 = GameTextActionId.OTHER_CARD_ACTION_2;
        if (GameConditions.isOncePerTurn(game, self, playerId, gameTextSourceCardId, id2)
                && Filters.canSpot(game, self, SpotOverride.INCLUDE_CAPTIVE, Filters.and(Filters.Luke, Filters.captive)) && Filters.canSpot(game, self, Filters.and(Filters.Emperor, Filters.here(self))) && GameConditions.hasReserveDeck(game, game.getOpponent(playerId))) {
            final TopLevelGameTextAction action2 = new TopLevelGameTextAction(self, gameTextSourceCardId, id2);
            action2.setText("Shuffle opponent's Reserve Deck");
            action2.appendUsage(
                    new OncePerTurnEffect(action2));
            action2.appendEffect(
                    new ShuffleReserveDeckEffect(action2, playerId, game.getOpponent(playerId)));
            actions.add(action2);
        }
        return actions;
    }
}
