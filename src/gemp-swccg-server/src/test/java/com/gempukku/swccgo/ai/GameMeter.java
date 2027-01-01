package com.gempukku.swccgo.ai;

import com.gempukku.swccgo.game.CardInfoRecordingAccess;
import com.gempukku.swccgo.game.save.GameSaveCodec;
import com.gempukku.swccgo.game.save.GameStateHash;
import com.gempukku.swccgo.game.save.SaveRoot;
import com.gempukku.swccgo.game.state.EventSerializer;
import com.gempukku.swccgo.game.state.GameCommunicationChannel;
import com.gempukku.swccgo.game.state.GameEvent;
import com.gempukku.swccgo.logic.decisions.AwaitingDecision;
import com.gempukku.swccgo.logic.timing.DefaultSwccgGame;
import com.gempukku.swccgo.logic.timing.DefaultUserFeedback;
import org.w3c.dom.Document;
import org.w3c.dom.Element;

import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.lang.management.ManagementFactory;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Measures one game of {@link RandomPlayFuzzer} (docs/large-games.md): time of each answer, time of the card infos that the
 * replays keep, what the pages are sent, saves and memory. All times are processor time. It also writes one line for each answer: a change that only makes
 * the engine faster must not change that file.
 */
final class GameMeter {
    static final String HEADER = "seed\tplayers\tdeck\tanswers\tturns\tended\tmost in play\tstart ms\tmedian ms\tp99 ms\tworst ms\tover 1 s\tengine s\tcard infos s"
            + "\tto a page KB\tbiggest KB\tof it card infos KB in replay\twriting pages s\tsave ms\tsave KB\tload ms\tgame MB\treplays MB";

    private final List<GameCommunicationChannel> _pages = new ArrayList<>();
    private final List<GameCommunicationChannel> _replays = new ArrayList<>();
    private final List<Long> _steps = new ArrayList<>();
    private final PrintWriter _trace;
    /** One line for each turn, to see what grows with a game. */
    private final PrintWriter _turns;
    private int _turn;
    private final EventSerializer _serializer = new EventSerializer();
    private final Transformer _writer;
    private final Document _document;
    private long _started, _infoNanos, _writeNanos, _sent, _biggest, _replaySize;
    private double _saveMs, _loadMs, _gameMb, _replayMb;
    private long _saveSize;
    private int _mostInPlay;

    GameMeter(Path folder, long seed) throws Exception {
        _trace = new PrintWriter(Files.newBufferedWriter(folder.resolve(seed + ".trace")));
        _turns = new PrintWriter(Files.newBufferedWriter(folder.resolve(seed + ".turns")));
        _turns.println("turn\tanswers\tengine ms\tin play\tKB sent\tLife Force");
        _document = DocumentBuilderFactory.newInstance().newDocumentBuilder().newDocument();
        _writer = TransformerFactory.newInstance().newTransformer();
        _writer.setOutputProperty(OutputKeys.OMIT_XML_DECLARATION, "yes");
    }

    /** The page and the replay of each player, as the server has them. */
    void listen(DefaultSwccgGame game, List<String> players, CardInfoRecordingAccess infos) {
        for (String player : players) {
            GameCommunicationChannel page = new GameCommunicationChannel(player, 0), replay = players.size() > 2 ? new GameCommunicationChannel(player, 0) : infos.channelFor(player);
            _pages.add(page);
            _replays.add(replay);
            game.addGameStateListener(player, page);
            game.addGameStateListener(player, ProcessorTime.ofQuestions(replay, nanos -> _infoNanos += nanos));
        }
    }

    void start() {
        _started = ProcessorTime.now();
    }

    void stop(DefaultSwccgGame game, DefaultUserFeedback feedback, List<String> players, int answers) throws Exception {
        _steps.add(ProcessorTime.now() - _started);
        long start = ProcessorTime.now();
        for (GameCommunicationChannel page : _pages) {
            long size = size(page.consumeGameEvents());
            _sent += size;
            _biggest = Math.max(_biggest, size);
        }
        _writeNanos += ProcessorTime.now() - start;
        _mostInPlay = Math.max(_mostInPlay, game.getGameState().getCardsInPlay().size());
        int turn = 0;
        List<Integer> lifeForce = new ArrayList<>();
        for (String player : players) {
            turn += game.getGameState().getPlayersLatestTurnNumber(player);
            lifeForce.add(game.getGameState().getPlayerLifeForce(player));
        }
        if (turn != _turn || game.isFinished()) {
            _turn = turn;
            _turns.println(turn + "\t" + answers + "\t" + _steps.stream().mapToLong(Long::longValue).sum() / 1_000_000 + "\t" + game.getGameState().getCardsInPlay().size()
                    + "\t" + _sent / 1024 + "\t" + lifeForce);
        }
        StringBuilder line = new StringBuilder().append(answers).append(' ').append(GameStateHash.of(game));
        for (String player : players) {
            AwaitingDecision decision = feedback.getAwaitingDecision(player);
            if (decision != null) {
                line.append(' ').append(player).append(": ").append(decision.getText());
                decision.getDecisionParameters().entrySet().stream().sorted(Map.Entry.comparingByKey())
                        .forEach(entry -> line.append('|').append(entry.getKey()).append('=').append(String.join(",", nullsAsText(entry.getValue())).hashCode()));
            }
        }
        _trace.println(line);
    }

