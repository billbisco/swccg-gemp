package com.gempukku.swccgo.cards.set1110.light;

import com.gempukku.swccgo.cards.AbstractPermanentAboard;
import com.gempukku.swccgo.cards.AbstractPermanentPilot;
import com.gempukku.swccgo.cards.AbstractStarfighter;
import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.GameTextActionId;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.ModelType;
import com.gempukku.swccgo.common.Persona;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.TriggerConditions;
import com.gempukku.swccgo.logic.actions.OptionalGameTextTriggerAction;
import com.gempukku.swccgo.logic.actions.RequiredGameTextTriggerAction;
import com.gempukku.swccgo.logic.decisions.YesNoDecision;
import com.gempukku.swccgo.logic.effects.CancelReactEffect;
import com.gempukku.swccgo.logic.effects.PlayoutDecisionEffect;
import com.gempukku.swccgo.logic.effects.UseForceEffect;
import com.gempukku.swccgo.logic.timing.Effect;
import com.gempukku.swccgo.logic.timing.EffectResult;
import com.gempukku.swccgo.logic.timing.PassthruEffect;
import com.gempukku.swccgo.logic.timing.results.CostToDrawDestinyCardResult;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

/**
 * Title: Gold Leader In Gold 1 (V)
 * Text state: o (Original Virtual Set 10 slip (17 July 2005); docs/legacy-versions.md "Text states")
 * <p>
 * Deploy cost 2; opponent may still 'react' here, but you may use 1 Force to cancel it.
 */
public class Card1110_003o extends AbstractStarfighter {
    public Card1110_003o() {
        super(Side.LIGHT, 2, 2, 4, null, 3, 4, 4, "Gold Leader In Gold 1", Uniqueness.UNIQUE, ExpansionSet.VIRTUAL_ORIGINAL_SET_10, Rarity.V);
        setVirtualSuffix(true);
        setLore("At the Battle of Yavin, Dutch led his squadron of outdated but reliable Y-wings in the first wave of the assault against the Death Star.");
        setGameText("May add 1 pilot or passenger. Permanent pilot aboard is •Dutch, who provides ability of 2. Opponent must use 1 Force to draw a card for battle destiny here. May use 1 Force to cancel a 'react' at same system.");
        addPersonas(Persona.GOLD_1);
        addIcons(Icon.PREMIUM, Icon.PILOT, Icon.NAV_COMPUTER, Icon.SCOMP_LINK);
        addKeywords(Keyword.GOLD_SQUADRON);
        addModelType(ModelType.Y_WING);
        setPilotOrPassengerCapacity(1);
        setTextState(new TextState("1110_3", "Printed",
                "Original Virtual Set 10 slip (17 July 2005)",
                LocalDate.of(2005, 7, 17), LocalDate.of(2006, 12, 4)));
    }

    @Override
    protected List<? extends AbstractPermanentAboard> getGameTextPermanentsAboard() {
        return Collections.singletonList(new AbstractPermanentPilot(Persona.DUTCH, 2) {});
    }



    @Override
    protected List<RequiredGameTextTriggerAction> getGameTextRequiredAfterTriggers(SwccgGame game, EffectResult effectResult, final PhysicalCard self, int gameTextSourceCardId) {
        final String opponent = game.getOpponent(self.getOwner());

        // Check condition(s)
        if (TriggerConditions.isCheckingCostsToDrawBattleDestiny(game, effectResult, opponent)
                && GameConditions.isInBattle(game, self)) {
            final GameState gameState = game.getGameState();
            final CostToDrawDestinyCardResult result = (CostToDrawDestinyCardResult) effectResult;

            final RequiredGameTextTriggerAction action = new RequiredGameTextTriggerAction(self, gameTextSourceCardId);
            action.setText("Add cost to draw battle destiny");
            action.setActionMsg("Make opponent use 1 Force to draw a card for battle destiny");
            // Perform result(s)
            action.appendEffect(
                    new PassthruEffect(action) {
                        @Override
                        protected void doPlayEffect(final SwccgGame game) {
                            if (GameConditions.canUseForce(game, opponent, 1)) {
                                // Ask player to Use Force or card for battle destiny is not drawn
                                action.appendEffect(
                                        new PlayoutDecisionEffect(action, opponent,
                                                new YesNoDecision("Do you want to use 1 Force to draw a card for battle destiny?") {
                                                    @Override
                                                    protected void yes() {
                                                        action.appendEffect(
                                                                new UseForceEffect(action, opponent, 1));
                                                    }

                                                    @Override
                                                    protected void no() {
                                                        gameState.sendMessage(opponent + " chooses to not use 1 Force to draw a card for battle destiny");
                                                        result.costToDrawCardFailed(true);
                                                    }
                                                }
                                        )
                                );
                            }
                            else {
                                gameState.sendMessage(opponent + " is unable to use 1 Force to draw a card for battle destiny");
                                result.costToDrawCardFailed(false);
                            }
                        }
                    });
            return Collections.singletonList(action);
        }
        return null;
    }

    @Override
    protected List<OptionalGameTextTriggerAction> getGameTextOptionalBeforeTriggers(final String playerId, SwccgGame game, final Effect effect, final PhysicalCard self, int gameTextSourceCardId) {
        // Check condition(s)
        if (TriggerConditions.isReact(game, effect)
                && (GameConditions.isDuringBattleAt(game, Filters.sameSystem(self)) || GameConditions.isDuringForceDrainAt(game, Filters.sameSystem(self)))
                && GameConditions.canUseForce(game, playerId, 1)) {
            final OptionalGameTextTriggerAction action = new OptionalGameTextTriggerAction(self, gameTextSourceCardId, GameTextActionId.OTHER_CARD_ACTION_1);
            action.setText("Use 1 Force to cancel 'react'");
            // Pay cost(s)
            action.appendCost(
                    new UseForceEffect(action, playerId, 1));
            // Perform result(s)
            action.appendEffect(
                    new CancelReactEffect(action));
            return Collections.singletonList(action);
        }
        return null;
    }
}
