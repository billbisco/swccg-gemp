package com.gempukku.swccgo.cards.set1109.light;

import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.cards.effects.CancelBattleEffect;
import com.gempukku.swccgo.cards.effects.usage.OncePerGameEffect;
import com.gempukku.swccgo.common.GameTextActionId;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.GameUtils;
import com.gempukku.swccgo.logic.TriggerConditions;
import com.gempukku.swccgo.logic.actions.OptionalGameTextTriggerAction;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.effects.ActivateForceEffect;
import com.gempukku.swccgo.logic.effects.LoseForceEffect;
import com.gempukku.swccgo.logic.effects.PlaceCardInLostPileFromTableEffect;
import com.gempukku.swccgo.logic.effects.RelocateBetweenLocationsEffect;
import com.gempukku.swccgo.logic.effects.TargetCardOnTableEffect;
import com.gempukku.swccgo.logic.effects.UnrespondableEffect;
import com.gempukku.swccgo.logic.effects.choose.ChooseCardOnTableEffect;
import com.gempukku.swccgo.logic.modifiers.DefinedByGameTextDeployCostModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;
import com.gempukku.swccgo.logic.modifiers.querying.ModifiersQuerying;
import com.gempukku.swccgo.logic.timing.Action;
import com.gempukku.swccgo.logic.timing.EffectResult;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

/**
 * Title: That's One (V)
 * Text state: o (Original Virtual Set 9 slip (May 2005); docs/legacy-versions.md "Text states")
 * <p>
 * Deploys free and activates 2 Force; loses 2 Force to cancel any battle; may be lost to relocate your character to an unoccupied related site.
 */
public class Card1109_020o extends Card1109_020 {
    public Card1109_020o() {
        super();
        setGameText("Deploy on Chewie or Back Door; activate two Force. Your battle destiny draws are +1. Once per game, may lose 2 Force to cancel a battle just initiated. May place Effect in Lost Pile to relocate your character to an unoccupied site related to that character.");
        setTextState(new TextState("1109_20", "Printed",
                "Original Virtual Set 9 slip (May 2005)",
                LocalDate.of(2005, 5, 1), LocalDate.of(2006, 12, 4)));
    }

    @Override
    protected List<Modifier> getGameTextAlwaysOnModifiers(SwccgGame game, PhysicalCard self) {
        List<Modifier> modifiers = new LinkedList<Modifier>();
        modifiers.add(new DefinedByGameTextDeployCostModifier(self, 0));
        return modifiers;
    }

    @Override
    protected List<OptionalGameTextTriggerAction> getGameTextOptionalAfterTriggers(final String playerId, final SwccgGame game, final EffectResult effectResult, final PhysicalCard self, int gameTextSourceCardId) {
        List<OptionalGameTextTriggerAction> actions = new LinkedList<OptionalGameTextTriggerAction>();
        GameTextActionId id1 = GameTextActionId.OTHER_CARD_ACTION_1;
        if (TriggerConditions.justDeployed(game, effectResult, self) && GameConditions.canActivateForce(game, playerId)) {
            final OptionalGameTextTriggerAction action1 = new OptionalGameTextTriggerAction(self, gameTextSourceCardId, id1);
            action1.setText("Activate 2 Force");
            action1.appendEffect(
                    new ActivateForceEffect(action1, playerId, 2));
            actions.add(action1);
        }
        GameTextActionId id2 = GameTextActionId.EARLIER_VERSION__ONCE_PER_GAME_2;
        if (GameConditions.isOncePerGame(game, self, id2)
                && TriggerConditions.battleInitiated(game, effectResult)) {
            final OptionalGameTextTriggerAction action2 = new OptionalGameTextTriggerAction(self, gameTextSourceCardId, id2);
            action2.setText("Lose 2 Force to cancel battle");
            action2.appendUsage(
                    new OncePerGameEffect(action2));
            action2.appendCost(
                    new LoseForceEffect(action2, playerId, 2, true));
            action2.appendEffect(
                    new CancelBattleEffect(action2));
            actions.add(action2);
        }
        return actions;
    }

    @Override
    protected List<TopLevelGameTextAction> getGameTextTopLevelActions(final String playerId, final SwccgGame game, final PhysicalCard self, int gameTextSourceCardId) {
        List<TopLevelGameTextAction> actions = new LinkedList<TopLevelGameTextAction>();
        final GameTextActionId id3 = GameTextActionId.OTHER_CARD_ACTION_3;
        final Filter destination = Filters.and(Filters.site, Filters.unoccupied);
        final Filter mover = Filters.and(Filters.your(self), Filters.character, new Filter() {
            @Override
            public boolean accepts(GameState gameState, ModifiersQuerying modifiersQuerying, PhysicalCard physicalCard) {
                return Filters.canSpotFromTopLocationsOnTable(game, Filters.and(destination, Filters.relatedSite(physicalCard), Filters.locationCanBeRelocatedTo(physicalCard, 0)));
            }
        });
        // Check condition(s)
        if (GameConditions.canTarget(game, self, mover)) {
            final TopLevelGameTextAction action = new TopLevelGameTextAction(self, gameTextSourceCardId, id3);
            action.setText("Place in Lost Pile to relocate character");
            action.appendTargeting(
                    new TargetCardOnTableEffect(action, playerId, "Choose character", mover) {
                        @Override
                        protected void cardTargeted(int targetGroupId, final PhysicalCard character) {
                            action.appendTargeting(
                                    new ChooseCardOnTableEffect(action, playerId, "Choose site", Filters.and(destination, Filters.relatedSite(character), Filters.locationCanBeRelocatedTo(character, 0))) {
                                        @Override
                                        protected void cardSelected(final PhysicalCard site) {
                                            action.addAnimationGroup(character);
                                            action.appendCost(
                                                    new PlaceCardInLostPileFromTableEffect(action, self));
                                            action.allowResponses("Relocate " + GameUtils.getCardLink(character) + " to " + GameUtils.getCardLink(site),
                                                    new UnrespondableEffect(action) {
                                                        @Override
                                                        protected void performActionResults(Action targetingAction) {
                                                            action.appendEffect(
                                                                    new RelocateBetweenLocationsEffect(action, character, site));
                                                        }
                                                    });
                                        }
                                    });
                        }
                    });
            actions.add(action);
        }
        return actions;
    }
}
