package com.gempukku.swccgo.logic.sabacc;

/**
 * Settings for a game played as a sabacc table (swccg-guild/work#89) rather than a normal game of the card game.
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

    /**
     * @param dealerPlayerId    the player who deals (the AI dealer, or the table's host)
     * @param variant           the kind of sabacc, or null to take it from the sabacc Interrupt in the dealer's deck
     * @param wildAndCloneCards false for "fair decks": no wild or clone cards, every card is its destiny number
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
     *  facing the dealer (swccg-guild/work#89). */
    public boolean isPunterSeatsCharacter() {
        return _punterSeatsCharacter;
    }

    public SabaccTable withPunterSeatingCharacter(boolean punterSeatsCharacter) {
        _punterSeatsCharacter = punterSeatsCharacter;
        return this;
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
