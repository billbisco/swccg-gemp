package com.gempukku.swccgo.cards.set1107.light;

import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.cards.conditions.AtCondition;
import com.gempukku.swccgo.cards.effects.usage.OncePerGameEffect;
import com.gempukku.swccgo.cards.evaluators.StackedEvaluator;
import com.gempukku.swccgo.common.GameTextActionId;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.TriggerConditions;
import com.gempukku.swccgo.logic.actions.OptionalGameTextTriggerAction;
import com.gempukku.swccgo.logic.conditions.Condition;
import com.gempukku.swccgo.logic.effects.AddUntilEndOfForceDrainModifierEffect;
import com.gempukku.swccgo.logic.modifiers.ForceDrainBonusesMayNotBeCanceledModifier;
import com.gempukku.swccgo.logic.modifiers.ForceDrainModifier;
import com.gempukku.swccgo.logic.modifiers.ForceDrainsMayNotBeCanceledModifier;
import com.gempukku.swccgo.logic.modifiers.ImmuneToAttritionLessThanModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;
import com.gempukku.swccgo.logic.modifiers.PowerModifier;
import com.gempukku.swccgo.logic.modifiers.querying.Weapons;
import com.gempukku.swccgo.logic.timing.EffectResult;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

/**
 * Title: Tawss Khaa (V)
 * Text state: o1 (Original Virtual Set 7 slip (12 October 2004); docs/legacy-versions.md "Text states")
 * <p>
 * X is the X of the first slip of Weapons Display (V), her Force drain protection covers all related planet sites.
 */
public class Card1107_010o1 extends Card1107_010 {
    public Card1107_010o1() {
        super();
        setGameText("Once per game, you may add X to a Force drain, where X = the value of X on Weapons Display (V). While at a battleground, your Force drains and Force drain bonuses at same and related planet sites may not be canceled, and power +X. Immune to attrition < 3.");
        setTextState(new TextState("1107_10", "PC-E1",
                "Original Virtual Set 7 slip (12 October 2004)",
                LocalDate.of(2004, 10, 12), LocalDate.of(2006, 12, 4)));
    }

    /** X on Weapons Display: the number of cards stacked there (only its first slip has an X). */
    private static int valueOfX(SwccgGame game, PhysicalCard self) {
        PhysicalCard source = Filters.findFirstActive(game, self, Filters.and(Filters.your(self), Filters.title("Weapons Display")));
        return source == null ? 0 : game.getGameState().getStackedCards(source).size();
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, final PhysicalCard self) {
        String playerId = self.getOwner();
        String opponent = game.getOpponent(playerId);
        List<Modifier> modifiers = new LinkedList<Modifier>();
        Filter sites = Filters.and(Filters.planet_site, Filters.sameOrRelatedSite(self));
        Condition atBattleground = new AtCondition(self, Filters.battleground);
        modifiers.add(new ForceDrainsMayNotBeCanceledModifier(self, sites, atBattleground, playerId));
        modifiers.add(new ForceDrainBonusesMayNotBeCanceledModifier(self, atBattleground, Filters.your(self), sites));
        modifiers.add(new PowerModifier(self, atBattleground, new StackedEvaluator(self, Filters.and(Filters.your(self), Filters.title("Weapons Display")))));
        modifiers.add(new ImmuneToAttritionLessThanModifier(self, 3));
        return modifiers;
    }

    @Override
    protected List<OptionalGameTextTriggerAction> getGameTextOptionalAfterTriggers(final String playerId, final SwccgGame game, final EffectResult effectResult, final PhysicalCard self, int gameTextSourceCardId) {
        List<OptionalGameTextTriggerAction> actions = new LinkedList<OptionalGameTextTriggerAction>();
        GameTextActionId id1 = GameTextActionId.EARLIER_VERSION__ONCE_PER_GAME_1;
        if (GameConditions.isOncePerGame(game, self, id1)
                && TriggerConditions.forceDrainInitiatedBy(game, effectResult, playerId) && valueOfX(game, self) > 0) {
            final OptionalGameTextTriggerAction action1 = new OptionalGameTextTriggerAction(self, gameTextSourceCardId, id1);
            action1.setText("Add X to Force drain");
            action1.appendUsage(
                    new OncePerGameEffect(action1));
            action1.appendEffect(
                    new AddUntilEndOfForceDrainModifierEffect(action1,
                            new ForceDrainModifier(self, Filters.forceDrainLocation, valueOfX(game, self), playerId),
                            "Adds X to Force drain"));
            actions.add(action1);
        }
        return actions;
    }
}
