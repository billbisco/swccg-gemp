package com.gempukku.swccgo.hall;

import com.gempukku.swccgo.game.GameRecorder;
import com.gempukku.swccgo.game.ParticipantCommunicationVisitor;
import com.gempukku.swccgo.game.Player;
import com.gempukku.swccgo.game.SwccgGameMediator;
import com.gempukku.swccgo.game.save.DecisionLog;
import com.gempukku.swccgo.game.save.KeptDecisions;
import com.gempukku.swccgo.game.seats.ForcedAnswers;
import com.gempukku.swccgo.logic.decisions.AwaitingDecision;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/** A sabacc table keeps the same decision record as a card game. */
public class SabaccDecisionRecordTests {
    @Rule
    public TemporaryFolder _folder = new TemporaryFolder();

    @Test
    public void ASabaccTableKeepsTheAnswersThatWerePlayed() throws Exception {
        PlayNowTestServer server = new PlayNowTestServer();
        server.hallServer.setOperational();
        when(server.gameRecorder.recordGame(any(), any(), any(), any(), any()))
                .thenReturn(mock(GameRecorder.GameRecordingInProgress.class));
        KeptDecisions kept = new KeptDecisions(_folder::getRoot);
        server.swccgoServer.useDecisionRecords(kept);
        Player bill = server.member(1, "Bill");
        String gameId = server.hallServer.createSabaccTable(bill, "rkik", null, null, null, null, null, true, true, true, false);
        SwccgGameMediator game = server.swccgoServer.getGameById(gameId);
        int[] channel = {-1};
        ParticipantCommunicationVisitor visitor = mock(ParticipantCommunicationVisitor.class);
        doAnswer(i -> channel[0] = i.getArgument(0)).when(visitor).visitChannelNumber(anyInt());
        game.signupUserForGame(bill, visitor);

        // The first legal answer closes this for-fun sitting. The record, including its end hash, stays.
        long end = System.currentTimeMillis() + 20_000;
        while (!game.isFinished() && System.currentTimeMillis() < end) {
            AwaitingDecision asked = game.readSabaccTable(() -> game.getAwaitingDecision("Bill"));
            if (asked == null) {
                Thread.sleep(20);
                continue;
            }
            int id = asked.getAwaitingDecisionId();
            for (String answer : ForcedAnswers.answers(asked)) {
                game.playerAnswered(bill, channel[0], id, answer);
                if (game.isFinished() || game.readSabaccTable(() -> game.getAwaitingDecision("Bill")) == null
                        || game.getAwaitingDecision("Bill").getAwaitingDecisionId() != id)
                    break;
            }
        }
        assertTrue(game.isFinished());
        DecisionLog log = kept.read(gameId);
        assertNotNull("the record stays after the table closes", log);
        assertTrue(log.size() >= 1);
        assertEquals("Bill", log.getEntries().get(0).player());
        assertNotNull(log.getEntries().get(0).hash());
        assertTrue(new java.io.File(_folder.getRoot(), "records").isDirectory());
    }
}
