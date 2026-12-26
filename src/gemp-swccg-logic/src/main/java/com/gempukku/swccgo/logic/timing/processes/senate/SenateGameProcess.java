package com.gempukku.swccgo.logic.timing.processes.senate;

import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.GameUtils;
import com.gempukku.swccgo.logic.decisions.IntegerAwaitingDecision;
import com.gempukku.swccgo.logic.decisions.MultipleChoiceAwaitingDecision;
import com.gempukku.swccgo.logic.senate.Delegate;
import com.gempukku.swccgo.logic.senate.Delegation;
import com.gempukku.swccgo.logic.senate.HouseRule;
import com.gempukku.swccgo.logic.senate.Law;
import com.gempukku.swccgo.logic.senate.LeaderAbility;
import com.gempukku.swccgo.logic.senate.Motion;
import com.gempukku.swccgo.logic.senate.Perk;
import com.gempukku.swccgo.logic.senate.Politician;
import com.gempukku.swccgo.logic.senate.SenateOption;
import com.gempukku.swccgo.logic.senate.SenateScript;
import com.gempukku.swccgo.logic.senate.SenateTable;
import com.gempukku.swccgo.logic.senate.ShownCard;
import com.gempukku.swccgo.logic.senate.Tactic;
import com.gempukku.swccgo.logic.senate.Tactic.When;
import com.gempukku.swccgo.logic.senate.Tone;
import com.gempukku.swccgo.logic.stakes.Stakes;
import com.gempukku.swccgo.logic.timing.processes.GameProcess;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.function.IntConsumer;

/**
 * The whole of a Senate debate, in place of the starting effects, starting locations and turns of a normal game. See
 * {@link SenateTable} for the rules.
 *
 * <p>Each call to {@link #process} does one step and returns; the game answers any question the step asked before it
 * calls the next one. A step that needs more than one question puts its later parts in front of what is still to do.</p>
 */
public class SenateGameProcess implements GameProcess {
    /** Turns on one motion; nobody gets there, but a debate always ends. */
    private static final int MOST_TURNS = 60;
    /** A question about one's own delegates, in which more politics are better. */
    public static final String SPEAKS_AGAIN = "Who speaks again?";

    private interface Step {
        void take(SwccgGame game);
    }

    /** The speech being made. */
    private static final class Speech {
        final Delegation side;
        final Delegate speaker;
        final Tone tone;
        boolean discredited;
        int heckled;
        int objection;
        PhysicalCard destiny;
        boolean dropped;

        Speech(Delegation side, Delegate speaker, Tone tone) {
            this.side = side;
            this.speaker = speaker;
            this.tone = tone;
        }
    }

    private final SenateTable _table;
    private final Deque<Step> _todo = new ArrayDeque<>();
    /** The motions each side has not proposed yet, in the order they will be offered. */
    private final Map<Delegation, List<Motion>> _dockets = new HashMap<>();
    private final Map<Motion, PhysicalCard> _motionCards = new HashMap<>();
    private PhysicalCard _motionCard;
    private int _turns;
    private boolean _warned;
    private boolean _boiled;

    public SenateGameProcess(SenateTable table) {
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

    private void setUp(SwccgGame game) {
        GameState gameState = game.getGameState();
        for (Delegation side : _table.getDelegations()) {
            String seat = side.getSeat();
            List<Motion> docket = new ArrayList<>(Motion.of(side.getSide()));
            Collections.shuffle(docket, random(game));
            _dockets.put(side, docket);
            PhysicalCard leader = null;
            for (PhysicalCard card : new ArrayList<>(gameState.getReserveDeck(seat))) {
                String id = card.getBlueprintId(true);
                Motion motion = docket.stream().filter(m -> m.getBlueprintId().equals(id)).findFirst().orElse(null);
                if (motion != null && !_motionCards.containsKey(motion)) {
                    _motionCards.put(motion, card);
                    gameState.removeCardsFromZone(List.of(card));
                    gameState.addCardToZone(card, Zone.OUTSIDE_OF_DECK, seat);
                } else if (leader == null && id.equals(side.getLeader().getBlueprintId()))
                    leader = card;
            }
            if (leader == null)
                throw new IllegalStateException("The deck of " + seat + " needs its leader");
            gameState.removeCardsFromZone(List.of(leader));
            gameState.addCardToZone(leader, Zone.SIDE_OF_TABLE, seat);
            side.join(new Delegate(leader, side.getLeader(), true));
            gameState.shuffleReserveDeck(seat);
        }
        Delegation first = _table.getDelegations().get(0), second = _table.getDelegations().get(1);
        gameState.sendMessage(GameUtils.getCardLink(first.getLeaderOnFloor().getCard()) + " against " + GameUtils.getCardLink(second.getLeaderOnFloor().getCard())
                + ". The first to have " + _table.getTarget() + " motions go their way wins.");
        for (Delegation side : _table.getDelegations()) {
            for (int i = 0; i < SenateTable.STARTING_FORCE; i++)
                activate(game, side);
            for (int i = 0; i < SenateTable.STARTING_CARDS + (side.has(LeaderAbility.LAST_HOPE) ? 1 : 0); i++)
                drawIntoHand(game, side);
        }
        _todo.add(this::askForBet);
        _todo.add(this::open);
    }

    /** In a match for credits, the player bets before the session opens. */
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
        chair(game, "opening");
        for (Delegation side : _table.getDelegations())
            remark(game, "start", side, side.getLeaderOnFloor());
        List<ShownCard> shown = new ArrayList<>();
        float[] drawn = new float[2];
        for (int i = 0; i < 2; i++) {
            Delegation side = _table.getDelegations().get(i);
            PhysicalCard card = takeTopOfReserve(game, side);
            drawn[i] = destinyNumber(card);
            shown.add(shown(card));
            put(game, card, Zone.USED_PILE);
            side.sees(card);
            game.getGameState().sendMessage(side.getSeat() + " draws " + GameUtils.getCardLink(card) + " for the first motion: " + number(drawn[i]));
        }
        int first = drawn[0] == drawn[1] ? random(game).nextInt(2) : drawn[0] > drawn[1] ? 0 : 1;
        Delegation proposer = _table.getDelegations().get(first);
        _table.event(game, "initiative", proposer).cards(shown).text(number(drawn[0]) + " to " + number(drawn[1]) + ": " + proposer.getName() + " proposes the first motion.");
        _todo.add(g -> startMotion(g, proposer));
    }

    // ---- a motion

