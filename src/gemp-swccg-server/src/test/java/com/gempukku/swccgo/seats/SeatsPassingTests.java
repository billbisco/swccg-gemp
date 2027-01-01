package com.gempukku.swccgo.seats;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.AbstractActionProxy;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.asking.AskingSettings;
import com.gempukku.swccgo.game.asking.AskingSettings.Mark;
import com.gempukku.swccgo.game.asking.AskingSettings.Preset;
import com.gempukku.swccgo.game.asking.AskingSettings.Until;
import com.gempukku.swccgo.game.seats.ForcedAnswers;
import com.gempukku.swccgo.game.seats.SeatPlan;
import com.gempukku.swccgo.logic.actions.OptionalGameTextTriggerAction;
import com.gempukku.swccgo.logic.actions.TriggerAction;
import com.gempukku.swccgo.logic.decisions.AwaitingDecision;
import com.gempukku.swccgo.logic.decisions.CardActionSelectionDecision;
import com.gempukku.swccgo.logic.effects.LoseForceEffect;
import com.gempukku.swccgo.logic.timing.EffectResult;
import com.gempukku.swccgo.logic.timing.PassthruEffect;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Predicate;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

/**
 * Passing in advance (docs/passing.md): who is asked about what. The player looked at is p3; a card of theirs may answer
 * anything that happens ("Ping"), so that only the settings decide.
 */
public class SeatsPassingTests {
    private static final Side D = Side.DARK, L = Side.LIGHT;
    private static final String IMPERIAL_BARRIER = "1_249";

    private SeatsTable _table;
    private AskingSettings _settings;
    /** The questions p3 could act on, as "turn of, phase, result types", with whether p3 was asked. */
    private final List<Question> _questions = new ArrayList<>();
    private final List<EffectResult.Type> _pinged = new ArrayList<>();

    private record Question(String turnOf, Phase phase, List<EffectResult.Type> after, boolean asked, CardActionSelectionDecision decision) {
    }

    private void table(SeatPlan.Mode mode, Preset preset, Side... sides) {
        _table = SeatsTable.withStockDecks(mode, "wc96", sides);
        _settings = _table.feedback.getAsking("p3");
        _settings.setPreset(preset);
        _questions.clear();
        _table.game.startGame();
        _table.playTo("p1", Phase.CONTROL);
    }

    /** p3 may answer results of these types. */
    private void pingsAt(Predicate<EffectResult> results) {
        PhysicalCard card = _table.state().getHand("p3").get(0);
        _table.game.getActionsEnvironment().addUntilEndOfGameActionProxy(new AbstractActionProxy() {
            @Override
            public List<TriggerAction> getOptionalAfterTriggers(String playerId, SwccgGame game, EffectResult effectResult) {
                if (!playerId.equals("p3") || !results.test(effectResult))
                    return null;
                _pinged.add(effectResult.getType());
                OptionalGameTextTriggerAction action = new OptionalGameTextTriggerAction(card, "p3", card.getCardId());
                action.setText("Ping");
                action.appendEffect(new PassthruEffect(action) {
                    @Override
                    protected void doPlayEffect(SwccgGame game) {
                    }
                });
                return Collections.singletonList(action);
            }
        });
    }

    /** Everybody passes until the condition holds; notes what p3 could have done. */
    private void playUntil(BooleanSupplier condition) throws Exception {
        for (int i = 0; i < 4000 && !condition.getAsBoolean() && !_table.game.isFinished(); i++) {
            String player = new ArrayList<>(_table.feedback.getUsersPendingDecision()).get(0);
            AwaitingDecision decision = _table.feedback.getAwaitingDecision(player);
            if (player.equals("p3") && decision instanceof CardActionSelectionDecision actions && !actions.getActions().isEmpty())
                _questions.add(new Question(_table.state().getCurrentPlayerId(), _table.state().getCurrentPhase(), List.copyOf(_pinged), !_table.feedback.isToBePassed("p3"), actions));
            _pinged.clear();
            _table.answers(player, ForcedAnswers.answers(decision).get(0));
        }
        assertTrue(condition.getAsBoolean());
    }

    private void playToTurnOf(String player) throws Exception {
        playUntil(() -> player.equals(_table.state().getCurrentPlayerId()) && _table.state().getCurrentPhase() == Phase.CONTROL);
    }

    private List<Question> asked(boolean asked, EffectResult.Type type) {
        return _questions.stream().filter(question -> question.asked() == asked && question.after().contains(type)).toList();
    }

    private static SeatPlan.Mode ffa() {
        return SeatPlan.Mode.FREE_FOR_ALL_3;
    }

