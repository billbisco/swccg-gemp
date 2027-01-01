package com.gempukku.swccgo.ai.seats;

import com.gempukku.swccgo.common.CardCategory;
import com.gempukku.swccgo.game.BotIds;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgCardBlueprintLibrary;
import com.gempukku.swccgo.game.asking.AskingRule;
import com.gempukku.swccgo.game.asking.AskingSettings;
import com.gempukku.swccgo.game.asking.Happening;
import com.gempukku.swccgo.game.formats.SwccgoFormatLibrary;
import com.gempukku.swccgo.game.seats.SeatsInPlay;
import com.gempukku.swccgo.game.state.BattleState;
import com.gempukku.swccgo.game.state.ForceDrainState;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.decisions.ActionSelectionDecision;
import com.gempukku.swccgo.logic.decisions.AwaitingDecision;
import com.gempukku.swccgo.logic.decisions.CardActionSelectionDecision;
import com.gempukku.swccgo.logic.effects.RespondableEffect;
import com.gempukku.swccgo.logic.effects.RespondablePlayingCardEffect;
import com.gempukku.swccgo.logic.timing.Action;
import com.gempukku.swccgo.logic.timing.DefaultSwccgGame;
import com.gempukku.swccgo.logic.timing.Effect;
import com.gempukku.swccgo.logic.timing.EffectResult;
import com.gempukku.swccgo.logic.vo.SwccgDeck;
import org.junit.Assume;
import org.junit.Test;

import java.io.PrintWriter;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Pattern;

/**
 * What the players of whole games are asked, and what they do with it (docs/passing-measured.md). Does nothing without
 * questions.modes. Settings: questions.modes (such as ffa3,2v2), questions.games (first-last of each mode),
 * questions.pass, questions.decks (a pattern for deck names), questions.person (a seat for the scripted person),
 * questions.patient (true: nobody uses anything in others' phases), questions.tsv (gets one line for each question, tabs between the fields).
 */
public class SeatsQuestionsTests {
    /** What is at stake for the player who is asked. */
    private static final class Matter {
        String event = "";
        final Set<String> mine = new TreeSet<>();
        String by = "";
    }

    /** The presets that are asked what they would do, each with its own memory for each player; nobody plays with them. */
    private static final AskingSettings.Preset[] PRESETS = {AskingSettings.Preset.CONCERNS_ME, AskingSettings.Preset.QUICK};

    private static final class Log implements MultiSeatBotRunner.Watcher {
        final Map<String, AskingSettings> asking = new HashMap<>();
        String presets = "";
        /** What the settings are to be told if the player passes now: only those that would have asked. */
        final List<Runnable> whenPassed = new ArrayList<>();
        final PrintWriter out;
        final String name;
        DefaultSwccgGame game;
        String line;
        List<Action> actions = List.of();

        Log(PrintWriter out, String name) {
            this.out = out;
            this.name = name;
        }

        @Override
        public void start(DefaultSwccgGame started) {
            game = started;
        }

        @Override
        public void atQuestion(String asked, AwaitingDecision decision) throws Exception {
            GameState state = game.getGameState();
            SeatsInPlay table = state.getSeatsInPlay();
            String turnOf = state.getCurrentPlayerId();
            int round = table != null ? table.getRound() : turnOf == null ? 0 : state.getPlayersLatestTurnNumber(turnOf);
            Matter matter = new Matter();
            presets = "";
            whenPassed.clear();
            if (decision instanceof CardActionSelectionDecision && happening(decision) != null)
                for (AskingSettings.Preset preset : PRESETS) {
                    AskingSettings settings = asking.computeIfAbsent(preset + asked, key -> new AskingSettings());
                    settings.setPreset(preset);
                    AskingRule.Decision would = AskingRule.decide(game, asked, settings, happening(decision), decision.getText(), ((CardActionSelectionDecision) decision).getActions(), false);
                    presets += would.asked() ? "1" : "0";
                    if (would.asked() && would.whenPassed() != null)
                        whenPassed.add(would.whenPassed());
                }
            String kind;
            actions = List.of();
            if (decision instanceof CardActionSelectionDecision) {
                actions = actions(decision);
                Object asker = field(decision, "this$");
                Object results = asker == null ? null : field(asker, "_effectResults"), effect = asker == null ? null : field(asker, "_effect");
                if (results != null) {
                    kind = "after";
                    for (Object result : (Collection<?>) results)
                        about(asked, (EffectResult) result, matter);
                } else if (effect != null) {
                    kind = "before";
                    about(asked, (Effect) effect, matter);
                } else {
                    kind = asker != null && asker.getClass().getSimpleName().startsWith("PlayersPlayPhase") ? "phase" : "weapons";
                }
                if ("true".equals(decision.getDecisionParameters().get("noPass")[0]))
                    kind = "must";
            } else {
                kind = decision instanceof ActionSelectionDecision ? "order" : "choice";
            }
            BattleState battle = state.getBattleState();
            if (battle != null)
                matter.mine.add(battle.getSides() == null || battle.getSides().isIn(asked) ? "battle" : "-battle");
            ForceDrainState drain = state.getForceDrainState();
            if (drain != null)
                matter.mine.add(asked.equals(drain.getOpponent()) ? "drained" : asked.equals(drain.getPlayerId()) ? "drains" : "-drain");
            StringBuilder cards = new StringBuilder();
            for (Action action : actions)
                cards.append(cards.length() > 0 ? "|" : "").append(card(action));
            line = String.join("\t", name, String.valueOf(round), asked, relation(asked, turnOf), String.valueOf(state.getCurrentPhase()), kind, matter.event,
                    String.join("+", matter.mine), relation(asked, matter.by.isEmpty() ? null : matter.by), String.valueOf(table == null ? 2 : table.getPlayersIn().size()),
                    String.valueOf(actions.size()), cards.toString(), String.valueOf(decision.getText()).replaceAll("<[^>]*>", "").replaceAll("[\\t\\n]", " "));
        }

