package com.gempukku.swccgo.hall;

import com.gempukku.swccgo.ai.models.BeginnerAi;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.GameRecorder;
import com.gempukku.swccgo.game.ParticipantCommunicationVisitor;
import com.gempukku.swccgo.game.Player;
import com.gempukku.swccgo.game.SwccgGameMediator;
import com.gempukku.swccgo.game.save.GameSaveCodec;
import com.gempukku.swccgo.game.save.GameStateHash;
import com.gempukku.swccgo.game.save.InMemoryGameSaveDAO;
import com.gempukku.swccgo.game.save.SaveBuild;
import com.gempukku.swccgo.game.save.SavedGameManager;
import com.gempukku.swccgo.game.state.GameEvent;
import com.gempukku.swccgo.logic.decisions.AwaitingDecision;
import com.gempukku.swccgo.story.StoryCampaignDAO;
import com.gempukku.swccgo.story.StoryCampaigns;

import java.time.Clock;
import java.time.Duration;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/** Story campaigns on a real Hall with the real engine, bot and saves; the player answers like a beginner bot. */
public class StoryCampaignRig {
    public final PlayNowTestServer server = new PlayNowTestServer();
    public final InMemoryGameSaveDAO saves;
    public final StoryCampaignDAO.InMemory dao = new StoryCampaignDAO.InMemory();
    public final StoryCampaigns campaigns;
    public final Player player;

    /** @param saves where games are saved; one that keeps no snapshots makes every resume play the moves again */
    public StoryCampaignRig(String name, InMemoryGameSaveDAO saves) {
        this.saves = saves;
        player = server.member(77, name);
        GameRecorder.GameRecordingInProgress recording = mock(GameRecorder.GameRecordingInProgress.class);
        when(server.gameRecorder.recordGame(any(), any(), any(), any(), any())).thenReturn(recording);
        server.hallServer.enablePlayNowSaves(saves, new GameSaveCodec(VirtualTableScenario._cardLibrary, VirtualTableScenario._formatLibrary, SaveBuild.current()),
                Clock.systemUTC(), new SavedGameManager.Settings(20, Duration.ofMinutes(15), Duration.ofMinutes(30), Duration.ofDays(15)));
        campaigns = StoryCampaignTable.connect(server.hallServer, VirtualTableScenario._cardLibrary, VirtualTableScenario._formatLibrary, dao);
    }

    public SwccgGameMediator game(String gameId) {
        return server.swccgoServer.getGameById(gameId);
    }

    public String hash(String gameId) {
        return GameStateHash.of(game(gameId).getSaveRoot().game());
    }

    public boolean unload(String gameId) {
        return server.hallServer.getPlayNowSaveManager().saveAndUnload(gameId);
    }

    /** @return true if the game is over */
    public boolean play(String gameId, int answers) throws Exception {
        SwccgGameMediator game = game(gameId);
        int[] channel = new int[1];
        game.signupUserForGame(player, new ParticipantCommunicationVisitor() {
            @Override
            public void visitChannelNumber(int channelNumber) {
                channel[0] = channelNumber;
            }

            @Override
            public void visitClock(Map<String, Integer> secondsLeft) {
            }

            @Override
            public void visitGameEvent(GameEvent gameEvent) {
            }
        });
        BeginnerAi ai = new BeginnerAi();
        for (int i = 0; i < answers && !game.isFinished(); i++) {
            AwaitingDecision decision = game.getSaveRoot().feedback().getAwaitingDecision(player.getName());
            assertNotNull(decision, "the bot should have played on to the player's next decision");
            ai.setGame(game.getSaveRoot().game());
            String answer = ai.decide(player.getName(), decision, game.getGameState());
            game.playerAnswered(player, channel[0], decision.getAwaitingDecisionId(), answer);
        }
        return game.isFinished();
    }

    public void playToTheEnd(String gameId) throws Exception {
        assertTrue(play(gameId, 20000), "the game should be over");
    }
}
