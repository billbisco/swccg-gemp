package com.gempukku.swccgo.logic.timing.processes.sabacc;

import com.gempukku.swccgo.common.Filterable;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.layout.LocationPlacement;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.GameUtils;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.decisions.ArbitraryCardsSelectionDecision;
import com.gempukku.swccgo.logic.decisions.DecisionResultInvalidException;
import com.gempukku.swccgo.logic.decisions.IntegerAwaitingDecision;
import com.gempukku.swccgo.logic.decisions.MultipleChoiceAwaitingDecision;
import com.gempukku.swccgo.logic.effects.PlaceUsedPileOnReserveDeckEffect;
import com.gempukku.swccgo.logic.effects.ShuffleReserveDeckEffect;
import com.gempukku.swccgo.logic.sabacc.SabaccCheatWatch;
import com.gempukku.swccgo.logic.sabacc.SabaccHandResult;
import com.gempukku.swccgo.logic.sabacc.SabaccTable;
import com.gempukku.swccgo.logic.sabacc.SabaccTableListener;
import com.gempukku.swccgo.logic.sabacc.SabaccVariant;
import com.gempukku.swccgo.logic.timing.processes.GameProcess;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * The whole of a sabacc table game (swccg-guild/work#89), in place of the starting effects, starting locations and
 * turns of a normal game. See {@link SabaccTable}.
 *
 * <p>Each call to {@link #process} does one step and returns; the game then plays out any actions the step stacked
 * (a sabacc hand is a stacked action) and any decisions it asked for before calling the next step.</p>
 */
public class SabaccTableGameProcess implements GameProcess {
    private enum Step {SET_TABLE, CHOOSE_PUNTERS_CHARACTER, SEAT_PUNTER, BET, PLAY_HAND, SETTLE, DONE}

    private final SabaccTable _table;
    private final String _dealer;
    private final String _punter;
    private Step _step = Step.SET_TABLE;
    private PhysicalCard _lair;

    private SabaccVariant _variant;
    private PhysicalCard _sabaccInterrupt;
    private PhysicalCard _dealersCharacter;
    private PhysicalCard _puntersCharacter;

    private int _handNumber;
    private int _bet;
    private String _bettor;
    /** Who left the table or ran out of money, or null. */
    private String _leaver;
    private SabaccHandResult _lastResult;
    private int _punterStartingBalance;
    private int _punterBalance;
    private boolean _callAsked;
    private boolean _called;
    private long _callAskedAt;
    /** How long the punter has to tap the switched card (Bill, 28 Dec 2026). */
    static final long CALL_WINDOW_MS = 5000;

    public SabaccTableGameProcess(SwccgGame game, SabaccTable table) {
        _table = table;
        _dealer = table.getDealerPlayerId();
        _punter = game.getOpponent(_dealer);
    }

    /** The hands played so far. */
    public int getHandNumber() {
        return _handNumber;
    }

    public SabaccVariant getVariant() {
        return _variant;
    }

    @Override
    public void process(final SwccgGame game) {
        switch (_step) {
            case SET_TABLE:
                setTable(game);
                break;
            case CHOOSE_PUNTERS_CHARACTER:
                chooseOrSkipPuntersCharacter(game);
                break;
            case SEAT_PUNTER:
                seatPunterAndOpen(game);
                break;
            case BET:
                askForBet(game);
                break;
            case PLAY_HAND:
                playHand(game);
                break;
            case SETTLE:
                settle(game);
                break;
            case DONE:
            default:
                break;
        }
    }

    @Override
    public GameProcess getNextProcess() {
        return this;
    }

    private void chooseOrSkipPuntersCharacter(SwccgGame game) {
        _step = Step.SEAT_PUNTER;
        if (!_table.isPunterSeatsCharacter())
            return;
        GameState gameState = game.getGameState();
        // One of each character (three Jawas are offered once)
        List<PhysicalCard> characters = new ArrayList<>();
        java.util.Set<String> titles = new java.util.HashSet<>();
        for (PhysicalCard card : Filters.filter(gameState.getReserveDeck(_punter), game, Filters.character))
            if (titles.add(card.getBlueprint().getTitle()))
                characters.add(card);
        if (characters.isEmpty())
            return;
        game.getUserFeedback().sendAwaitingDecision(_punter,
                new ArbitraryCardsSelectionDecision("Choose a character of yours to sit at the sabacc table (or none)", characters, 0, 1) {
                    @Override
                    public void decisionMade(String result) throws DecisionResultInvalidException {
                        List<PhysicalCard> chosen = getSelectedCardsByResponse(result);
                        _puntersCharacter = chosen.isEmpty() ? null : chosen.get(0);
                    }
                });
    }

    private void setTable(SwccgGame game) {
        GameState gameState = game.getGameState();

        // The rule card: the dealer's sabacc Interrupt (or the punter's, if the dealer's deck has none)
        _sabaccInterrupt = findSabaccInterrupt(game, _dealer);
        if (_sabaccInterrupt == null)
            _sabaccInterrupt = findSabaccInterrupt(game, _punter);
        if (_sabaccInterrupt == null) {
            gameState.sendMessage("Neither deck has a sabacc Interrupt (Cloud City, Dune Sea, Jabba's Palace or Trooper Sabacc), so no sabacc can be played");
            endTable(game, "no sabacc Interrupt in either deck");
            return;
        }
        _variant = _table.getVariant() != null ? _table.getVariant() : SabaccVariant.forBlueprint(_sabaccInterrupt.getBlueprintId(true));
        _table.setPlayedVariant(_variant);
        moveCard(gameState, _sabaccInterrupt, Zone.SIDE_OF_TABLE_NOT_IN_PLAY);

        // The dealer's lair: the table's lair site, otherwise the first site in the dealer's deck
        PhysicalCard lair = null;
        if (_table.getLairBlueprintId() != null)
            for (PhysicalCard card : gameState.getReserveDeck(_dealer))
                if (_table.getLairBlueprintId().equals(card.getBlueprintId(true))) {
                    lair = card;
                    break;
                }
        if (lair == null)
            lair = first(Filters.filter(gameState.getReserveDeck(_dealer), game, Filters.site));
        _lair = lair;
        if (lair != null) {
            gameState.removeCardsFromZone(List.of(lair));
            List<LocationPlacement> placements = gameState.getLocationPlacement(game, lair, null, null);
            if (placements != null && !placements.isEmpty())
                gameState.addLocationToTable(game, lair, placements.get(0));
            else
                gameState.addCardToZone(lair, Zone.SIDE_OF_TABLE_NOT_IN_PLAY, lair.getOwner());
        }

        if (_table.isBetweenPlayers()) {
            gameState.sendMessage("Sabacc table: " + _variant.getName() + " Sabacc" + (_table.isWildAndCloneCards() ? "" : " with no wild or clone cards")
                    + ". " + _dealer + " and " + _punter + " play each other" + (lair != null ? " at " + GameUtils.getCardLink(lair) : "") + ".");
            _step = Step.CHOOSE_PUNTERS_CHARACTER;
            return;
        }

        // The dealer: the named dealer character; otherwise whoever gets this variant's perk, a gambler, or the first
        Collection<PhysicalCard> dealersCharacters = Filters.filter(gameState.getReserveDeck(_dealer), game, Filters.character);
        _dealersCharacter = null;
        String title = _table.getDealerCharacterTitle();
        if (title != null)
            for (PhysicalCard character : dealersCharacters)
                if (character.getBlueprint().getTitle().toLowerCase().startsWith(title.toLowerCase())) {
                    _dealersCharacter = character;
                    break;
                }
        if (_dealersCharacter == null && _table.isWildAndCloneCards()) {
            List<Filterable> perks = new ArrayList<>();
            if (_variant.wildCardPerks() != null)
                perks.addAll(_variant.wildCardPerks().keySet());
            if (_variant.cloneCardPerks() != null)
                perks.addAll(_variant.cloneCardPerks().keySet());
            for (Filterable perk : perks)
                if (_dealersCharacter == null)
                    _dealersCharacter = first(Filters.filter(dealersCharacters, game, perk));
        }
        if (_dealersCharacter == null)
            _dealersCharacter = first(Filters.filter(dealersCharacters, game, Filters.gambler));
        if (_dealersCharacter == null)
            _dealersCharacter = first(dealersCharacters);
        seat(gameState, _dealersCharacter, lair);
        gameState.sendMessage("Sabacc table: " + _variant.getName() + " Sabacc"
                + (_table.isWildAndCloneCards() ? "" : " with no wild or clone cards")
                + ". " + _dealer + " deals" + (_dealersCharacter != null ? " as " + GameUtils.getCardLink(_dealersCharacter) : "")
                + (lair != null ? " at " + GameUtils.getCardLink(lair) : "") + ".");
        _step = Step.CHOOSE_PUNTERS_CHARACTER;
    }

    private void seatPunterAndOpen(SwccgGame game) {
        GameState gameState = game.getGameState();
        seat(gameState, _puntersCharacter, _lair);

        gameState.shuffleReserveDeck(_dealer);
        gameState.shuffleReserveDeck(_punter);

        SabaccTableListener listener = _table.getListener();
        _punterStartingBalance = listener.balance(_punter);
        _punterBalance = _punterStartingBalance;
        _table.opened(_punterBalance);
        gameState.sendMessage(_punter + " plays" + (_puntersCharacter != null ? " as " + GameUtils.getCardLink(_puntersCharacter) : "")
                + " with " + amount(_punterBalance, listener.currency()) + ".");
        _step = Step.BET;
        listener.onTableEvent(game, "open", null);
    }

    /** Who bets on the next hand: the punter, or at a table of two people each in turn. */
    private String nextBettor() {
        return _table.isBetweenPlayers() && _handNumber % 2 == 1 ? _dealer : _punter;
    }

    private void askForBet(SwccgGame game) {
        _bettor = nextBettor();
        // A dealer with less left than the table's smallest bet plays for what they have
        final int cap = Math.max(1, _table.getListener().betCap());
        final int minimum = Math.min(_table.getMinimumBet(), cap);
        if (_table.getMaxHands() > 0 && _handNumber >= _table.getMaxHands()) {
            endTable(game, "the table's last hand has been played");
            return;
        }
        if (_table.isUntilDecided() && _lastResult != null && !_lastResult.isDraw()) {
            endTable(game, (_dealer.equals(_lastResult.winner()) ? _dealer : _punter) + " wins the hand");
            return;
        }
        String closeReason = _table.getListener().closeReason();
        if (closeReason != null) {
            endTable(game, closeReason);
            return;
        }
        _punterBalance = _table.getListener().beforeBet(_punter, _punterBalance);
        if (_table.getFixedBet() > 0) {
            // No bet to ask for: the hand is played for what the table has at stake
            _bet = _table.getFixedBet();
            _step = Step.PLAY_HAND;
            _table.update("bet", _handNumber, _bet, _punterBalance);
            return;
        }
        if (_table.isBetweenPlayers() && _table.getListener().balance(_dealer) < minimum) {
            _leaver = _dealer;
            endTable(game, _dealer + " is out of " + _table.getListener().currency());
            return;
        }
        if (_punterBalance < minimum) {
            _leaver = _punter;
            endTable(game, _punter + " cannot cover the smallest bet (" + amount(minimum, _table.getListener().currency()) + ")");
            return;
        }
        _step = Step.PLAY_HAND;
        _table.update("bet", _handNumber, _bet, _punterBalance);
        final int maximum = Math.max(Math.min(minimum, _punterBalance), Math.min(cap,
                _table.getMaximumBet() > 0 ? Math.min(_table.getMaximumBet(), _punterBalance) : _punterBalance));
        game.getUserFeedback().sendAwaitingDecision(_bettor,
                new IntegerAwaitingDecision("Hand " + (_handNumber + 1) + ": choose your bet (" + minimum + " to " + maximum
                        + " " + _table.getListener().currency() + "), or 0 to leave the table", 0, maximum, Math.min(minimum, maximum)) {
                    @Override
                    public void decisionMade(int result) throws DecisionResultInvalidException {
                        if (result != 0 && (result < minimum || result > maximum))
                            throw new DecisionResultInvalidException();
                        _bet = result;
                    }
                });
    }

    private void playHand(final SwccgGame game) {
        if (_bet == 0) {
            _leaver = _bettor;
            endTable(game, _bettor + " leaves the table");
            return;
        }
        _handNumber++;
        _lastResult = null;
        final GameState gameState = game.getGameState();
        gameState.sendMessage("Hand " + _handNumber + ": " + _bettor + " bets " + amount(_bet, _table.getListener().currency()));
        _table.update("hand", _handNumber, _bet, _punterBalance);
        _table.getListener().onTableEvent(game, "bet", null);

        TopLevelGameTextAction action = new TopLevelGameTextAction(_sabaccInterrupt, _punter.equals(_bettor) ? _dealer : _punter, _sabaccInterrupt.getCardId());
        action.setText("Play a hand of " + _variant.getName() + " Sabacc");
        // The shoe: a Reserve Deck that could run out during the hand gets its Used Pile shuffled back in first
        for (String playerId : new String[]{_dealer, _punter}) {
            if (gameState.getReserveDeckSize(playerId) < SabaccTable.SHOE_REFILL_BELOW && !gameState.getUsedPile(playerId).isEmpty()) {
                action.appendEffect(new PlaceUsedPileOnReserveDeckEffect(action, playerId));
                action.appendEffect(new ShuffleReserveDeckEffect(action, playerId));
            }
        }
        action.appendEffect(_variant.playSabacc(action, _dealersCharacter, _puntersCharacter, Filters.none, _table.isWildAndCloneCards())
                .atSabaccTable(result -> _lastResult = fromTheDealersSide(result), _table.getHandHook()));
        game.getActionsEnvironment().addActionToStack(action);
        _step = Step.SETTLE;
    }

    /** The punter played the Interrupt when the other person bet: turn the result round, so it always reads dealer, punter. */
    private SabaccHandResult fromTheDealersSide(SabaccHandResult result) {
        if (result == null || _dealer.equals(result.dealer()))
            return result;
        return new SabaccHandResult(result.played(), result.winner(), result.perfect(), result.winsDouble(), result.usedClone(),
                result.punter(), result.puntersTotal(), result.dealer(), result.dealersTotal(), result.puntersCards(), result.dealersCards());
    }

    /** The prompt that lets the punter call the dealer's cheat (the table page shows it as a button). */
    public static final String CALL_THE_CHEAT = "Call the cheat?";
    static final String[] CALL_CHOICES = {"Call the cheat", "Let it go"};

    private void settle(SwccgGame game) {
        SabaccHandResult result = _lastResult;
        if (result == null || !result.played()) {
            game.getGameState().sendMessage("The hand could not be played, so the bet is returned");
            endTable(game, "a hand could not be dealt");
            return;
        }
        // The dealer won after a tell: the punter may call the cheat first (swccg-guild/work#1828)
        SabaccCheatWatch watch = _table.getCheatWatch();
        if (watch != null && !_callAsked && !result.isDraw() && _dealer.equals(result.winner()) && watch.tellThisHand()) {
            _callAsked = true;
            _called = false;
            _callAskedAt = System.currentTimeMillis();
            _table.callPending(result);
            String who = _table.getDealerCharacterTitle() != null ? _table.getDealerCharacterTitle() : _dealer;
            game.getUserFeedback().sendAwaitingDecision(_punter,
                    new MultipleChoiceAwaitingDecision(CALL_THE_CHEAT + " " + who + "'s hands moved a little too quickly. If he cheated, the hand is yours. If he didn't, you lose your bet again.",
                            CALL_CHOICES, true) {
                        @Override
                        protected void validDecisionMade(int index, String result) {
                            _called = index == 0 && System.currentTimeMillis() - _callAskedAt <= CALL_WINDOW_MS;
                        }
                    });
            return;
        }
        String event = result.isDraw() ? "draw" : _dealer.equals(result.winner()) ? "dealerWins" : "punterWins";
        SabaccTableListener listener = _table.getListener();
        int change;
        if (_callAsked && _called && watch != null && watch.cheatedThisHand()) {
            result = new SabaccHandResult(true, _punter, false, false, result.usedClone(), result.dealer(), result.dealersTotal(),
                    result.punter(), result.puntersTotal(), result.dealersCards(), result.puntersCards());
            game.getGameState().sendMessage(_punter + " calls the cheat, and it's real: the hand goes to " + _punter + ".");
            change = _table.payout(_bet, result);
            event = "cheatCalled";
        } else if (_callAsked && _called) {
            game.getGameState().sendMessage(_punter + " calls the cheat, but the dealer's hands were clean: the bet is lost again.");
            change = 2 * _table.payout(_bet, result);
            event = "falseCall";
        } else {
            change = _table.payout(_bet, result);
        }
        _callAsked = false;
        _called = false;
        int before = _punterBalance;
        _punterBalance = listener.settle(_handNumber, _bet, result, change);
        change = _punterBalance - before;
        String currency = listener.currency();
        String outcome = result.isDraw() ? "The hand is a draw; " + _punter + "'s bet is returned"
                : change >= 0 ? _punter + " wins " + amount(change, currency) + (result.winsDouble() ? " (wins double)" : "")
                : _punter + " loses " + amount(-change, currency) + (result.winsDouble() ? " (" + _dealer + " wins double)" : "");
        if (_table.isBetweenPlayers()) {
            outcome = result.isDraw() ? "The hand is a draw; nobody pays"
                    : result.winner() + " wins " + amount(Math.abs(change), currency) + (result.winsDouble() ? " (wins double)" : "");
            game.getGameState().sendMessage(outcome + ". " + _dealer + " now has " + amount(listener.balance(_dealer), currency) + ", "
                    + _punter + " now has " + amount(_punterBalance, currency) + ".");
        } else
            game.getGameState().sendMessage(outcome + ". " + _punter + " now has " + amount(_punterBalance, currency) + ".");
        _table.settled(result, change, _punterBalance);
        listener.onTableEvent(game, event, result);
        _step = Step.BET;
    }

    /** "1 credit", "5 credits", "1 point": an amount with its unit, singular for one. */
    static String amount(int n, String currency) {
        String unit = currency == null ? "" : currency;
        if (Math.abs(n) == 1 && unit.endsWith("s"))
            unit = unit.substring(0, unit.length() - 1);
        return n + " " + unit;
    }

    /** {@link #amount} for tests in other packages. */
    public static String amountForTests(int n, String currency) {
        return amount(n, currency);
    }

    private void endTable(SwccgGame game, String reason) {
        _step = Step.DONE;
        int net = _punterBalance - _punterStartingBalance;
        String currency = _table.getListener().currency();
        String summary = "Sabacc table closes after " + _handNumber + " hand" + GameUtils.s(_handNumber) + " (" + reason + "). "
                + _punter + (net > 0 ? " is up " + amount(net, currency) : net < 0 ? " is down " + amount(-net, currency) : " breaks even") + ".";
        _table.closed(summary);
        _table.getListener().onTableEvent(game, "close", null);
        // Whoever is ahead is recorded as the game's winner (at a table played until decided, the hand's winner)
        String winner = net > 0 ? _punter : _dealer;
        // Two people who are even: whoever got up gave the table to the other
        if (_table.isBetweenPlayers() && net == 0 && _leaver != null)
            winner = game.getOpponent(_leaver);
        if (_table.isUntilDecided() && _lastResult != null && _lastResult.winner() != null)
            winner = _lastResult.winner();
        game.endSabaccTable(winner, summary);
    }

    private PhysicalCard findSabaccInterrupt(SwccgGame game, String playerId) {
        for (PhysicalCard card : game.getGameState().getReserveDeck(playerId)) {
            if (SabaccVariant.forBlueprint(card.getBlueprintId(true)) != null)
                return card;
        }
        return null;
    }

    private static void moveCard(GameState gameState, PhysicalCard card, Zone zone) {
        gameState.removeCardsFromZone(List.of(card));
        gameState.addCardToZone(card, zone, card.getOwner());
    }

    private static void seat(GameState gameState, PhysicalCard character, PhysicalCard lair) {
        if (character == null)
            return;
        gameState.removeCardsFromZone(List.of(character));
        if (lair != null)
            gameState.playCardToLocation(character, lair, character.getOwner());
        else
            gameState.addCardToZone(character, Zone.SIDE_OF_TABLE_NOT_IN_PLAY, character.getOwner());
    }

    private static PhysicalCard first(Collection<PhysicalCard> cards) {
        return cards.isEmpty() ? null : cards.iterator().next();
    }
}