        /** Why the player is asked; worked out here because the game has taken it from the decision already. */
        private static Happening happening(AwaitingDecision decision) throws Exception {
            Object asker = field(decision, "this$");
            if (asker == null)
                return null;
            Object results = field(asker, "_effectResults"), effect = field(asker, "_effect");
            if (results != null)
                return Happening.after(new ArrayList<>(castResults(results)));
            if (effect != null)
                return Happening.before((Effect) effect);
            String name = asker.getClass().getSimpleName();
            return name.startsWith("PlayersPlayPhase") ? Happening.PHASE : name.endsWith("PlayerPlaysNextActionEffect") ? Happening.FIGHT : Happening.ATTACK_RUN;
        }

        @SuppressWarnings("unchecked")
        private static Collection<EffectResult> castResults(Object results) {
            return (Collection<EffectResult>) results;
        }

        private String relation(String asked, String other) {
            SeatsInPlay table = game.getGameState().getSeatsInPlay();
            return other == null ? "" : asked.equals(other) ? "own" : table != null && !table.getOpponents(asked).contains(other) ? "mate" : "other";
        }

        @Override
        public void answered(String player, AwaitingDecision decision, String answer) {
            boolean used = !actions.isEmpty() && answer != null && answer.matches("\\d+") && Integer.parseInt(answer) < actions.size();
            if (!used)
                whenPassed.forEach(Runnable::run);
            out.println(line + "\t" + (used ? answer : "") + "\t" + presets);
        }

        /** What this has to do with the player: "target" (their card), "player" (named themselves), "own" (they did it). */
        private void about(String asked, EffectResult result, Matter matter) throws Exception {
            matter.event += (matter.event.isEmpty() ? "" : "+") + result.getType();
            if (result.getPerformingPlayerId() != null)
                matter.by = result.getPerformingPlayerId();
            look(asked, result, EffectResult.class, matter);
        }

        private void about(String asked, Effect effect, Matter matter) throws Exception {
            matter.event = String.valueOf(effect.getType());
            Action action = effect.getAction();
            if (action != null && action.getPerformingPlayer() != null)
                matter.by = action.getPerformingPlayer();
            if (effect instanceof RespondablePlayingCardEffect) {
                PhysicalCard played = ((RespondablePlayingCardEffect) effect).getCard();
                matter.event += " " + played.getBlueprint().getCardCategory();
                action = ((RespondablePlayingCardEffect) effect).getTargetingAction();
            } else if (effect instanceof RespondableEffect) {
                action = ((RespondableEffect) effect).getTargetingAction();
                look(asked, effect, null, matter);
            } else {
                look(asked, effect, null, matter);
            }
            if (action != null) {
                for (Map<PhysicalCard, ?> targets : action.getAllPrimaryTargetCards().values())
                    for (PhysicalCard target : targets.keySet())
                        targeted(asked, target, matter);
                List<PhysicalCard> second = action.getAllSecondaryTargetCards(game);
                if (second != null)
                    for (PhysicalCard target : second)
                        targeted(asked, target, matter);
            }
            if (asked.equals(matter.by))
                matter.mine.add("own");
        }

