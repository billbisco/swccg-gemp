package com.gempukku.swccgo.cards.set1107.light;

import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.cards.conditions.InBattleWithCondition;
import com.gempukku.swccgo.cards.effects.PeekAtTopCardOfReserveDeckEffect;
import com.gempukku.swccgo.cards.effects.usage.OncePerTurnEffect;
import com.gempukku.swccgo.common.GameTextActionId;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.GameUtils;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.decisions.MultipleChoiceAwaitingDecision;
import com.gempukku.swccgo.logic.effects.LoseForceEffect;
import com.gempukku.swccgo.logic.effects.LoseTopCardOfReserveDeckEffect;
import com.gempukku.swccgo.logic.effects.PlayoutDecisionEffect;
import com.gempukku.swccgo.logic.effects.PutCardFromReserveDeckOnTopOfCardPileEffect;
import com.gempukku.swccgo.logic.effects.UseForceEffect;
import com.gempukku.swccgo.logic.modifiers.AddsDestinyToAttritionModifier;
import com.gempukku.swccgo.logic.modifiers.AddsPowerToPilotedBySelfModifier;
import com.gempukku.swccgo.logic.modifiers.MayBeBattledModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

/**
 * Title: LE-BO2D9 (Leebo) (V)
 * Text state: o (Original Virtual Set 7 slip (16 July 2004); docs/legacy-versions.md "Text states")
 * <p>
 * Adds the attrition destiny only in battle with Dash; the peeked card goes to opponent's Force Pile for 1 Force or is lost if you lose 1 Force. Pilot: adds 2 to power.
 */
public class Card1107_006o extends Card1107_006 {
    public Card1107_006o() {
        super();
        setGameText("[Pilot] 2. May be battled. When in battle with Dash, adds one destiny to attrition only. Once per turn while at a battleground location, you may peek at the top card of opponent's Reserve Deck. You may use 1 Force to place that card in opponent's Force Pile or lose 1 Force to cause it to be lost.");
        setTextState(new TextState("1107_6", "Printed",
                "Original Virtual Set 7 slip (16 July 2004)",
                LocalDate.of(2004, 7, 16), LocalDate.of(2006, 12, 4)));
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, final PhysicalCard self) {
        List<Modifier> modifiers = new LinkedList<Modifier>();
        modifiers.add(new MayBeBattledModifier(self));
        modifiers.add(new AddsPowerToPilotedBySelfModifier(self, 2));
        modifiers.add(new AddsDestinyToAttritionModifier(self, new InBattleWithCondition(self, Filters.Dash), 1));
        return modifiers;
    }

    @Override
    protected List<TopLevelGameTextAction> getGameTextTopLevelActions(final String playerId, final SwccgGame game, final PhysicalCard self, int gameTextSourceCardId) {
        List<TopLevelGameTextAction> actions = new LinkedList<TopLevelGameTextAction>();
        GameTextActionId id1 = GameTextActionId.OTHER_CARD_ACTION_1;
        if (GameConditions.isOncePerTurn(game, self, playerId, gameTextSourceCardId, id1)
                && GameConditions.isAtLocation(game, self, Filters.battleground) && GameConditions.hasReserveDeck(game, game.getOpponent(playerId))) {
            final TopLevelGameTextAction action1 = new TopLevelGameTextAction(self, gameTextSourceCardId, id1);
            action1.setText("Peek at top of opponent's Reserve Deck");
            action1.appendUsage(
                    new OncePerTurnEffect(action1));
            action1.appendEffect(
                    new PeekAtTopCardOfReserveDeckEffect(action1, playerId, game.getOpponent(playerId)) {
                        @Override
                        protected void cardPeekedAt(final PhysicalCard peekedAtCard) {
                            final boolean canUse = GameConditions.canUseForce(game, playerId, 1);
                            action1.appendEffect(
                                    new PlayoutDecisionEffect(action1, playerId,
                                            new MultipleChoiceAwaitingDecision("Choose what to do with " + GameUtils.getCardLink(peekedAtCard),
                                                    canUse ? new String[]{"Leave it there", "Lose 1 Force to make it lost", "Use 1 Force to place it in Force Pile"} : new String[]{"Leave it there", "Lose 1 Force to make it lost"}) {
                                                @Override
                                                protected void validDecisionMade(int index, String result) {
                                                    if (index == 1) {
                                                        action1.appendEffect(
                                                                new LoseForceEffect(action1, playerId, 1, true));
                                                        action1.appendEffect(
                                                                new LoseTopCardOfReserveDeckEffect(action1, game.getOpponent(playerId)));
                                                    }
                                                    else if (index == 2) {
                                                        action1.appendEffect(
                                                                new UseForceEffect(action1, playerId, 1));
                                                        action1.appendEffect(
                                                                new PutCardFromReserveDeckOnTopOfCardPileEffect(action1, peekedAtCard, Zone.FORCE_PILE, true));
                                                    }
                                                }
                                            }));
                        }
                    });
            actions.add(action1);
        }
        return actions;
    }
}
