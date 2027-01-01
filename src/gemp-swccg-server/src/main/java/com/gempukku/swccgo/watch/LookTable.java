package com.gempukku.swccgo.watch;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.decisions.AwaitingDecision;
import com.gempukku.swccgo.logic.decisions.DecisionResultInvalidException;
import com.gempukku.swccgo.logic.timing.DefaultUserFeedback;
import com.gempukku.swccgo.logic.vo.SwccgDeck;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Sets out the board of a {@link LookCheck} in a real game and plays its moves. Every card is put in place with the
 * same {@link GameState} calls the test rig uses; no rule is repeated here.
 * In a live game, hold the game's write lock while using it.
 */
public final class LookTable {
    /** Stormtrooper and Rebel Trooper: plain cards for the piles. */
    private static final Map<Side, String> FILLER = Map.of(Side.DARK, "1_194", Side.LIGHT, "1_28");
    private static final int FILLER_COUNT = 40;
    private static final String START = "start";
    private static final int MOST_ANSWERS = 1000;

    private final SwccgGame _game;
    private final DefaultUserFeedback _feedback;
    private final LookCheck _check;
    private final Map<String, Integer> _cards = new HashMap<>();
    private final List<LookMove> _moves = new ArrayList<>();
    private final List<Integer> _stepOfMove = new ArrayList<>();
    private final List<LookMove> _done = new ArrayList<>();

    public LookTable(SwccgGame game, DefaultUserFeedback feedback, LookCheck check) {
        _game = game;
        _feedback = feedback;
        _check = check;
        for (int step = 0; step < check.steps().size(); step++) {
            for (LookMove move : check.steps().get(step).moves()) {
                _moves.add(move);
                _stepOfMove.add(step);
            }
        }
    }

    public static SwccgDeck deck(LookCheck check, Side side) {
        SwccgDeck deck = new SwccgDeck("Look check: " + check.title());
        deck.addCard(check.startingLocation(side));
        for (String blueprintId : check.cards(side).values())
            deck.addCard(blueprintId);
        for (int i = 0; i < FILLER_COUNT; i++)
            deck.addCard(FILLER.get(side));
        return deck;
    }

    /** Starts the game, sets out the board and plays on to where the person takes over. */
    public void setUp() {
        _game.startGame();
        nameCards(Side.DARK);
        nameCards(Side.LIGHT);
        for (int i = 0; i < MOST_ANSWERS && gameState().getCurrentPhase() != Phase.ACTIVATE; i++) {
            String player = decidingPlayer();
            AwaitingDecision decision = _feedback.getAwaitingDecision(player);
            String start = LookMove.pick(_game.getSide(player), "", startName(_game.getSide(player))).answer(this, player, decision);
            answer(player, start != null ? start : passAnswer(decision));
        }
        for (Side side : Side.values()) {
            String player = _game.getPlayer(side);
            for (PhysicalCard card : new ArrayList<>(gameState().getHand(player)))
                toPile(card, Zone.RESERVE_DECK);
            // The named cards start out of the way, so none of them is drawn or activated by accident
            for (String name : _check.cards(side).keySet())
                put(card(name), Zone.OUT_OF_PLAY);
        }
        _check.arrange(this);
    }

    private void nameCards(Side side) {
        Map<String, String> wanted = new HashMap<>(_check.cards(side));
        wanted.put(startName(side), _check.startingLocation(side));
        for (PhysicalCard card : gameState().getAllPermanentCards()) {
            if (card.getBlueprint().getSide() != side)
                continue;
            for (Map.Entry<String, String> entry : wanted.entrySet()) {
                if (!_cards.containsKey(entry.getKey()) && entry.getValue().equals(card.getBlueprintId(true))) {
                    _cards.put(entry.getKey(), card.getPermanentCardId());
                    break;
                }
            }
        }
        for (String name : wanted.keySet())
            if (!_cards.containsKey(name))
                throw new IllegalStateException(_check.id() + ": no card for " + name + " (" + wanted.get(name) + ")");
    }

    private static String startName(Side side) {
        return side.name().toLowerCase() + "-" + START;
    }

    // ---- the board ----

    public SwccgGame game() {
        return _game;
    }

