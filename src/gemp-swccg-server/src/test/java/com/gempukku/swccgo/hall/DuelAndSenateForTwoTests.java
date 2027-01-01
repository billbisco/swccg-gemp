package com.gempukku.swccgo.hall;

import com.gempukku.swccgo.ai.SwccgAiController;
import com.gempukku.swccgo.ai.lightsaber.LightsaberAi;
import com.gempukku.swccgo.ai.senatebattle.SenateBattleAi;
import com.gempukku.swccgo.common.GameEndReason;
import com.gempukku.swccgo.game.GameRecorder;
import com.gempukku.swccgo.game.Player;
import com.gempukku.swccgo.game.SwccgGameMediator;
import com.gempukku.swccgo.lightsaber.Duelists;
import com.gempukku.swccgo.lightsaber.LightsaberTableView;
import com.gempukku.swccgo.senatebattle.SenateBattleLeaders;
import com.gempukku.swccgo.senatebattle.SenateBattleView;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.BiFunction;
import java.util.function.Supplier;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/** Lightsaber Combat and Senate Politics between two people (swccg-guild/work#1989). */
@SuppressWarnings("unchecked")
public class DuelAndSenateForTwoTests {
    private final PlayNowTestServer _server = new PlayNowTestServer();
    private final Player _host = _server.member(51, "Host"), _guest = _server.member(52, "Guest");

    private void recorder() {
        when(_server.gameRecorder.recordGame(any(), any(), any(), any())).thenReturn(mock(GameRecorder.GameRecordingInProgress.class));
        when(_server.gameRecorder.recordGame(any(), any(), any(), any(), any())).thenReturn(mock(GameRecorder.GameRecordingInProgress.class));
    }

    private SwccgGameMediator duel(String hosts, String guests, boolean quick) throws Exception {
        recorder();
        return _server.swccgoServer.getGameById(_server.hallServer.createLightsaberCombatForTwo(_host, hosts, _guest, guests, quick, true));
    }

    private SwccgGameMediator senate(String hosts, String guests, boolean quick) throws Exception {
        recorder();
        return _server.swccgoServer.getGameById(_server.hallServer.createSenateBattleForTwo(_host, hosts, _guest, guests, quick, true));
    }

    /** Plays to the end as two people, looking at what each of them sees on the way. Returns the winner. */
    private String play(SwccgGameMediator game, Supplier<SwccgAiController> mind, BiFunction<SwccgGameMediator, String, Map<String, Object>> view, String seats) {
        assertFalse(game.isBotGame());
        SwccgAiController hosts = mind.get(), guests = mind.get();
        for (int i = 0; i < 3000 && !game.isFinished(); i++)
            for (Player player : new Player[]{_host, _guest}) {
                if (i % 5 == 0)
                    for (Player viewer : new Player[]{_host, _guest}) {
                        List<Map<String, Object>> seen = (List<Map<String, Object>>) view.apply(game, viewer.getName()).get(seats);
                        assertEquals(viewer.getName(), seen.get(0).get("seat"), "your own side comes first");
                        assertNotNull(seen.get(0).get("hand"));
                        assertNull(seen.get(1).get("hand"), "nobody sees the other's hand");
                        assertNull(seen.get(1).get("myCombatCards"));
                        assertNull(seen.get(1).get("next"));
                        assertEquals(false, seen.get(1).get("ai"));
                    }
                game.answerWithAi(player, player == _host ? hosts : guests, decision -> true);
            }
        assertTrue(game.isFinished());
        Map<String, Object> end = view.apply(game, "Host");
        assertNull(end.get("left"));
        return (String) end.get("winner");
    }

    @Test
    public void everyDuelEnds() throws Exception {
        Set<String> winners = new HashSet<>();
        for (Duelists.Entry one : Duelists.get().all())
            for (Duelists.Entry two : Duelists.get().opponentsOf(one))
                winners.add(play(duel(one.getId(), two.getId(), !two.getId().equals("maul")), LightsaberAi::new, LightsaberTableView::build, "duelists"));
        assertEquals(Set.of("Host", "Guest"), winners);
    }

    @Test
    public void everyDebateEnds() throws Exception {
        Set<String> winners = new HashSet<>();
        for (SenateBattleLeaders.Entry one : SenateBattleLeaders.get().all())
            for (SenateBattleLeaders.Entry two : SenateBattleLeaders.get().opponentsOf(one))
                winners.add(play(senate(one.getId(), two.getId(), !two.getId().equals("orn")), SenateBattleAi::new, SenateBattleView::build, "sides"));
        assertEquals(Set.of("Host", "Guest"), winners);
    }

    @Test
    public void whoeverLeavesGivesItToTheOther() throws Exception {
        SwccgGameMediator duel = duel("luke", "vader", true), senate = senate("amidala", "lottdod", true);
        duel.getSwccgGame().playerLost("Host", GameEndReason.LOSS__CONCEDED);
        senate.getSwccgGame().playerLost("Guest", GameEndReason.LOSS__CONCEDED);
        assertEquals("Host", LightsaberTableView.build(duel, "Guest").get("left"));
        assertEquals("Guest", LightsaberTableView.build(duel, "Guest").get("winner"));
        assertEquals("Guest", SenateBattleView.build(senate, "Host").get("left"));
    }

    @Test
    public void lightAgainstDark() {
        assertThrows(HallException.class, () -> duel("luke", "yoda", true));
        assertThrows(HallException.class, () -> duel("luke", "", true));
        assertThrows(HallException.class, () -> senate("amidala", "valorum", true));
        assertThrows(HallException.class, () -> senate("amidala", null, true));
        for (FriendGame game : List.of(FriendGame.LIGHTSABER, FriendGame.SENATE)) {
            String one = game == FriendGame.SENATE ? "lottdod" : "vader";
            assertTrue(game.isTable(one) && game.isTable(one + "-long"));
            assertFalse(game.isTable("nobody") || game.isTable(null));
            assertEquals(one, game.describe(one + "-long").get("choice"));
            assertTrue((int) game.describe(one + "-long").get("over") > (int) game.describe(one).get("over"));
        }
    }
}
