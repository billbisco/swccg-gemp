package com.gempukku.swccgo.logic.sabacc;

import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.modifiers.ModifierFlag;

/**
 * Settings for a game played as a sabacc table (ticket 89) rather than a normal game of the card game.
 *
 * <p>Each player brings a deck. The dealer's deck sets the table: its sabacc Interrupt is the rule card (which kind of
 * sabacc is played), its first site is laid on the table, and its dealer character sits there. The punter plays as
 * themselves (seating a character of their own is optional, off by default). Then hands are played one after another with the game engine's own sabacc
 * ({@link com.gempukku.swccgo.logic.effects.PlaySabaccEffect}): the punter bets before each hand, the punter draws
 * first and the dealer draws last, wild and clone cards follow the Interrupt, and the bet is settled by the
 * {@link SabaccTableListener}. Each player's Used Pile is shuffled back into their Reserve Deck (the shoe) when the
 * Reserve Deck runs low. The table ends when the punter leaves or cannot cover the smallest bet.</p>
 */
public class SabaccTable {
    /** Cards a Reserve Deck should hold before a hand; below this the Used Pile is shuffled back in. Six cards may be
     *  drawn by each player in a hand, plus two for the start. */
    public static final int SHOE_REFILL_BELOW = 8;

    /** The largest bet on one hand at the Hall's tables (100 times the smallest bet of 1). */
    public static final int DEFAULT_MAXIMUM_BET = 100;

    private final String _dealerPlayerId;
    private final SabaccVariant _variant;
    private final boolean _wildAndCloneCards;
    private final int _minimumBet;
    private final SabaccTableListener _listener;
    private final int _maxHands;
    private SabaccVariant _playedVariant;
    private String _dealerCharacterTitle;
    private String _lairBlueprintId;
    private boolean _punterSeatsCharacter;
    private int _maximumBet;
    private double _housePays = 1.0;
    private SabaccHandHook _handHook;
    private SabaccCheatWatch _cheatWatch;
    private int _fixedBet;
    private boolean _untilDecided;

    // What the table looks like now, for the sabacc table page (written by the table's game process)
    private volatile String _phase = "opening";
    private volatile int _handNumber;
    private volatile int _bet;
    private volatile int _punterBalance;
    private volatile int _punterStartingBalance;
    private volatile SabaccHandResult _lastResult;
    private volatile int _lastResultHand;
    private volatile SabaccSwap _lastSwap;
    private volatile int _lastChange;
    private volatile String _closedReason;
    private final java.util.List<SabaccSay> _says = new java.util.concurrent.CopyOnWriteArrayList<>();

    /**
     * @param dealerPlayerId    the player who deals (the AI dealer, or the table's host)
     * @param variant           the kind of sabacc, or null to take it from the sabacc Interrupt in the dealer's deck
     * @param wildAndCloneCards false for no wild or clone cards, every card is its destiny number
     * @param minimumBet        the smallest bet (at least 1)
     * @param listener          balances and settlement
     * @param maxHands          stop after this many hands (0 = until the punter leaves); used by tests and simulations
     */
    public SabaccTable(String dealerPlayerId, SabaccVariant variant, boolean wildAndCloneCards, int minimumBet,
                       SabaccTableListener listener, int maxHands) {
        _dealerPlayerId = dealerPlayerId;
        _variant = variant;
        _wildAndCloneCards = wildAndCloneCards;
        _minimumBet = Math.max(1, minimumBet);
        _listener = listener;
        _maxHands = Math.max(0, maxHands);
    }

    public String getDealerPlayerId() {
        return _dealerPlayerId;
    }

    /** The variant set when the table was created, or null if it comes from the dealer's Interrupt. */
    public SabaccVariant getVariant() {
        return _variant;
    }

    /** The variant being played: the one set at creation, or the dealer's Interrupt's once the table is set. */
    public SabaccVariant getPlayedVariant() {
        return _playedVariant != null ? _playedVariant : _variant;
    }

    public void setPlayedVariant(SabaccVariant playedVariant) {
        _playedVariant = playedVariant;
    }

    /** The dealer character's card title ("R'kik D'nec"), or null to choose: whoever gets the variant's perk, then
     *  a gambler, then the deck's first character. */
    public String getDealerCharacterTitle() {
        return _dealerCharacterTitle;
    }

    public SabaccTable withDealerCharacter(String title) {
        _dealerCharacterTitle = title;
        return this;
    }

    /** The blueprint of the dealer's lair (the site laid on the table), or null for the first site in the deck. */
    public String getLairBlueprintId() {
        return _lairBlueprintId;
    }

    public SabaccTable withLair(String blueprintId) {
        _lairBlueprintId = blueprintId;
        return this;
    }

