package com.gempukku.swccgo.async.handler;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The league pages ask for a reason for exactly the director changes the server refuses without one
 * (swccg-guild/work#1431 R2, AC3).
 */
public class LeagueReasonListTests {
    @Test
    public void thePagesAskForAReasonWhereTheServerNeedsOne() throws IOException {
        String js = Files.readString(Paths.get("src", "main", "web", "js", "gemp-016", "leagueUi.js"), StandardCharsets.UTF_8);
        Matcher block = Pattern.compile("needsReason:\\s*\\{([^}]*)\\}").matcher(js);
        assertTrue(block.find(), "leagueUi.js lists the actions that need a reason");
        Set<String> page = new TreeSet<>();
        Matcher key = Pattern.compile("\"([a-z0-9-]+)\"\\s*:").matcher(block.group(1));
        while (key.find())
            page.add(key.group(1));
        assertEquals(new TreeSet<>(LongRunningEventRequestHandler.NEEDS_REASON), page);
    }

    @Test
    public void everyCorrectionAndTheReplayNeedAReason() {
        for (String action : new String[]{"void", "replay", "result", "forfeit", "extend", "release", "leg-settings"})
            assertTrue(LongRunningEventRequestHandler.NEEDS_REASON.contains(action), action);
    }
}