    @Test
    public void StandingOptionsArePassedInOtherPlayersTurns() throws Exception {
        //test1: a card that may be used at the start of every phase: asked every time, or only in the own turn; passed ones are on record
        for (Preset preset : Preset.values()) {
            table(ffa(), preset, D, L, D);
            pingsAt(result -> result.getType() == EffectResult.Type.START_OF_PHASE);
            int before = _settings.getPassedCount();
            playToTurnOf("p2");
            playToTurnOf("p1");
            List<Question> own = _questions.stream().filter(question -> question.turnOf().equals("p3")).toList();
            List<Question> others = _questions.stream().filter(question -> !question.turnOf().equals("p3")).toList();
            assertTrue(own.size() > 3 && others.size() > 3);
            assertTrue(preset.toString(), own.stream().allMatch(Question::asked));
            assertTrue(preset.toString(), others.stream().allMatch(question -> question.asked() == (preset == Preset.EVERY_TIME)));
            // counted when the question comes up, so one may be on its way
            long more = _settings.getPassedCount() - before - others.stream().filter(question -> !question.asked()).count();
            assertTrue(preset + " " + more, more == 0 || more == 1);
            if (preset != Preset.EVERY_TIME) {
                AskingSettings.Passed passed = _settings.getPassed().get(0);
                assertEquals(_settings.getPassedCount(), passed.number());
                assertTrue(passed.could().toString(), passed.could().stream().anyMatch(option -> option.action().equals("Ping") && option.title() != null && option.blueprintId() != null));
            }
        }
    }

    private void loseForce(String player, String loser) throws Exception {
        PhysicalCard source = _table.state().getHand(player).get(0);
        _table.willPerform(player, source, action -> new LoseForceEffect(action, loser, 2));
        String next = player.equals("p1") ? "p2" : "p1";
        playToTurnOf(next);
    }

    @Test
    public void LosingForceIsAskedWhenItIsYours() throws Exception {
        //test2: p1 makes p3 lose Force: always asked, whatever is set, also after "pass until my next turn", which is over then
        for (Preset preset : Preset.values()) {
            table(ffa(), preset, D, L, D);
            pingsAt(result -> result.getType() == EffectResult.Type.ABOUT_TO_LOSE_FORCE_NOT_FROM_BATTLE_DAMAGE || result.getType() == EffectResult.Type.FORCE_LOST);
            _settings.setUntil(Until.TURN);
            _settings.setMark(_table.state().getHand("p3").get(0).getBlueprintId(true), Mark.NEVER);
            loseForce("p1", "p3");
            assertFalse(preset.toString(), asked(true, EffectResult.Type.ABOUT_TO_LOSE_FORCE_NOT_FROM_BATTLE_DAMAGE).isEmpty());
            assertTrue(preset.toString(), asked(false, EffectResult.Type.ABOUT_TO_LOSE_FORCE_NOT_FROM_BATTLE_DAMAGE).isEmpty());
            assertEquals(Until.NONE, _settings.getUntil());
        }
    }

    @Test
    public void LosingForceIsPassedWhenItIsSomebodyElses() throws Exception {
        //test3: p1 makes p2 lose Force: p3 is asked only with "every time"
        for (Preset preset : Preset.values()) {
            table(ffa(), preset, D, L, D);
            pingsAt(result -> result.getType() == EffectResult.Type.ABOUT_TO_LOSE_FORCE_NOT_FROM_BATTLE_DAMAGE);
            loseForce("p1", "p2");
            assertFalse(asked(preset == Preset.EVERY_TIME, EffectResult.Type.ABOUT_TO_LOSE_FORCE_NOT_FROM_BATTLE_DAMAGE).isEmpty());
            assertTrue(preset.toString(), asked(preset != Preset.EVERY_TIME, EffectResult.Type.ABOUT_TO_LOSE_FORCE_NOT_FROM_BATTLE_DAMAGE).isEmpty());
        }
    }

    @Test
    public void AForceDrainAsksWhoIsDrained() throws Exception {
        //test4: p1 drains p3 or p2
        for (Preset preset : new Preset[]{Preset.CONCERNS_ME, Preset.QUICK}) {
            for (String drained : new String[]{"p3", "p2"}) {
                table(ffa(), preset, D, L, L);
                _table.playTo("p1", Phase.ACTIVATE);
                PhysicalCard site = _table.site();
                _table.characterAt("p1", site);
                _table.playTo("p1", Phase.CONTROL);
                pingsAt(result -> result.getType() == EffectResult.Type.FORCE_DRAIN_INITIATED);
                _questions.clear();
                _table.picks("p1", "Force drain");
                String[] choice = _table.feedback.getAwaitingDecision("p1").getDecisionParameters().get("results");
                _table.answers("p1", String.valueOf(Arrays.asList(choice).indexOf(drained)));
                playUntil(() -> !_table.state().isDuringForceDrain() && !_questions.isEmpty());
                assertFalse(asked(drained.equals("p3"), EffectResult.Type.FORCE_DRAIN_INITIATED).isEmpty());
                assertTrue(asked(!drained.equals("p3"), EffectResult.Type.FORCE_DRAIN_INITIATED).isEmpty());
            }
        }
    }

