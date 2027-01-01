package com.gempukku.swccgo.ai.seats;

import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.Player;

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
    private static final int TOO_LITTLE_LIFE_FORCE = 6;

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

    /**
     * Everybody we outnumber by half again: the most of them, for they share our attrition and nobody of them can come to
     * help later. Nobody like that: the choice with the best odds, if we can win it at all; equal odds, the one with the
     * least Life Force.
     */
    @Override
    public int chooseBattle(String player, List<List<String>> choices, PhysicalCard location, TableFacts table) {
        float own = table.getPower(player, location);
        int best = -1;
        for (int i = 0; i < choices.size(); i++) {
            float power = power(choices.get(i), location, table);
            if (choices.get(i).isEmpty() || own + DESTINY < power)
                continue;
            if (best < 0) {
                best = i;
                continue;
            }
            float bestPower = power(choices.get(best), location, table);
            boolean easy = own >= 1.5f * power, bestEasy = own >= 1.5f * bestPower;
            if (easy != bestEasy ? easy : power != bestPower ? power > bestPower == easy
                    : leastLifeForce(choices.get(i), table) < leastLifeForce(choices.get(best), table))
                best = i;
        }
        return best;
    }

    /**
     * Helps a side that wins with us, when the enemy is the stronger rival (the most Life Force of anybody on the two
     * sides). Stays out when it would hardly matter, or with little Life Force left.
     */
    @Override
    public int chooseSide(String player, List<String> attackers, List<String> defenders, PhysicalCard location, TableFacts table) {
        float own = table.getPower(player, location);
        float attack = power(attackers, location, table), defense = power(defenders, location, table);
        if (own <= 0 || own * 3 < Math.max(attack, defense) || table.getLifeForce(player) <= TOO_LITTLE_LIFE_FORCE)
            return 0;
        int attackersRank = mostLifeForce(attackers, table), defendersRank = mostLifeForce(defenders, table);
        if (defendersRank >= attackersRank && attack + own >= defense + DESTINY)
            return 1;
        if (attackersRank >= defendersRank && defense + own >= attack + DESTINY)
            return 2;
        return 0;
    }

    /**
     * To a partner only when it costs them less: the team should lose as little as it can. To a rival who helps in this
     * battle always: whoever paid most is asked first and may pass, so in the end everybody pays about the same.
     */
    @Override
    public boolean passesPayment(String player, List<String> passTo, boolean partners, TableFacts table) {
        if (!partners)
            return true;
        float own = table.getLossPerPoint(player);
        for (String teammate : passTo)
            if (table.getLossPerPoint(teammate) < own)
                return true;
        return false;
    }

    /** Draws unless a bot after us has a better deck for it. A person had to be asked before us, so nobody is overruled. */
    @Override
    public boolean drawsDestiny(String player, List<String> next, TableFacts table) {
        float own = table.getAverageDestiny(player);
        for (String teammate : next)
            if (!Player.isBot(teammate))
                return true;
        for (String teammate : next)
            if (table.getAverageDestiny(teammate) > own)
                return false;
        return true;
    }

    private static float power(List<String> players, PhysicalCard location, TableFacts table) {
        float power = 0;
        for (String player : players)
            power += table.getPower(player, location);
        return power;
    }

    private static int leastLifeForce(List<String> players, TableFacts table) {
        int least = Integer.MAX_VALUE;
        for (String player : players)
            least = Math.min(least, table.getLifeForce(player));
        return least;
    }

    private static int mostLifeForce(List<String> players, TableFacts table) {
        int most = 0;
        for (String player : players)
            most = Math.max(most, table.getLifeForce(player));
        return most;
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
