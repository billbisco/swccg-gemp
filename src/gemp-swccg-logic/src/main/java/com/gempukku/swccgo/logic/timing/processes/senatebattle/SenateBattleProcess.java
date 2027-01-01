package com.gempukku.swccgo.logic.timing.processes.senatebattle;

import java.util.HashMap;
import com.gempukku.swccgo.logic.senatebattle.SenateBattleTable;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Agenda;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.GameUtils;
import com.gempukku.swccgo.logic.decisions.IntegerAwaitingDecision;
import com.gempukku.swccgo.logic.decisions.MultipleChoiceAwaitingDecision;
import com.gempukku.swccgo.logic.senatebattle.BattleDestiny;
import com.gempukku.swccgo.logic.senatebattle.Delegation;
import com.gempukku.swccgo.logic.senatebattle.EffectOnTable;
import com.gempukku.swccgo.logic.senatebattle.Motion;
import com.gempukku.swccgo.logic.senatebattle.Politician;
import com.gempukku.swccgo.logic.senatebattle.Position;
import com.gempukku.swccgo.logic.senatebattle.SenateBattleEvent;
import com.gempukku.swccgo.logic.senatebattle.SenateBattleOption;
import com.gempukku.swccgo.logic.senatebattle.SenateBattleTable;
import com.gempukku.swccgo.logic.senatebattle.SenateBattleTutorial;
import com.gempukku.swccgo.logic.senatebattle.Senator;
import com.gempukku.swccgo.logic.senatebattle.ShownCard;
import com.gempukku.swccgo.logic.senatebattle.Tactic;
import com.gempukku.swccgo.logic.senatebattle.Tactic.When;
import com.gempukku.swccgo.logic.stakes.Stakes;
import com.gempukku.swccgo.logic.timing.processes.GameProcess;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.function.IntConsumer;

/**
 * The whole of a Senate Battle, in place of the starting effects, starting locations and turns of a normal game. See
 * {@link SenateBattleTable} for the rules.
 *
 * <p>Each call to {@link #process} does one step and returns; the game answers any question the step asked before it
 * calls the next one. A step that needs more than one question puts its later parts in front of what is still to do.</p>
 */
public class SenateBattleProcess implements GameProcess {
    /** Things done in one turn; nobody gets there, but a turn always ends. */
    private static final int MOST_ACTIONS = 40;

    private interface Step {
        void take(SwccgGame game);
    }

    /** The answers to a question, and what each leads to. */
    private static final class Choices {
        final List<SenateBattleOption> options = new ArrayList<>();
        final List<Step> steps = new ArrayList<>();

        void add(SenateBattleOption option, Step step) {
            options.add(option);
            steps.add(step);
        }

        boolean isEmpty() {
            return options.isEmpty();
        }
    }

    private final SenateBattleTable _table;
    private final Deque<Step> _todo = new ArrayDeque<>();
    /** Things done in this turn. */
    private int _actions;
    /** Exchanges about this motion so far. */
    private int _banters;
    private Senator _lastSpeaker;
    /** What has been done on this motion that can be done once: "seat objective_fetch". */
    private final Set<String> _done = new HashSet<>();
    /** Who has retrieved Force with Might Of The Republic or Squabbling Delegates, once per game. */
    private final Set<String> _retrieved = new HashSet<>();
    /** The attrition against each side when the damage segment began: what immunity looks at. */
    private final Map<String, Integer> _attrition = new HashMap<>();

    public SenateBattleProcess(SenateBattleTable table) {
        _table = table;
        _todo.add(this::setUp);
    }

    @Override
    public void process(SwccgGame game) {
        Step step = _todo.poll();
        if (step != null)
            step.take(game);
        if (_table.getNumber() > 0 && _table.getWinner() == null)
            for (Delegation side : _table.getDelegations())
                if (_table.flips(side))
                    note(game, "flip", side, side.getName() + " flips the Objective: " + _table.getObjectiveTitle(side) + ".").card(objective(side)).with("flipped", _table.isFlipped(side));
    }

    @Override
    public GameProcess getNextProcess() {
        return this;
    }

    // ---- before the first motion

    private void setUp(SwccgGame game) {
        GameState gameState = game.getGameState();
        for (Delegation side : _table.getDelegations()) {
            String seat = side.getSeat();
            PhysicalCard leader = null;
            for (PhysicalCard card : gameState.getReserveDeck(seat))
                if (leader == null && card.getBlueprintId(true).equals(side.getLeader().getBlueprintId()))
                    leader = card;
            if (leader == null)
                throw new IllegalStateException("The deck of " + seat + " needs its leader");
            gameState.removeCardsFromZone(List.of(leader));
            gameState.addCardToZone(leader, Zone.SIDE_OF_TABLE, seat);
            side.join(new Senator(leader, side.getLeader(), true));
            gameState.shuffleReserveDeck(seat);
        }
        _table.setAgenda(drawAgenda(random(game)));
        if (_table.isTutorial())
            prepareTutorial(game);
        Delegation first = _table.getDelegations().get(0), second = _table.getDelegations().get(1);
        gameState.sendMessage(GameUtils.getCardLink(first.getLeaderOnFloor().getCard()) + " against " + GameUtils.getCardLink(second.getLeaderOnFloor().getCard())
                + ". " + _table.getTarget() + " motions; whoever has taken less damage wins.");
        for (Delegation side : _table.getDelegations()) {
            activate(game, side, SenateBattleTable.STARTING_FORCE);
            for (int i = 0; i < SenateBattleTable.STARTING_CARDS; i++)
                drawIntoHand(game, side);
        }
        _todo.add(this::askForBet);
        _todo.add(this::open);
    }

    /** A first game: the first cards of both sides are chosen. */
    private void prepareTutorial(SwccgGame game) {
        Delegation learner = _table.getDelegations().get(0);
        int size = SenateBattleTable.STARTING_CARDS + SenateBattleTable.CARDS_EACH_MOTION;
        for (Delegation side : _table.getDelegations()) {
            List<PhysicalCard> reserve = new ArrayList<>(game.getGameState().getReserveDeck(side.getSeat())), hand = new ArrayList<>();
            List<String> deck = new ArrayList<>();
            for (PhysicalCard card : reserve)
                deck.add(card.getBlueprintId(true));
            for (String id : side == learner ? SenateBattleTutorial.hand(deck, size) : SenateBattleTutorial.theirHand(deck, size))
                for (PhysicalCard card : reserve)
                    if (card.getBlueprintId(true).equals(id) && !hand.contains(card)) {
                        hand.add(card);
                        break;
                    }
            reserve.removeAll(hand);
            // what is activated lies above what is drawn, twice: at the start, and when the first motion begins
            List<PhysicalCard> order = new ArrayList<>(reserve.subList(0, SenateBattleTable.STARTING_FORCE));
            order.addAll(hand.subList(0, SenateBattleTable.STARTING_CARDS));
            int activated = SenateBattleTable.STARTING_FORCE + _table.activation(side);
            order.addAll(reserve.subList(SenateBattleTable.STARTING_FORCE, activated));
            order.addAll(hand.subList(SenateBattleTable.STARTING_CARDS, size));
            order.addAll(reserve.subList(activated, reserve.size()));
            game.getGameState().removeCardsFromZone(order);
            for (int i = order.size() - 1; i >= 0; i--)
                put(game, order.get(i), Zone.RESERVE_DECK);
        }
    }

    /** The motions in their order: no issue twice in a row, as far as there are enough. */
    private List<Motion> drawAgenda(Random random) {
        List<Motion> pool = new ArrayList<>(_table.getPool()), agenda = new ArrayList<>();
        Collections.shuffle(pool, random);
        while (agenda.size() < SenateBattleTable.MOST_MOTIONS) {
            if (pool.isEmpty())
                pool.addAll(_table.getPool());
            Motion before = agenda.isEmpty() ? null : agenda.get(agenda.size() - 1), next = null;
            for (int strict = 1; strict >= 0 && next == null; strict--)
                for (Motion motion : pool)
                    if (next == null && (strict < 1 || before == null || before.issue() != motion.issue()))
                        next = motion;
            pool.remove(next);
            agenda.add(next);
        }
        return agenda;
    }

    /** In a game for credits, the player bets before the session opens. */
    private void askForBet(SwccgGame game) {
        Stakes stakes = _table.getStakes();
        if (stakes == null)
            return;
        Delegation side = _table.getDelegation(stakes.getPlayer());
        int most = stakes.getMaximumBet();
        if (most < 1) {
            game.getGameState().sendMessage(side.getSeat() + " has no credits to bet");
            return;
        }
        game.getUserFeedback().sendAwaitingDecision(side.getSeat(), new IntegerAwaitingDecision("Choose your bet (1 to " + most + " credits)", 1, most, Math.min(10, most)) {
            @Override
            public void decisionMade(int bet) {
                stakes.setBet(bet);
                String credits = bet + " credit" + GameUtils.s(bet);
                game.getGameState().sendMessage(side.getSeat() + " bets " + credits);
                _table.event(game, "bet", side).with("amount", bet).text(side.getName() + " bets " + credits + ".");
            }
        });
    }

    /** The session opens: destiny decides who proposes the first motion. */
    private void open(SwccgGame game) {
        String line = _table.getScript().chair(_table, "opening", random(game));
        _table.event(game, "opening", null).with("line", line).text(line == null ? "The Senate is in session." : "The Chair: \u201c" + line + "\u201d");
        for (Delegation side : _table.getDelegations())
            leaderSays(game, side, "start");
        Delegation proposer = _table.isTutorial() ? _table.getDelegations().get(0) : drawForIt(game, " proposes the first motion.");
        _todo.add(g -> startMotion(g, proposer));
    }