    public GameState gameState() {
        return _game.getGameState();
    }

    /** A card by the name the look check gave it. Still right after the player reverts the game. */
    public PhysicalCard card(String name) {
        Integer id = _cards.get(name);
        if (id == null)
            throw new IllegalArgumentException(_check.id() + ": no card named " + name);
        return _game.findCardByPermanentId(id);
    }

    public PhysicalCard darkStart() {
        return card(startName(Side.DARK));
    }

    public PhysicalCard lightStart() {
        return card(startName(Side.LIGHT));
    }

    /** Puts locations on the table, left to right where the game allows it. */
    public void locations(String... names) {
        for (String name : names) {
            PhysicalCard location = card(name);
            offTable(location);
            gameState().addLocationToTable(_game, location, gameState().getLocationPlacement(_game, location, null, null).getLast());
        }
    }

    /** Whether the table has a place for this location now. */
    boolean hasPlaceFor(String name) {
        String planet = card(name).getBlueprint().getCardSubtype() == CardSubtype.SYSTEM ? card(name).getBlueprint().getDeploysOrbitingSystem() : null;
        if (planet != null && Filters.findFirstFromTopLocationsOnTable(_game, Filters.and(Filters.system, Filters.title(planet))) == null)
            return false;
        return !gameState().getLocationPlacement(_game, card(name), null, null).isEmpty();
    }

    public void at(PhysicalCard location, String... names) {
        for (String name : names) {
            offTable(card(name));
            gameState().playCardToLocation(card(name), location, card(name).getOwner());
        }
    }

    public void at(String location, String... names) {
        at(card(location), names);
    }

    public void attach(String bearer, String... names) {
        for (String name : names) {
            offTable(card(name));
            gameState().attachCard(card(name), card(bearer));
        }
    }

    public void pilot(String ship, String... names) {
        for (String name : names) {
            offTable(card(name));
            gameState().attachCardInPilotCapacitySlot(card(name), card(ship));
        }
    }

    public void passenger(String ship, String... names) {
        for (String name : names) {
            offTable(card(name));
            gameState().attachCardInPassengerCapacitySlot(card(name), card(ship));
        }
    }

    public void stack(String on, String... names) {
        for (String name : names) {
            offTable(card(name));
            gameState().stackCard(card(name), card(on), false, false, false);
        }
    }

    /** Face-down cards that only their owner may look at, as under Cyborg Construct. */
    public void stackFaceDown(String on, String... names) {
        for (String name : names) {
            offTable(card(name));
            gameState().stackCard(card(name), card(on), true, false, false);
        }
    }

    public void orbit(String system, String planet) {
        card(system).setSystemOrbited(planet);
    }

    public void imprison(String captive, String prison) {
        gameState().imprisonCharacter(_game, card(captive), card(prison));
    }

    public void sideOfTable(String... names) {
        for (String name : names)
            put(card(name), Zone.SIDE_OF_TABLE);
    }

    /** Puts an Objective on table as if its own deployment had been done. */
    public void objective(String name) {
        card(name).setObjectiveDeploymentComplete(true);
        sideOfTable(name);
    }

    public void hand(String... names) {
        for (String name : names)
            put(card(name), Zone.HAND);
    }

    /** Puts cards on top of their owner's pile; the last one named ends on top. */
    public void onTopOf(Zone pile, String... names) {
        for (String name : names) {
            offTable(card(name));
            gameState().addCardToTopOfZone(card(name), pile, card(name).getOwner());
        }
    }

    /** Fills a side's Force Pile from its Reserve Deck. */
    public void force(Side side, int count) {
        String player = _game.getPlayer(side);
        while (gameState().getForcePile(player).size() < count) {
            PhysicalCard card = gameState().getReserveDeck(player).getLast();
            offTable(card);
            gameState().addCardToTopOfZone(card, Zone.FORCE_PILE, player);
        }
    }

    /** Leaves this many cards in a side's Reserve Deck; the others go out of play. */
    public void reserve(Side side, int count) {
        String player = _game.getPlayer(side);
        while (gameState().getReserveDeck(player).size() > count)
            put(gameState().getReserveDeck(player).getLast(), Zone.OUT_OF_PLAY);
    }

