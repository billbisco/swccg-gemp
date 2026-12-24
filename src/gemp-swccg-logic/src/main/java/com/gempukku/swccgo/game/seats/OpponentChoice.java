package com.gempukku.swccgo.game.seats;

import com.gempukku.swccgo.common.CardCategory;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgCardBlueprint;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.decisions.MultipleChoiceAwaitingDecision;
import com.gempukku.swccgo.logic.timing.Action;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * "A card says opponent: the player picks one opponent when the card is played" (docs/multiplayer.md), at the one place
 * where a player picks an action. The actions of a card that may ask for the opponent are gathered once for each
 * opponent and offered as one; when the player picks it, they are asked which opponent they mean.
 */
public final class OpponentChoice {
    private OpponentChoice() {
    }

    /**
     * Gathers a player's top-level actions from one card.
     * @param gather gathers the actions against the opponent the player is facing
     */
    public static List<Action> gather(SwccgGame game, String playerId, PhysicalCard card, Supplier<List<Action>> gather) {
        GameState gameState = game.getGameState();
        TableSeats seats = gameState.getTableSeats();
        if (seats == null)
            return gather.get();
        if (card.getOwner() != null && seats.areOpponents(playerId, card.getOwner()) && card.getBlueprint().getCardCategory() != CardCategory.LOCATION)
            return seats.facing(playerId, card.getOwner(), gather);

        String facing = gameState.getOpponent(playerId);
        List<String> opponents = seats.getOpponents(playerId);
        if (!playerId.equals(gameState.getCurrentPlayerId()) || gameState.isDuringBattle() || gameState.isDuringAttack()
                || opponents.size() < 2 || !mayAskForOpponent(card))
            return seats.facing(playerId, facing, gather);

        if (opponents.remove(facing))
            opponents.add(0, facing);
        Map<String, Map<String, Action>> offered = new LinkedHashMap<>();
        for (String opponent : opponents) {
            List<Action> actions = seats.facing(playerId, opponent, gather);
            if (actions == null)
                continue;
            Map<String, Integer> seen = new HashMap<>();
            for (Action action : actions) {
                String same = action.getClass().getName() + "|" + action.getText();
                same += "|" + seen.merge(same, 1, Integer::sum);
                offered.computeIfAbsent(same, key -> new LinkedHashMap<>()).put(opponent, action);
            }
        }
        List<Action> actions = new ArrayList<>();
        for (Map<String, Action> byOpponent : offered.values()) {
            Action action = byOpponent.values().iterator().next();
            if (isAgainstOneOpponent(action, card))
                action.setActionsByOpponent(byOpponent);
            actions.add(action);
        }
        return actions;
    }

    /** Asks the player which opponent the picked action is against, when that is a choice, and goes on with it. */
    public static void choose(SwccgGame game, final String playerId, Action picked, final Consumer<Action> goOn) {
        final Map<String, Action> byOpponent = picked.getActionsByOpponent();
        if (byOpponent.isEmpty()) {
            goOn.accept(picked);
            return;
        }
        final GameState gameState = game.getGameState();
        if (byOpponent.size() == 1) {
            goOn(gameState, playerId, byOpponent.keySet().iterator().next(), byOpponent, goOn);
            return;
        }
        final String[] opponents = byOpponent.keySet().toArray(new String[0]);
        game.getUserFeedback().sendAwaitingDecision(playerId,
                new MultipleChoiceAwaitingDecision("Choose an opponent: " + picked.getText(), opponents) {
                    @Override
                    protected void validDecisionMade(int index, String result) {
                        goOn(gameState, playerId, opponents[index], byOpponent, goOn);
                    }
                });
    }

    private static void goOn(GameState gameState, String playerId, String opponent, Map<String, Action> byOpponent, Consumer<Action> goOn) {
        Action action = byOpponent.get(opponent);
        action.setActionsByOpponent(Collections.<String, Action>emptyMap());
        action.setChosenOpponent(opponent);
        gameState.chooseOpponent(playerId, opponent);
        goOn.accept(action);
    }

    /**
     * Locations (battles and Force drains start there) and cards whose game text names an opponent. A character, starship
     * or other card that is only deployed now names its opponent later, while it is in play.
     */
    private static boolean mayAskForOpponent(PhysicalCard card) {
        CardCategory category = card.getBlueprint().getCardCategory();
        if (category == CardCategory.LOCATION)
            return card.getZone() != null && card.getZone().isInPlay();
        return namesOpponent(card.getBlueprint())
                && (category == CardCategory.INTERRUPT || category == CardCategory.EPIC_EVENT || category == CardCategory.EFFECT
                || card.getZone() == null || card.getZone().isInPlay());
    }

    private static boolean isAgainstOneOpponent(Action action, PhysicalCard card) {
        if (action.isAlwaysAgainstOneOpponent())
            return true;
        return (action.isFromGameText() || action.getType() == Action.Type.PLAY_CARD) && namesOpponent(card.getBlueprint());
    }

    private static boolean namesOpponent(SwccgCardBlueprint blueprint) {
        if (blueprint.getCardCategory() == CardCategory.LOCATION)
            return namesOpponent(blueprint.getLocationDarkSideGameText()) || namesOpponent(blueprint.getLocationLightSideGameText());
        return namesOpponent(blueprint.getGameText());
    }

    private static boolean namesOpponent(String gameText) {
        return gameText != null && gameText.toLowerCase(Locale.ROOT).contains("opponent");
    }
}