    /** Both sides draw destiny; the higher one has it. */
    private Delegation drawForIt(SwccgGame game, String what) {
        List<ShownCard> shown = new ArrayList<>();
        float[] drawn = new float[2];
        for (int i = 0; i < 2; i++) {
            PhysicalCard card = drawDestiny(game, _table.getDelegations().get(i));
            drawn[i] = destinyNumber(card);
            if (card != null)
                shown.add(shown(card));
        }
        Delegation winner = _table.getDelegations().get(drawn[0] == drawn[1] ? random(game).nextInt(2) : drawn[0] > drawn[1] ? 0 : 1);
        _table.event(game, "initiative", winner).cards(shown).text(number(drawn[0]) + " to " + number(drawn[1]) + ": " + winner.getName() + what);
        return winner;
    }

    // ---- a motion begins

    private void startMotion(SwccgGame game, Delegation proposer) {
        _table.nextMotion(proposer);
        _table.setPhase("motion");
        _banters = 0;
        Motion motion = _table.getMotion();
        note(game, "session", null, "Motion " + _table.getNumber() + (_table.getNumber() <= _table.getTarget() ? " of " + _table.getTarget() : ", because it is tied") + ".").with("number", _table.getNumber());
        if (_table.getNumber() == _table.getTarget())
            chair(game, "last");
        else if (_table.getNumber() > _table.getTarget())
            chair(game, "extra");
        note(game, "motion", proposer, motion.title() + ": " + motion.resolution())
                .card(new ShownCard(0, motion.blueprintId(), motion.title(), null)).with("resolution", motion.resolution());
        int[] force = new int[2];
        for (int i = 0; i < 2; i++)
            force[i] = _table.activation(_table.getDelegations().get(i));
        for (int i = 0; i < 2; i++) {
            Delegation side = _table.getDelegations().get(i);
            game.getGameState().recirculate(side.getSeat());
            int activated = activate(game, side, force[i]);
            note(game, "activate", side, side.getName() + " activates " + activated + " Force" + ".").with("count", activated);
            draw(game, side, SenateBattleTable.CARDS_EACH_MOTION);
        }
        _todo.addFirst(g -> takePositions(g, proposer));
    }

    /** The side that proposes the motion is for it: nothing in the printed rules goes by that, so nobody is asked. */
    private void takePositions(SwccgGame game, Delegation proposer) {
        _done.clear();
        Delegation other = _table.getOther(proposer);
        proposer.setPosition(Position.FOR);
        other.setPosition(Position.AGAINST);
        note(game, "position", proposer, proposer.getName() + " proposes the motion, and will initiate the battle.").with("position", Position.FOR.getId());
        _todo.add(g -> startTurn(g, proposer));
        _todo.add(g -> startTurn(g, other));
        _todo.add(this::rollCall);
    }

    // ---- a turn before the battle

    private void startTurn(SwccgGame game, Delegation side) {
        _table.setPhase("turn");
        _table.setTurn(side);
        _actions = 0;
        note(game, "turn", side, possessive(side.getName()) + " turn.");
        _todo.addFirst(g -> askForTurn(g, side));
    }

    private void askForTurn(SwccgGame game, Delegation side) {
        _table.setPhase("turn");
        Delegation other = _table.getOther(side);
        Choices choices = new Choices();
        if (_actions++ < MOST_ACTIONS) {
            addDeployments(game, side, choices);
            addLobbies(game, side, other, choices);
            addTurnCards(game, side, other, choices);
            addTurnTexts(game, side, other, choices);
            if (force(game, side) >= 1 && hand(game, side).size() < SenateBattleTable.MOST_CARDS && canDraw(game, side))
                choices.add(new SenateBattleOption("draw", "draw", "Draw a card", null, use(1), null, 0, 0, null), g -> {
                    payForce(g, side, 1);
                    draw(g, side, 1);
                });
        }
        // Whatever is done, the same side is asked again until it ends its turn
        for (int i = 0; i < choices.steps.size(); i++) {
            Step step = choices.steps.get(i);
            choices.steps.set(i, g -> {
                _todo.addFirst(h -> askForTurn(h, side));
                step.take(g);
            });
        }
        boolean nothing = choices.isEmpty();
        choices.add(SenateBattleOption.of("end", "end", "End your turn", _table.getProposer() == side ? "Then it is their turn." : "Then the battle begins."), g -> {
        });
        if (nothing && side.isAi())
            return;
        int mine = _table.politics(side), theirs = _table.politics(other);
        ask(game, side, "turn", "Your turn. Politics " + mine + " to " + theirs + (mine > theirs ? ": you have a senate majority" : theirs > mine ? ": they have a senate majority" : ": no majority"), choices, true);
    }

    private void addDeployments(SwccgGame game, Delegation side, Choices choices) {
        Set<Politician> offered = new HashSet<>();
        for (PhysicalCard card : hand(game, side))
            addDeployment(game, side, card, null, offered, choices);
        for (EffectOnTable effect : side.getEffects())
            if (effect.getSenator() != null)
                addDeployment(game, side, effect.getSenator(), effect, offered, choices);
    }

    private void addLobbies(SwccgGame game, Delegation side, Delegation other, Choices choices) {
        int cost = SenateBattleTable.LOBBY_COST;
        if (side.hasLobbied() || force(game, side) < cost || !canDraw(game, side))
            return;
        for (Senator target : other.getFloor()) {
            if (!_table.canBeLobbied(target))
                continue;
            int need = _table.politics(target);
            choices.add(new SenateBattleOption("lobby", "lobby", "Lobby " + target.getName(), lobbyOdds(game, side, need), use(cost),
                    shown(target.getCard()), side.getLeaderOnFloor().getCardId(), target.getCardId(), need), g -> lobby(g, side, target, cost));
        }
    }

    /** What a lobby takes, and how many of the cards that may come would do: a player who counts cards knows that too. */
    private String lobbyOdds(SwccgGame game, Delegation side, int need) {
        List<PhysicalCard> pile = game.getGameState().getReserveDeck(side.getSeat());
        if (pile.isEmpty())
            pile = game.getGameState().getUsedPile(side.getSeat());
        String takes = "Draw a card. If its number is higher than " + need + ", this senator joins you.";
        if (side.knows(pile.get(0)) && !game.getGameState().getReserveDeck(side.getSeat()).isEmpty())
            return takes + " You know your next card: " + (destinyNumber(pile.get(0)) > need ? "it is." : "it is not.");
        List<PhysicalCard> unknown = pile.stream().filter(c -> !side.knows(c)).toList();
        List<PhysicalCard> maybe = unknown.isEmpty() ? pile : unknown;
        return takes + " Chance: " + maybe.stream().filter(c -> destinyNumber(c) > need).count() + " in " + maybe.size() + ".";
    }

    private void lobby(SwccgGame game, Delegation side, Senator target, int cost) {
        Delegation other = _table.getOther(side);
        payForce(game, side, cost);
        side.lobbied();
        int need = _table.politics(target);
        PhysicalCard card = drawDestiny(game, side);
        boolean success = destinyNumber(card) > need;
        note(game, "lobby", side, side.getName() + " lobbies " + target.getName() + ": " + number(destinyNumber(card)) + " against " + need + (success ? ". It works." : ". It does not work."))
                .card(shown(card)).with("actor", side.getLeaderOnFloor().getCardId()).with("target", target.getCardId()).with("destiny", Math.round(destinyNumber(card))).with("need", need).with("success", success)
                .with("line", success ? null : _table.getScript().speaker(_table, "lobbied", target, random(game)));
        if (success)
            _todo.addFirst(g -> crosses(g, other, target, _table.getScript().speaker(_table, "cross", target, random(g))));
    }

    private void crosses(SwccgGame game, Delegation home, Senator senator, String line) {
        Delegation to = _table.getOther(home);
        senator.setCrossed(true);
        note(game, "cross", home, senator.getName() + " crosses the floor to " + to.getName() + ".").with("actor", senator.getCardId()).with("to", to.getSeat()).with("line", line);
    }

    // ---- cards in a turn

