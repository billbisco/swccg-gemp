package com.gempukku.swccgo.lrevent;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** The win-loss record after each of a seat's finished games, in week order. */
public final class RunningRecord {
    private RunningRecord() {
    }

    public static Map<Integer, String> afterEachGame(int seatId, List<EventPairing> pairings) {
        List<EventPairing> mine = pairings.stream()
                .filter(pairing -> pairing.playerA() == seatId || pairing.playerB() == seatId)
                .sorted(Comparator.comparingLong(EventPairing::windowStart).thenComparingInt(EventPairing::id))
                .toList();
        Map<Integer, String> records = new HashMap<>();
        int wins = 0;
        int losses = 0;
        for (EventPairing pairing : mine) {
            if (pairing.state() != PairingState.PLAYED && pairing.state() != PairingState.FORFEIT)
                continue;
            if (pairing.winnerId() == null)
                continue;
            if (pairing.winnerId() == seatId)
                wins++;
            else
                losses++;
            records.put(pairing.id(), wins + "-" + losses);
        }
        return records;
    }
}
