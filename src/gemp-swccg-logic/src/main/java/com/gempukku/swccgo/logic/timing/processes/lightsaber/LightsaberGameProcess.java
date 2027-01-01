package com.gempukku.swccgo.logic.timing.processes.lightsaber;

import com.gempukku.swccgo.common.CardCategory;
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
import com.gempukku.swccgo.logic.lightsaber.EffectKind;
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
    private boolean _over;
    /** Who has played a READY card before this exchange. */
    private final Set<Duelist> _readied = new HashSet<>();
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
        // Darth Sidious has seen it too, and where it went
        other.showsToOther(card);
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
        _readied.clear();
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
            List<PhysicalCard> ready = new ArrayList<>();
            if (!_readied.contains(duelist))
                for (PhysicalCard card : hand(game, duelist)) {
                    FightCard fightCard = fightCard(card);
                    if (fightCard != null && fightCard.getWhen() == FightCard.When.READY && canPlayReady(game, duelist, fightCard)) {
                        ready.add(card);
                        options.add(new DuelOption("card", "ready", title(card), fightCard.getText(), fightCard.getCost(), shown(card)));
                    }
                }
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
                if (index > most + hand.size()) {
                    _todo.addFirst(g -> playReady(g, duelist, ready.get(index - most - 1 - hand.size())));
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

    // ---- READY cards: one before each exchange

    private void playReady(SwccgGame game, Duelist duelist, PhysicalCard card) {
        _todo.addFirst(g -> askToActivate(g, List.of(duelist)));
        FightCard fightCard = fightCard(card);
        // the other one's READY card came first and may have changed things
        if (!canPlayReady(game, duelist, fightCard))
            return;
        _readied.add(duelist);
        play(game, duelist, card, fightCard, g -> {
            for (int i = fightCard.getEffects().size() - 1; i >= 0; i--) {
                FightCard.Effect effect = fightCard.getEffects().get(i);
                _todo.addFirst(h -> ready(h, duelist, effect));
            }
        });
    }

    private boolean canPlayReady(SwccgGame game, Duelist duelist, FightCard fightCard) {
        if (force(game, duelist) < fightCard.getForce())
            return false;
        for (FightCard.Effect effect : fightCard.getEffects())
            if (canReady(game, duelist, effect))
                return true;
        return false;
    }

    private boolean canReady(SwccgGame game, Duelist duelist, FightCard.Effect effect) {
        GameState gameState = game.getGameState();
        int reserve = gameState.getReserveDeckSize(duelist.getSeat());
        int theirs = gameState.getReserveDeckSize(_table.getOther(duelist).getSeat());
        int hand = gameState.getHand(duelist.getSeat()).size();
        switch (effect.kind()) {
            case ARRANGE:
                return reserve > 1;
            case ON_TOP:
                // this card and another
                return hand > 1;
            case UNDER:
                return reserve > 0;
            case DRAW:
                return hand <= LightsaberTable.MOST_CARDS;
            case ACTIVATE:
                return reserve > LightsaberTable.LEFT_IN_RESERVE;
            case RATTLE:
            case PEEK:
                return theirs > 0;
            default:
                return false;
        }
    }

    private void ready(SwccgGame game, Duelist duelist, FightCard.Effect effect) {
        GameState gameState = game.getGameState();
        Duelist other = _table.getOther(duelist);
        List<PhysicalCard> reserve = gameState.getReserveDeck(duelist.getSeat());
        switch (effect.kind()) {
            case ARRANGE:
                arrange(game, duelist, effect.number());
                break;
            case ON_TOP:
                putOnTop(game, duelist);
                break;
            case UNDER: {
                int amount = Math.min(effect.number(), reserve.size());
                for (int i = 0; i < amount; i++) {
                    PhysicalCard card = gameState.getTopOfReserveDeck(duelist.getSeat());
                    gameState.removeCardsFromZone(List.of(card));
                    put(game, card, Zone.USED_PILE);
                }
                String text = duelist.getName() + " puts the top " + (amount == 1 ? "card" : amount + " cards") + " of the Reserve Deck on the Used Pile.";
                gameState.sendMessage(text);
                _table.event(game, "under", duelist).with("amount", amount).text(text);
                break;
            }
            case DRAW: {
                List<DuelShownCard> drawn = new ArrayList<>();
                for (int i = 0; i < effect.number() && hand(game, duelist).size() < LightsaberTable.MOST_CARDS; i++) {
                    PhysicalCard card = drawIntoHand(game, duelist);
                    if (card != null)
                        drawn.add(shown(card));
                }
                String text = duelist.getName() + " draws " + drawn.size() + " card" + GameUtils.s(drawn.size()) + ".";
                gameState.sendMessage(text);
                _table.event(game, "tookCard", duelist).cards(drawn).onlyForSeat().text(text);
                break;
            }
            case ACTIVATE: {
                int amount = Math.max(0, Math.min(effect.number(), reserve.size() - LightsaberTable.LEFT_IN_RESERVE));
                for (int i = 0; i < amount; i++)
                    activate(game, duelist);
                String text = duelist.getName() + " activates " + amount + " more Force.";
                gameState.sendMessage(text);
                _table.event(game, "activate", duelist).with("amount", amount).with("more", true).text(text);
                break;
            }
            case RATTLE: {
                PhysicalCard card = gameState.getTopOfReserveDeck(other.getSeat());
                if (card == null)
                    break;
                gameState.removeCardsFromZone(List.of(card));
                put(game, card, Zone.USED_PILE);
                // it lands face up
                other.shows(card);
                String text = "The top card of " + possessive(other.getName()) + " Reserve Deck, " + title(card) + " (" + number(destinyNumber(card)) + "), goes to the Used Pile.";
                gameState.sendMessage(text);
                _table.event(game, "rattle", duelist).target(other.getSeat()).card(shown(card)).text(text);
                break;
            }
            case PEEK: {
                List<PhysicalCard> theirs = gameState.getReserveDeck(other.getSeat());
                List<DuelShownCard> shown = new ArrayList<>();
                for (PhysicalCard card : theirs.subList(0, Math.min(effect.number(), theirs.size()))) {
                    other.showsToOther(card);
                    shown.add(shown(card));
                }
                String text = duelist.getName() + " looks at the top " + (shown.size() == 1 ? "card" : shown.size() + " cards") + " of " + possessive(other.getName()) + " Reserve Deck.";
                gameState.sendMessage(text);
                _table.event(game, "peek", duelist).target(other.getSeat()).cards(shown).onlyForSeat().text(text);
                break;
            }
            default:
                break;
        }
        foresee(game, duelist);
        foresee(game, other);
    }

    /** Looks at the top cards of the own Reserve Deck and puts one of them on top. */
    private void arrange(SwccgGame game, Duelist duelist, int amount) {
        List<PhysicalCard> reserve = game.getGameState().getReserveDeck(duelist.getSeat());
        List<PhysicalCard> cards = new ArrayList<>(reserve.subList(0, Math.min(amount, reserve.size())));
        if (cards.isEmpty())
            return;
        List<DuelOption> options = new ArrayList<>();
        for (PhysicalCard card : cards) {
            // nobody else can tell any more which of them lies where
            duelist.sees(card);
            options.add(new DuelOption("card", "top", title(card), card == cards.get(0) ? "It stays on top." : "Put it on top: your next destiny is " + number(destinyNumber(card)) + ".", null, shown(card)));
        }
        ask(game, duelist, "pick", "Put one of these on top of your Reserve Deck", options, index -> {
            PhysicalCard card = cards.remove(index);
            cards.add(0, card);
            game.getGameState().removeCardsFromZone(List.of(card));
            put(game, card, Zone.RESERVE_DECK);
            foresee(game, duelist);
            List<DuelShownCard> shown = new ArrayList<>();
            for (PhysicalCard each : cards)
                shown.add(shown(each));
            String text = duelist.getName() + " looks at the top " + cards.size() + " cards of the Reserve Deck and puts one of them on top.";
            game.getGameState().sendMessage(text);
            _table.event(game, "arranged", duelist).cards(shown).onlyForSeat().text(text);
        });
    }

    private void putOnTop(SwccgGame game, Duelist duelist) {
        List<PhysicalCard> cards = hand(game, duelist);
        if (cards.isEmpty())
            return;
        List<DuelOption> options = new ArrayList<>();
        for (PhysicalCard card : cards)
            options.add(new DuelOption("card", "top", title(card), "Put it on top: your next destiny is " + number(destinyNumber(card)) + ".", null, shown(card)));
        ask(game, duelist, "pick", "Put a card from hand on top of your Reserve Deck", options, index -> {
            PhysicalCard card = cards.get(index);
            game.getGameState().removeCardsFromZone(List.of(card));
            put(game, card, Zone.RESERVE_DECK);
            duelist.sees(card);
            foresee(game, duelist);
            String text = duelist.getName() + " puts a card from hand on top of the Reserve Deck.";
            game.getGameState().sendMessage(text);
            _table.event(game, "onTop", duelist).cards(List.of(shown(card))).onlyForSeat().text(text);
        });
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
                add(options, steps, "attack", "duel", Attack.DUEL.getName(), "Each draws 2 destiny. You add " + (attacker.getDuelNumber() + LightsaberTable.CHALLENGE + attacker.getDuelBonus()) + ", they add " + (defender.getDuelNumber() + defender.getDuelBonus()) + ". One more destiny uses only 1 Force.", "Use 1 Force", null,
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
            _table.setThrown();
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
                    || fightCard.getWhen() != FightCard.When.ANSWER)
                continue;
            List<FightCard.Effect> effects = fightCard.getEffects(attack);
            if (effects.stream().noneMatch(this::canAnswer))
                continue;
            addCard(options, steps, card, fightCard, null, g -> {
                _todo.addFirst(h -> askForAnswer(h, defender));
                play(g, defender, card, fightCard, h -> answer(h, defender, effects));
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

    /** Whether it would change anything now: the same thing does not count twice. */
    private boolean canAnswer(FightCard.Effect effect) {
        switch (effect.kind()) {
            case CANCEL:
            case PAY:
            case PAY_LOST:
                return true;
            case LESS:
                return _table.getLess() < effect.number();
            case BEST_OF_3:
                return !_table.isBestOf3();
            case LOWER_WINS:
                return !_table.isLowerWins();
            default:
                return false;
        }
    }

    private void answer(SwccgGame game, Duelist defender, List<FightCard.Effect> effects) {
        Duelist attacker = _table.getAttacker();
        for (FightCard.Effect effect : effects) {
            if (_over || !canAnswer(effect))
                continue;
            switch (effect.kind()) {
                case LESS: {
                    _table.setLess(effect.number());
                    String text = "Each destiny of " + attacker.getName() + " is " + effect.number() + " less in this attack.";
                    game.getGameState().sendMessage(text);
                    _table.event(game, "answer", defender).with("amount", -effect.number()).text(text);
                    break;
                }
                case BEST_OF_3: {
                    _table.setBestOf3();
                    String text = defender.getName() + " will draw 3 destiny and use the best 2.";
                    game.getGameState().sendMessage(text);
                    _table.event(game, "answer", defender).text(text);
                    break;
                }
                case LOWER_WINS: {
                    _table.setLowerWins();
                    String text = "The lower total wins this lightsaber combat.";
                    game.getGameState().sendMessage(text);
                    _table.event(game, "lowerWins", defender).text(text);
                    break;
                }
                case PAY:
                    askToPay(game, attacker, effect.number(), Zone.USED_PILE);
                    break;
                case PAY_LOST:
                    askToPay(game, attacker, effect.number(), Zone.LOST_PILE);
                    break;
                default:
                    cancelAttack(game);
                    break;
            }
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
            _table.event(g, "paid", attacker).with("amount", amount).text(attacker.getName() + (to == Zone.LOST_PILE ? " loses " : " uses ") + amount + " Force and goes on.");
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
            ask(game, duelist, "draws", _table.isLowerWins() ? "The lower total wins: use combat cards, or draw" : "Use combat cards, or draw", options, index -> _using.put(duelist, uses.get(index)));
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
        // only somebody who draws can draw one more
        boolean chooses = _table.isBestOf3() && duelist != _table.getAttacker() && shown.size() < 2;
        List<PhysicalCard> drawn = new ArrayList<>();
        while (shown.size() + drawn.size() < (chooses ? 3 : 2)) {
            PhysicalCard card = takeTopOfReserve(game, duelist);
            if (card == null)
                break;
            drawn.add(card);
        }
        Comparator<PhysicalCard> byDestiny = Comparator.comparing(LightsaberGameProcess::destinyNumber);
        PhysicalCard left = shown.size() + drawn.size() < 3 ? null : drawn.stream().min(_table.isLowerWins() ? byDestiny.reversed() : byDestiny).orElse(null);
        List<DuelShownCard> counted = new ArrayList<>(shown);
        for (PhysicalCard card : drawn)
            if (card == left) {
                put(game, card, Zone.USED_PILE);
                duelist.shows(card);
                shown.add(shown(card, 0f, "left"));
            } else {
                DuelShownCard count = count(game, duelist, card, "deck", 0);
                shown.add(count);
                counted.add(count);
            }
        _table.event(game, "draw", duelist).cards(shown).with("value", duelist.getTotal())
                .text(duelist.getName() + (counted.isEmpty() ? " has no card left to draw." : ": " + words(counted) + (left != null ? " (" + title(left) + ", " + number(destinyNumber(left)) + ", is left out)" : "") + "."));
    }

    /** One destiny counts for a duelist; its card goes to the Used Pile. */
    private DuelShownCard count(SwccgGame game, Duelist duelist, PhysicalCard card, String source, float change) {
        float value = _table.getValue(duelist, destinyNumber(card) + change);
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

    // ---- the clash: whoever is behind draws one more destiny, plays a card or yields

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
            if (fightCard != null && !usable(game, duelist, fightCard, tie).isEmpty())
                addCard(options, steps, card, fightCard, clashDetail(game, duelist, fightCard, tie), g -> {
                    _passed.clear();
                    _todo.addFirst(this::clash);
                    play(g, duelist, card, fightCard, h -> playedInClash(h, duelist, fightCard, title(card), tie));
                });
        }
        addClashAbility(duelist, options, steps);
        int price = _table.getPressPrice();
        boolean parries = _table.getAttack() == Attack.STRIKE && duelist != _table.getAttacker();
        boolean presses = _table.canPress(duelist, force(game, duelist));
        if (presses)
            options.add(0, new DuelOption("press", "press", parries ? "Draw 1 destiny against the strike" : "Draw 1 more destiny", pressDetail(duelist, parries), "Use " + price + " Force", null));
        if (presses)
            steps.add(0, g -> press(g, duelist, price, parries));
        if (options.isEmpty()) {
            nothingMore(game, duelist, tie);
            return;
        }
        options.add(new DuelOption("yield", "yield", tie ? "Play nothing" : "Yield", tie ? "It stays a tie." : _table.getAttack() == Attack.STRIKE && duelist == _table.getAttacker() ? "The strike misses." : "They win the round.", null, null));
        ask(game, duelist, "clash", tie ? "A tie: draw 1 more destiny, play a card, or let it be" : behindBy(duelist), options, index -> {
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

    private String pressDetail(Duelist duelist, boolean parries) {
        String what = parries ? "It is subtracted from the strike" : _table.isLowerWins() ? "It is subtracted from your total" : _table.getAttack() == Attack.STRIKE ? "It adds to your strike" : "It adds to your total";
        String feint = _table.getAttack() == Attack.STRIKE && !parries ? "their defense value is " + LightsaberTable.FEINT_AGAINST_DEFENSE + " less instead"
                : "it cancels " + (_table.isLowerWins() ? "your" : "their") + " highest destiny instead";
        return what + ". A " + (LightsaberTable.FEINT - 1) + " or " + LightsaberTable.FEINT + " is a feint: " + feint + ".";
    }

    private void press(SwccgGame game, Duelist duelist, int price, boolean parries) {
        _passed.clear();
        _todo.addFirst(this::clash);
        payForce(game, duelist, price, Zone.USED_PILE);
        duelist.press();
        String text = duelist.getName() + " uses " + price + " Force to draw 1 " + (parries ? "destiny against the strike." : "more destiny.");
        game.getGameState().sendMessage(text);
        _table.event(game, "press", duelist).with("amount", price).with("parry", parries).text(text);
        tell(game, "press", duelist);
        PhysicalCard card = takeTopOfReserve(game, duelist);
        if (card == null)
            return;
        float printed = destinyNumber(card);
        if (_table.isFeint(duelist, printed))
            feint(game, duelist, card);
        else if (_table.isPressSubtracted(duelist))
            subtract(game, duelist, card, _table.getPressValue(duelist, printed), parries ? "Parry" : "One more destiny");
        else
            addDestiny(game, duelist, card, is(duelist, "emperor") ? 1 : 0);
    }

    /** A low card drawn by pressing: it does not count, but takes away their best. */
    private void feint(SwccgGame game, Duelist duelist, PhysicalCard card) {
        Duelist other = _table.getOther(duelist);
        String text = duelist.getName() + " draws " + title(card) + " (" + number(destinyNumber(card)) + "): a feint";
        put(game, card, Zone.USED_PILE);
        duelist.shows(card);
        if (_table.getAttack() == Attack.STRIKE && duelist == _table.getAttacker()) {
            float less = _table.getFeintValue(duelist);
            _table.setNeed(_table.getNeed() - LightsaberTable.FEINT_AGAINST_DEFENSE);
            text += ". " + possessive(other.getName()) + " defense value is " + _table.getNeed() + " for this strike.";
            game.getGameState().sendMessage(text);
            _table.event(game, "feint", duelist).target(other.getSeat()).card(shown(card)).with("value", less).with("need", _table.getNeed()).text(text);
            return;
        }
        Duelist.Destiny destiny = _table.getFeinted(duelist);
        text += " that cancels " + (_table.isLowerWins() ? "their own " : "") + destiny.getCard().title() + " (" + number(destiny.getValue()) + ").";
        game.getGameState().sendMessage(text);
        _table.event(game, "feint", duelist).target(other.getSeat()).card(shown(card)).with("value", destiny.getValue()).text(text);
        cancelDestiny(game, _table.isLowerWins() ? duelist : other, destiny);
    }

    /** Subtracts a destiny drawn: from the strike against this duelist, or from their own total when the lower one wins. */
    private void subtract(SwccgGame game, Duelist duelist, PhysicalCard card, float value, String label) {
        Duelist from = _table.getAttack() == Attack.STRIKE ? _table.getOther(duelist) : duelist;
        put(game, card, Zone.USED_PILE);
        duelist.shows(card);
        game.getGameState().sendMessage(duelist.getSeat() + " draws destiny " + GameUtils.getCardLink(card) + ": " + number(value));
        from.addExtra(label, -value);
        _table.event(game, "bonus", from).card(shown(card)).with("value", -value).with("label", label)
                .text(title(card) + ": " + number(value) + " is subtracted from " + (from == duelist ? possessive(duelist.getName()) + " total." : "the strike."));
    }

    private String behindBy(Duelist duelist) {
        Duelist attacker = _table.getAttacker();
        if (_table.getAttack() == Attack.STRIKE)
            return duelist == attacker ? "Your strike misses: " + number(attacker.getTotal()) + ", needs more than " + _table.getNeed()
                    : "The strike hits: " + number(attacker.getTotal()) + " against defense " + _table.getNeed();
        return (_table.isLowerWins() ? "The lower total wins, and you are behind, " : "You are behind, ") + number(duelist.getTotal()) + " to " + number(_table.getOther(duelist).getTotal());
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

    /** What the card would do for this duelist now; empty if it can't be played. */
    private List<FightCard.Effect> usable(SwccgGame game, Duelist duelist, FightCard fightCard, boolean tie) {
        boolean attacking = duelist == _table.getAttacker();
        FightCard.When when = fightCard.getWhen();
        if (force(game, duelist) < fightCard.getForce() || !when.isBehind()
                || when == FightCard.When.BEHIND_ATTACKING && !attacking || when == FightCard.When.BEHIND_DEFENDING && attacking)
            return List.of();
        List<FightCard.Effect> usable = new ArrayList<>();
        for (FightCard.Effect effect : fightCard.getEffects(_table.getAttack()))
            if (canUse(game, duelist, effect, tie))
                usable.add(effect);
        return usable;
    }

    private boolean canUse(SwccgGame game, Duelist duelist, FightCard.Effect effect, boolean tie) {
        Duelist other = _table.getOther(duelist);
        boolean strike = _table.getAttack() == Attack.STRIKE;
        boolean attacking = duelist == _table.getAttacker();
        if (effect.kind() == EffectKind.AWAY)
            return !tie && !(strike && attacking);
        // everything else makes the own total higher or the other's lower, which only helps the other when the lower one wins
        if (_table.isLowerWins())
            return false;
        Duelist.Destiny lowest = duelist.getDestiny(false);
        switch (effect.kind()) {
            case ADD:
            case ADD_DESTINY:
                return !strike || attacking;
            case ADD_LOST:
                return (!strike || attacking) && destinyNumber(game.getGameState().getTopOfLostPile(duelist.getSeat())) > 0;
            case REDRAW:
                return lowest != null;
            case ABILITY:
                return lowest != null && lowest.getValue() < duelist.getAbility();
            case CANCEL_HIGHEST:
                return other.getDestiny(true) != null;
            case CANCEL_COMBAT_CARD:
                return other.getUsedCombatCard() != null;
            case NEED:
                return strike && attacking;
            case SUBTRACT:
            case SUBTRACT_DESTINY:
                return strike && !attacking;
            default:
                return false;
        }
    }

    /** What the card would do right now, with the numbers. */
    private String clashDetail(SwccgGame game, Duelist duelist, FightCard fightCard, boolean tie) {
        Duelist other = _table.getOther(duelist);
        List<String> details = new ArrayList<>();
        for (FightCard.Effect effect : usable(game, duelist, fightCard, tie))
            switch (effect.kind()) {
                case CANCEL_COMBAT_CARD:
                    details.add("Cancel their combat card " + other.getUsedCombatCard().getCard().title() + " (" + number(other.getUsedCombatCard().getValue()) + "). They draw destiny instead" + (effect.number() > 0 ? ", minus " + effect.number() : "") + ".");
                    break;
                case CANCEL_HIGHEST:
                    details.add("Cancel their " + other.getDestiny(true).getCard().title() + " (" + number(other.getDestiny(true).getValue()) + ").");
                    break;
                case REDRAW:
                    details.add("Cancel your " + number(duelist.getDestiny(false).getValue()) + " and draw another.");
                    break;
                case ABILITY:
                    details.add("Your ability, " + duelist.getAbility() + ", in place of your " + number(duelist.getDestiny(false).getValue()) + ".");
                    break;
                case ADD_LOST: {
                    PhysicalCard top = game.getGameState().getTopOfLostPile(duelist.getSeat());
                    details.add("Add " + number(destinyNumber(top)) + ": " + title(top) + " is on top of your Lost Pile.");
                    break;
                }
                default:
                    // its text says it already
                    return null;
            }
        return String.join(" ", details);
    }

    private void addClashAbility(Duelist duelist, List<DuelOption> options, List<Step> steps) {
        if (duelist.isPerkUsed())
            return;
        if (is(duelist, "quigon") && worst(duelist) != null)
            add(options, steps, "ability", "redraw", "Redraw a destiny", "Cancel your " + number(worst(duelist).getValue()) + " and draw another. Once a round.", null, shown(duelist.getCharacter()), g -> {
                ability(g, duelist, "redraws a destiny");
                redraw(g, duelist);
            });
        if (is(duelist, "maul") && _table.getAttack() == Attack.STRIKE && duelist == _table.getAttacker())
            add(options, steps, "ability", "again", "Strike again", "Draw 2 new destiny. Once a round.", null, shown(duelist.getLightsaber()), g -> {
                ability(g, duelist, "strikes again with the other blade");
                duelist.clearExchange();
                // it is a new strike
                _table.setNeed(_table.getOther(duelist).getDefense());
                drawTwo(g, duelist);
            });
    }

    /** The destiny that serves the duelist least: the lowest, or the highest when the lower total wins. */
    private Duelist.Destiny worst(Duelist duelist) {
        return duelist.getDestiny(_table.isLowerWins());
    }

    private void ability(SwccgGame game, Duelist duelist, String what) {
        duelist.setPerkUsed(true);
        _passed.clear();
        _todo.addFirst(this::clash);
        game.getGameState().sendMessage(duelist.getSeat() + " " + what);
        _table.event(game, "ability", duelist).card(shown(duelist.getCharacter())).text(duelist.getName() + " " + what + ".");
    }

    private void playedInClash(SwccgGame game, Duelist duelist, FightCard fightCard, String title, boolean tie) {
        for (FightCard.Effect effect : fightCard.getEffects(_table.getAttack()))
            if (!_over && canUse(game, duelist, effect, tie))
                use(game, duelist, fightCard, effect, title);
    }

    private void use(SwccgGame game, Duelist duelist, FightCard fightCard, FightCard.Effect effect, String title) {
        Duelist other = _table.getOther(duelist);
        switch (effect.kind()) {
            case ADD:
                extra(game, duelist, title, effect.number(), "bonus");
                break;
            case ADD_DESTINY:
                addDestiny(game, duelist, effect.number());
                break;
            case ADD_LOST: {
                List<PhysicalCard> lost = game.getGameState().getLostPile(duelist.getSeat());
                PhysicalCard top = lost.get(0);
                // this card itself is lost when played: the card under it was the one meant
                if (fightCard(top) == fightCard && fightCard.isLostWhenPlayed() && lost.size() > 1)
                    top = lost.get(1);
                extra(game, duelist, title(top), destinyNumber(top), "bonus");
                break;
            }
            case REDRAW:
                redraw(game, duelist);
                break;
            case ABILITY:
                cancelDestiny(game, duelist, duelist.getDestiny(false));
                extra(game, duelist, "Ability", duelist.getAbility(), "bonus");
                break;
            case CANCEL_HIGHEST:
                cancelDestiny(game, other, other.getDestiny(true));
                break;
            case CANCEL_COMBAT_CARD:
                cancelDestiny(game, other, other.getUsedCombatCard());
                addDestiny(game, other, -effect.number());
                break;
            case NEED: {
                _table.setNeed(_table.getNeed() - effect.number());
                String text = possessive(other.getName()) + " defense value is " + _table.getNeed() + " for this strike.";
                game.getGameState().sendMessage(text);
                _table.event(game, "bonus", other).with("need", _table.getNeed()).with("label", title).text(text);
                break;
            }
            case SUBTRACT:
                extra(game, other, title, -effect.number(), "bonus");
                break;
            case SUBTRACT_DESTINY: {
                PhysicalCard card = takeTopOfReserve(game, duelist);
                if (card != null)
                    subtract(game, duelist, card, destinyNumber(card) + effect.number(), title);
                break;
            }
            case AWAY:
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
        if (card != null)
            addDestiny(game, duelist, card, change);
    }

    private void addDestiny(SwccgGame game, Duelist duelist, PhysicalCard card, float change) {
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
        cancelDestiny(game, duelist, worst(duelist));
        addDestiny(game, duelist, 0);
    }

    // ---- playing cards, and canceling them

    /** Plays a fight card: it leaves the hand, its Force is paid, and it does what it does unless the other one cancels it. */
    private void play(SwccgGame game, Duelist duelist, PhysicalCard card, FightCard fightCard, Step effect) {
        DuelShownCard shownCard = putAway(game, duelist, card, fightCard);
        // Sense is only for Interrupts
        boolean sensed = !fightCard.isImmuneToSense() && card.getBlueprint().getCardCategory() == CardCategory.INTERRUPT;
        _todo.addFirst(g -> mayBeCanceled(g, duelist, shownCard, fightCard, sensed, effect));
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

    private void mayBeCanceled(SwccgGame game, Duelist duelist, DuelShownCard played, FightCard fightCard, boolean sensed, Step effect) {
        Duelist other = _table.getOther(duelist);
        List<DuelOption> options = new ArrayList<>();
        List<Step> steps = new ArrayList<>();
        Set<String> offered = new HashSet<>();
        for (PhysicalCard card : hand(game, other)) {
            FightCard canceler = fightCard(card);
            if (canceler == null || canceler.getForce() > force(game, other) || !offered.add(card.getBlueprintId(true)))
                continue;
            if (canceler.cancels(fightCard))
                add(options, steps, "cancel", "cancel", "Cancel it with " + title(card), null, canceler.getCost(), shown(card), g -> {
                    DuelShownCard shownCard = putAway(g, other, card, canceler);
                    canceled(g, other, duelist, shownCard, played);
                });
            else if (canceler.isSense() && !fightCard.isSense() && sensed)
                add(options, steps, "cancel", "sense", "Cancel it with Sense", "Draw destiny: " + LightsaberTable.SENSE_DESTINY + " or less cancels it.", canceler.getCost(), shown(card), g -> {
                    DuelShownCard sense = putAway(g, other, card, canceler);
                    // Control may answer Sense
                    _todo.addFirst(h -> mayBeCanceled(h, other, sense, canceler, false, i -> sense(i, other, duelist, sense, played, effect)));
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
        boolean success = value <= LightsaberTable.SENSE_DESTINY;
        if (card != null) {
            put(game, card, Zone.USED_PILE);
            duelist.shows(card);
            String text = "Sense: destiny " + number(value) + ", needs " + LightsaberTable.SENSE_DESTINY + " or less. " + (success ? "It works." : "It fails.");
            game.getGameState().sendMessage(text);
            _table.event(game, "sense", duelist).card(shown(card)).with("value", value).with("need", LightsaberTable.SENSE_DESTINY).with("success", success).text(text);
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
        float by = attack == Attack.STRIKE ? winner.getTotal() - _table.getNeed() : Math.abs(winner.getTotal() - loser.getTotal());
        _over = true;
        winner.winRound();
        String text = attack == Attack.STRIKE ? winner.getName() + " hits, " + number(winner.getTotal()) + " against defense " + _table.getNeed()
                : winner.getName() + " wins the " + attack.getName().toLowerCase(Locale.ROOT) + ", " + number(winner.getTotal()) + " to " + number(loser.getTotal()) + (_table.isLowerWins() ? " (the lower total wins)" : "");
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
