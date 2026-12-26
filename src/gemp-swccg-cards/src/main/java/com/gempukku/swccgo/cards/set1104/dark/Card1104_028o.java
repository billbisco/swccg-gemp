package com.gempukku.swccgo.cards.set1104.dark;

import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.cards.effects.choose.ChooseAndLoseCardsFromHandEffect;
import com.gempukku.swccgo.cards.effects.usage.OncePerBattleEffect;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.TriggerConditions;
import com.gempukku.swccgo.logic.actions.OptionalGameTextTriggerAction;
import com.gempukku.swccgo.logic.decisions.IntegerAwaitingDecision;
import com.gempukku.swccgo.logic.effects.AddUntilEndOfBattleModifierEffect;
import com.gempukku.swccgo.logic.effects.PlayoutDecisionEffect;
import com.gempukku.swccgo.logic.modifiers.AttritionModifier;
import com.gempukku.swccgo.logic.timing.EffectResult;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

/**
 * Set: Virtual Set 4: Battle Of Hoth
 * Title: Blizzard 1 (V)
 * Text state: o (first slip, 4 February 2003; docs/legacy-versions.md "Text states")
 * <p>
 * The first slip adds the attrition "just after drawing battle destiny": the player knows the draws, and must have drawn.
 * The 2006 card adds it in the power segment, before the draws, also without a battle destiny of its own.
 */
public class Card1104_028o extends Card1104_028 {
    public Card1104_028o() {
        super();
        setGameText("May add 2 pilots and 8 passengers. Immune to attrition < 4. While in battle, just after drawing battle destiny, may lose X cards from hand to add X to attrition against opponent.");
        setTextState(new TextState("1104_28", "Printed",
                "Original Virtual Set 4 slip (4 February 2003)",
                LocalDate.of(2003, 2, 4), LocalDate.of(2006, 12, 4)));
    }

    @Override
    protected List<OptionalGameTextTriggerAction> getGameTextOptionalAfterTriggers(final String playerId, SwccgGame game, EffectResult effectResult, final PhysicalCard self, int gameTextSourceCardId) {
        final String opponent = game.getOpponent(playerId);

        if (TriggerConditions.isBattleDestinyDrawingJustCompletedForPlayer(game, effectResult, playerId)
                && game.getGameState().getBattleState().getNumBattleDestinyDrawn(playerId) > 0
                && GameConditions.isInBattle(game, self)
                && GameConditions.isOncePerBattle(game, self, playerId, gameTextSourceCardId)
                && GameConditions.hasHand(game, playerId)) {
            final int maxCards = GameConditions.numCardsInHand(game, playerId);
            final OptionalGameTextTriggerAction action = new OptionalGameTextTriggerAction(self, playerId, gameTextSourceCardId);
            action.setAboutSideOfBattle();
            action.setText("Lose cards from hand to add attrition");
            action.setActionMsg("Lose X cards from hand to add X to attrition against opponent");
            action.appendUsage(
                    new OncePerBattleEffect(action));
            action.appendCost(
                    new PlayoutDecisionEffect(action, playerId,
                            new IntegerAwaitingDecision("Choose X (cards to lose)", 1, maxCards, 1) {
                                @Override
                                public void decisionMade(int x) {
                                    action.appendCost(
                                            new ChooseAndLoseCardsFromHandEffect(action, playerId, x, x, Filters.any));
                                    action.appendEffect(
                                            new AddUntilEndOfBattleModifierEffect(action,
                                                    new AttritionModifier(self, x, opponent),
                                                    "Attrition against " + opponent + " is +" + x));
                                }
                            }));
            return Collections.singletonList(action);
        }
        return null;
    }
}