    @Test
    public void ABattleAsksWhoIsInIt() throws Exception {
        //test5: p1 attacks p3 or p2 at a site where all have a character: p3 is asked everything in their battle, and nothing in the other
        for (String attacked : new String[]{"p3", "p2"}) {
            table(ffa(), Preset.QUICK, D, L, L);
            PhysicalCard site = _table.site();
            for (String player : _table.plan.getPlayers())
                _table.characterAt(player, site);
            pingsAt(result -> result.getType() == EffectResult.Type.BATTLE_INITIATED || result.getType() == EffectResult.Type.BATTLE_ENDING);
            _settings.setUntil(Until.TURN);
            _table.giveForce("p1", 3);
            _table.playTo("p1", Phase.BATTLE);
            _questions.clear();
            _table.picks("p1", "Initiate battle");
            for (int i = 0; i < 10 && !_table.state().isDuringBattle() && _table.feedback.getAwaitingDecision("p1") != null; i++) {
                String[] results = _table.feedback.getAwaitingDecision("p1").getDecisionParameters().get("results");
                int index = results == null ? -1 : Arrays.asList(results).indexOf(attacked);
                if (index < 0)
                    break;
                _table.answers("p1", String.valueOf(index));
            }
            playUntil(() -> !asked(true, EffectResult.Type.BATTLE_ENDING).isEmpty() || !asked(false, EffectResult.Type.BATTLE_ENDING).isEmpty()
                    || _table.state().getCurrentPhase() == Phase.MOVE);
            boolean in = attacked.equals("p3");
            assertFalse(attacked, asked(in, EffectResult.Type.BATTLE_INITIATED).isEmpty());
            assertTrue(attacked, asked(!in, EffectResult.Type.BATTLE_INITIATED).isEmpty());
            assertFalse(attacked, asked(in, EffectResult.Type.BATTLE_ENDING).isEmpty());
            assertTrue(attacked, asked(!in, EffectResult.Type.BATTLE_ENDING).isEmpty());
            assertEquals(in ? Until.NONE : Until.TURN, _settings.getUntil());
        }
    }

    @Test
    public void AnOpponentNextToYourCardsIsAsked() throws Exception {
        //test6: Imperial Barrier of p3: p2 deploys a character to a site where p3 has one, or to another; Quick does not ask
        for (Preset preset : new Preset[]{Preset.CONCERNS_ME, Preset.QUICK}) {
            for (boolean near : new boolean[]{true, false}) {
                _table = SeatsTable.withCards(ffa(), "wc96", java.util.Map.of("p3", IMPERIAL_BARRIER, "p2", "1_19"), D, L, D);
                _settings = _table.feedback.getAsking("p3");
                _settings.setPreset(preset);
                _questions.clear();
                _table.game.startGame();
                _table.playTo("p1", Phase.CONTROL);
                PhysicalCard site = _table.site(), other = _table.site();
                _table.characterAt("p3", near ? site : other);
                _table.inHand("p3", IMPERIAL_BARRIER);
                PhysicalCard luke = _table.inHand("p2", "1_19");
                _table.giveForce("p2", 12);
                _table.giveForce("p3", 5);
                _table.playTo("p2", Phase.DEPLOY);
                _questions.clear();
                _table.picksCard("p2", luke);
                _table.playUntil(() -> _table.feedback.getAwaitingDecision("p2") != null, 20);
                _table.answers("p2", String.valueOf(site.getCardId()));
                playUntil(() -> _table.state().getCurrentPhase() == Phase.BATTLE);
                List<Question> barrier = _questions.stream().filter(question -> question.decision().getActions().stream()
                        .anyMatch(action -> action.getActionSource().getTitle().equals("Imperial Barrier"))).toList();
                assertFalse(barrier.isEmpty());
                for (Question question : barrier)
                    assertEquals(preset + " " + near, near && preset == Preset.CONCERNS_ME, question.asked());
            }
        }
    }

    @Test
    public void MarksOnCards() throws Exception {
        //test7: "always" asks about a standing option, "never" passes even with "every time"
        table(ffa(), Preset.CONCERNS_ME, D, L, D);
        String card = _table.state().getHand("p3").get(0).getBlueprintId(true);
        pingsAt(result -> result.getType() == EffectResult.Type.START_OF_TURN);
        _settings.setMark(card, Mark.ALWAYS);
        playToTurnOf("p2");
        assertFalse(asked(true, EffectResult.Type.START_OF_TURN).isEmpty());
        assertTrue(asked(false, EffectResult.Type.START_OF_TURN).isEmpty());
        //test8: never, with "every time"
        table(ffa(), Preset.EVERY_TIME, D, L, D);
        pingsAt(result -> result.getType() == EffectResult.Type.START_OF_TURN);
        _settings.setMark(_table.state().getHand("p3").get(0).getBlueprintId(true), Mark.NEVER);
        playToTurnOf("p2");
        assertFalse(asked(false, EffectResult.Type.START_OF_TURN).isEmpty());
        assertTrue(asked(true, EffectResult.Type.START_OF_TURN).isEmpty());
    }

