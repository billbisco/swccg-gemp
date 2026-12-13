package com.gempukku.swccgo.lrevent;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/**
 * Close GEMP names for a name a director typed (swccg-guild/work#1431): "Ben Bigham" finds "Ben Bighams",
 * "Worm Time" finds "WormTime". Case, spaces and punctuation are ignored; then a few typing differences
 * (letters added, missing or changed) are allowed, more for longer names.
 */
public final class NameMatch {
    private NameMatch() {
    }

    public static List<String> close(String typed, Collection<String> candidates, int limit) {
        String want = squash(typed);
        List<String> found = new ArrayList<>();
        if (want.length() < 2 || candidates == null)
            return found;
        int allowed = Math.max(2, want.length() / 4);
        List<Object[]> scored = new ArrayList<>();
        for (String candidate : candidates) {
            if (candidate == null)
                continue;
            String have = squash(candidate);
            if (have.isEmpty())
                continue;
            int distance = distance(want, have);
            boolean prefix = have.length() >= 3 && (have.startsWith(want) || want.startsWith(have));
            if (distance <= allowed || prefix)
                scored.add(new Object[]{candidate, prefix && distance > allowed ? allowed + 1 : distance});
        }
        scored.sort(Comparator.<Object[]>comparingInt(row -> (Integer) row[1])
                .thenComparing(row -> ((String) row[0]).toLowerCase(Locale.ROOT)));
        for (Object[] row : scored) {
            if (found.size() >= limit)
                break;
            if (!found.contains(row[0]))
                found.add((String) row[0]);
        }
        return found;
    }

    /** True when two names are the same apart from case, spaces and punctuation ("Worm Time" and "WormTime"). */
    public static boolean sameName(String a, String b) {
        return a != null && b != null && !squash(a).isEmpty() && squash(a).equals(squash(b));
    }

    static String squash(String name) {
        if (name == null)
            return "";
        StringBuilder out = new StringBuilder();
        for (char c : name.toLowerCase(Locale.ROOT).toCharArray()) {
            if (Character.isLetterOrDigit(c))
                out.append(c);
        }
        return out.toString();
    }

    /** Letters added, missing or changed to turn one into the other. */
    static int distance(String a, String b) {
        int[] previous = new int[b.length() + 1];
        int[] current = new int[b.length() + 1];
        for (int j = 0; j <= b.length(); j++)
            previous[j] = j;
        for (int i = 1; i <= a.length(); i++) {
            current[0] = i;
            for (int j = 1; j <= b.length(); j++) {
                int change = a.charAt(i - 1) == b.charAt(j - 1) ? 0 : 1;
                current[j] = Math.min(Math.min(current[j - 1] + 1, previous[j] + 1), previous[j - 1] + change);
            }
            int[] swap = previous;
            previous = current;
            current = swap;
        }
        return previous[b.length()];
    }
}
