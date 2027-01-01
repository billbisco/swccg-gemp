package com.gempukku.swccgo.logic.timing.processes.senatebattle;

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
import com.gempukku.swccgo.logic.senatebattle.Standing;
import com.gempukku.swccgo.logic.senatebattle.Tactic;
import com.gempukku.swccgo.logic.senatebattle.Tactic.When;
import com.gempukku.swccgo.logic.senatebattle.Twist;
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
    protected static final int MOST_ACTIONS = 40;

    protected interface Step {
        void take(SwccgGame game);
    }

    /** The answers to a question, and what each leads to. */
    protected static final class Choices {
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

    protected final SenateBattleTable _table;
    protected final Deque<Step> _todo = new ArrayDeque<>();
    /** Things done in this turn. */
    protected int _actions;
    /** Exchanges about this motion so far. */
    protected int _banters;
    protected Senator _lastSpeaker;
    protected boolean _valorumWeakened;
    /** From the roll call to the end of the damage segment. */
    protected boolean _inBattle;

    public SenateBattleProcess(SenateBattleTable table) {
        _table = table;
        _todo.add(this::setUp);
    }

    @Override
    public void process(SwccgGame game) {
        Step step = _todo.poll();
        if (step != null)
            step.take(game);
    }

    @Override
    public GameProcess getNextProcess() {
        return this;
    }

    // ---- before the first motion

    protected void setUp(SwccgGame game) {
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

    /** A first game: plain motions, and the first cards of both sides are chosen. */
    protected void prepareTutorial(SwccgGame game) {
        Delegation learner = _table.getDelegations().get(0);
        Set<Politician> senators = new HashSet<>();
        for (PhysicalCard card : game.getGameState().getReserveDeck(learner.getSeat()))
            if (politician(card) != null)
                senators.add(politician(card));
        List<Motion> plain = SenateBattleTutorial.motions(_table.getPool(), senators, random(game)), agenda = new ArrayList<>();
        if (plain.isEmpty())
            return;
        while (agenda.size() < SenateBattleTable.MOST_MOTIONS)
            agenda.add(plain.get(agenda.size() % plain.size()));
        _table.setAgenda(agenda);
        int size = SenateBattleTable.STARTING_CARDS + SenateBattleTable.CARDS_EACH_MOTION;
        for (Delegation side : _table.getDelegations()) {
            List<PhysicalCard> reserve = new ArrayList<>(game.getGameState().getReserveDeck(side.getSeat())), hand = new ArrayList<>();
            List<String> deck = new ArrayList<>();
            for (PhysicalCard card : reserve)
                deck.add(card.getBlueprintId(true));
            for (String id : side == learner ? SenateBattleTutorial.hand(deck, agenda.get(0), senators, size) : SenateBattleTutorial.theirHand(deck, size))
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

    /** The motions in their order: no issue twice in a row and no twist twice, as far as there are enough. */
    protected List<Motion> drawAgenda(Random random) {
        List<Motion> pool = new ArrayList<>(_table.getPool()), agenda = new ArrayList<>();
        Collections.shuffle(pool, random);
        Set<Twist> twists = new HashSet<>();
        while (agenda.size() < SenateBattleTable.MOST_MOTIONS) {
            if (pool.isEmpty())
                pool.addAll(_table.getPool());
            Motion before = agenda.isEmpty() ? null : agenda.get(agenda.size() - 1), next = null;
            for (int strict = 2; strict >= 0 && next == null; strict--)
                for (Motion motion : pool)
                    if (next == null && (strict < 1 || before == null || before.getIssue() != motion.getIssue()) && (strict < 2 || !twists.contains(motion.getTwist())))
                        next = motion;
            pool.remove(next);
            agenda.add(next);
            if (next.getTwist() != Twist.NONE)
                twists.add(next.getTwist());
        }
        return agenda;
    }

    /** In a game for credits, the player bets before the session opens. */
    protected void askForBet(SwccgGame game) {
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
    protected void open(SwccgGame game) {
        String line = _table.getScript().chair(_table, "opening", random(game));
        _table.event(game, "opening", null).with("line", line).text(line == null ? "The Senate is in session." : "The Chair: \u201c" + line + "\u201d");
        for (Delegation side : _table.getDelegations())
            leaderSays(game, side, "start");
        Delegation proposer = _table.isTutorial() ? _table.getDelegations().get(0) : drawForIt(game, " proposes the first motion.");
        _todo.add(g -> startMotion(g, proposer));
    }

    /** Both sides draw destiny; the higher one has it. */
    protected Delegation drawForIt(SwccgGame game, String what) {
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

    protected void startMotion(SwccgGame game, Delegation proposer) {
        _table.nextMotion(proposer);
        _table.setPhase("position");
        _banters = 0;
        _valorumWeakened = false;
        _inBattle = false;
        Motion motion = _table.getMotion();
        note(game, "session", null, "Motion " + _table.getNumber() + (_table.getNumber() <= _table.getTarget() ? " of " + _table.getTarget() : ", because it is tied") + ".").with("number", _table.getNumber());
        if (_table.getNumber() == _table.getTarget())
            chair(game, "last");
        else if (_table.getNumber() > _table.getTarget())
            chair(game, "extra");
        note(game, "motion", proposer, motion.getTitle() + ": " + motion.getResolution() + (motion.getTwist() == Twist.NONE ? "" : " " + motion.getTwist().getName() + ": " + motion.getTwist().getText()))
                .card(new ShownCard(0, motion.getBlueprintId(), motion.getTitle(), null)).with("resolution", motion.getResolution())
                .with("twist", motion.getTwist() == Twist.NONE ? null : motion.getTwist().getName());
        int[] force = new int[2];
        for (int i = 0; i < 2; i++)
            force[i] = _table.activation(_table.getDelegations().get(i));
        for (int i = 0; i < 2; i++) {
            Delegation side = _table.getDelegations().get(i);
            game.getGameState().recirculate(side.getSeat());
            int activated = activate(game, side, force[i]);
            note(game, "activate", side, side.getName() + " activates " + activated + " Force" + (_table.isBehind(side) ? ", " + SenateBattleTable.SYMPATHY_FORCE + " of it out of sympathy." : ".")).with("count", activated);
            draw(game, side, SenateBattleTable.CARDS_EACH_MOTION + (_table.isTwist(Twist.OPEN_BAR) ? 2 : 0) + (_table.isBehind(side) ? SenateBattleTable.SYMPATHY_CARDS : 0));
        }
        _todo.addFirst(g -> askForPosition(g, proposer));
    }

    protected void askForPosition(SwccgGame game, Delegation proposer) {
        Motion motion = _table.getMotion();
        Choices choices = new Choices();
        for (Position position : Position.values()) {
            List<String> agendas = new ArrayList<>();
            for (Agenda agenda : motion.getAgendas(position))
                agendas.add(agenda.getHumanReadable().toLowerCase(Locale.ROOT));
            int message = 0, torn = 0;
            for (Senator senator : proposer.getFloor()) {
                Standing standing = motion.standing(senator.getPolitician(), position);
                message += standing == Standing.MESSAGE ? 1 : 0;
                torn += standing == Standing.TORN && !senator.isLeader() ? 1 : 0;
            }
            choices.add(SenateBattleOption.of("position", position.getId(), position == Position.FOR ? "For the motion" : "Against the motion",
                    "Agendas: " + String.join(", ", agendas) + ". Of yours at the Senate: " + message + (message == 1 ? " agrees, " : " agree, ") + torn + " would leave."), g -> takePositions(g, proposer, position));
        }
        ask(game, proposer, "position", motion.getResolution() + " Are you for or against it?", choices);
    }

    protected void takePositions(SwccgGame game, Delegation proposer, Position position) {
        Delegation other = _table.getOther(proposer);
        proposer.setPosition(position);
        other.setPosition(position.opposite());
        for (Delegation side : List.of(proposer, other))
            note(game, "position", side, side.getName() + " is " + side.getPosition().getId() + (side == proposer ? " the motion." : " it.")).with("position", side.getPosition().getId());
        if (_table.isTwist(Twist.MAINTENANCE))
            for (Delegation side : List.of(other, proposer)) {
                List<Senator> senators = new ArrayList<>(side.getFloor());
                senators.remove(side.getLeaderOnFloor());
                Collections.reverse(senators);
                for (Senator senator : senators)
                    _todo.addFirst(g -> askForMaintenance(g, side, senator));
            }
        _todo.add(g -> startTurn(g, proposer));
        _todo.add(g -> startTurn(g, other));
        _todo.add(this::rollCall);
    }

    protected void askForMaintenance(SwccgGame game, Delegation side, Senator senator) {
        int cost = _table.cost(1);
        Choices choices = new Choices();
        if (force(game, side) >= cost)
            choices.add(new SenateBattleOption("pick", "pay", "Keep " + senator.getName(), "The senator stays at the Senate.", use(cost), shown(senator.getCard()), 0, senator.getCardId(), null), g -> {
                payForce(g, side, cost);
                note(g, "note", side, side.getName() + " uses " + cost + " Force to keep " + senator.getName() + ".").with("actor", senator.getCardId());
            });
        choices.add(new SenateBattleOption("pick", "home", "Back to hand", "The senator can be deployed again.", null, shown(senator.getCard()), 0, senator.getCardId(), null), g -> leaves(g, side, senator, Zone.HAND));
        ask(game, side, "maintenance", "Maintenance: keep " + senator.getName() + "?", choices);
    }

    // ---- a turn before the battle

    protected void startTurn(SwccgGame game, Delegation side) {
        _table.setPhase("turn");
        _table.setTurn(side);
        _actions = 0;
        note(game, "turn", side, possessive(side.getName()) + " turn.");
        _todo.addFirst(g -> askForTurn(g, side));
    }

    protected void askForTurn(SwccgGame game, Delegation side) {
        _table.setPhase("turn");
        Delegation other = _table.getOther(side);
        Choices choices = new Choices();
        if (_actions++ < MOST_ACTIONS) {
            addDeployments(game, side, choices);
            addWhips(game, side, choices);
            addLobbies(game, side, other, choices);
            addTurnCards(game, side, other, choices);
            addTurnTexts(game, side, other, choices);
            if (force(game, side) >= _table.cost(1) && hand(game, side).size() < SenateBattleTable.MOST_CARDS && canDraw(game, side))
                choices.add(new SenateBattleOption("draw", "draw", "Draw a card", null, use(_table.cost(1)), null, 0, 0, null), g -> {
                    payForce(g, side, _table.cost(1));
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
        choices.add(SenateBattleOption.of("end", "end", "End your turn", _table.getProposer() == side ? "Then it is their turn." : "Then the roll is called."), g -> {
        });
        if (nothing && side.isAi())
            return;
        int mine = _table.politics(side), theirs = _table.politics(other);
        ask(game, side, "turn", "Your turn. Politics " + mine + " to " + theirs + (mine > theirs ? ": you have a senate majority" : theirs > mine ? ": they have a senate majority" : ": no majority"), choices, true);
    }

    protected void addDeployments(SwccgGame game, Delegation side, Choices choices) {
        if (side.getFloor().size() >= _table.seats())
            return;
        Set<Politician> offered = new HashSet<>();
        for (PhysicalCard card : hand(game, side)) {
            Politician politician = politician(card);
            if (politician == null || politician.getDeploy() > force(game, side) || side.find(politician) != null || !offered.add(politician))
                continue;
            Standing standing = _table.standing(side, politician);
            choices.add(new SenateBattleOption("deploy", "deploy", "Deploy " + politician.getName(), "Politics " + politician.getPolitics()
                    + (standing == Standing.MESSAGE ? " and " + SenateBattleTable.MESSAGE_BONUS + " more: agrees with your side." : standing == Standing.TORN ? ". Disagrees: will leave you unless whipped." : "."),
                    use(politician.getDeploy()), shown(card), 0, 0, politician.getPolitics() + (standing == Standing.MESSAGE ? SenateBattleTable.MESSAGE_BONUS : 0)), g -> {
                payForce(g, side, politician.getDeploy());
                g.getGameState().removeCardsFromZone(List.of(card));
                g.getGameState().addCardToZone(card, Zone.SIDE_OF_TABLE, side.getSeat());
                Senator senator = new Senator(card, politician, false);
                side.join(senator);
                note(g, "deploy", side, politician.getName() + " comes to the Senate for " + side.getName() + ".").card(shown(card)).with("actor", card.getCardId()).with("amount", politician.getDeploy())
                        .with("line", _table.getScript().speaker(_table, "deploy", senator, random(g)));
            });
        }
    }

    protected void addWhips(SwccgGame game, Delegation side, Choices choices) {
        int cost = _table.cost(SenateBattleTable.WHIP_COST);
        if (_table.isTwist(Twist.FREE_VOTE) || force(game, side) < cost)
            return;
        for (Senator senator : side.getFloor())
            if (_table.isWavering(side, senator))
                choices.add(new SenateBattleOption("whip", "whip", "Whip " + senator.getName(), "Stays on your side for this motion.", use(cost), shown(senator.getCard()), 0, senator.getCardId(), null), g -> {
                    payForce(g, side, cost);
                    senator.setWhipped(true);
                    note(g, "whip", side, side.getName() + " has a word with " + senator.getName() + ".").with("actor", senator.getCardId()).with("line", _table.getScript().speaker(_table, "whipped", senator, random(g)));
                });
    }

    protected void addLobbies(SwccgGame game, Delegation side, Delegation other, Choices choices) {
        int cost = _table.lobbyCost();
        if (_table.getLobbiesLeft(side) == 0 || force(game, side) < cost || !canDraw(game, side))
            return;
        for (Senator target : other.getFloor()) {
            if (!_table.canBeLobbied(target) || _table.standing(other, target.getPolitician()) == Standing.MESSAGE || crossesAnyway(side, target))
                continue;
            int need = _table.lobbyNeed(target);
            choices.add(new SenateBattleOption("lobby", "lobby", "Lobby " + target.getName(), lobbyOdds(game, side, need), cost == 0 ? null : use(cost),
                    shown(target.getCard()), side.getLeaderOnFloor().getCardId(), target.getCardId(), need), g -> lobby(g, side, target, cost));
        }
    }

    /** What a lobby takes, and how many of the cards that may come would do: a player who counts cards knows that too. */
    protected String lobbyOdds(SwccgGame game, Delegation side, int need) {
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

    /** Whether a senator of theirs crosses to this side at the roll call and they have no turn left to prevent it. */
    protected boolean crossesAnyway(Delegation side, Senator target) {
        return _table.getProposer() != side && _table.isWavering(_table.getOther(side), target);
    }

    protected void lobby(SwccgGame game, Delegation side, Senator target, int cost) {
        Delegation other = _table.getOther(side);
        payForce(game, side, cost);
        side.lobbied();
        int need = _table.lobbyNeed(target);
        PhysicalCard card = drawDestiny(game, side);
        boolean success = destinyNumber(card) > need;
        note(game, "lobby", side, side.getName() + " lobbies " + target.getName() + ": " + number(destinyNumber(card)) + " against " + need + (success ? ". It works." : ". It does not work."))
                .card(shown(card)).with("actor", side.getLeaderOnFloor().getCardId()).with("target", target.getCardId()).with("destiny", Math.round(destinyNumber(card))).with("need", need).with("success", success)
                .with("line", success ? null : _table.getScript().speaker(_table, "lobbied", target, random(game)));
        if (success)
            _todo.addFirst(g -> askForOutrage(g, other, target, () -> crosses(g, other, target, _table.getScript().speaker(_table, "cross", target, random(g)))));
    }

    /** Whether the other side has something against one of theirs being won over. */
    protected void askForOutrage(SwccgGame game, Delegation side, Senator target, Runnable otherwise) {
        Choices choices = new Choices();
        addPoliticalEffect(game, side, Tactic.OUTRAGE, target.getName() + " stays with you.", target.getCardId(), choices, g ->
                note(g, "note", side, target.getName() + " stays with " + side.getName() + ".").with("actor", target.getCardId()));
        choices.add(SenateBattleOption.of("pass", "pass", "Let it happen", target.getName() + " crosses the floor."), g -> otherwise.run());
        ask(game, side, "response", target.getName() + " is about to cross the floor", choices);
    }

    protected void crosses(SwccgGame game, Delegation home, Senator senator, String line) {
        Delegation to = _table.getOther(home);
        senator.setCrossed(true);
        note(game, "cross", home, senator.getName() + " crosses the floor to " + to.getName() + ".").with("actor", senator.getCardId()).with("to", to.getSeat()).with("line", line);
    }

    // ---- cards in a turn

    protected void addTurnCards(SwccgGame game, Delegation side, Delegation other, Choices choices) {
        for (PhysicalCard card : playable(game, side, When.TURN)) {
            Tactic tactic = tactic(card);
            switch (tactic) {
                case VOTE_NOW: {
                    int lead = Math.min(4, _table.politics(side) - _table.politics(other));
                    if (lead > 0 && canDraw(game, side) && hand(game, side).size() <= SenateBattleTable.MOST_CARDS)
                        addCard(choices, side, card, "", "Draw destiny: more than 2, and you draw up to " + lead + " card" + GameUtils.s(lead) + ".", null, g -> voteNow(g, side));
                    break;
                }
                case MIGHT:
                    if (side.getDamage() > 0) {
                        int amount = Math.min(side.getDamage(), _table.getLoyal(side).size());
                        addCard(choices, side, card, "_retrieve", "Retrieve " + amount + " damage.", null, g -> retrieve(g, side, amount));
                    }
                    if (!inReserve(game, side).isEmpty())
                        addCard(choices, side, card, "_fetch", "Take a politician into hand from your Reserve Deck; reshuffle.", null, g -> fetch(g, side));
                    break;
                case LEADERSHIP:
                    if (_table.hasMajority(side)) {
                        if (canDraw(game, side))
                            addCard(choices, side, card, "_activate", "Activate 1 Force.", null, g -> {
                                activate(g, side, 1);
                                note(g, "activate", side, side.getName() + " activates 1 Force.").with("count", 1);
                            });
                    } else if (_table.hasMajority(other) && !_table.getForfeitable(side).isEmpty())
                        for (Senator target : _table.getForfeitable(other))
                            addCard(choices, side, card, "_send", target.getName() + " goes to their Used Pile, and a senator of yours to yours.", target, g -> sendBoth(g, side, other, target));
                    break;
                case ACCUSATIONS:
                    addAccusations(side, other, card, choices);
                    break;
                case CREDITS:
                    addBribes(game, side, other, card, choices);
                    break;
                case PAYROLL:
                    for (Senator target : _table.getForfeitable(other)) {
                        Senator mine = partner(side, target);
                        if (mine != null && !target.is(Politician.LEIA) && _table.politics(target) > 0)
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
                        addCard(choices, side, card, "", tactic.getText(), null, null);
                    break;
                case SUBTRACT:
                case ADD:
                case OUTRAGE:
                case DEFER:
                    addCard(choices, side, card, "", tactic.getText(), null, null);
                    break;
                case KEDER:
                    for (Senator target : _table.getForfeitable(other))
                        addCard(choices, side, card, "", target.getName() + " is lost if you draw a destiny of " + _table.politics(target) + " or more.", target, g -> assassinate(g, side, other, target, card));
                    break;
                case BOARD:
                    if (canDraw(game, side))
                        addCard(choices, side, card, "", tactic.getText(), null, g -> draw(g, side, 2));
                    break;
                case ALTER:
                    for (EffectOnTable effect : other.getEffects())
                        if (!effect.isUsed())
                            addCard(choices, side, card, "", title(effect.getCard()) + " is lost if you draw a destiny of less than " + _table.bestAbility(side) + ".", effect.getCard(), g -> alter(g, side, other, effect));
                    break;
                case GO_BACK:
                    addTakeBack(side, card, choices);
                    break;
                default:
                    break;
            }
        }
    }

    protected void addAccusations(Delegation side, Delegation other, PhysicalCard card, Choices choices) {
        for (Senator target : _table.getLoyal(other))
            if (!target.isDiscredited() && !target.is(Politician.LEIA))
                addCard(choices, side, card, "", target.getName() + " has politics 0 and no game text on this motion.", target, g -> {
                    int politics = _table.politics(target);
                    target.setDiscredited();
                    note(g, "change", side, target.getName() + " has politics 0 and no game text on this motion.").with("target", target.getCardId()).with("value", -politics);
                });
    }

    protected void addBribes(SwccgGame game, Delegation side, Delegation other, PhysicalCard card, Choices choices) {
        for (Senator target : _table.getForfeitable(other)) {
            int cost = _table.bribeCost(target);
            if (target.is(Politician.LEIA) || cost > force(game, side) || crossesAnyway(side, target) || partner(side, target) == null)
                continue;
            choices.add(new SenateBattleOption("card", Tactic.CREDITS.getAction(), title(card), target.getName() + " crosses the floor to you.", use(cost), shown(card), 0, target.getCardId(), cost), g -> {
                putAway(g, side, card, Tactic.CREDITS, cost, target.getCardId());
                _todo.addFirst(h -> askForOutrage(h, other, target, () -> {
                    note(h, "bribe", side, "Credits will do fine, says " + target.getName() + ".").with("target", target.getCardId());
                    crosses(h, other, target, _table.getScript().speaker(_table, "cross", target, random(h)));
                }));
            });
        }
    }

    /** One of this side's who shares an agenda with a senator of theirs, somebody who will stay if possible; or null. */
    protected Senator partner(Delegation side, Senator target) {
        Senator found = null;
        for (Senator senator : _table.getLoyal(side))
            if (!senator.isSilenced() && SenateBattleTable.shareAgenda(senator.getPolitician(), target.getPolitician()) && (found == null || (_table.isWavering(side, found) && !_table.isWavering(side, senator))))
                found = senator;
        return found;
    }

    protected void addTakeBack(Delegation side, PhysicalCard card, Choices choices) {
        for (Senator senator : side.getFloor())
            if (!senator.isLeader())
                addCard(choices, side, card, "", "Take " + senator.getName() + " back into hand.", senator, g -> leaves(g, side, senator, Zone.HAND));
    }

    protected void voteNow(SwccgGame game, Delegation side) {
        PhysicalCard card = drawDestiny(game, side);
        int lead = Math.min(4, _table.politics(side) - _table.politics(_table.getOther(side)));
        boolean success = destinyNumber(card) > 2 && lead > 0;
        note(game, "note", side, "Vote now! " + number(destinyNumber(card)) + (success ? ": the vote is on." : ": nobody listens.")).card(shown(card)).with("success", success);
        if (success)
            draw(game, side, lead);
    }

    protected void retrieve(SwccgGame game, Delegation side, int amount) {
        int retrieved = Math.min(amount, side.getDamage());
        side.addDamage(-retrieved);
        note(game, "retrieve", side, side.getName() + " retrieves " + retrieved + " damage.").with("amount", retrieved);
    }

    /** The politicians in a Reserve Deck who are not at the Senate, one of each. */
    protected static List<PhysicalCard> inReserve(SwccgGame game, Delegation side) {
        List<PhysicalCard> found = new ArrayList<>();
        Set<Politician> seen = new HashSet<>();
        for (PhysicalCard card : game.getGameState().getReserveDeck(side.getSeat())) {
            Politician politician = politician(card);
            if (politician != null && side.find(politician) == null && seen.add(politician))
                found.add(card);
        }
        return found;
    }

    protected void fetch(SwccgGame game, Delegation side) {
        List<PhysicalCard> cards = inReserve(game, side);
        if (cards.isEmpty())
            return;
        // in the order of the enum, so that nothing is told about the order of the deck
        cards.sort((a, b) -> politician(a).compareTo(politician(b)));
        Choices choices = new Choices();
        for (PhysicalCard card : cards)
            choices.add(new SenateBattleOption("pick", "fetch", politician(card).getName(), about(side, politician(card)), null, shown(card), 0, 0, _table.politicsOf(politician(card))), g -> {
                g.getGameState().removeCardsFromZone(List.of(card));
                put(g, card, Zone.HAND);
                side.sees(card);
                reshuffle(g, side);
                note(g, "took", side, side.getName() + " sends for a politician and reshuffles.").cards(List.of(shown(card))).onlyForSeat();
            });
        ask(game, side, "pick", "Send for a politician", choices);
    }

    protected String about(Delegation side, Politician politician) {
        Standing standing = _table.standing(side, politician);
        return "Politics " + _table.politicsOf(politician) + ", deploy " + politician.getDeploy() + (standing == Standing.MESSAGE ? ". Agrees with your side." : standing == Standing.TORN ? ". Disagrees." : ".");
    }

    protected void reshuffle(SwccgGame game, Delegation side) {
        List<PhysicalCard> reserve = new ArrayList<>(game.getGameState().getReserveDeck(side.getSeat()));
        for (Delegation each : _table.getDelegations())
            each.forgets(reserve);
        game.getGameState().shuffleReserveDeck(side.getSeat());
    }

    protected void sendBoth(SwccgGame game, Delegation side, Delegation other, Senator target) {
        Choices choices = new Choices();
        for (Senator mine : _table.getForfeitable(side))
            choices.add(new SenateBattleOption("pick", "send", mine.getName(), "Politics " + _table.politics(mine), null, shown(mine.getCard()), 0, mine.getCardId(), _table.politics(mine)), g -> {
                leaves(g, side, mine, Zone.USED_PILE);
                leaves(g, other, target, Zone.USED_PILE);
            });
        if (!choices.isEmpty())
            ask(game, side, "pick", "Which of yours leaves with " + target.getName() + "?", choices);
    }

    protected void assassinate(SwccgGame game, Delegation side, Delegation other, Senator target, PhysicalCard keder) {
        PhysicalCard card = drawDestiny(game, side);
        int politics = _table.politics(target);
        boolean hit = destinyNumber(card) + 1 > politics;
        note(game, "text", side, number(destinyNumber(card)) + " +1 against politics " + politics + ": " + target.getName() + (hit ? " has had an accident." : " takes another speeder.")).card(shown(card))
                .with("target", target.getCardId()).with("success", hit);
        if (hit) {
            leaves(game, other, target, Zone.LOST_PILE);
            if (keder.getZone() == Zone.USED_PILE || keder.getZone() == Zone.TOP_OF_USED_PILE) {
                game.getGameState().removeCardsFromZone(List.of(keder));
                put(game, keder, Zone.LOST_PILE);
            }
        }
    }

    protected void alter(SwccgGame game, Delegation side, Delegation other, EffectOnTable effect) {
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

    protected void addTurnTexts(SwccgGame game, Delegation side, Delegation other, Choices choices) {
        int force = force(game, side), one = _table.cost(1);
        Senator senator = _table.ready(side, Politician.AMIDALA);
        if (senator != null && side.getDamage() > 0)
            addText(choices, side, senator, "Retrieve " + Math.min(2, side.getDamage()) + " damage.", 0, null, g -> retrieve(g, side, 2));
        senator = _table.ready(side, Politician.YARUA);
        if (senator != null && force >= one)
            for (Senator target : _table.getLoyal(other))
                if (target.getPolitician().getAgendas().contains(Agenda.WEALTH) && _table.politics(target) > 0)
                    addText(choices, side, senator, target.getName() + " is politics -2 on this motion.", one, target, g -> weaken(g, side, target, 2));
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
        if (senator != null && force > 0 && hand(game, side).size() < SenateBattleTable.MOST_CARDS)
            addText(choices, side, senator, "Take any card of your Force Pile into hand.", 0, null, g -> takeFromForcePile(g, side));
        senator = _table.ready(side, Politician.BASKOL_YEESRIM);
        if (senator != null)
            addText(choices, side, senator, "1 damage to them.", 0, null, g -> {
                other.addDamage(1);
                note(g, "damage", other, other.getName() + " takes 1 damage.").with("amount", 1);
            });
        senator = _table.ready(side, Politician.YEB_YEB_ADEMTHORN);
        if (senator != null && !game.getGameState().getReserveDeck(other.getSeat()).isEmpty())
            addText(choices, side, senator, "Look at the top card of their Reserve Deck.", 0, null, g -> lookAtTheirs(g, side, other));
        Senator valorum = other.find(Politician.VALORUM);
        if (valorum != null && !_valorumWeakened && _table.has(other, Politician.VALORUM) && !valorum.isSilenced())
            for (int x = 1; x <= Math.min(3, _table.politics(valorum)) && _table.cost(x) <= force; x++) {
                int amount = x;
                choices.add(new SenateBattleOption("text", "valorum", "Weaken Chancellor Valorum by " + amount, "He is politics -" + amount + " on this motion.", use(_table.cost(amount)), shown(valorum.getCard()), 0,
                        valorum.getCardId(), amount), g -> {
                    _valorumWeakened = true;
                    payForce(g, side, _table.cost(amount));
                    note(g, "text", side, side.getName() + " plays on Valorum's weakness.").with("target", valorum.getCardId());
                    weaken(g, side, valorum, amount);
                });
            }
    }

    protected void addText(Choices choices, Delegation side, Senator senator, String detail, int cost, Senator target, Step effect) {
        choices.add(new SenateBattleOption("text", senator.getPolitician().name().toLowerCase(Locale.ROOT), senator.getName(), detail, use(cost), shown(senator.getCard()), senator.getCardId(),
                target != null ? target.getCardId() : 0, null), g -> {
            useText(g, side, senator, detail, cost, target);
            effect.take(g);
        });
    }

    protected void useText(SwccgGame game, Delegation side, Senator senator, String detail, int cost, Senator target) {
        senator.setTextUsed();
        payForce(game, side, cost);
        note(game, "text", side, senator.getName() + ": " + detail).with("actor", senator.getCardId()).with("target", target != null ? target.getCardId() : null);
    }

    protected void weaken(SwccgGame game, Delegation side, Senator target, int amount) {
        target.addChange(-amount);
        note(game, "change", side, target.getName() + " is politics -" + amount + ".").with("target", target.getCardId()).with("value", -amount);
    }

    protected void takeFromForcePile(SwccgGame game, Delegation side) {
        Choices choices = new Choices();
        Set<String> offered = new HashSet<>();
        for (PhysicalCard card : new ArrayList<>(game.getGameState().getForcePile(side.getSeat())))
            if (offered.add(card.getBlueprintId(true)))
                choices.add(new SenateBattleOption("pick", "take", title(card), politician(card) != null ? about(side, politician(card)) : tactic(card) != null ? _table.textOf(tactic(card), card.getBlueprintId(true)) : null, null, shown(card), 0, 0, null), g -> {
                    g.getGameState().removeCardsFromZone(List.of(card));
                    put(g, card, Zone.HAND);
                    side.sees(card);
                    note(g, "took", side, side.getName() + " takes a card from the Force Pile.").cards(List.of(shown(card))).onlyForSeat();
                });
        if (!choices.isEmpty())
            ask(game, side, "pick", "Take a card from your Force Pile", choices);
    }

    protected void lookAtTheirs(SwccgGame game, Delegation side, Delegation other) {
        PhysicalCard card = game.getGameState().getTopOfReserveDeck(other.getSeat());
        if (card == null)
            return;
        side.sees(card);
        note(game, "look", side, side.getName() + " looks at the top card of their Reserve Deck.").cards(List.of(shown(card))).onlyForSeat();
        int cost = _table.cost(1);
        Choices choices = new Choices();
        if (force(game, side) >= cost)
            choices.add(new SenateBattleOption("pick", "lose", "Put it in their Lost Pile", null, use(cost), shown(card), 0, 0, Math.round(destinyNumber(card))), g -> {
                payForce(g, side, cost);
                g.getGameState().removeCardsFromZone(List.of(card));
                put(g, card, Zone.LOST_PILE);
                note(g, "note", side, title(card) + " goes to their Lost Pile.").card(shown(card));
            });
        choices.add(new SenateBattleOption("pass", "leave", "Leave it", null, null, shown(card), 0, 0, Math.round(destinyNumber(card))), g -> {
        });
        ask(game, side, "pick", "Their next card is " + title(card) + ", destiny " + number(destinyNumber(card)), choices);
    }

    // ---- the battle

    protected void rollCall(SwccgGame game) {
        _table.setPhase("rollcall");
        _table.setTurn(null);
        _inBattle = true;
        note(game, "rollcall", null, "The roll is called.").with("line", _table.getScript().chair(_table, "rollCall", random(game)));
        for (Delegation side : List.of(_table.getProposer(), _table.getOther(_table.getProposer())))
            for (Senator senator : side.getFloor())
                if (_table.isWavering(side, senator))
                    crosses(game, side, senator, or(_table.getScript().torn(_table, _table.getMotion(), senator, random(game)), _table.getScript().speaker(_table, "cross", senator, random(game))));
        Delegation first = _table.getDelegations().get(0), second = _table.getDelegations().get(1);
        int mine = _table.politics(first), theirs = _table.politics(second);
        note(game, "note", mine == theirs ? null : mine > theirs ? first : second, mine == theirs ? "No majority: " + mine + " to " + theirs + "."
                : (mine > theirs ? first : second).getName() + " has a senate majority, " + Math.max(mine, theirs) + " to " + Math.min(mine, theirs) + ".").with("majority", true);
        if (_table.isTwist(Twist.RECOUNT) && mine != theirs)
            _table.setRecount(mine < theirs ? first : second);
        _table.setPhase("battle");
        battleBegins(game);
        banter(game);
        _todo.addFirst(g -> askForBattle(g, _table.getProposer(), 0));
    }

    /** One card or pass, in turn, until both have passed in a row. */
    protected void askForBattle(SwccgGame game, Delegation side, int passes) {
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

    protected void addBattleCards(SwccgGame game, Delegation side, Delegation other, Choices choices) {
        boolean canAdd = !_table.isLimited(side) && _table.battleDestinies(side) < SenateBattleTable.MOST_DESTINIES;
        for (PhysicalCard card : playable(game, side, When.BATTLE)) {
            Tactic tactic = tactic(card);
            switch (tactic) {
                case ACCUSATIONS:
                    addAccusations(side, other, card, choices);
                    break;
                case GO_BACK:
                    addTakeBack(side, card, choices);
                    if (canAdd)
                        for (Senator senator : _table.getLoyal(side))
                            addCard(choices, side, card, "_destiny", senator.getName() + " is politics 0, and you draw one more battle destiny.", senator, g -> {
                                senator.setSilenced();
                                addDestinyDraw(g, side);
                            });
                    break;
                case STAY_HERE:
                    for (Senator senator : _table.getLoyal(side)) {
                        Set<Agenda> agendas = senator.getPolitician().getAgendas();
                        if ((agendas.contains(Agenda.PEACE) || agendas.contains(Agenda.ORDER)) && !senator.isSilenced())
                            addCard(choices, side, card, "", "Draw destiny X: " + senator.getName() + " is politics +X, and attrition against you is X lower.", senator, g -> {
                                PhysicalCard destiny = drawDestiny(g, side);
                                int x = Math.round(destinyNumber(destiny));
                                senator.addChange(x);
                                side.addShelter(x);
                                note(g, "change", side, senator.getName() + " is politics +" + x + ", and attrition against " + side.getName() + " is " + x + " lower.").card(shown(destiny)).with("target", senator.getCardId()).with("value", x);
                            });
                    }
                    break;
                case WIPE_THEM_OUT:
                case BODYGUARD:
                    if (canAdd)
                        addCard(choices, side, card, "", tactic.getText(), null, g -> addDestinyDraw(g, side));
                    break;
                default:
                    break;
            }
        }
        if (_table.politics(side) + 12 > _table.politics(other))
            addPoliticalEffect(game, side, Tactic.DEFER, "2 more damage if you win this battle.", 0, choices, g -> {
                side.addToDamage(2);
                note(g, "change", side, "2 more damage if " + side.getName() + " wins.").with("value", 2);
            });
        Senator rune = _table.ready(side, Politician.RUNE_HAAKO);
        if (rune != null && _table.battleDestinies(other) > 0 && !_table.isTwist(Twist.NUMBERS_BANNED))
            addText(choices, side, rune, "Choose a number: if their next battle destiny is that number, it is 0.", 0, null, g -> askForNumber(g, side, other));
    }

    protected void addDestinyDraw(SwccgGame game, Delegation side) {
        side.addDestinyDraw();
        note(game, "change", side, side.getName() + " draws one more battle destiny.").with("value", 1);
    }

    protected void askForNumber(SwccgGame game, Delegation side, Delegation other) {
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
    protected void addPoliticalEffect(SwccgGame game, Delegation side, Tactic tactic, String detail, int target, Choices choices, Step effect) {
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

    protected void drawDestinies(SwccgGame game) {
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

    protected void drawBattleDestiny(SwccgGame game, Delegation side) {
        if (!banter(game))
            battleCry(game, side);
        newDestiny(game, side);
    }

    protected void newDestiny(SwccgGame game, Delegation side) {
        PhysicalCard card = drawDestiny(game, side);
        BattleDestiny drawn;
        Integer banned = side.getBannedDestiny();
        side.setBannedDestiny(null);
        if (card == null)
            drawn = new BattleDestiny(side, null, "No card", 0);
        else if (_table.isTwist(Twist.NUMBERS_BANNED))
            drawn = new BattleDestiny(side, card, Twist.NUMBERS_BANNED.getName(), SenateBattleTable.BANNED_NUMBER);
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
    protected void askAboutDestiny(SwccgGame game, Delegation side, int passes) {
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

    protected Step thenAskAgain(Step step) {
        return g -> {
            _todo.addFirst(h -> askAboutDestiny(h, _table.getDrawn().getSide(), 0));
            step.take(g);
        };
    }

    protected void addOwnDestiny(SwccgGame game, Delegation side, BattleDestiny drawn, Choices choices) {
        for (PhysicalCard card : playable(game, side, When.DRAWN))
            if (!_table.isTwist(Twist.NUMBERS_BANNED) && canDraw(game, side)) {
                SenateBattleOption option = cardOption(card, "", "Put the " + drawn.getValue() + " aside and draw another.", _table.cost(Tactic.REDRAW.getForce()), 0);
                choices.add(option, g -> {
                    _todo.addFirst(h -> askAboutDestiny(h, side, 0));
                    play(g, side, card, Tactic.REDRAW, option, h -> {
                        _todo.pollFirst(); // the new destiny brings its own question
                        newDestiny(h, side);
                    });
                });
            }
        Choices more = new Choices();
        addPoliticalEffect(game, side, Tactic.ADD, "Add 3 to your battle destiny.", 0, more, g -> changeDestiny(g, side, drawn, title(side, Tactic.ADD), 3));
        Senator taa = _table.ready(side, Politician.ORN_FREE_TAA);
        if (taa != null && hand(game, side).size() < SenateBattleTable.MOST_CARDS)
            addText(more, side, taa, "Take the card into hand. It still counts.", 0, null, g -> {
                g.getGameState().removeCardsFromZone(List.of(drawn.getCard()));
                put(g, drawn.getCard(), Zone.HAND);
                note(g, "took", side, "Orn Free Taa pockets " + title(drawn.getCard()) + ".").cards(List.of(shown(drawn.getCard())));
            });
        for (int i = 0; i < more.options.size(); i++)
            choices.add(more.options.get(i), thenAskAgain(more.steps.get(i)));
    }

    protected void addTheirDestiny(SwccgGame game, Delegation side, BattleDestiny drawn, Choices choices) {
        if (drawn.getValue() == 0)
            return;
        Choices more = new Choices();
        addPoliticalEffect(game, side, Tactic.SUBTRACT, "Subtract 3 from their battle destiny.", 0, more, g -> changeDestiny(g, side, drawn, title(side, Tactic.SUBTRACT), -3));
        int one = _table.cost(1), two = _table.cost(2);
        Senator senator = _table.ready(side, Politician.PALPATINE);
        if (senator != null && force(game, side) >= one)
            addText(more, side, senator, "Add their " + drawn.getValue() + " to your total.", one, null, g -> {
                side.addBonus(drawn.getValue());
                note(g, "change", side, side.getName() + " adds " + drawn.getValue() + " to the total.").with("value", drawn.getValue());
            });
        senator = _table.ready(side, Politician.VALORUM);
        if (senator != null && force(game, side) >= two)
            addText(more, side, senator, "Cancel their battle destiny.", two, null, g -> cancelDestiny(g, side, drawn, "Chancellor Valorum"));
        senator = _table.ready(side, Politician.LIANA_MERIAN);
        if (senator != null)
            addText(more, side, senator, "They must use 2 Force, or their battle destiny is 0.", 0, null, g -> askToPay(g, side, drawn));
        for (int i = 0; i < more.options.size(); i++)
            choices.add(more.options.get(i), thenAskAgain(more.steps.get(i)));
    }

    protected static String title(Delegation side, Tactic tactic) {
        for (EffectOnTable effect : side.getEffects())
            if (effect.getTactic() == tactic)
                return title(effect.getCard());
        return "Political Effect";
    }

    protected void askToPay(SwccgGame game, Delegation side, BattleDestiny drawn) {
        Delegation other = drawn.getSide();
        int cost = _table.cost(2);
        Choices choices = new Choices();
        if (force(game, other) >= cost)
            choices.add(new SenateBattleOption("pick", "pay", "Pay", "Your battle destiny stays " + drawn.getValue() + ".", use(cost), shown(drawn.getCard()), 0, 0, drawn.getValue()), g -> {
                payForce(g, other, cost);
                note(g, "note", other, other.getName() + " uses " + cost + " Force to keep the battle destiny.");
            });
        choices.add(SenateBattleOption.of("pass", "refuse", "Refuse", "Your battle destiny is 0."), g -> cancelDestiny(g, side, drawn, "Liana Merian"));
        ask(game, other, "response", "Liana Merian wants 2 Force for your battle destiny of " + drawn.getValue(), choices);
    }

    protected void changeDestiny(SwccgGame game, Delegation side, BattleDestiny drawn, String label, int change) {
        drawn.change(label, change);
        note(game, "change", side, "The battle destiny is " + drawn.getValue() + " now.").with("label", label).with("value", drawn.getValue()).with("destiny", true);
    }

    protected void cancelDestiny(SwccgGame game, Delegation side, BattleDestiny drawn, String label) {
        drawn.cancel(label);
        note(game, "cancelled", side, "The battle destiny is canceled.").card(shown(drawn.getCard())).with("label", label);
    }

    protected void settleDestiny(SwccgGame game, BattleDestiny drawn) {
        drawn.getSide().addDestiny(drawn.getValue());
        _table.setDrawn(null);
    }

    // ---- totals and damage

    protected void totals(SwccgGame game) {
        banter(game);
        Delegation first = _table.getProposer(), second = _table.getOther(first);
        int mine = _table.total(first), theirs = _table.total(second);
        Delegation winner = mine == theirs ? null : mine > theirs ? first : second, loser = winner == null ? null : _table.getOther(winner);
        int damage = Math.min(_table.mostDifference(), Math.abs(mine - theirs));
        Map<String, Integer> bonus = winner == null ? Map.of() : _table.damageBonus(winner);
        for (int each : bonus.values())
            damage += each;
        // both are counted before anybody is forfeited
        int attritionFirst = _table.attritionAgainst(first), attritionSecond = _table.attritionAgainst(second);
        first.setAttrition(attritionFirst);
        second.setAttrition(attritionSecond);
        if (loser != null)
            loser.setBattleDamage(damage);
        _table.setPhase("damage");
        int leading = _table.getDelegations().get(0) == first ? mine : theirs, trailing = _table.getDelegations().get(0) == first ? theirs : mine;
        SenateBattleEvent event = note(game, "totals", winner, leading + " to " + trailing + ": " + (winner == null ? "nobody wins the battle." : winner.getName() + " wins the battle, for " + damage + " battle damage."));
        event.with(_table.getDelegations().get(0).getSeat(), leading).with(_table.getDelegations().get(1).getSeat(), trailing).with("winner", winner != null ? winner.getSeat() : null).with("damage", damage).with("bonus", bonus);
        if (winner == null)
            _table.event(game, "tie", null).with("line", _table.getScript().chair(_table, "tie", random(game))).text("A tie.");
        if (attritionFirst + attritionSecond >= 8)
            chair(game, "attrition");
        Delegation begins = loser != null ? loser : first, follows = _table.getOther(begins);
        _todo.addFirst(g -> decide(g, winner));
        _todo.addFirst(g -> satisfy(g, follows, false));
        _todo.addFirst(g -> satisfy(g, begins, loser != null));
    }

    /** A side forfeits until attrition is satisfied and it takes the damage that is left. */
    protected void satisfy(SwccgGame game, Delegation side, boolean lost) {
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
                    null, shown(senator.getCard()), 0, senator.getCardId(), forfeit), g -> forfeit(g, side, senator, lost));
        }
        if (senators.isEmpty())
            addLeaving(game, side, damage, choices);
        if (senators.isEmpty() && !_table.stays(Tactic.LEAVING))
            for (PhysicalCard card : playable(game, side, When.DAMAGE))
                if (tactic(card) == Tactic.LEAVING)
                    addCard(choices, side, card, "", "Cancel the " + damage + " battle damage that is left.", null, g -> {
                        int canceled = side.getBattleDamage();
                        side.setBattleDamage(0);
                        note(g, "note", side, side.getName() + " leaves: " + canceled + " battle damage is canceled.").with("value", canceled);
                    });
        if (attrition == 0)
            choices.add(new SenateBattleOption("take", "take", "Take " + damage + " damage", "It is added to your score.", null, null, 0, 0, damage), g -> {
                side.setBattleDamage(0);
                side.addDamage(damage);
                note(g, "taken", side, side.getName() + " takes " + damage + " damage.").with("amount", damage);
            });
        ask(game, side, "forfeit", attrition > 0 ? "Attrition " + attrition + (damage > 0 ? " and battle damage " + damage : "") + ": forfeit a senator" : "Battle damage " + damage + ": forfeit a senator, or take it", choices);
    }

    protected boolean hasCopy(SwccgGame game, Delegation side, Senator senator) {
        for (PhysicalCard card : hand(game, side))
            if (politician(card) == senator.getPolitician())
                return true;
        return false;
    }

    protected void forfeit(SwccgGame game, Delegation side, Senator senator, boolean lost) {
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
        _todo.addFirst(g -> satisfy(g, side, lost));
        if (!lost)
            return;
        Choices choices = new Choices();
        for (PhysicalCard card : playable(game, side, When.DAMAGE))
            if (tactic(card) == Tactic.BRAIN_DEAD)
                addCard(choices, side, card, "", senator.getName() + " goes to your Used Pile" + (side.getBattleDamage() > 0 ? ", and " + Math.min(3, side.getBattleDamage()) + " damage is canceled." : "."), null, g -> {
                    g.getGameState().removeCardsFromZone(List.of(senator.getCard()));
                    put(g, senator.getCard(), Zone.USED_PILE);
                    int canceled = Math.min(3, side.getBattleDamage());
                    side.setBattleDamage(side.getBattleDamage() - 3);
                    note(g, "note", side, senator.getName() + " will be back" + (canceled > 0 ? ", and " + canceled + " damage is canceled." : ".")).with("value", canceled);
                });
        choices.add(SenateBattleOption.of("pass", "pass", "No", null), g -> {
        });
        ask(game, side, "response", senator.getName() + " has been forfeited", choices);
    }

    protected void decide(SwccgGame game, Delegation winner) {
        Motion motion = _table.getMotion();
        if (winner != null && _table.isTwist(Twist.FEEDING_TIME)) {
            Delegation loser = _table.getOther(winner);
            Senator eaten = null;
            for (Senator senator : _table.getForfeitable(loser))
                if (eaten == null || _table.politics(senator) < _table.politics(eaten))
                    eaten = senator;
            if (eaten != null) {
                int cardId = eaten.getCardId();
                ShownCard shown = shown(eaten.getCard());
                loser.leave(eaten);
                game.getGameState().removeCardsFromZone(List.of(eaten.getCard()));
                put(game, eaten.getCard(), Zone.LOST_PILE);
                note(game, "eaten", loser, eaten.getName() + " is eaten.").card(shown).with("actor", cardId);
            }
        }
        if (winner != null)
            winner.wonBattle();
        boolean carried = winner != null && winner.getPosition() == Position.FOR;
        Senator speaker = winner == null ? null : speaker(winner, game);
        String line = speaker == null ? null : _table.getScript().closing(_table, motion, winner.getPosition(), speaker.getPolitician(), random(game));
        Delegation first = _table.getDelegations().get(0), second = _table.getDelegations().get(1);
        note(game, "result", winner, "The motion is " + (carried ? "carried" : "defeated") + ". Damage: " + first.getName() + " " + first.getDamage() + ", " + second.getName() + " " + second.getDamage() + ".")
                .with("carried", carried).with("winner", winner != null ? winner.getSeat() : null).with("headline", _table.getScript().headline(motion, carried)).with("line", line).with("actor", speaker != null ? speaker.getCardId() : null)
                .card(new ShownCard(0, motion.getBlueprintId(), motion.getTitle(), null));
        _inBattle = false;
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

    protected void leaves(SwccgGame game, Delegation side, Senator senator, Zone zone) {
        int cardId = senator.getCardId();
        side.leave(senator);
        game.getGameState().removeCardsFromZone(List.of(senator.getCard()));
        put(game, senator.getCard(), zone);
        String where = zone == Zone.HAND ? "hand" : zone == Zone.LOST_PILE ? "lost" : "used";
        note(game, "leave", side, senator.getName() + (zone == Zone.HAND ? " goes back to hand." : " leaves the Senate.")).with("actor", cardId).with("where", where);
    }

    // ---- playing cards, and canceling them

    /** The cards in hand that can be played now, one of each. */
    protected List<PhysicalCard> playable(SwccgGame game, Delegation side, When when) {
        List<PhysicalCard> cards = new ArrayList<>();
        Set<String> found = new HashSet<>();
        for (PhysicalCard card : hand(game, side)) {
            Tactic tactic = tactic(card);
            if (tactic != null && _table.isFor(tactic, when) && _table.cost(_table.forceFor(tactic)) <= force(game, side) && !isSilencedByFilibuster(tactic) && side.barredAsUnique(card) == null && found.add(card.getBlueprintId(true)))
                cards.add(card);
        }
        return cards;
    }

    protected boolean isSilencedByFilibuster(Tactic tactic) {
        return _inBattle && tactic.isInterrupt() && _table.isTwist(Twist.FILIBUSTER);
    }

    protected SenateBattleOption cardOption(PhysicalCard card, String use, String detail, int cost, int target) {
        return new SenateBattleOption("card", tactic(card).getAction() + use, title(card), detail, use(cost), shown(card), 0, target, null);
    }

    protected void addCard(Choices choices, Delegation side, PhysicalCard card, String use, String detail, Object target, Step effect) {
        int about = target instanceof Senator ? ((Senator) target).getCardId() : target instanceof PhysicalCard ? ((PhysicalCard) target).getCardId() : 0;
        SenateBattleOption option = cardOption(card, use, detail, _table.cost(_table.forceFor(tactic(card))), about);
        choices.add(option, g -> play(g, side, card, tactic(card), option, effect));
    }

    protected void play(SwccgGame game, Delegation side, PhysicalCard card, Tactic tactic, SenateBattleOption option, Step effect) {
        if (_table.stays(tactic)) {
            payForce(game, side, _table.cost(_table.forceFor(tactic)));
            game.getGameState().removeCardsFromZone(List.of(card));
            game.getGameState().addCardToZone(card, Zone.SIDE_OF_TABLE, side.getSeat());
            side.addEffect(new EffectOnTable(card, tactic));
            game.getGameState().sendMessage(side.getSeat() + " deploys " + GameUtils.getCardLink(card));
            _table.event(game, "effect", side).card(shown(card)).text(title(card) + ": " + _table.textOf(tactic, card.getBlueprintId(true)));
            return;
        }
        ShownCard played = shown(card);
        putAway(game, side, card, tactic, _table.cost(_table.forceFor(tactic)), option.target());
        played(game, card, tactic, option.action());
        if (tactic.isInterrupt() && !isImmuneToSense(option.action()))
            _todo.addFirst(g -> askForSense(g, _table.getOther(side), played, option, effect));
        else
            _todo.addFirst(effect);
    }

    protected void putAway(SwccgGame game, Delegation side, PhysicalCard card, Tactic tactic, int cost, int target) {
        ShownCard played = shown(card);
        payForce(game, side, cost);
        game.getGameState().removeCardsFromZone(List.of(card));
        if (tactic == Tactic.LEAVING)
            game.getGameState().addCardToZone(card, Zone.OUT_OF_PLAY, side.getSeat());
        else
            put(game, card, Zone.USED_PILE);
        side.sees(card);
        if (tactic.isInterrupt())
            side.plays(card);
        game.getGameState().sendMessage(side.getSeat() + " plays " + GameUtils.getCardLink(card));
        _table.event(game, "card", side).card(played).with("amount", cost).with("target", target == 0 ? null : target).text(side.getName() + " plays " + played.title() + (played.title().endsWith("!") ? "" : "."));
    }

    protected void askForSense(SwccgGame game, Delegation side, ShownCard played, SenateBattleOption option, Step effect) {
        Choices choices = new Choices();
        for (PhysicalCard card : playable(game, side, When.RESPONSE))
            if (canDraw(game, side))
                choices.add(new SenateBattleOption("card", Tactic.SENSE.getAction(), title(card), "Cancels it if you draw a destiny of less than " + _table.bestAbility(side) + ".", use(_table.cost(Tactic.SENSE.getForce())), shown(card), 0, 0, null), g -> {
                    putAway(g, side, card, Tactic.SENSE, _table.cost(Tactic.SENSE.getForce()), 0);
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

    // ---- what a game by the printed rules does otherwise (PrintedSenateBattleProcess)

    /** An Interrupt has been played and is in the Used Pile. */
    protected void played(SwccgGame game, PhysicalCard card, Tactic tactic, String action) {
    }

    protected boolean isImmuneToSense(String action) {
        return false;
    }

    /** A battle destiny has just been drawn. */
    protected void drawn(BattleDestiny drawn) {
    }

    /** Whether a politician can be placed on a Political Effect. */
    protected boolean canBePlaced(Politician politician) {
        return true;
    }

    /** Whether forfeiting a senator satisfies attrition. */
    protected boolean paysAttrition(Delegation side, Senator senator) {
        return true;
    }

    /** What can be done about battle damage when nobody is left to forfeit. */
    protected void addLeaving(SwccgGame game, Delegation side, int damage, Choices choices) {
    }

    protected void battleBegins(SwccgGame game) {
    }

    // ---- what is said

    /** The next exchange about the motion: one for it speaks, one against it answers. */
    protected boolean banter(SwccgGame game) {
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

    protected void battleCry(SwccgGame game, Delegation side) {
        Senator speaker = speaker(side, game);
        if (speaker != null)
            say(game, side, speaker, _table.getScript().speaker(_table, "battle", speaker, random(game)));
    }

    /** Somebody who stands with this side now, if possible not the one who spoke last for it. */
    protected Senator speaker(Delegation side, SwccgGame game) {
        List<Senator> supporters = _table.getSupporters(side);
        if (supporters.size() > 1)
            supporters.remove(_lastSpeaker);
        if (supporters.isEmpty())
            return null;
        _lastSpeaker = supporters.get(random(game).nextInt(supporters.size()));
        return _lastSpeaker;
    }

    protected void leaderSays(SwccgGame game, Delegation side, String event) {
        say(game, side, side.getLeaderOnFloor(), _table.getScript().leader(_table, event, side, random(game)));
    }

    protected void say(SwccgGame game, Delegation side, Senator speaker, String line) {
        if (line != null)
            note(game, "say", side, speaker.getName() + ": \u201c" + line + "\u201d").with("actor", speaker.getCardId()).with("line", line);
    }

    protected void chair(SwccgGame game, String event) {
        String line = _table.getScript().chair(_table, event, random(game));
        if (line != null)
            note(game, "chair", null, "The Chair: \u201c" + line + "\u201d").with("line", line);
    }

    protected static String or(String line, String otherwise) {
        return line != null ? line : otherwise;
    }

    // ---- questions, cards and numbers

    protected void ask(SwccgGame game, Delegation side, String about, String text, Choices choices) {
        ask(game, side, about, text, choices, false);
    }

    /** Asks, unless there is only one answer; then that is it. */
    protected void ask(SwccgGame game, Delegation side, String about, String text, Choices choices, boolean always) {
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
    protected SenateBattleEvent note(SwccgGame game, String type, Delegation side, String text) {
        game.getGameState().sendMessage(text);
        return _table.event(game, type, side).text(text);
    }

    protected static Random random(SwccgGame game) {
        return game.getGameState().getRandom();
    }

    protected int activate(SwccgGame game, Delegation side, int amount) {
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

    protected void draw(SwccgGame game, Delegation side, int cards) {
        List<ShownCard> shown = new ArrayList<>();
        for (int i = 0; i < cards && hand(game, side).size() < SenateBattleTable.MOST_CARDS; i++) {
            PhysicalCard card = drawIntoHand(game, side);
            if (card != null)
                shown.add(shown(card));
        }
        if (!shown.isEmpty())
            note(game, "draw", side, side.getName() + " draws " + (shown.size() == 1 ? "a card." : shown.size() + " cards.")).cards(shown).onlyForSeat();
    }

    protected PhysicalCard drawIntoHand(SwccgGame game, Delegation side) {
        PhysicalCard card = takeTopOfReserve(game, side);
        if (card != null) {
            put(game, card, Zone.HAND);
            side.sees(card);
        }
        return card;
    }

    protected PhysicalCard drawDestiny(SwccgGame game, Delegation side) {
        PhysicalCard card = takeTopOfReserve(game, side);
        if (card != null) {
            for (Delegation each : _table.getDelegations())
                each.sees(card);
            put(game, card, Zone.USED_PILE);
            game.getGameState().sendMessage(side.getSeat() + " draws destiny " + GameUtils.getCardLink(card) + ": " + number(destinyNumber(card)));
        }
        return card;
    }

    protected static void payForce(SwccgGame game, Delegation side, int amount) {
        for (int i = 0; i < amount && force(game, side) > 0; i++) {
            PhysicalCard card = game.getGameState().getTopOfForcePile(side.getSeat());
            game.getGameState().removeCardsFromZone(List.of(card));
            put(game, card, Zone.USED_PILE);
        }
    }

    protected static boolean canDraw(SwccgGame game, Delegation side) {
        return !game.getGameState().getReserveDeck(side.getSeat()).isEmpty() || !game.getGameState().getUsedPile(side.getSeat()).isEmpty();
    }

    /** The top card of the Reserve Deck, taken off it; the Used Pile goes under it when it is empty. */
    protected static PhysicalCard takeTopOfReserve(SwccgGame game, Delegation side) {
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
    protected static void put(SwccgGame game, PhysicalCard card, Zone zone) {
        if (zone == Zone.HAND)
            game.getGameState().addCardToZone(card, zone, card.getOwner());
        else
            game.getGameState().addCardToTopOfZone(card, zone, card.getOwner());
    }

    protected static List<PhysicalCard> hand(SwccgGame game, Delegation side) {
        return new ArrayList<>(game.getGameState().getHand(side.getSeat()));
    }

    protected static int force(SwccgGame game, Delegation side) {
        return game.getGameState().getForcePile(side.getSeat()).size();
    }

    protected static Politician politician(PhysicalCard card) {
        return Politician.forBlueprint(card.getBlueprintId(true));
    }

    protected static Tactic tactic(PhysicalCard card) {
        return Tactic.forBlueprint(card.getBlueprintId(true));
    }

    protected static String title(PhysicalCard card) {
        return card.getBlueprint().getTitle();
    }

    public static float destinyNumber(PhysicalCard card) {
        Float destiny = card == null ? null : card.getBlueprint().getDestiny();
        return destiny != null ? destiny : 0;
    }

    protected static ShownCard shown(PhysicalCard card) {
        return card == null ? null : new ShownCard(card.getCardId(), card.getBlueprintId(true), title(card), card.getBlueprint().getDestiny());
    }

    protected static String use(int force) {
        return force == 0 ? null : "Use " + force + " Force";
    }

    protected static String number(float value) {
        return value == Math.rint(value) ? String.valueOf((int) value) : String.valueOf(value);
    }

    protected static String possessive(String name) {
        return name + (name.endsWith("s") ? "'" : "'s");
    }
}