    public void capture(String captive, String escort) {
        gameState().seizeCharacter(_game, card(captive), card(escort));
    }

    public void freeze(String captive) {
        gameState().freezeCharacter(card(captive));
    }

    public void captureStarship(String starship, String heldBy) {
        gameState().captureStarship(_game, card(starship), card(heldBy));
    }

    private void put(PhysicalCard card, Zone zone) {
        offTable(card);
        gameState().addCardToZone(card, zone, card.getOwner());
    }

    private void toPile(PhysicalCard card, Zone pile) {
        put(card, pile);
    }

    private void offTable(PhysicalCard card) {
        if (card.getZone() != null)
            gameState().removeCardsFromZone(List.of(card));
    }

    // ---- playing ----

    /** Both players pass until it is this phase of this side's turn and that player is asked for an action. */
    public void skipTo(Side turnOf, Phase phase) {
        for (int i = 0; i < MOST_ANSWERS; i++) {
            if (isTurnAndPhase(turnOf, phase) && isPhaseAction(_feedback.getAwaitingDecision(_game.getPlayer(turnOf))))
                return;
            String player = decidingPlayer();
            answer(player, passAnswer(_feedback.getAwaitingDecision(player)));
        }
        throw new IllegalStateException(_check.id() + ": never came to " + turnOf + " " + phase);
    }

    /** Either player may be the one who is asked. */
    boolean isTurnAndPhase(Side turnOf, Phase phase) {
        return gameState().getCurrentPhase() == phase && _game.getPlayer(turnOf).equals(gameState().getCurrentPlayerId())
                && isPhaseAction(_feedback.getAwaitingDecision(decidingPlayer()));
    }

    /** "Choose Deploy action or Pass" and its like: passing here gives up the phase. */
    static boolean isPhaseAction(AwaitingDecision decision) {
        return decision != null && decision.getText() != null && decision.getText().endsWith(" action or Pass");
    }

    /**
     * What the script answers to this player's pending decision: the next move if it is due, else a pass.
     * @return null when the script has nothing left to say, or when it would have to give up the player's phase
     */
    public Reply nextReply(String player) {
        AwaitingDecision decision = _feedback.getAwaitingDecision(player);
        if (decision == null)
            return null;
        Side side = _game.getSide(player);
        boolean passing = false;
        for (int i = 0; i < _moves.size(); i++) {
            LookMove move = _moves.get(i);
            if (_done.contains(move))
                continue;
            if (move.isPassing()) {
                if (move.hasArrived(this)) {
                    _done.add(move);
                    continue;
                }
                if (move.side() == side)
                    passing = true;
                break;
            }
            if (move.side() != side)
                continue;
            String answer = move.answer(this, player, decision);
            if (answer != null)
                return new Reply(decision.getAwaitingDecisionId(), answer, move, _stepOfMove.get(i));
        }
        if (isPhaseAction(decision) && !passing)
            return null;
        return new Reply(decision.getAwaitingDecisionId(), passAnswer(decision), null, -1);
    }

    /** The step the person is on: the first with moves of this side still to play, or the number of steps when done. */
    public int currentStep(Side side) {
        for (int i = 0; i < _moves.size(); i++)
            if (_moves.get(i).side() == side && !_done.contains(_moves.get(i)) && !_moves.get(i).hasArrived(this))
                return _stepOfMove.get(i);
        return _check.steps().size();
    }

    public void played(Reply reply) {
        if (reply.move() == null)
            return;
        // A player who did the earlier moves by hand is past them
        for (LookMove move : _moves) {
            if (!_done.contains(move) && move.side() == reply.move().side())
                _done.add(move);
            if (move == reply.move())
                return;
        }
    }

    public record Reply(int decisionId, String answer, LookMove move, int step) {
    }

    /** Plays the whole script for both seats, in order. Fails when a move cannot be made. */
    public void playAll() {
        for (int i = 0; i < _moves.size(); i++)
            play(_moves.get(i));
        settle();
    }

    /** Plays the moves up to and including this step (counted from 1). */
    public void playStep(int step) {
        for (int i = 0; i < _moves.size(); i++)
            if (_stepOfMove.get(i) == step - 1)
                play(_moves.get(i));
        settle();
    }

