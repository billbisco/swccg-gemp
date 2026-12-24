package com.gempukku.swccgo.ai.seats;

import com.gempukku.swccgo.common.CardCategory;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.Player;
import com.gempukku.swccgo.game.SwccgCardBlueprint;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.seats.BattleSides;
import com.gempukku.swccgo.game.seats.SeatsInPlay;
import com.gempukku.swccgo.game.state.BattleState;
import com.gempukku.swccgo.game.state.ForceDrainState;
import com.gempukku.swccgo.game.state.GameEvent;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.decisions.AwaitingDecision;
import com.gempukku.swccgo.logic.decisions.AwaitingDecisionType;
import com.gempukku.swccgo.logic.timing.Action;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Things that must be true in any game with more than two seats, checked while bots play it ({@link SeatsFaultHuntTests}).
 * A breach is noted once for each kind and card, with the turn it was first seen.
 */
final class TableChecks {
    private final SwccgGame _game;
    private final Map<String, String> _breaches = new LinkedHashMap<>();
    private final Map<Integer, String> _missingAtStart = new HashMap<>();
    private boolean _counted;
    private ForceDrainState _drain;
    private int _drainRound = -1;
    private final Map<String, String> _drained = new HashMap<>();
    private String _turn = "";
    private final Set<String> _chose = new HashSet<>();
    /** How it was clear who loses Force, and how often. */
    private final Map<String, Integer> _why = new java.util.TreeMap<>();
    private BattleState _battle;
    private boolean _big;
    private int _battles, _bigBattles, _joined, _stayedOut;
    private final Map<String, Integer> _lifeAtStart = new HashMap<>();
    /** Who was asked for weapons segment actions in this battle, in order, and who acted in this go of a side. */
    private final List<String> _asks = new ArrayList<>();
    private final Set<String> _actedInGo = new HashSet<>();
    /** After a pass in the damage segment: one of them is asked next. */
    private List<String> _passedTo;
    private float _dueAtPass;
    private static final java.util.regex.Pattern OTHERS_FORCE = java.util.regex.Pattern.compile("^(.+) uses \\d+ of (.+)'s Force");
    /** Whose Force was used by whom in a turn. */
    private final Map<String, String> _whoseForce = new HashMap<>();
    private final Map<String, Integer> _special = new java.util.TreeMap<>();
    private String _paysToo;
    /** Bots that joined the battle now going on. */
    private final Set<String> _botJoined = new HashSet<>();
    private int _payments, _passes, _podraces, _podracesWithoutWinner;
    private final List<String> _messages = new ArrayList<>();
    private int _turns, _drains, _losses, _affected;

    TableChecks(SwccgGame game) {
        _game = game;
    }

    /** Kind and card, with where it was first seen. */
    String getCounts() {
        return (_podraces == 0 ? "" : "a Podrace (" + (_game.getGameState().getPodraceWinner() != null ? "won by " + _game.getGameState().getPodraceWinner() + ", lost by " + _game.getGameState().getPodraceLoser()
                : _podracesWithoutWinner > 0 ? "ended without a winner" : "never finished") + "), ") + _turns + " turns, " + _battles + " battles" + " (" + _bigBattles + " with 3 or more players, " + _joined + " joined, " + _stayedOut + " stayed out), " + _payments + " payments, " + _passes + " passed on, " + _drains + " drains, " + _losses + " Force losses, " + _affected + " cards affecting others, special cards " + _special + ", Force lost because " + _why;
    }

    Map<String, String> getBreaches() {
        return _breaches;
    }

    private void breach(String kind, PhysicalCard card, String more) {
        String what = kind + (card == null ? "" : ": " + card.getTitle() + " (" + card.getBlueprintId(true) + ")");
        _breaches.putIfAbsent(what, _turn + (more.isEmpty() ? "" : "; " + more));
    }

