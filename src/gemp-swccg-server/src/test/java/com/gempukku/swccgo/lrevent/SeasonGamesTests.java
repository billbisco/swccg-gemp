package com.gempukku.swccgo.lrevent;

import org.junit.Test;

import java.util.List;

import static org.junit.Assert.assertEquals;

public class SeasonGamesTests {
    @Test
    public void playedGamesCountAndForfeitsDoNot() {
        EventPairing played = pairing(1, PairingState.PLAYED);
        EventPairing other = pairing(2, PairingState.PLAYED);
        EventPairing forfeit = pairing(1, PairingState.FORFEIT);
        assertEquals(2, SeasonGames.played(1, List.of(played, other, forfeit)));
        assertEquals(0, SeasonGames.played(9, List.of(played)));
    }

    private static EventPairing pairing(int seat, PairingState state) {
        return new EventPairing(1, 1, 1, seat, seat == 1 ? 2 : 1, 0L, 1L, state, "1", seat, RecordedBy.AUTO, null, seat);
    }
}
