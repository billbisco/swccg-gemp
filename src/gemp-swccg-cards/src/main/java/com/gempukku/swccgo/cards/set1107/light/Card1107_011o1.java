package com.gempukku.swccgo.cards.set1107.light;

import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.cards.conditions.OccupiesCondition;
import com.gempukku.swccgo.cards.effects.usage.OncePerPhaseEffect;
import com.gempukku.swccgo.common.GameTextActionId;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.effects.RetrieveForceEffect;
import com.gempukku.swccgo.logic.effects.choose.DeployCardFromReserveDeckEffect;
import com.gempukku.swccgo.logic.evaluators.BaseEvaluator;
import com.gempukku.swccgo.logic.evaluators.Evaluator;
import com.gempukku.swccgo.logic.modifiers.DestinyModifier;
import com.gempukku.swccgo.logic.modifiers.ForfeitModifier;
import com.gempukku.swccgo.logic.modifiers.MayNotPlayModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;
import com.gempukku.swccgo.logic.modifiers.PowerModifier;
import com.gempukku.swccgo.logic.modifiers.querying.ModifiersQuerying;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

/**
 * Title: Uh-oh! (V)
 * Text state: o1 (Original Virtual Set 7 slip (12 October 2004); docs/legacy-versions.md "Text states")
 * <p>
 * Musicians boost each other (limit +3), are destiny +2 while you occupy Clak'dor VII, and retrieve 1 Force for each battleground you control with one.
 */
public class Card1107_011o1 extends Card1107_011 {
    public Card1107_011o1() {
        super();
        setGameText("Deploy on table. You may [download] Clak'dor VII, Neb Dulo, or a musician. Your musicians are power and forfeit +1 (limit +3) for every other musician present at the same site. If you occupy Clak'dor VII, your musicians are destiny +2. Never Tell Me The Odds may not be played. During your control phase, you may retrieve 1 Force for each battleground you control with a musician. [Immune to Alter]");
        setTextState(new TextState("1107_11", "PC-E1",
                "Original Virtual Set 7 slip (12 October 2004)",
                LocalDate.of(2004, 10, 12), LocalDate.of(2006, 12, 4)));
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, final PhysicalCard self) {
        String playerId = self.getOwner();
        String opponent = game.getOpponent(playerId);
        List<Modifier> modifiers = new LinkedList<Modifier>();
        Filter yourMusicians = Filters.and(Filters.your(self), Filters.musician);
        final Evaluator otherMusicians = new BaseEvaluator() {
            @Override
            public float evaluateExpression(GameState gameState, ModifiersQuerying modifiersQuerying, PhysicalCard cardAffected) {
                int others = Filters.countActive(gameState.getGame(), self, Filters.and(Filters.musician, Filters.other(cardAffected), Filters.present(cardAffected), Filters.atSameSite(cardAffected)));
                return Math.min(3, others);
            }
        };
        modifiers.add(new PowerModifier(self, yourMusicians, otherMusicians));
        modifiers.add(new ForfeitModifier(self, yourMusicians, otherMusicians));
        modifiers.add(new DestinyModifier(self, yourMusicians, new OccupiesCondition(playerId, Filters.Clakdor_VII_system), 2));
        modifiers.add(new MayNotPlayModifier(self, Filters.title("Never Tell Me The Odds")));
        return modifiers;
    }

    @Override
    protected List<TopLevelGameTextAction> getGameTextTopLevelActions(final String playerId, final SwccgGame game, final PhysicalCard self, int gameTextSourceCardId) {
        List<TopLevelGameTextAction> actions = new LinkedList<TopLevelGameTextAction>();
        final int sites = Filters.countTopLocationsOnTable(game, Filters.and(Filters.battleground, Filters.controlsWith(playerId, self, Filters.musician)));
        GameTextActionId id1 = GameTextActionId.EARLIER_VERSION__SEARCH_1;
        if (GameConditions.isOnceDuringYourPhase(game, self, playerId, gameTextSourceCardId, id1, Phase.DEPLOY)
                && GameConditions.canDeployCardFromReserveDeck(game, playerId, self, id1)) {
            final TopLevelGameTextAction action1 = new TopLevelGameTextAction(self, gameTextSourceCardId, id1);
            action1.setText("Deploy Clak'dor VII, Neb Dulo, or a musician from Reserve Deck");
            action1.appendUsage(
                    new OncePerPhaseEffect(action1));
            action1.appendEffect(
                    new DeployCardFromReserveDeckEffect(action1, Filters.or(Filters.Clakdor_VII_system, Filters.title("Neb Dulo"), Filters.musician), true));
            actions.add(action1);
        }
        GameTextActionId id2 = GameTextActionId.OTHER_CARD_ACTION_2;
        if (GameConditions.isOnceDuringYourPhase(game, self, playerId, gameTextSourceCardId, id2, Phase.CONTROL)
                && sites > 0) {
            final TopLevelGameTextAction action2 = new TopLevelGameTextAction(self, gameTextSourceCardId, id2);
            action2.setText("Retrieve Force");
            action2.appendUsage(
                    new OncePerPhaseEffect(action2));
            action2.appendEffect(
                    new RetrieveForceEffect(action2, playerId, sites));
            actions.add(action2);
        }
        return actions;
    }
}
