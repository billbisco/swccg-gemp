package com.gempukku.swccgo.hall;

import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.game.GameRecorder;
import com.gempukku.swccgo.logic.GameUtils;
import org.w3c.dom.Element;

import javax.xml.parsers.DocumentBuilderFactory;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertNotNull;

/** Reads the finished replays of a game as the page gets them, one view at a time. */
final class RecordedViews {
    private RecordedViews() {
    }

    static String text(GameRecorder recorder, String gameId, String view) throws Exception {
        try (InputStream file = recorder.getRecordedGame(GameRecorder.GAME_LINK, gameId, view)) {
            assertNotNull(file, "a replay for " + view);
            return new String(file.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    static List<Element> events(GameRecorder recorder, String gameId, String view) throws Exception {
        Element replay = DocumentBuilderFactory.newInstance().newDocumentBuilder()
                .parse(new ByteArrayInputStream(text(recorder, gameId, view).getBytes(StandardCharsets.UTF_8))).getDocumentElement();
        List<Element> events = new ArrayList<>();
        for (int i = 0; i < replay.getChildNodes().getLength(); i++)
            events.add((Element) replay.getChildNodes().item(i));
        return events;
    }

    /** The last lines of the game's log. */
    static String end(List<Element> events) {
        List<String> lines = events.stream().map(event -> event.getAttribute("message")).filter(line -> !line.isEmpty()).toList();
        return String.join(" | ", lines.subList(Math.max(0, lines.size() - 6), lines.size()));
    }

    /** The cards shown face up in a place that this view may not look into: somebody else's hand, a deck, a pile. */
    static List<String> leaks(List<Element> events, String view) {
        List<String> leaks = new ArrayList<>();
        for (Element event : events) {
            String card = event.getAttribute("blueprintId"), place = event.getAttribute("zone");
            // a card that is being played is in no zone yet, or still in the pile it is played from (IP); everybody sees it
            if (card.isEmpty() || "IP".equals(event.getAttribute("type")) || place.isEmpty() || GameUtils.isGenericCardBack(card))
                continue;
            Zone zone = Zone.valueOf(place);
            if (zone != Zone.VOID && !zone.isPublic() && !(zone.isVisibleByOwner() && view.equals(event.getAttribute("participantId"))))
                leaks.add(event.getAttribute("type") + " " + card + " in " + place + " of " + event.getAttribute("participantId"));
        }
        return leaks;
    }
}
