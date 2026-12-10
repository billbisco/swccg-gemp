package com.gempukku.swccgo.lrevent;

/** League 1 is the Players Championship. League 2 is the Challenger League. */
public enum LeagueKind {
    CHAMPIONSHIP, CHALLENGER;

    public String scoringConfig() {
        return "{\"league\":\"" + name() + "\",\"score\":\"wins\"}";
    }
}