    /** True to let the punter seat a character of their own at the table. Off: the punter plays as themselves,
     *  facing the dealer (ticket 89). */
    public boolean isPunterSeatsCharacter() {
        return _punterSeatsCharacter;
    }

    public SabaccTable withPunterSeatingCharacter(boolean punterSeatsCharacter) {
        _punterSeatsCharacter = punterSeatsCharacter;
        return this;
    }

    /** The largest bet on one hand, or 0 for no limit beyond the punter's balance. */
    public int getMaximumBet() {
        return _maximumBet;
    }

    public SabaccTable withMaximumBet(int maximumBet) {
        _maximumBet = Math.max(0, maximumBet);
        return this;
    }

    /** What a punter's win pays per unit bet (the house odds): 1.0 is even money, 1.4 pays 7 to 5, 0.9 pays 9 to 10.
     *  The house sets it per dealer so every table keeps a small edge (ticket 89). */
    public double getHousePays() {
        return _housePays;
    }

    public SabaccTable withHousePays(double housePays) {
        _housePays = housePays > 0 ? housePays : 1.0;
        return this;
    }

    /** A bet placed for the punter on every hand without asking (a campaign encounter plays for its Stake cards,
     *  not money), or 0 to ask before each hand. */
    public int getFixedBet() {
        return _fixedBet;
    }

    public SabaccTable withFixedBet(int fixedBet) {
        _fixedBet = Math.max(0, fixedBet);
        return this;
    }

    /** True to close the table after the first hand someone wins (draws are played again): one encounter, one result. */
    public boolean isUntilDecided() {
        return _untilDecided;
    }

    public SabaccTable withPlayUntilDecided(boolean untilDecided) {
        _untilDecided = untilDecided;
        return this;
    }

    /** Called during each hand (the dealer's sleight of hand, for one), or null. */
    private boolean _scripted;

    /** True for a scripted table (the campaign's prologue, ticket 1830): its hands are rigged. */
    public boolean isScripted() {
        return _scripted;
    }

    public SabaccTable withScripted(boolean scripted) {
        _scripted = scripted;
        return this;
    }

    private boolean _betweenPlayers;

    /**
     * True for a table of two people (ticket 1989). The one in the dealer's seat is a player like the other:
     * nobody seats a character, they take turns betting (whoever bets draws first), both hold points, and a hand
     * moves points from one to the other.
     */
    public boolean isBetweenPlayers() {
        return _betweenPlayers;
    }

    public SabaccTable withBetweenPlayers(boolean betweenPlayers) {
        _betweenPlayers = betweenPlayers;
        return this;
    }

    public SabaccHandHook getHandHook() {
        return _handHook;
    }

    public SabaccTable withHandHook(SabaccHandHook handHook) {
        _handHook = handHook;
        return this;
    }

    /**
     * Lets the punter call the dealer's cheat when a tell showed and the dealer won the hand (ticket 1828),
     * or null for no calls (the Hall's tables).
     */
    public SabaccCheatWatch getCheatWatch() {
        return _cheatWatch;
    }

    public SabaccTable withCheatCalls(SabaccCheatWatch cheatWatch) {
        _cheatWatch = cheatWatch;
        return this;
    }

    /**
     * What a hand does to the punter's balance: a win pays {@code bet * multiple * housePays}, a loss costs
     * {@code bet * multiple}, a draw nothing. The multiple is 2 when the winner wins double. A win worth a fraction
     * of a credit pays the whole credits, plus one more with the chance of the fraction ({@code chance} gives a number
     * from 0 to 1), so a win pays exactly the odds on average at any bet: rounding can never tip a small bet in the
     * player's favour (ticket 89). It pays at least 1.
     */
    public static int payout(int bet, SabaccHandResult result, String punter, double housePays, java.util.function.DoubleSupplier chance) {
        int multiple = result.payoutMultiple(punter);
        if (multiple <= 0)
            return bet * multiple;
        double owed = bet * multiple * housePays;
        int whole = (int) Math.floor(owed + 1e-9);
        double fraction = owed - whole;
        if (fraction > 1e-9 && chance.getAsDouble() < fraction)
            whole++;
        return Math.max(1, whole);
    }

    /** {@link #payout(int, SabaccHandResult, String, double, java.util.function.DoubleSupplier)}, a fraction rounded to the nearest credit. */
    public static int payout(int bet, SabaccHandResult result, String punter, double housePays) {
        return payout(bet, result, punter, housePays, () -> 0.5);
    }

    /** {@link #payout(int, SabaccHandResult, String, double, java.util.function.DoubleSupplier)} at this table's odds. */
    public int payout(int bet, SabaccHandResult result) {
        return payout(bet, result, result.punter(), _housePays, _chance);
    }