    /** Before a player answers. */
    void atQuestion(String asked, AwaitingDecision decision) throws Exception {
        GameState state = _game.getGameState();
        SeatsInPlay seats = state.getSeatsInPlay();
        List<Action> actions = _game.getActionsEnvironment().getActionsInProgress();
        if (actions.isEmpty())
            _chose.clear();
        String current = state.getCurrentPlayerId();
        boolean newTurn = false;
        if (current != null && actions.isEmpty() && seats.getRound() > 0) {
            String turn = "round " + seats.getRound() + ", turn " + state.getPlayersLatestTurnNumber(current) + " of " + current;
            newTurn = !turn.equals(_turn);
            _turn = turn;
        }
        if (!seats.isIn(asked) && !seats.isLeaving(asked))
            breach("a player who is out is asked", null, asked + ": " + decision.getText());
        if (actions.isEmpty() && current != null && seats.getRound() > 0 && !seats.isIn(current) && !seats.isLeaving(current))
            breach("it is the turn of a player who is out", null, current);

        BattleState battle = state.getBattleState();
        if (battle != null && !seats.areOpponents(battle.getDarkPlayer(), battle.getLightPlayer()))
            breach("a battle between partners", battle.getBattleLocation(), battle.getDarkPlayer() + " and " + battle.getLightPlayer());
        inBattle(state, seats, battle, asked, decision, actions);
        ForceDrainState drain = state.getForceDrainState();
        if (drain != null && drain != _drain) {
            _drains++;
            if (!seats.areOpponents(drain.getPlayerId(), drain.getOpponent()))
                breach("a Force drain against a partner", drain.getLocation(), drain.getPlayerId() + " against " + drain.getOpponent());
            if (_drainRound != seats.getRound()) {
                _drainRound = seats.getRound();
                _drained.clear();
            }
            // A partner may drain the other opponent there
            String before = _drained.put(drain.getLocation().getPermanentCardId() + " " + drain.getOpponent(), drain.getPlayerId());
            if (before != null && !before.equals(drain.getPlayerId()))
                breach("a player drained twice in a round from one location", drain.getLocation(), drain.getOpponent() + " by " + before + " and " + drain.getPlayerId());
        }
        _drain = drain;

        if (decision.getText() != null && decision.getText().startsWith("Choose Force to lose") && !actions.isEmpty()) {
            _losses++;
            whoChoseThem(seats, actions, asked);
            for (int i = actions.size() - 1; i >= 0; i--) {
                Action action = actions.get(i);
                if (action.getPerformingPlayer() == null || cardOf(action) == null)
                    continue;
                if (isPartner(seats, action.getPerformingPlayer(), asked) && namesOpponentOnly(cardOf(action)))
                    breach("a partner loses Force to a card that says opponent", cardOf(action),
                            action.getPerformingPlayer() + "'s action \"" + action.getText() + "\", " + asked + " loses");
                break;
            }
        }
        String winner = state.getPodraceWinner(), last = state.getPodraceLoser();
        if (winner != null && last != null && isPartner(seats, winner, last))
            breach("a partner of the winner loses the Podrace", null, last + " to " + winner);
        if (newTurn)
            _turns++;
        if (newTurn)
            atTurn(state, seats);
    }

    /** A battle with sides (docs/multiplayer-battles.md): what each question must respect. */
    private void inBattle(GameState state, SeatsInPlay seats, BattleState battle, String asked, AwaitingDecision decision, List<Action> actions) {
        if (battle != _battle) {
            _battle = battle;
            _big = false;
            _lifeAtStart.clear();
            _asks.clear();
            _passedTo = null;
            _actedInGo.clear();
            if (battle != null) {
                _battles++;
                for (String player : seats.getPlayersIn())
                    _lifeAtStart.put(player, state.getPlayerLifeForce(player));
            }
        }
        BattleSides sides = battle == null ? null : battle.getSides();
        if (sides == null)
            return;
        if (sides.getPlayers().size() > 2 && !_big) {
            _big = true;
            _bigBattles++;
        }
        for (Map.Entry<String, Integer> life : _lifeAtStart.entrySet())
            if (!sides.isIn(life.getKey()) && state.getPlayerLifeForce(life.getKey()) < life.getValue()) {
                life.setValue(state.getPlayerLifeForce(life.getKey()));
                PhysicalCard card = null;
                boolean own = false;
                for (Action action : actions)
                    own |= life.getKey().equals(action.getPerformingPlayer());
                // Somebody outside may still play a card and pay for it
                if (own)
                    continue;
                for (Action action : actions)
                    if (cardOf(action) != null)
                        card = cardOf(action);
                breach("somebody outside a battle loses Force during it", card, life.getKey() + ", battle of " + sides.getAttackers() + " against " + sides.getDefenders() + ", messages " + _messages);
            }
        if (isPayment(battle, decision))
            atPayment(battle, sides, asked, decision);
        if (decision.getText() == null || !decision.getText().startsWith("Choose weapons segment action"))
            return;
        if (!sides.isIn(asked)) {
            breach("somebody outside a battle is asked for a weapons segment action", battle.getBattleLocation(), asked);
            return;
        }
        String before = _asks.isEmpty() ? null : _asks.get(_asks.size() - 1);
        if (before != null && !sides.sideOf(before).contains(asked))
            _actedInGo.clear();
        // The same player twice in a row: an action that came to nothing, or the first two actions
        if (_actedInGo.contains(asked) && !asked.equals(before))
            breach("asked again in a go after acting in it", battle.getBattleLocation(), asked + " after " + _asks);
        _asks.add(asked);
    }

