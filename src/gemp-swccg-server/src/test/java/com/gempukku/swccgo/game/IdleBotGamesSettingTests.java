package com.gempukku.swccgo.game;

import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.assertEquals;

public class IdleBotGamesSettingTests {
    private static int minutes(String value, String testAccounts) {
        Map<String, String> properties = new HashMap<>();
        properties.put("botGames.closeIdleMinutes", value);
        properties.put("testAccounts.enabled", testAccounts);
        return IdleBotGames.closeAfterMinutes(properties::get);
    }

    @Test
    public void OnlyATestServerClosesByItself() {
        //test1: "auto", nothing and nonsense: 10 minutes with test accounts, never without
        for (String value : new String[]{"auto", null, "", "soon"}) {
            assertEquals(10, minutes(value, "true"));
            assertEquals(0, minutes(value, "false"));
            assertEquals(0, minutes(value, null));
        }
        //test2: a number decides, on both
        assertEquals(30, minutes("30", "false"));
        assertEquals(0, minutes("0", "true"));
        assertEquals(0, minutes("-5", "true"));
        //test3: the file as it is, where nothing is set (Play)
        assertEquals(0, IdleBotGames.closeAfterMinutes());
    }

    @Test
    public void AMiniGameClosesEverywhere() {
        //test1: 15 minutes, on a test server no later than the other games against bots
        assertEquals(15, miniGames(null, "false"));
        assertEquals(15, miniGames("soon", "false"));
        assertEquals(10, miniGames("15", "true"));
        //test2: a number decides, and 0 is never
        assertEquals(5, miniGames("5", "true"));
        assertEquals(40, miniGames("40", "false"));
        assertEquals(0, miniGames("0", "true"));
        //test3: the file as it is (Play)
        assertEquals(15, IdleBotGames.closeMiniGamesAfterMinutes());
    }

    private static int miniGames(String value, String testAccounts) {
        Map<String, String> properties = new HashMap<>();
        properties.put("miniGames.closeIdleMinutes", value);
        properties.put("testAccounts.enabled", testAccounts);
        return IdleBotGames.closeMiniGamesAfterMinutes(properties::get);
    }
}
