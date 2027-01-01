package com.gempukku.swccgo.game.seats;

import com.gempukku.swccgo.game.asking.OpponentsMoment;
import com.gempukku.swccgo.common.CardCategory;
import com.gempukku.swccgo.common.TargetId;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.GameUtils;
import com.gempukku.swccgo.logic.actions.AbstractAction;
import com.gempukku.swccgo.logic.actions.InitiateBattleAction;
import com.gempukku.swccgo.logic.actions.RequiredGameTextTriggerAction;
import com.gempukku.swccgo.logic.decisions.MultipleChoiceAwaitingDecision;
import com.gempukku.swccgo.logic.effects.TargetCardsAtSameLocationEffect;
import com.gempukku.swccgo.logic.modifiers.Modifier;
import com.gempukku.swccgo.logic.timing.Action;
import com.gempukku.swccgo.logic.timing.Effect;
import com.gempukku.swccgo.logic.timing.EffectResult;
import com.gempukku.swccgo.logic.timing.TargetingEffect;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * Makes cards that name "opponent" work with more than two players without changing them (docs/multiplayer.md): a card
 * that asks for its player's opponent while the game gathers its lasting effects, triggers or actions is asked once for
 * each opponent, and the answers are joined. With two players a card is asked once, as always.
 */
public final class OpponentChoice {
    private OpponentChoice() {
    }

    /** What a card answered, and whether it asked for its player's opponent on the way. */
    private record Answer<T>(List<T> list, boolean askedForOpponent) {
    }

    private static <T> Answer<T> ask(SeatsInPlay seats, String playerId, String opponent, Supplier<List<T>> card) {
        List<T> list = new ArrayList<>();
        boolean asked = seats.asksForOpponent(playerId, () -> {
            List<T> answer = seats.facing(playerId, opponent, card);
            if (answer != null)
                list.addAll(answer);
        });
        return new Answer<>(list, asked);
    }

    /**
     * The lasting effects of a card against every opponent. Copies made by the same line of the card share a mark, so that
     * an effect that does not depend on the opponent counts once (ModifiersLogic).
     */
    public static List<Modifier> modifiers(SwccgGame game, String playerId, PhysicalCard source, Supplier<List<Modifier>> card) {
        SeatsInPlay seats = game.getGameState().getSeatsInPlay();
        if (seats == null)
            return card.get();
        String host = getOwnerOfHost(game.getGameState(), playerId, source);
        if (host != null)
            return seats.facing(playerId, host, card);
        String facing = game.getGameState().getOpponent(playerId);
        Answer<Modifier> first = ask(seats, playerId, facing, card);
        if (!first.askedForOpponent())
            return first.list();
        Map<String, Object> marks = new HashMap<>();
        List<Modifier> all = new ArrayList<>(mark(first.list(), marks));
        for (String opponent : seats.getOpponents(playerId)) {
            if (!opponent.equals(facing))
                all.addAll(mark(ask(seats, playerId, opponent, card).list(), marks));
        }
        return all;
    }

    private static List<Modifier> mark(List<Modifier> modifiers, Map<String, Object> marks) {
        Map<String, Integer> seen = new HashMap<>();
        for (Modifier modifier : modifiers)
            modifier.setSameLineMark(marks.computeIfAbsent(numbered(seen, modifier.getClass().getName()), line -> new Object()));
        return modifiers;
    }

    private static String numbered(Map<String, Integer> seen, String key) {
        return key + "|" + seen.merge(key, 1, Integer::sum);
    }

    /** Gathers the top-level actions a player has from one card. */
    public static List<Action> topLevelActions(SwccgGame game, String playerId, PhysicalCard card, Supplier<List<Action>> gather) {
        OpponentsMoment.forget();
        GameState gameState = game.getGameState();
        SeatsInPlay seats = gameState.getSeatsInPlay();
        if (isForAnotherOpponent(gameState, playerId, card))
            return Collections.emptyList();
        // In a duel or attack, or against one player in a battle, the opponent is the other one
        if (seats != null && seats.isFighting(gameState, playerId) && (gameState.getBattleState() == null || seats.getOpponentsToChoose(gameState, playerId).size() <= 1))
            return seats.facing(playerId, gameState.getOpponent(playerId), gather);
        // Battles and Force drains start at locations
        return actions(game, playerId, card, null, card.getBlueprint().getCardCategory() == CardCategory.LOCATION, gather);
    }

    /**
     * Gathers the responses a player has from one card.
     * @param causedBy the player who did what is responded to, or null
     */
    public static <A extends Action> List<A> responses(SwccgGame game, String playerId, PhysicalCard card, String causedBy, Supplier<List<A>> gather) {
        return actions(game, playerId, card, causedBy, false, gather);
    }