    private static boolean isPayment(BattleState battle, AwaitingDecision decision) {
        String text = decision.getText();
        return battle.isReachedDamageSegment() && decision.getDecisionType() == AwaitingDecisionType.CARD_SELECTION && text != null
                && (text.startsWith("Choose a card from battle to forfeit") || text.startsWith("Choose Force to lose or a card from battle to forfeit"));
    }

    /** Attrition and battle damage: only for what is due, and nobody passes unless somebody after them can pay. */
    private void atPayment(BattleState battle, BattleSides sides, String asked, AwaitingDecision decision) {
        _payments++;
        if (!sides.isIn(asked)) {
            breach("somebody outside a battle is asked to pay for it", battle.getBattleLocation(), asked);
            return;
        }
        boolean damage = battle.getBattleDamageRemaining(_game, asked) > 0;
        if (!damage && battle.getAttritionRemaining(_game, asked) <= 0 && !hasCard(asked, Filters.mustBeForfeited))
            breach("asked to pay when nothing is due", battle.getBattleLocation(), asked);
        // Another card may have paid for the teammate (Inconsequential Losses): then less is due than at the pass
        if (_passedTo != null && !_passedTo.contains(asked) && due(battle, _passedTo.get(0)) >= _dueAtPass)
            for (String player : _passedTo)
                if (canPay(battle, player))
                    breach("passed to a teammate who is not asked", battle.getBattleLocation(), "passed to " + _passedTo + ", asked is " + asked + ", messages " + _messages);
        _passedTo = null;
        Map<String, String[]> params = decision.getDecisionParameters();
        List<String> passTo = passTo(decision);
        for (String player : passTo)
            if (!sides.areAllies(asked, player) || !canPay(battle, player))
                breach("may pass to somebody who cannot pay", battle.getBattleLocation(), asked + " to " + player);
        boolean mayChooseNothing = SafeAnswers.number(params.get("min"), 1) == 0;
        if (mayChooseNothing && passTo.isEmpty() && (damage || !battle.isAttritionIgnorable(_game, asked)))
            breach("may pass when nobody after them can pay", battle.getBattleLocation(), asked + " of " + sides.sideOf(asked));
    }

    /** Nothing may stay due that somebody of the side could still pay. The battle is over, but still there to be asked about. */
    void atBattleEnd() {
        BattleState battle = _game.getGameState().getBattleState();
        BattleSides sides = battle == null ? null : battle.getSides();
        if (sides == null || !battle.isReachedDamageSegment())
            return;
        for (String player : _botJoined)
            if (sides.isIn(player))
                note(battle.isWinner(player) ? "a bot joined and won" : battle.isLoser(player) ? "a bot joined and lost" : "a bot joined, nobody won");
        _botJoined.clear();
        for (String player : sides.getPlayers()) {
            if (!_game.getGameState().getSeatsInPlay().isIn(player))
                continue;
            float damage = battle.getBattleDamageRemaining(_game, player), attrition = battle.getAttritionRemaining(_game, player);
            if (damage > 0 && canPay(battle, player))
                breach("battle damage left at the end that could be paid", battle.getBattleLocation(), player + ": " + damage);
            else if (attrition > 0 && !battle.isAttritionIgnorable(_game, player) && hasCard(player, Filters.any))
                breach("attrition left at the end that could be paid", battle.getBattleLocation(), player + ": " + attrition);
        }
    }

