package com.gempukku.swccgo.cards.set1111.dark;

import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.PlayCardOptionId;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.actions.RequiredGameTextTriggerAction;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.conditions.TrueCondition;
import com.gempukku.swccgo.logic.evaluators.BaseEvaluator;
import com.gempukku.swccgo.logic.modifiers.InitiateBattleCostModifier;
import com.gempukku.swccgo.logic.modifiers.LimitForceGenerationModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;
import com.gempukku.swccgo.logic.modifiers.querying.ModifiersQuerying;
import com.gempukku.swccgo.logic.timing.EffectResult;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

/**
 * Title: Emperor's Power (V)
 * Text state: o (Original Virtual Set 11 slip (24 December 2005); docs/legacy-versions.md "Text states")
 * <p>
 * A different card: deploys on a system, cancels opponent's Force generation bonuses there, and makes opponent use +1 Force for each of their characters to initiate a battle.
 */
public class Card1111_018o extends Card1111_018 {
    public Card1111_018o() {
        super();
        setGameText("Deploy on a system (may not be relocated). Opponent's Force generation bonuses here are canceled. For opponent to initiate battle at a location, they must use +X Force, where X = number of opponent's characters at that location.");
        addKeywords(Keyword.DEPLOYS_ON_LOCATION);
        setTextState(new TextState("1111_18", "Printed",
                "Original Virtual Set 11 slip (24 December 2005)",
                LocalDate.of(2005, 12, 24), LocalDate.of(2006, 12, 4)));
    }

    @Override
    protected List<RequiredGameTextTriggerAction> getGameTextRequiredAfterTriggers(SwccgGame game, final EffectResult effectResult, final PhysicalCard self, int gameTextSourceCardId) {
        return null;
    }

    @Override
    protected List<TopLevelGameTextAction> getGameTextTopLevelActions(final String playerId, final SwccgGame game, final PhysicalCard self, int gameTextSourceCardId) {
        return null;
    }

    @Override
    protected Filter getGameTextValidDeployTargetFilter(SwccgGame game, PhysicalCard self, PlayCardOptionId playCardOptionId, boolean asReact) {
        return Filters.system;
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, final PhysicalCard self) {
        String playerId = self.getOwner();
        String opponent = game.getOpponent(playerId);
        List<Modifier> modifiers = new LinkedList<Modifier>();
        modifiers.add(new LimitForceGenerationModifier(self, Filters.hasAttached(self), new TrueCondition(), new BaseEvaluator() {
            @Override
            public float evaluateExpression(GameState gameState, ModifiersQuerying modifiersQuerying, PhysicalCard location) {
                // without bonuses a player generates Force from icons only
                return modifiersQuerying.getForceIconCount(gameState, self, location, Icon.LIGHT_FORCE);
            }
        }, opponent));
        modifiers.add(new InitiateBattleCostModifier(self, Filters.any, new TrueCondition(), new BaseEvaluator() {
            @Override
            public float evaluateExpression(GameState gameState, ModifiersQuerying modifiersQuerying, PhysicalCard location) {
                return Filters.countActive(gameState.getGame(), self, Filters.and(Filters.opponents(self), Filters.character, Filters.at(Filters.sameLocationId(location))));
            }
        }, opponent));
        return modifiers;
    }
}
