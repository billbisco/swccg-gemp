package com.gempukku.swccgo.ai.seats;

import com.gempukku.swccgo.game.BotIds;
import com.gempukku.swccgo.game.Player;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

public class BotIdsTests {
    @Test
    public void firstBotKeepsItsPlainName() {
        //test1: the only bot at a table has the name it always had, so two-player games are unchanged
        assertEquals("~OzzelBot", BotIds.nextId("BEGINNER", Collections.singletonList("Bill")));
        assertEquals("~YodaBot", BotIds.nextId(" advanced ", null));
        assertEquals("~Rando_Cal", BotIds.nextId("RANDO", Collections.<String>emptyList()));
        assertEquals("an unknown skill is a beginner", "~OzzelBot", BotIds.nextId("what", null));
    }

    @Test
    public void moreOfTheSameKindAreNumbered() {
        //test2: seven bots of one skill get seven different names that all lead back to the same bot
        List<String> table = new ArrayList<>(Collections.singletonList("Bill"));
        for (int i = 0; i < 7; i++)
            table.add(BotIds.nextId("BEGINNER", table));
        assertEquals(Arrays.asList("Bill", "~OzzelBot", "~OzzelBot 2", "~OzzelBot 3", "~OzzelBot 4", "~OzzelBot 5",
                "~OzzelBot 6", "~OzzelBot 7"), table);
        for (String bot : table.subList(1, 8)) {
            assertEquals("~OzzelBot", BotIds.baseId(bot));
            assertEquals("BEGINNER", BotIds.skillOf(bot));
            assertTrue(Player.isBot(bot));
            assertTrue(Player.isDefaultHallBot(bot));
        }
    }

    @Test
    public void aFreedNameIsUsedAgain() {
        //test3: when a bot leaves the table, the next one takes the free name
        assertEquals("~YodaBot 2", BotIds.nextId("ADVANCED", Arrays.asList("~YodaBot", "~YodaBot 3")));
    }

    @Test
    public void peopleAndDealersAreNotHallBots() {
        //test4: a person's name that ends in a number is not shortened, and other bots have no skill
        assertEquals("Bill 2", BotIds.baseId("Bill 2"));
        assertNull(BotIds.skillOf("OzzelBot 2"));
        assertNull(BotIds.skillOf("~Lando"));
        assertNull(BotIds.skillOf(null));
        assertFalse(Player.isDefaultHallBot("~OzzelBot 1"));
        assertFalse(Player.isDefaultHallBot("~OzzelBot two"));
    }
}