    private boolean hasCard(String player, Filter filter) {
        return Filters.canSpot(_game, null, Filters.and(Filters.owner(player), Filters.participatingInBattle, Filters.mayBeForfeited, filter));
    }

    private boolean canPay(BattleState battle, String player) {
        GameState state = _game.getGameState();
        return hasCard(player, Filters.any)
                || battle.getBattleDamageRemaining(_game, player) > 0 && state.getPlayerLifeForce(player) + state.getHand(player).size() > 0;
    }

    /** Attrition and battle damage left for this player's side. */
    private float due(BattleState battle, String player) {
        return battle.getBattleDamageRemaining(_game, player) + battle.getAttritionRemaining(_game, player);
    }

    private static List<String> passTo(AwaitingDecision decision) {
        String[] passTo = decision.getDecisionParameters().get("passTo");
        return passTo == null || passTo.length == 0 || passTo[0].isEmpty() ? List.of() : List.of(passTo[0].split(","));
    }

    /** A player answered: remembers who chose a player or a card since nothing was being played. */
    void answered(String player, AwaitingDecision decision, String answer) {
        if ("Choose whose Force is used too".equals(decision.getText())) {
            String[] others = decision.getDecisionParameters().get("results");
            SeatsInPlay seats = _game.getGameState().getSeatsInPlay();
            _paysToo = others[SafeAnswers.number(new String[]{answer}, 0)];
            boolean opponentOffered = false;
            for (String other : others) {
                opponentOffered |= seats.areOpponents(player, other);
                if (other.equals(player) || !seats.isIn(other) || _game.getGameState().getForcePile(other).isEmpty())
                    breach("offered to pay, but cannot", null, other + " by " + player);
            }
            note(isPartner(seats, player, _paysToo) ? "a partner pays for a Jawa" : "an opponent pays for a Jawa");
            if (opponentOffered && isPartner(seats, player, _paysToo) && Player.isBot(player))
                breach("a bot lets a partner pay though an opponent could", null, player + " chose " + _paysToo);
        }
        String[] choose = decision.getDecisionParameters().get("choose");
        if (choose != null && choose[0].equals("join")) {
            if ("0".equals(answer))
                _stayedOut++;
            else
            {
                _joined++;
                if (Player.isBot(player))
                    _botJoined.add(player);
            }
        }
        BattleState battle = _game.getGameState().getBattleState();
        if ((answer == null || answer.isEmpty()) && battle != null && isPayment(battle, decision) && !passTo(decision).isEmpty()) {
            _passes++;
            _passedTo = passTo(decision);
            _dueAtPass = due(battle, player);
        }
        if (answer == null || answer.isEmpty())
            return;
        if (decision.getText() != null && decision.getText().startsWith("Choose weapons segment action"))
            _actedInGo.add(player);
        AwaitingDecisionType type = decision.getDecisionType();
        if (type == AwaitingDecisionType.CARD_SELECTION)
            _chose.add(player);
        if (type == AwaitingDecisionType.MULTIPLE_CHOICE) {
            String[] results = decision.getDecisionParameters().get("results");
            if (results != null && results.length > 0 && MultiSeatAi.playerIn(results[0], _game.getGameState().getSeatedPlayers()) != null)
                _chose.add(player);
        }
    }