    private void addTurnCards(SwccgGame game, Delegation side, Delegation other, Choices choices) {
        for (PhysicalCard card : playable(game, side, When.TURN)) {
            Tactic tactic = tactic(card);
            String id = card.getBlueprintId(true);
            switch (tactic) {
                case VOTE_NOW: {
                    int lead = Math.min(4, _table.politics(side) - _table.politics(other));
                    if (lead > 0 && canDraw(game, side))
                        addCard(choices, side, card, "", "Draw destiny: more than 2, and you draw up to " + lead + " card" + GameUtils.s(lead) + ".", null, g -> voteNow(g, side));
                    break;
                }
                case MIGHT: {
                    int senators = 0;
                    for (Senator senator : _table.getLoyal(side))
                        senators += SenateBattleTable.isSenator(senator.getPolitician()) ? 1 : 0;
                    int amount = Math.min(side.getDamage(), senators);
                    if (amount > 0 && !_retrieved.contains(side.getSeat()))
                        addCard(choices, side, card, "_retrieve", "Once per game: retrieve " + amount + " damage.", null, g -> {
                            _retrieved.add(side.getSeat());
                            retrieve(g, side, amount);
                        });
                    if (!toFetch(game, side).isEmpty())
                        addCard(choices, side, card, "_fetch", "Take a senator into hand from your Reserve Deck; reshuffle.", null, g -> fetchOne(g, side, toFetch(g, side), "Send for a senator"));
                    break;
                }
                case LEADERSHIP:
                    if (_table.hasMajority(side)) {
                        if (canDraw(game, side))
                            addCard(choices, side, card, "_activate", "Activate 1 Force.", null, g -> {
                                activate(g, side, 1);
                                note(g, "activate", side, side.getName() + " activates 1 Force.").with("count", 1);
                            });
                    } else if (_table.hasMajority(other) && !toSend(side).isEmpty())
                        for (Senator target : _table.getForfeitable(other))
                            addCard(choices, side, card, "_send", target.getName() + " goes to their Used Pile, and one of yours to yours.", target, g -> sendBoth(g, side, other, target));
                    break;
                case ACCUSATIONS: {
                    boolean light = id.equals("12_56"), able = false;
                    for (Senator mine : _table.getLoyal(side))
                        able |= light ? SenateBattleTable.politicsOf(mine.getPolitician()) > 0 : SenateBattleTable.isSenator(mine.getPolitician());
                    for (Senator target : _table.getLoyal(other))
                        if (able && !target.isDiscredited() && (light ? SenateBattleTable.isSenator(target.getPolitician()) : SenateBattleTable.politicsOf(target.getPolitician()) > 0))
                            addCard(choices, side, card, "", target.getName() + " has politics 0 and no game text this turn.", target, g -> {
                                int politics = _table.politics(target);
                                target.setDiscredited();
                                note(g, "change", side, target.getName() + " has politics 0 and no game text this turn.").with("target", target.getCardId()).with("value", -politics);
                            });
                    break;
                }
                case PAYROLL:
                    for (Senator target : _table.getLoyal(other)) {
                        Senator mine = match(side, target);
                        if (mine != null && _table.politics(target) > 0)
                            addCard(choices, side, card, "", mine.getName() + " gets the politics of " + target.getName() + ", who has 0.", target, g -> {
                                int politics = _table.politics(target);
                                target.setSilenced();
                                mine.addChange(politics);
                                note(g, "change", side, target.getName() + " is on the payroll: politics +" + politics + " for " + mine.getName() + ".").with("actor", mine.getCardId()).with("target", target.getCardId()).with("value", politics);
                            });
                    }
                    break;
                case SECURITY_CONTROL:
                case HOVERCAM:
                    if (side.count(tactic) == 0)
                        addCard(choices, side, card, "", SenateBattleTable.text(tactic, id), null, null);
                    break;
                case SUBTRACT:
                case ADD:
                case LEAVING:
                    addCard(choices, side, card, "", SenateBattleTable.text(tactic, id), null, null);
                    break;
                case BOARD: {
                    if (!effectsInReserve(game, side, false).isEmpty())
                        addCard(choices, side, card, "", "Take an Effect into hand from your Reserve Deck; reshuffle.", null, g -> fetchOne(g, side, effectsInReserve(g, side, false), "Take an Effect"));
                    break;
                }
                case ALTER:
                    for (EffectOnTable effect : other.getEffects())
                        if (SenateBattleTable.canBeAltered(effect.getTactic()))
                            addCard(choices, side, card, "", title(effect.getCard()) + " is lost if you draw a destiny of less than " + _table.bestAbility(side) + ".", effect.getCard(), g -> alter(g, side, other, effect));
                    break;
                case GO_BACK:
                    for (Senator senator : side.getFloor())
                        if (!senator.isLeader() && SenateBattleTable.politicsOf(senator.getPolitician()) > 0)
                            addCard(choices, side, card, "", "Take " + senator.getName() + " back into hand.", senator, g -> leaves(g, side, senator, Zone.HAND));
                    break;
                default:
                    break;
            }
        }
    }

    private void voteNow(SwccgGame game, Delegation side) {
        PhysicalCard card = drawDestiny(game, side);
        int lead = Math.min(4, _table.politics(side) - _table.politics(_table.getOther(side)));
        boolean success = destinyNumber(card) > 2 && lead > 0;
        note(game, "note", side, "Vote now! " + number(destinyNumber(card)) + (success ? ": the vote is on." : ": nobody listens.")).card(shown(card)).with("success", success);
        if (success)
            draw(game, side, lead);
    }

    private void retrieve(SwccgGame game, Delegation side, int amount) {
        int retrieved = Math.min(amount, side.getDamage());
        side.addDamage(-retrieved);
        note(game, "retrieve", side, side.getName() + " retrieves " + retrieved + " damage.").with("amount", retrieved);
    }

    private String about(Delegation side, Politician politician) {
        return "Politics " + SenateBattleTable.politicsOf(politician) + ", deploy " + politician.getDeploy() + ".";
    }

    private void reshuffle(SwccgGame game, Delegation side) {
        List<PhysicalCard> reserve = new ArrayList<>(game.getGameState().getReserveDeck(side.getSeat()));
        for (Delegation each : _table.getDelegations())
            each.forgets(reserve);
        game.getGameState().shuffleReserveDeck(side.getSeat());
    }

    private void sendBoth(SwccgGame game, Delegation side, Delegation other, Senator target) {
        Choices choices = new Choices();
        for (Senator mine : toSend(side))
            choices.add(new SenateBattleOption("pick", "send", mine.getName(), "Politics " + _table.politics(mine), null, shown(mine.getCard()), 0, mine.getCardId(), _table.politics(mine)), g -> {
                leaves(g, side, mine, Zone.USED_PILE);
                leaves(g, other, target, Zone.USED_PILE);
            });
        if (!choices.isEmpty())
            ask(game, side, "pick", "Which of yours leaves with " + target.getName() + "?", choices);
    }

    private void alter(SwccgGame game, Delegation side, Delegation other, EffectOnTable effect) {
        PhysicalCard card = drawDestiny(game, side);
        int ability = _table.bestAbility(side);
        boolean success = destinyNumber(card) < ability;
        note(game, "sense", side, number(destinyNumber(card)) + " against ability " + ability + ": " + title(effect.getCard()) + (success ? " is lost." : " stays.")).card(shown(card))
                .with("target", effect.getCard().getCardId()).with("success", success);
        if (!success)
            return;
        other.removeEffect(effect);
        List<PhysicalCard> cards = new ArrayList<>(List.of(effect.getCard()));
        if (effect.getSenator() != null)
            cards.add(effect.getSenator());
        for (PhysicalCard lost : cards) {
            game.getGameState().removeCardsFromZone(List.of(lost));
            put(game, lost, Zone.LOST_PILE);
        }
    }

    // ---- game texts in a turn

    private void addTurnTexts(SwccgGame game, Delegation side, Delegation other, Choices choices) {
        int force = force(game, side);
        Senator senator = _table.ready(side, Politician.YARUA);
        if (senator != null && force >= 1)
            for (Senator target : _table.getLoyal(other))
                if (SenateBattleTable.isSenator(target.getPolitician()) && target.getPolitician().getAgendas().contains(Agenda.WEALTH) && _table.politics(target) > 0)
                    addText(choices, side, senator, target.getName() + " is politics -2 this turn.", 1, target, g -> weaken(g, side, target, 2));
        senator = _table.ready(side, Politician.TENDAU_BENDON);
        if (senator != null && !hand(game, side).isEmpty())
            addText(choices, side, senator, "Place your hand in the Used Pile and draw 4 cards.", 0, null, g -> {
                for (PhysicalCard card : hand(g, side)) {
                    g.getGameState().removeCardsFromZone(List.of(card));
                    put(g, card, Zone.USED_PILE);
                }
                draw(g, side, 4);
            });
        senator = _table.ready(side, Politician.LOTT_DOD);
        if (senator != null && force > 0)
            addText(choices, side, senator, "Take any card of your Force Pile into hand.", 0, null, g -> takeFromForcePile(g, side));
        senator = _table.ready(side, Politician.TIKKES);
        if (senator != null && force > 0)
            addText(choices, side, senator, "Draw the bottom card of your Force Pile into hand.", 0, null, g -> {
                List<PhysicalCard> pile = g.getGameState().getForcePile(side.getSeat());
                PhysicalCard card = pile.get(pile.size() - 1);
                g.getGameState().removeCardsFromZone(List.of(card));
                put(g, card, Zone.HAND);
                side.sees(card);
                note(g, "took", side, side.getName() + " draws the bottom card of the Force Pile.").cards(List.of(shown(card))).onlyForSeat();
            });
        senator = _table.ready(side, Politician.YEB_YEB_ADEMTHORN);
        if (senator != null && !game.getGameState().getReserveDeck(other.getSeat()).isEmpty())
            addText(choices, side, senator, "Look at the top card of their Reserve Deck.", 0, null, g -> lookAtTheirs(g, side, other));
        for (Senator guard : _table.getLoyal(side))
            if (guard.getPolitician().isGuard() && !guard.isTextUsed() && !guard.isDiscredited() && force >= 1)
                for (Senator target : _table.getLoyal(side))
                    if (SenateBattleTable.isSenator(target.getPolitician()) && !target.isSilenced())
                        addText(choices, side, guard, target.getName() + " is politics +2 this turn.", 1, target, g -> {
                            target.addChange(2);
                            note(g, "change", side, target.getName() + " is politics +2.").with("target", target.getCardId()).with("value", 2);
                        });
        Senator valorum = other.find(Politician.VALORUM);
        if (valorum != null && _table.has(other, Politician.VALORUM) && !valorum.isSilenced())
            for (int x = 1; x <= Math.min(force, _table.politics(valorum)); x++) {
                int amount = x;
                choices.add(new SenateBattleOption("text", "valorum", "Weaken Chancellor Valorum by " + amount, "He is politics -" + amount + " this turn.", use(amount), shown(valorum.getCard()), 0, valorum.getCardId(), amount), g -> {
                    payForce(g, side, amount);
                    note(g, "text", side, side.getName() + " plays on Valorum's weakness.").with("target", valorum.getCardId());
                    weaken(g, side, valorum, amount);
                });
            }
        addObjectiveTexts(game, side, other, choices);
        for (EffectOnTable effect : side.getEffects())
            addEffectText(game, side, other, effect, choices);
    }

    private void addText(Choices choices, Delegation side, Senator senator, String detail, int cost, Senator target, Step effect) {
        choices.add(new SenateBattleOption("text", senator.getPolitician().name().toLowerCase(Locale.ROOT), senator.getName(), detail, use(cost), shown(senator.getCard()), senator.getCardId(),
                target != null ? target.getCardId() : 0, null), g -> {
            useText(g, side, senator, detail, cost, target);
            effect.take(g);
        });
    }

    private void useText(SwccgGame game, Delegation side, Senator senator, String detail, int cost, Senator target) {
        senator.setTextUsed();
        payForce(game, side, cost);
        note(game, "text", side, senator.getName() + ": " + detail).with("actor", senator.getCardId()).with("target", target != null ? target.getCardId() : null);
    }

    private void weaken(SwccgGame game, Delegation side, Senator target, int amount) {
        target.addChange(-amount);
        note(game, "change", side, target.getName() + " is politics -" + amount + ".").with("target", target.getCardId()).with("value", -amount);
    }

