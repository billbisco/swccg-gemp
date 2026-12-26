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
}