    @Test
    public void PassUntilAndAskMeNext() throws Exception {
        //test9: "pass until my next turn" with "every time" passes until p3's turn begins; "ask me next" asks once in between
        table(ffa(), Preset.EVERY_TIME, D, L, D);
        pingsAt(result -> result.getType() == EffectResult.Type.START_OF_PHASE);
        int[] changes = {0};
        _settings.setListener(() -> changes[0]++);
        _settings.setUntil(Until.TURN);
        playUntil(() -> _table.state().getCurrentPhase() == Phase.MOVE);
        assertTrue(!_questions.isEmpty() && _questions.stream().noneMatch(Question::asked));
        assertEquals(_settings.getPassedCount(), changes[0]);
        _questions.clear();
        _settings.setNext(true);
        playToTurnOf("p2");
        assertEquals(1, _questions.stream().filter(Question::asked).count());
        // the question that was out already when it was set does not count
        assertTrue(_questions.get(0).asked() || _questions.get(1).asked());
        assertFalse(_settings.isNext());
        assertEquals(Until.TURN, _settings.getUntil());
        _questions.clear();
        playUntil(() -> _questions.stream().anyMatch(question -> question.turnOf().equals("p3")));
        assertEquals(Until.NONE, _settings.getUntil());
        assertTrue(_questions.stream().allMatch(question -> question.asked() == question.turnOf().equals("p3")));
        //test10: "for this phase" ends with the phase
        table(ffa(), Preset.EVERY_TIME, D, L, D);
        pingsAt(result -> result.getType() == EffectResult.Type.START_OF_PHASE || result.getType() == EffectResult.Type.END_OF_PHASE);
        _settings.setUntil(Until.PHASE);
        playUntil(() -> _table.state().getCurrentPhase() == Phase.BATTLE);
        assertTrue(_questions.stream().filter(question -> question.phase() == Phase.CONTROL && question.after().contains(EffectResult.Type.END_OF_PHASE)).noneMatch(Question::asked));
        assertTrue(_questions.stream().anyMatch(question -> question.phase() == Phase.DEPLOY && question.asked()));
    }

    @Test
    public void ATeammatesActionsArePassed() throws Exception {
        //test11: p1, the teammate of p3, draws and moves on: passed; without that setting and "every time" asked. What p1 does to p3 is asked
        table(SeatPlan.Mode.TWO_ON_TWO, Preset.CONCERNS_ME, D, L, D, L);
        pingsAt(result -> result.getType() == EffectResult.Type.ABOUT_TO_LOSE_FORCE_NOT_FROM_BATTLE_DAMAGE);
        loseForce("p1", "p3");
        assertFalse(asked(true, EffectResult.Type.ABOUT_TO_LOSE_FORCE_NOT_FROM_BATTLE_DAMAGE).isEmpty());
        for (boolean passed : new boolean[]{true, false}) {
            table(SeatPlan.Mode.TWO_ON_TWO, Preset.CONCERNS_ME, D, L, D, L);
            _settings.setTeammatesPassed(passed);
            PhysicalCard site = _table.site();
            _table.characterAt("p3", site);
            PhysicalCard card = _table.characterAt("p1", _table.site());
            pingsAt(result -> result.getType() == EffectResult.Type.RELOCATED_BETWEEN_LOCATIONS);
            _table.willPerform("p1", card, action -> new com.gempukku.swccgo.logic.effects.RelocateBetweenLocationsEffect(action, card, site));
            playToTurnOf("p2");
            assertFalse(asked(!passed, EffectResult.Type.RELOCATED_BETWEEN_LOCATIONS).isEmpty());
            assertTrue(asked(passed, EffectResult.Type.RELOCATED_BETWEEN_LOCATIONS).isEmpty());
        }
    }