    /**
     * Whoever makes an opponent lose Force chose that opponent, or chose a card, or could mean nobody else: a battle
     * between the two, or only one opponent left. What is noted here can be right (a card that reacts to something the
     * opponent did); it is a list to read.
     */
    private void whoChoseThem(SeatsInPlay seats, List<Action> actions, String loser) {
        BattleState battle = _game.getGameState().getBattleState();
        for (int i = actions.size() - 1; i >= 0; i--) {
            Action action = actions.get(i);
            String performer = action.getPerformingPlayer();
            PhysicalCard source = cardOf(action);
            // A required trigger is nobody's action: its card's owner stands for it
            if (performer == null && source != null)
                performer = source.getOwner();
            if (performer == null || source == null)
                continue;
            String clear = performer.equals(loser) ? "own action" : !seats.areOpponents(performer, loser) ? "partner"
                    : seats.getOpponents(performer).size() < 2 ? "one opponent left" : _chose.contains(performer) ? "chose a player or card" : null;
            for (Action each : actions)
                if (clear == null && each.getChosenOpponent() != null)
                    clear = "chosen for the action";
            if (clear != null) {
                _why.merge(clear, 1, Integer::sum);
                return;
            }
            if (battle != null && (loser.equals(battle.getDarkPlayer()) || loser.equals(battle.getLightPlayer()))
                    && (performer.equals(battle.getDarkPlayer()) || performer.equals(battle.getLightPlayer()))) {
                _why.merge("in battle", 1, Integer::sum);
                return;
            }
            String text = text(source);
            if (text.contains("each opponent") || text.contains("each player") || text.contains("both players") || text.contains("every opponent")) {
                _why.merge("every opponent", 1, Integer::sum);
                return;
            }
            breach("an opponent loses Force and nobody chose which", source, performer + "'s action \"" + action.getText() + "\" ("
                    + action.getClass().getSimpleName() + "), " + loser + " loses");
            _why.merge("nobody chose", 1, Integer::sum);
            return;
        }
        StringBuilder chain = new StringBuilder("no action with a card:");
        for (Action action : actions)
            chain.append(' ').append(action.getClass().getSimpleName());
        _why.merge(chain.toString(), 1, Integer::sum);
    }

    /** What the page is told: a card affecting others. */
    void onEvent(GameEvent event) {
        if (event.getType() == GameEvent.Type.M && event.getMessage() != null) {
            if (event.getMessage().endsWith(" initiates a Podrace") && ++_podraces > 1)
                breach("a second Podrace in the game", null, "");
            if (event.getMessage().equals("The Podrace ends without a winner"))
                _podracesWithoutWinner++;
            atForceUsed(event.getMessage().replaceAll("<[^>]*>", ""));
            _messages.add(event.getMessage().replaceAll("<[^>]*>", ""));
            if (event.getMessage().contains(System.getProperty("hunt.print", "\n")))
                System.out.println("[at] " + _turn + ": " + _messages);
            if (_messages.size() > 8)
                _messages.remove(0);
        }
        if (event.getType() != GameEvent.Type.CAC || event.getOtherCardIds() == null || event.getCardId() == null)
            return;
        _affected++;
        SeatsInPlay seats = _game.getGameState().getSeatsInPlay();
        PhysicalCard source = _game.getGameState().findCardById(event.getCardId());
        String performer = event.getParticipantId();
        if (source == null || performer == null || !targetsOpponent(source))
            return;
        PhysicalCard partners = null;
        for (int id : event.getOtherCardIds()) {
            PhysicalCard target = _game.getGameState().findCardById(id);
            if (target == null || target.getBlueprint().getCardCategory() == CardCategory.LOCATION)
                continue;
            if (!isPartner(seats, performer, target.getOwner()))
                return;
            partners = target;
        }
        if (partners != null)
            breach("a card that says opponent affects only a partner's card", source, performer + " on " + partners.getOwner() + "'s " + partners.getTitle());
    }