    private void startMotion(SwccgGame game, Delegation proposer) {
        _table.nextMotion(proposer);
        _table.setPhase("propose");
        _turns = 0;
        _table.setYields(0);
        _warned = false;
        _boiled = false;
        _motionCard = null;
        _table.event(game, "session", proposer).text("Motion " + _table.getNumber() + ".");
        for (Delegation side : _table.getDelegations()) {
            game.getGameState().recirculate(side.getSeat());
            int force = Math.max(0, SenateTable.FORCE_EACH_MOTION + (side.has(LeaderAbility.BUY) ? 1 : 0) + side.count(Law.FUNDS) - _table.getOther(side).count(Law.TAX));
            for (int i = 0; i < force; i++)
                activate(game, side);
            draw(game, side, SenateTable.CARDS_EACH_MOTION + side.count(Law.STAFF));
            if (side.count(Law.INTELLIGENCE) > 0) {
                List<PhysicalCard> reserve = game.getGameState().getReserveDeck(side.getSeat());
                List<ShownCard> shown = new ArrayList<>();
                for (PhysicalCard card : reserve.subList(0, Math.min(4 * side.count(Law.INTELLIGENCE), reserve.size()))) {
                    side.sees(card);
                    shown.add(shown(card));
                }
                note(game, "look", side, side.getName() + " looks at the top " + shown.size() + " cards of the Reserve Deck.").cards(shown).onlyForSeat();
            }
        }
        List<Motion> docket = _dockets.get(proposer);
        List<Motion> offered = new ArrayList<>(docket.subList(0, Math.min(SenateTable.CHOICE_OF_MOTIONS, docket.size())));
        List<SenateOption> options = new ArrayList<>();
        for (Motion motion : offered) {
            String detail = motion.getResolution() + " Agenda: " + motion.getAgenda().getHumanReadable().toLowerCase(Locale.ROOT) + ". Patience: " + motion.getPatience() + "."
                    + (motion.getRule() == HouseRule.NONE ? "" : " " + motion.getRule().getName() + ": " + motion.getRule().getText()) + " If carried: " + motion.getLaw().getText();
            options.add(new SenateOption("motion", "motion", motion.getTitle(), detail, null, new ShownCard(0, motion.getBlueprintId(), motion.getTitle(), null), 0, 0, motion.ordinal()));
        }
        ask(game, proposer, "propose", "Propose a motion", options, index -> _todo.addFirst(g -> propose(g, proposer, offered.get(index))));
    }

    private void propose(SwccgGame game, Delegation proposer, Motion motion) {
        _dockets.get(proposer).remove(motion);
        _table.setMotion(motion);
        _table.setPhase("debate");
        _motionCard = _motionCards.get(motion);
        if (_motionCard != null) {
            game.getGameState().removeCardsFromZone(List.of(_motionCard));
            game.getGameState().addCardToZone(_motionCard, Zone.SIDE_OF_TABLE, proposer.getSeat());
        }
        game.getGameState().sendMessage(proposer.getSeat() + " proposes " + (_motionCard != null ? GameUtils.getCardLink(_motionCard) : motion.getTitle()) + ": " + motion.getResolution());
        _table.event(game, "motion", proposer).card(new ShownCard(_motionCard != null ? _motionCard.getCardId() : 0, motion.getBlueprintId(), motion.getTitle(), null))
                .with("resolution", motion.getResolution()).text(proposer.getName() + " moves: " + motion.getResolution());
        remark(game, "propose", proposer, proposer.getLeaderOnFloor());
        if (_table.getOther(proposer).has(LeaderAbility.DELAY)) {
            proposer.addNextBonus(-1);
            note(game, "ability", _table.getOther(proposer), _table.getOther(proposer).getName() + " demands a commission first: " + possessive(proposer.getName()) + " first speech is worth 1 less.");
        }
        if (proposer.has(LeaderAbility.DELAY)) {
            _table.getOther(proposer).addNextBonus(-1);
            note(game, "ability", proposer, proposer.getName() + " demands a commission first: " + possessive(_table.getOther(proposer).getName()) + " first speech is worth 1 less.");
        }
        _table.setTurn(proposer);
        _todo.addFirst(this::askForTurn);
    }

    // ---- a turn in the debate

    /** The side whose turn it is plays cards and calls delegates as it likes, until one speaks or it yields. */
    private void askForTurn(SwccgGame game) {
        _table.setPhase("debate");
        Delegation side = _table.getTurn(), other = _table.getOther(side);
        if (_table.getYields() >= 2 || _turns >= MOST_TURNS) {
            _todo.addFirst(this::vote);
            return;
        }
        int force = force(game, side);
        List<SenateOption> options = new ArrayList<>();
        List<Step> steps = new ArrayList<>();
        for (Delegate speaker : side.getFloor())
            if (speaker.canSpeak())
                addSpeeches(side, other, speaker, options, steps);
        int speeches = options.size();
        if (side.getFloor().size() < SenateTable.SEATS)
            for (PhysicalCard card : hand(game, side)) {
                Politician politician = Politician.forBlueprint(card.getBlueprintId(true));
                if (politician == null || side.hasOnFloor(politician) || _table.costToJoin(side, politician) > force)
                    continue;
                int cost = _table.costToJoin(side, politician);
                options.add(new SenateOption("join", "join", "Call " + politician.getName(), "Politics " + politician.getPolitics() + ". " + politician.getPerk().getText(), use(cost), shown(card), 0, 0, null));
                steps.add(g -> {
                    _todo.addFirst(this::askForTurn);
                    join(g, side, card, politician);
                });
            }
        Set<String> offered = new HashSet<>();
        for (PhysicalCard card : hand(game, side)) {
            Tactic tactic = tactic(card);
            if (tactic != null && tactic.isFor(When.TURN) && tactic.getForce() <= force && offered.add(card.getBlueprintId(true)) && isUseful(game, side, tactic))
                addCard(options, steps, card, tactic, g -> {
                    _todo.addFirst(this::askForTurn);
                    play(g, side, card, tactic, h -> playedInTurn(h, side, tactic));
                });
        }
        addAbilities(game, side, options, steps);
        if (force >= 1 && hand(game, side).size() < SenateTable.MOST_CARDS && game.getGameState().getReserveDeckSize(side.getSeat()) > 0) {
            options.add(new SenateOption("ability", "draw", "Confer", "Draw a card.", use(1), null, 0, 0, null));
            steps.add(g -> {
                _todo.addFirst(this::askForTurn);
                payForce(g, side, 1);
                draw(g, side, 1);
            });
        }
        // Whoever has nothing left to say, and nothing that would let somebody speak, yields
        if (options.isEmpty() || (speeches == 0 && _table.getYields() == 1 && options.stream().allMatch(o -> o.action().equals("draw")))) {
            yields(game, side);
            return;
        }
        String standing = other.getVotes() == 0 && side.getVotes() == 0 ? "You have the floor" : side.getVotes() > other.getVotes() ? "You lead " + side.getVotes() + " to " + other.getVotes()
                : side.getVotes() == other.getVotes() ? "It stands " + side.getVotes() + " to " + other.getVotes() : "You are behind, " + side.getVotes() + " to " + other.getVotes();
        options.add(SenateOption.of("yield", "yield", "Yield", _table.getYields() == 1 ? "They have yielded too: the vote is called." : "If they yield too, the vote is called."));
        ask(game, side, "turn", standing, options, index -> _todo.addFirst(index < steps.size() ? steps.get(index) : g -> yields(g, side)));
    }