    private java.util.function.DoubleSupplier _chance = new java.util.Random()::nextDouble;

    /** Where a payout's fraction of a credit is decided (a seeded random number in tests). */
    public SabaccTable withChance(java.util.function.DoubleSupplier chance) {
        _chance = chance;
        return this;
    }

    /**
     * The smallest bet at odds {@code housePays} whose win is worth at least a whole credit, so the "at least 1" of a
     * payout never gives more than the odds: 1 at even money or better, 2 at 4 to 5.
     */
    public static int minimumBetFor(double housePays) {
        if (housePays >= 1)
            return 1;
        return (int) Math.ceil(1 / housePays - 1e-9);
    }

    /** "opening", "bet", "hand" (a hand is being played), "closed". */
    public String getPhase() {
        return _phase;
    }

    public int getHandNumber() {
        return _handNumber;
    }

    /** The bet on the hand being played, or the last bet. */
    public int getBet() {
        return _bet;
    }

    public int getPunterBalance() {
        return _punterBalance;
    }

    public int getPunterStartingBalance() {
        return _punterStartingBalance;
    }

    /** The last hand's result, or null before the first hand ends. */
    public SabaccHandResult getLastResult() {
        return _lastResult;
    }

    /** How much the punter's balance changed on the last hand. */
    public int getLastChange() {
        return _lastChange;
    }

    /** Why the table closed, or null while it is open. */
    public String getClosedReason() {
        return _closedReason;
    }

    /** Called by the table's game process as the table moves on. */
    public void update(String phase, int handNumber, int bet, int punterBalance) {
        _phase = phase;
        _handNumber = handNumber;
        _bet = bet;
        _punterBalance = punterBalance;
    }

    public void opened(int punterBalance) {
        _punterStartingBalance = punterBalance;
        _punterBalance = punterBalance;
    }

    public void settled(SabaccHandResult result, int change, int punterBalance) {
        _lastResult = result;
        _lastResultHand = _handNumber;
        _lastSwap = swapIn(result);
        _lastChange = change;
        _punterBalance = punterBalance;
        if ("call".equals(_phase))
            _phase = "hand";
    }

    /**
     * The dealer won the hand after a tell and the punter is being asked whether to call the cheat
     * (ticket 1828): the page shows this hand's result, not yet settled.
     */
    public void callPending(SabaccHandResult result) {
        _lastResult = result;
        _lastResultHand = _handNumber;
        // At a scripted table the cheat is the story; anywhere else, showing it now would answer the question
        _lastSwap = _scripted ? swapIn(result) : null;
        _lastChange = 0;
        _phase = "call";
    }

    private SabaccSwap swapIn(SabaccHandResult result) {
        SabaccSwap swap = _handHook != null ? _handHook.swapThisHand() : null;
        return swap != null ? swap.revealedIn(result) : null;
    }

    /**
     * The card the dealer changed in the last result's hand, or null: none, or the punter has still to decide whether to
     * call the cheat (at a scripted table it shows then too, as the script has it called).
     */
    public SabaccSwap getLastSwap() {
        return _lastSwap;
    }

    /** The hand the last result belongs to (0 before any). */
    public int getLastResultHand() {
        return _lastResultHand;
    }

    public void closed(String reason) {
        _closedReason = reason;
        _phase = "closed";
    }

    /** The dealer's last few lines, oldest first. */
    public java.util.List<SabaccSay> getSays() {
        return new java.util.ArrayList<>(_says);
    }

    /** The dealer says something. Keeps the last ten lines. */
    public SabaccSay say(String text, String translation, String mood) {
        SabaccSay say = new SabaccSay(_says.isEmpty() ? 1 : _says.get(_says.size() - 1).id() + 1, text, translation, mood, System.currentTimeMillis());
        _says.add(say);
        while (_says.size() > 10)
            _says.remove(0);
        return say;
    }

    /**
     * May this player use wild cards in the sabacc now played? At a sabacc table always: there both players count as
     * gamblers ({@link SabaccVariant#describeTablePerks}), so Cloud City: Casino's "Unless you have a gambler here, you may
     * not use wild cards" stops neither of them. In the card game the cards on the table decide.
     */
    public static boolean mayUseWildCards(SwccgGame game, String playerId) {
        return game.getSabaccTable() != null
                || !game.getModifiersQuerying().hasFlagActive(game.getGameState(), ModifierFlag.MAY_NOT_USE_WILD_CARDS_IN_SABACC, playerId);
    }

    public boolean isWildAndCloneCards() {
        return _wildAndCloneCards;
    }

    public int getMinimumBet() {
        return _minimumBet;
    }

    public SabaccTableListener getListener() {
        return _listener;
    }

    public int getMaxHands() {
        return _maxHands;
    }
}
