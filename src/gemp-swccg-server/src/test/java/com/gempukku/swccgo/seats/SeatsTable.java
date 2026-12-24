package com.gempukku.swccgo.seats;

import com.gempukku.swccgo.ai.HeadlessBotVsBotRunner;
import com.gempukku.swccgo.ai.SwccgAiController;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.db.DeckSerialization;
import com.gempukku.swccgo.game.SwccgCardBlueprintLibrary;
import com.gempukku.swccgo.game.formats.SwccgoFormatLibrary;
import com.gempukku.swccgo.game.seats.ForcedAnswers;
import com.gempukku.swccgo.game.seats.SeatPlan;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.decisions.AwaitingDecision;
import com.gempukku.swccgo.logic.decisions.DecisionResultInvalidException;
import com.gempukku.swccgo.logic.timing.DefaultSwccgGame;
import com.gempukku.swccgo.logic.timing.DefaultUserFeedback;
import com.gempukku.swccgo.logic.vo.SwccgDeck;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BooleanSupplier;

/**
 * A real game for more than two players without hall or page. Players are p1, p2, ... in turn order. The players' answers
 * come from bots, or are the simplest legal ones (pass) while a test sets the table up by hand.
 */
class SeatsTable {
    private static final SwccgCardBlueprintLibrary LIBRARY = new SwccgCardBlueprintLibrary();
    private static final SwccgoFormatLibrary FORMATS = new SwccgoFormatLibrary(LIBRARY);

    final DefaultUserFeedback feedback = new DefaultUserFeedback();
    final DefaultSwccgGame game;
    final SeatPlan plan;
    final Map<String, SwccgAiController> bots = new LinkedHashMap<>();
    final List<String> trouble = new ArrayList<>();
    int decisions;

    /** Decks of the 1996 world championship, or the 40-card beginner decks. */
    static SeatsTable withStockDecks(SeatPlan.Mode mode, String pack, Side... sides) {
        List<String> decks = new ArrayList<>();
        for (Side side : sides) {
            boolean dark = side == Side.DARK;
            decks.add(pack.equals("wc96")
                    ? (dark ? HeadlessBotVsBotRunner.WC96_ANH_DARK : HeadlessBotVsBotRunner.WC96_ANH_LIGHT)
                    : (dark ? HeadlessBotVsBotRunner.OPEN40_BEGINNER_DARK : HeadlessBotVsBotRunner.OPEN40_BEGINNER_LIGHT));
        }
        return new SeatsTable(mode, decks, pack.equals("wc96") ? "premiere_anh" : "open", sides);
    }

    SeatsTable(SeatPlan.Mode mode, List<String> deckContents, String format, Side... sides) {
        List<String> players = new ArrayList<>();
        Map<String, SwccgDeck> decks = new HashMap<>();
        Map<String, Integer> clocks = new HashMap<>();
        for (int i = 1; i <= mode.getSeats(); i++) {
            String player = "p" + i;
            players.add(player);
            decks.put(player, DeckSerialization.buildDeckFromContents(player, deckContents.get(i - 1), LIBRARY));
            clocks.put(player, 0);
        }
        plan = SeatPlan.of(mode, players, Arrays.asList(sides));
        game = new DefaultSwccgGame(FORMATS.getFormat(format), plan, decks, feedback, LIBRARY, clocks, false);
        feedback.setGame(game);
        game.getGameState().setRandomSeed(7);
    }

    GameState state() {
        return game.getGameState();
    }

    void seatBots() {
        for (String player : plan.getPlayers()) {
            SwccgAiController bot = HeadlessBotVsBotRunner.createAi(HeadlessBotVsBotRunner.AiSkill.BEGINNER);
            bot.setGame(game);
            bots.put(player, bot);
        }
    }

    /** Lets the players answer until the condition holds, the game ends or the limit is reached. */
    boolean playUntil(BooleanSupplier condition, int maxDecisions) {
        int limit = decisions + maxDecisions;
        while (!condition.getAsBoolean() && !game.isFinished() && decisions < limit) {
            List<String> pending = new ArrayList<>(feedback.getUsersPendingDecision());
            if (pending.isEmpty())
                throw new IllegalStateException("Nobody has anything to decide in " + state().getCurrentPhase());
            answer(pending.get(0));
        }
        return condition.getAsBoolean();
    }

    private void answer(String player) {
        AwaitingDecision decision = feedback.getAwaitingDecision(player);
        List<String> answers = new ArrayList<>();
        if (bots.containsKey(player))
            answers.add(bots.get(player).decide(player, decision, state()));
        answers.addAll(ForcedAnswers.answers(decision));
        for (String answer : answers) {
            feedback.participantDecided(player);
            try {
                decision.decisionMade(answer);
                decisions++;
                game.carryOutPendingActionsUntilDecisionNeeded();
                return;
            } catch (DecisionResultInvalidException e) {
                feedback.sendAwaitingDecision(player, decision);
                if (bots.containsKey(player))
                    trouble.add("Not a legal answer of " + player + " to " + decision.getText() + ": " + answer);
            }
        }
        throw new IllegalStateException("No legal answer for " + player + ": " + decision.getText());
    }

    /** Answers the decision this player has now. */
    void answers(String player, String answer) throws DecisionResultInvalidException {
        AwaitingDecision decision = feedback.getAwaitingDecision(player);
        feedback.participantDecided(player);
        decision.decisionMade(answer);
        game.carryOutPendingActionsUntilDecisionNeeded();
    }

    List<String> messages() {
        return state().getLastMessages();
    }
}