    private void addSpeeches(Delegation side, Delegation other, Delegate speaker, List<SenateOption> options, List<Step> steps) {
        int room = _table.getPatience() - _table.getRancor();
        int actor = speaker.getCard().getCardId();
        int rancor = _table.caseRancor(side, speaker);
        if (rancor < room) {
            options.add(new SenateOption("speech", "case", speaker.getName() + ": make the case", _table.speechValue(side, speaker, Tone.CASE) + " votes. "
                    + (rancor == 0 ? "No rancor." : "Rancor " + signed(rancor) + "."), null, shown(speaker.getCard()), actor, 0, _table.speechValue(side, speaker, Tone.CASE)));
            steps.add(g -> speak(g, new Speech(side, speaker, Tone.CASE)));
        }
        if (!side.isHushed() && !(speaker.isLeader() && side.has(LeaderAbility.CHAIR)) && 1 + side.getNextRancor() < room) {
            options.add(new SenateOption("speech", "thunder", speaker.getName() + ": thunder", _table.speechValue(side, speaker, Tone.THUNDER) + " votes and a destiny. The rancor rises by the destiny"
                    + (side.getNextRancor() > 0 ? " and " + side.getNextRancor() : "") + ".", null, shown(speaker.getCard()), actor, 0, _table.speechValue(side, speaker, Tone.THUNDER)));
            steps.add(g -> speak(g, new Speech(side, speaker, Tone.THUNDER)));
        }
        if (SenateTable.ACCUSATION_RANCOR + side.getNextRancor() < room)
            for (Delegate accused : other.getFloor())
                if (!accused.isShamed() && !accused.has(Perk.IMMUNE)) {
                    int needs = _table.accusationNeed(other, accused) - _table.accusationStrength(side, speaker, accused);
                    options.add(new SenateOption("speech", "accuse", speaker.getName() + ": accuse " + accused.getName(), "Needs a destiny of more than " + Math.max(0, needs) + ", or "
                            + Math.max(0, needs + SenateTable.COMEBACK) + " against a good comeback. Then you take " + SenateTable.SHAME + " votes from them and " + accused.getName() + " is silenced. Rancor +"
                            + (SenateTable.ACCUSATION_RANCOR + side.getNextRancor()) + ".", null, shown(speaker.getCard()), actor, accused.getCard().getCardId(), needs));
                    steps.add(g -> accuse(g, side, speaker, accused));
                }
    }

    private void addAbilities(SwccgGame game, Delegation side, List<SenateOption> options, List<Step> steps) {
        if (side.isAbilityUsed())
            return;
        ShownCard leader = shown(side.getLeaderOnFloor().getCard());
        if (side.has(LeaderAbility.STIR)) {
            if (_table.getRancor() + 2 < _table.getPatience()) {
                options.add(new SenateOption("ability", "stir", "Stir them up", "The rancor rises by 2. Once each motion.", null, leader, 0, 0, null));
                steps.add(g -> stir(g, side, 2));
            }
            if (_table.getRancor() > 0) {
                options.add(new SenateOption("ability", "soothe", "Soothe them", "The rancor falls by 2. Once each motion.", null, leader, 0, 0, null));
                steps.add(g -> stir(g, side, -2));
            }
        }
        if (side.has(LeaderAbility.BUY))
            for (int force = 1; force <= Math.min(3, force(game, side)); force++) {
                int amount = force;
                options.add(new SenateOption("ability", "buy" + amount, "Buy " + 2 * amount + " votes", "An envelope changes hands. Once each motion.", use(amount), leader, 0, 0, null));
                steps.add(g -> {
                    side.setAbilityUsed();
                    _todo.addFirst(this::askForTurn);
                    payForce(g, side, amount);
                    addVotes(side, 2 * amount);
                    note(g, "ability", side, side.getName() + " buys " + 2 * amount + " votes.").card(leader).with("value", 2 * amount);
                });
            }
    }

    private void stir(SwccgGame game, Delegation side, int change) {
        side.setAbilityUsed();
        _todo.addFirst(this::askForTurn);
        _table.setRancor(_table.getRancor() + change);
        note(game, "ability", side, side.getName() + (change > 0 ? " drops a word in the right ear: the rancor rises by 2." : " smiles at everybody: the rancor falls by 2.")).card(shown(side.getLeaderOnFloor().getCard()));
        mood(game);
    }

    private void yields(SwccgGame game, Delegation side) {
        _table.setYields(_table.getYields() + 1);
        _table.event(game, "yield", side).text(side.getName() + (_table.getYields() == 1 ? " yields." : " yields too."));
        game.getGameState().sendMessage(side.getSeat() + " yields");
        nextTurn();
    }

    private void nextTurn() {
        _turns++;
        _table.setTurn(_table.getOther(_table.getTurn()));
        _todo.addFirst(this::askForTurn);
    }

    private void join(SwccgGame game, Delegation side, PhysicalCard card, Politician politician) {
        int cost = _table.costToJoin(side, politician);
        payForce(game, side, cost);
        game.getGameState().removeCardsFromZone(List.of(card));
        game.getGameState().addCardToZone(card, Zone.SIDE_OF_TABLE, side.getSeat());
        side.sees(card);
        Delegate delegate = new Delegate(card, politician, false);
        side.join(delegate);
        note(game, "join", side, politician.getName() + " joins " + side.getName() + ".").card(shown(card)).with("amount", cost).with("actor", card.getCardId());
        remark(game, "join", side, delegate);
        if (delegate.has(Perk.CLERK))
            draw(game, side, 1);
        if (delegate.has(Perk.GAVEL) && _table.getRancor() > 0) {
            _table.setRancor(_table.getRancor() - 3);
            note(game, "calm", side, politician.getName() + " calls for order: the rancor falls to " + _table.getRancor() + ".");
        }
    }

    // ---- making the case, and thunder

    private void speak(SwccgGame game, Speech speech) {
        Delegation side = speech.side;
        _table.setYields(0);
        _table.setPhase("speech");
        speech.speaker.setSpoken(true);
        String line = _table.getScript().speech(_table, speech.speaker, speech.tone, random(game));
        note(game, "speech", side, speech.speaker.getName() + (speech.tone == Tone.CASE ? " makes the case" : " thunders") + (line == null ? "." : ": \u201c" + line + "\u201d"))
                .with("actor", speech.speaker.getCard().getCardId()).with("tone", speech.tone.getId()).with("line", line).with("value", _table.speechValue(side, speech.speaker, speech.tone));
        _todo.addFirst(g -> endSpeech(g, speech));
        if (speech.tone == Tone.THUNDER)
            _todo.addFirst(g -> drawForThunder(g, speech));
        _todo.addFirst(g -> askForAnswer(g, _table.getOther(side), speech));
    }

    /** What the other side has against the speech. */
    private void askForAnswer(SwccgGame game, Delegation side, Speech speech) {
        List<SenateOption> options = new ArrayList<>();
        List<Step> steps = new ArrayList<>();
        Step again = g -> askForAnswer(g, side, speech);
        if (!_table.isRule(HouseRule.CLOSED)) {
            Set<String> offered = new HashSet<>();
            for (PhysicalCard card : hand(game, side)) {
                Tactic tactic = tactic(card);
                if (tactic == null || !tactic.isFor(When.SPEECH) || tactic.getForce() > force(game, side) || !offered.add(card.getBlueprintId(true)))
                    continue;
                boolean heckle = tactic == Tactic.ARE_YOU_BRAIN_DEAD || tactic == Tactic.KILL_THEM_IMMEDIATELY;
                if (heckle ? _table.getRancor() + 2 >= _table.getPatience() : speech.discredited)
                    continue;
                addCard(options, steps, card, tactic, g -> {
                    _todo.addFirst(again);
                    play(g, side, card, tactic, h -> {
                        if (heckle)
                            heckle(h, side, speech);
                        else {
                            speech.discredited = true;
                            note(h, "answer", side, possessive(speech.speaker.getName()) + " politics count for nothing in this speech.");
                        }
                    });
                });
            }
        }
        if (side.has(LeaderAbility.OBJECTION) && !side.isAbilityUsed() && speech.tone == Tone.THUNDER) {
            options.add(new SenateOption("ability", "object", "Object!", "They use 1 Force, or the speech is worth 2 less. Once each motion.", null, shown(side.getLeaderOnFloor().getCard()), 0, 0, null));
            steps.add(g -> {
                side.setAbilityUsed();
                _todo.addFirst(again);
                note(g, "ability", side, side.getName() + " objects to everything.").card(shown(side.getLeaderOnFloor().getCard()));
                _todo.addFirst(h -> overrule(h, side, speech));
            });
        }
        if (options.isEmpty())
            return;
        options.add(SenateOption.of("pass", "pass", "Let them speak", null));
        ask(game, side, "speech", speech.speaker.getName() + (speech.tone == Tone.CASE ? " makes the case, for " : " thunders, for ") + worth(speech) + (speech.tone == Tone.CASE ? " votes" : " votes and a destiny"), options, index -> {
            if (index < steps.size())
                _todo.addFirst(steps.get(index));
        });
    }

