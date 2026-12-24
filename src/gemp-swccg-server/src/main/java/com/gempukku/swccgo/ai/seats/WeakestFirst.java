package com.gempukku.swccgo.ai.seats;

import com.gempukku.swccgo.game.PhysicalCard;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Simple rules for several opponents. Battle: the weakest one there that we can beat. Force drain and cards: the one
 * with the least Life Force, who is closest to being out. When two are equal, the one we chose least often, so the
 * trouble is spread; then the first in turn order after us.
 */
public final class WeakestFirst implements OpponentPicker {
    /** We start a battle with at most this much less power: about what one battle destiny draw brings. */
    static final float DESTINY = 3;

    private final Map<String, Integer> _timesChosen = new HashMap<>();

    @Override
    public String choose(Reason reason, String player, List<String> opponents, PhysicalCard location, TableFacts table) {
        String best = null;
        for (String opponent : opponents)
            if (best == null || compare(reason, player, opponent, best, location, table) < 0)
                best = opponent;
        _timesChosen.merge(best, 1, Integer::sum);
        return best;
    }

    /** Below 0 when the first opponent is the better choice. */
    private int compare(Reason reason, String player, String one, String other, PhysicalCard location, TableFacts table) {
        int order = 0;
        if (reason == Reason.FIGHT) {
            order = Boolean.compare(isBeatable(player, other, location, table), isBeatable(player, one, location, table));
            if (order == 0)
                order = Float.compare(table.getPower(one, location), table.getPower(other, location));
        }
        if (order == 0)
            order = Integer.compare(table.getLifeForce(one), table.getLifeForce(other));
        if (order == 0)
            order = Integer.compare(_timesChosen.getOrDefault(one, 0), _timesChosen.getOrDefault(other, 0));
        return order;
    }

    @Override
    public boolean isBeatable(String player, String opponent, PhysicalCard location, TableFacts table) {
        return table.getPower(player, location) + DESTINY >= table.getPower(opponent, location);
    }

    /** Each battle is against one opponent, so the strongest counts; but not against twice our power in all. */
    @Override
    public boolean isSafe(String player, List<String> opponents, PhysicalCard location, float added, TableFacts table) {
        float own = table.getPower(player, location) + added, strongest = 0, all = 0;
        for (String opponent : opponents) {
            float power = table.getPower(opponent, location);
            strongest = Math.max(strongest, power);
            all += power;
        }
        return own + DESTINY >= strongest && 2 * own + DESTINY >= all;
    }
}