    private static String[] nullsAsText(String[] values) {
        String[] texts = new String[values.length];
        for (int i = 0; i < values.length; i++)
            texts[i] = String.valueOf(values[i]);
        return texts;
    }

    private long size(List<GameEvent> events) throws Exception {
        Element update = _document.createElement("update");
        for (GameEvent event : events)
            update.appendChild(_serializer.serializeEvent(_document, event));
        StringWriter text = new StringWriter();
        _writer.transform(new DOMSource(update), new StreamResult(text));
        return text.getBuffer().length();
    }

    void saved(GameSaveCodec codec, DefaultSwccgGame game, DefaultUserFeedback feedback) {
        long start = ProcessorTime.now();
        byte[] save = codec.write(new SaveRoot(game, feedback, Map.of()));
        long written = ProcessorTime.now();
        codec.read(save);
        _saveMs = Math.max(_saveMs, (written - start) / 1e6);
        _loadMs = Math.max(_loadMs, (ProcessorTime.now() - written) / 1e6);
        _saveSize = Math.max(_saveSize, save.length);
    }

    static double usedMb() {
        System.gc();
        System.gc();
        return (Runtime.getRuntime().totalMemory() - Runtime.getRuntime().freeMemory()) / 1048576.0;
    }

    /** @param before memory in use before the game was made */
    String row(long seed, DefaultSwccgGame game, List<String> players, int deck, double before) throws Exception {
        double all = usedMb();
        if (Boolean.getBoolean("gemp.selfplay.histogram"))
            System.out.println(ManagementFactory.getPlatformMBeanServer().invoke(new javax.management.ObjectName("com.sun.management:type=DiagnosticCommand"),
                    "gcClassHistogram", new Object[]{null}, new String[]{String[].class.getName()}).toString().lines().limit(40).collect(java.util.stream.Collectors.joining("\n")));
        for (GameCommunicationChannel replay : _replays) {
            List<GameEvent> infos = replay.consumeGameEvents().stream().filter(event -> event.getType() == GameEvent.Type.CI).toList();
            _replaySize += size(infos);
            infos.forEach(info -> _trace.println("card info " + info.getCardId() + " " + String.valueOf(info.getCardInfo()).hashCode()));
        }
        _trace.close();
        _turns.close();
        double game1 = usedMb();
        _gameMb = game1 - before;
        _replayMb = all - game1;
        double start = _steps.remove(0) / 1e6;
        List<Long> sorted = new ArrayList<>(_steps);
        Collections.sort(sorted);
        double total = sorted.stream().mapToLong(Long::longValue).sum() / 1e9;
        int turns = 0;
        for (String player : players)
            turns += game.getGameState().getPlayersLatestTurnNumber(player);
        return String.format(Locale.ROOT, "%d\t%d\t%d\t%d\t%d\t%s\t%d\t%.0f\t%.1f\t%.0f\t%.0f\t%d\t%.1f\t%.1f\t%.1f\t%d\t%d\t%.1f\t%.0f\t%d\t%.0f\t%.0f\t%.0f", seed, players.size(), deck, _steps.size(), turns,
                game.isFinished() ? "yes" : "no", _mostInPlay, start, sorted.get(sorted.size() / 2) / 1e6, sorted.get((int) (sorted.size() * 0.99)) / 1e6,
                sorted.get(sorted.size() - 1) / 1e6, sorted.stream().filter(step -> step > 1_000_000_000L).count(), total, _infoNanos / 1e9,
                _sent / 1024.0 / _steps.size() / players.size(), _biggest / 1024, _replaySize / 1024 / players.size(), _writeNanos / 1e9, _saveMs, _saveSize / 1024, _loadMs, _gameMb, _replayMb);
    }
}