    /** They use 1 Force, or the speech is worth less. */
    private void overrule(SwccgGame game, Delegation objector, Speech speech) {
        Delegation side = speech.side;
        Step sustained = g -> {
            speech.objection = 2;
            note(g, "answer", objector, "The objection stands: 2 votes less.");
        };
        if (force(game, side) < 1) {
            _todo.addFirst(sustained);
            return;
        }
        ask(game, side, "pick", objector.getName() + " objects", List.of(
                new SenateOption("pick", "pay", "Overrule it", "The speech counts in full.", use(1), null, 0, 0, null),
                SenateOption.of("pass", "pass", "Let it stand", "The speech is worth 2 less.")), index -> _todo.addFirst(index == 1 ? sustained : g -> {
            payForce(g, side, 1);
            note(g, "answer", side, "Overruled.");
        }));
    }

    private void heckle(SwccgGame game, Delegation side, Speech speech) {
        remark(game, "heckle", side, side.getLeaderOnFloor());
        PhysicalCard card = drawDestiny(game, side);
        speech.heckled += Math.round(destinyNumber(card));
        _table.setRancor(_table.getRancor() + 2);
        note(game, "answer", side, "The heckling costs " + speech.speaker.getName() + " " + number(destinyNumber(card)) + " votes. The rancor rises to " + _table.getRancor() + ".").card(shown(card)).with("value", -Math.round(destinyNumber(card)));
        mood(game);
    }

    private void drawForThunder(SwccgGame game, Speech speech) {
        Delegation side = speech.side;
        if (!speech.speaker.has(Perk.TWO_MOUTHS)) {
            drawn(game, speech, drawDestiny(game, side));
            return;
        }
        PhysicalCard first = takeTopOfReserve(game, side), second = takeTopOfReserve(game, side);
        List<PhysicalCard> cards = new ArrayList<>();
        for (PhysicalCard card : new PhysicalCard[]{first, second})
            if (card != null) {
                side.sees(card);
                put(game, card, Zone.USED_PILE);
                cards.add(card);
            }
        if (cards.size() < 2) {
            drawn(game, speech, cards.isEmpty() ? null : cards.get(0));
            return;
        }
        List<SenateOption> options = new ArrayList<>();
        for (PhysicalCard card : cards)
            options.add(new SenateOption("pick", "pick", "Destiny " + number(destinyNumber(card)), number(destinyNumber(card)) + " more votes, " + number(destinyNumber(card)) + " more rancor.", null, shown(card), 0, 0, Math.round(destinyNumber(card))));
        ask(game, side, "pick", "Two mouths, two destinies: keep one", options, index -> _todo.addFirst(g -> drawn(g, speech, cards.get(index))));
    }

    private PhysicalCard drawDestiny(SwccgGame game, Delegation side) {
        PhysicalCard card = takeTopOfReserve(game, side);
        if (card != null) {
            side.sees(card);
            put(game, card, Zone.USED_PILE);
            game.getGameState().sendMessage(side.getSeat() + " draws destiny " + GameUtils.getCardLink(card) + ": " + number(destinyNumber(card)));
        }
        return card;
    }

    private void drawn(SwccgGame game, Speech speech, PhysicalCard card) {
        speech.destiny = card;
        speech.dropped = false;
        int destiny = Math.round(destinyNumber(card));
        _table.event(game, "destiny", speech.side).card(shown(card)).with("value", destiny).with("uproar", _table.getRancor() + destiny + speech.side.getNextRancor() >= _table.getPatience())
                .text(speech.speaker.getName() + " draws " + (card == null ? "no destiny" : number(destinyNumber(card)) + " (" + title(card) + ")") + ".");
        _todo.addFirst(g -> askAboutDestiny(g, speech));
    }

    /** What the speaker's side can do about the destiny it has just drawn. */
    private void askAboutDestiny(SwccgGame game, Speech speech) {
        Delegation side = speech.side;
        List<SenateOption> options = new ArrayList<>();
        List<Step> steps = new ArrayList<>();
        Set<String> offered = new HashSet<>();
        Step again = g -> askAboutDestiny(g, speech);
        int destiny = Math.round(destinyNumber(speech.destiny)), rancor = speech.dropped ? side.getNextRancor() : destiny + side.getNextRancor();
        boolean uproar = _table.getRancor() + rancor >= _table.getPatience();
        for (PhysicalCard card : hand(game, side)) {
            Tactic tactic = tactic(card);
            if (tactic == null || !tactic.isFor(When.DRAWN) || tactic.getForce() > force(game, side) || !offered.add(card.getBlueprintId(true)))
                continue;
            // the ones that only help against the rancor are asked about when it matters
            if ((tactic == Tactic.DROP && (speech.dropped || destiny == 0)) || (tactic == Tactic.STAY_HERE_WHERE_ITS_SAFE && !uproar))
                continue;
            addCard(options, steps, card, tactic, g -> {
                _todo.addFirst(again);
                play(g, side, card, tactic, h -> {
                    if (tactic == Tactic.DROP) {
                        speech.dropped = true;
                        note(h, "answer", side, "The destiny does not raise the rancor.");
                    } else if (tactic == Tactic.STAY_HERE_WHERE_ITS_SAFE)
                        calmWithDestiny(h, side);
                    else {
                        _todo.pollFirst();
                        _todo.addFirst(i -> drawn(i, speech, drawDestiny(i, side)));
                    }
                });
            });
        }
        if (side.count(Law.APPEAL) > 0 && !side.isAppealUsed()) {
            options.add(SenateOption.of("ability", "appeal", "Appeal", "By law: put the destiny aside and draw another. Once each motion."));
            steps.add(g -> {
                side.setAppealUsed();
                note(g, "ability", side, side.getName() + " appeals: another destiny is drawn.");
                _todo.addFirst(h -> drawn(h, speech, drawDestiny(h, side)));
            });
        }
        if (options.isEmpty())
            return;
        options.add(SenateOption.of("pass", "pass", uproar ? "Let them roar" : "Go on", uproar ? "The chamber breaks into an uproar and you lose the motion." : null));
        ask(game, side, "drawn", "You draw " + destiny + (uproar ? ": an uproar!" : ""), options, index -> {
            if (index < steps.size())
                _todo.addFirst(steps.get(index));
        });
    }

    private int worth(Speech speech) {
        int sum = 0;
        for (int part : _table.speechParts(speech.side, speech.speaker, speech.tone, speech.discredited).values())
            sum += part;
        return Math.max(0, sum - speech.heckled - speech.objection);
    }

