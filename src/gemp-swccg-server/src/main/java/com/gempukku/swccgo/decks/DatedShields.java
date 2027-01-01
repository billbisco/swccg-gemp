package com.gempukku.swccgo.decks;

import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.game.DeckInvalidException;
import com.gempukku.swccgo.game.SwccgCardBlueprint;
import com.gempukku.swccgo.game.SwccgCardBlueprintLibrary;
import com.gempukku.swccgo.game.SwccgFormat;
import com.google.gson.Gson;

import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.time.DateTimeException;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * The Defensive Shields that a deck of a certain side and format could have outside of it on a certain day, each with the text of that day, by
 * {@code defensive-shield-dates.json}. It never says that a player had them. What can't be told is not offered, but named.
 */
public final class DatedShields {
    /** The current Virtual cards began on this day. Which older Virtual shields were legal when is not in the list. */
    static final LocalDate CURRENT_VIRTUAL = LocalDate.of(2014, 9, 24);

    /**
     * @param problem why nothing is offered, for the player to read, or {@code null}
     * @param day     the day as far as it is known, for the player to read: "24 October 2026", "July 2001"; {@code null} without one
     * @param cards   the ids to add; empty when the deck has all of them
     * @param unsure  names of those that nobody can tell about on that day
     */
    public record Answer(String problem, String day, List<String> cards, List<String> unsure) {
    }

    private static final class Period {
        String id, from, until;

        private boolean has(LocalDate day) {
            return !day.isBefore(LocalDate.parse(from)) && (until == null || day.isBefore(LocalDate.parse(until)));
        }

        private boolean touches(LocalDate first, LocalDate last) {
            return !last.isBefore(LocalDate.parse(from)) && (until == null || first.isBefore(LocalDate.parse(until)));
        }
    }

    static final class Card {
        String name, former;
        boolean noShield;
        List<Period> texts, unsure = List.of();

        /** The text for all days from first to last; {@code null} when there is none, or not the same one on all of them. */
        String on(LocalDate first, LocalDate last) {
            return isUnsure(first, last) ? null : texts.stream().filter(text -> text.has(first) && text.has(last)).map(text -> text.id).findFirst().orElse(null);
        }

        boolean isUnsure(LocalDate first, LocalDate last) {
            return unsure.stream().anyMatch(period -> period.touches(first, last)) || texts.stream().anyMatch(text -> text.touches(first, last) && !(text.has(first) && text.has(last)));
        }

        List<String> ids() {
            return texts.stream().map(text -> text.id).toList();
        }

        String from(String id) {
            return texts.stream().filter(text -> text.id.equals(id)).findFirst().orElseThrow().from;
        }

        String until() {
            return texts.get(texts.size() - 1).until;
        }
    }

    private static final class Cards {
        List<Card> cards;
    }

    private static final List<Card> CARDS = read();

    private DatedShields() {
    }

    private static List<Card> read() {
        try (Reader reader = new InputStreamReader(DatedShields.class.getResourceAsStream("/defensive-shield-dates.json"), StandardCharsets.UTF_8)) {
            return List.copyOf(new Gson().fromJson(reader, Cards.class).cards);
        } catch (IOException exp) {
            throw new IllegalStateException("defensive-shield-dates.json can't be read", exp);
        }
    }

    static List<Card> all() {
        return CARDS;
    }

    /** Whether the list has every Defensive Shield of this set. */
    static boolean isListed(int set) {
        return set >= 1 && set <= 15 || set >= 101 && set <= 112 || set >= 200 && set < 300 || set == 301;
    }

    /** The day of a found deck as far as it is known: "2001-07-14", "2001-07"; {@code null} when only the year is or nothing. The year of a wiki deck is that of the
     *  event's name, and the event can have begun in the one before. */
    public static String dateOf(DeckFinder.Found deck) {
        return deck.date() != null ? deck.date().length() < 7 ? null : deck.date()
                : deck.time() > 0 && deck.source().page() == null ? Instant.ofEpochMilli(deck.time()).atZone(ZoneOffset.UTC).toLocalDate().toString() : null;
    }