    private void takeFromForcePile(SwccgGame game, Delegation side) {
        Choices choices = new Choices();
        Set<String> offered = new HashSet<>();
        for (PhysicalCard card : new ArrayList<>(game.getGameState().getForcePile(side.getSeat())))
            if (offered.add(card.getBlueprintId(true)))
                choices.add(new SenateBattleOption("pick", "take", title(card), politician(card) != null ? about(side, politician(card)) : tactic(card) != null ? SenateBattleTable.text(tactic(card), card.getBlueprintId(true)) : null, null, shown(card), 0, 0, null), g -> {
                    g.getGameState().removeCardsFromZone(List.of(card));
                    put(g, card, Zone.HAND);
                    side.sees(card);
                    note(g, "took", side, side.getName() + " takes a card from the Force Pile.").cards(List.of(shown(card))).onlyForSeat();
                });
        if (!choices.isEmpty())
            ask(game, side, "pick", "Take a card from your Force Pile", choices);
    }

    private void lookAtTheirs(SwccgGame game, Delegation side, Delegation other) {
        PhysicalCard card = game.getGameState().getTopOfReserveDeck(other.getSeat());
        if (card == null)
            return;
        side.sees(card);
        note(game, "look", side, side.getName() + " looks at the top card of their Reserve Deck.").cards(List.of(shown(card))).onlyForSeat();
        Choices choices = new Choices();
        choices.add(new SenateBattleOption("pick", "lose", "Make it lost", "You lose 1 Force: 1 damage to you.", null, shown(card), 0, 0, Math.round(destinyNumber(card))), g -> {
            lose(g, side, 1);
            g.getGameState().removeCardsFromZone(List.of(card));
            put(g, card, Zone.LOST_PILE);
            note(g, "note", side, title(card) + " is lost.").card(shown(card));
        });
        choices.add(new SenateBattleOption("pass", "leave", "Leave it", null, null, shown(card), 0, 0, Math.round(destinyNumber(card))), g -> {
        });
        ask(game, side, "pick", "Their next card is " + title(card) + ", destiny " + number(destinyNumber(card)), choices);
    }

    // ---- the battle

    private void rollCall(SwccgGame game) {
        _table.setPhase("rollcall");
        _table.setTurn(null);
        note(game, "rollcall", null, "The roll is called.").with("line", _table.getScript().chair(_table, "rollCall", random(game)));
        Delegation first = _table.getDelegations().get(0), second = _table.getDelegations().get(1);
        int mine = _table.politics(first), theirs = _table.politics(second);
        note(game, "note", mine == theirs ? null : mine > theirs ? first : second, mine == theirs ? "No majority: " + mine + " to " + theirs + "."
                : (mine > theirs ? first : second).getName() + " has a senate majority, " + Math.max(mine, theirs) + " to " + Math.min(mine, theirs) + ".").with("majority", true);
        _table.setPhase("battle");
        battleBegins(game);
        banter(game);
        _todo.addFirst(g -> askForBattle(g, _table.getProposer(), 0));
    }

    /** One card or pass, in turn, until both have passed in a row. */
    private void askForBattle(SwccgGame game, Delegation side, int passes) {
        if (passes >= 2) {
            drawDestinies(game);
            return;
        }
        Delegation other = _table.getOther(side);
        Choices choices = new Choices();
        addBattleCards(game, side, other, choices);
        for (int i = 0; i < choices.steps.size(); i++) {
            Step step = choices.steps.get(i);
            choices.steps.set(i, g -> {
                _todo.addFirst(h -> {
                    banter(h);
                    askForBattle(h, other, 0);
                });
                step.take(g);
            });
        }
        choices.add(SenateBattleOption.of("pass", "pass", "Pass", passes == 1 ? "Then battle destiny is drawn." : null), g -> _todo.addFirst(h -> askForBattle(h, other, passes + 1)));
        int mine = _table.politics(side), theirs = _table.politics(other);
        ask(game, side, "battle", "The battle. Politics " + mine + " to " + theirs + ", battle destinies " + _table.battleDestinies(side) + " to " + _table.battleDestinies(other), choices);
    }

    private void addBattleCards(SwccgGame game, Delegation side, Delegation other, Choices choices) {
        for (PhysicalCard card : playable(game, side, When.BATTLE)) {
            Tactic tactic = tactic(card);
            if (tactic == Tactic.GO_BACK && !_table.isLimited(side)) {
                for (Senator senator : _table.getLoyal(side))
                    if (SenateBattleTable.politicsOf(senator.getPolitician()) > 0 && !SenateBattleTable.isLeaderOfWar(senator.getPolitician()))
                        addCard(choices, side, card, "_destiny", senator.getName() + " is politics 0, and you draw one more battle destiny.", senator, g -> {
                            senator.setSilenced();
                            addDestinyDraw(g, side);
                        });
            } else if (tactic == Tactic.STAY_HERE)
                for (Senator senator : _table.getLoyal(side)) {
                    Set<Agenda> agendas = senator.getPolitician().getAgendas();
                    if ((agendas.contains(Agenda.PEACE) || agendas.contains(Agenda.ORDER)) && !senator.isSilenced())
                        addCard(choices, side, card, "", "Draw destiny X: " + senator.getName() + " is politics +X and immune to attrition < X.", senator, g -> {
                            PhysicalCard destiny = drawDestiny(g, side);
                            int x = Math.round(destinyNumber(destiny));
                            senator.addChange(x);
                            senator.setImmunity(x);
                            note(g, "change", side, senator.getName() + " is politics +" + x + " and immune to attrition < " + x + ".").card(shown(destiny)).with("target", senator.getCardId()).with("value", x);
                        });
                }
        }
        Senator rune = _table.ready(side, Politician.RUNE_HAAKO);
        if (rune != null && _table.battleDestinies(other) > 0)
            addText(choices, side, rune, "Choose a number: if their next battle destiny is that number, it is 0.", 0, null, g -> askForNumber(g, side, other));
    }

    private void addDestinyDraw(SwccgGame game, Delegation side) {
        side.addDestinyDraw();
        note(game, "change", side, side.getName() + " draws one more battle destiny.").with("value", 1);
    }

    private void askForNumber(SwccgGame game, Delegation side, Delegation other) {
        Choices choices = new Choices();
        for (int i = 0; i <= 7; i++) {
            int number = i;
            choices.add(new SenateBattleOption("pick", "number", String.valueOf(number), null, null, null, 0, 0, number), g -> {
                other.setBannedDestiny(number);
                note(g, "mode", side, "Rune Haako says " + number + ".").with("value", number);
            });
        }
        ask(game, side, "number", "Which number will they draw?", choices);
    }

    /** Offers a Political Effect on the table to a side that has one it has not used and a politician in hand to place on it. */
    private void addPoliticalEffect(SwccgGame game, Delegation side, Tactic tactic, String detail, int target, Choices choices, Step effect) {
        EffectOnTable onTable = side.getUnused(tactic);
        if (onTable == null)
            return;
        Set<Politician> offered = new HashSet<>();
        for (PhysicalCard card : hand(game, side)) {
            Politician politician = politician(card);
            if (politician == null || !canBePlaced(politician) || !offered.add(politician))
                continue;
            choices.add(new SenateBattleOption("card", tactic.getAction() + "_use", title(onTable.getCard()) + " with " + politician.getName(), detail, null, shown(onTable.getCard()), card.getCardId(), target, null), g -> {
                g.getGameState().removeCardsFromZone(List.of(card));
                g.getGameState().addCardToZone(card, Zone.SIDE_OF_TABLE, side.getSeat());
                onTable.setSenator(card);
                note(g, "card", side, politician.getName() + " speaks up: " + title(onTable.getCard()) + ". " + detail).card(shown(onTable.getCard())).with("actor", card.getCardId()).with("target", target == 0 ? null : target);
                effect.take(g);
            });
        }
    }

    // ---- battle destiny

    private void drawDestinies(SwccgGame game) {
        _table.setPhase("destiny");
        Delegation first = _table.getProposer(), second = _table.getOther(first);
        int mine = _table.battleDestinies(first), theirs = _table.battleDestinies(second);
        for (Delegation side : List.of(first, second))
            if (_table.battleDestinies(side) == 0)
                note(game, "note", side, side.getName() + " has a total ability of " + _table.ability(side) + " and draws no battle destiny.");
        List<Step> draws = new ArrayList<>();
        for (int i = 0; i < Math.max(mine, theirs); i++) {
            if (i < mine)
                draws.add(g -> drawBattleDestiny(g, first));
            if (i < theirs)
                draws.add(g -> drawBattleDestiny(g, second));
        }
        draws.add(this::totals);
        for (int i = draws.size() - 1; i >= 0; i--)
            _todo.addFirst(draws.get(i));
    }

    private void drawBattleDestiny(SwccgGame game, Delegation side) {
        if (!banter(game))
            battleCry(game, side);
        newDestiny(game, side);
    }

    private void newDestiny(SwccgGame game, Delegation side) {
        PhysicalCard card = drawDestiny(game, side);
        BattleDestiny drawn;
        Integer banned = side.getBannedDestiny();
        side.setBannedDestiny(null);
        if (card == null)
            drawn = new BattleDestiny(side, null, "No card", 0);
        else {
            drawn = new BattleDestiny(side, card, "Destiny", Math.round(destinyNumber(card)));
            if (banned != null && banned == Math.round(destinyNumber(card)))
                drawn.cancel("Rune Haako");
        }
        drawn(drawn);
        _table.setDrawn(drawn);
        note(game, "destiny", side, side.getName() + " draws battle destiny: " + drawn.getValue() + (drawn.isCanceled() ? ". Rune Haako has said so." : ".")).card(shown(card)).with("value", drawn.getValue()).with("parts", List.copyOf(drawn.getParts()));
        _todo.addFirst(g -> askAboutDestiny(g, side, 0));
    }