    private void endSpeech(SwccgGame game, Speech speech) {
        Delegation side = speech.side, other = _table.getOther(side);
        Map<String, Integer> parts = new LinkedHashMap<>(_table.speechParts(side, speech.speaker, speech.tone, speech.discredited));
        int destiny = speech.destiny == null ? 0 : Math.round(destinyNumber(speech.destiny));
        if (speech.tone == Tone.THUNDER)
            parts.put("Destiny", destiny);
        if (speech.heckled > 0)
            parts.put("Heckled", -speech.heckled);
        if (speech.objection > 0)
            parts.put("Objection", -speech.objection);
        int votes = 0;
        for (int part : parts.values())
            votes += part;
        votes = Math.max(0, votes);
        int rancor = speech.tone == Tone.CASE ? _table.caseRancor(side, speech.speaker) : side.getNextRancor() + (speech.dropped ? 0 : destiny);
        side.clearNext();
        _table.setRancor(_table.getRancor() + rancor);
        if (_table.getRancor() >= _table.getPatience()) {
            if (!deflect(game, side)) {
                uproar(game, side, speech.speaker);
                return;
            }
            votes = 0;
        }
        side.spoke();
        addVotes(side, votes);
        List<Map<String, Object>> shownParts = new ArrayList<>();
        parts.forEach((label, value) -> shownParts.add(Map.of("label", label, "value", value)));
        note(game, "votes", side, speech.speaker.getName() + " wins " + votes + " vote" + GameUtils.s(votes) + ". The rancor " + (rancor == 0 ? "stays at " : rancor > 0 ? "rises to " : "falls to ") + _table.getRancor() + ".")
                .with("actor", speech.speaker.getCard().getCardId()).with("value", votes).with("change", rancor).with("parts", shownParts);
        if (speech.speaker.has(Perk.EARNER))
            activate(game, side);
        if (speech.speaker.has(Perk.COMMISSION))
            other.addNextBonus(-1);
        spokenBy(game, side, speech.speaker);
        mood(game);
        nextTurn();
    }

    private void spokenBy(SwccgGame game, Delegation side, Delegate speaker) {
        if (speaker.isLeader() && side.has(LeaderAbility.SALON))
            draw(game, side, 1);
    }

    /** Passel Argente knows somebody else who did it. */
    private boolean deflect(SwccgGame game, Delegation side) {
        if (!side.has(LeaderAbility.DEFLECT) || side.hasDeflected())
            return false;
        side.setDeflected();
        _table.setRancor(_table.getPatience() - 2);
        note(game, "ability", side, side.getName() + " points at somebody else. The chamber believes him. The speech is lost, the motion is not.").card(shown(side.getLeaderOnFloor().getCard()));
        return true;
    }

    // ---- accusations

    private void accuse(SwccgGame game, Delegation side, Delegate accuser, Delegate accused) {
        Delegation other = _table.getOther(side);
        _table.setYields(0);
        _table.setPhase("speech");
        accuser.setSpoken(true);
        SenateScript.Accusation words = _table.getScript().accusation(_table, accuser, accused, random(game));
        int strength = _table.accusationStrength(side, accuser, accused), need = _table.accusationNeed(other, accused), rancor = SenateTable.ACCUSATION_RANCOR + side.getNextRancor();
        side.clearNext();
        side.spoke();
        _table.setRancor(_table.getRancor() + rancor);
        note(game, "accuse", side, accuser.getName() + " accuses " + accused.getName() + ": \u201c" + words.text() + "\u201d").with("actor", accuser.getCard().getCardId()).with("target", accused.getCard().getCardId())
                .with("tone", Tone.ACCUSE.getId()).with("line", words.text()).with("change", rancor);
        mood(game);
        _todo.addFirst(g -> {
            spokenBy(g, side, accuser);
            if (accuser.has(Perk.EARNER))
                activate(g, side);
            if (accuser.has(Perk.COMMISSION))
                other.addNextBonus(-1);
            nextTurn();
        });
        _todo.addFirst(g -> askForComeback(g, side, accuser, accused, words, strength, need));
    }

    private void askForComeback(SwccgGame game, Delegation side, Delegate accuser, Delegate accused, SenateScript.Accusation words, int strength, int need) {
        Delegation other = _table.getOther(side);
        List<SenateOption> options = new ArrayList<>();
        List<Step> steps = new ArrayList<>();
        for (int i = 0; i < words.comebacks().size(); i++) {
            int index = i;
            // the value is for the computer; the page is not told which one fits
            options.add(new SenateOption("comeback", "comeback", words.comebacks().get(i), null, null, null, accused.getCard().getCardId(), accuser.getCard().getCardId(), i == words.right() ? 1 : 0));
            steps.add(g -> comeback(g, side, accuser, accused, words, index, strength, need));
        }
        if (!_table.isRule(HouseRule.CLOSED))
            for (PhysicalCard card : hand(game, other)) {
                Tactic tactic = tactic(card);
                if (tactic == null || !tactic.isFor(When.ACCUSED))
                    continue;
                addCard(options, steps, card, tactic, g -> {
                    _todo.addFirst(h -> {
                        if (!_saved)
                            askForComeback(h, side, accuser, accused, words, strength, need);
                        _saved = false;
                    });
                    play(g, other, card, tactic, h -> {
                        _saved = true;
                        note(h, "answer", other, "The accusation comes to nothing.");
                    });
                });
                break;
            }
        ask(game, other, "comeback", "\u201c" + words.text() + "\u201d", options, index -> _todo.addFirst(steps.get(index)));
    }

    /** Whether a card has just made an accusation come to nothing. */
    private boolean _saved;

    private void comeback(SwccgGame game, Delegation side, Delegate accuser, Delegate accused, SenateScript.Accusation words, int chosen, int strength, int need) {
        Delegation other = _table.getOther(side);
        boolean good = chosen == words.right();
        String line = words.comebacks().get(chosen);
        note(game, "comeback", other, accused.getName() + ": \u201c" + line + "\u201d" + (good ? " A good answer." : "")).with("actor", accused.getCard().getCardId()).with("line", line).with("success", good);
        PhysicalCard card = drawDestiny(game, side);
        int destiny = Math.round(destinyNumber(card)), total = strength + destiny, needed = need + (good ? SenateTable.COMEBACK : 0);
        boolean shamed = total > needed;
        if (shamed) {
            accused.setShamed(true);
            other.setVotes(other.getVotes() - SenateTable.SHAME);
            addVotes(side, SenateTable.SHAME);
        } else if (good)
            addVotes(other, SenateTable.LAUGHS);
        note(game, "verdict", side, total + " against " + needed + ": " + (shamed ? accused.getName() + " has nothing more to say on this motion, and " + SenateTable.SHAME + " votes change sides."
                : good ? "the chamber laughs with " + accused.getName() + ", for " + SenateTable.LAUGHS + " votes." : "nobody is impressed."))
                .card(shown(card)).with("actor", accuser.getCard().getCardId()).with("target", accused.getCard().getCardId()).with("value", total).with("need", needed).with("success", shamed).with("good", good);
        if (shamed)
            remark(game, "shamed", other, accused);
    }

    // ---- uproar and the vote

    /** The side that drove the rancor too far loses the motion at once. */
    private void uproar(SwccgGame game, Delegation blamed, Delegate speaker) {
        Delegation other = _table.getOther(blamed);
        note(game, "uproar", blamed, "Uproar! " + speaker.getName() + " has driven the chamber too far, and the motion goes to " + other.getName() + ".").with("actor", speaker.getCard().getCardId());
        chair(game, "uproar");
        remark(game, "uproar", blamed, speaker);
        _todo.clear();
        decide(game, other);
    }