    private static Answer not(String problem, String day) {
        return new Answer(problem, day, List.of(), List.of());
    }

    /**
     * @param format   {@code null} when GEMP doesn't have it, or it is not known
     * @param date     "2001-07-14" or "2001-07"; {@code null} when it is not known
     * @param side     {@code null} when it is neither
     * @param recorded all cards that the deck has. A shield among them stays the only one of its kind, whatever version it is
     */
    public static Answer of(SwccgCardBlueprintLibrary library, SwccgFormat format, String date, Side side, Collection<String> recorded) {
        LocalDate first, last;
        try {
            if (date == null)
                return not("The day of this deck is not known, so GEMP can't tell which Defensive Shields were legal.", null);
            boolean month = date.length() == 7;
            first = LocalDate.parse(month ? date + "-01" : date);
            last = month ? first.plusMonths(1).minusDays(1) : first;
        } catch (DateTimeException exp) {
            return not("This is no day that GEMP can read.", null);
        }
        String day = DateTimeFormatter.ofPattern(first.equals(last) ? "d MMMM yyyy" : "MMMM yyyy", Locale.ENGLISH).format(first);
        if (format == null)
            return not("The format of this deck is not known in GEMP, so it can't tell which Defensive Shields were legal.", day);
        if (side == null)
            return not("GEMP can't tell the side of this deck. Put its cards in first.", day);
        if (!format.getValidSets().stream().allMatch(DatedShields::isListed))
            return not("GEMP doesn't know yet from when to when each Defensive Shield was legal in " + format.getName() + ".", day);
        if (format.getValidSets().contains(200) && first.isBefore(CURRENT_VIRTUAL))
            return not("Today's " + format.getName() + " began on 24 September 2014. GEMP doesn't know which Defensive Shields were legal in it before.", day);

        Set<String> there = new HashSet<>();
        for (String id : recorded)
            if (library.getSwccgoCardBlueprint(id) != null)
                there.add(kind(library, id));
        List<String> cards = new ArrayList<>(), unsure = new ArrayList<>();
        for (Card card : CARDS) {
            String current = card.ids().get(card.ids().size() - 1);
            if (library.getSwccgoCardBlueprint(current).getSide() != side || !isAllowed(library, format, card, current) || there.contains(kind(library, current)))
                continue;
            String id = card.on(first, last);
            if (id != null)
                cards.add(id);
            else if (card.isUnsure(first, last))
                unsure.add(card.name);
        }
        return new Answer(cards.isEmpty() && unsure.isEmpty() && there.isEmpty() ? "No Defensive Shield was legal in " + format.getName() + (first.equals(last) ? " on " : " in ") + day + "." : null, day, cards, unsure);
    }

    /** The same for all texts and printings of a card, and another one for its Virtual card, which a deck can have as well. */
    private static String kind(SwccgCardBlueprintLibrary library, String id) {
        SwccgCardBlueprint card = library.getSwccgoCardBlueprint(id);
        return card.getCardCategory() + " " + card.getTitle() + " " + card.hasVirtualSuffix();
    }

    /** By the format's rules of today: its sets and its bans. A withdrawn card counts as the one it was. */
    private static boolean isAllowed(SwccgCardBlueprintLibrary library, SwccgFormat format, Card card, String current) {
        if (card.former != null) {
            Set<Icon> banned = new HashSet<>();
            format.getBannedIcons().forEach(name -> banned.add(Icon.getIconFromName(name)));
            return format.getValidSets().contains(Integer.valueOf(card.former.substring(0, card.former.indexOf('_')))) && !format.getBannedCards().contains(card.former)
                    && banned.stream().noneMatch(icon -> icon != null && library.getSwccgoCardBlueprint(current).hasIcon(icon));
        }
        try {
            format.validateCard(TextState.isTextStateBlueprint(current) ? TextState.currentIdOf(current) : current, false);
            return true;
        } catch (DeckInvalidException exp) {
            return false;
        }
    }
}