    /** What both sides can do about the battle destiny just drawn: first the one who has drawn it, until both have passed in a row. */
    private void askAboutDestiny(SwccgGame game, Delegation side, int passes) {
        BattleDestiny drawn = _table.getDrawn();
        if (passes >= 2) {
            settleDestiny(game, drawn);
            return;
        }
        Choices choices = new Choices();
        if (drawn.getCard() != null) {
            if (drawn.getSide() == side)
                addOwnDestiny(game, side, drawn, choices);
            else
                addTheirDestiny(game, side, drawn, choices);
        }
        choices.add(SenateBattleOption.of("pass", "pass", "Leave it at " + drawn.getValue(), null), g -> _todo.addFirst(h -> askAboutDestiny(h, _table.getOther(side), passes + 1)));
        ask(game, side, "drawn", (drawn.getSide() == side ? "You have drawn " : "They have drawn ") + drawn.getValue(), choices);
    }

    private Step thenAskAgain(Step step) {
        return g -> {
            _todo.addFirst(h -> askAboutDestiny(h, _table.getDrawn().getSide(), 0));
            step.take(g);
        };
    }

    private void addOwnDestiny(SwccgGame game, Delegation side, BattleDestiny drawn, Choices choices) {
        Choices more = new Choices();
        addPoliticalEffect(game, side, Tactic.ADD, "Add 3 to your battle destiny.", 0, more, g -> changeDestiny(g, side, drawn, title(side, Tactic.ADD), 3));
        Senator taa = _table.ready(side, Politician.ORN_FREE_TAA);
        if (taa != null)
            addText(more, side, taa, "Take the card into hand. It still counts.", 0, null, g -> {
                g.getGameState().removeCardsFromZone(List.of(drawn.getCard()));
                put(g, drawn.getCard(), Zone.HAND);
                note(g, "took", side, "Orn Free Taa pockets " + title(drawn.getCard()) + ".").cards(List.of(shown(drawn.getCard())));
            });
        for (int i = 0; i < more.options.size(); i++)
            choices.add(more.options.get(i), thenAskAgain(more.steps.get(i)));
    }

    private void addTheirDestiny(SwccgGame game, Delegation side, BattleDestiny drawn, Choices choices) {
        if (drawn.getValue() == 0)
            return;
        Choices more = new Choices();
        addPoliticalEffect(game, side, Tactic.SUBTRACT, "Subtract 3 from their battle destiny.", 0, more, g -> changeDestiny(g, side, drawn, title(side, Tactic.SUBTRACT), -3));
        Senator senator = _table.ready(side, Politician.PALPATINE);
        if (senator != null && force(game, side) >= 1)
            addText(more, side, senator, "Add their " + drawn.getValue() + " to your total.", 1, null, g -> {
                side.addBonus(drawn.getValue());
                note(g, "change", side, side.getName() + " adds " + drawn.getValue() + " to the total.").with("value", drawn.getValue());
            });
        senator = _table.ready(side, Politician.LIANA_MERIAN);
        if (senator != null && _table.getProposer() != side)
            addText(more, side, senator, "They must use or lose 2 Force, or their battle destiny is 0.", 0, null,
                    g -> askToUseOrLose(g, drawn.getSide(), 2, "Liana Merian", drawn, h -> cancelDestiny(h, side, drawn, "Liana Merian")));
        for (int i = 0; i < more.options.size(); i++)
            choices.add(more.options.get(i), thenAskAgain(more.steps.get(i)));
    }

    private static String title(Delegation side, Tactic tactic) {
        for (EffectOnTable effect : side.getEffects())
            if (effect.getTactic() == tactic)
                return title(effect.getCard());
        return "Political Effect";
    }

    private void changeDestiny(SwccgGame game, Delegation side, BattleDestiny drawn, String label, int change) {
        drawn.change(label, change);
        note(game, "change", side, "The battle destiny is " + drawn.getValue() + " now.").with("label", label).with("value", drawn.getValue()).with("destiny", true);
    }

    private void cancelDestiny(SwccgGame game, Delegation side, BattleDestiny drawn, String label) {
        drawn.cancel(label);
        note(game, "cancelled", side, "The battle destiny is canceled.").card(shown(drawn.getCard())).with("label", label);
    }

    private void settleDestiny(SwccgGame game, BattleDestiny drawn) {
        drawn.getSide().addDestiny(drawn.getValue());
        _table.setDrawn(null);
    }

    // ---- totals and damage

    private void totals(SwccgGame game) {
        banter(game);
        Delegation first = _table.getProposer(), second = _table.getOther(first);
        int mine = _table.total(first), theirs = _table.total(second);
        Delegation winner = mine == theirs ? null : mine > theirs ? first : second, loser = winner == null ? null : _table.getOther(winner);
        int damage = Math.abs(mine - theirs);
        // both are counted before anybody is forfeited
        int attritionFirst = _table.attritionAgainst(first), attritionSecond = _table.attritionAgainst(second);
        first.setAttrition(attritionFirst);
        second.setAttrition(attritionSecond);
        for (Delegation side : _table.getDelegations())
            _attrition.put(side.getSeat(), side.getAttrition());
        if (loser != null)
            loser.setBattleDamage(damage);
        _table.setPhase("damage");
        int leading = _table.getDelegations().get(0) == first ? mine : theirs, trailing = _table.getDelegations().get(0) == first ? theirs : mine;
        SenateBattleEvent event = note(game, "totals", winner, leading + " to " + trailing + ": " + (winner == null ? "nobody wins the battle." : winner.getName() + " wins the battle, for " + damage + " battle damage."));
        event.with(_table.getDelegations().get(0).getSeat(), leading).with(_table.getDelegations().get(1).getSeat(), trailing).with("winner", winner != null ? winner.getSeat() : null).with("damage", damage);
        if (winner == null)
            _table.event(game, "tie", null).with("line", _table.getScript().chair(_table, "tie", random(game))).text("A tie.");
        if (attritionFirst + attritionSecond >= 8)
            chair(game, "attrition");
        Delegation begins = loser != null ? loser : first, follows = _table.getOther(begins);
        _todo.addFirst(g -> decide(g, winner));
        _todo.addFirst(g -> satisfy(g, follows));
        _todo.addFirst(g -> satisfy(g, begins));
    }

    /** A side forfeits until attrition is satisfied and it takes the damage that is left. */
    private void satisfy(SwccgGame game, Delegation side) {
        List<Senator> senators = _table.getForfeitable(side);
        if (senators.stream().noneMatch(s -> paysAttrition(side, s)) && side.getAttrition() > 0) {
            note(game, "note", side, side.getName() + " has nobody left to forfeit for it: attrition of " + side.getAttrition() + " is ignored.");
            side.setAttrition(0);
        }
        int attrition = side.getAttrition(), damage = side.getBattleDamage();
        if (attrition == 0 && damage == 0)
            return;
        Choices choices = new Choices();
        if (damage == 0)
            senators.removeIf(s -> !paysAttrition(side, s));
        for (Senator senator : senators) {
            int forfeit = _table.forfeit(senator);
            choices.add(new SenateBattleOption("forfeit", "forfeit", "Forfeit " + senator.getName(), "Satisfies up to " + forfeit + (attrition > 0 && damage > 0 ? " attrition and battle damage." : attrition > 0 ? " attrition." : " battle damage.") + (hasCopy(game, side, senator) ? " You have another copy in hand." : ""),
                    null, shown(senator.getCard()), 0, senator.getCardId(), forfeit), g -> forfeit(g, side, senator));
        }
        if (senators.isEmpty())
            addLeaving(game, side, damage, choices);
        if (attrition == 0)
            choices.add(new SenateBattleOption("take", "take", "Take " + damage + " damage", "It is added to your score.", null, null, 0, 0, damage), g -> {
                side.setBattleDamage(0);
                side.addDamage(damage);
                note(g, "taken", side, side.getName() + " takes " + damage + " damage.").with("amount", damage);
            });
        ask(game, side, "forfeit", attrition > 0 ? "Attrition " + attrition + (damage > 0 ? " and battle damage " + damage : "") + ": forfeit a senator" : "Battle damage " + damage + ": forfeit a senator, or take it", choices);
    }

    private boolean hasCopy(SwccgGame game, Delegation side, Senator senator) {
        for (PhysicalCard card : hand(game, side))
            if (politician(card) == senator.getPolitician())
                return true;
        return false;
    }

    private void forfeit(SwccgGame game, Delegation side, Senator senator) {
        int forfeit = _table.forfeit(senator), cardId = senator.getCardId(); // a card gets another id in another pile
        ShownCard shown = shown(senator.getCard());
        String line = _table.getScript().speaker(_table, "forfeit", senator, random(game));
        if (paysAttrition(side, senator))
            side.setAttrition(side.getAttrition() - forfeit);
        side.setBattleDamage(side.getBattleDamage() - forfeit);
        side.leave(senator);
        game.getGameState().removeCardsFromZone(List.of(senator.getCard()));
        put(game, senator.getCard(), Zone.LOST_PILE);
        note(game, "forfeit", side, senator.getName() + " is forfeited for " + forfeit + ".").card(shown).with("actor", cardId).with("value", forfeit).with("line", line);
        _todo.addFirst(g -> satisfy(g, side));
    }

