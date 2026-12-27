package com.gempukku.swccgo.womphunt;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;

/** The hunts currently open on this server. They live in memory, like a table that was never saved. */
public final class WompHuntOffice {
    private static final WompHuntOffice OFFICE = new WompHuntOffice();
    private static final char[] CODE = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789".toCharArray();

    private final ConcurrentHashMap<String, WompHuntMatch> matches = new ConcurrentHashMap<>();
    private final Random rng = new Random();

    public static WompHuntOffice get() {
        return OFFICE;
    }

    public WompHuntMatch open(String host, int seats) {
        String id = newId();
        WompHuntMatch match = new WompHuntMatch(id, host, seats, new Random());
        match.join(host);
        matches.put(id, match);
        if (match.seats() == 1)
            match.start(System.currentTimeMillis());
        return match;
    }

    public WompHuntMatch find(String id) {
        if (id == null)
            return null;
        return matches.get(id.trim().toUpperCase());
    }

    public List<WompHuntMatch> lobby() {
        List<WompHuntMatch> open = new ArrayList<>();
        for (WompHuntMatch match : matches.values()) {
            if (!match.over() && match.filled() < match.seats())
                open.add(match);
        }
        return open;
    }

    private String newId() {
        for (int attempt = 0; attempt < 20; attempt++) {
            StringBuilder code = new StringBuilder(4);
            for (int i = 0; i < 4; i++)
                code.append(CODE[rng.nextInt(CODE.length)]);
            String id = code.toString();
            if (!matches.containsKey(id))
                return id;
        }
        return Long.toString(System.currentTimeMillis(), 36).toUpperCase();
    }
}
