package com.gempukku.swccgo.sabacc;

/**
 * Which deck the player brings to a sabacc table (swccg-guild/work#89): one of three, never two at once.
 * <ul>
 *     <li>{@link #SABACC}: a Sabacc Deck, one of the dealers' house decks, named by its dealer's id; the table's own
 *     dealer's deck when none is named (the default, and recommended);</li>
 *     <li>{@link #OWN}: one of the player's own decks, named by {@code deckName};</li>
 *     <li>{@link #LIBRARY}: a GEMP library deck, named by {@code libraryDeck}.</li>
 * </ul>
 * Any of the three may play for credits or for fun.
 */
public enum SabaccDeckChoice {
    SABACC, OWN, LIBRARY;

    /** What was chosen, checked: the choice, plus the dealer id (sabacc), deck name (own) or library deck it needs. */
    public record Chosen(SabaccDeckChoice choice, String sabaccDeck, String deckName, String libraryDeck) {
    }

    /**
     * Reads the table form. {@code choice} is "sabacc", "own" or "library"; without one (an older page) a deck name
     * means own, a library deck means library, and neither means the Sabacc Deck. A "library" deck that is a dealer's
     * id (pages from before 25 Dec 2026 listed the dealers' decks as library decks) is that dealer's Sabacc Deck.
     *
     * @param tableDealer the dealer of the table: whose Sabacc Deck is the default
     * @throws IllegalArgumentException with a message for the player when the choice is incomplete or unknown
     */
    public static Chosen read(String choice, String sabaccDeck, String deckName, String libraryDeck, String tableDealer,
                              SabaccDealers dealers) {
        String sabacc = trimmed(sabaccDeck);
        String own = trimmed(deckName);
        String library = trimmed(libraryDeck);
        SabaccDeckChoice picked;
        String c = trimmed(choice);
        if (c == null)
            picked = own != null ? OWN : library != null ? LIBRARY : SABACC;
        else {
            switch (c.toLowerCase()) {
                case "sabacc": picked = SABACC; break;
                case "own": picked = OWN; break;
                case "library": picked = LIBRARY; break;
                default: throw new IllegalArgumentException("Choose a deck: a Sabacc Deck, one of your decks or a library deck.");
            }
        }
        if (picked == LIBRARY && library != null && dealers != null && dealers.byId(library) != null) {
            picked = SABACC;
            sabacc = library;
        }
        switch (picked) {
            case OWN:
                if (own == null)
                    throw new IllegalArgumentException("Choose one of your decks.");
                return new Chosen(OWN, null, own, null);
            case LIBRARY:
                if (library == null)
                    throw new IllegalArgumentException("Choose a library deck.");
                return new Chosen(LIBRARY, null, null, library);
            case SABACC:
            default:
                if (sabacc == null)
                    sabacc = trimmed(tableDealer);
                if (sabacc != null && dealers != null && dealers.byId(sabacc) == null)
                    throw new IllegalArgumentException("There is no Sabacc Deck '" + sabacc + "'.");
                return new Chosen(SABACC, sabacc, null, null);
        }
    }

    private static String trimmed(String value) {
        if (value == null)
            return null;
        String t = value.trim();
        return t.isEmpty() ? null : t;
    }
}
