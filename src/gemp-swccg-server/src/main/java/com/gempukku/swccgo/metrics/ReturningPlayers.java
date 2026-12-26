package com.gempukku.swccgo.metrics;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.SortedSet;
import java.util.TreeMap;

/** Whether new players come back: accounts by the month of their first game, and how many played again. Counts only. */
public class ReturningPlayers {
    /** Played again from day {first} to day {last} after the day of the first game. */
    static final int[][] PERIODS = {{1, 7}, {8, 30}, {31, 90}};

    /**
     * @param month   the month of the first game
     * @param players how many accounts began in it
     * @param back    for each period how many played in it, and of how many: only accounts whose period is over
     */
    public record Cohort(YearMonth month, int players, List<int[]> back) {
    }

    /** @param daysPlayed for each account the days with a game, as days since 1970. Newest month first. */
    public static List<Cohort> byMonth(Collection<? extends SortedSet<Long>> daysPlayed, LocalDate today) {
        Map<YearMonth, List<SortedSet<Long>>> months = new TreeMap<>(java.util.Comparator.reverseOrder());
        for (SortedSet<Long> played : daysPlayed) {
            SortedSet<Long> days = played.headSet(today.toEpochDay() + 1);   // a game entered by hand may have a wrong date, far ahead
            if (!days.isEmpty())
                months.computeIfAbsent(YearMonth.from(LocalDate.ofEpochDay(days.first())), month -> new ArrayList<>()).add(days);
        }
        List<Cohort> cohorts = new ArrayList<>();
        months.forEach((month, players) -> {
            List<int[]> back = new ArrayList<>();
            for (int[] period : PERIODS) {
                int[] count = new int[2];
                for (SortedSet<Long> days : players) {
                    long first = days.first();
                    if (first + period[1] >= today.toEpochDay())
                        continue;
                    count[1]++;
                    if (!days.subSet(first + period[0], first + period[1] + 1).isEmpty())
                        count[0]++;
                }
                back.add(count);
            }
            cohorts.add(new Cohort(month, players.size(), back));
        });
        return cohorts;
    }
}
