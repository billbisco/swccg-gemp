package com.gempukku.swccgo.cards.set205.light;

import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.cards.conditions.AttachedCondition;
import com.gempukku.swccgo.cards.effects.usage.OncePerTurnEffect;
import com.gempukku.swccgo.common.GameTextActionId;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.PlayCardOptionId;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.GameUtils;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.effects.CancelGameTextUntilEndOfTurnEffect;
import com.gempukku.swccgo.logic.effects.CancelImmunityToAttritionUntilEndOfTurnEffect;
import com.gempukku.swccgo.logic.effects.TargetCardOnTableEffect;
import com.gempukku.swccgo.logic.effects.UnrespondableEffect;
import com.gempukku.swccgo.logic.modifiers.KeywordModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;
import com.gempukku.swccgo.logic.timing.Action;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

/**
 * Set 5: Leia Of Alderaan (V)
 * Text state: o (as first published) (docs/legacy-versions.md "Text states")
 */
public class Card205_005o extends Card205_005 {
    public Card205_005o() {
        super();
        setGameText("Deploy on a Rebel leader. Opponent may not cancel or reduce Force drains at same battleground. If on Leia, she is a general, power +2, and, once per turn, may cancel the immunity to attrition of a character (or game text of a [Jabba's Palace] alien) here for remainder of turn.");
        setTextState(new TextState("205_5", "Printed",
                "PC card image by 8 July 2018 (Holotable 022435b)",
                LocalDate.of(2018, 7, 8), LocalDate.of(2020, 5, 12)));
    }

    @Override
    protected Filter getGameTextValidDeployTargetFilter(SwccgGame game, PhysicalCard self, PlayCardOptionId playCardOptionId, boolean asReact) {
        return Filters.Rebel_leader;
    }

    @Override
    protected Filter getGameTextValidTargetFilterToRemainAttachedToAfterCrossingOver(final SwccgGame game, final PhysicalCard self, PlayCardOptionId playCardOptionId) {
        return Filters.leader;
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, final PhysicalCard self) {
        List<Modifier> modifiers = new LinkedList<>(super.getGameTextWhileActiveInPlayModifiers(game, self));
        modifiers.add(new KeywordModifier(self, Filters.hasAttached(self), new AttachedCondition(self, Filters.Leia), Keyword.GENERAL));
        return modifiers;
    }

    @Override
    protected List<TopLevelGameTextAction> getGameTextTopLevelActions(final String playerId, SwccgGame game, final PhysicalCard self, int gameTextSourceCardId) {
        List<TopLevelGameTextAction> actions = new LinkedList<>();
        GameTextActionId gameTextActionId = GameTextActionId.OTHER_CARD_ACTION_1;
        if (GameConditions.isOncePerTurn(game, self, playerId, gameTextSourceCardId, gameTextActionId)
                && GameConditions.isAttachedTo(game, self, Filters.Leia)) {

            Filter immuneCharacter = Filters.and(Filters.character, Filters.here(self), Filters.hasAnyImmunityToAttrition);
            if (GameConditions.canTarget(game, self, immuneCharacter)) {
                final TopLevelGameTextAction action = new TopLevelGameTextAction(self, playerId, gameTextSourceCardId, gameTextActionId);
                action.setText("Cancel a character's immunity to attrition");
                action.appendUsage(
                        new OncePerTurnEffect(action));
                action.appendTargeting(
                        new TargetCardOnTableEffect(action, playerId, "Choose character", immuneCharacter) {
                            @Override
                            protected void cardTargeted(final int targetGroupId, final PhysicalCard targetedCard) {
                                action.addAnimationGroup(targetedCard);
                                action.allowResponses("Cancel " + GameUtils.getCardLink(targetedCard) + "'s immunity to attrition",
                                        new UnrespondableEffect(action) {
                                            @Override
                                            protected void performActionResults(Action targetingAction) {
                                                PhysicalCard target = action.getPrimaryTargetCard(targetGroupId);
                                                action.appendEffect(
                                                        new CancelImmunityToAttritionUntilEndOfTurnEffect(action, target, "Cancels " + GameUtils.getCardLink(target) + "'s immunity to attrition"));
                                            }
                                        });
                            }
                        });
                actions.add(action);
            }

            Filter jabbasPalaceAlien = Filters.and(Icon.JABBAS_PALACE, Filters.alien, Filters.here(self));
            if (GameConditions.canTarget(game, self, jabbasPalaceAlien)) {
                final TopLevelGameTextAction action = new TopLevelGameTextAction(self, playerId, gameTextSourceCardId, gameTextActionId);
                action.setText("Cancel a [Jabba's Palace] alien's game text");
                action.appendUsage(
                        new OncePerTurnEffect(action));
                action.appendTargeting(
                        new TargetCardOnTableEffect(action, playerId, "Choose [Jabba's Palace] alien", jabbasPalaceAlien) {
                            @Override
                            protected void cardTargeted(final int targetGroupId, final PhysicalCard targetedCard) {
                                action.addAnimationGroup(targetedCard);
                                action.allowResponses("Cancel " + GameUtils.getCardLink(targetedCard) + "'s game text",
                                        new UnrespondableEffect(action) {
                                            @Override
                                            protected void performActionResults(Action targetingAction) {
                                                action.appendEffect(
                                                        new CancelGameTextUntilEndOfTurnEffect(action, action.getPrimaryTargetCard(targetGroupId)));
                                            }
                                        });
                            }
                        });
                actions.add(action);
            }
        }
        return actions;
    }
}
