package com.gempukku.swccgo.logic.timing.processes.lightsaber;

import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.GameUtils;
import com.gempukku.swccgo.logic.decisions.IntegerAwaitingDecision;
import com.gempukku.swccgo.logic.decisions.MultipleChoiceAwaitingDecision;
import com.gempukku.swccgo.logic.lightsaber.Attack;
import com.gempukku.swccgo.logic.lightsaber.DuelOption;
import com.gempukku.swccgo.logic.lightsaber.DuelShownCard;
import com.gempukku.swccgo.logic.lightsaber.Duelist;
import com.gempukku.swccgo.logic.lightsaber.FightCard;
import com.gempukku.swccgo.logic.lightsaber.LightsaberTable;
import com.gempukku.swccgo.logic.stakes.Stakes;
import com.gempukku.swccgo.logic.timing.processes.GameProcess;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Deque;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.IntConsumer;

/**
 * The whole of a lightsaber match, in place of the starting effects, starting locations and turns of a normal game. See
 * {@link LightsaberTable} for the rules.
 *
 * <p>Each call to {@link #process} does one step and returns; the game answers any question the step asked before it
 * calls the next one. A step that needs more than one question puts its later parts in front of what is still to do.</p>
 */
public class LightsaberGameProcess implements GameProcess {
    /** A match nobody has won by then goes to the one who is ahead. */
    private static final int MOST_EXCHANGES = 80;
    private static final int MARAS_FIRST_ATTACK = 2;
    private static final int DODGE = 3;
    private static final int FORCE_LIGHTNING = 4;
    private static final int MACE_STRIKES_BACK = 2;
    private static final int BEN_COMES_BACK = 2;

    private interface Step {
        void take(SwccgGame game);
    }

    private final LightsaberTable _table;
    private final Deque<Step> _todo = new ArrayDeque<>();
    /** The combat cards each will use in this exchange. */
    private final Map<Duelist, List<PhysicalCard>> _using = new LinkedHashMap<>();
    /** In a tie: who has nothing more to play. */
    private final Set<Duelist> _passed = new HashSet<>();
    private Duelist _next;
    /** Who made the attack that a strike back answers. */
    private Duelist _first;
    private boolean _dodged;
    private boolean _clinging;
    private boolean _thrown;
    private boolean _over;
    /** Who places no more combat cards this round. */
    private final Set<Duelist> _placedAll = new HashSet<>();

