package com.gempukku.swccgo.logic.effects;

import com.gempukku.swccgo.game.state.DrawDestinyState;
import com.gempukku.swccgo.common.DestinyType;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.state.BattleState;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.GameUtils;
import com.gempukku.swccgo.logic.actions.SubAction;
import com.gempukku.swccgo.logic.decisions.ArbitraryCardsSelectionDecision;
import com.gempukku.swccgo.logic.decisions.DecisionResultInvalidException;
import com.gempukku.swccgo.logic.timing.AbstractSubActionEffect;
import com.gempukku.swccgo.logic.timing.Action;
import com.gempukku.swccgo.logic.timing.GuiUtils;
import com.gempukku.swccgo.logic.timing.PassthruEffect;

import java.util.*;

/**
 * An effect that causes the performing player to choose and cancel previous battle destiny draws made by the specified player.
 */
public class CancelPreviousBattleDestinyDrawsEffect extends AbstractSubActionEffect {
    private String _battleDestinyOwner;
    private int _numberToRemain;

    /**
     * Creates an effect that causes the specified player to choose and cancel previous battle destiny draws.
     * @param action the action performing this effect
     * @param battleDestinyOwner the player whose battle destiny draws are canceled
     * @param numberToRemain the number of battle destinies that must remaining after others are canceled
     */
    public CancelPreviousBattleDestinyDrawsEffect(Action action, String battleDestinyOwner, int numberToRemain) {
        super(action);
        _battleDestinyOwner = battleDestinyOwner;
        _numberToRemain = numberToRemain;
    }

    @Override
    public boolean isPlayableInFull(SwccgGame game) {
        return true;
    }

    @Override
    protected SubAction getSubAction(SwccgGame game) {
        final GameState gameState = game.getGameState();
        final BattleState battleState = gameState.getBattleState();
        final String performingPlayerId = _action.getPerformingPlayer();

        final SubAction subAction = new SubAction(_action);
        subAction.appendEffect(
                new PassthruEffect(subAction) {
                    @Override
                    protected void doPlayEffect(final SwccgGame game) {
                        final List<PhysicalCard> cancelableDestinyDraws = new LinkedList<PhysicalCard>();
                        final List<Float> cancelableDestinyDrawValues = new LinkedList<Float>();
                        final List<Integer> originalIndexValue = new LinkedList<Integer>();

                        List<PhysicalCard> battleDestinyDraws = new ArrayList<PhysicalCard>(orEmpty(battleState.getBattleDestinyDraws(_battleDestinyOwner)));
                        List<Float> battleDestinyDrawValues = new ArrayList<Float>(orEmpty(battleState.getBattleDestinyDrawsValues(_battleDestinyOwner)));
                        List<Boolean> battleDestinyDrawnCancelableByOpponent = new ArrayList<Boolean>(orEmpty(battleState.getBattleDestinyDrawsCancelableByOpponent(_battleDestinyOwner)));
                        final int numRecordedDraws = battleDestinyDraws.size();

                        // While the player is still drawing, the draws made so far are only known to the drawing of destiny
                        final DrawDestinyEffect drawing = getDrawingInProgress(game, _battleDestinyOwner);
                        if (drawing != null) {
                            for (PhysicalCard card : drawing.getCompletedDestinyCards()) {
                                battleDestinyDraws.add(card);
                                battleDestinyDrawnCancelableByOpponent.add(card != null && mayCancelDrawInProgress(game, drawing, card, performingPlayerId));
                            }
                            battleDestinyDrawValues.addAll(drawing.getCompletedDestinyValues());
                        }

                        for (int i=0; i<battleDestinyDrawnCancelableByOpponent.size(); ++i) {
                            if (battleDestinyDrawnCancelableByOpponent.get(i)) {
                                cancelableDestinyDraws.add(battleDestinyDraws.get(i));
                                cancelableDestinyDrawValues.add(battleDestinyDrawValues.get(i));
                                originalIndexValue.add(i);
                            }
                        }
                        int numToChoose = Math.min(originalIndexValue.size(), battleDestinyDraws.size() - _numberToRemain);
                        if (numToChoose > 0) {

                            // Create map of destiny text
                            Map<PhysicalCard, String> cardTextMap = new HashMap<PhysicalCard, String>();
                            for (int i = 0; i < originalIndexValue.size(); ++i) {
                                cardTextMap.put(cancelableDestinyDraws.get(i), "destiny = " + GuiUtils.formatAsString(cancelableDestinyDrawValues.get(i)));
                            }
                            game.getGameState().sendMessage(performingPlayerId + " is choosing battle destiny draw" + GameUtils.s(numToChoose) + " to cancel");

                            subAction.appendEffect(
                                    new PlayoutDecisionEffect(subAction, performingPlayerId,
                                            new ArbitraryCardsSelectionDecision("Choose " + numToChoose + " battle destiny draw" + GameUtils.s(numToChoose) + " to cancel", cancelableDestinyDraws, cancelableDestinyDraws, numToChoose, numToChoose, cardTextMap) {
                                                @Override
                                                public void decisionMade(String result) throws DecisionResultInvalidException {
                                                    List<Integer> selectedIndexes = getIndexesByResponse(result);
                                                    Set<Integer> originalIndexesToCancel = new HashSet<Integer>();

                                                    StringBuilder msgText = new StringBuilder(performingPlayerId);
                                                    msgText.append(" chooses for battle destiny draws of ");
                                                    for (Integer selectedIndex : selectedIndexes) {
                                                        msgText.append(GameUtils.getCardLink(cancelableDestinyDraws.get(selectedIndex))).append(" (destiny = ").append(GuiUtils.formatAsString(cancelableDestinyDrawValues.get(selectedIndex))).append("), ");
                                                        originalIndexesToCancel.add(originalIndexValue.get(selectedIndex));
                                                    }
                                                    msgText.setLength(msgText.length() - 2);
                                                    msgText.append(" to be canceled");
                                                    gameState.sendMessage(msgText.toString());
                                                    if (drawing != null) {
                                                        Set<Integer> indexesInProgress = new HashSet<Integer>();
                                                        for (Integer index : originalIndexesToCancel) {
                                                            if (index >= numRecordedDraws)
                                                                indexesInProgress.add(index - numRecordedDraws);
                                                        }
                                                        originalIndexesToCancel.removeIf(index -> index >= numRecordedDraws);
                                                        drawing.cancelCompletedDraws(performingPlayerId, indexesInProgress);
                                                        battleState.incrementNumBattleDestinyDrawn(_battleDestinyOwner, indexesInProgress.size());
                                                        if (!originalIndexesToCancel.isEmpty())
                                                            battleState.cancelPreviousBattleDestinyDraws(_battleDestinyOwner, originalIndexesToCancel);
                                                        return;
                                                    }
                                                    battleState.cancelPreviousBattleDestinyDraws(_battleDestinyOwner, originalIndexesToCancel);

                                                    game.getGameState().sendMessage(_battleDestinyOwner + "'s total " + DestinyType.BATTLE_DESTINY.getHumanReadable() + " is " + GuiUtils.formatAsString(battleState.getTotalBattleDestiny(game, _battleDestinyOwner)));
                                                }
                                            }
                                    )
                            );
                        }
                    }
                }
        );
        return subAction;
    }

