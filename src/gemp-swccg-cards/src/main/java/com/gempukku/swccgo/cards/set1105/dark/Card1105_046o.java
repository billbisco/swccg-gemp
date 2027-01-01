package com.gempukku.swccgo.cards.set1105.dark;

import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.cards.conditions.HasPilotingCondition;
import com.gempukku.swccgo.cards.effects.usage.OncePerBattleEffect;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.effects.AddUntilEndOfBattleModifierEffect;
import com.gempukku.swccgo.logic.evaluators.BaseEvaluator;
import com.gempukku.swccgo.logic.modifiers.AttritionModifier;
import com.gempukku.swccgo.logic.modifiers.ImmuneToAttritionLessThanModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;
import com.gempukku.swccgo.logic.modifiers.querying.ModifiersQuerying;
import com.gempukku.swccgo.logic.timing.GuiUtils;

import java.time.LocalDate;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;

/**
 * Title: Punishing One (V)
 * Text state: o (Original Virtual Set 5 slip (30 May 2003); docs/legacy-versions.md "Text states")
 * <p>
 * Once per battle Dengar adds the printed power of an opponent's starfighter here to attrition, and it is the limit of his immunity too.
 */
public class Card1105_046o extends Card1105_046 {
    public Card1105_046o() {
        super();
        setGameText("May add 1 alien pilot and 1 passenger. If Dengar piloting, once per battle may add X to attrition, where X = printed power of one opponent's starfighters at same location. Immune to attrition < X while Dengar piloting.");
        setTextState(new TextState("1105_46", "Printed",
                "Original Virtual Set 5 slip (30 May 2003)",
                LocalDate.of(2003, 5, 30), LocalDate.of(2006, 12, 4)));
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, final PhysicalCard self) {
        
        List<Modifier> modifiers = new LinkedList<Modifier>();
        
        modifiers.add(new ImmuneToAttritionLessThanModifier(self, new HasPilotingCondition(self, Filters.Dengar), new BaseEvaluator() {
            @Override
            public float evaluateExpression(GameState gameState, ModifiersQuerying modifiersQuerying, PhysicalCard cardAffected) {
                return highestPrintedPower(gameState, self);
            }
        }));
        return modifiers;
    }

    /** X = printed power of an opponent's starfighter here; the highest is the one its player would choose. */
    private static float highestPrintedPower(GameState gameState, PhysicalCard self) {
        float highest = 0;
        for (PhysicalCard starfighter : Filters.filterActive(gameState.getGame(), self, Filters.and(Filters.opponents(self), Filters.starfighter, Filters.here(self)))) {
            if (starfighter.getBlueprint().getPower() != null)
                highest = Math.max(highest, starfighter.getBlueprint().getPower());
        }
        return highest;
    }

    @Override
    protected List<TopLevelGameTextAction> getGameTextTopLevelActions(final String playerId, SwccgGame game, final PhysicalCard self, int gameTextSourceCardId) {
        final String opponent = game.getOpponent(playerId);
        final float x = highestPrintedPower(game.getGameState(), self);
        // Check condition(s)
        if (x > 0
                && GameConditions.isInBattle(game, self)
                && GameConditions.hasPiloting(game, self, Filters.Dengar)
                && GameConditions.isOncePerBattle(game, self, playerId, gameTextSourceCardId)) {
            final TopLevelGameTextAction action = new TopLevelGameTextAction(self, gameTextSourceCardId);
            action.setText("Add " + GuiUtils.formatAsString(x) + " to attrition");
            action.appendUsage(
                    new OncePerBattleEffect(action));
            action.appendEffect(
                    new AddUntilEndOfBattleModifierEffect(action,
                            new AttritionModifier(self, Filters.here(self), x, opponent),
                            "Adds " + GuiUtils.formatAsString(x) + " to attrition against opponent"));
            return Collections.singletonList(action);
        }
        return null;
    }
}