    public LightsaberGameProcess(LightsaberTable table) {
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

    // ---- before the match

    private void setUp(SwccgGame game) {
        GameState gameState = game.getGameState();
        for (Duelist duelist : _table.getDuelists()) {
            for (PhysicalCard card : new ArrayList<>(gameState.getReserveDeck(duelist.getSeat()))) {
                String id = card.getBlueprintId(true);
                if (duelist.getCharacter() == null && id.equals(duelist.getCharacterBlueprintId()))
                    duelist.setCharacter(card);
                else if (duelist.getLightsaber() == null && id.equals(duelist.getLightsaberBlueprintId()))
                    duelist.setLightsaber(card);
                else if (duelist.getTerminal() == null && (id.equals(LightsaberTable.TRAFFIC_CONTROL) || id.equals(LightsaberTable.REACTOR_TERMINAL)))
                    duelist.setTerminal(card);
            }
            if (duelist.getCharacter() == null || (duelist.getLightsaber() == null && duelist.getLightsaberBlueprintId() != null))
                throw new IllegalStateException("The deck of " + duelist.getSeat() + " needs its character and lightsaber");
            gameState.removeCardsFromZone(List.of(duelist.getCharacter()));
            gameState.addCardToZone(duelist.getCharacter(), Zone.SIDE_OF_TABLE, duelist.getSeat());
            if (duelist.getLightsaber() != null) {
                gameState.removeCardsFromZone(List.of(duelist.getLightsaber()));
                gameState.attachCard(duelist.getLightsaber(), duelist.getCharacter());
            }
            if (duelist.getTerminal() != null) {
                gameState.removeCardsFromZone(List.of(duelist.getTerminal()));
                gameState.addCardToZone(duelist.getTerminal(), Zone.SIDE_OF_TABLE, duelist.getSeat());
            }
            gameState.shuffleReserveDeck(duelist.getSeat());
        }
        Duelist first = _table.getDuelists().get(0);
        Duelist second = _table.getDuelists().get(1);
        gameState.sendMessage(GameUtils.getCardLink(first.getCharacter()) + " against " + GameUtils.getCardLink(second.getCharacter())
                + ". The first to win " + _table.getTarget() + " rounds wins the match.");
        for (Duelist duelist : _table.getDuelists()) {
            for (int i = 0; i < LightsaberTable.STARTING_FORCE; i++)
                activate(game, duelist);
            for (int i = 0; i < LightsaberTable.STARTING_CARDS + (is(duelist, "mara") ? 1 : 0); i++)
                drawIntoHand(game, duelist);
        }
        _todo.add(this::askForBet);
        _todo.add(this::drawForFirstAttack);
    }

    /** In a match for credits, the player bets before the first draw. */
    private void askForBet(SwccgGame game) {
        Stakes stakes = _table.getStakes();
        if (stakes == null)
            return;
        Duelist duelist = _table.getDuelist(stakes.getPlayer());
        int most = stakes.getMaximumBet();
        if (most < 1) {
            game.getGameState().sendMessage(duelist.getSeat() + " has no credits to bet");
            return;
        }
        game.getUserFeedback().sendAwaitingDecision(duelist.getSeat(), new IntegerAwaitingDecision("Choose your bet (1 to " + most + " credits)", 1, most, Math.min(10, most)) {
            @Override
            public void decisionMade(int bet) {
                stakes.setBet(bet);
                String credits = bet + " credit" + GameUtils.s(bet);
                game.getGameState().sendMessage(duelist.getSeat() + " bets " + credits);
                _table.event(game, "bet", duelist).with("amount", bet).text(duelist.getName() + " bets " + credits + ".");
            }
        });
    }

    private void drawForFirstAttack(SwccgGame game) {
        for (Duelist duelist : _table.getDuelists())
            tell(game, "start", duelist);
        List<DuelShownCard> shown = new ArrayList<>();
        float[] drawn = new float[2];
        for (int i = 0; i < 2; i++) {
            Duelist duelist = _table.getDuelists().get(i);
            PhysicalCard card = takeTopOfReserve(game, duelist);
            drawn[i] = destinyNumber(card) + (is(duelist, "mara") ? MARAS_FIRST_ATTACK : 0);
            shown.add(shown(card, drawn[i], "deck"));
            put(game, card, Zone.USED_PILE);
            duelist.shows(card);
            game.getGameState().sendMessage(duelist.getSeat() + " draws " + GameUtils.getCardLink(card) + " for the first attack: " + number(drawn[i]));
        }
        int first = drawn[0] == drawn[1] ? game.getGameState().getRandom().nextInt(2) : drawn[0] > drawn[1] ? 0 : 1;
        _next = _table.getDuelists().get(first);
        _table.event(game, "initiative", _next).cards(shown).with("value", drawn[first]).with("need", drawn[1 - first])
                .text(number(drawn[0]) + " to " + number(drawn[1]) + ": " + _next.getName() + " attacks first.");
        _todo.add(this::lookAtTheTop);
        _todo.add(this::startRound);
    }

    /** Each looks at the top cards of the own Reserve Deck, so that keeping track pays from the first round. */
    private void lookAtTheTop(SwccgGame game) {
        for (Duelist duelist : _table.getDuelists()) {
            List<PhysicalCard> reserve = game.getGameState().getReserveDeck(duelist.getSeat());
            List<DuelShownCard> shown = new ArrayList<>();
            for (PhysicalCard card : reserve.subList(0, Math.min(LightsaberTable.SEEN_AT_THE_START, reserve.size()))) {
                duelist.sees(card);
                shown.add(shown(card));
            }
            String text = duelist.getName() + " looks at the top " + shown.size() + " cards of the Reserve Deck.";
            game.getGameState().sendMessage(text);
            _table.event(game, "look", duelist).cards(shown).onlyForSeat().text(text);
        }
    }

    // ---- a round, and its exchanges

    private void startRound(SwccgGame game) {
        _table.nextRound();
        _placedAll.clear();
        for (Duelist duelist : _table.getDuelists()) {
            // Lord Vader throws his lightsaber only once
            if (!is(duelist, "vader"))
                duelist.setPerkUsed(false);
            duelist.setLastAttack(null);
        }
        _table.clearAttack();
        game.getGameState().sendMessage("Round " + _table.getRound());
        _table.event(game, "round", null).text("Round " + _table.getRound() + ".");
        if (_table.getRound() > 1 || _table.getExchange() == 0)
            for (Duelist duelist : _table.getDuelists())
                if (is(duelist, "mara") && hand(game, duelist).size() < LightsaberTable.MOST_CARDS)
                    drawIntoHand(game, duelist);
        _todo.add(this::startExchange);
        for (int i = 0; i < LightsaberTable.MOST_COMBAT_CARDS; i++)
            _todo.add(this::askForCombatCards);
        _todo.add(this::askForScheme);
    }

    /** At the start of a round, one combat card at a time. */
    private void askForCombatCards(SwccgGame game) {
        _table.setPhase("ready");
        for (Duelist duelist : _table.getDuelists())
            if (!_placedAll.contains(duelist))
                askForCombatCard(game, duelist);
    }

    /** Darth Sidious has seen the combat cards, and may have one replaced. */
    private void askForScheme(SwccgGame game) {
        for (Duelist duelist : _table.getDuelists()) {
            Duelist other = _table.getOther(duelist);
            if (!is(duelist, "sidious") || other.getCombatCards().isEmpty())
                continue;
            _table.setPhase("scheme");
            List<PhysicalCard> cards = other.getCombatCards();
            List<DuelOption> options = new ArrayList<>();
            for (PhysicalCard card : cards)
                options.add(new DuelOption("card", "scheme", "Replace " + title(card), "Destiny " + number(destinyNumber(card)) + ". The top card of their Reserve Deck takes its place.", null, shown(card)));
            options.add(new DuelOption("pass", "pass", "Leave them", null, null, null));
            ask(game, duelist, "scheme", "You see their combat cards", options, index -> {
                if (index < cards.size())
                    _todo.addFirst(g -> scheme(g, duelist, other, cards.get(index)));
            });
        }
        prepare();
    }

    private void scheme(SwccgGame game, Duelist duelist, Duelist other, PhysicalCard card) {
        PhysicalCard top = takeTopOfReserve(game, other);
        if (top == null)
            return;
        duelist.setPerkUsed(true);
        DuelShownCard shownCard = shown(card);
        other.removeCombatCard(card);
        game.getGameState().removeCardsFromZone(List.of(card));
        put(game, card, Zone.USED_PILE);
        other.sees(card);
        game.getGameState().stackCard(top, other.getCharacter(), true, false, false);
        other.addCombatCard(top);
        other.sees(top);
        game.getGameState().sendMessage(duelist.getSeat() + " replaces one of " + other.getSeat() + "'s combat cards");
        _table.event(game, "scheme", duelist).target(other.getSeat()).cards(List.of(shownCard)).onlyForSeat()
                .text(duelist.getName() + " replaces one of " + possessive(other.getName()) + " combat cards with the top card of their Reserve Deck.");
    }

    private void startExchange(SwccgGame game) {
        _table.nextExchange();
        _using.clear();
        _passed.clear();
        _dodged = false;
        _clinging = false;
        _thrown = false;
        _over = false;
        _first = null;
        // The Used Piles go under the Reserve Decks as they lie: whoever kept track knows what comes
        for (Duelist duelist : _table.getDuelists())
            game.getGameState().recirculate(duelist.getSeat());
        _table.event(game, "recirculate", null).text("The Used Piles go under the Reserve Decks.");
        for (Duelist duelist : _table.getDuelists()) {
            for (int i = 0; i < LightsaberTable.HAND && (i == 0 ? hand(game, duelist).size() < LightsaberTable.MOST_CARDS : hand(game, duelist).size() < LightsaberTable.HAND); i++)
                drawIntoHand(game, duelist);
        }
        _table.setPhase("ready");
        _table.event(game, "exchange", _next).text("Each draws a card, or up to " + LightsaberTable.HAND + " in hand. " + _next.getName() + " attacks.");
        // a round's first exchange goes on with the combat cards
        if (_todo.isEmpty())
            prepare();
    }

    /** Both activate Force, then the attack. */
    private void prepare() {
        _todo.add(g -> askToActivate(g, _table.getDuelists()));
        _todo.add(g -> askForAttack(g, _next));
    }

    /** How much Force: each takes a card off the top of the Reserve Deck, so it also decides which destinies come next. */
    private void askToActivate(SwccgGame game, List<Duelist> duelists) {
        _table.setPhase("activate");
        for (Duelist duelist : duelists) {
            List<PhysicalCard> reserve = game.getGameState().getReserveDeck(duelist.getSeat());
            foresee(game, duelist);
            int most = Math.max(0, Math.min(LightsaberTable.MOST_ACTIVATED, reserve.size() - LightsaberTable.LEFT_IN_RESERVE));
            List<DuelOption> options = new ArrayList<>();
            for (int i = 0; i <= most; i++) {
                List<String> next = new ArrayList<>();
                for (int k = i; k < Math.min(i + 2, reserve.size()); k++)
                    next.add(duelist.isKnown(reserve.get(k), false) ? number(destinyNumber(reserve.get(k))) : "?");
                options.add(new DuelOption("activate", "activate" + i, i == 0 ? "Activate no Force" : "Activate " + i + " Force",
                        next.isEmpty() ? null : "Your next destinies: " + String.join(" and ", next) + ".", null, null));
            }
            List<PhysicalCard> hand = duelist.getTerminal() == null ? List.of() : hand(game, duelist);
            for (PhysicalCard card : hand)
                options.add(new DuelOption("stack", "stack", "Return " + title(card) + " to your Used Pile", title(duelist.getTerminal()) + ": it comes back under your Reserve Deck.", null, shown(card)));
            ask(game, duelist, "activate", "Activate Force", options, index -> {
                if (index <= most) {
                    for (int i = 0; i < index; i++)
                        activate(game, duelist);
                    foresee(game, duelist);
                    String text = duelist.getName() + " activates " + (index == 0 ? "no" : String.valueOf(index)) + " Force.";
                    game.getGameState().sendMessage(text);
                    _table.event(game, "activate", duelist).with("amount", index).text(text);
                    return;
                }
                PhysicalCard card = hand.get(index - most - 1);
                // any number of cards, one at a time
                _todo.addFirst(g -> askToActivate(g, List.of(duelist)));
                DuelShownCard shownCard = shown(card);
                game.getGameState().removeCardsFromZone(List.of(card));
                put(game, card, Zone.USED_PILE);
                duelist.sees(card);
                game.getGameState().sendMessage(duelist.getSeat() + " uses " + GameUtils.getCardLink(duelist.getTerminal()) + " to return a card from hand to Used Pile");
                _table.event(game, "stacked", duelist).cards(List.of(shownCard)).onlyForSeat().text(duelist.getName() + " returns a card from hand to the Used Pile.");
            });
        }
    }

    private static void foresee(SwccgGame game, Duelist duelist) {
        if (is(duelist, "yoda"))
            duelist.foresees(game.getGameState().getTopOfReserveDeck(duelist.getSeat()));
    }

    /** Both choose at the same time; the cards stay face down until they are used. */
    private void askForCombatCard(SwccgGame game, Duelist duelist) {
        if (duelist.getCombatCards().size() >= LightsaberTable.MOST_COMBAT_CARDS)
            return;
        List<PhysicalCard> cards = new ArrayList<>();
        List<DuelOption> options = new ArrayList<>();
        for (PhysicalCard card : hand(game, duelist))
            if (card.getBlueprint().getDestiny() != null) {
                cards.add(card);
                options.add(new DuelOption("combat", "place", "Place " + title(card), "Face down. Use it as destiny " + number(destinyNumber(card)) + " in lightsaber combat instead of drawing.", null, shown(card)));
            }
        if (cards.isEmpty())
            return;
        options.add(new DuelOption("pass", "pass", "No combat card", null, null, null));
        ask(game, duelist, "combatCard", "You may place a combat card", options, index -> {
            if (index >= cards.size()) {
                _placedAll.add(duelist);
                return;
            }
            PhysicalCard card = cards.get(index);
            DuelShownCard shownCard = shown(card);
            game.getGameState().removeCardsFromZone(List.of(card));
            game.getGameState().stackCard(card, duelist.getCharacter(), true, false, false);
            duelist.addCombatCard(card);
            game.getGameState().sendMessage(duelist.getSeat() + " places a combat card");
            _table.event(game, "combatCard", duelist).cards(List.of(shownCard)).onlyForSeat().text(duelist.getName() + " places a combat card.");
        });
    }

    private void askForAttack(SwccgGame game, Duelist attacker) {
        _table.setPhase("attack");
        for (Duelist duelist : _table.getDuelists())
            foresee(game, duelist);
        Duelist defender = _table.getOther(attacker);
        int force = force(game, attacker);
        List<DuelOption> options = new ArrayList<>();
        List<Step> steps = new ArrayList<>();
        // Another attack than last time, unless there is no other
        for (Attack last : new Attack[]{attacker.getLastAttack(), null}) {
            if (attacker.canStrike() && last != Attack.STRIKE && force >= LightsaberTable.ATTACK_PRICE)
                add(options, steps, "attack", "strike", Attack.STRIKE.getName(), "Draw 2 destiny. More than " + defender.getDefense() + " hits. A miss, and they strike back.", "Use 1 Force", null,
                        g -> attack(g, attacker, Attack.STRIKE, false));
            if (last != Attack.COMBAT)
                add(options, steps, "attack", "combat", Attack.COMBAT.getName(), "Each draws 2 destiny or uses combat cards. The higher total wins.", null, null,
                        g -> attack(g, attacker, Attack.COMBAT, false));
            if (last != Attack.DUEL && force >= LightsaberTable.ATTACK_PRICE) {
                add(options, steps, "attack", "duel", Attack.DUEL.getName(), "Each draws 2 destiny. You add " + (attacker.getDuelNumber() + LightsaberTable.CHALLENGE + attacker.getDuelBonus()) + ", they add " + (defender.getDuelNumber() + defender.getDuelBonus()) + ". Pressing costs less.", "Use 1 Force", null,
                        g -> attack(g, attacker, Attack.DUEL, false));
                if (is(attacker, "vader") && !attacker.isPerkUsed())
                    add(options, steps, "attack", "throw", "Duel and throw your lightsaber", "Add 1 to each of your duel destinies. Then you fight on without it: defense " + (attacker.getDefense() - 2) + ", no strike.", "Use 1 Force",
                            shown(attacker.getLightsaber()), g -> attack(g, attacker, Attack.DUEL, true));
            }
            if (!options.isEmpty())
                break;
        }
        if (is(attacker, "emperor") && !attacker.isPerkUsed() && inReserve(game, attacker, FightCard.FORCE_LIGHTNING) != null)
            add(options, steps, "ability", "fetch", "Take Force Lightning into hand", "From your Reserve Deck. Then attack.", null, shown(inReserve(game, attacker, FightCard.FORCE_LIGHTNING)), g -> {
                attacker.setPerkUsed(true);
                PhysicalCard card = inReserve(g, attacker, FightCard.FORCE_LIGHTNING);
                g.getGameState().removeCardsFromZone(List.of(card));
                put(g, card, Zone.HAND);
                attacker.sees(card);
                g.getGameState().sendMessage(attacker.getSeat() + " takes " + GameUtils.getCardLink(card) + " into hand from Reserve Deck");
                _table.event(g, "ability", attacker).card(shown(card)).text(attacker.getName() + " takes Force Lightning into hand.");
                _todo.addFirst(h -> askForAttack(h, attacker));
            });
        for (PhysicalCard card : hand(game, attacker)) {
            FightCard fightCard = fightCard(card);
            if (fightCard != null && fightCard.getWhen() == FightCard.When.ATTACK_OR_ANSWER && force >= fightCard.getForce() && !defender.getCombatCards().isEmpty())
                addCard(options, steps, card, fightCard, null, g -> {
                    _todo.addFirst(h -> askForAttack(h, attacker));
                    play(g, attacker, card, fightCard, h -> forcePush(h, attacker));
                });
        }
        ask(game, attacker, "attack", "Your attack", options, index -> _todo.addFirst(steps.get(index)));
    }

    private void attack(SwccgGame game, Duelist attacker, Attack attack, boolean throwing) {
        Duelist defender = _table.getOther(attacker);
        if (attack != Attack.COMBAT)
            payForce(game, attacker, LightsaberTable.ATTACK_PRICE, Zone.USED_PILE);
        attacker.setLastAttack(attack);
        _first = attacker;
        _table.setAttack(attack, attacker);
        String what = attack == Attack.STRIKE ? (attacker.getLightsaberBlueprintId() == null ? " strikes with " + force(attacker) : " strikes")
                : attack == Attack.COMBAT ? " starts lightsaber combat" : " starts a duel";
        game.getGameState().sendMessage(attacker.getSeat() + what);
        _table.event(game, "attack", attacker).target(defender.getSeat()).with("kind", attack.getId()).with("need", attack == Attack.STRIKE ? _table.getNeed() : null)
                .with("amount", attack == Attack.COMBAT ? 0 : LightsaberTable.ATTACK_PRICE).text(attacker.getName() + what + ".");
        tell(game, "attack", attacker);
        if (throwing) {
            PhysicalCard lightsaber = attacker.getLightsaber();
            attacker.setPerkUsed(true);
            attacker.setLightsaberThrown();
            _thrown = true;
            _table.event(game, "ability", attacker).card(shown(lightsaber)).text(attacker.getName() + " throws his lightsaber: 1 more for each of his duel destinies.");
            game.getGameState().sendMessage(attacker.getSeat() + " throws " + GameUtils.getCardLink(lightsaber));
            game.getGameState().removeCardsFromZone(List.of(lightsaber));
            put(game, lightsaber, Zone.USED_PILE);
        }
        fight(defender);
    }

    private void fight(Duelist defender) {
        _todo.add(g -> askForAnswer(g, defender));
        _todo.add(this::askForDraws);
        _todo.add(this::drawDestinies);
        _todo.add(this::clash);
    }

    /** What a duelist without a lightsaber strikes with. */
    private static String force(Duelist duelist) {
        return is(duelist, "yoda") ? "the Force" : "Force lightning";
    }

    /** A strike has missed: the defender strikes back at once. */
    private void strikeBack(SwccgGame game, Duelist attacker) {
        Duelist defender = _table.getOther(attacker);
        _table.clearAttack();
        _passed.clear();
        _dodged = false;
        _table.setAttack(Attack.STRIKE, attacker);
        _table.setStrikeBack(true);
        String text = attacker.getName() + " strikes back.";
        game.getGameState().sendMessage(text);
        _table.event(game, "attack", attacker).target(defender.getSeat()).with("kind", Attack.STRIKE.getId()).with("riposte", true).with("need", _table.getNeed()).with("amount", 0).text(text);
        tell(game, "riposte", attacker);
        fight(defender);
    }

    // ---- the defender's answer

    private void askForAnswer(SwccgGame game, Duelist defender) {
        if (_over)
            return;
        _table.setPhase("answer");
        Duelist attacker = _table.getAttacker();
        Attack attack = _table.getAttack();
        List<DuelOption> options = new ArrayList<>();
        List<Step> steps = new ArrayList<>();
        for (PhysicalCard card : hand(game, defender)) {
            FightCard fightCard = fightCard(card);
            if (fightCard == null || !fightCard.isFor(attack) || force(game, defender) < fightCard.getForce()
                    || (fightCard.getWhen() != FightCard.When.ANSWER && fightCard.getWhen() != FightCard.When.ATTACK_OR_ANSWER))
                continue;
            if (fightCard == FightCard.DODGE && _dodged
                    || fightCard == FightCard.CLINGING_TO_THE_EDGE && (_clinging || attacker.getCombatCards().isEmpty() || !defender.getCombatCards().isEmpty())
                    || fightCard == FightCard.FORCE_PUSH && attacker.getCombatCards().isEmpty())
                continue;
            addCard(options, steps, card, fightCard, null, g -> {
                _todo.addFirst(h -> askForAnswer(h, defender));
                play(g, defender, card, fightCard, h -> answer(h, defender, fightCard));
            });
        }
        if (options.isEmpty())
            return;
        options.add(new DuelOption("pass", "pass", "Stand and fight", null, null, null));
        ask(game, defender, "answer", attacker.getName() + (attack == Attack.STRIKE ? " strikes" : attack == Attack.COMBAT ? " starts lightsaber combat" : " starts a duel"),
                options, index -> {
                    if (index < steps.size())
                        _todo.addFirst(steps.get(index));
                });
    }

    private void answer(SwccgGame game, Duelist defender, FightCard fightCard) {
        Duelist attacker = _table.getAttacker();
        switch (fightCard) {
            case DODGE:
                _dodged = true;
                _table.event(game, "answer", defender).with("amount", -DODGE).text("Each destiny of the strike is " + DODGE + " less.");
                break;
            case CLINGING_TO_THE_EDGE:
                _clinging = true;
                _table.event(game, "answer", defender).text(defender.getName() + " will draw 3 destiny and use the best 2.");
                break;
            case FORCE_PUSH:
                forcePush(game, defender);
                break;
            case PROJECTIVE_TELEPATHY:
                askToPay(game, attacker, 2, Zone.USED_PILE);
                break;
            case A_JEDIS_CONCENTRATION:
            case LIGHTSABER_PARRY:
                if (_table.getAttack() == Attack.DUEL)
                    askToPay(game, attacker, 4, Zone.LOST_PILE);
                else
                    cancelAttack(game);
                break;
            default:
                cancelAttack(game);
                break;
        }
    }

    /** The attacker pays Force or the attack is canceled. */
    private void askToPay(SwccgGame game, Duelist attacker, int amount, Zone to) {
        String cost = (to == Zone.LOST_PILE ? "Lose " : "Use ") + amount + " Force";
        if (force(game, attacker) < amount) {
            cancelAttack(game);
            return;
        }
        ask(game, attacker, "pick", cost + ", or your attack is canceled", List.of(
                new DuelOption("keep", "pay", "Go on", null, cost, null),
                new DuelOption("pass", "giveUp", "Let it be canceled", null, null, null)), index -> _todo.addFirst(g -> {
            if (index != 0) {
                cancelAttack(g);
                return;
            }
            payForce(g, attacker, amount, to);
            g.getGameState().sendMessage(attacker.getSeat() + (to == Zone.LOST_PILE ? " loses " : " uses ") + amount + " Force");
            _table.event(g, "answer", attacker).with("amount", amount).text(attacker.getName() + (to == Zone.LOST_PILE ? " loses " : " uses ") + amount + " Force and goes on.");
        }));
    }

    private void cancelAttack(SwccgGame game) {
        Duelist attacker = _table.getAttacker();
        String text = possessive(attacker.getName()) + " " + _table.getAttack().getName().toLowerCase(Locale.ROOT) + " is canceled.";
        game.getGameState().sendMessage(text);
        _table.event(game, "canceledAttack", attacker).with("kind", _table.getAttack().getId()).text(text);
        tell(game, "blocked", attacker);
        endWithoutScore();
    }

    private void forcePush(SwccgGame game, Duelist duelist) {
        Duelist other = _table.getOther(duelist);
        if (other.getCombatCards().isEmpty())
            return;
        PhysicalCard card = other.getCombatCards().get(game.getGameState().getRandom().nextInt(other.getCombatCards().size()));
        DuelShownCard shownCard = shown(card);
        boolean success = destinyNumber(card) > 4;
        other.shows(card);
        if (success) {
            other.removeCombatCard(card);
            game.getGameState().removeCardsFromZone(List.of(card));
            put(game, card, Zone.RESERVE_DECK);
        } else
            payForce(game, duelist, 1, Zone.LOST_PILE);
        String text = "The combat card is " + title(card) + " (" + number(destinyNumber(card)) + "): " + (success ? "it goes back on the Reserve Deck." : duelist.getName() + " loses 1 Force.");
        game.getGameState().sendMessage(text);
        _table.event(game, "blocked", other).card(shownCard).with("success", success).text(text);
    }

    // ---- the destinies

    /** Each with combat cards chooses whether to use them instead of drawing, both at the same time. */
    private void askForDraws(SwccgGame game) {
        if (_over)
            return;
        _table.setPhase("draw");
        if (_table.getAttack() != Attack.COMBAT)
            return;
        for (Duelist duelist : _table.getDuelists()) {
            List<PhysicalCard> cards = duelist.getCombatCards();
            if (cards.isEmpty())
                continue;
            List<DuelOption> options = new ArrayList<>();
            List<List<PhysicalCard>> uses = new ArrayList<>();
            for (PhysicalCard card : cards) {
                options.add(new DuelOption("combat", "use", "Use " + title(card), "Destiny " + number(destinyNumber(card)) + ", and draw 1.", null, shown(card)));
                uses.add(List.of(card));
            }
            if (cards.size() == 2) {
                options.add(new DuelOption("draw", "useBoth", "Use both combat cards", "Destiny " + number(destinyNumber(cards.get(0))) + " and " + number(destinyNumber(cards.get(1))) + ".", null, null));
                uses.add(cards);
            }
            options.add(new DuelOption("draw", "draw", "Draw 2 destiny", "Keep your combat cards.", null, null));
            uses.add(List.of());
            ask(game, duelist, "draws", "Use combat cards, or draw", options, index -> _using.put(duelist, uses.get(index)));
        }
    }

    private void drawDestinies(SwccgGame game) {
        if (_over)
            return;
        Duelist attacker = _table.getAttacker();
        if (_table.getAttack() == Attack.STRIKE) {
            drawTwo(game, attacker);
            courage(game, attacker);
            if (_table.isStrikeBack() && is(attacker, "mace"))
                extra(game, attacker, "Strikes back", MACE_STRIKES_BACK, "bonus");
            return;
        }
        for (Duelist duelist : List.of(attacker, _table.getOther(attacker)))
            drawTwo(game, duelist);
        // power and bonuses once both have their destinies
        for (Duelist duelist : List.of(attacker, _table.getOther(attacker))) {
            if (_table.getAttack() == Attack.DUEL) {
                extra(game, duelist, duelist.getPower() >= duelist.getAbility() ? "Power" : "Ability", duelist.getDuelNumber(), "base");
                if (duelist == attacker)
                    extra(game, duelist, "Challenge", LightsaberTable.CHALLENGE, "bonus");
                if (duelist.getDuelBonus() != 0)
                    extra(game, duelist, duelist.getName(), duelist.getDuelBonus(), "bonus");
            } else if (duelist.getCombatBonus() != 0)
                extra(game, duelist, duelist.getLightsaber() != null ? title(duelist.getLightsaber()) : duelist.getName(), duelist.getCombatBonus(), "bonus");
            courage(game, duelist);
        }
    }

    /** Luke fights harder when he is behind. */
    private void courage(SwccgGame game, Duelist duelist) {
        int behind = _table.getOther(duelist).getRounds() - duelist.getRounds();
        if (is(duelist, "luke") && behind > 0)
            extra(game, duelist, "Courage", behind, "bonus");
    }

    private void drawTwo(SwccgGame game, Duelist duelist) {
        duelist.startDrawing();
        List<DuelShownCard> shown = new ArrayList<>();
        for (PhysicalCard card : _using.getOrDefault(duelist, List.of())) {
            duelist.removeCombatCard(card);
            game.getGameState().removeCardsFromZone(List.of(card));
            shown.add(count(game, duelist, card, "combat", 0));
        }
        boolean chooses = _clinging && duelist != _table.getAttacker();
        List<PhysicalCard> drawn = new ArrayList<>();
        while (shown.size() + drawn.size() < (chooses ? 3 : 2)) {
            PhysicalCard card = takeTopOfReserve(game, duelist);
            if (card == null)
                break;
            drawn.add(card);
        }
        PhysicalCard left = chooses ? drawn.stream().min(Comparator.comparing(LightsaberGameProcess::destinyNumber)).orElse(null) : null;
        for (PhysicalCard card : drawn)
            if (card == left) {
                put(game, card, Zone.USED_PILE);
                duelist.shows(card);
            } else
                shown.add(count(game, duelist, card, "deck", 0));
        _table.event(game, "draw", duelist).cards(shown).with("value", duelist.getTotal())
                .text(duelist.getName() + (shown.isEmpty() ? " has no card left to draw." : ": " + words(shown) + (left != null ? " (" + title(left) + ", " + number(destinyNumber(left)) + ", is left out)" : "") + "."));
    }

    /** One destiny counts for a duelist; its card goes to the Used Pile. */
    private DuelShownCard count(SwccgGame game, Duelist duelist, PhysicalCard card, String source, float change) {
        float value = destinyNumber(card) + change;
        if (_table.getAttack() == Attack.STRIKE && duelist == _table.getAttacker())
            value += duelist.getStrikeBonus() - (_dodged ? DODGE : 0);
        else if (_table.getAttack() == Attack.DUEL && duelist == _table.getAttacker() && _thrown)
            value++;
        value = Math.max(0, value);
        DuelShownCard shownCard = shown(card, value, source);
        duelist.addDestiny(new Duelist.Destiny(shownCard, value));
        put(game, card, Zone.USED_PILE);
        duelist.shows(card);
        game.getGameState().sendMessage(duelist.getSeat() + ("combat".equals(source) ? " uses the combat card " : " draws destiny ") + GameUtils.getCardLink(card) + ": " + number(value));
        return shownCard;
    }

    private void extra(SwccgGame game, Duelist duelist, String label, float value, String type) {
        duelist.addExtra(label, value);
        String text = duelist.getName() + (value < 0 ? " subtracts " : " adds ") + number(Math.abs(value)) + " (" + label + ").";
        _table.event(game, type, duelist).with("value", value).with("label", label).text(text);
        game.getGameState().sendMessage(text);
    }

    // ---- the clash: whoever is behind presses, plays a card or yields

    private void clash(SwccgGame game) {
        if (_over)
            return;
        _table.setPhase("clash");
        for (Duelist duelist : _table.getDuelists())
            foresee(game, duelist);
        Duelist attacker = _table.getAttacker();
        Duelist leader = _table.getLeader();
        if (leader == null) {
            for (Duelist duelist : List.of(attacker, _table.getOther(attacker)))
                if (!_passed.contains(duelist)) {
                    askInClash(game, duelist, true);
                    return;
                }
            _table.event(game, "tie", null).with("value", attacker.getTotal()).text("A tie: nobody wins this exchange.");
            game.getGameState().sendMessage("A tie: nobody wins this exchange");
            tell(game, "tie", attacker);
            tell(game, "tie", _table.getOther(attacker));
            endWithoutScore();
            return;
        }
        askInClash(game, _table.getOther(leader), false);
    }

    private void askInClash(SwccgGame game, Duelist duelist, boolean tie) {
        List<DuelOption> options = new ArrayList<>();
        List<Step> steps = new ArrayList<>();
        for (PhysicalCard card : hand(game, duelist)) {
            FightCard fightCard = fightCard(card);
            if (fightCard != null && canPlayInClash(game, duelist, fightCard, tie))
                addCard(options, steps, card, fightCard, clashDetail(game, duelist, fightCard), g -> {
                    _passed.clear();
                    _todo.addFirst(this::clash);
                    play(g, duelist, card, fightCard, h -> playedInClash(h, duelist, fightCard, title(card)));
                });
        }
        addClashAbility(duelist, options, steps);
        int price = _table.getPressPrice();
        boolean parries = _table.getAttack() == Attack.STRIKE && duelist != _table.getAttacker();
        boolean presses = _table.canPress(duelist, force(game, duelist));
        if (presses)
            options.add(0, new DuelOption("press", "press", parries ? "Parry" : "Press the attack", parries ? "Draw 1 destiny and subtract it from the strike." : "Draw 1 more destiny.", "Use " + price + " Force", null));
        if (presses)
            steps.add(0, g -> press(g, duelist, price, parries));
        if (options.isEmpty()) {
            nothingMore(game, duelist, tie);
            return;
        }
        options.add(new DuelOption("yield", "yield", tie ? "Play nothing" : "Yield", tie ? "It stays a tie." : _table.getAttack() == Attack.STRIKE && duelist == _table.getAttacker() ? "The strike misses." : "They win the round.", null, null));
        ask(game, duelist, "clash", tie ? "A tie: press, play a card, or let it be" : behindBy(duelist), options, index -> {
            if (index < steps.size())
                _todo.addFirst(steps.get(index));
            else
                _todo.addFirst(g -> {
                    if (!tie)
                        _table.event(g, "yield", duelist).text(duelist.getName() + " yields.");
                    nothingMore(g, duelist, tie);
                });
        });
    }

    private void press(SwccgGame game, Duelist duelist, int price, boolean parries) {
        _passed.clear();
        _todo.addFirst(this::clash);
        payForce(game, duelist, price, Zone.USED_PILE);
        duelist.press();
        String text = duelist.getName() + (parries ? " parries" : " presses") + ", using " + price + " Force.";
        game.getGameState().sendMessage(text);
        _table.event(game, "press", duelist).with("amount", price).with("parry", parries).text(text);
        tell(game, "press", duelist);
        // The Emperor's will is stronger than his arm
        int more = is(duelist, "emperor") ? 1 : 0;
        if (parries)
            subtract(game, duelist, "Parry", more);
        else
            addDestiny(game, duelist, more);
    }

    /** Draws destiny and subtracts it from the strike. */
    private void subtract(SwccgGame game, Duelist duelist, String label, int more) {
        Duelist other = _table.getOther(duelist);
        PhysicalCard card = takeTopOfReserve(game, duelist);
        if (card == null)
            return;
        float value = destinyNumber(card) + more;
        put(game, card, Zone.USED_PILE);
        duelist.shows(card);
        game.getGameState().sendMessage(duelist.getSeat() + " draws destiny " + GameUtils.getCardLink(card) + ": " + number(value));
        other.addExtra(label, -value);
        _table.event(game, "bonus", other).card(shown(card)).with("value", -value).with("label", label).text(title(card) + ": " + number(value) + " is subtracted from the strike.");
    }

    private String behindBy(Duelist duelist) {
        Duelist attacker = _table.getAttacker();
        if (_table.getAttack() == Attack.STRIKE)
            return duelist == attacker ? "Your strike misses: " + number(attacker.getTotal()) + ", needs more than " + _table.getNeed()
                    : "The strike hits: " + number(attacker.getTotal()) + " against defense " + _table.getNeed();
        return "You are behind, " + number(duelist.getTotal()) + " to " + number(_table.getOther(duelist).getTotal());
    }

    private void nothingMore(SwccgGame game, Duelist duelist, boolean tie) {
        if (tie) {
            _passed.add(duelist);
            _todo.addFirst(this::clash);
            return;
        }
        Duelist attacker = _table.getAttacker();
        if (_table.getAttack() == Attack.STRIKE && duelist == attacker) {
            String text = attacker.getName() + " misses: " + number(attacker.getTotal()) + ", needed more than " + _table.getNeed() + ".";
            _table.event(game, "miss", attacker).with("value", attacker.getTotal()).with("need", _table.getNeed()).text(text);
            game.getGameState().sendMessage(text);
            tell(game, "blocked", attacker);
            if (!_table.isStrikeBack() && _table.getOther(attacker).canStrike())
                _todo.addFirst(g -> strikeBack(g, _table.getOther(attacker)));
            else
                endWithoutScore();
            return;
        }
        score(game, _table.getOther(duelist));
    }

    private boolean canPlayInClash(SwccgGame game, Duelist duelist, FightCard fightCard, boolean tie) {
        Duelist other = _table.getOther(duelist);
        boolean attacking = duelist == _table.getAttacker();
        if (!fightCard.isFor(_table.getAttack()) || force(game, duelist) < fightCard.getForce())
            return false;
        switch (fightCard.getWhen()) {
            case BEHIND:
                break;
            case BEHIND_ATTACKING:
                if (!attacking)
                    return false;
                break;
            case BEHIND_DEFENDING:
                if (attacking)
                    return false;
                break;
            default:
                return false;
        }
        switch (fightCard) {
            case HOUJIX:
            case GHHHK:
                return !tie && !_table.canPress(duelist, force(game, duelist)) && !(_table.getAttack() == Attack.STRIKE && attacking);
            case A_JEDIS_RESILIENCE:
                return !tie;
            case FORCE_LIGHTNING:
                return is(duelist, "emperor");
            case STRIKE_BLOCKED:
            case BLOW_PARRIED:
                return other.getUsedCombatCard() != null;
            case GLANCING_BLOW:
            case END_THIS_DESTRUCTIVE_CONFLICT:
                return other.getDestiny(true) != null;
            case A_JEDIS_PATIENCE:
                return duelist.getDestiny(false) != null;
            case SMOKE_SCREEN:
                return duelist.getDestiny(false) != null && duelist.getDestiny(false).getValue() < duelist.getAbility();
            case A_JEDIS_FOCUS:
                return destinyNumber(game.getGameState().getTopOfLostPile(duelist.getSeat())) > 0;
            default:
                return true;
        }
    }

    /** What the card would do right now, with the numbers. */
    private String clashDetail(SwccgGame game, Duelist duelist, FightCard fightCard) {
        Duelist other = _table.getOther(duelist);
        switch (fightCard) {
            case STRIKE_BLOCKED:
            case BLOW_PARRIED:
                return "Cancel their combat card " + other.getUsedCombatCard().getCard().title() + " (" + number(other.getUsedCombatCard().getValue()) + "). They draw destiny instead, minus 1.";
            case GLANCING_BLOW:
            case END_THIS_DESTRUCTIVE_CONFLICT:
                return "Cancel their " + other.getDestiny(true).getCard().title() + " (" + number(other.getDestiny(true).getValue()) + ").";
            case A_JEDIS_PATIENCE:
                return "Cancel your " + number(duelist.getDestiny(false).getValue()) + " and draw another.";
            case SMOKE_SCREEN:
                return "Your ability, " + duelist.getAbility() + ", in place of your " + number(duelist.getDestiny(false).getValue()) + ".";
            case A_JEDIS_FOCUS: {
                PhysicalCard top = game.getGameState().getTopOfLostPile(duelist.getSeat());
                return "Add " + number(destinyNumber(top)) + ": " + title(top) + " is on top of your Lost Pile.";
            }
            default:
                return null;
        }
    }

    private void addClashAbility(Duelist duelist, List<DuelOption> options, List<Step> steps) {
        if (duelist.isPerkUsed())
            return;
        if (is(duelist, "quigon") && duelist.getDestiny(false) != null && (_table.getAttack() != Attack.STRIKE || duelist == _table.getAttacker()))
            add(options, steps, "ability", "redraw", "Redraw a destiny", "Cancel your " + number(duelist.getDestiny(false).getValue()) + " and draw another. Once a round.", null, shown(duelist.getCharacter()), g -> {
                ability(g, duelist, "redraws a destiny");
                redraw(g, duelist);
            });
        if (is(duelist, "maul") && _table.getAttack() == Attack.STRIKE && duelist == _table.getAttacker())
            add(options, steps, "ability", "again", "Strike again", "Draw 2 new destiny. Once a round.", null, shown(duelist.getLightsaber()), g -> {
                ability(g, duelist, "strikes again with the other blade");
                duelist.clearExchange();
                drawTwo(g, duelist);
            });
    }

    private void ability(SwccgGame game, Duelist duelist, String what) {
        duelist.setPerkUsed(true);
        _passed.clear();
        _todo.addFirst(this::clash);
        game.getGameState().sendMessage(duelist.getSeat() + " " + what);
        _table.event(game, "ability", duelist).card(shown(duelist.getCharacter())).text(duelist.getName() + " " + what + ".");
    }

    private void playedInClash(SwccgGame game, Duelist duelist, FightCard fightCard, String title) {
        Duelist other = _table.getOther(duelist);
        switch (fightCard) {
            case SWING_AND_A_MISS: {
                subtract(game, duelist, title, 0);
                break;
            }
            case A_JEDIS_FOCUS: {
                PhysicalCard top = game.getGameState().getTopOfLostPile(duelist.getSeat());
                // A Jedi's Focus itself is lost when played: the card under it was the one meant
                List<PhysicalCard> lost = game.getGameState().getLostPile(duelist.getSeat());
                if (FightCard.A_JEDIS_FOCUS == fightCard(top) && lost.size() > 1)
                    top = lost.get(1);
                extra(game, duelist, title(top), destinyNumber(top), "bonus");
                break;
            }
            case A_JEDIS_PATIENCE:
                redraw(game, duelist);
                break;
            case COURAGE_OF_A_SKYWALKER:
            case THE_FORCE_IS_STRONG_WITH_THIS_ONE:
            case FOCUSED_ATTACK:
            case I_HAVE_YOU_NOW:
            case RELEASE_YOUR_ANGER:
                addDestiny(game, duelist, 0);
                break;
            case GLANCING_BLOW:
            case END_THIS_DESTRUCTIVE_CONFLICT:
                cancelDestiny(game, other, other.getDestiny(true));
                break;
            case STRIKE_BLOCKED:
            case BLOW_PARRIED:
                cancelDestiny(game, other, other.getUsedCombatCard());
                addDestiny(game, other, -1);
                break;
            case SMOKE_SCREEN:
                cancelDestiny(game, duelist, duelist.getDestiny(false));
                extra(game, duelist, "Ability", duelist.getAbility(), "bonus");
                break;
            case DONT_TREAD_ON_ME:
            case SURFACE_DEFENSE:
            case VADERS_ANGER:
            case THE_EBB_OF_BATTLE:
                extra(game, duelist, title, 1, "bonus");
                break;
            case DARK_STRIKE:
                extra(game, duelist, title, 3, "bonus");
                break;
            case FORCE_LIGHTNING:
                _table.setNeed(_table.getNeed() - FORCE_LIGHTNING);
                _table.event(game, "bonus", other).with("need", _table.getNeed()).with("label", "Force Lightning").text(possessive(other.getName()) + " defense value is " + _table.getNeed() + ".");
                break;
            case A_JEDIS_RESILIENCE:
            case HOUJIX:
            case GHHHK:
                game.getGameState().sendMessage("Nobody wins this exchange");
                _table.event(game, "saved", duelist).text(duelist.getName() + " gets away: nobody wins this exchange.");
                tell(game, "blocked", other);
                endWithoutScore();
                break;
            default:
                break;
        }
    }

    private void addDestiny(SwccgGame game, Duelist duelist, float change) {
        PhysicalCard card = takeTopOfReserve(game, duelist);
        if (card == null)
            return;
        DuelShownCard shownCard = count(game, duelist, card, "added", change);
        _table.event(game, "added", duelist).card(shownCard).with("value", shownCard.value()).text(duelist.getName() + " adds " + words(List.of(shownCard)) + ".");
    }

    private void cancelDestiny(SwccgGame game, Duelist duelist, Duelist.Destiny destiny) {
        if (destiny == null)
            return;
        destiny.cancel();
        String text = possessive(duelist.getName()) + " " + destiny.getCard().title() + " (" + number(destiny.getValue()) + ") is canceled.";
        game.getGameState().sendMessage(text);
        _table.event(game, "removed", duelist).card(destiny.getCard()).with("value", destiny.getValue()).text(text);
    }

    private void redraw(SwccgGame game, Duelist duelist) {
        cancelDestiny(game, duelist, duelist.getDestiny(false));
        addDestiny(game, duelist, 0);
    }

    // ---- playing cards, and canceling them

    /** Plays a fight card: it leaves the hand, its Force is paid, and it does what it does unless the other one cancels it. */
    private void play(SwccgGame game, Duelist duelist, PhysicalCard card, FightCard fightCard, Step effect) {
        DuelShownCard shownCard = putAway(game, duelist, card, fightCard);
        _todo.addFirst(g -> mayBeCanceled(g, duelist, shownCard, fightCard, effect));
    }

    private DuelShownCard putAway(SwccgGame game, Duelist duelist, PhysicalCard card, FightCard fightCard) {
        DuelShownCard shownCard = shown(card);
        payForce(game, duelist, fightCard.getForce(), fightCard.isForceLost() ? Zone.LOST_PILE : Zone.USED_PILE);
        game.getGameState().removeCardsFromZone(List.of(card));
        put(game, card, fightCard.isLostWhenPlayed() ? Zone.LOST_PILE : Zone.USED_PILE);
        duelist.shows(card);
        game.getGameState().sendMessage(duelist.getSeat() + " plays " + GameUtils.getCardLink(card));
        _table.event(game, "play", duelist).card(shownCard).with("amount", fightCard.getForce()).with("short", fightCard.getText()).text(duelist.getName() + " plays " + shownCard.title() + ".");
        return shownCard;
    }

    private void mayBeCanceled(SwccgGame game, Duelist duelist, DuelShownCard played, FightCard fightCard, Step effect) {
        Duelist other = _table.getOther(duelist);
        List<DuelOption> options = new ArrayList<>();
        List<Step> steps = new ArrayList<>();
        Set<String> offered = new HashSet<>();
        for (PhysicalCard card : hand(game, other)) {
            FightCard canceler = fightCard(card);
            if (canceler == null || !offered.add(card.getBlueprintId(true)))
                continue;
            if (canceler.cancels(fightCard))
                add(options, steps, "cancel", "cancel", "Cancel it with " + title(card), null, null, shown(card), g -> {
                    DuelShownCard shownCard = putAway(g, other, card, canceler);
                    canceled(g, other, duelist, shownCard, played);
                });
            else if (canceler.isSense() && !fightCard.isSense() && !fightCard.isImmuneToSense())
                add(options, steps, "cancel", "sense", "Cancel it with Sense", "Draw destiny: less than your ability (" + other.getAbility() + ") cancels it.", null, shown(card), g -> {
                    DuelShownCard sense = putAway(g, other, card, canceler);
                    // Control may answer Sense
                    _todo.addFirst(h -> mayBeCanceled(h, other, sense, canceler, i -> sense(i, other, duelist, sense, played, effect)));
                    _afterCanceledSense = effect;
                });
        }
        if (options.isEmpty()) {
            _todo.addFirst(effect);
            return;
        }
        options.add(new DuelOption("keep", "allow", "Let it happen", null, null, null));
        ask(game, other, "cancel", duelist.getName() + " plays " + played.title(), options, index -> _todo.addFirst(index < steps.size() ? steps.get(index) : effect));
    }

    /** What still happens when Control cancels the Sense that was played against it. */
    private Step _afterCanceledSense;

    private void canceled(SwccgGame game, Duelist canceler, Duelist owner, DuelShownCard with, DuelShownCard card) {
        String text = card.title() + " is canceled by " + with.title() + ".";
        game.getGameState().sendMessage(text);
        _table.event(game, "cancel", canceler).target(owner.getSeat()).card(card).cards(List.of(with)).text(text);
        tell(game, "canceled", owner);
        FightCard fightCard = FightCard.forBlueprint(card.blueprintId());
        if (fightCard != null && fightCard.isSense() && _afterCanceledSense != null) {
            _todo.addFirst(_afterCanceledSense);
            _afterCanceledSense = null;
        }
    }

    private void sense(SwccgGame game, Duelist duelist, Duelist owner, DuelShownCard sense, DuelShownCard played, Step effect) {
        PhysicalCard card = takeTopOfReserve(game, duelist);
        float value = card == null ? 99 : destinyNumber(card);
        boolean success = value < duelist.getAbility();
        if (card != null) {
            put(game, card, Zone.USED_PILE);
            duelist.shows(card);
            String text = "Sense: destiny " + number(value) + ", needs less than " + duelist.getAbility() + ". " + (success ? "It works." : "It fails.");
            game.getGameState().sendMessage(text);
            _table.event(game, "sense", duelist).card(shown(card)).with("value", value).with("need", duelist.getAbility()).with("success", success).text(text);
        }
        if (success)
            canceled(game, duelist, owner, sense, played);
        else
            _todo.addFirst(effect);
    }

    // ---- the end of an exchange, a round and the match

    /** Nobody wins the round yet: the other one attacks next. */
    private void endWithoutScore() {
        _over = true;
        _next = _table.getOther(_first);
        _todo.clear();
        if (_table.getExchange() >= MOST_EXCHANGES) {
            Duelist first = _table.getDuelists().get(0);
            Duelist second = _table.getDuelists().get(1);
            _todo.add(g -> finish(g, first.getRounds() == second.getRounds() ? _next : first.getRounds() > second.getRounds() ? first : second));
        } else
            _todo.add(this::startExchange);
    }

    private void score(SwccgGame game, Duelist winner) {
        Duelist loser = _table.getOther(winner);
        Attack attack = _table.getAttack();
        float by = attack == Attack.STRIKE ? winner.getTotal() - _table.getNeed() : winner.getTotal() - loser.getTotal();
        _over = true;
        winner.winRound();
        String text = attack == Attack.STRIKE ? winner.getName() + " hits, " + number(winner.getTotal()) + " against defense " + _table.getNeed()
                : winner.getName() + " wins the " + attack.getName().toLowerCase(Locale.ROOT) + ", " + number(winner.getTotal()) + " to " + number(loser.getTotal());
        text += ". Round " + _table.getRound() + " is won.";
        game.getGameState().sendMessage(text);
        _table.event(game, "score", winner).target(loser.getSeat()).with("kind", attack.getId()).with("value", by).text(text);
        _todo.clear();
        if (winner.getRounds() >= _table.getTarget()) {
            _todo.add(g -> finish(g, winner));
            return;
        }
        tell(game, "hit", winner);
        tell(game, "gotHit", loser);
        if (winner.getRounds() == _table.getTarget() - 1) {
            tell(game, "ahead", winner);
            tell(game, "behind", loser);
        }
        // The one who lost the round attacks first, with one more card
        _next = loser;
        if (hand(game, loser).size() < LightsaberTable.MOST_CARDS) {
            PhysicalCard card = drawIntoHand(game, loser);
            if (card != null)
                _table.event(game, "tookCard", loser).cards(List.of(shown(card))).onlyForSeat().text(loser.getName() + " draws a card.");
        }
        if (is(loser, "ben"))
            comeBack(game, loser);
        _todo.add(this::startRound);
    }

    /** Ben Kenobi: strike him down and he becomes more powerful. */
    private void comeBack(SwccgGame game, Duelist duelist) {
        List<DuelShownCard> drawn = new ArrayList<>();
        for (int i = 0; i < BEN_COMES_BACK; i++) {
            activate(game, duelist);
            PhysicalCard card = hand(game, duelist).size() < LightsaberTable.MOST_CARDS ? drawIntoHand(game, duelist) : null;
            if (card != null)
                drawn.add(shown(card));
        }
        String text = duelist.getName() + " comes back stronger: " + BEN_COMES_BACK + " Force and " + drawn.size() + " card" + GameUtils.s(drawn.size()) + ".";
        game.getGameState().sendMessage(text);
        _table.event(game, "ability", duelist).card(shown(duelist.getCharacter())).text(text);
        if (!drawn.isEmpty())
            _table.event(game, "tookCard", duelist).cards(drawn).onlyForSeat().text(duelist.getName() + " draws " + drawn.size() + " card" + GameUtils.s(drawn.size()) + ".");
    }

    private void finish(SwccgGame game, Duelist winner) {
        Duelist loser = _table.getOther(winner);
        String summary = winner.getName() + " wins the match, " + winner.getRounds() + " to " + loser.getRounds() + ".";
        _table.event(game, "finish", winner).target(loser.getSeat()).text(summary);
        tell(game, "win", winner);
        tell(game, "lose", loser);
        _table.finished(winner.getSeat(), summary);
        game.endLightsaberTable(winner.getSeat(), summary);
    }

    // ---- pieces

    private void ask(SwccgGame game, Duelist duelist, String about, String text, List<DuelOption> options, IntConsumer chosen) {
        List<DuelOption> asked = List.copyOf(options);
        String[] labels = new String[asked.size()];
        for (int i = 0; i < labels.length; i++) {
            DuelOption option = asked.get(i);
            labels[i] = option.label() + (option.cost() != null ? " (" + option.cost() + ")" : "");
        }
        _table.setOptions(duelist.getSeat(), about, asked);
        game.getUserFeedback().sendAwaitingDecision(duelist.getSeat(), new MultipleChoiceAwaitingDecision(text, labels) {
            @Override
            protected void validDecisionMade(int index, String result) {
                _table.setOptions(duelist.getSeat(), null, null);
                chosen.accept(index);
            }
        });
    }

    private static void add(List<DuelOption> options, List<Step> steps, String kind, String action, String label, String detail, String cost, DuelShownCard card, Step step) {
        // the steps stand beside the first options; "yield" and "pass" come after them
        options.add(new DuelOption(kind, action, label, detail, cost, card));
        steps.add(step);
    }

    private static void addCard(List<DuelOption> options, List<Step> steps, PhysicalCard card, FightCard fightCard, String detail, Step step) {
        add(options, steps, "card", fightCard.name().toLowerCase(Locale.ROOT), title(card), detail != null ? detail : fightCard.getText(), fightCard.getCost(), shown(card), step);
    }

    private void tell(SwccgGame game, String event, Duelist duelist) {
        _table.getListener().onDuelEvent(game, _table, event, duelist.getSeat());
    }

    private static boolean is(Duelist duelist, String id) {
        return id.equals(duelist.getId());
    }

    private void activate(SwccgGame game, Duelist duelist) {
        PhysicalCard card = takeTopOfReserve(game, duelist);
        if (card != null)
            put(game, card, Zone.FORCE_PILE);
    }

    private PhysicalCard drawIntoHand(SwccgGame game, Duelist duelist) {
        PhysicalCard card = takeTopOfReserve(game, duelist);
        if (card != null) {
            put(game, card, Zone.HAND);
            duelist.sees(card);
        }
        return card;
    }

    /** Pays Force from the Force Pile: used Force goes to the Used Pile, lost Force to the Lost Pile. */
    private static void payForce(SwccgGame game, Duelist duelist, int amount, Zone to) {
        for (int i = 0; i < amount && force(game, duelist) > 0; i++) {
            PhysicalCard card = game.getGameState().getTopOfForcePile(duelist.getSeat());
            game.getGameState().removeCardsFromZone(List.of(card));
            put(game, card, to);
        }
    }

    /** The top card of the Reserve Deck, taken off it; the Used Pile (at last the Lost Pile) goes under it when it is empty. */
    private static PhysicalCard takeTopOfReserve(SwccgGame game, Duelist duelist) {
        GameState gameState = game.getGameState();
        String seat = duelist.getSeat();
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

    private static PhysicalCard inReserve(SwccgGame game, Duelist duelist, FightCard fightCard) {
        for (PhysicalCard card : game.getGameState().getReserveDeck(duelist.getSeat()))
            if (fightCard(card) == fightCard)
                return card;
        return null;
    }

    private static List<PhysicalCard> hand(SwccgGame game, Duelist duelist) {
        return new ArrayList<>(game.getGameState().getHand(duelist.getSeat()));
    }

    private static int force(SwccgGame game, Duelist duelist) {
        return game.getGameState().getForcePile(duelist.getSeat()).size();
    }

    private static FightCard fightCard(PhysicalCard card) {
        return card == null ? null : FightCard.forBlueprint(card.getBlueprintId(true));
    }

    private static String title(PhysicalCard card) {
        return card.getBlueprint().getTitle();
    }

    public static float destinyNumber(PhysicalCard card) {
        Float destiny = card == null ? null : card.getBlueprint().getDestiny();
        return destiny != null ? destiny : 0;
    }

    private static DuelShownCard shown(PhysicalCard card) {
        return shown(card, null, null);
    }

    private static DuelShownCard shown(PhysicalCard card, Float value, String source) {
        return card == null ? null : new DuelShownCard(card.getCardId(), card.getBlueprintId(true), title(card), card.getBlueprint().getDestiny(), value, source);
    }

    private static String words(List<DuelShownCard> cards) {
        List<String> words = new ArrayList<>();
        for (DuelShownCard card : cards)
            words.add(card.title() + " (" + number(card.value()) + ")");
        return String.join(" and ", words);
    }

    private static String number(float value) {
        return value == Math.rint(value) ? String.valueOf((int) value) : String.valueOf(value);
    }

    private static String possessive(String name) {
        return name + (name.endsWith("s") ? "'" : "'s");
    }
}
