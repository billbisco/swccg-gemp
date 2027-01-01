package com.gempukku.swccgo.cards.set1109.dark;

import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.cards.conditions.OnTableCondition;
import com.gempukku.swccgo.cards.effects.CancelWeaponTargetingEffect;
import com.gempukku.swccgo.common.GameTextActionId;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.PlayCardOptionId;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.TriggerConditions;
import com.gempukku.swccgo.logic.actions.OptionalGameTextTriggerAction;
import com.gempukku.swccgo.logic.actions.RequiredGameTextTriggerAction;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.conditions.AndCondition;
import com.gempukku.swccgo.logic.conditions.Condition;
import com.gempukku.swccgo.logic.conditions.NotCondition;
import com.gempukku.swccgo.logic.effects.CancelCardOnTableEffect;
import com.gempukku.swccgo.logic.effects.LoseForceFromReserveDeckEffect;
import com.gempukku.swccgo.logic.evaluators.ConstantEvaluator;
import com.gempukku.swccgo.logic.modifiers.LimitForceGenerationModifier;
import com.gempukku.swccgo.logic.modifiers.MayNotBeFiredModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;
import com.gempukku.swccgo.logic.timing.Effect;
import com.gempukku.swccgo.logic.timing.EffectResult;

import java.time.LocalDate;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;

/**
 * Title: Wipe Them Out, All Of Them (V)
 * Text state: o (Original Virtual Set 9 slip (May 2005); docs/legacy-versions.md "Text states")
 * <p>
 * Deploys on a Throne Room; you may not fire permanent weapons but may cancel opponent's when defending; a player with more than three non-battlegrounds generates only 1 Force at each; canceled if opponent controls the site.
 */
public class Card1109_050o extends Card1109_050 {
    public Card1109_050o() {
        super();
        setGameText("Deploy on any Throne Room. You may not fire a permanent weapon. When defending a battle, you may lose 1 Force from Reserve Deck to cancel the firing of a permanent weapon. Unless a Jedi Test on table, a player generates only 1 Force at each of their non-battlegrounds while they have more than 3 on table. Canceled if opponent controls this site. [Immune to Alter]");
        setTextState(new TextState("1109_50", "Printed",
                "Original Virtual Set 9 slip (May 2005)",
                LocalDate.of(2005, 5, 1), LocalDate.of(2006, 12, 4)));
    }

    @Override
    protected List<TopLevelGameTextAction> getGameTextTopLevelActions(final String playerId, SwccgGame game, final PhysicalCard self, int gameTextSourceCardId) {
        return null;
    }

    @Override
    protected Filter getGameTextValidDeployTargetFilter(SwccgGame game, PhysicalCard self, PlayCardOptionId playCardOptionId, boolean asReact) {
        return Filters.and(Filters.site, Filters.titleContains("Throne Room"));
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, final PhysicalCard self) {
        String playerId = self.getOwner();
        String opponent = game.getOpponent(playerId);
        List<Modifier> modifiers = new LinkedList<Modifier>();
        Filter nonBattlegrounds = Filters.and(Filters.location, Filters.not(Filters.battleground));
        Condition noJediTest = new NotCondition(new OnTableCondition(self, Filters.Jedi_Test));
        modifiers.add(new MayNotBeFiredModifier(self, Filters.and(Filters.your(self), Icon.PERMANENT_WEAPON)));
        for (String player : new String[]{playerId, opponent}) {
            Filter theirs = Filters.and(Filters.owner(player), nonBattlegrounds);
            modifiers.add(new LimitForceGenerationModifier(self, theirs, new AndCondition(noJediTest, new OnTableCondition(self, 4, theirs)), new ConstantEvaluator(1), player));
        }
        return modifiers;
    }

    @Override
    protected List<RequiredGameTextTriggerAction> getGameTextRequiredAfterTriggers(final SwccgGame game, final EffectResult effectResult, final PhysicalCard self, int gameTextSourceCardId) {
        List<RequiredGameTextTriggerAction> actions = new LinkedList<RequiredGameTextTriggerAction>();
        String playerId = self.getOwner();
        String opponent = game.getOpponent(playerId);
        GameTextActionId id1 = GameTextActionId.OTHER_CARD_ACTION_1;
        if (TriggerConditions.isTableChanged(game, effectResult) && GameConditions.controls(game, opponent, Filters.hasAttached(self))) {
            final RequiredGameTextTriggerAction action1 = new RequiredGameTextTriggerAction(self, gameTextSourceCardId, id1);
            action1.setText("Cancel");
            action1.appendEffect(
                    new CancelCardOnTableEffect(action1, self));
            actions.add(action1);
        }
        return actions;
    }

    @Override
    protected List<OptionalGameTextTriggerAction> getGameTextOptionalBeforeTriggers(final String playerId, SwccgGame game, final Effect effect, final PhysicalCard self, int gameTextSourceCardId) {
        // Check condition(s)
        if (GameConditions.isDuringBattleInitiatedBy(game, game.getOpponent(playerId))
                && TriggerConditions.isTargetedByWeapon(game, effect, Filters.any, Icon.PERMANENT_WEAPON)
                && GameConditions.hasReserveDeck(game, playerId)) {
            final OptionalGameTextTriggerAction action = new OptionalGameTextTriggerAction(self, gameTextSourceCardId);
            action.setText("Lose 1 Force to cancel firing of permanent weapon");
            // Pay cost(s)
            action.appendCost(
                    new LoseForceFromReserveDeckEffect(action, playerId, 1, true));
            // Perform result(s)
            action.appendEffect(
                    new CancelWeaponTargetingEffect(action));
            return Collections.singletonList(action);
        }
        return null;
    }
}