    /** Bill's rulings on single cards that can be seen on the table (docs/multiplayer-special-cards.md). */
    private void atSpecialCards(GameState state, SeatsInPlay seats, Set<PhysicalCard> cards) {
        for (String player : seats.getPlayersIn()) {
            Map<String, PhysicalCard> inserts = new HashMap<>();
            for (PhysicalCard card : state.getReserveDeck(player, false))
                if (card.isInserted() && !card.getOwner().equals(player)) {
                    note("insert cards seen");
                    if (inserts.put(card.getTitle(), card) != null)
                        breach("two insert cards of a name in a Reserve Deck", card, "deck of " + player);
                }
        }
        for (PhysicalCard card : cards) {
            if (card.isBluffCard() && card.getStackedOn() != null) {
                note("bluff cards seen");
                String owner = card.getStackedOn().getOwner();
                if (!owner.equals(card.getOwner()) && !isPartner(seats, owner, card.getOwner()))
                    breach("a bluff card of an opponent", card, card.getOwner() + " at the Bluffs of " + owner);
            }
            if (card.getBlueprintId(true).equals("2_2") && card.getZone() != null && card.getZone().isInPlay()
                    && state.isCardInPlayActive(card) && seats.isIn(card.getOwner())) {
                note("Brainiac seen");
                int most = 0;
                for (String opponent : seats.getOpponents(card.getOwner()))
                    most = Math.max(most, state.getHand(opponent).size());
                float forfeit = _game.getModifiersQuerying().getForfeit(state, card);
                if (forfeit != most && _game.getModifiersQuerying().getModifiersAffecting(state, card).stream().noneMatch(modifier -> modifier.getClass().getSimpleName().equals("ForfeitModifier")))
                    breach("Brainiac's forfeit is not the largest hand of an opponent", card, forfeit + " instead of " + most + ", owner " + card.getOwner() + ", modifiers " + _game.getModifiersQuerying().getModifiersAffecting(state, card).stream().map(modifier -> modifier.getClass().getSimpleName() + " of " + (modifier.getSource(state) == null ? null : modifier.getSource(state).getTitle())).toList());
            }
        }
    }

    /** "p1 uses 2 of p2's Force", "p2 uses 1 Force": who pays for whom. */
    private void atForceUsed(String message) {
        SeatsInPlay seats = _game.getGameState().getSeatsInPlay();
        java.util.regex.Matcher other = OTHERS_FORCE.matcher(message);
        if (other.find()) {
            note("somebody else's Force used");
            if (!seats.areOpponents(other.group(1), other.group(2)))
                breach("uses the Force of a partner", null, message);
            String before = _whoseForce.put(_turn + other.group(1), other.group(2));
            if (before != null && !before.equals(other.group(2)))
                breach("uses the Force of two opponents in a turn", null, message + ", before that " + before + "'s");
        }
        if (_paysToo != null && message.contains(" uses ") && message.contains(" Force")) {
            if (!message.startsWith(_paysToo + " uses "))
                breach("somebody else than the player chosen pays", null, _paysToo + " was chosen: " + message);
            _paysToo = null;
        }
    }

    /** Kalit and Wittin: "your Jawa Siesta is not unique". */
    private boolean isMadeNotUnique(GameState state, PhysicalCard card) {
        return _game.getModifiersQuerying().getModifiersAffecting(state, card).stream().anyMatch(modifier -> modifier.getClass().getSimpleName().equals("NotUniqueModifier"));
    }

    private void note(String what) {
        _special.merge(what, 1, Integer::sum);
    }

