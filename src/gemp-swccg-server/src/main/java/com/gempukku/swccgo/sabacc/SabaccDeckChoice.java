package com.gempukku.swccgo.sabacc;

/**
 * Which deck the player brings to a sabacc table (swccg-guild/work#89): one of three, never two at once.
 * <ul>
 *     <li>{@link #SABACC}: the house's sabacc deck (the dealer's opposite number); the default, and recommended;</li>
 *     <li>{@link #OWN}: one of the player's own decks, named by {@code deckName};</li>
 *     <li>{@link #LIBRARY}: a library deck, one of the dealers' sabacc decks, named by its dealer's id.</li>
 * </ul>
 * Any of the three may play for credits or for fun.
 */
public enum SabaccDeckChoice {
    SABACC, OWN, LIBRARY;

    /** What was chosen, checked: the choice, plus the deck name (own) or dealer id (library) it needs. */
    public record Chosen(SabaccDeckChoice choice, String deckName, String libraryDeck) {
    }

    /**
     * Reads the table form. {@code choice} is "sabacc", "own" or "library"; without one (an older page) a deck name
     * means own, a library deck means library, and neither means the sabacc deck.
     *
     * @throws IllegalArgumentException with a message for the player when the choice is incomplete or unknown
     */
    public static Chosen read(String choice, String deckName, String libraryDeck, SabaccDealers dealers) {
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
                default: throw new IllegalArgumentException("Choose a deck: the Sabacc Deck, one of your decks or a library deck.");
            }
        }
        switch (picked) {
            case OWN:
                if (own == null)
                    throw new IllegalArgumentException("Choose one of your decks.");
                return new Chosen(OWN, own, null);
            case LIBRARY:
                if (library == null)
                    throw new IllegalArgumentException("Choose a library deck.");
                if (dealers != null && dealers.byId(library) == null)
                    throw new IllegalArgumentException("There is no library deck '" + library + "'.");
                return new Chosen(LIBRARY, null, library);
            case SABACC:
            default:
                return new Chosen(SABACC, null, null);
        }
    }

    private static String trimmed(String value) {
        if (value == null)
            return null;
        String t = value.trim();
        return t.isEmpty() ? null : t;
    }
}
