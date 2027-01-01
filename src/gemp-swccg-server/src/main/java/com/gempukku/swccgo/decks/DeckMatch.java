package com.gempukku.swccgo.decks;

import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.decks.DeckFinder.Found;
import com.gempukku.swccgo.game.DeckInvalidException;
import com.gempukku.swccgo.game.SwccgFormat;
import com.gempukku.swccgo.game.formats.SwccgoFormatLibrary;
import com.gempukku.swccgo.logic.vo.SwccgDeck;
import org.apache.commons.text.StringEscapeUtils;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/** Whether a found deck can be played as it is, in which format, and which decks of the other side go with it. */
public final class DeckMatch {
    /** For two decks without a format in common, the stricter one first: in the second every card of GEMP may be played. */
    private static final List<String> COMMON = List.of("open", "anything_goes");
    /** So many decks are opened at most to find those that can be played. */
    static final int LOOKED_AT = 80;

    /**
     * @param cards    {@code null} when it can't be played
     * @param problem  why it can't be played, for the player to read, or {@code null}
     * @param standIns the cards that are played in another version, because GEMP lacks the one in the deck
     */
    public record Playable(Found deck, SwccgDeck cards, String problem, Set<String> standIns) {
    }

    /** @param same "event" when both were played there, "year" when only that is the same, or {@code null} */
    public record Opponent(Playable deck, String same) {
    }

    private final DeckFinder _finder;
    private final SwccgoFormatLibrary _formats;

    public DeckMatch(DeckFinder finder, SwccgoFormatLibrary formats) {
        _finder = finder;
        _formats = formats;
    }

    /** {@code null} when there is no such public deck. */
    public Playable look(String id) {
        Found deck = id == null ? null : _finder.byId(id);
        return deck == null ? null : look(deck);
    }

    /** This deck with more cards outside of it, for this one game. When no format allows them it can't be played that way, and says why. */
    public Playable with(Playable deck, List<String> outside) {
        if (deck.problem() != null || outside.isEmpty())
            return deck;
        SwccgDeck cards = new SwccgDeck(deck.cards().getDeckName());
        deck.cards().getCards().forEach(cards::addCard);
        deck.cards().getCardsOutsideDeck().forEach(cards::addCardOutsideDeck);
        outside.forEach(cards::addCardOutsideDeck);
        String wrong = null;
        for (String code : codes(deck.deck().format())) {
            wrong = wrong(cards, code);
            if (wrong == null)
                return new Playable(deck.deck(), cards, null, deck.standIns());
        }
        return not(deck.deck(), "The deck can't be played with the added Defensive Shields. " + wrong);
    }

    private static Playable not(Found deck, String problem) {
        return new Playable(deck, null, problem, Set.of());
    }

    /** @param deck as byId() has it */
    private Playable look(Found deck) {
        if (!deck.whole())
            return not(deck, "Only a part of this deck's cards is known, so it can't be played.");
        WikiDeckFile file = deck.source().opened();
        if (file == null && deck.source().page() != null)
            return not(deck, "GEMP doesn't have the cards of this deck, only their names. So it can't be played from here.");
        if (file != null) {
            if (!file.missing.isEmpty())
                return not(deck, "GEMP doesn't have all cards of this deck yet, so it can't be played. Missing: " + named(file.missing.keySet()) + ".");
            if (!file.notIdentified.isEmpty())
                return not(deck, "Nobody could tell what all cards of this deck are, so it can't be played: " + named(file.notIdentified.keySet()) + ".");
            if (!file.otherSide.isEmpty())
                return not(deck, "This list has cards of the other side, so it can't be played: " + named(file.otherSide.keySet()) + ".");
        }
        // A copy: the finder keeps some decks for as long as it runs
        SwccgDeck cards = new SwccgDeck(deck.name());
        (file == null ? deck.deck().getCards() : file.cards).forEach(cards::addCard);
        (file == null ? deck.deck().getCardsOutsideDeck() : file.cardsOutsideDeck).forEach(cards::addCardOutsideDeck);
        String wrong = null;
        for (String code : codes(deck.format())) {
            wrong = wrong(cards, code);
            if (wrong == null)
                break;
        }
        if (wrong != null || deck.side() == null)
            return not(deck, "This deck doesn't follow the rules for decks, so it can't be played." + (wrong == null ? "" : " " + wrong));
        Set<String> standIns = new LinkedHashSet<>();
        if (file != null)
            file.standIns.values().forEach(standIns::addAll);
        return new Playable(deck, cards, null, standIns);
    }

