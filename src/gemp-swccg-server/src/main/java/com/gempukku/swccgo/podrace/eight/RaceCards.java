package com.gempukku.swccgo.podrace.eight;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.gempukku.swccgo.logic.podrace.PitCard;
import com.gempukku.swccgo.podrace.PodraceRacers;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * The cards of the race decks with their titles and destiny numbers, without a card game behind them (#2021):
 * resources/podrace/card-destinies.json, which a test compares with the cards of the game.
 */
final class RaceCards {
    private static final JSONObject FILE = load("card-destinies.json"), CHANGES = load("eight-decks.json");

    private RaceCards() {
    }

    /**
     * One card of somebody's race deck.
     * @param id    its own number in this race
     * @param pit   what it does as a pit card, or null
     * @param owner the seat whose deck it comes from: it goes back there
     */
    record Card(int id, String blueprintId, String title, int destiny, PitCard pit, int owner) {
    }

    /**
     * The race deck of a race for two with a few cards changed, so that no Podracer is hopeless in a full field
     * (eight-decks.json: out, in and how many of them).
     */
    static List<String> deckFor(PodraceRacers.Racer racer) {
        List<String> cards = new ArrayList<>(racer.getCards());
        JSONArray changes = CHANGES.getJSONArray(racer.getId());
        for (int i = 0; changes != null && i < changes.size(); i++) {
            JSONObject change = changes.getJSONObject(i);
            for (int n = 0; n < change.getIntValue("count"); n++) {
                int at = cards.indexOf(change.getString("out"));
                if (at < 0)
                    throw new IllegalStateException(racer.getId() + " has no more " + change.getString("out") + " to change");
                cards.set(at, change.getString("in"));
            }
        }
        return cards;
    }

    /** The 60 cards of a race deck for this race. Each card's number tells the seat it belongs to. */
    static List<Card> deck(PodraceRacers.Racer racer, int seat) {
        List<Card> deck = new ArrayList<>();
        for (String id : deckFor(racer))
            deck.add(new Card((seat + 1) * 100 + deck.size(), id, title(id), destiny(id), PitCard.forBlueprint(id), seat));
        return deck;
    }

    static String title(String blueprintId) {
        return card(blueprintId).getString("title");
    }

    static int destiny(String blueprintId) {
        return card(blueprintId).getIntValue("destiny");
    }

    private static JSONObject card(String blueprintId) {
        JSONObject card = FILE.getJSONObject(blueprintId);
        if (card == null)
            throw new IllegalStateException("resources/podrace/card-destinies.json has no card " + blueprintId);
        return card;
    }

    private static JSONObject load(String file) {
        try (InputStream in = RaceCards.class.getResourceAsStream("/podrace/" + file)) {
            return in == null ? new JSONObject() : JSON.parseObject(new String(in.readAllBytes(), StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new IllegalStateException("Cannot read the cards of the race decks", e);
        }
    }
}
