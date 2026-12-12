package com.gempukku.swccgo.lrevent;

import java.util.List;

/** Finished games in one season. A forfeit is not a finished game. */
public final class SeasonGames {
    public static final int TEN = 10;
    public static final String TEN_GAMES = "ten-games";

    private SeasonGames() {
    }

    public static int played(int seatId, List<EventPairing> pairings) {
        int count = 0;
        if (pairings == null)
            return 0;
        for (EventPairing pairing : pairings) {
            if (pairing != null && pairing.state() == PairingState.PLAYED
                    && (pairing.playerA() == seatId || pairing.playerB() == seatId))
                count++;
        }
        return count;
    }
}
