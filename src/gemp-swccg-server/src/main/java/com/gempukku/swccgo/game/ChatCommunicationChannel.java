package com.gempukku.swccgo.game;

import com.gempukku.polling.LongPollableResource;
import com.gempukku.polling.WaitingRequest;
import com.gempukku.swccgo.chat.ChatMessage;
import com.gempukku.swccgo.chat.ChatRoomListener;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Set;

/**
 * What one player has to read in a chat room. The player may have the room open on several pages (two tabs of the Game Hall): each says
 * which message it has last, and gets those after it, so messages that one page has are kept a while for the others.
 */
public class ChatCommunicationChannel implements ChatRoomListener {
    /** Messages kept although a page has them: more than come in while another page is on its way to ask. */
    private static final int KEPT = 100;

    private final LinkedList<ChatMessage> _messages = new LinkedList<ChatMessage>();
    private final Set<WaitingRequest> _waiting = new LinkedHashSet<WaitingRequest>();
    private int _latestRead;
    private long _lastConsumed = System.currentTimeMillis();

    @Override
    public void messageReceived(ChatMessage message) {
        synchronized (this) {
            _messages.add(message);
        }
        wakeAll();
    }

    /** Every page that waits asks again; also called when the room gets a new channel for this player. */
    public void wakeAll() {
        List<WaitingRequest> waiting;
        synchronized (this) {
            waiting = new ArrayList<WaitingRequest>(_waiting);
            _waiting.clear();
        }
        waiting.forEach(WaitingRequest::processRequest);
    }

    /** What a page waits for that has the messages up to this one; null for a page that doesn't say, which waits for any. */
    public LongPollableResource after(Integer latestMsgIdRcvd) {
        return new LongPollableResource() {
            @Override
            public boolean registerRequest(WaitingRequest waitingRequest) {
                synchronized (ChatCommunicationChannel.this) {
                    if (!messagesAfter(latestMsgIdRcvd).isEmpty())
                        return true;
                    _waiting.add(waitingRequest);
                    return false;
                }
            }

            @Override
            public void unregisterRequest(WaitingRequest waitingRequest) {
                synchronized (ChatCommunicationChannel.this) {
                    _waiting.remove(waitingRequest);
                }
            }
        };
    }

    private List<ChatMessage> messagesAfter(Integer latestMsgIdRcvd) {
        int latest = latestMsgIdRcvd == null ? _latestRead : latestMsgIdRcvd;
        List<ChatMessage> messages = new LinkedList<ChatMessage>();
        for (ChatMessage message : _messages)
            if (message.getMsgId() > latest)
                messages.add(message);
        return messages;
    }

    /** @param latestMsgIdRcvd the last message the page has; null for a page that doesn't say: what nobody has read yet, once */
    public synchronized List<ChatMessage> consumeMessages(Integer latestMsgIdRcvd) {
        _lastConsumed = System.currentTimeMillis();
        List<ChatMessage> messages = messagesAfter(latestMsgIdRcvd);
        if (latestMsgIdRcvd != null)
            _latestRead = Math.max(_latestRead, latestMsgIdRcvd);
        else if (!messages.isEmpty())
            _latestRead = messages.get(messages.size() - 1).getMsgId();
        while (_messages.size() > KEPT && _messages.getFirst().getMsgId() <= _latestRead)
            _messages.removeFirst();
        return messages;
    }

    public synchronized long getLastAccessed() {
        return _lastConsumed;
    }
}
