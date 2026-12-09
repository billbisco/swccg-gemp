package com.gempukku.swccgo.watch;

import java.util.List;

/** The scenarios a Test hall can open. Play never lists these. */
public final class GameScenarios {
    private static final List<GameScenario> ALL = List.of(BattleDamage30Scenario.INSTANCE);

    private GameScenarios() {
    }

    public static List<GameScenario> all() {
        return ALL;
    }

    public static GameScenario byId(String id) {
        if (id == null)
            return null;
        for (GameScenario scenario : ALL) {
            if (scenario.id().equals(id))
                return scenario;
        }
        return null;
    }
}