    private void vote(SwccgGame game) {
        _table.setPhase("vote");
        chair(game, "rollCall");
        int draws = _table.isRule(HouseRule.PACKED) ? 2 : 1;
        for (Delegation side : _table.getDelegations()) {
            List<ShownCard> shown = new ArrayList<>();
            int sum = _table.rollCallBonus(side), bonus = sum;
            for (int i = 0; i < draws; i++) {
                PhysicalCard card = drawDestiny(game, side);
                if (card != null) {
                    shown.add(shown(card));
                    sum += Math.round(destinyNumber(card));
                }
            }
            addVotes(side, sum);
            note(game, "rollCall", side, side.getName() + ": " + sum + " more vote" + GameUtils.s(sum) + " in the roll call.").cards(shown).with("value", sum).with("bonus", bonus);
        }
        Delegation proposer = _table.getProposer(), other = _table.getOther(proposer), leader = _table.getLeader();
        Delegation winner = leader != null ? leader : proposer.has(LeaderAbility.CHAIR) ? proposer : other;
        if (leader == null)
            note(game, "tie", winner, winner.has(LeaderAbility.CHAIR) ? "A tie. Chancellor Valorum chairs the Senate, and decides for himself." : "A tie: the motion is not carried.");
        decide(game, winner);
    }

    private void decide(SwccgGame game, Delegation winner) {
        Delegation proposer = _table.getProposer(), loser = _table.getOther(winner);
        Motion motion = _table.getMotion();
        boolean carried = winner == proposer;
        winner.win();
        _table.setTurn(null);
        if (carried)
            winner.addLaw(motion);
        else if (_motionCard != null) {
            game.getGameState().removeCardsFromZone(List.of(_motionCard));
            game.getGameState().addCardToZone(_motionCard, Zone.OUTSIDE_OF_DECK, _motionCard.getOwner());
        }
        note(game, "result", winner, motion.getTitle() + (carried ? " is carried. From now on: " + motion.getLaw().getText() : " is defeated.") + " " + _table.getDelegations().get(0).getName() + " "
                + _table.getDelegations().get(0).getWins() + ", " + _table.getDelegations().get(1).getName() + " " + _table.getDelegations().get(1).getWins() + ".").with("carried", carried)
                .card(new ShownCard(0, motion.getBlueprintId(), motion.getTitle(), null));
        boolean over = winner.getWins() >= _table.getTarget();
        if (!over) {
            chair(game, carried ? "carried" : "defeated");
            remark(game, "ahead", winner, winner.getLeaderOnFloor());
            remark(game, "behind", loser, loser.getLeaderOnFloor());
            _todo.add(g -> startMotion(g, loser));
            return;
        }
        remark(game, "win", winner, winner.getLeaderOnFloor());
        remark(game, "lose", loser, loser.getLeaderOnFloor());
        String reason = winner.getName() + " wins the debate, " + winner.getWins() + " motions to " + loser.getWins();
        _table.finished(winner.getSeat(), reason);
        _table.event(game, "finish", winner).text(reason + ".");
        game.endSenateTable(winner.getSeat(), reason);
    }

    // ---- cards played in a turn

    private boolean isUseful(SwccgGame game, Delegation side, Tactic tactic) {
        Delegation other = _table.getOther(side);
        int room = _table.getPatience() - _table.getRancor();
        boolean behind = side.getVotes() < other.getVotes();
        switch (tactic) {
            case STAY_HERE_WHERE_ITS_SAFE:
            case CONTROL_LIGHT:
            case CONTROL_DARK:
            case KI_ADI_MUNDI:
                return _table.getRancor() > 0;
            case IVE_DECIDED_TO_GO_BACK:
            case SQUABBLING_DELEGATES:
                return !spoken(side).isEmpty();
            case MIGHT_OF_THE_REPUBLIC:
            case NEIMOIDIAN_ADVISOR:
                return !inReserve(game, side).isEmpty();
            case NEW_LEADERSHIP_IS_NEEDED:
            case THE_POINT_IS_CONCEDED:
                return behind && side.getFloor().size() > 1 && other.getFloor().size() > 1;
            case VOTE_NOW_LIGHT:
            case VOTE_NOW_DARK:
                return side.getSpeeches() >= 2 && other.getSpeeches() >= 2;
            case ALTER_LIGHT:
            case ALTER_DARK:
                return !other.getLaws().isEmpty();
            case SENATE_HOVERCAM_LIGHT:
            case SENATE_HOVERCAM_DARK:
                return !side.hasHovercam();
            case A_TRAGEDY_HAS_OCCURRED:
                return behind && room > 2;
            case MACE_WINDU:
                return !other.isHushed();
            case CORUSCANT_GUARD_LIGHT:
            case CORUSCANT_GUARD_DARK:
            case SPEAK_WITH_THE_JEDI_COUNCIL:
            case NO_CIVILITY_ONLY_POLITICS:
                return side.getFloor().stream().anyMatch(Delegate::canSpeak) && (tactic != Tactic.NO_CIVILITY_ONLY_POLITICS || _table.getRancor() >= 3);
            case WIPE_THEM_OUT:
                return side.getFloor().stream().anyMatch(Delegate::canSpeak) && room > 1;
            case ON_THE_PAYROLL:
                return !buyable(other).isEmpty();
            case THE_PHANTOM_MENACE:
                return room > 3;
            case DARTH_SIDIOUS:
                return _table.getRancor() >= 2;
            case KEDER_THE_BLACK:
                return other.getFloor().size() > 1;
            default:
                return true;
        }
    }