        private static void targeted(String asked, PhysicalCard card, Matter matter) {
            if (card != null && asked.equals(card.getOwner()) && card.getBlueprint().getCardCategory() != CardCategory.LOCATION)
                matter.mine.add("target");
        }

        /** Cards and names that the event holds, whatever it is. */
        private static void look(String asked, Object event, Class<?> last, Matter matter) throws Exception {
            if (last != null && asked.equals(matter.by))
                matter.mine.add("own");
            for (Class<?> type = event.getClass(); type != null && type != last && type != Object.class; type = type.getSuperclass())
                for (Field field : type.getDeclaredFields()) {
                    if (Modifier.isStatic(field.getModifiers()) || field.getName().contains("$"))
                        continue;
                    field.setAccessible(true);
                    Object value = field.get(event);
                    for (Object one : value instanceof Collection ? (Collection<?>) value : value == null ? List.of() : List.of(value)) {
                        if (one instanceof PhysicalCard)
                            targeted(asked, (PhysicalCard) one, matter);
                        else if (asked.equals(one) && !asked.equals(matter.by))
                            matter.mine.add("player");
                    }
                }
        }

        private static String card(Action action) {
            PhysicalCard card = action.getActionSource() != null ? action.getActionSource() : action.getActionAttachedToCard();
            return card.getTitle().replace('|', '/') + "~" + card.getBlueprint().getCardCategory() + "~" + card.getZone() + "~" + action.getType() + "~" + String.valueOf(action.getText()).replaceAll("<[^>]*>", "").replaceAll("[|\\t\\n~]", " ")
                    + "~" + card.getBlueprint().getClass().getSimpleName() + "~" + action.getAskHint();
        }

        @SuppressWarnings("unchecked")
        private static List<Action> actions(AwaitingDecision decision) throws Exception {
            Field field = CardActionSelectionDecision.class.getDeclaredField("_actions");
            field.setAccessible(true);
            return new ArrayList<>((List<Action>) field.get(decision));
        }

        private static Object field(Object from, String name) throws Exception {
            for (Class<?> type = from.getClass(); type != null; type = type.getSuperclass())
                for (Field field : type.getDeclaredFields())
                    if (field.getName().equals(name) || name.endsWith("$") && field.getName().startsWith(name)) {
                        field.setAccessible(true);
                        return field.get(from);
                    }
            return null;
        }
    }

    @Test
    public void whatPlayersAreAsked() throws Exception {
        //test1: a measurement, not a check: one line for each question of each game
        String modes = System.getProperty("questions.modes");
        Assume.assumeTrue("set questions.modes", modes != null);
        SwccgCardBlueprintLibrary library = new SwccgCardBlueprintLibrary();
        SwccgoFormatLibrary formats = new SwccgoFormatLibrary(library);
        List<SwccgDeck> decks = SeatsFaultHuntTests.library(library);
        Pattern wanted = Pattern.compile(System.getProperty("questions.decks", ""));
        decks.removeIf(deck -> !wanted.matcher(deck.getDeckName()).find());
        String[] range = System.getProperty("questions.games", "1-4").split("-");
        Path file = Paths.get(System.getProperty("questions.tsv", "target/questions.tsv"));
        for (String mode : modes.split(","))
            for (int number = Integer.parseInt(range[0]); number <= Integer.parseInt(range[range.length - 1]); number++) {
                SeatsFaultHuntTests.Deal deal = SeatsBalanceTests.deal(mode, number, Long.getLong("questions.pass", 1L), decks, library);
                MultiSeatBotRunner.Config config = new MultiSeatBotRunner.Config();
                config.mode = deal.mode();
                config.seed = deal.seed();
                config.seatDecks = deal.decks();
                config.skills = List.of(BotIds.ADVANCED);
                config.personSeat = Integer.getInteger("questions.person", -1);
                config.patient = Boolean.getBoolean("questions.patient");
                config.maxDecisions = 8_000 * deal.mode().getSeats();
                config.maxMillis = 600_000L;
                // A game's lines are written when it is over, so that a run that is stopped leaves whole games
                java.io.StringWriter lines = new java.io.StringWriter();
                config.watcher = new Log(new PrintWriter(lines), mode + "\t" + deal.seed());
                MultiSeatBotRunner.Result result = MultiSeatBotRunner.play(config, library, formats);
                Files.writeString(file, lines.toString(), StandardOpenOption.CREATE, StandardOpenOption.APPEND);
                System.out.println("[questions] " + mode + " " + deal.seed() + ": " + result.stopped + ", " + result.decisions + " decisions, " + result.millis / 1000 + " s " + result.errorLine());
            }
    }
}
