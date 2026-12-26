package com.gempukku.swccgo.tournament;

import com.gempukku.swccgo.db.DeckSerialization;
import com.gempukku.swccgo.game.SwccgCardBlueprintLibrary;
import com.gempukku.swccgo.game.setup.GameSetup;
import com.gempukku.swccgo.logic.vo.SwccgDeck;
import com.google.gson.Gson;
import com.google.gson.JsonParseException;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** What is stored of a player-made queue or tournament, as JSON, so that it goes on after a restart of the server. */
class PlayerMadeEventState {
    private static final int VERSION = 1;
    private static final Gson GSON = new Gson();

    static class Deck {
        String name;
        String cards;
    }

    static class Pair {
        String dark;
        String light;
    }

    // Both
    int v = VERSION;
    boolean running;
    String id;
    String name;
    String format;
    String setup;
    String pairing;
    int totalGames;
    boolean privateEvent;
    String eventType;
    String draftMode;
    String product;
    int packCount;
    List<String> players;
    Map<String, Deck> lightDecks;
    Map<String, Deck> darkDecks;

    // A queue
    String host;
    int maxPlayers;
    int readyCheckSeconds;
    long createdAt;
    boolean started;
    boolean readyCheck;
    List<String> readyPlayers;

    // A tournament
    Tournament.Stage stage;
    int gameNumber;
    long deckBuildStart;
    String cubeSoloType;
    boolean matchPlayGame2;
    List<String> dropped;
    List<String> playing;
    List<Pair> currentPairs;
    List<Pair> matchPairs;
    Map<String, Integer> points;
    Map<String, Integer> gamesPlayed;
    Map<String, Integer> differential;
    Map<String, Integer> lostPile;
    Map<String, Integer> handCards;
    Map<String, Integer> byes;
    Map<String, Long> randomTiebreak;
    Map<String, Integer> matchWins;
    Map<String, Integer> matchDiff;
    Map<String, Integer> matchLost;
    Map<String, Integer> matchHand;
    /** The opponents that each player has met as Dark; the Light side of a meeting follows from it. */
    Map<String, List<String>> metAsDark;
    /** The players who were Dark in the round's first game, and those who were Light. */
    List<String> lastDark;
    List<String> lastLight;
    /** The games so far; {@code null} in one that an older server has stored. */
    List<MadeEventResult.Game> results;
    long startedAt;

    String toJson() {
        return ascii(GSON.toJson(this));
    }

    static String ascii(String json) {
        StringBuilder ascii = new StringBuilder();
        for (char c : json.toCharArray()) {
            if (c < 128)
                ascii.append(c);
            else
                ascii.append(String.format("\\u%04x", (int) c)); // the table can't hold every character of a deck's name
        }
        return ascii.toString();
    }

    /** @throws JsonParseException when this server can't read the state */
    static PlayerMadeEventState fromJson(String json) {
        PlayerMadeEventState state = GSON.fromJson(json, PlayerMadeEventState.class);
        if (state == null || state.v != VERSION || state.id == null || state.players == null)
            throw new JsonParseException("Not the state of a tournament that this server knows");
        return state;
    }

    void setSetup(GameSetup gameSetup) {
        setup = gameSetup == null ? null : gameSetup.toJson();
    }

    GameSetup getSetup() {
        return setup == null ? null : GameSetup.fromJson(setup, format);
    }

    static Map<String, Deck> decks(Map<String, SwccgDeck> decks) {
        Map<String, Deck> result = new LinkedHashMap<>();
        decks.forEach((player, deck) -> {
            Deck stored = new Deck();
            stored.name = deck.getDeckName();
            stored.cards = DeckSerialization.buildContentsFromDeck(deck);
            result.put(player, stored);
        });
        return result;
    }

    static Map<String, SwccgDeck> decks(Map<String, Deck> decks, SwccgCardBlueprintLibrary library) {
        Map<String, SwccgDeck> result = new LinkedHashMap<>();
        if (decks != null)
            decks.forEach((player, deck) -> result.put(player,
                    DeckSerialization.buildDeckFromContents(deck.name, deck.cards, library)));
        return result;
    }

    static List<Pair> pairs(List<ConstructedPairing.GamePair> pairs) {
        return pairs.stream().map(pair -> {
            Pair stored = new Pair();
            stored.dark = pair.darkPlayer;
            stored.light = pair.lightPlayer;
            return stored;
        }).toList();
    }

    static List<ConstructedPairing.GamePair> gamePairs(List<Pair> pairs) {
        return pairs == null ? List.of()
                : pairs.stream().map(pair -> new ConstructedPairing.GamePair(pair.dark, pair.light)).toList();
    }
}
