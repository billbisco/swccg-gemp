package com.gempukku.swccgo.game.seats;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

/**
 * Who came in which place in a game for more than two players: the winners first, then whoever stayed in longest. A team
 * has one place, and stayed in as long as its last player.
 */
public final class FinishOrder {
    /** @param players in the order of leaving, the last one first; a winner who was never out comes before them */
    public record Place(int place, List<String> players) {
    }

    private FinishOrder() {
    }

    /** @param leftInOrder everybody who went out, the first one first */
    public static List<Place> of(SeatPlan plan, List<String> winners, List<String> leftInOrder) {
        List<Integer> teams = new ArrayList<>();
        for (SeatPlan.Seat seat : plan.getSeats())
            if (!teams.contains(seat.getTeam()))
                teams.add(seat.getTeam());
        int winningTeam = winners.isEmpty() ? -1 : plan.getSeat(winners.get(0)).getTeam();
        Comparator<String> longestFirst = Comparator.comparing((String player) -> stayed(leftInOrder, player)).reversed();
        List<List<String>> order = new ArrayList<>();
        for (int team : teams) {
            List<String> players = plan.getPlayers();
            players.removeIf(player -> plan.getSeat(player).getTeam() != team);
            players.sort(longestFirst);
            order.add(players);
        }
        order.sort(Comparator.comparing((List<String> team) -> plan.getSeat(team.get(0)).getTeam() != winningTeam)
                .thenComparing(team -> team.get(0), longestFirst));
        List<Place> places = new ArrayList<>();
        for (List<String> team : order)
            places.add(new Place(places.size() + 1, Collections.unmodifiableList(team)));
        return places;
    }

    private static int stayed(List<String> leftInOrder, String player) {
        int left = leftInOrder.indexOf(player);
        return left < 0 ? Integer.MAX_VALUE : left;
    }

    /**
     * One line for the game's log, which the page reads (TableModel.order): "Order of finish: 1. Leia; 2. Han (out in
     * round 9: Life Force depleted); 3. ...", teammates joined by " and ".
     */
    static String describe(List<Place> places, Map<String, String> lostBecause, Map<String, Integer> lostInRound) {
        List<String> parts = new ArrayList<>();
        for (Place place : places) {
            List<String> players = new ArrayList<>();
            for (String player : place.players())
                players.add(lostBecause.containsKey(player)
                        ? player + " (out in round " + Math.max(1, lostInRound.getOrDefault(player, 1)) + ": " + lostBecause.get(player) + ")" : player);
            parts.add(place.place() + ". " + String.join(" and ", players));
        }
        return "Order of finish: " + String.join("; ", parts);
    }
}