    @Test
    public void RequiredChoicesAreNeverPassed() throws Exception {
        //test12: a whole stretch of a game with everything set to pass: only optional actions of p3 are passed, never a question without them
        table(ffa(), Preset.QUICK, D, L, L);
        for (PhysicalCard card : _table.state().getHand("p3"))
            _settings.setMark(card.getBlueprintId(true), Mark.NEVER);
        int required = 0;
        for (int i = 0; i < 1500 && !_table.game.isFinished(); i++) {
            _settings.setUntil(Until.TURN);
            String player = new ArrayList<>(_table.feedback.getUsersPendingDecision()).get(0);
            AwaitingDecision decision = _table.feedback.getAwaitingDecision(player);
            if (_table.feedback.isToBePassed(player)) {
                assertEquals("p3", player);
                assertTrue(decision instanceof CardActionSelectionDecision);
                assertEquals("false", decision.getDecisionParameters().get("noPass")[0]);
                _table.answers(player, "");
            } else {
                if (player.equals("p3") && !(decision instanceof CardActionSelectionDecision))
                    required++;
                _table.answers(player, ForcedAnswers.answers(decision).get(0));
            }
            if (i == 200)
                _table.willPerform(_table.state().getCurrentPlayerId(), _table.state().getHand("p1").get(0), action -> new LoseForceEffect(action, "p3", 1));
        }
        assertTrue(required > 0);
        assertTrue(_settings.getPassedCount() > 0);
    }

    @Test
    public void ARefusedAnswerIsAskedAgain() throws Exception {
        //test13: p3 answers nonsense, sets "pass until" in between, and is asked the same question again
        table(ffa(), Preset.EVERY_TIME, D, L, D);
        pingsAt(result -> result.getType() == EffectResult.Type.START_OF_PHASE);
        playUntil(() -> _table.feedback.getAwaitingDecision("p3") instanceof CardActionSelectionDecision actions && !actions.getActions().isEmpty());
        AwaitingDecision decision = _table.feedback.getAwaitingDecision("p3");
        _settings.setUntil(Until.TURN);
        _table.feedback.participantDecided("p3");
        _table.feedback.sendAwaitingDecision("p3", decision);
        assertFalse(_table.feedback.isToBePassed("p3"));
    }

    /** p3 is asked, by "ask me next", about a standing option in somebody else's phase. */
    private CardActionSelectionDecision askedOnceAboutAStandingOption() throws Exception {
        _table = SeatsTable.withStockDecks(ffa(), "open", D, L, D);
        _settings = _table.feedback.getAsking("p3");
        _settings.setPreset(Preset.CONCERNS_ME);
        _questions.clear();
        _table.game.startGame();
        playUntil(() -> {
            _settings.setNext(true);
            return _table.game.getSnapshots().size() > 2 && _table.feedback.getAwaitingDecision("p3") instanceof CardActionSelectionDecision actions
                    && actions.getText().startsWith("Choose ") && !actions.getActions().isEmpty() && !_table.feedback.isToBePassed("p3")
                    && !"p3".equals(_table.state().getCurrentPlayerId());
        });
        _settings.setNext(false);
        return (CardActionSelectionDecision) _table.feedback.getAwaitingDecision("p3");
    }

    private void isAskedAgain(CardActionSelectionDecision before) {
        AwaitingDecision again = _table.feedback.getAwaitingDecision("p3");
        assertNotNull(again);
        assertEquals(before.getText(), again.getText());
        assertEquals(before.getActions().size(), ((CardActionSelectionDecision) again).getActions().size());
        assertFalse("the question comes back to the player", _table.feedback.isToBePassed("p3"));
    }

    @Test
    public void WhoDoesNotRevertAfterAllIsAskedAgain() throws Exception {
        //test17: nothing is kept to go back to (after a restart of the server): the same question again, not a pass (swccg-guild/work#1992)
        CardActionSelectionDecision before = askedOnceAboutAStandingOption();
        ((com.gempukku.swccgo.logic.timing.DefaultSwccgGame) _table.game).forgetSnapshots();
        _table.answers("p3", "revert");
        isAskedAgain(before);
        //test18: "Do not revert"
        before = askedOnceAboutAStandingOption();
        _table.answers("p3", "revert");
        _table.answers("p3", String.valueOf(_table.game.getSnapshots().size()));
        isAskedAgain(before);
        //test19: somebody says no
        before = askedOnceAboutAStandingOption();
        _table.answers("p3", "revert");
        _table.answers("p3", "0");
        String other = _table.feedback.getUsersPendingDecision().iterator().next();
        _table.answers(other, "1");
        isAskedAgain(before);
        //test20: once: the next question like it is passed as before
        _table.answers("p3", "");
        _questions.clear();
        playUntil(() -> !_questions.isEmpty() && !_questions.get(0).turnOf().equals("p3"));
        assertFalse(_questions.get(0).asked());
    }

