package com.gempukku.swccgo.ai.seats;

import com.gempukku.swccgo.game.PhysicalCard;

import java.util.List;
import java.util.Random;

/** Plays badly so that battles with several players on a side happen often: battles everybody it may and joins most battles. */
final class EagerToFight implements OpponentPicker {
    private final OpponentPicker _rules = new WeakestFirst();
    private final Random _random;

    EagerToFight(long seed) {
        _random = new Random(seed);
    }

    @Override
    public int chooseBattle(String player, List<List<String>> choices, PhysicalCard location, TableFacts table) {
        int most = -1;
        for (int i = 0; i < choices.size(); i++)
            if (!choices.get(i).isEmpty() && (most < 0 || choices.get(i).size() > choices.get(most).size()))
                most = i;
        return most;
    }

    @Override
    public int chooseSide(String player, List<String> attackers, List<String> defenders, PhysicalCard location, TableFacts table) {
        int number = _random.nextInt(10);
        return number == 0 ? 0 : 1 + number % 2;
    }

    @Override
    public boolean isSafe(String player, List<String> opponents, PhysicalCard location, float added, TableFacts table) {
        return true;
    }

    @Override
    public boolean isBeatable(String player, String opponent, PhysicalCard location, TableFacts table) {
        return true;
    }

    @Override
    public String choose(Reason reason, String player, List<String> opponents, PhysicalCard location, TableFacts table) {
        return _rules.choose(reason, player, opponents, location, table);
    }

    @Override
    public boolean passesPayment(String player, List<String> passTo, TableFacts table) {
        return _rules.passesPayment(player, passTo, table);
    }

    @Override
    public boolean drawsDestiny(String player, List<String> next, TableFacts table) {
        return _rules.drawsDestiny(player, next, table);
    }
}