    private static String named(Collection<String> cards) {
        return String.join(", ", cards.stream().limit(5).toList()) + (cards.size() > 5 ? " and " + (cards.size() - 5) + " more" : "");
    }

    /** A format that anybody may open a table with, or {@code null}. */
    private SwccgFormat hallFormat(String code) {
        SwccgFormat format = _formats.getHallFormat(code);
        return format == null || format.isPlaytesting() ? null : format;
    }

    /** What is wrong with a deck in this format, or {@code null}. */
    private String wrong(SwccgDeck deck, String code) {
        SwccgFormat format = hallFormat(code);
        if (format == null)
            return "There is no such format.";
        try {
            format.validateDeck(format.resolveDeck(deck));
            return null;
        } catch (DeckInvalidException exp) {
            return StringEscapeUtils.unescapeHtml4(String.valueOf(exp.getMessage()).replaceAll("<[^>]*>", ""));
        }
    }

    /** These formats, as far as anybody may open a table with them, then the ones for all decks. */
    private Set<String> codes(String... first) {
        Set<String> codes = new LinkedHashSet<>();
        for (String code : first)
            if (hallFormat(code) != null)
                codes.add(code);
        codes.addAll(COMMON);
        return codes;
    }

    /** The format for these two: the one that the first or else the second was played in, when both may be played there; else one for all decks. {@code null}: none. */
    public String format(Playable deck, Playable other) {
        return codes(deck.deck().format(), other.deck().format()).stream().filter(code -> wrong(deck.cards(), code) == null && wrong(other.cards(), code) == null).findFirst().orElse(null);
    }

    private static boolean sameEvent(Found a, Found b) {
        return a.eventId() != null && a.eventId().equals(b.eventId()) && (a.year() == null || b.year() == null || a.year().equals(b.year()));
    }

    private static int apart(Found a, Found b) {
        return a.year() == null && b.year() == null ? 0 : a.year() == null || b.year() == null ? 100 : Math.abs(a.year() - b.year());
    }

    /**
     * Decks of the other side that can be played against this one: of the same event first, then by how many years lie between them.
     *
     * @param words each must be in the deck's name, player, event, page or start; empty for all
     */
    public List<Opponent> opponents(Playable deck, String words, int most) {
        Found of = deck.deck();
        Side side = of.side() == Side.DARK ? Side.LIGHT : Side.DARK;
        List<String> wanted = words == null || words.isBlank() ? List.of() : List.of(words.strip().toLowerCase(Locale.ROOT).split("\\s+"));
        List<Found> others = _finder.all().stream().filter(other -> other.side() == side && other.whole() && other.source().ready() && has(other, wanted))
                .sorted(Comparator.comparing((Found other) -> !sameEvent(of, other)).thenComparingInt(other -> apart(of, other))
                        .thenComparing(other -> of.format() == null || !of.format().equals(other.format())).thenComparingLong(other -> Math.abs(other.time() - of.time())))
                .limit(LOOKED_AT).toList();
        List<Opponent> opponents = new ArrayList<>();
        for (Found other : others) {
            if (opponents.size() == most)
                break;
            Playable open = look(other.id());
            if (open != null && open.problem() == null && format(deck, open) != null)
                opponents.add(new Opponent(open, sameEvent(of, other) ? "event" : of.year() != null && of.year().equals(other.year()) ? "year" : null));
        }
        return opponents;
    }

    private static boolean has(Found deck, List<String> words) {
        if (words.isEmpty())
            return true;
        String text = (deck.name() + " " + deck.player() + " " + deck.event() + " " + deck.stage() + " " + deck.source().page() + " " + deck.start() + " " + deck.year()).toLowerCase(Locale.ROOT);
        return words.stream().allMatch(text::contains);
    }
}