    @Test
    public void AfterARevertWhoeverItWasIsAsked() throws Exception {
        //test21: p3 does something in somebody else's phase and takes it back: p3 has the choice again (swccg-guild/work#1992)
        CardActionSelectionDecision before = askedOnceAboutAStandingOption();
        _table.answers("p3", "0");
        int state = _table.game.getSnapshots().size() - 1;
        assertTrue(_table.game.getSnapshots().get(state).getDescription(), _table.game.getSnapshots().get(state).getDescription().startsWith("p3: "));
        playUntil(() -> _table.feedback.getUsersPendingDecision().stream().anyMatch(player -> !player.equals("p3")
                && _table.feedback.getAwaitingDecision(player).getText().startsWith("Choose ") && !_table.feedback.isToBePassed(player)
                && "true".equals(_table.feedback.getAwaitingDecision(player).getDecisionParameters().getOrDefault("revertEligible", new String[]{"false"})[0])));
        String asks = _table.feedback.getUsersPendingDecision().iterator().next();
        _table.answers(asks, "revert");
        _table.answers(asks, String.valueOf(state));
        for (int i = 0; i < 2; i++)
            _table.answers(_table.feedback.getUsersPendingDecision().iterator().next(), "0");
        assertTrue(_table.messages().contains("Reverted to previous game state"));
        isAskedAgain(before);
    }

    @Test
    public void SettingsAsText() throws Exception {
        //test14: the text for a save holds everything that is set, also when "until" began
        table(ffa(), Preset.EVERY_TIME, D, L, D);
        _settings.setPreset(Preset.QUICK);
        _settings.setTeammatesPassed(false);
        _settings.setMark("200_110", Mark.NEVER);
        _settings.setMark("1_249", Mark.ALWAYS);
        _settings.setNext(true);
        _settings.setUntil(Until.PHASE);
        String text = _settings.toText();
        AskingSettings copy = new AskingSettings();
        copy.fromText(text);
        assertEquals(text, copy.toText());
        assertEquals(Preset.QUICK, copy.getPreset());
        assertEquals(java.util.Map.of("200_110", Mark.NEVER, "1_249", Mark.ALWAYS), copy.getMarks());
        assertTrue(copy.isNext() && !copy.isTeammatesPassed() && copy.getUntil() == Until.PHASE);
        copy.fromText(new AskingSettings().toText());
        assertEquals(new AskingSettings().toText(), copy.toText());
    }

    @Test
    public void ActionsOnlyInAnOpponentsTurnAreAskedOnce() throws Exception {
        //test15: a condition "during opponent's control phase" marks the next action made, and only that one
        table(ffa(), Preset.CONCERNS_ME, D, L, D);
        PhysicalCard card = _table.state().getHand("p3").get(0);
        assertTrue(com.gempukku.swccgo.cards.GameConditions.isDuringOpponentsPhase(_table.game, "p3", Phase.CONTROL));
        assertEquals(com.gempukku.swccgo.game.asking.AskHint.MOMENT, new OptionalGameTextTriggerAction(card, card.getCardId()).getAskHint());
        assertEquals(null, new OptionalGameTextTriggerAction(card, card.getCardId()).getAskHint());
        //test16: such an option at the start of each phase of p1's turn: asked at the first, then passed; again in p2's turn
        PhysicalCard source = card;
        _table.game.getActionsEnvironment().addUntilEndOfGameActionProxy(new AbstractActionProxy() {
            @Override
            public List<TriggerAction> getOptionalAfterTriggers(String playerId, SwccgGame game, EffectResult effectResult) {
                if (!playerId.equals("p3") || effectResult.getType() != EffectResult.Type.START_OF_PHASE)
                    return null;
                OptionalGameTextTriggerAction action = new OptionalGameTextTriggerAction(source, "p3", source.getCardId());
                action.setText("Ping");
                action.setAskHint(com.gempukku.swccgo.game.asking.AskHint.MOMENT);
                return Collections.singletonList(action);
            }
        });
        playToTurnOf("p2");
        playUntil(() -> _table.state().getCurrentPhase() == Phase.DRAW);
        for (String turn : new String[]{"p1", "p2"})
            assertEquals(turn, 1, _questions.stream().filter(question -> question.turnOf().equals(turn) && question.asked()
                    && question.decision().getActions().stream().anyMatch(action -> action.getText().equals("Ping"))).count());
        assertNotNull(_settings.getPassed().get(0));
    }

    /** p3 has these cards on table, from p1's activate phase on. */
    private void onTable(Preset preset, Side side, String... blueprintIds) {
        _table = SeatsTable.withCards(ffa(), "wc96", java.util.Map.of("p3", String.join(",", blueprintIds)), D, L, side);
        _settings = _table.feedback.getAsking("p3");
        _settings.setPreset(preset);
        _questions.clear();
        _table.game.startGame();
        _table.playTo("p1", Phase.ACTIVATE);
        PhysicalCard site = _table.site();
        for (String blueprintId : blueprintIds)
            _table.at(site, "p3", blueprintId);
    }

    private static boolean has(Question question, String text) {
        return question.decision().getActions().stream().anyMatch(action -> action.getText().equals(text));
    }

