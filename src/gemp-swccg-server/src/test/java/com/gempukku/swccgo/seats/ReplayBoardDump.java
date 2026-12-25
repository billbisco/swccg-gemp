package com.gempukku.swccgo.seats;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.serializer.SerializerFeature;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.game.CardInfoRecordingAccess;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.seats.SeatPlan;
import com.gempukku.swccgo.game.state.EventSerializer;
import com.gempukku.swccgo.game.state.GameCommunicationChannel;
import com.gempukku.swccgo.game.state.GameEvent;
import org.w3c.dom.Document;
import org.w3c.dom.Element;

import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import java.io.OutputStream;
import java.lang.management.ManagementFactory;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.zip.Deflater;
import java.util.zip.DeflaterOutputStream;

/**
 * Plays one game between two bots and writes the replay of the first player, as the server keeps it, and what the game
 * says is on table at the end: tools/replay-check.py plays the first and compares. Not a test: run main.
 * <pre>ReplayBoardDump outFolder [pack=wc96|open40] [seed=1] [infos=true|false: with card infos, as replays since December 2026]</pre>
 */
public final class ReplayBoardDump {
    private ReplayBoardDump() {
    }

    public static void main(String[] args) throws Exception {
        Path out = Path.of(args[0]);
        String pack = args.length > 1 ? args[1] : "wc96";
        int seed = args.length > 2 ? Integer.parseInt(args[2]) : 1;
        boolean infos = args.length <= 3 || Boolean.parseBoolean(args[3]);
        SeatsTable table = SeatsTable.withStockDecks(SeatPlan.Mode.ONE_ON_ONE, pack, Side.DARK, Side.LIGHT);
        table.state().setRandomSeed(seed);
        table.seatBots();
        CardInfoRecordingAccess recording = new CardInfoRecordingAccess(table.game, table.plan.getPlayers());
        GameCommunicationChannel replay = infos ? recording.channelFor("p1") : new GameCommunicationChannel("p1", 0);
        table.game.addGameStateListener("p1", replay);
        long start = ManagementFactory.getThreadMXBean().getCurrentThreadCpuTime();
        table.game.startGame();
        table.playUntil(() -> false, 6000);
        long time = (ManagementFactory.getThreadMXBean().getCurrentThreadCpuTime() - start) / 1_000_000;

        Document doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().newDocument();
        Element root = doc.createElement("gameReplay");
        doc.appendChild(root);
        EventSerializer serializer = new EventSerializer();
        int count = 0, infoCount = 0;
        long infoLength = 0;
        for (GameEvent event : replay.consumeGameEvents()) {
            root.appendChild(serializer.serializeEvent(doc, event));
            count++;
            if (event.getCardInfo() != null) {
                infoCount++;
                infoLength += event.getCardInfo().length();
            }
        }
        Files.createDirectories(out);
        String name = pack + "-" + seed + (infos ? "" : "-old");
        Path file = out.resolve(name + ".xml.gz");
        try (OutputStream stream = new DeflaterOutputStream(Files.newOutputStream(file), new Deflater(9))) {
            TransformerFactory.newInstance().newTransformer().transform(new DOMSource(doc), new StreamResult(stream));
        }

        // The cards the player sees at the end, each as [id, zone, whose, which card (null: its back), index of the location]
        JSONArray cards = new JSONArray();
        for (int id = 1; id < 2000; id++) {
            PhysicalCard card = table.state().findCardById(id);
            // An earlier number of a card finds the card too
            Zone zone = card == null || card.getCardId() != id || card.isNotShownOnUserInterface() ? null : card.getZone();
            if (zone == null || !(zone.isPublic() || zone.isVisibleByOwner() && card.getOwner().equals("p1")))
                continue;
            GameEvent shown = new GameEvent(GameEvent.Type.PCIP).card(card, table.state(),
                    com.gempukku.swccgo.logic.GameUtils.canExamineFaceDownStackedCard(table.state(), "p1", card));
            cards.add(new JSONArray(java.util.Arrays.asList(id, zone.name(), card.getZoneOwner(), shown.getBlueprintId(), card.getLocationZoneIndex())));
        }
        JSONObject board = new JSONObject(true);
        board.put("cards", cards);
        Files.writeString(out.resolve(name + ".json"), JSON.toJSONString(board, SerializerFeature.DisableCircularReferenceDetect));
        System.out.println(name + ": " + table.decisions + " decisions, " + time + " ms of processor time, " + count + " events, " + infoCount
                + " infos of " + infoLength + " characters, file " + Files.size(file) + " bytes, finished " + table.game.isFinished() + ", turns " + List.of(table.state().getPlayersLatestTurnNumber("p1"), table.state().getPlayersLatestTurnNumber("p2")));
        System.exit(0);
    }
}
