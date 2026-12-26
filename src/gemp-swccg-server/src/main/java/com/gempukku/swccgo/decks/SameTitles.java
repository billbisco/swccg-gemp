package com.gempukku.swccgo.decks;

import com.gempukku.swccgo.common.Side;
import com.google.gson.Gson;

import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Titles that two different cards of one side have, such as Alter of Premiere and of Coruscant (swccg-guild/work#1851). The finder, which knows cards by
 * title, calls them "Alter (Premiere)" and "Alter (Coruscant)". GEMP doesn't know which printings are one card; the wiki does, and its program
 * {@code authoring/decks/src/same_title.py} writes the list {@code same-title-cards.json}.
 */
final class SameTitles {
    /** @param ids of the printings, without signs for foil and the like; @param pages the wiki's pages of them */
    record Card(String title, Side side, String name, List<String> ids, List<String> pages) {
    }

    private static final List<Card> CARDS = read();
    private static final Map<String, Card> BY_ID = new HashMap<>(), BY_PAGE = new HashMap<>();
    private static final Map<String, String> TITLES = new HashMap<>();
    static {
        for (Card card : CARDS) {
            card.ids.forEach(id -> BY_ID.put(id, card));
            card.pages.forEach(page -> BY_PAGE.put(page, card));
            TITLES.put(card.name, card.title);
        }
    }

    private SameTitles() {
    }

    private static List<Card> read() {
        try (Reader reader = new InputStreamReader(SameTitles.class.getResourceAsStream("/same-title-cards.json"), StandardCharsets.UTF_8)) {
            return List.of(new Gson().fromJson(reader, Card[].class));
        } catch (IOException exp) {
            throw new IllegalStateException("same-title-cards.json can't be read", exp);
        }
    }

    static Collection<Card> all() {
        return CARDS;
    }

    /** The finder's name of a card: its title, or "Alter (Coruscant)". id: with or without the signs for foil and the like */
    static String name(String id, String title) {
        Card card = BY_ID.get(id.replaceAll("[^0-9_].*$", ""));
        return card != null && card.title.equals(title) ? card.name : title;
    }

    /** The card that this page of the wiki is about, or {@code null} when its title is its own. */
    static Card ofPage(String page) {
        return page == null ? null : BY_PAGE.get(page);
    }

    /** "Alter" for "Alter (Coruscant)"; every other title as it is. */
    static String title(String name) {
        return TITLES.getOrDefault(name, name);
    }
}
