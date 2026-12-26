package com.gempukku.swccgo.metrics;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.SortedSet;
import java.util.TreeSet;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class ReturningPlayersTests {
    private static final LocalDate TODAY = LocalDate.of(2026, 12, 26);

    private static SortedSet<Long> played(String... days) {
        SortedSet<Long> set = new TreeSet<>();
        for (String day : days)
            set.add(LocalDate.parse(day).toEpochDay());
        return set;
    }

    @Test
    public void PlayersAreCountedByTheMonthOfTheirFirstGame() {
        List<ReturningPlayers.Cohort> cohorts = ReturningPlayers.byMonth(List.of(
                played("2026-09-30", "2026-10-07"),               // the last day of the first period
                played("2026-09-01"),                             // never again
                played("2026-09-01", "2026-09-09", "2026-10-02"), // day 8 and day 31
                played("2026-12-18", "2026-12-19"),               // the first seven days ended yesterday
                played("2026-12-19", "2026-12-20"),               // they end today: not over
                played("2612-01-19"),                             // no such day yet
                played()), TODAY);
        assertEquals(List.of(YearMonth.of(2026, 12), YearMonth.of(2026, 9)), cohorts.stream().map(ReturningPlayers.Cohort::month).toList());

        ReturningPlayers.Cohort december = cohorts.get(0), september = cohorts.get(1);
        assertEquals(2, december.players());
        assertArrayEquals(new int[]{1, 1}, december.back().get(0));
        assertArrayEquals(new int[]{0, 0}, december.back().get(1));
        assertEquals(3, september.players());
        assertArrayEquals(new int[]{1, 3}, september.back().get(0));
        assertArrayEquals(new int[]{1, 3}, september.back().get(1));
        // 30 September and 90 days is 29 December: not over
        assertArrayEquals(new int[]{1, 2}, september.back().get(2));
    }

    @Test
    public void NobodyIsNoMonth() {
        assertEquals(List.of(), ReturningPlayers.byMonth(List.of(), TODAY));
    }
}
