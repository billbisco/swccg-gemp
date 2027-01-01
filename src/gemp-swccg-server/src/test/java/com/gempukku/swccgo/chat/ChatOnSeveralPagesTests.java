package com.gempukku.swccgo.chat;

import com.gempukku.swccgo.game.ChatCommunicationChannel;
import org.junit.Test;

import java.util.List;
import java.util.stream.Collectors;

import static org.junit.Assert.*;

/** One player with the same room open on two pages: both get every message, and neither keeps the other waiting. */
public class ChatOnSeveralPagesTests {
    private final ChatRoomMediator _room = new ChatRoomMediator("Game Hall", true, 60, false, null, true, false);

    private ChatCommunicationChannel channel() throws Exception {
        return _room.getChatRoomListener("alice");
    }

    private List<String> after(Integer latest) throws Exception {
        return channel().consumeMessages(latest).stream().map(ChatMessage::getMessage).collect(Collectors.toList());
    }

    @Test
    public void BothPagesGetEveryMessage() throws Exception {
        _room.joinUser("alice", false, false);
        _room.joinUser("alice", false, false);
        _room.sendMessage("bob", "one", false);
        int one = channel().consumeMessages(-1).get(0).getMsgId();
        _room.sendMessage("bob", "two", false);
        assertEquals("the quick page", List.of("two"), after(one));
        assertEquals("has it, and asks on", List.of(), after(one + 1));
        assertEquals("the slow page", List.of("one", "two"), after(-1));
    }

    @Test
    public void AMessageWakesBothAndAPageThatHasItAllWaits() throws Exception {
        _room.joinUser("alice", false, false);
        _room.sendMessage("bob", "one", false);
        int one = channel().consumeMessages(-1).get(0).getMsgId();
        after(one);
        int[] woken = new int[2];
        assertTrue("there is something for a page without it", channel().after(-1).registerRequest(() -> fail()));
        assertFalse(channel().after(one).registerRequest(() -> woken[0]++));
        assertFalse(channel().after(one).registerRequest(() -> woken[1]++));
        _room.sendMessage("bob", "two", false);
        assertArrayEquals(new int[]{1, 1}, woken);
        _room.sendMessage("bob", "three", false);
        assertArrayEquals("each is woken once", new int[]{1, 1}, woken);
    }

    @Test
    public void ANewPageWakesTheOneThatWaits() throws Exception {
        List<ChatMessage> start = _room.joinUser("alice", false, false);
        assertTrue(start.isEmpty());
        int[] woken = new int[1];
        assertFalse(channel().after(-1).registerRequest(() -> woken[0]++));
        _room.joinUser("alice", false, false);
        assertEquals(1, woken[0]);
    }

    @Test
    public void APageThatDoesNotSayWhatItHasGetsEachMessageOnce() throws Exception {
        _room.joinUser("alice", false, false);
        _room.sendMessage("bob", "one", false);
        assertEquals(List.of("one"), after(null));
        assertEquals(List.of(), after(null));
        _room.sendMessage("bob", "two", false);
        assertEquals(List.of("two"), after(null));
    }

    @Test
    public void UnreadMessagesAreKeptAndReadOnesMakeRoom() throws Exception {
        _room.joinUser("alice", false, false);
        for (int i = 0; i < 300; i++)
            _room.sendMessage("bob", "m" + i, false);
        List<ChatMessage> all = channel().consumeMessages(0);
        assertEquals(300, all.size());
        after(all.get(299).getMsgId());
        assertEquals("a second page still gets the last ones", 100, after(-1).size());
    }
}
