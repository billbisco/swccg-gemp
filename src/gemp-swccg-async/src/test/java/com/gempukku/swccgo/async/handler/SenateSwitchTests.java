package com.gempukku.swccgo.async.handler;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Senate Politics is played as battles; its first version is switched off. */
public class SenateSwitchTests {
    @Test
    public void theBattleIsOnAndTheFirstVersionIsOff() {
        assertTrue(RootUriRequestHandler.senateBattleEnabled());
        assertFalse(RootUriRequestHandler.senateEnabled());
    }

    /** "senatebattle" starts with "senate". */
    @Test
    public void theBattlesRouteIsAskedFirst() throws IOException {
        String root = Files.readString(Paths.get("src/main/java/com/gempukku/swccgo/async/handler/RootUriRequestHandler.java"), StandardCharsets.UTF_8);
        int battle = root.indexOf("uri.startsWith(_serverContextPath + \"senatebattle\")");
        assertTrue(battle > 0 && battle < root.indexOf("uri.startsWith(_serverContextPath + \"senate\")"));
    }
}
