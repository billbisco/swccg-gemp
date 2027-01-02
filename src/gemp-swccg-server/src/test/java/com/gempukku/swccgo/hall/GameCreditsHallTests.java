package com.gempukku.swccgo.hall;

import com.gempukku.swccgo.ai.SwccgAiController;
import com.gempukku.swccgo.ai.asteroid.AsteroidAi;
import com.gempukku.swccgo.ai.models.BeginnerAi;
import com.gempukku.swccgo.ai.odds.OddsAi;
import com.gempukku.swccgo.ai.senatebattle.SenateBattleAi;
import com.gempukku.swccgo.collection.TestCollections;
import com.gempukku.swccgo.credits.CreditRewardDAO;
import com.gempukku.swccgo.credits.CreditRewards;
import com.gempukku.swccgo.credits.CreditTable;
import com.gempukku.swccgo.db.DeckDAO;
import com.gempukku.swccgo.game.GameRecorder;
import com.gempukku.swccgo.game.Player;
import com.gempukku.swccgo.game.SwccgGameMediator;
import com.gempukku.swccgo.game.SwccgoServer;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.guest.GuestDecks;
import com.gempukku.swccgo.guest.PlayNowBot;
import com.gempukku.swccgo.guest.PlayNowSide;
import com.gempukku.swccgo.odds.OddsView;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockingDetails;
import static org.mockito.Mockito.when;

/** Real games on a real server pay when they end (#2001). */
public class GameCreditsHallTests {
    private final PlayNowTestServer _server = new PlayNowTestServer();
    private final TestCollections _collections = new TestCollections(_server.playerDAO);
    private Player _leia, _han;

    @BeforeEach
    public void setUp() throws Exception {
        _server.hallServer.setOperational();
        var field = SwccgoServer.class.getDeclaredField("_deckDao");
        field.setAccessible(true);
        DeckDAO decks = (DeckDAO) field.get(_server.swccgoServer);
        when(decks.getDeckForPlayer(any(Player.class), eq("light"))).thenReturn(GuestDecks.deck(PlayNowSide.LIGHT));
        when(decks.getDeckForPlayer(any(Player.class), eq("dark"))).thenReturn(GuestDecks.deck(PlayNowSide.DARK));
        GameRecorder.GameRecordingInProgress recording = mock(GameRecorder.GameRecordingInProgress.class);
        when(_server.gameRecorder.recordGame(any(), any(), any(), any())).thenReturn(recording);
        when(_server.gameRecorder.recordGame(any(), any(), any(), any(), any())).thenReturn(recording);
        _server.swccgoServer.setCreditRewards(new CreditRewards(CreditTable.get(), new CreditRewardDAO.InMemory(), _collections.manager, _server.playerDAO));
        _leia = _server.member(1, "Leia");
        _han = _server.member(2, "Han");
    }

    private SwccgGameMediator between(Player light, Player dark) throws Exception {
        AwaitingTable opened = _server.hallServer.createNewTable("premiere_reflections_gold", light, "light", false, "a friendly game",
                true, null, false, null, null, false, "default", false, null);
        HallInfoVisitor view = mock(HallInfoVisitor.class);
        _server.hallServer.processHall(dark, view);
        String table = mockingDetails(view).getInvocations().stream().filter(i -> i.getMethod().getName().equals("visitTable"))
                .findFirst().orElseThrow().getArgument(0);
        _server.hallServer.joinTableAsPlayer(table, dark, "dark", false, null);
        return _server.swccgoServer.getGameById(opened.getStartedGameId());
    }

    private static int turns(SwccgGameMediator game) {
        GameState state = game.getGameState();
        return state.getPlayersLatestTurnNumber("Leia") + state.getPlayersLatestTurnNumber("Han");
    }