    /** Responses a location's game text gives to the players on one side of it: each of them has their own. */
    public static <A extends Action> List<A> locationResponses(SwccgGame game, String playerId, PhysicalCard location, String causedBy, Supplier<List<A>> gather) {
        List<A> responses = responses(game, playerId, location, causedBy, gather);
        for (A response : responses) {
            if (response instanceof RequiredGameTextTriggerAction)
                ((RequiredGameTextTriggerAction) response).setTriggerForPlayer(playerId);
        }
        return responses;
    }

    /** What an 'insert' card does when it is revealed: "opponent" is the player in whose deck it was. */
    public static Action insertCardRevealed(SwccgGame game, PhysicalCard card, Supplier<Action> reveal) {
        SeatsInPlay seats = game.getGameState().getSeatsInPlay();
        String deckOwner = card.getZoneOwner();
        if (seats == null || !seats.areOpponents(card.getOwner(), deckOwner))
            return reveal.get();
        Action action = seats.facing(card.getOwner(), deckOwner, reveal);
        if (action != null) {
            action.setActionsByOpponent(card.getOwner(), Collections.<String, Action>emptyMap());
            action.setChosenOpponent(deckOwner);
        }
        return action;
    }

    public static String causedBy(Effect effect) {
        return effect.getAction() == null ? null : effect.getAction().getPerformingPlayer();
    }

    /** The start and end of a turn or phase belong to the player whose turn it is: "at the end of opponent's turn, opponent..." */
    public static String causedBy(SwccgGame game, EffectResult effectResult) {
        switch (effectResult.getType()) {
            case START_OF_TURN:
            case START_OF_PHASE:
            case END_OF_PHASE:
            case END_OF_TURN:
                return game.getGameState().getCurrentPlayerId();
            default:
                return effectResult.getPerformingPlayerId();
        }
    }

    private static <A extends Action> List<A> actions(SwccgGame game, String playerId, PhysicalCard card, String causedBy, boolean alwaysAskForEach, Supplier<List<A>> gather) {
        OpponentsMoment.forget();
        GameState gameState = game.getGameState();
        SeatsInPlay seats = gameState.getSeatsInPlay();
        if (seats == null || playerId == null)
            return gather.get();
        if (isForAnotherOpponent(gameState, playerId, card))
            return Collections.emptyList();
        boolean location = card.getBlueprint().getCardCategory() == CardCategory.LOCATION;
        if (!location && seats.areOpponents(playerId, card.getOwner()))
            return seats.facing(playerId, card.getOwner(), gather);
        String host = getOwnerOfHost(gameState, playerId, card);
        if (host != null) {
            List<A> actions = seats.facingOnly(playerId, host, gather);
            if (actions != null) {
                for (A action : actions) {
                    if (canBeAgainstOneOpponent(action, card))
                        action.setActionsByOpponent(playerId, Collections.singletonMap(host, action));
                }
            }
            return actions;
        }

        boolean opponentCausedIt = seats.areOpponents(playerId, causedBy) && !gameState.areAlliesInBattle(playerId, causedBy);
        String facing = opponentCausedIt ? causedBy : gameState.getOpponent(playerId);
        Answer<A> first = ask(seats, playerId, facing, gather);
        if (!alwaysAskForEach && !first.askedForOpponent())
            return first.list();

        Map<String, Map<String, Action>> offered = new LinkedHashMap<>();
        offer(offered, facing, first.list());
        for (String opponent : seats.getOpponentsToChoose(gameState, playerId)) {
            if (!opponent.equals(facing))
                offer(offered, opponent, ask(seats, playerId, opponent, gather).list());
        }
        List<A> actions = new ArrayList<>();
        for (Map<String, Action> byOpponent : offered.values()) {
            @SuppressWarnings("unchecked")
            A action = (A) byOpponent.values().iterator().next();
            if (opponentCausedIt && byOpponent.containsKey(causedBy))
                action.setActionsByOpponent(playerId, Collections.singletonMap(causedBy, action));
            else if (byOpponent.size() == 1 || canBeAgainstOneOpponent(action, card))
                action.setActionsByOpponent(playerId, byOpponent);
            actions.add(action);
        }
        return actions;
    }

    private static void offer(Map<String, Map<String, Action>> offered, String opponent, List<? extends Action> actions) {
        Map<String, Integer> seen = new HashMap<>();
        for (Action action : actions)
            offered.computeIfAbsent(numbered(seen, action.getClass().getName() + "|" + withoutName(action, opponent)), key -> new LinkedHashMap<>()).put(opponent, action);
    }