    private void play(LookMove move) {
        for (int i = 0; i < MOST_ANSWERS; i++) {
            if (move.hasArrived(this)) {
                _done.add(move);
                return;
            }
            String player = decidingPlayer();
            AwaitingDecision decision = _feedback.getAwaitingDecision(player);
            if (_game.getSide(player) == move.side()) {
                String answer = move.answer(this, player, decision);
                if (answer != null) {
                    _done.add(move);
                    answer(player, answer);
                    return;
                }
                if (isPhaseAction(decision) && !move.isPassing())
                    break;
            }
            answer(player, passAnswer(decision));
        }
        String player = decidingPlayer();
        AwaitingDecision decision = _feedback.getAwaitingDecision(player);
        String[] actions = decision.getDecisionParameters().get("actionText");
        throw new IllegalStateException(_check.id() + ": cannot " + move + "; " + player + " is asked: " + decision.getText()
                + (actions == null ? "" : " " + String.join(" | ", actions)));
    }

    /** Passes until somebody has a real choice again: the next move, or any action to take. */
    private void settle() {
        for (int i = 0; i < MOST_ANSWERS && !_game.isFinished() && !isSettled(decidingPlayer()); i++) {
            String player = decidingPlayer();
            answer(player, passAnswer(_feedback.getAwaitingDecision(player)));
        }
    }

    /** True unless this player's pending decision only finishes what the last move began (responses, how much Force). */
    public boolean isSettled(String player) {
        AwaitingDecision decision = _feedback.getAwaitingDecision(player);
        if (decision == null || decision.getText().endsWith("or Pass"))
            return true;
        for (LookMove move : _moves)
            if (!_done.contains(move))
                return _game.getSide(player) == move.side() && move.answer(this, player, decision) != null;
        return false;
    }

    private String decidingPlayer() {
        for (String player : _feedback.getUsersPendingDecision())
            return player;
        throw new IllegalStateException(_check.id() + ": nobody has a decision to make");
    }

    private void answer(String player, String answer) {
        AwaitingDecision decision = _feedback.getAwaitingDecision(player);
        _feedback.participantDecided(player);
        try {
            decision.decisionMade(answer);
        } catch (DecisionResultInvalidException ex) {
            throw new IllegalStateException(_check.id() + ": the game refused '" + answer + "' to " + decision.getText(), ex);
        }
        _game.carryOutPendingActionsUntilDecisionNeeded();
    }

    /** The answer that does as little as possible. */
    static String passAnswer(AwaitingDecision decision) {
        Map<String, String[]> params = decision.getDecisionParameters();
        switch (decision.getDecisionType()) {
            case CARD_ACTION_CHOICE:
                return "true".equals(first(params, "noPass")) ? "0" : "";
            case ACTION_CHOICE:
                return "0";
            case ARBITRARY_CARDS:
            case CARD_SELECTION: {
                int least = Integer.parseInt(first(params, "min"));
                String[] ids = params.get("cardId");
                String[] selectable = params.get("selectable");
                List<String> chosen = new ArrayList<>();
                for (int i = 0; i < ids.length && chosen.size() < least; i++)
                    if (selectable == null || Boolean.parseBoolean(selectable[i]))
                        chosen.add(ids[i]);
                return String.join(",", chosen);
            }
            case INTEGER: {
                // Letting the opponent activate all their Force at once is the quickest pass
                String number = decision.getText().startsWith("Choose amount of Force to allow") ? first(params, "max") : first(params, "defaultValue");
                if (number == null)
                    number = first(params, "min");
                return number == null ? "0" : number;
            }
            case MULTIPLE_CHOICE: {
                String[] results = params.get("results");
                boolean wantsPass = decision.getText().contains("Do you want to Pass?");
                for (int i = 0; i < results.length; i++)
                    if (results[i].equals(wantsPass ? "Yes" : "No"))
                        return String.valueOf(i);
                String usual = first(params, "defaultIndex");
                return usual == null || usual.startsWith("-") ? "0" : usual;
            }
            default:
                return "0";
        }
    }

    private static String first(Map<String, String[]> params, String name) {
        String[] values = params.get(name);
        return values == null || values.length == 0 ? null : values[0];
    }
}