    private void playUntilTurn(SwccgGameMediator game, int turn) {
        BeginnerAi ai = new BeginnerAi();
        for (int i = 0; i < 4000 && turns(game) < turn && !game.isFinished(); i++)
            for (Player player : List.of(_leia, _han))
                game.answerWithAi(player, ai, decision -> turns(game) < turn);
        assertEquals(turn, turns(game));
    }

    @Test
    public void concedingInTheFourthTurnStillPaysBothAndOnlyOnce() throws Exception {
        SwccgGameMediator game = between(_leia, _han);
        playUntilTurn(game, 4);
        assertEquals(0, _collections.credits(_leia));
        game.concede(_leia);
        game.concede(_leia);
        game.concede(_han);
        assertEquals("Han", game.getWinner());
        assertEquals(150, _collections.credits(_leia));
        assertEquals(150, _collections.credits(_han));
        assertEquals("paid", game.getCreditLine("Leia").get("why"));
        assertEquals("Han", game.getCreditLine("Leia").get("opponent"));
    }

    @Test
    public void concedingInTheThirdTurnPaysNobody() throws Exception {
        SwccgGameMediator game = between(_leia, _han);
        playUntilTurn(game, 3);
        game.concede(_han);
        assertEquals("short", game.getCreditLine("Leia").get("why"));
        assertTrue(_collections.history.isEmpty());
    }

    @Test
    public void aCancelledGamePaysNobody() throws Exception {
        SwccgGameMediator game = between(_leia, _han);
        playUntilTurn(game, 4);
        game.cancel(_leia);
        game.cancel(_han);
        assertNull(game.getCreditLine("Leia"));
        assertTrue(_collections.history.isEmpty());
    }

    private SwccgGameMediator play(String gameId, SwccgAiController ai) {
        SwccgGameMediator game = _server.swccgoServer.getGameById(gameId);
        for (int i = 0; i < 3000 && !game.isFinished(); i++)
            game.answerWithAi(_leia, ai, decision -> true);
        assertTrue(game.isFinished());
        return game;
    }

    @Test
    public void everyTutorialPaysTheFirstTimeItIsPlayedToItsEnd() throws Exception {
        HallServer hall = _server.hallServer;
        SwccgGameMediator odds = play(hall.createOddsGame(_leia, "light", true, false, true), new OddsAi());
        assertEquals(Map.of("why", "tutorial", "credits", 50), OddsView.build(odds, "Leia").get("reward"));
        assertNull(OddsView.build(odds, "Han").get("reward"), "who watches is not told");
        play(hall.createAsteroidDogfight(_leia, "han", "fel", true, false, true), new AsteroidAi());
        play(hall.createSenateBattle(_leia, "amidala", "lottdod", true, true, false, true), new SenateBattleAi());
        assertEquals(150, _collections.credits(_leia));
        // the second time it is only practice
        SwccgGameMediator again = play(hall.createOddsGame(_leia, "dark", true, false, true), new OddsAi());
        assertNull(OddsView.build(again, "Leia").get("reward"));
        assertEquals(150, _collections.credits(_leia));
    }

    @Test
    public void leavingATutorialOrPlayingForFunPaysNothing() throws Exception {
        SwccgGameMediator left = _server.swccgoServer.getGameById(_server.hallServer.createOddsGame(_leia, "light", true, false, true));
        left.concede(_leia);
        assertTrue(left.isFinished());
        play(_server.hallServer.createOddsGame(_leia, "light", true, false, false), new OddsAi());
        assertTrue(_collections.history.isEmpty());
    }

    @Test
    public void aRegularGameAgainstABotPaysNothing() throws Exception {
        SwccgGameMediator game = _server.swccgoServer.getGameById(_server.hallServer.startPlayNowGame("Leia", _leia, PlayNowSide.LIGHT, PlayNowBot.values()[0], "1.2.3.4"));
        assertTrue(game.isBotGame());
        game.concede(_leia);
        assertTrue(game.isFinished());
        assertNull(game.getCreditLine("Leia"));
        assertTrue(_collections.history.isEmpty());
    }
}
