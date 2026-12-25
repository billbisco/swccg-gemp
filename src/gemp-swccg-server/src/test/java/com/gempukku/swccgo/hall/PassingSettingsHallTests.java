package com.gempukku.swccgo.hall;

import com.gempukku.swccgo.ai.AiRegistry;
import com.gempukku.swccgo.db.PlayerGameSettingsDAO;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.ParticipantCommunicationVisitor;
import com.gempukku.swccgo.game.Player;
import com.gempukku.swccgo.game.SwccgGameMediator;
import com.gempukku.swccgo.game.asking.AskingSettings;
import com.gempukku.swccgo.game.asking.AskingSettings.Preset;
import com.gempukku.swccgo.game.asking.KeptAsking;
import com.gempukku.swccgo.game.save.GameSaveCodec;
import com.gempukku.swccgo.game.save.InMemoryGameSaveDAO;
import com.gempukku.swccgo.game.save.SaveBuild;
import com.gempukku.swccgo.game.state.GameEvent;
import com.gempukku.swccgo.guest.PlayNowBot;
import com.gempukku.swccgo.guest.PlayNowSide;
import org.junit.Test;

import java.time.Clock;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.*;

/** The players' settings for passing in advance, from the account into the game and through a restart (docs/passing.md). */
public class PassingSettingsHallTests extends SeatsHallGame {
    private final PlayerGameSettingsDAO _table = mock(PlayerGameSettingsDAO.class);

    private void useTheTable() {
        _server.hallServer.setKeptAsking(new KeptAsking(_table, _server.playerDAO));
    }

    private void keepSaves(InMemoryGameSaveDAO saves) {
        _server.hallServer.enableSeatSaves(saves, new GameSaveCodec(VirtualTableScenario._cardLibrary, VirtualTableScenario._formatLibrary,
                SaveBuild.current()), Clock.systemUTC(), Duration.ofDays(15));
    }

    private AskingSettings of(String player) {
        return _game.getPassing(player);
    }

    @Test
    public void AGameStartsWithWhatTheAccountKeepsAndARestartKeepsWhatTheGameHas() throws Exception {
        //test1: Bill has chosen, Leia has not, Han's account can't be read, and a bot has nothing
        InMemoryGameSaveDAO saves = new InMemoryGameSaveDAO();
        when(_table.load(anyInt())).thenReturn(Map.of());
        when(_table.load(1)).thenReturn(Map.of("passing|presets", "{\"two\":\"EVERY_TIME\",\"more\":\"QUICK\"}", "passing|cards", "{\"1_44\":\"NEVER\",\"1_1\":\"?\"}"));
        when(_table.load(3)).thenThrow(new RuntimeException("no such table"));
        useTheTable();
        keepSaves(saves);
        start("ffa4", "Bill:dark", "Leia:light", "Han:dark", "BEGINNER:light");
        assertEquals(Preset.QUICK, of("Bill").getPreset());
        assertEquals(Map.of("1_44", AskingSettings.Mark.NEVER), of("Bill").getMarks());
        assertEquals(Preset.CONCERNS_ME, of("Leia").getPreset());
        assertEquals(Preset.CONCERNS_ME, of("Han").getPreset());
        assertTrue(of("~OzzelBot").isAskedEveryTime());
        assertNull(of("Onlooker"));
        //test2: after a restart everybody has what they had in the game, not what the account says
        of("Leia").setPreset(Preset.EVERY_TIME);
        of("Bill").setMark("1_12", AskingSettings.Mark.ALWAYS);
        of("Bill").setNext(true);
        //a foil is the same card
        of("Bill").setMark("1_12*", AskingSettings.Mark.ALWAYS);
        assertEquals(2, of("Bill").getMarks().size());
        String bill = of("Bill").toText();
        _server.hallServer.saveSeatGames();
        _server.hallServer.saveSeatGames();
        AiRegistry.unregisterGame(_gameId);
        openServer();
        for (Person person : _people.values())
            _server.member(person.player.getId(), person.player.getName());
        useTheTable();
        keepSaves(saves);
        _server.hallServer.resumeSeatGames();
        _game = _server.swccgoServer.getGameById(_gameId);
        assertNotNull(_game);
        assertEquals(bill, of("Bill").toText());
        assertEquals(Preset.EVERY_TIME, of("Leia").getPreset());
        assertEquals(Preset.CONCERNS_ME, of("Han").getPreset());
    }

    @Test
    public void AGameForTwoAsksEveryTimeUntilThePlayerChooses() throws Exception {
        //test1: against a bot as well, without anything stored
        String gameId = _server.hallServer.startPlayNowGame("guest", null, PlayNowSide.LIGHT, PlayNowBot.values()[0], "10.0.0.1");
        assertTrue(_server.swccgoServer.getGameById(gameId).getPassing(PlayNowSide.LIGHT.getSeatName()).isAskedEveryTime());
    }

    private static List<GameEvent> look(SwccgGameMediator game, Player player, int[] channel) throws Exception {
        List<GameEvent> events = new ArrayList<>();
        ParticipantCommunicationVisitor visitor = mock(ParticipantCommunicationVisitor.class);
        doAnswer(i -> events.add(i.getArgument(0))).when(visitor).visitGameEvent(any());
        doAnswer(i -> channel[0] = i.getArgument(0)).when(visitor).visitChannelNumber(anyInt());
        if (channel[0] < 0)
            game.signupUserForGame(player, visitor);
        else
            game.processVisitor(game.getCommunicationChannel(player, channel[0]), channel[0], player.getName(), visitor);
        events.removeIf(event -> event.getType() != GameEvent.Type.PS);
        return events;
    }

    @Test
    public void OnlyThePlayersOwnPageHears() throws Exception {
        //test1: one event with the latest state, however often it changed; not for the others and not for who watches
        start("ffa3", "Bill:dark", "Leia:light", "Han:dark");
        Player onlooker = _server.member(77, "Onlooker"), bill = _people.get("Bill").player;
        int[] watching = {-1}, bills = {-1}, leias = {-1};
        look(_game, onlooker, watching);
        look(_game, bill, bills);
        look(_game, _people.get("Leia").player, leias);
        of("Bill").setPreset(Preset.QUICK);
        _game.tellPassing("Bill");
        of("Bill").setUntil(AskingSettings.Until.TURN);
        _game.tellPassing("Bill");
        _game.tellPassing("Onlooker");
        List<GameEvent> heard = look(_game, bill, bills);
        assertEquals(1, heard.size());
        assertEquals(Map.of("preset", "QUICK", "until", "TURN", "next", "false", "passed", "0"), heard.get(0).getPassing());
        assertEquals(0, look(_game, onlooker, watching).size());
        assertEquals(0, look(_game, _people.get("Leia").player, leias).size());
        assertEquals(0, look(_game, bill, bills).size());
    }
}
