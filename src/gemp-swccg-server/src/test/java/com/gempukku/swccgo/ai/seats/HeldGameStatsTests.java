package com.gempukku.swccgo.ai.seats;

import com.gempukku.swccgo.ai.SwccgAiController;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.db.DeckSerialization;
import com.gempukku.swccgo.game.BotIds;
import com.gempukku.swccgo.game.SwccgCardBlueprintLibrary;
import com.gempukku.swccgo.game.formats.SwccgoFormatLibrary;
import com.gempukku.swccgo.game.seats.SeatPlan;
import com.gempukku.swccgo.game.state.EventSerializer;
import com.gempukku.swccgo.game.state.GameCommunicationChannel;
import com.gempukku.swccgo.game.state.GameEvent;
import com.gempukku.swccgo.logic.decisions.AwaitingDecision;
import com.gempukku.swccgo.logic.timing.DefaultSwccgGame;
import com.gempukku.swccgo.logic.timing.DefaultUserFeedback;
import com.gempukku.swccgo.logic.timing.GameStats;
import com.gempukku.swccgo.logic.vo.SwccgDeck;
import org.junit.Test;
import org.w3c.dom.Document;
import org.w3c.dom.Element;

import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import java.io.StringWriter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/** The status bar's numbers, worked out once for a run of bot answers (docs/multiplayer-bots.md, #25). */
public class HeldGameStatsTests {
    private static final int RUN = 9;

    @Test
    public void theNumbersAreRightAtEveryQuestion() throws Exception {
        //test1: the page has the same numbers at every question to a player, whether they are sent after every answer or once for a run of bot answers
        SwccgCardBlueprintLibrary library = new SwccgCardBlueprintLibrary();
        SwccgoFormatLibrary formats = new SwccgoFormatLibrary(library);
        for (String[] table : new String[][]{{"ffa8", "open40"}, {"2v2", "wc96"}, {"ffa4", "wc96"}}) {
            int[] sent = new int[2];
            List<String> before = play(table[0], table[1], false, sent, library, formats);
            List<String> after = play(table[0], table[1], true, sent, library, formats);
            System.out.println("[stats] " + table[0] + " " + table[1] + ": " + before.size() + " questions compared, numbers sent " + sent[0] + " times before, " + sent[1] + " after");
            assertTrue("questions: " + before.size(), before.size() > 100);
            assertEquals(before, after);
            assertTrue("sent less often", sent[1] < sent[0]);
        }
    }

    /** @return each question to the second seat with the numbers its page shows then */
    private static List<String> play(String modeId, String pack, boolean held, int[] sent, SwccgCardBlueprintLibrary library, SwccgoFormatLibrary formats) throws Exception {
        SeatPlan.Mode mode = SeatPlan.Mode.of(modeId);
        List<String> players = MultiSeatBotRunner.players(mode, List.of(BotIds.BEGINNER, BotIds.ADVANCED));
        String person = players.get(1);
        List<Side> sides = new ArrayList<>();
        Map<String, SwccgDeck> decks = new LinkedHashMap<>();
        Map<String, SwccgAiController> bots = new LinkedHashMap<>();
        for (int seat = 0; seat < players.size(); seat++) {
            sides.add(seat % 2 == 0 ? Side.DARK : Side.LIGHT);
            decks.put(players.get(seat), DeckSerialization.buildDeckFromContents("Deck", MultiSeatBotRunner.contents(pack, seat % 2 == 0), library));
            bots.put(players.get(seat), new MultiSeatAi(MultiSeatBotRunner.newBot(seat % 2 == 0 ? BotIds.BEGINNER : BotIds.ADVANCED)));
        }
        DefaultUserFeedback feedback = new DefaultUserFeedback();
        DefaultSwccgGame game = MultiSeatBotRunner.newGame(SeatPlan.of(mode, players, sides), decks, feedback,
                formats.getFormat("wc96".equals(pack) ? "premiere_anh" : "open"), library);
        feedback.setGame(game);
        game.getGameState().setRandomSeed(5);
        GameCommunicationChannel page = new GameCommunicationChannel(person, 1);
        game.addGameStateListener(person, page);
        game.startGame();

        List<String> questions = new ArrayList<>();
        String numbers = "";
        int run = 0;
        for (int answers = 0; answers < 4000 && !game.isFinished(); answers++) {
            String asked = null;
            for (String player : players)
                if (feedback.getAwaitingDecision(player) != null) {
                    asked = player;
                    break;
                }
            if (asked.equals(person) || ++run >= RUN) {
                // the run is over: now the page may look
                run = 0;
                game.holdGameStats(false);
                for (GameEvent event : page.consumeGameEvents())
                    if (event.getType() == GameEvent.Type.GS) {
                        numbers = text(event);
                        sent[held ? 1 : 0]++;
                    }
                GameStats fresh = new GameStats();
                fresh.updateGameStats(game);
                assertEquals("numbers of now, answer " + answers, text(new GameEvent(GameEvent.Type.GS).gameStats(fresh.makeACopy(person))), numbers);
            }
            AwaitingDecision decision = feedback.getAwaitingDecision(asked);
            if (asked.equals(person))
                questions.add(answers + " " + decision.getText() + " " + numbers);
            game.holdGameStats(held && !asked.equals(person));
            SwccgAiController bot = bots.get(asked);
            bot.setGame(game);
            String answer = bot.decide(asked, decision, game.getGameState());
            feedback.participantDecided(asked);
            decision.decisionMade(answer);
            game.carryOutPendingActionsUntilDecisionNeeded();
        }
        return questions;
    }

    private static String text(GameEvent event) throws Exception {
        Document document = DocumentBuilderFactory.newInstance().newDocumentBuilder().newDocument();
        document.appendChild((Element) new EventSerializer().serializeEvent(document, event));
        StringWriter out = new StringWriter();
        TransformerFactory.newInstance().newTransformer().transform(new DOMSource(document), new StreamResult(out));
        return out.toString();
    }
}
