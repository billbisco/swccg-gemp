package com.gempukku.swccgo.cards.set209.light;

import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.cards.effects.usage.OncePerTurnEffect;
import com.gempukku.swccgo.common.GameTextActionId;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.GameUtils;
import com.gempukku.swccgo.logic.TriggerConditions;
import com.gempukku.swccgo.logic.actions.OptionalGameTextTriggerAction;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.effects.CancelDestinyEffect;
import com.gempukku.swccgo.logic.effects.MoveCardAsRegularMoveEffect;
import com.gempukku.swccgo.logic.effects.choose.ChooseCardOnTableEffect;
import com.gempukku.swccgo.logic.effects.choose.PlaceCardOutOfPlayFromLostPileEffect;
import com.gempukku.swccgo.logic.timing.Effect;
import com.gempukku.swccgo.logic.timing.EffectResult;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

/**
 * Set: Set 9
 * Type: Objective
 * Title: They Have No Idea We're Coming / Until We Win, Or The Chances Are Spent
 * Text state: o (Printed, 6 July 2018; docs/legacy-versions.md "Text states")
 * <p>
 * The 7 side of 209_29o. As first printed a Rebel from Lost Pile cancels a just drawn destiny targeting your Rebel
 * (spy or not, even Undercover) or moves any of your spies (Rebel or not); PC-E2 made it the weapon targeting and
 * a Rebel spy.
 */
public class Card209_029o_BACK extends Card209_029_BACK {
    public Card209_029o_BACK() {
        super();
        setGameText("While this side up, your spies are defense value +2 (and power +1 if with Stardust) and are immune to Undercover. While Stardust on your spy, opponent may not cancel your Force drains at battlegrounds. Once per turn, may place a Rebel in your Lost Pile out of play to cancel a just drawn destiny targeting the ability or defense value of your Rebel or to make a regular move with your spy during your control phase. Flip this card if you do not occupy two Scarif locations (unless Rogue One at a Scarif site you occupy).");
        addIcons(Icon.PREMIUM);
        setTextState(new TextState("209_29_BACK", "Printed",
                "PC card image by 8 July 2018 (Virtual Set 9, 6 July 2018)",
                LocalDate.of(2018, 7, 6), LocalDate.of(2019, 9, 26)));
    }

    /** The Rebels whose destiny draws may be canceled: any of yours as first printed. */
    protected Filter protectedRebels(PhysicalCard self) {
        return Filters.and(Filters.your(self), Filters.Rebel);
    }

    @Override
    protected List<TopLevelGameTextAction> getGameTextTopLevelActions(final String playerId, SwccgGame game, final PhysicalCard self, int gameTextSourceCardId) {
        GameTextActionId gameTextActionId = GameTextActionId.UNTIL_WE_WIN_OR_THE_CHANCES_ARE_SPENT__CANCEL_DESTINY_OR_MOVE;
        Filter spyToMove = Filters.and(Filters.your(self), Filters.spy, Filters.movableAsRegularMove(playerId, false, 0, false, Filters.any));

        // Once per turn, may place a Rebel in your Lost Pile out of play to make a regular move with your spy (any spy)
        // during your control phase.
        if (GameConditions.isOncePerTurn(game, self, playerId, gameTextSourceCardId, gameTextActionId)
                && GameConditions.isDuringYourPhase(game, self, Phase.CONTROL)
                && GameConditions.canSearchLostPile(game, playerId, self, gameTextActionId)
                && GameConditions.canSpot(game, self, spyToMove)) {

            final TopLevelGameTextAction action = new TopLevelGameTextAction(self, gameTextSourceCardId, gameTextActionId);
            action.setText("Place Rebel in Lost Pile out of play");
            action.setActionMsg("Move your spy");
            // Update usage limit(s)
            action.appendUsage(
                    new OncePerTurnEffect(action));
            // Choose target(s)
            action.appendTargeting(
                    new ChooseCardOnTableEffect(action, playerId, "Choose spy to move", spyToMove) {
                        @Override
                        protected void cardSelected(PhysicalCard spy) {
                            action.addAnimationGroup(spy);
                            action.setActionMsg("Have " + GameUtils.getCardLink(spy) + " make a regular move");
                            // Pay cost(s)
                            action.appendCost(
                                    new PlaceCardOutOfPlayFromLostPileEffect(action, playerId, playerId, Filters.and(Filters.Rebel, Filters.character), false));
                            // Perform result(s)
                            action.appendEffect(
                                    new MoveCardAsRegularMoveEffect(action, playerId, spy, false, false, Filters.any));
                        }
                    }
            );
            return Collections.singletonList(action);
        }
        return null;
    }

    @Override
    protected List<OptionalGameTextTriggerAction> getGameTextOptionalBeforeTriggers(String playerId, SwccgGame game, Effect effect, PhysicalCard self, int gameTextSourceCardId) {
        // This text state cancels the destiny, not the targeting
        return null;
    }

    @Override
    protected List<OptionalGameTextTriggerAction> getGameTextOptionalAfterTriggers(String playerId, SwccgGame game, EffectResult effectResult, PhysicalCard self, int gameTextSourceCardId) {
        GameTextActionId gameTextActionId = GameTextActionId.UNTIL_WE_WIN_OR_THE_CHANCES_ARE_SPENT__CANCEL_DESTINY_OR_MOVE;

        // Once per turn, may place a Rebel in your Lost Pile out of play to cancel a just drawn destiny targeting the
        // ability or defense value of your Rebel.
        if (TriggerConditions.isDestinyJustDrawnTargetingAbilityManeuverOrDefenseValue(game, effectResult, protectedRebels(self))
                && GameConditions.isOncePerTurn(game, self, playerId, gameTextSourceCardId, gameTextActionId)
                && GameConditions.canCancelDestiny(game, playerId)
                && GameConditions.canSearchLostPile(game, playerId, self, gameTextActionId)) {

            final OptionalGameTextTriggerAction action = new OptionalGameTextTriggerAction(self, gameTextSourceCardId, gameTextActionId);
            action.setText("Place Rebel in Lost Pile out of play");
            action.setActionMsg("Cancel just drawn destiny");
            // Update usage limit(s)
            action.appendUsage(
                    new OncePerTurnEffect(action));
            // Pay cost(s)
            action.appendCost(
                    new PlaceCardOutOfPlayFromLostPileEffect(action, playerId, playerId, Filters.and(Filters.Rebel, Filters.character), false));
            // Perform result(s)
            action.appendEffect(
                    new CancelDestinyEffect(action));
            return Collections.singletonList(action);
        }
        return null;
    }
}