    @Test
    public void OncePerTurnIsAskedOnceARound() throws Exception {
        //test18: a card on table with "once per turn": asked once in the turns of p1 and p2 together, with Quick not at all
        for (Preset preset : new Preset[]{Preset.CONCERNS_ME, Preset.QUICK}) {
            onTable(preset, L, "11_13");
            playUntil(() -> "p3".equals(_table.state().getCurrentPlayerId()));
            List<Question> offered = _questions.stream().filter(question -> question.phase() != Phase.PLAY_STARTING_CARDS && question.decision().getActions().stream()
                    .anyMatch(action -> action.getAskHint() == com.gempukku.swccgo.game.asking.AskHint.EACH_TURN)).toList();
            assertTrue(offered.size() > 2);
            assertEquals(preset.toString(), preset == Preset.QUICK ? 0 : 1, offered.stream().filter(Question::asked).count());
        }
    }

    private void hintAtEveryPhase(com.gempukku.swccgo.game.asking.AskHint hint) {
        PhysicalCard card = _table.state().getHand("p3").get(0);
        _table.game.getActionsEnvironment().addUntilEndOfGameActionProxy(new AbstractActionProxy() {
            @Override
            public List<TriggerAction> getOptionalAfterTriggers(String playerId, SwccgGame game, EffectResult effectResult) {
                if (!playerId.equals("p3") || effectResult.getType() != EffectResult.Type.START_OF_PHASE)
                    return null;
                OptionalGameTextTriggerAction action = new OptionalGameTextTriggerAction(card, "p3", card.getCardId());
                action.setText("Hint");
                action.setAskHint(hint);
                return Collections.singletonList(action);
            }
        });
    }

    /** In whose turns p3 is asked about the option with this hint, from p1's control phase until p3's own turn. */
    private List<String> askedInTurnsOf(SeatPlan.Mode mode, Preset preset, com.gempukku.swccgo.game.asking.AskHint hint) throws Exception {
        table(mode, preset, mode.isTeams() ? new Side[]{D, L, D, L} : new Side[]{D, L, D});
        hintAtEveryPhase(hint);
        playUntil(() -> "p3".equals(_table.state().getCurrentPlayerId()));
        return _questions.stream().filter(question -> question.asked() && has(question, "Hint")).map(Question::turnOf).toList();
    }

    @Test
    public void ATeammatesTurnCountsForCardsOncePerTurn() throws Exception {
        //test21: p1 is p3's teammate: asked at the first chance, in p1's turn, and once a round; a race destiny in each turn; what only profits is passed there
        com.gempukku.swccgo.game.asking.AskHint each = com.gempukku.swccgo.game.asking.AskHint.EACH_TURN, moment = com.gempukku.swccgo.game.asking.AskHint.MOMENT;
        assertEquals(List.of("p1"), askedInTurnsOf(SeatPlan.Mode.TWO_ON_TWO, Preset.CONCERNS_ME, each));
        assertEquals(List.of(), askedInTurnsOf(SeatPlan.Mode.TWO_ON_TWO, Preset.QUICK, each));
        assertEquals(List.of("p1", "p2"), askedInTurnsOf(SeatPlan.Mode.TWO_ON_TWO, Preset.CONCERNS_ME, moment));
        assertFalse(askedInTurnsOf(SeatPlan.Mode.TWO_ON_TWO, Preset.CONCERNS_ME, com.gempukku.swccgo.game.asking.AskHint.GAIN).contains("p1"));
        //test22: the condition "once per turn" leaves its note in p1's turn, but not in the player's own
        PhysicalCard card = _table.characterAt("p3", _table.site());
        for (String turn : new String[]{"p1", "p3"}) {
            _table.playTo(turn, Phase.CONTROL);
            com.gempukku.swccgo.game.asking.OpponentsMoment.forget();
            assertTrue(com.gempukku.swccgo.cards.GameConditions.isOncePerTurn(_table.game, card, "p3", card.getCardId()));
            assertEquals(turn, turn.equals("p1") ? each : null, new OptionalGameTextTriggerAction(card, card.getCardId()).getAskHint());
        }
    }

    @Test
    public void APassOnSomeCardsCountsForOneTurn() throws Exception {
        //test23: This Place Can Be A Little Rough and Prophetess: asked in p1's turn and again in p2's, with Quick not at all
        com.gempukku.swccgo.game.asking.AskHint anew = com.gempukku.swccgo.game.asking.AskHint.EACH_TURN_ANEW;
        assertEquals(List.of("p1", "p2"), askedInTurnsOf(ffa(), Preset.CONCERNS_ME, anew));
        assertEquals(List.of(), askedInTurnsOf(ffa(), Preset.QUICK, anew));
        onTable(Preset.CONCERNS_ME, D, "1101_12");
        playUntil(() -> "p3".equals(_table.state().getCurrentPlayerId()));
        assertEquals(List.of("p1", "p2"), _questions.stream().filter(question -> question.asked() && question.phase() != Phase.PLAY_STARTING_CARDS
                && question.decision().getActions().stream().anyMatch(action -> action.getAskHint() == anew)).map(Question::turnOf).toList());
    }

