package com.gempukku.swccgo.game;

import com.gempukku.swccgo.game.state.EventSerializer;
import com.gempukku.swccgo.game.state.GameCommunicationChannel;
import com.gempukku.swccgo.game.state.GameEvent;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import org.w3c.dom.Document;
import org.w3c.dom.Element;

import javax.xml.parsers.DocumentBuilderFactory;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.util.List;
import java.util.zip.InflaterInputStream;

import static org.junit.Assert.*;

/** The replay of a big game, written to disk as the game goes on. */
public class ReplayOnDiskTests {
    @Rule
    public TemporaryFolder _folder = new TemporaryFolder();

    @Test
    public void TheReplayIsTheSameAsOneHeldInMemory() throws Exception {
        //test1: every event, in order, with odd characters and more text than waits in memory
        File growing = new File(_folder.getRoot(), "~unfinished/g-1.xml"), done = new File(_folder.getRoot(), "1/abc.xml.gz");
        ReplayOnDisk disk = new ReplayOnDisk("Leia", growing);
        GameCommunicationChannel memory = new GameCommunicationChannel("Leia", 0);
        for (GameCommunicationChannel channel : List.of(disk, memory)) {
            channel.setPlayerOrder(List.of("Leia", "Hän & \"Chewie\""));
            for (int i = 0; i < 3000; i++)
                channel.sendMessage("<div class='cardHint'>Üben " + i + "</div> & ]]> \"so\"\n\ttab");
            channel.setCurrentPhase("Control");
        }
        assertTrue("it grows on disk", growing.length() > 100_000);
        assertTrue(disk.finish(done, "{\"options\":[\"<a>\"]}"));
        Element replay;
        try (InputStream in = new InflaterInputStream(new FileInputStream(done))) {
            replay = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(in).getDocumentElement();
        }
        assertEquals("gameReplay", replay.getTagName());
        assertEquals("{\"options\":[\"<a>\"]}", replay.getAttribute("rules"));
        List<GameEvent> events = memory.consumeGameEvents();
        assertEquals(events.size(), replay.getChildNodes().getLength());
        Document document = DocumentBuilderFactory.newInstance().newDocumentBuilder().newDocument();
        int i = 0;
        for (GameEvent event : events)
            assertTrue("event " + i, replay.getChildNodes().item(i++).isEqualNode(new EventSerializer().serializeEvent(document, event)));
        //test2: nothing else is left, and what comes after the end is not kept
        assertFalse(growing.exists());
        disk.sendMessage("late");
        assertFalse(disk.finish(new File(_folder.getRoot(), "1/late.xml.gz"), null));
        assertFalse(new File(_folder.getRoot(), "1/late.xml.gz").exists());
    }

    @Test
    public void AReplayThatCannotBeWrittenDoesNotStopTheGame() throws Exception {
        //test1: the folder can't be made, because a file has its name
        File inTheWay = _folder.newFile("~unfinished");
        ReplayOnDisk disk = new ReplayOnDisk("Leia", new File(inTheWay, "g-1.xml"));
        for (int i = 0; i < 5000; i++)
            disk.sendMessage("A message of some length, number " + i);
        assertFalse(disk.finish(new File(_folder.getRoot(), "1/abc.xml.gz"), null));
        assertFalse(new File(_folder.getRoot(), "1/abc.xml.gz").exists());
    }
}
