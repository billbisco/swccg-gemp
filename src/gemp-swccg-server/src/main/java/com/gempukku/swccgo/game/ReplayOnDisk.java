package com.gempukku.swccgo.game;

import com.gempukku.swccgo.game.state.EventSerializer;
import com.gempukku.swccgo.game.state.GameCommunicationChannel;
import com.gempukku.swccgo.game.state.GameEvent;
import com.gempukku.swccgo.logic.decisions.AwaitingDecision;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.w3c.dom.Document;
import org.w3c.dom.Element;

import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;
import java.util.zip.Deflater;
import java.util.zip.DeflaterOutputStream;

/**
 * One player's replay of a game for more than two players, or of a guest's game, written to a file as the game goes on: a game for eight has
 * eight of them, and held in memory they would be the biggest part of it. The text waits in memory up to 64 KB, then it is
 * added to a file next to the finished replays. {@link #finish} makes the replay of it, in the same form as every other.
 */
final class ReplayOnDisk extends GameCommunicationChannel {
    private static final Logger LOG = LogManager.getLogger(ReplayOnDisk.class);
    private static final int MOST_IN_MEMORY = 64 * 1024;

    private final File _file;
    private final CardInfoRecording _cardInfos;
    private final StringWriter _waiting = new StringWriter();
    private final EventSerializer _serializer = new EventSerializer();
    private final Document _document;
    private final Transformer _writer;
    private boolean _broken;

    /** @param file where the text goes while the game is played */
    ReplayOnDisk(String player, File file) throws Exception {
        this(player, file, null, false);
    }

    /** @param cardInfos what the inspector says about the cards goes into the replay too; null when the inspector is not recorded */
    ReplayOnDisk(String player, File file, CardInfoRecording cardInfos) throws Exception {
        this(player, file, cardInfos, false);
    }

    /**
     * @param cardInfos what the inspector says about the cards goes into the replay too
     * @param append    true to keep bytes already in the file (a game that goes on after a restart)
     */
    ReplayOnDisk(String player, File file, CardInfoRecording cardInfos, boolean append) throws Exception {
        super(player, 0);
        _cardInfos = cardInfos;
        _file = file;
        _document = DocumentBuilderFactory.newInstance().newDocumentBuilder().newDocument();
        _writer = TransformerFactory.newInstance().newTransformer();
        _writer.setOutputProperty(OutputKeys.OMIT_XML_DECLARATION, "yes");
        if (!append)
            _file.delete();
    }

    @Override
    public void decisionRequired(String playerId, AwaitingDecision decision) {
        if (_cardInfos != null)
            _cardInfos.changesAt(decision).forEach(this::appendEvent);
        super.decisionRequired(playerId, decision);
    }

    /** A replay that can't be written never stops the game; it is missing in the history then. */
    @Override
    protected synchronized void appendEvent(GameEvent event) {
        if (_broken)
            return;
        if (_cardInfos != null)
            _cardInfos.heard(event);
        try {
            _writer.transform(new DOMSource(_serializer.serializeEvent(_document, event)), new StreamResult(_waiting));
            if (_waiting.getBuffer().length() >= MOST_IN_MEMORY)
                toDisk();
        } catch (Exception exp) {
            LOG.error("The replay of " + getPlayerId() + " can't be written; it is given up", exp);
            giveUp();
        }
    }

    /** Writes what is still in memory, so a restart keeps the game up to here. */
    synchronized void flush() {
        if (_broken || _waiting.getBuffer().length() == 0)
            return;
        try {
            toDisk();
        } catch (Exception exp) {
            LOG.error("The replay of " + getPlayerId() + " can't be written; it is given up", exp);
            giveUp();
        }
    }

    private void toDisk() throws IOException {
        _file.getParentFile().mkdirs();
        try (OutputStream out = new FileOutputStream(_file, true)) {
            out.write(_waiting.toString().getBytes(StandardCharsets.UTF_8));
        }
        _waiting.getBuffer().setLength(0);
        _waiting.getBuffer().trimToSize();
    }

    /**
     * Writes the finished replay.
     * @return false if there is none
     */
    synchronized boolean finish(File replay, String rulesSummary) {
        if (_broken)
            return false;
        try {
            toDisk();
            replay.getParentFile().mkdirs();
            Deflater deflater = new Deflater(9);
            try (OutputStream out = new DeflaterOutputStream(new FileOutputStream(replay), deflater, 16 * 1024);
                 InputStream events = new BufferedInputStream(new FileInputStream(_file))) {
                out.write(start(rulesSummary).getBytes(StandardCharsets.UTF_8));
                events.transferTo(out);
                out.write("</gameReplay>".getBytes(StandardCharsets.UTF_8));
            } finally {
                deflater.end();
            }
            return true;
        } catch (Exception exp) {
            LOG.error("The replay of " + getPlayerId() + " can't be finished", exp);
            replay.delete();
            return false;
        } finally {
            giveUp();
        }
    }

    private String start(String rulesSummary) throws Exception {
        Element root = _document.createElement("gameReplay");
        if (rulesSummary != null)
            root.setAttribute("rules", rulesSummary);
        StringWriter empty = new StringWriter();
        _writer.transform(new DOMSource(root), new StreamResult(empty));
        String element = empty.toString();
        return "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"no\"?>" + element.substring(0, element.lastIndexOf("/>")) + ">";
    }

    /** No replay (any more): the game was called off, or the replay is finished. */
    synchronized void giveUp() {
        _broken = true;
        _waiting.getBuffer().setLength(0);
        _waiting.getBuffer().trimToSize();
        _file.delete();
    }
}
