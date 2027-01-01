package com.gempukku.swccgo.decks;

import com.gempukku.swccgo.common.BlueprintModifiers;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.game.SwccgCardBlueprint;
import com.gempukku.swccgo.game.formats.FormatInfo;
import com.gempukku.swccgo.game.formats.SwccgoFormatLibrary;
import com.gempukku.swccgo.logic.GameUtils;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Predicate;

/** Which text of a card was in force on a day, by the dates that GEMP has for the older texts of a printing ({@link TextState}). */
final class TextInForce {
    /** The first words of five cards of Virtual Set 0. GEMP has them only under the number of their withdrawn Legacy copy. The current words came by 31 July 2022. */
    private static final Map<String, String> FIRST_WORDS = Map.of("601_6", "200_79", "601_195", "200_144", "601_196", "200_115", "601_238", "200_143", "601_239", "200_48");
    private static final LocalDate FIRST_WORDS_UNTIL = LocalDate.of(2022, 8, 1);

    private final Function<String, SwccgCardBlueprint> _library;
    /** The older texts of a printing, by its bare id. */
    private final Map<String, Map<String, TextState>> _states = new HashMap<>();

    TextInForce(Function<String, SwccgCardBlueprint> library) {
        _library = library;
    }

    private Map<String, TextState> states(String bare) {
        return _states.computeIfAbsent(bare, key -> {
            Map<String, TextState> states = new HashMap<>();
            for (String state : TextState.allStates()) {
                String id = TextState.textStateIdOf(key, state);
                SwccgCardBlueprint card = _library.apply(id);
                if (card != null && card.getTextState() != null)
                    states.put(id, card.getTextState());
            }
            return states;
        });
    }

    /**
     * The id of the text of this printing on a day; {@code null} when the dates don't tell. On a day between two texts that GEMP has, the words of that day are
     * missing: then it is the current text.
     */
    private String on(String bare, LocalDate day) {
        String found = null;
        LocalDate from = null, ended = null;
        for (Map.Entry<String, TextState> one : states(bare).entrySet()) {
            TextState state = one.getValue();
            if (state.supersededOn() == null)
                return null;
            if (ended == null || state.supersededOn().isBefore(ended))
                ended = state.supersededOn();
            // The end can be the last day that is possible: then the text that came later is the right one
            if (!state.printedOn().isAfter(day) && state.supersededOn().isAfter(day) && (from == null || state.printedOn().isAfter(from))) {
                found = one.getKey();
                from = state.printedOn();
            }
        }
        return found != null ? found : ended != null && !day.isBefore(ended) ? bare : null;
    }

    /**
     * The text for a card that a deck lists with an older one. An end that GEMP has can be the last day that is possible, so an older text that has
     * ended by then has surely ended. The other way round nothing is said: a deck can well have a text from before the day that GEMP knows for it.
     *
     * @param id    a card of GEMP, any text of it
     * @param first the first day that is possible, and last the last one: they differ when only the month or the year is known
     * @return the same printing with the text of that time; the id itself when it is no older text, was still in force, or it can't be told
     */
    String of(String id, LocalDate first, LocalDate last) {
        String plain = BlueprintModifiers.strip(id), bare = TextState.currentIdOf(plain);
        if (FIRST_WORDS.containsKey(plain))
            return first.isBefore(FIRST_WORDS_UNTIL) ? id : FIRST_WORDS.get(plain) + id.substring(plain.length());
        SwccgCardBlueprint card = bare == null ? null : _library.apply(plain);
        if (card == null || card.getTextState() == null || _library.apply(bare) == null)
            return id;
        LocalDate until = card.getTextState().supersededOn();
        if (until == null || first.isBefore(until))
            return id;
        String then = on(bare, first);
        return then == null || !then.equals(on(bare, last)) ? id : then + id.substring(plain.length());
    }

    /**
     * Reads the older texts of a deck that way, and notes each in {@link WikiDeckFile#newerTexts}.
     *
     * @param date "2001", "2001-07" or "2001-07-14"
     */
    void read(WikiDeckFile deck, String date) {
        String[] parts = date.split("-");
        LocalDate first = LocalDate.of(Integer.parseInt(parts[0]), parts.length > 1 ? Integer.parseInt(parts[1]) : 1, parts.length > 2 ? Integer.parseInt(parts[2]) : 1);
        LocalDate last = parts.length > 2 ? first : parts.length > 1 ? first.plusMonths(1).minusDays(1) : first.plusYears(1).minusDays(1);
        for (List<String> cards : List.of(deck.cards, deck.cardsOutsideDeck))
            cards.replaceAll(id -> {
                String then = of(id, first, last);
                if (!then.equals(id)) {
                    deck.newerTexts.put(BlueprintModifiers.strip(then), GameUtils.getFullName(_library.apply(BlueprintModifiers.strip(id))));
                    Set<String> played = deck.standIns.remove(BlueprintModifiers.strip(id));
                    if (played != null)
                        deck.standIns.computeIfAbsent(BlueprintModifiers.strip(then), key -> new LinkedHashSet<>()).addAll(played);
                }
                return then;
            });
    }

    /**
     * The formats that are played with the texts of the day, by code: those of the current play, the dated pools of Virtual Modern (Open as it was) and the
     * novelties. Another format of a certain time has the texts of its own rules, and in Anything Goes a player may choose an older text.
     */
    static Predicate<String> dailyFormats(SwccgoFormatLibrary formats) {
        return code -> {
            FormatInfo info = code == null || formats.getFormat(code) == null ? null : formats.getFormatInfo(formats.getFormat(code).getCode());
            if (info != null && "Premiere - Virtual Modern".equals(info.family()))
                return true;
            return info != null && ("Current play".equals(info.family()) || "Novelty".equals(info.family())) && !code.equals("anything_goes") && !code.startsWith("premiere");
        };
    }
}