    private void decide(SwccgGame game, Delegation winner) {
        Motion motion = _table.getMotion();
        if (winner != null)
            winner.wonBattle();
        boolean carried = winner != null && winner.getPosition() == Position.FOR;
        Senator speaker = winner == null ? null : speaker(winner, game);
        String line = speaker == null ? null : _table.getScript().closing(_table, motion, winner.getPosition(), speaker.getPolitician(), random(game));
        Delegation first = _table.getDelegations().get(0), second = _table.getDelegations().get(1);
        note(game, "result", winner, "The motion is " + (carried ? "carried" : "defeated") + ". Damage: " + first.getName() + " " + first.getDamage() + ", " + second.getName() + " " + second.getDamage() + ".")
                .with("carried", carried).with("winner", winner != null ? winner.getSeat() : null).with("headline", _table.getScript().headline(motion, carried)).with("line", line).with("actor", speaker != null ? speaker.getCardId() : null)
                .card(new ShownCard(0, motion.blueprintId(), motion.title(), null));
        for (Delegation side : _table.getDelegations())
            for (Senator senator : side.getFloor())
                if (senator.hasCrossed()) {
                    senator.setCrossed(false);
                    note(game, "home", side, senator.getName() + " is back with " + side.getName() + ".").with("actor", senator.getCardId());
                }
        Delegation ahead = first.getDamage() == second.getDamage() ? null : first.getDamage() < second.getDamage() ? first : second;
        // With the same damage at the end, the side that won more motions wins
        boolean byMotions = ahead == null && _table.getNumber() >= _table.getTarget() && first.getBattlesWon() != second.getBattlesWon();
        if (byMotions)
            ahead = first.getBattlesWon() > second.getBattlesWon() ? first : second;
        if (_table.getNumber() < _table.getTarget() || (ahead == null && _table.getNumber() < SenateBattleTable.MOST_MOTIONS)) {
            if (ahead != null) {
                leaderSays(game, ahead, "ahead");
                leaderSays(game, _table.getOther(ahead), "behind");
            }
            Delegation next = _table.getOther(_table.getProposer());
            _todo.add(g -> startMotion(g, next));
            return;
        }
        String reason;
        if (ahead == null) {
            ahead = drawForIt(game, " has the last word.");
            reason = ahead.getName() + " wins by the last destiny, with " + ahead.getDamage() + " damage each";
        } else if (byMotions)
            reason = ahead.getName() + " wins, with " + ahead.getDamage() + " damage each and more motions won";
        else
            reason = ahead.getName() + " wins, with " + ahead.getDamage() + " damage to " + _table.getOther(ahead).getDamage();
        leaderSays(game, ahead, "win");
        leaderSays(game, _table.getOther(ahead), "lose");
        _table.finished(ahead.getSeat(), reason);
        _table.event(game, "finish", ahead).with("winner", ahead.getSeat()).text(reason + ".");
        game.endSenateBattleTable(ahead.getSeat(), reason);
    }

    private void leaves(SwccgGame game, Delegation side, Senator senator, Zone zone) {
        int cardId = senator.getCardId();
        side.leave(senator);
        game.getGameState().removeCardsFromZone(List.of(senator.getCard()));
        put(game, senator.getCard(), zone);
        String where = zone == Zone.HAND ? "hand" : zone == Zone.LOST_PILE ? "lost" : "used";
        note(game, "leave", side, senator.getName() + (zone == Zone.HAND ? " goes back to hand." : " leaves the Senate.")).with("actor", cardId).with("where", where);
    }

    // ---- playing cards, and canceling them

    /** The cards in hand that can be played now, one of each. */
    private List<PhysicalCard> playable(SwccgGame game, Delegation side, When when) {
        List<PhysicalCard> cards = new ArrayList<>();
        Set<String> found = new HashSet<>();
        for (PhysicalCard card : hand(game, side)) {
            Tactic tactic = tactic(card);
            if (tactic != null && tactic.isFor(when) && tactic.getForce() <= force(game, side) && side.barredAsUnique(card) == null && found.add(card.getBlueprintId(true)))
                cards.add(card);
        }
        return cards;
    }

    private SenateBattleOption cardOption(PhysicalCard card, String use, String detail, int cost, int target) {
        return new SenateBattleOption("card", tactic(card).getAction() + use, title(card), detail, use(cost), shown(card), 0, target, null);
    }

    private void addCard(Choices choices, Delegation side, PhysicalCard card, String use, String detail, Object target, Step effect) {
        int about = target instanceof Senator ? ((Senator) target).getCardId() : target instanceof PhysicalCard ? ((PhysicalCard) target).getCardId() : 0;
        SenateBattleOption option = cardOption(card, use, detail, tactic(card).getForce(), about);
        choices.add(option, g -> play(g, side, card, tactic(card), option, effect));
    }

    private void play(SwccgGame game, Delegation side, PhysicalCard card, Tactic tactic, SenateBattleOption option, Step effect) {
        if (tactic.stays()) {
            payForce(game, side, tactic.getForce());
            game.getGameState().removeCardsFromZone(List.of(card));
            game.getGameState().addCardToZone(card, Zone.SIDE_OF_TABLE, side.getSeat());
            side.addEffect(new EffectOnTable(card, tactic));
            game.getGameState().sendMessage(side.getSeat() + " deploys " + GameUtils.getCardLink(card));
            _table.event(game, "effect", side).card(shown(card)).text(title(card) + ": " + SenateBattleTable.text(tactic, card.getBlueprintId(true)));
            return;
        }
        ShownCard played = shown(card);
        putAway(game, side, card, tactic, tactic.getForce(), option.target());
        played(game, card, tactic, option.action());
        if (tactic.isInterrupt() && !isImmuneToSense(option.action()))
            _todo.addFirst(g -> askForSense(g, _table.getOther(side), played, option, effect));
        else
            _todo.addFirst(effect);
    }

    private void putAway(SwccgGame game, Delegation side, PhysicalCard card, Tactic tactic, int cost, int target) {
        ShownCard played = shown(card);
        payForce(game, side, cost);
        game.getGameState().removeCardsFromZone(List.of(card));
        put(game, card, Zone.USED_PILE);
        side.sees(card);
        if (tactic.isInterrupt())
            side.plays(card);
        game.getGameState().sendMessage(side.getSeat() + " plays " + GameUtils.getCardLink(card));
        _table.event(game, "card", side).card(played).with("amount", cost).with("target", target == 0 ? null : target).text(side.getName() + " plays " + played.title() + (played.title().endsWith("!") ? "" : "."));
    }

    private void askForSense(SwccgGame game, Delegation side, ShownCard played, SenateBattleOption option, Step effect) {
        Choices choices = new Choices();
        for (PhysicalCard card : playable(game, side, When.RESPONSE))
            if (canDraw(game, side))
                choices.add(new SenateBattleOption("card", Tactic.SENSE.getAction(), title(card), "Cancels it if you draw a destiny of less than " + _table.bestAbility(side) + ".", use(Tactic.SENSE.getForce()), shown(card), 0, 0, null), g -> {
                    putAway(g, side, card, Tactic.SENSE, Tactic.SENSE.getForce(), 0);
                    played(g, card, Tactic.SENSE, Tactic.SENSE.getAction());
                    PhysicalCard destiny = drawDestiny(g, side);
                    int ability = _table.bestAbility(side);
                    boolean canceled = destinyNumber(destiny) < ability;
                    note(g, "sense", side, number(destinyNumber(destiny)) + " against ability " + ability + ": " + played.title() + (canceled ? " is canceled." : " goes on.")).card(shown(destiny)).with("success", canceled)
                            .with("value", Math.round(destinyNumber(destiny)));
                    if (!canceled)
                        _todo.addFirst(effect);
                });
        choices.add(new SenateBattleOption("pass", "pass", "Let it happen", option.detail(), null, played, 0, option.target(), null), g -> _todo.addFirst(effect));
        ask(game, side, "response", "They play " + played.title() + ": " + option.detail(), choices);
    }

    // ---- what the printed cards say about it

    private void played(SwccgGame game, PhysicalCard card, Tactic tactic, String action) {
        if (tactic != Tactic.ACCUSATIONS && tactic != Tactic.ALTER && tactic != Tactic.SENSE && !"go_back_destiny".equals(action))
            return;
        game.getGameState().removeCardsFromZone(List.of(card));
        put(game, card, Zone.LOST_PILE);
    }

    private boolean isImmuneToSense(String action) {
        return "might_retrieve".equals(action) || "leadership_send".equals(action) || "stay_here".equals(action);
    }

    /** A battle destiny has just been drawn. */
    private void drawn(BattleDestiny drawn) {
        PhysicalCard card = drawn.getCard();
        Politician politician = card == null ? null : politician(card);
        Delegation side = drawn.getSide();
        if (politician == null || drawn.isCanceled() || !_table.isFlipped(side))
            return;
        boolean light = side.getSide() == Side.LIGHT, senator = SenateBattleTable.isSenator(politician);
        boolean more = politician.getAgendas().contains(light ? Agenda.ORDER : Agenda.AMBITION) && (light || senator);
        if (more || senator)
            drawn.change(_table.getObjectiveTitle(side), more ? 3 : 2);
    }

    /** Whether a politician can be placed on a Political Effect. */
    private boolean canBePlaced(Politician politician) {
        return SenateBattleTable.isSenator(politician) || politician == Politician.AMIDALA;
    }

    /** Whether forfeiting a senator satisfies attrition. */
    private boolean paysAttrition(Delegation side, Senator senator) {
        return _table.immunity(senator) <= _attrition.getOrDefault(side.getSeat(), 0);
    }

    /** What can be done about battle damage when nobody is left to forfeit. */
    private void addLeaving(SwccgGame game, Delegation side, int damage, Choices choices) {
        EffectOnTable leaving = null;
        for (EffectOnTable effect : side.getEffects())
            if (effect.getTactic() == Tactic.LEAVING)
                leaving = effect;
        if (leaving == null || damage == 0 || _table.getProposer() == side)
            return;
        EffectOnTable effect = leaving;
        choices.add(new SenateBattleOption("card", "leaving", title(effect.getCard()), "Place it out of play: the " + damage + " battle damage that is left is canceled.", null, shown(effect.getCard()), 0, 0, null), g -> {
            side.removeEffect(effect);
            g.getGameState().removeCardsFromZone(List.of(effect.getCard()));
            g.getGameState().addCardToZone(effect.getCard(), Zone.OUT_OF_PLAY, side.getSeat());
            int canceled = side.getBattleDamage();
            side.setBattleDamage(0);
            note(g, "note", side, side.getName() + " leaves: " + canceled + " battle damage is canceled.").with("value", canceled);
        });
    }

    /** The side that proposes the motion initiates the battle. */
    private void battleBegins(SwccgGame game) {
        Delegation side = _table.getProposer();
        Senator rune = side.find(Politician.RUNE_HAAKO);
        if (rune != null && _table.has(side, Politician.RUNE_HAAKO) && side.getDamage() > 0) {
            note(game, "text", side, "Rune Haako: retrieve 1 Force.").with("actor", rune.getCardId());
            retrieve(game, side, 1);
        }
    }