    private void atTurn(GameState state, SeatsInPlay seats) throws Exception {
        Map<PhysicalCard, List<String>> places = places(state);
        if (!_counted) {
            _counted = true;
            for (PhysicalCard card : state.getAllPermanentCards())
                if (!places.containsKey(card))
                    _missingAtStart.put(card.getPermanentCardId(), card.getTitle());
        }
        for (PhysicalCard card : state.getAllPermanentCards()) {
            List<String> where = places.get(card);
            if (where == null && !_missingAtStart.containsKey(card.getPermanentCardId()))
                breach("a card is nowhere", card, "owner " + card.getOwner() + ", zone " + card.getZone());
            else if (where != null && where.size() > 1)
                breach("a card is in two places", card, where.toString());
        }

        Map<String, PhysicalCard> uniques = new HashMap<>();
        for (Map.Entry<PhysicalCard, List<String>> entry : places.entrySet()) {
            PhysicalCard card = entry.getKey();
            SwccgCardBlueprint blueprint = card.getBlueprint();
            Zone zone = card.getZone();
            boolean location = blueprint.getCardCategory() == CardCategory.LOCATION;
            boolean out = !seats.isIn(card.getOwner()) && !seats.isLeaving(card.getOwner());
            // A card that an opponent took and keeps under a card of their own (grabbers) stays there
            boolean kept = card.getStackedOn() != null && seats.isIn(card.getStackedOn().getOwner());
            if (out && !location && !kept && zone != Zone.LOST_PILE && zone != Zone.TOP_OF_LOST_PILE && zone != Zone.OUT_OF_PLAY
                    && zone != Zone.OUTSIDE_OF_DECK)
                breach("a card of a player who is out is still in " + zone, card, "owner " + card.getOwner());
            String where = entry.getValue().get(0);
            if (zone != null && (where.startsWith("_reserve") || where.startsWith("_force") || where.startsWith("_used") || where.startsWith("_lost") || where.startsWith("_hands"))
                    && !where.endsWith(" of " + card.getOwner()) && !card.isInserted())
                breach("a card is in somebody else's pile", card, "owner " + card.getOwner() + ", in " + where);
            for (PhysicalCard on : new PhysicalCard[]{card.getAttachedTo(), card.getStackedOn()}) {
                if (on == null)
                    continue;
                if (!places.containsKey(on) || !on.getZone().isInPlay() && on.getZone() != Zone.STACKED)
                    breach("a card is on something that left the table", card, "on " + on.getTitle() + " in " + on.getZone());
            }
            if (zone != null && zone.isInPlay() && card.getZoneOwner() != null && !location
                    && !seats.isIn(card.getZoneOwner()) && !seats.isLeaving(card.getZoneOwner()) && zone != Zone.ATTACHED)
                breach("a card stands on the side of a player who is out", card, "owner " + card.getOwner() + ", side of " + card.getZoneOwner());
            if (zone != null && zone.isInPlay() && blueprint.getUniqueness() == Uniqueness.UNIQUE && !location && !isMadeNotUnique(state, card)) {
                PhysicalCard other = uniques.put(card.getOwner() + "|" + card.getTitle(), card);
                if (other != null)
                    breach("a unique card twice on the table for one owner", card, "owner " + card.getOwner() + ", " + other.getZone() + " and " + zone);
            }
        }
        if (state.isDuringPodrace() && places.keySet().stream().noneMatch(card -> card.getZone() != null && card.getZone().isInPlay() && state.isDuringPodraceStartedByCard(card)))
            breach("a Podrace whose card has left the table", null, "");
        atSpecialCards(state, seats, places.keySet());
        for (String player : seats.getPlayersIn())
            if (state.getPlayerLifeForce(player) <= 0)
                breach("a player with no Life Force plays on", null, player);
    }

    /** Every card with the lists it is in. The engine's own lists are private and have no common way in. */
    @SuppressWarnings("unchecked")
    private static Map<PhysicalCard, List<String>> places(GameState state) throws Exception {
        Map<PhysicalCard, List<String>> places = new IdentityHashMap<>();
        for (Field field : GameState.class.getDeclaredFields()) {
            boolean cards = field.getGenericType().getTypeName().endsWith("List<com.gempukku.swccgo.game.PhysicalCard>>");
            if (!cards && !field.getName().equals("_inPlay"))
                continue;
            field.setAccessible(true);
            Object value = field.get(state);
            Map<String, List<PhysicalCard>> lists = cards ? (Map<String, List<PhysicalCard>>) value : Collections.singletonMap(null, (List<PhysicalCard>) value);
            for (String owner : lists.keySet())
                for (PhysicalCard card : lists.get(owner))
                    places.computeIfAbsent(card, key -> new ArrayList<>()).add(field.getName() + (owner == null ? "" : " of " + owner));
        }
        return places;
    }

    private static PhysicalCard cardOf(Action action) {
        return action.getActionSource() != null ? action.getActionSource() : action.getActionAttachedToCard();
    }

    private static boolean isPartner(SeatsInPlay seats, String player, String other) {
        return player != null && other != null && !player.equals(other) && !seats.areOpponents(player, other);
    }

    private static String text(PhysicalCard card) {
        SwccgCardBlueprint blueprint = card.getBlueprint();
        String text = blueprint.getCardCategory() == CardCategory.LOCATION
                ? blueprint.getLocationDarkSideGameText() + " " + blueprint.getLocationLightSideGameText() : String.valueOf(blueprint.getGameText());
        return text.toLowerCase(Locale.ROOT);
    }

    private static boolean namesOpponentOnly(PhysicalCard card) {
        String text = text(card);
        return text.contains("opponent") && !text.contains("both players") && !text.contains("each player");
    }

    private static boolean targetsOpponent(PhysicalCard card) {
        return text(card).contains("opponent's") || text(card).contains("an opponent");
    }
}
