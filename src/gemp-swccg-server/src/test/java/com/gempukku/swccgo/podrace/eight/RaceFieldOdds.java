package com.gempukku.swccgo.podrace.eight;

import com.gempukku.swccgo.podrace.PodraceRacers;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.TreeMap;

/**
 * Lets the house race against itself and counts who wins (#2021). The table in docs/podrace-eight.md is from main, with
 * 4,000 races each.
 */
final class RaceFieldOdds {
    private final Map<String, int[]> _racers = new TreeMap<>();
    private final int[] _seats;
    private final int _races;
    private long _legs, _pits, _late, _hits, _onLeader, _fromHalfway;

    RaceFieldOdds(int target, int seats, int races) {
        _seats = new int[seats];
        _races = races;
        List<PodraceRacers.Racer> all = new ArrayList<>(PodraceRacers.get().all()), bag = new ArrayList<>();
        for (int k = 0; k < races; k++) {
            Random random = new Random(k * 31L + seats * 7L + target);
            Map<Integer, PodraceRacers.Racer> racers = new LinkedHashMap<>();
            Map<Integer, String> names = new HashMap<>();
            bag.clear();
            for (int i = 0; i < seats; i++) {
                if (bag.isEmpty()) {
                    bag.addAll(all);
                    Collections.shuffle(bag, random);
                }
                racers.put(i, bag.remove(0));
                names.put(i, "R" + i);
            }
            race(new RaceField(racers, names, target, random), target, random);
        }
    }

    private void race(RaceField field, int target, Random random) {
        HouseRacer house = new HouseRacer(field, target, random);
        int halfway = -1;
        while (!field.isOver()) {
            field.race();
            field.racers().forEach(house::choose);
            int before = field.events().size(), leader = field.order().get(0).seat;
            field.pits();
            for (Map<String, Object> event : field.events().subList(before, field.events().size()))
                if ("pit".equals(event.get("type"))) {
                    _pits++;
                    if ("late".equals(event.get("result")))
                        _late++;
                    else if (event.containsKey("target")) {
                        _hits++;
                        if (event.get("target").equals(leader))
                            _onLeader++;
                    }
                }
            if (halfway < 0 && field.order().get(0).total() > target / 2)
                halfway = field.order().get(0).seat;
        }
        _legs += field.leg();
        for (RaceField.Racer racer : field.racers()) {
            int[] count = _racers.computeIfAbsent(racer.sheet.getId(), id -> new int[2]);
            count[1]++;
            if (racer.place == 1) {
                count[0]++;
                _seats[racer.seat]++;
                if (racer.seat == halfway)
                    _fromHalfway++;
            }
        }
    }

    /** How often each Podracer wins, as a multiple of its part: 1 is what it should be. */
    Map<String, Double> byRacer() {
        Map<String, Double> by = new TreeMap<>();
        _racers.forEach((id, count) -> by.put(id, (double) count[0] * _seats.length / count[1]));
        return by;
    }

    double[] bySeat() {
        return Arrays.stream(_seats).mapToDouble(won -> (double) won * _seats.length / _races).toArray();
    }

    double legs() {
        return (double) _legs / _races;
    }

    public static void main(String[] args) {
        int races = args.length > 0 ? Integer.parseInt(args[0]) : 4000;
        for (int target : new int[]{24, 49}) {
            System.out.println("Over " + target + ": wins in percent");
            System.out.println("| Seats | Anakin | Ben | Dud | Sebulba | Teemto | Should be | Seats from first to last | Legs | Pit cards in a leg | Came too late | Hits on the leader | Leader halfway wins |");
            System.out.println("|---|---|---|---|---|---|---|---|---|---|---|---|---|");
            for (int seats = 2; seats <= 8; seats++) {
                RaceFieldOdds o = new RaceFieldOdds(target, seats, races);
                StringBuilder line = new StringBuilder("| " + seats);
                for (int[] count : o._racers.values())
                    line.append(String.format(" | %.1f", 100.0 * count[0] / count[1]));
                line.append(String.format(" | %.1f |", 100.0 / seats));
                for (int won : o._seats)
                    line.append(String.format(" %.0f", 100.0 * won / races));
                System.out.println(line.append(String.format(" | %.1f | %.1f | %.0f%% | %.0f%% | %.0f%% |", o.legs(), (double) o._pits / o._legs, 100.0 * o._late / o._pits,
                        100.0 * o._onLeader / o._hits, 100.0 * o._fromHalfway / races)));
            }
        }
    }
}