    private void playedInTurn(SwccgGame game, Delegation side, Tactic tactic) {
        Delegation other = _table.getOther(side);
        switch (tactic) {
            case STAY_HERE_WHERE_ITS_SAFE:
                calmWithDestiny(game, side);
                break;
            case CONTROL_LIGHT:
            case CONTROL_DARK:
                changeRancor(game, side, -2);
                break;
            case KI_ADI_MUNDI:
                changeRancor(game, side, -4);
                break;
            case THE_PHANTOM_MENACE:
                changeRancor(game, side, 3);
                break;
            case CORUSCANT_GUARD_LIGHT:
            case CORUSCANT_GUARD_DARK:
                support(game, side, 2);
                break;
            case SPEAK_WITH_THE_JEDI_COUNCIL:
                support(game, side, 3);
                break;
            case WIPE_THEM_OUT:
                changeRancor(game, side, 1);
                support(game, side, 4);
                break;
            case NO_CIVILITY_ONLY_POLITICS:
                support(game, side, _table.getRancor() / 3);
                break;
            case IVE_DECIDED_TO_GO_BACK:
            case SQUABBLING_DELEGATES:
                pickDelegate(game, side, SPEAKS_AGAIN, spoken(side), (g, delegate) -> {
                    delegate.setSpoken(false);
                    delegate.setShamed(false);
                    note(g, "again", side, delegate.getName() + " may speak again.").with("actor", delegate.getCard().getCardId());
                });
                break;
            case MIGHT_OF_THE_REPUBLIC:
            case NEIMOIDIAN_ADVISOR:
                fetch(game, side);
                break;
            case NEW_LEADERSHIP_IS_NEEDED:
            case THE_POINT_IS_CONCEDED:
                pickDelegate(game, side, "Which of yours leaves the floor?", side.getFloor().subList(1, side.getFloor().size()), (g, mine) ->
                        pickDelegate(g, side, "Which of theirs leaves the floor?", other.getFloor().subList(1, other.getFloor().size()), (h, theirs) -> {
                            leaves(h, side, mine, Zone.USED_PILE);
                            leaves(h, other, theirs, Zone.USED_PILE);
                        }));
                break;
            case VOTE_NOW_LIGHT:
            case VOTE_NOW_DARK:
                note(game, "voteNow", side, "Vote now! Vote now! Vote now!");
                _todo.pollFirst(); // no more turns
                _todo.addFirst(this::vote);
                break;
            case ALTER_LIGHT:
            case ALTER_DARK:
                repeal(game, side, other);
                break;
            case WE_WISH_TO_BOARD_AT_ONCE:
            case WE_MUST_ACCELERATE_OUR_PLANS:
                draw(game, side, 2);
                break;
            case SENATE_HOVERCAM_LIGHT:
            case SENATE_HOVERCAM_DARK:
                side.setHovercam();
                note(game, "effect", side, "The camera is on " + side.getName() + ": 1 more vote for each speech on this motion.");
                break;
            case A_TRAGEDY_HAS_OCCURRED:
                addVotes(side, 3);
                note(game, "effect", side, "3 votes for " + side.getName() + ".").with("value", 3);
                changeRancor(game, side, 2);
                break;
            case MACE_WINDU:
                other.setHushed();
                note(game, "effect", side, other.getName() + "'s side may not thunder until the vote.");
                break;
            case NUTE_GUNRAY:
                other.addNextRancor(3);
                note(game, "effect", side, possessive(other.getName()) + " next speech raises the rancor by 3 more.");
                break;
            case DARTH_SIDIOUS: {
                int votes = _table.getRancor() / 2;
                addVotes(side, votes);
                note(game, "effect", side, votes + " vote" + GameUtils.s(votes) + " for " + side.getName() + ". Nobody can say why.").with("value", votes);
                break;
            }
            case ON_THE_PAYROLL:
                pickDelegate(game, side, "Who has been bought?", buyable(other), (g, delegate) -> {
                    int votes = _table.politics(other, delegate);
                    delegate.setShamed(true);
                    addVotes(side, votes);
                    note(g, "effect", side, delegate.getName() + " has been bought: " + votes + " vote" + GameUtils.s(votes) + " for " + side.getName() + ".").with("target", delegate.getCard().getCardId()).with("value", votes);
                });
                break;
            case KEDER_THE_BLACK:
                pickDelegate(game, side, "Who is the target?", other.getFloor().subList(1, other.getFloor().size()), (g, delegate) -> {
                    PhysicalCard card = drawDestiny(g, side);
                    int politics = _table.politics(other, delegate);
                    boolean hit = destinyNumber(card) > politics;
                    note(g, "assassin", side, number(destinyNumber(card)) + " against politics " + politics + ": " + (hit ? delegate.getName() + " has had an accident." : delegate.getName() + " takes another speeder.")).card(shown(card))
                            .with("target", delegate.getCard().getCardId()).with("success", hit);
                    if (hit)
                        leaves(g, other, delegate, Zone.LOST_PILE);
                });
                break;
            default:
                break;
        }
    }

    private static List<Delegate> spoken(Delegation side) {
        List<Delegate> spoken = new ArrayList<>(side.getFloor());
        spoken.removeIf(Delegate::canSpeak);
        return spoken;
    }

    private static List<Delegate> buyable(Delegation side) {
        List<Delegate> buyable = new ArrayList<>(side.getFloor());
        buyable.removeIf(delegate -> delegate.isLeader() || !delegate.canSpeak());
        return buyable;
    }

    private interface Chosen {
        void take(SwccgGame game, Delegate delegate);
    }

    private void pickDelegate(SwccgGame game, Delegation side, String text, List<Delegate> delegates, Chosen chosen) {
        List<Delegate> choice = List.copyOf(delegates);
        if (choice.isEmpty())
            return;
        if (choice.size() == 1) {
            chosen.take(game, choice.get(0));
            return;
        }
        List<SenateOption> options = new ArrayList<>();
        for (Delegate delegate : choice)
            options.add(new SenateOption("pick", "pick", delegate.getName(), "Politics " + _table.politics(sideOf(delegate), delegate), null, shown(delegate.getCard()), 0, delegate.getCard().getCardId(), _table.politics(sideOf(delegate), delegate)));
        ask(game, side, "pick", text, options, index -> _todo.addFirst(g -> chosen.take(g, choice.get(index))));
    }

    private Delegation sideOf(Delegate delegate) {
        return _table.getDelegations().get(0).getFloor().contains(delegate) ? _table.getDelegations().get(0) : _table.getDelegations().get(1);
    }

    private void leaves(SwccgGame game, Delegation side, Delegate delegate, Zone zone) {
        side.leave(delegate);
        game.getGameState().removeCardsFromZone(List.of(delegate.getCard()));
        put(game, delegate.getCard(), zone);
        note(game, "leave", side, delegate.getName() + " leaves the floor.").with("actor", delegate.getCard().getCardId());
    }

    /** The politicians in a Reserve Deck, one of each. */
    private static List<PhysicalCard> inReserve(SwccgGame game, Delegation side) {
        List<PhysicalCard> found = new ArrayList<>();
        Set<Politician> seen = new HashSet<>();
        for (PhysicalCard card : game.getGameState().getReserveDeck(side.getSeat())) {
            Politician politician = Politician.forBlueprint(card.getBlueprintId(true));
            if (politician != null && !side.hasOnFloor(politician) && seen.add(politician))
                found.add(card);
        }
        return found;
    }

    private void fetch(SwccgGame game, Delegation side) {
        List<PhysicalCard> cards = inReserve(game, side);
        if (cards.isEmpty())
            return;
        List<SenateOption> options = new ArrayList<>();
        for (PhysicalCard card : cards) {
            Politician politician = Politician.forBlueprint(card.getBlueprintId(true));
            options.add(new SenateOption("pick", "fetch", politician.getName(), "Politics " + politician.getPolitics() + ". " + politician.getPerk().getText(), null, shown(card), 0, 0, politician.getPolitics()));
        }
        ask(game, side, "pick", "Send for a delegate", options, index -> _todo.addFirst(g -> {
            PhysicalCard card = cards.get(index);
            g.getGameState().removeCardsFromZone(List.of(card));
            put(g, card, Zone.HAND);
            side.sees(card);
            note(g, "took", side, side.getName() + " sends for a delegate.").cards(List.of(shown(card))).onlyForSeat();
        }));
    }

    private void repeal(SwccgGame game, Delegation side, Delegation other) {
        PhysicalCard card = drawDestiny(game, side);
        List<Motion> laws = other.getLaws();
        if (laws.isEmpty())
            return;
        Motion law = laws.get(laws.size() - 1);
        boolean repealed = destinyNumber(card) <= SenateTable.SENSE;
        if (repealed)
            other.removeLaw(law);
        note(game, "repeal", side, number(destinyNumber(card)) + ": " + law.getTitle() + (repealed ? " is law no more." : " stays law.")).card(shown(card)).with("success", repealed);
    }

    private void support(SwccgGame game, Delegation side, int bonus) {
        side.addNextBonus(bonus);
        note(game, "effect", side, possessive(side.getName()) + " next speech is worth " + bonus + " more.");
    }

    private void changeRancor(SwccgGame game, Delegation side, int change) {
        _table.setRancor(_table.getRancor() + change);
        note(game, change < 0 ? "calm" : "effect", side, "The rancor " + (change < 0 ? "falls" : "rises") + " to " + _table.getRancor() + ".").with("change", change);
        mood(game);
    }