    // ---- what is said

    /** The next exchange about the motion: one for it speaks, one against it answers. */
    private boolean banter(SwccgGame game) {
        Motion motion = _table.getMotion();
        if (_banters >= _table.getScript().banters(motion))
            return false;
        int pair = _banters++;
        for (Position position : Position.values()) {
            Delegation side = _table.getDelegations().get(_table.getDelegations().get(0).getPosition() == position ? 0 : 1);
            Senator speaker = speaker(side, game);
            String line = speaker == null ? null : _table.getScript().banter(motion, pair, position, speaker.getPolitician());
            if (line != null)
                note(game, "banter", side, speaker.getName() + ": \u201c" + line + "\u201d").with("actor", speaker.getCardId()).with("line", line).with("reply", position == Position.AGAINST);
        }
        return true;
    }

    private void battleCry(SwccgGame game, Delegation side) {
        Senator speaker = speaker(side, game);
        if (speaker != null)
            say(game, side, speaker, _table.getScript().speaker(_table, "battle", speaker, random(game)));
    }

    /** Somebody who stands with this side now, if possible not the one who spoke last for it. */
    private Senator speaker(Delegation side, SwccgGame game) {
        List<Senator> supporters = _table.getSupporters(side);
        if (supporters.size() > 1)
            supporters.remove(_lastSpeaker);
        if (supporters.isEmpty())
            return null;
        _lastSpeaker = supporters.get(random(game).nextInt(supporters.size()));
        return _lastSpeaker;
    }

    private void leaderSays(SwccgGame game, Delegation side, String event) {
        say(game, side, side.getLeaderOnFloor(), _table.getScript().leader(_table, event, side, random(game)));
    }

    private void say(SwccgGame game, Delegation side, Senator speaker, String line) {
        if (line != null)
            note(game, "say", side, speaker.getName() + ": \u201c" + line + "\u201d").with("actor", speaker.getCardId()).with("line", line);
    }

    private void chair(SwccgGame game, String event) {
        String line = _table.getScript().chair(_table, event, random(game));
        if (line != null)
            note(game, "chair", null, "The Chair: \u201c" + line + "\u201d").with("line", line);
    }

    // ---- questions, cards and numbers

    private void ask(SwccgGame game, Delegation side, String about, String text, Choices choices) {
        ask(game, side, about, text, choices, false);
    }

    /** Asks, unless there is only one answer; then that is it. */
    private void ask(SwccgGame game, Delegation side, String about, String text, Choices choices, boolean always) {
        IntConsumer chosen = index -> _todo.addFirst(choices.steps.get(index));
        if (choices.options.size() == 1 && !always) {
            chosen.accept(0);
            return;
        }
        String[] labels = new String[choices.options.size()];
        for (int i = 0; i < labels.length; i++) {
            SenateBattleOption option = choices.options.get(i);
            labels[i] = option.label() + (option.cost() != null ? " (" + option.cost() + ")" : "");
        }
        _table.setOptions(side.getSeat(), about, choices.options);
        game.getUserFeedback().sendAwaitingDecision(side.getSeat(), new MultipleChoiceAwaitingDecision(text, labels) {
            @Override
            protected void validDecisionMade(int index, String result) {
                _table.setOptions(side.getSeat(), null, null);
                chosen.accept(index);
            }
        });
    }

    /** Notes something in the events and in the game log; the caller adds the details. */
    private SenateBattleEvent note(SwccgGame game, String type, Delegation side, String text) {
        game.getGameState().sendMessage(text);
        return _table.event(game, type, side).text(text);
    }

    private static Random random(SwccgGame game) {
        return game.getGameState().getRandom();
    }

    private int activate(SwccgGame game, Delegation side, int amount) {
        int activated = 0;
        while (activated < amount && game.getGameState().getReserveDeckSize(side.getSeat()) > SenateBattleTable.RESERVE_KEPT) {
            PhysicalCard card = takeTopOfReserve(game, side);
            if (card == null)
                break;
            put(game, card, Zone.FORCE_PILE);
            activated++;
        }
        return activated;
    }

    private void draw(SwccgGame game, Delegation side, int cards) {
        List<ShownCard> shown = new ArrayList<>();
        for (int i = 0; i < cards && hand(game, side).size() < SenateBattleTable.MOST_CARDS; i++) {
            PhysicalCard card = drawIntoHand(game, side);
            if (card != null)
                shown.add(shown(card));
        }
        if (!shown.isEmpty())
            note(game, "draw", side, side.getName() + " draws " + (shown.size() == 1 ? "a card." : shown.size() + " cards.")).cards(shown).onlyForSeat();
    }

    private PhysicalCard drawIntoHand(SwccgGame game, Delegation side) {
        PhysicalCard card = takeTopOfReserve(game, side);
        if (card != null) {
            put(game, card, Zone.HAND);
            side.sees(card);
        }
        return card;
    }

    private PhysicalCard drawDestiny(SwccgGame game, Delegation side) {
        PhysicalCard card = takeTopOfReserve(game, side);
        if (card != null) {
            for (Delegation each : _table.getDelegations())
                each.sees(card);
            put(game, card, Zone.USED_PILE);
            game.getGameState().sendMessage(side.getSeat() + " draws destiny " + GameUtils.getCardLink(card) + ": " + number(destinyNumber(card)));
        }
        return card;
    }

    private static void payForce(SwccgGame game, Delegation side, int amount) {
        for (int i = 0; i < amount && force(game, side) > 0; i++) {
            PhysicalCard card = game.getGameState().getTopOfForcePile(side.getSeat());
            game.getGameState().removeCardsFromZone(List.of(card));
            put(game, card, Zone.USED_PILE);
        }
    }

    private static boolean canDraw(SwccgGame game, Delegation side) {
        return !game.getGameState().getReserveDeck(side.getSeat()).isEmpty() || !game.getGameState().getUsedPile(side.getSeat()).isEmpty();
    }

    /** The top card of the Reserve Deck, taken off it; the Used Pile goes under it when it is empty. */
    private static PhysicalCard takeTopOfReserve(SwccgGame game, Delegation side) {
        GameState gameState = game.getGameState();
        String seat = side.getSeat();
        if (gameState.getTopOfReserveDeck(seat) == null && !gameState.getUsedPile(seat).isEmpty())
            gameState.recirculate(seat);
        PhysicalCard card = gameState.getTopOfReserveDeck(seat);
        if (card != null)
            gameState.removeCardsFromZone(List.of(card));
        return card;
    }

    /** Puts a card that is in no zone on top of one of its owner's piles, or in hand. */
    private static void put(SwccgGame game, PhysicalCard card, Zone zone) {
        if (zone == Zone.HAND)
            game.getGameState().addCardToZone(card, zone, card.getOwner());
        else
            game.getGameState().addCardToTopOfZone(card, zone, card.getOwner());
    }

    private static List<PhysicalCard> hand(SwccgGame game, Delegation side) {
        return new ArrayList<>(game.getGameState().getHand(side.getSeat()));
    }

    private static int force(SwccgGame game, Delegation side) {
        return game.getGameState().getForcePile(side.getSeat()).size();
    }

    private static Politician politician(PhysicalCard card) {
        return Politician.forBlueprint(card.getBlueprintId(true));
    }

    private static Tactic tactic(PhysicalCard card) {
        return Tactic.forBlueprint(card.getBlueprintId(true));
    }

    private static String title(PhysicalCard card) {
        return card.getBlueprint().getTitle();
    }

    public static float destinyNumber(PhysicalCard card) {
        Float destiny = card == null ? null : card.getBlueprint().getDestiny();
        return destiny != null ? destiny : 0;
    }

    private static ShownCard shown(PhysicalCard card) {
        return card == null ? null : new ShownCard(card.getCardId(), card.getBlueprintId(true), title(card), card.getBlueprint().getDestiny());
    }

    private static String use(int force) {
        return force == 0 ? null : "Use " + force + " Force";
    }

    private static String number(float value) {
        return value == Math.rint(value) ? String.valueOf((int) value) : String.valueOf(value);
    }

    private static String possessive(String name) {
        return name + (name.endsWith("s") ? "'" : "'s");
    }

    private ShownCard objective(Delegation side) {
        return new ShownCard(0, _table.getObjective(side), _table.getObjectiveTitle(side), null);
    }

    private boolean once(Delegation side, String what) {
        return !_done.contains(side.getSeat() + " " + what);
    }

    private void done(Delegation side, String what) {
        _done.add(side.getSeat() + " " + what);
    }

    private void addDeployment(SwccgGame game, Delegation side, PhysicalCard card, EffectOnTable from, Set<Politician> offered, Choices choices) {
        Politician politician = politician(card);
        if (politician == null || politician.getDeploy() > force(game, side) || side.barredAsUnique(card) != null || !offered.add(politician))
            return;
        String where = from == null ? "" : " From " + title(from.getCard()) + ".";
        choices.add(new SenateBattleOption("deploy", from == null ? "deploy" : "deploy_back", "Deploy " + politician.getName(), "Politics " + SenateBattleTable.politicsOf(politician) + "." + where,
                use(politician.getDeploy()), shown(card), 0, 0, SenateBattleTable.politicsOf(politician)), g -> {
            payForce(g, side, politician.getDeploy());
            g.getGameState().removeCardsFromZone(List.of(card));
            g.getGameState().addCardToZone(card, Zone.SIDE_OF_TABLE, side.getSeat());
            if (from != null)
                from.setSenator(null);
            Senator senator = new Senator(card, politician, false);
            side.join(senator);
            note(g, "deploy", side, politician.getName() + " comes to the Senate for " + side.getName() + ".").card(shown(card)).with("actor", card.getCardId()).with("amount", politician.getDeploy())
                    .with("line", _table.getScript().speaker(_table, "deploy", senator, random(g)));
        });
    }

