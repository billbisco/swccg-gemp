package com.gempukku.swccgo.seats;

import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.game.CardInfoRecordingAccess;
import com.gempukku.swccgo.game.seats.SeatPlan;
import com.gempukku.swccgo.game.state.EventSerializer;
import com.gempukku.swccgo.game.state.GameCommunicationChannel;
import com.gempukku.swccgo.game.state.GameEvent;
import com.gempukku.swccgo.logic.decisions.AwaitingDecision;
import org.junit.jupiter.api.Test;

import javax.xml.parsers.DocumentBuilderFactory;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/** The card infos in a replay: what the inspector said at that moment, the same in every replay of the game. */
public class ReplayCardInfoTests {
    private static final int DECISIONS = 700;

    private static List<GameEvent> infos(GameCommunicationChannel channel) {
        return channel.consumeGameEvents().stream().filter(event -> event.getType() == GameEvent.Type.CI).toList();
    }

    @Test
    public void aReplaySaysWhatEverybodyCouldKnowAtThatMoment() throws Exception {
        SeatsTable table = SeatsTable.withStockDecks(SeatPlan.Mode.ONE_ON_ONE, "open40", Side.DARK, Side.LIGHT);
        table.state().setRandomSeed(2);
        table.seatBots();
        CardInfoRecordingAccess recording = new CardInfoRecordingAccess(table.game, table.plan.getPlayers());
        Map<Integer, String> written = new HashMap<>();
        int[] checked = {0};
        GameCommunicationChannel first = recording.channelFor("p1"), second = recording.channelFor("p2");
        table.game.addGameStateListener("p1", first);
        table.game.addGameStateListener("p2", second);
        // Asked after the two replays were told about the same decision
        table.game.addGameStateListener("watcher", new GameCommunicationChannel("watcher", 0) {
            @Override
            public void decisionRequired(String player, AwaitingDecision decision) {
                List<GameEvent> one = infos(first), two = infos(second);
                //test1: every replay of the game gets the same
                assertEquals(one, two);
                for (GameEvent event : one) {
                    written.put(event.getCardId(), event.getCardInfo());
                    //test2: it is what somebody watching is told in the game now
                    assertEquals(recording.live("somebody watching", event.getCardId()), event.getCardInfo());
                    checked[0]++;
                }
                //test3: and what was written before is still so for every card that is still told about
                if (checked[0] % 7 == 0)
                    written.forEach((card, info) -> {
                        String live = recording.live("somebody watching", card);
                        if (live.contains("At: "))
                            assertEquals(live, info);
                    });
            }
        });
        table.game.startGame();
        table.playUntil(() -> false, DECISIONS);
        assertTrue(checked[0] > 10, "infos: " + checked[0]);
    }

    @Test
    public void anInfoIsWrittenAsAnAttribute() throws Exception {
        //test4: the page reads it from "info"
        var doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().newDocument();
        var element = (org.w3c.dom.Element) new EventSerializer().serializeEvent(doc, new GameEvent(GameEvent.Type.CI).cardInfo(12, "<div>Power: 3</div>"));
        assertEquals("CI", element.getAttribute("type"));
        assertEquals("12", element.getAttribute("cardId"));
        assertEquals("<div>Power: 3</div>", element.getAttribute("info"));
    }
}