    private static <T> List<T> orEmpty(List<T> list) {
        return list != null ? list : Collections.<T>emptyList();
    }

    /** The battle destiny drawing of the player that is not finished yet, or null. */
    private static DrawDestinyEffect getDrawingInProgress(SwccgGame game, String battleDestinyOwner) {
        DrawDestinyState state = game.getGameState().getTopDrawDestinyState();
        DrawDestinyEffect drawing = state != null ? state.getDrawDestinyEffect() : null;
        return drawing != null && drawing.getDestinyType() == DestinyType.BATTLE_DESTINY
                && battleDestinyOwner.equals(drawing.getPlayerDrawingDestiny()) ? drawing : null;
    }

    private static boolean mayCancelDrawInProgress(SwccgGame game, DrawDestinyEffect drawing, PhysicalCard card, String playerId) {
        return !game.getModifiersQuerying().mayNotCancelBattleDestinyDraws(game.getGameState(), drawing.getPlayerDrawingDestiny(), playerId, false)
                && !(card == drawing.getDrawnDestinyCard() && drawing.mayNotBeCanceledByPlayer(playerId));
    }

    /** The number of draws of the player's battle destiny drawing in progress that the other player may cancel. */
    public static int getNumCancelableDrawsInProgress(SwccgGame game, String battleDestinyOwner, String playerId) {
        DrawDestinyEffect drawing = getDrawingInProgress(game, battleDestinyOwner);
        int number = 0;
        if (drawing != null) {
            for (PhysicalCard card : drawing.getCompletedDestinyCards()) {
                if (card != null && mayCancelDrawInProgress(game, drawing, card, playerId))
                    number++;
            }
        }
        return number;
    }

    @Override
    protected boolean wasActionCarriedOut() {
        return true;
    }
}
