package com.gempukku.swccgo.framework;

import com.gempukku.swccgo.game.state.EventSerializer;
import com.gempukku.swccgo.game.state.GameEvent;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NamedNodeMap;

import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import java.io.StringWriter;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * What one player's page has on the table after the events it was sent, worked out as the page does it: the cards, the
 * fight that goes on, whose turn and which phase it is, the last statistics, the card infos of a replay, and the question.
 */
public final class ClientTable {
    private static final List<String> OF_A_CARD = List.of("participantId", "zoneOwnerId", "zone", "blueprintId", "locationIndex", "targetCardId",
            "inverted", "sideways", "frozen", "suspended", "collapsed", "systemName", "horizontal");

    private final Document _document;
    private final EventSerializer _serializer = new EventSerializer();
    private final TreeMap<Integer, TreeMap<String, String>> _cards = new TreeMap<>();
    private final TreeMap<String, String> _table = new TreeMap<>();
    private final TreeMap<Integer, String> _fighting = new TreeMap<>();

    public ClientTable() {
        try {
            _document = DocumentBuilderFactory.newInstance().newDocumentBuilder().newDocument();
        } catch (Exception e) {
            throw new AssertionError(e);
        }
    }

    public void play(List<GameEvent> events) {
        for (GameEvent event : events)
            play((Element) _serializer.serializeEvent(_document, event));
    }

    private void play(Element event) {
        String type = event.getAttribute("type");
        switch (type) {
            case "P" -> {
                _cards.clear();
                _table.clear();
                _fighting.clear();
                _table.put("players", event.getAttribute("participantId") + " of " + event.getAttribute("allParticipantIds"));
            }
            case "PCIP", "PCIPAR", "RCIP", "MCIP", "FCIP", "TCO", "ROCIP" -> {
                if (type.startsWith("PCIP") && isPlace(event.getAttribute("zone")))
                    move(Integer.parseInt(event.getAttribute("locationIndex")), 1);
                TreeMap<String, String> card = new TreeMap<>();
                for (String name : OF_A_CARD)
                    if (event.hasAttribute(name))
                        card.put(name, event.getAttribute(name));
                // The place in the row says something of the locations and of what lies at them only
                if (!isPlace(event.getAttribute("zone")) && !event.getAttribute("zone").equals("AT_LOCATION"))
                    card.remove("locationIndex");
                _cards.put(Integer.parseInt(event.getAttribute("cardId")), card);
            }
            case "RCFP" -> {
                for (String gone : event.getAttribute("otherCardIds").split(",")) {
                    _cards.remove(Integer.parseInt(gone));
                    _fighting.remove(Integer.parseInt(gone));
                    _table.remove("info " + gone);
                }
            }
            case "RLFP" -> java.util.Arrays.stream(event.getAttribute("locationIndexes").split(",")).map(Integer::parseInt)
                    .sorted(java.util.Comparator.reverseOrder()).forEach(index -> move(index + 1, -1));
            case "SB", "SA", "SD", "SLC" -> {
                _table.put("fight", type + " at " + event.getAttribute("locationIndex"));
                _fighting.clear();
                for (String ids : List.of(event.getAttribute("otherCardIds"), event.getAttribute("otherCardIds2")))
                    for (String id : ids.split(","))
                        if (!id.isEmpty())
                            _fighting.put(Integer.parseInt(id), ids.equals(event.getAttribute("otherCardIds2")) ? "against" : "with");
            }
            case "ATB" -> _fighting.put(Integer.parseInt(event.getAttribute("cardId")), "with");
            case "RFB" -> _fighting.remove(Integer.parseInt(event.getAttribute("cardId")));
            case "EB", "EA", "ED", "ELC" -> {
                _table.remove("fight");
                _fighting.clear();
            }
            case "GPC" -> _table.put("phase", event.getAttribute("phase"));
            case "TC" -> _table.put("turn", event.getAttribute("participantId"));
            case "GS" -> _table.put("statistics", xml(event));
            case "CI" -> _table.put("info " + event.getAttribute("cardId"), event.getAttribute("info"));
            case "D" -> {
                event.removeAttribute("id");
                _table.put("question", xml(event));
            }
            case "SS", "RSH", "ES" -> _table.put("sabacc", type);
            default -> {
                // Animations and the log leave nothing on the table
            }
        }
    }

    private static boolean isPlace(String zone) {
        return zone.equals("LOCATIONS") || zone.equals("BETWEEN_SITES");
    }

    /** Everything from this place in the row on has another place now. */
    private void move(int from, int by) {
        for (TreeMap<String, String> card : _cards.values()) {
            String at = card.get("locationIndex");
            if (at != null && !at.isEmpty() && Integer.parseInt(at) >= from)
                card.put("locationIndex", String.valueOf(Integer.parseInt(at) + by));
        }
    }

    /** The question is asked of one player; when it was answered, the page has it no longer. */
    public void answered() {
        _table.remove("question");
    }

    public TreeMap<String, String> lines() {
        TreeMap<String, String> lines = new TreeMap<>(_table);
        if (_table.containsKey("fight"))
            lines.put("fight", _table.get("fight") + " " + _fighting);
        for (Map.Entry<Integer, TreeMap<String, String>> card : _cards.entrySet())
            lines.put("card " + String.format("%04d", card.getKey()), card.getValue().toString());
        return lines;
    }

    private static String xml(Element element) {
        // Attributes in the order of their names, whatever order they were set in
        StringBuilder text = new StringBuilder(element.getTagName());
        NamedNodeMap attributes = element.getAttributes();
        for (int i = 0; i < attributes.getLength(); i++)
            text.append(' ').append(attributes.item(i));
        try {
            Transformer writer = TransformerFactory.newInstance().newTransformer();
            writer.setOutputProperty(OutputKeys.OMIT_XML_DECLARATION, "yes");
            for (org.w3c.dom.Node child = element.getFirstChild(); child != null; child = child.getNextSibling()) {
                StringWriter out = new StringWriter();
                writer.transform(new DOMSource(child), new StreamResult(out));
                text.append(out);
            }
        } catch (Exception e) {
            throw new AssertionError(e);
        }
        return text.toString();
    }
}
