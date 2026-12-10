package com.gempukku.swccgo.db.vo;

/** One finished game's decks and the two seat replays. */
public record StoredLeagueGame(
        int id,
        String winner,
        String loser,
        Integer winnerId,
        Integer loserId,
        String winnerRecording,
        String loserRecording,
        String winnerDeckName,
        String loserDeckName,
        String darkDeck,
        String lightDeck,
        String winnerSide) {
}