    /**
     * What the opponent is chosen for, short enough to read at once: "Force drain at Hoth: whom?",
     * "Fear - Make opponent lose Force: whom?"; and what the answer is needed for besides.
     */
    private static String getQuestion(Action picked, Collection<String> opponents) {
        String text = withoutNames(picked, opponents);
        // A Force drain has no source; it is offered at its location
        PhysicalCard source = picked.getActionSource() != null ? picked.getActionSource() : picked.getActionAttachedToCard();
        if (source != null) {
            String card = GameUtils.getCardLink(source);
            // An action without words of its own only says "Required response from <the card>"
            if (text.matches("(?s)(Required|Optional) response from .*") && text.endsWith(card))
                text = "";
            boolean location = source.getBlueprint().getCardCategory() == CardCategory.LOCATION;
            if (!text.contains(card))
                text = text.isEmpty() ? card : location ? text + " at " + card : card + " - " + text;
        }
        TargetingEffect next = picked instanceof AbstractAction ? ((AbstractAction) picked).getNextTargeting() : null;
        String cards = next instanceof ChoosesOnTable && ((ChoosesOnTable) next).getMaximum() > 1 || next instanceof TargetCardsAtSameLocationEffect
                ? " (the cards you choose next belong to that player)" : "";
        return text + ": whom?" + cards;
    }

    private static String withoutNames(Action action, Collection<String> opponents) {
        String text = action.getText() == null ? "" : action.getText();
        for (String opponent : opponents)
            text = text.replace(opponent, "opponent");
        return text;
    }

    /** Many cards put the opponent's name in the text of the action: "Make Lando lose 3 Force". */
    private static String withoutName(Action action, String opponent) {
        return action.getText() == null ? "" : action.getText().replace(opponent, "opponent");
    }

    /**
     * Finds out which opponent the action is against and goes on with it. The target tells if there is one
     * ({@link OpponentByTarget}); otherwise the player is asked, when that is a choice.
     */
    public static void choose(SwccgGame game, Action picked, final Consumer<Action> goOn) {
        final Map<String, Action> byOpponent = new LinkedHashMap<>(picked.getActionsByOpponent());
        if (byOpponent.isEmpty()) {
            goOn.accept(picked);
            return;
        }
        final GameState gameState = game.getGameState();
        final String playerId = picked.getOpponentChooser();
        for (Action action : byOpponent.values())
            action.setAllowAbort(picked.isAllowAbort());
        picked.setActionsByOpponent(playerId, Collections.<String, Action>emptyMap());
        if (picked instanceof InitiateBattleAction) {
            BattleStart.chooseDefenders(game, playerId, ((InitiateBattleAction) picked).getLocation(), byOpponent.keySet(), defenders -> {
                if (defenders.isEmpty()) {
                    ((InitiateBattleAction) picked).cancelBattle();
                    goOn.accept(picked);
                    return;
                }
                ((InitiateBattleAction) byOpponent.get(defenders.get(0))).setDefenders(defenders);
                goOn(gameState, playerId, defenders.get(0), byOpponent, goOn);
            });
            return;
        }
        if (byOpponent.size() > 1 && isAboutSideOfBattle(gameState, picked, byOpponent.keySet())
                || byOpponent.size() > 1 && byOpponent.entrySet().stream().noneMatch(against -> OpponentInAction.isMeant(against.getValue(), against.getKey()))) {
            goOn.accept(picked);
            return;
        }
        Consumer<String> against = opponent -> goOn(gameState, playerId, opponent, byOpponent, goOn);
        new OpponentByTarget(game, playerId, byOpponent, against, () -> {
            List<String> inSeatOrder = new ArrayList<>(gameState.getSeatsInPlay().getOpponents(playerId));
            inSeatOrder.retainAll(byOpponent.keySet());
            final String[] opponents = inSeatOrder.toArray(new String[0]);
            game.getUserFeedback().sendAwaitingDecision(playerId,
                    new MultipleChoiceAwaitingDecision(getQuestion(picked, byOpponent.keySet()), opponents) {
                        @Override
                        protected void validDecisionMade(int index, String result) {
                            against.accept(opponents[index]);
                        }
                    });
        }).nextStep();
    }

    /** Whether the action changes a value of the battle and these opponents fight on one side. A player outside the battle has to say which side. */
    private static boolean isAboutSideOfBattle(GameState gameState, Action action, Collection<String> opponents) {
        BattleSides sides = gameState.getBattleState() == null ? null : gameState.getBattleState().getSides();
        return sides != null && action instanceof AbstractAction && ((AbstractAction) action).isAboutSideOfBattle()
                && sides.sideOf(opponents.iterator().next()).containsAll(opponents);
    }

