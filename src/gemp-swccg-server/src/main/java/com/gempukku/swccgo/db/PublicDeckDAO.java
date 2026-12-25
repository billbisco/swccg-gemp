package com.gempukku.swccgo.db;

import java.util.List;

/**
 * The decks that everybody may read already, one by one, on the pages of events: those of finished tournaments (the page of
 * a tournament), and those of finished league games (the page of the game). A player's saved decks are not among them.
 */
public interface PublicDeckDAO {
    /**
     * @param id       names the deck once and for all: "t12" or "g34d"
     * @param eventId  the event it was played in
     * @param format   the code of the format, or its name; {@code null} when unknown
     * @param time     when the event or the game started, in milliseconds
     * @param contents as {@link DeckSerialization} reads it
     * @param wins     won matches in that tournament; {@code null} for a league
     */
    record PublicDeck(String id, boolean league, String name, String player, String eventId, String event, String format, long time, String contents, Integer wins) {
    }

    /** The latest first. */
    List<PublicDeck> tournamentDecks(int most);

    /** The latest first, one for each player of each finished game. */
    List<PublicDeck> leagueDecks(int most);
}