    @Test
    public void SeveralSuchCardsAreOneQuestion() throws Exception {
        //test19: two options offered together at every phase: one question for both; who uses the first is asked about the second, and after a pass there is silence
        for (boolean uses : new boolean[]{false, true}) {
            table(ffa(), Preset.CONCERNS_ME, D, L, D);
            List<PhysicalCard> hand = _table.state().getHand("p3");
            PhysicalCard[] cards = {hand.get(0), hand.get(1)};
            java.util.Set<String> used = new java.util.HashSet<>();
            _table.game.getActionsEnvironment().addUntilEndOfGameActionProxy(new AbstractActionProxy() {
                @Override
                public List<TriggerAction> getOptionalAfterTriggers(String playerId, SwccgGame game, EffectResult effectResult) {
                    if (!playerId.equals("p3") || effectResult.getType() != EffectResult.Type.START_OF_PHASE)
                        return null;
                    List<TriggerAction> actions = new ArrayList<>();
                    for (int i = 0; i < 2; i++) {
                        String text = "Use " + i;
                        if (used.contains(text))
                            continue;
                        OptionalGameTextTriggerAction action = new OptionalGameTextTriggerAction(cards[i], "p3", cards[i].getCardId());
                        action.setText(text);
                        action.setAskHint(com.gempukku.swccgo.game.asking.AskHint.EACH_TURN);
                        action.appendEffect(new PassthruEffect(action) {
                            @Override
                            protected void doPlayEffect(SwccgGame game) {
                                used.add(text);
                            }
                        });
                        actions.add(action);
                    }
                    return actions;
                }
            });
            if (uses) {
                playUntil(() -> !_table.feedback.isToBePassed("p3") && _table.feedback.getAwaitingDecision("p3") instanceof CardActionSelectionDecision actions
                        && actions.getActions().stream().anyMatch(action -> action.getText().equals("Use 0")));
                _questions.clear();
                _table.picks("p3", "Use 0");
            }
            playUntil(() -> "p3".equals(_table.state().getCurrentPlayerId()));
            List<Question> asked = _questions.stream().filter(question -> question.asked() && has(question, "Use 1")).toList();
            assertEquals(1, asked.size());
            assertEquals(!uses, has(asked.get(0), "Use 0"));
            assertTrue(_questions.stream().filter(question -> !question.asked() && has(question, "Use 1")).count() > 3);
        }
    }

    @Test
    public void TheRecordNamesThePlayer() throws Exception {
        //test20: who lost the Force, whoever caused it, and whose phase it was
        table(ffa(), Preset.CONCERNS_ME, D, L, D);
        pingsAt(result -> result.getType() == EffectResult.Type.ABOUT_TO_LOSE_FORCE_NOT_FROM_BATTLE_DAMAGE || result.getType() == EffectResult.Type.FORCE_LOST);
        loseForce("p1", "p2");
        List<String> what = _settings.getPassed().stream().map(AskingSettings.Passed::what).toList();
        assertTrue(what.toString(), what.contains("p2 about to lose 2 Force"));
        assertTrue(what.toString(), what.stream().anyMatch(text -> text.startsWith("p2 just lost ") && text.endsWith(" Force")));
        assertTrue(what.toString(), what.stream().noneMatch(text -> text.startsWith("Just lost") || text.contains("Optional responses")));
    }

    @Test
    public void TheQuestionSaysWhatIsStanding() throws Exception {
        //test17: in others' turns a start-of-phase option is standing, in the own turn only Defensive Shields are; the parameter fits the actions
        table(ffa(), Preset.EVERY_TIME, D, L, D);
        pingsAt(result -> result.getType() == EffectResult.Type.START_OF_PHASE || result.getType() == EffectResult.Type.FORCE_ACTIVATED);
        playToTurnOf("p2");
        playToTurnOf("p1");
        boolean others = false, own = false;
        for (Question question : _questions) {
            String[] standing = question.decision().getDecisionParameters().get("standing");
            assertEquals(question.decision().getActions().size(), standing.length);
            int ping = question.decision().getActions().stream().map(action -> action.getText()).toList().indexOf("Ping");
            if (ping < 0)
                continue;
            boolean start = question.after().contains(EffectResult.Type.START_OF_PHASE) && !question.after().contains(EffectResult.Type.FORCE_ACTIVATED);
            boolean isOwn = question.turnOf().equals("p3");
            assertEquals(String.valueOf(start && !isOwn), standing[ping]);
            others |= start && !isOwn;
            own |= isOwn;
        }
        assertTrue(others && own);
    }
}