    /**
     * When an opponent is chosen for the action and only opponents' cards can be selected, the cards of that opponent;
     * otherwise all these cards.
     */
    public static Collection<PhysicalCard> ofChosenOpponent(SwccgGame game, Action action, Collection<PhysicalCard> cards) {
        SeatsInPlay seats = game.getGameState().getSeatsInPlay();
        if (seats == null || action == null || action.getChosenOpponent() == null || cards.isEmpty())
            return cards;
        List<PhysicalCard> ofOpponent = new ArrayList<>();
        for (PhysicalCard card : cards) {
            if (!isOpponentsCard(seats, action.getPerformingPlayer() != null ? action.getPerformingPlayer() : action.getOpponentChooser(), card))
                return cards;
            if (card.getOwner().equals(action.getChosenOpponent()))
                ofOpponent.add(card);
        }
        return ofOpponent.isEmpty() ? cards : ofOpponent;
    }

    /** Effects on an opponent's side of the table that are about that player also with the table option "each opponent". */
    private static final List<String> ALWAYS_ONE_OPPONENT = List.of(Title.Civil_Disorder, "Ability, Ability, Ability", Title.Order_To_Engage);

    /**
     * The one player a card in play means by "opponent" with more than two players: whose turn counts, who pays, when it is
     * lost. Null when it is not about one opponent, and with two players.
     */
    public static String getOpponentMeant(GameState gameState, PhysicalCard card) {
        SeatsInPlay seats = gameState.getSeatsInPlay();
        return seats == null ? null : getOwnerOfHost(gameState, card.getOwner(), card);
    }

    /** "Opponent may..." on a card that means one opponent: no other opponent of the card's player may. */
    private static boolean isForAnotherOpponent(GameState gameState, String playerId, PhysicalCard card) {
        String meant = getOpponentMeant(gameState, card);
        return meant != null && !meant.equals(playerId) && gameState.areOpponents(playerId, card.getOwner());
    }

    /**
     * A card on an opponent's card is against the owner of that card; so is one on an opponent's pile or side of the table,
     * and an Utinni Effect that targets an opponent's card. A card can also remember its opponent. Null if it is about nobody.
     */
    private static String getOwnerOfHost(GameState gameState, String playerId, PhysicalCard card) {
        SeatsInPlay seats = gameState.getSeatsInPlay();
        String remembered = card.getWhileInPlayData() == null ? null : card.getWhileInPlayData().getOpponentMeant();
        if (seats.areOpponents(playerId, remembered))
            return remembered;
        for (PhysicalCard host = card.getAttachedTo(); host != null; host = host.getAttachedTo()) {
            if (isOpponentsCard(seats, playerId, host))
                return host.getOwner();
        }
        if (card.getBlueprint().getCardCategory() != CardCategory.EFFECT)
            return null;
        Zone zone = card.getZone();
        if ((zone == Zone.SIDE_OF_TABLE && (!seats.isSideCardForEachOpponent() || ALWAYS_ONE_OPPONENT.contains(card.getTitle())) || zone == Zone.FROZEN_PILE || zone == Zone.TOP_OF_FROZEN_PILE)
                && seats.areOpponents(playerId, card.getZoneOwner()))
            return card.getZoneOwner();
        PhysicalCard target = zone != null && zone.isInPlay() ? card.getTargetedCard(gameState, TargetId.UTINNI_EFFECT_TARGET_1) : null;
        return target != null && isOpponentsCard(seats, playerId, target) ? target.getOwner() : null;
    }

    /** Whether the card belongs to an opponent. Locations are for everyone: who brought one says nothing. */
    static boolean isOpponentsCard(SeatsInPlay seats, String playerId, PhysicalCard card) {
        return card.getBlueprint().getCardCategory() != CardCategory.LOCATION && seats.areOpponents(playerId, card.getOwner());
    }

    private static void goOn(GameState gameState, String playerId, String opponent, Map<String, Action> byOpponent, Consumer<Action> goOn) {
        Action action = byOpponent.get(opponent);
        action.setActionsByOpponent(playerId, Collections.<String, Action>emptyMap());
        action.setChosenOpponent(opponent);
        goOn.accept(action);
        // After the step that can be undone was taken: an undo goes back to whom they faced before
        gameState.getSeatsInPlay().faced(playerId, opponent);
    }

    /** Whether the action can be against one opponent; if it really is shows when it is picked ({@link OpponentInAction}). */
    private static boolean canBeAgainstOneOpponent(Action action, PhysicalCard card) {
        if (action.isAlwaysAgainstOneOpponent())
            return true;
        CardCategory category = card.getBlueprint().getCardCategory();
        // Deploying a card is not against anyone; what its game text does later is
        if (action.getType() == Action.Type.PLAY_CARD && category != CardCategory.INTERRUPT && category != CardCategory.EPIC_EVENT && category != CardCategory.EFFECT)
            return false;
        if (action.getType() == Action.Type.RULE_TOP_LEVEL || action.getType() == Action.Type.RULE_TRIGGER)
            return false;
        return true;
    }
}