    /** One of this side's senators who has an agenda in common with a character of theirs, or null. */
    private Senator match(Delegation side, Senator target) {
        Senator found = null;
        for (Senator senator : _table.getLoyal(side))
            if (!senator.isSilenced() && SenateBattleTable.isSenator(senator.getPolitician()) && SenateBattleTable.matches(senator.getPolitician(), target.getPolitician()) && found == null)
                found = senator;
        return found;
    }

    private List<Senator> toSend(Delegation side) {
        List<Senator> senators = _table.getForfeitable(side);
        senators.removeIf(s -> side.getSide() == Side.LIGHT ? SenateBattleTable.politicsOf(s.getPolitician()) == 0 : !SenateBattleTable.isSenator(s.getPolitician()));
        return senators;
    }

    private static List<PhysicalCard> toFetch(SwccgGame game, Delegation side) {
        List<PhysicalCard> found = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        for (PhysicalCard card : game.getGameState().getReserveDeck(side.getSeat())) {
            Politician politician = politician(card);
            if (politician != null && (SenateBattleTable.isSenator(politician) || politician.isGuard() || politician == Politician.SEI_TARIA || politician == Politician.MAS_AMEDDA) && seen.add(card.getBlueprintId(true)))
                found.add(card);
        }
        return found;
    }

    private List<PhysicalCard> effectsInReserve(SwccgGame game, Delegation side, boolean political) {
        List<PhysicalCard> found = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        for (PhysicalCard card : game.getGameState().getReserveDeck(side.getSeat())) {
            Tactic tactic = tactic(card);
            if (tactic != null && (political ? tactic.getKind() == Tactic.Kind.POLITICAL : tactic.stays()) && seen.add(card.getBlueprintId(true)))
                found.add(card);
        }
        return found;
    }

    /** One of these cards from the Reserve Deck into hand; reshuffle. */
    private void fetchOne(SwccgGame game, Delegation side, List<PhysicalCard> cards, String question) {
        if (cards.isEmpty())
            return;
        // by name, so that nothing is told about the order of the deck
        cards.sort((a, b) -> title(a).compareTo(title(b)));
        Choices choices = new Choices();
        for (PhysicalCard card : cards) {
            Politician politician = politician(card);
            choices.add(new SenateBattleOption("pick", "fetch", politician != null ? politician.getName() : title(card), politician != null ? about(side, politician) : SenateBattleTable.text(tactic(card), card.getBlueprintId(true)), null, shown(card), 0, 0,
                    politician != null ? SenateBattleTable.politicsOf(politician) : 0), g -> {
                g.getGameState().removeCardsFromZone(List.of(card));
                put(g, card, Zone.HAND);
                side.sees(card);
                reshuffle(g, side);
                note(g, "took", side, side.getName() + " takes a card from the Reserve Deck and reshuffles.").cards(List.of(shown(card))).onlyForSeat();
            });
        }
        ask(game, side, "pick", question, choices);
    }

    private void lose(SwccgGame game, Delegation side, int amount) {
        side.addDamage(amount);
        note(game, "damage", side, side.getName() + " loses " + amount + " Force: " + amount + " damage.").with("amount", amount);
    }

    private void addObjective(Choices choices, Delegation side, String action, String label, String detail, int cost, Step effect) {
        choices.add(new SenateBattleOption("text", "objective_" + action, label, detail, use(cost), objective(side), 0, 0, null), g -> {
            payForce(g, side, cost);
            note(g, "text", side, _table.getObjectiveTitle(side) + ": " + detail);
            effect.take(g);
        });
    }

    private void addObjectiveTexts(SwccgGame game, Delegation side, Delegation other, Choices choices) {
        if (!_table.isFlipped(side))
            return;
        int force = force(game, side);
        if (once(side, "random") && force >= 3 && !hand(game, other).isEmpty())
            addObjective(choices, side, "random", "Attack their hand", "Two random cards of their hand go to their Used Pile.", 3, g -> {
                done(side, "random");
                List<ShownCard> gone = new ArrayList<>();
                for (int i = 0; i < 2 && !hand(g, other).isEmpty(); i++) {
                    PhysicalCard card = hand(g, other).get(random(g).nextInt(hand(g, other).size()));
                    g.getGameState().removeCardsFromZone(List.of(card));
                    put(g, card, Zone.USED_PILE);
                    gone.add(shown(card));
                }
                note(g, "took", other, other.getName() + " loses " + gone.size() + " card" + GameUtils.s(gone.size()) + " from hand to the Used Pile.").cards(gone).onlyForSeat();
            });
        if (once(side, "fetch") && !effectsInReserve(game, side, true).isEmpty())
            addObjective(choices, side, "fetch", "Take a Political Effect", "From your Reserve Deck into hand; reshuffle.", 0, g -> {
                done(side, "fetch");
                fetchOne(g, side, effectsInReserve(g, side, true), "Take a Political Effect");
            });
        List<EffectOnTable> used = new ArrayList<>();
        for (EffectOnTable effect : side.getEffects())
            if (effect.getSenator() != null)
                used.add(effect);
        if (!used.isEmpty() && force >= 2)
            addObjective(choices, side, "clear", "Clear your Political Effects", "The senators on them go to your Used Pile, and they can be used again.", 2, g -> {
                for (EffectOnTable effect : used)
                    if (effect.getSenator() != null) {
                        g.getGameState().removeCardsFromZone(List.of(effect.getSenator()));
                        put(g, effect.getSenator(), Zone.USED_PILE);
                        effect.setSenator(null);
                    }
            });
    }

    /** What a Political Effect does once in a turn while the right agenda is on it. */
    private void addEffectText(SwccgGame game, Delegation side, Delegation other, EffectOnTable effect, Choices choices) {
        if (effect.getSenator() == null)
            return;
        Set<Agenda> agendas = politician(effect.getSenator()).getAgendas();
        String id = effect.getCard().getBlueprintId(true);
        if (!once(side, id))
            return;
        if (id.equals("12_40") && agendas.contains(Agenda.ORDER)) {
            for (Delegation whose : List.of(side, other))
                if (game.getGameState().getReserveDeckSize(whose.getSeat()) >= 2)
                    addEffect(choices, side, effect, whose == side ? "_mine" : "_theirs", "Look at the top 2 cards of " + (whose == side ? "your" : "their") + " Reserve Deck; replace in any order.", g -> arrange(g, side, whose));
        } else if (id.equals("12_127") && agendas.contains(Agenda.TAXATION)) {
            if (canDraw(game, side))
                addEffect(choices, side, effect, "", "Activate 1 Force; they must use 1 Force.", g -> {
                    activate(g, side, 1);
                    payForce(g, other, 1);
                });
        } else if (id.equals("12_48") && agendas.contains(Agenda.TAXATION) && !hand(game, side).isEmpty())
            addEffect(choices, side, effect, "", "Place a card from hand on your Used Pile; they must use 1 Force or lose 1 Force.", g -> {
                Choices cards = new Choices();
                for (PhysicalCard card : hand(g, side))
                    cards.add(new SenateBattleOption("pick", "place", title(card), null, null, shown(card), 0, 0, null), h -> {
                        h.getGameState().removeCardsFromZone(List.of(card));
                        put(h, card, Zone.USED_PILE);
                        askToUseOrLose(h, other, 1, title(effect.getCard()), null, null);
                    });
                ask(g, side, "pick", "Which card goes to your Used Pile?", cards);
            });
    }

    private void addEffect(Choices choices, Delegation side, EffectOnTable effect, String use, String detail, Step step) {
        String id = effect.getCard().getBlueprintId(true);
        choices.add(new SenateBattleOption("text", "effect_" + id + use, title(effect.getCard()), detail, null, shown(effect.getCard()), 0, 0, null), g -> {
            done(side, id);
            note(g, "text", side, title(effect.getCard()) + ": " + detail);
            step.take(g);
        });
    }

    private void arrange(SwccgGame game, Delegation side, Delegation whose) {
        List<PhysicalCard> top = new ArrayList<>(game.getGameState().getReserveDeck(whose.getSeat()).subList(0, 2));
        for (PhysicalCard card : top)
            side.sees(card);
        Choices choices = new Choices();
        for (int i = 0; i < 2; i++) {
            PhysicalCard first = top.get(i), second = top.get(1 - i);
            choices.add(new SenateBattleOption("pick", whose == side ? "top_mine" : "top_theirs", title(first) + " first", "Destiny " + number(destinyNumber(first)) + ", then " + number(destinyNumber(second)) + ".", null, shown(first), 0, 0, Math.round(destinyNumber(first))), g -> {
                g.getGameState().removeCardsFromZone(top);
                put(g, second, Zone.RESERVE_DECK);
                put(g, first, Zone.RESERVE_DECK);
            });
        }
        ask(game, side, "pick", "Which of the two comes first?", choices);
    }

    /** They must use Force or lose as much; when a battle destiny is at stake they may also refuse. */
    private void askToUseOrLose(SwccgGame game, Delegation other, int amount, String who, BattleDestiny drawn, Step refuse) {
        Choices choices = new Choices();
        if (force(game, other) >= amount)
            choices.add(new SenateBattleOption("pick", "pay", "Use " + amount + " Force", null, use(amount), drawn == null ? null : shown(drawn.getCard()), 0, 0, drawn == null ? 0 : drawn.getValue()), g -> {
                payForce(g, other, amount);
                note(g, "note", other, other.getName() + " uses " + amount + " Force.");
            });
        choices.add(new SenateBattleOption("pick", "lose_force", "Lose " + amount + " Force", amount + " damage.", null, drawn == null ? null : shown(drawn.getCard()), 0, 0, drawn == null ? 0 : drawn.getValue()), g -> lose(g, other, amount));
        if (refuse != null)
            choices.add(SenateBattleOption.of("pass", "refuse", "Refuse", "Your battle destiny is 0."), refuse);
        ask(game, other, "response", who + ": use or lose " + amount + " Force" + (drawn == null ? "" : ", or your battle destiny of " + drawn.getValue() + " is 0"), choices);
    }
}