    private void calmWithDestiny(SwccgGame game, Delegation side) {
        PhysicalCard card = drawDestiny(game, side);
        _table.setRancor(_table.getRancor() - Math.round(destinyNumber(card)));
        note(game, "calm", side, number(destinyNumber(card)) + ": the rancor falls to " + _table.getRancor() + ".").card(shown(card)).with("change", -Math.round(destinyNumber(card)));
    }

    // ---- playing cards, and canceling them

    private void play(SwccgGame game, Delegation side, PhysicalCard card, Tactic tactic, Step effect) {
        ShownCard played = putAway(game, side, card, tactic);
        if (!tactic.isInterrupt()) {
            _todo.addFirst(effect);
            return;
        }
        _todo.addFirst(g -> askForSense(g, _table.getOther(side), played, effect));
    }

    private ShownCard putAway(SwccgGame game, Delegation side, PhysicalCard card, Tactic tactic) {
        ShownCard played = shown(card);
        payForce(game, side, tactic.getForce());
        game.getGameState().removeCardsFromZone(List.of(card));
        put(game, card, Zone.USED_PILE);
        side.sees(card);
        game.getGameState().sendMessage(side.getSeat() + " plays " + GameUtils.getCardLink(card));
        _table.event(game, "play", side).card(played).with("amount", tactic.getForce()).with("short", tactic.getText()).text(side.getName() + " plays " + played.title() + ".");
        return played;
    }

    private void askForSense(SwccgGame game, Delegation side, ShownCard played, Step effect) {
        PhysicalCard sense = null;
        for (PhysicalCard card : hand(game, side))
            if (tactic(card) == Tactic.SENSE_LIGHT || tactic(card) == Tactic.SENSE_DARK)
                sense = card;
        if (sense == null) {
            _todo.addFirst(effect);
            return;
        }
        PhysicalCard card = sense;
        ask(game, side, "cancel", "They play " + played.title(), List.of(
                new SenateOption("cancel", "sense", "Cancel it with Sense", "Draw destiny: " + SenateTable.SENSE + " or less cancels it.", null, shown(card), 0, 0, null),
                SenateOption.of("pass", "pass", "Let it happen", null)), index -> _todo.addFirst(index == 1 ? effect : g -> {
            putAway(g, side, card, tactic(card));
            PhysicalCard destiny = drawDestiny(g, side);
            boolean canceled = destinyNumber(destiny) <= SenateTable.SENSE;
            note(g, "sense", side, number(destinyNumber(destiny)) + ": " + played.title() + (canceled ? " is canceled." : " goes on.")).card(shown(destiny)).with("success", canceled);
            if (!canceled)
                _todo.addFirst(effect);
        }));
    }

    // ---- what is said

    private void remark(SwccgGame game, String event, Delegation side, Delegate speaker) {
        say(game, side, speaker, _table.getScript().remark(_table, event, side, speaker, random(game)));
    }

    private void chair(SwccgGame game, String event) {
        say(game, null, null, _table.getScript().remark(_table, event, null, null, random(game)));
    }

    private void say(SwccgGame game, Delegation side, Delegate speaker, String line) {
        if (line == null)
            return;
        String name = speaker != null ? speaker.getName() : "The Chair";
        _table.event(game, "say", side).with("actor", speaker != null ? speaker.getCard().getCardId() : 0).with("name", name).with("line", line).text(name + ": \u201c" + line + "\u201d");
        game.getGameState().sendMessage(name + ": " + line);
    }

    /** The Chair notices when the chamber gets loud, once at two thirds and once just before the uproar. */
    private void mood(SwccgGame game) {
        int room = _table.getPatience() - _table.getRancor();
        if (room <= 3 && room > 0 && !_boiled) {
            _boiled = true;
            _warned = true;
            chair(game, "boiling");
        } else if (3 * _table.getRancor() >= 2 * _table.getPatience() - 3 && room > 3 && !_warned) {
            _warned = true;
            chair(game, "heated");
        }
    }

    // ---- questions, cards and numbers

    private void ask(SwccgGame game, Delegation side, String about, String text, List<SenateOption> options, IntConsumer chosen) {
        List<SenateOption> asked = List.copyOf(options);
        String[] labels = new String[asked.size()];
        for (int i = 0; i < labels.length; i++)
            labels[i] = asked.get(i).label() + (asked.get(i).cost() != null ? " (" + asked.get(i).cost() + ")" : "");
        _table.setOptions(side.getSeat(), about, asked);
        game.getUserFeedback().sendAwaitingDecision(side.getSeat(), new MultipleChoiceAwaitingDecision(text, labels) {
            @Override
            protected void validDecisionMade(int index, String result) {
                _table.setOptions(side.getSeat(), null, null);
                chosen.accept(index);
            }
        });
    }

    private static void addCard(List<SenateOption> options, List<Step> steps, PhysicalCard card, Tactic tactic, Step step) {
        options.add(new SenateOption("card", tactic.getAction(), title(card), tactic.getText(), tactic.getCost(), shown(card), 0, 0, null));
        steps.add(step);
    }

    /** Notes something in the events and in the game log; the caller adds the details. */
    private com.gempukku.swccgo.logic.senate.SenateEvent note(SwccgGame game, String type, Delegation side, String text) {
        game.getGameState().sendMessage(text);
        return _table.event(game, type, side).text(text);
    }

    /** Votes that change hands call for an answer: whoever had yielded may speak again. */
    private void addVotes(Delegation side, int votes) {
        side.setVotes(side.getVotes() + votes);
        _table.setYields(0);
    }

    private static Random random(SwccgGame game) {
        return game.getGameState().getRandom();
    }

    private void activate(SwccgGame game, Delegation side) {
        PhysicalCard card = takeTopOfReserve(game, side);
        if (card != null)
            put(game, card, Zone.FORCE_PILE);
    }

    private void draw(SwccgGame game, Delegation side, int cards) {
        List<ShownCard> shown = new ArrayList<>();
        for (int i = 0; i < cards && hand(game, side).size() < SenateTable.MOST_CARDS; i++) {
            PhysicalCard card = drawIntoHand(game, side);
            if (card != null)
                shown.add(shown(card));
        }
        if (!shown.isEmpty())
            _table.event(game, "draw", side).cards(shown).onlyForSeat().text(side.getName() + " draws " + (shown.size() == 1 ? "a card." : shown.size() + " cards."));
    }

    private PhysicalCard drawIntoHand(SwccgGame game, Delegation side) {
        PhysicalCard card = takeTopOfReserve(game, side);
        if (card != null) {
            put(game, card, Zone.HAND);
            side.sees(card);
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

    /** The top card of the Reserve Deck, taken off it; the Used Pile (at last the Lost Pile) goes under it when it is empty. */
    private static PhysicalCard takeTopOfReserve(SwccgGame game, Delegation side) {
        GameState gameState = game.getGameState();
        String seat = side.getSeat();
        if (gameState.getTopOfReserveDeck(seat) == null) {
            if (gameState.getUsedPile(seat).isEmpty())
                for (PhysicalCard card : new ArrayList<>(gameState.getLostPile(seat))) {
                    gameState.removeCardsFromZone(List.of(card));
                    put(game, card, Zone.USED_PILE);
                }
            if (!gameState.getUsedPile(seat).isEmpty())
                gameState.recirculate(seat);
        }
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

    private static Tactic tactic(PhysicalCard card) {
        return card == null ? null : Tactic.forBlueprint(card.getBlueprintId(true));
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

    private static String signed(int value) {
        return value < 0 ? "\u2212" + -value : "+" + value;
    }

    private static String possessive(String name) {
        return name + (name.endsWith("s") ? "'" : "'s");
    }
}
