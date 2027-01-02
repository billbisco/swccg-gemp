package com.gempukku.swccgo.sabacc.full;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.parser.Feature;
import com.alibaba.fastjson.serializer.SerializerFeature;
import com.gempukku.swccgo.db.BigGameDAO;
import com.gempukku.swccgo.game.GameHistoryService;
import com.gempukku.swccgo.game.save.DecisionLog;
import com.gempukku.swccgo.game.save.GameSaveHeader;
import com.gempukku.swccgo.game.save.KeptDecisions;
import com.gempukku.swccgo.game.save.SaveBuild;
import com.gempukku.swccgo.logic.vo.SwccgDeck;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Random;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;

/**
 * What is kept of the sabacc tables for up to eight (#1902), as of every other game (docs/replays.md):
 * <ul>
 *   <li>the decision record ({@code records/}): the seed and each step, written as the table goes on, so that it is there
 *   again after a restart. It is never sent to anybody.</li>
 *   <li>when the table is over, the replay ({@code ~sabacc/<id>.json.gz}): what the table looked like after each step, for
 *   everybody and for each seat. It is made once and never again, so later rules do not change it.</li>
 *   <li>a row in the history of everybody who played, beside the other games for more than two.</li>
 * </ul>
 * A table that goes on has an empty file {@code ~sabacc/open/<id>}.
 */
public final class FullTableRecords implements FullTable.Keeper {
    private static final Logger LOG = LogManager.getLogger(FullTableRecords.class);
    /** How the ids of these games start; the pages know them by it. */
    public static final String ID = "sabacc-";
    /** The mode in the history. */
    public static final String MODE = "sabacc-full";
    public static final String PUBLIC_VIEW = "~public";
    public static final String CANT_GO_ON = "This table can't go on. Its game no longer plays the same way after an update, so its record was left as it is. Please open a new one.";

    private final KeptDecisions _decisions;
    private final Supplier<File> _root;
    private final GameHistoryService _history;
    private final Function<String, Integer> _account;
    private final Map<String, String> _ids = new ConcurrentHashMap<>();
    private final Set<String> _stopped = ConcurrentHashMap.newKeySet();

    /**
     * @param history null keeps no history
     * @param account the account of a person's name, or null
     */
    public FullTableRecords(KeptDecisions decisions, Supplier<File> root, GameHistoryService history, Function<String, Integer> account) {
        _decisions = decisions;
        _root = root;
        _history = history;
        _account = account;
    }

    // ---- while the table goes on

    /** @param header of a table that was just opened ({@link #header}) */
    void begin(FullTable table, GameSaveHeader header) {
        _ids.put(table.code(), header.gameId);
        _stopped.remove(table.code());
        _decisions.begin(header);
        try {
            File marker = marker(header.gameId);
            marker.getParentFile().mkdirs();
            marker.createNewFile();
        } catch (IOException e) {
            LOG.error("Table " + header.gameId + " will not be there after a restart", e);
        }
        table.keepIn(this);
    }

    static GameSaveHeader header(String code, String host, String house, boolean open, int gamblers, long seed, long now) {
        GameSaveHeader header = new GameSaveHeader();
        header.gameId = ID + code + "-" + Long.toString(now, 36);
        header.formatCode = MODE;
        header.seed = seed;
        header.buildCommit = SaveBuild.current().getBuildCommit();
        header.createdAt = now;
        header.isPrivate = !open;
        header.seats.add(GameSaveHeader.seat(host, host, null, new SwccgDeck("")));
        header.table = new GameSaveHeader.MiniGame();
        header.table.kind = GameSaveHeader.MiniGame.SABACC_FULL;
        header.table.opponent = house;
        header.table.target = gamblers;
        return header;
    }

    /** The table of a header, as it was when it was opened. */
    static FullTable table(GameSaveHeader header) {
        String code = header.gameId.substring(ID.length(), header.gameId.lastIndexOf('-'));
        SabaccValues values = SabaccValues.of(header.table.opponent);
        if (values == null)
            throw new IllegalStateException("There is no house " + header.table.opponent);
        return new FullTable(code, values, header.seats.get(0).playerId, !Boolean.TRUE.equals(header.isPrivate), header.table.target,
                new Random(header.seed), header.createdAt);
    }

    /** Repeats the steps on a table. @throws IllegalStateException when it goes another way than it did */
    static void replay(FullTable table, List<DecisionLog.Entry> steps, Runnable each) {
        each.run();
        for (DecisionLog.Entry step : steps) {
            table.again(step.player(), step.answer());
            if (step.hash() != null && !step.hash().equals(table.hash()))
                throw new IllegalStateException("The table is not where it was after \"" + step.player() + " " + step.answer() + "\"");
            each.run();
        }
    }

    @Override
    public void played(FullTable table, String who, String what) {
        String id = _ids.get(table.code());
        if (id != null)
            _decisions.answered(id, who, what, table::hash);
    }

    /** After a start of the server: the tables that were there when it stopped, with everybody in their seats. */
    List<FullTable> tablesToGoOn(long now) {
        List<FullTable> tables = new ArrayList<>();
        String[] ids = new File(folder(), "open").list();
        for (String id : ids == null ? new String[0] : ids) {
            GameSaveHeader header = _decisions.readHeader(id);
            DecisionLog log = _decisions.read(id);
            if (header == null || log == null) {
                marker(id).delete();
                continue;
            }
            try {
                FullTable table = table(header);
                replay(table, log.getEntries(), () -> {
                });
                _ids.put(table.code(), id);
                _decisions.continueFrom(header, log);
                table.keepIn(this);
                table.back(now);
                tables.add(table);
            } catch (RuntimeException e) {
                LOG.warn("Table " + id + " can't go on: " + e);
                _stopped.add(header.gameId.substring(ID.length(), header.gameId.lastIndexOf('-')));
                finish(id, header, log, new Date(now));
            }
        }
        return tables;
    }

    /** Whether the table of this code was there before the restart and could not go on. */
    public boolean isStopped(String code) {
        return _stopped.contains(code);
    }

    // ---- when it is over

    /** Everybody has left: the replay is made, and everybody who played has it in their history. */
    public void closed(FullTable table, long now) {
        String id = _ids.remove(table.code());
        if (id == null)
            return;
        table.keepIn(null);
        _decisions.finish(id, table::hash);
        finish(id, _decisions.readHeader(id), _decisions.read(id), new Date(now));
    }

    private void finish(String id, GameSaveHeader header, DecisionLog log, Date end) {
        try {
            if (header == null || log == null)
                return;
            List<Object> frames = new ArrayList<>();
            boolean whole = true;
            FullTable table = null;
            try {
                FullTable again = table = table(header);
                // as text at once: the table goes on and changes what it gave
                replay(again, log.getEntries(), () -> frames.add(JSON.toJSON(again.frame())));
            } catch (RuntimeException e) {
                LOG.warn("Table " + id + " is kept up to the step that no longer plays the same way: " + e);
                whole = false;
            }
            if (table == null)
                return;
            List<FullTable.Standing> played = table.standings().stream().filter(one -> one.hands() > 0).toList();
            if (played.stream().allMatch(FullTable.Standing::house))
                return; // nobody played a hand
            Map<String, Object> replay = new LinkedHashMap<>();
            replay.put("id", id);
            replay.put("name", table.house().getVariant().getName() + " Sabacc");
            replay.put("start", header.createdAt);
            replay.put("cancelled", !whole);
            replay.put("views", played.stream().map(FullTable.Standing::name).toList());
            replay.put("frames", frames);
            write(file(id), JSON.toJSONBytes(replay, SerializerFeature.WriteMapNullValue, SerializerFeature.DisableCircularReferenceDetect));
            if (_history != null && _history.keepsBigGames())
                _history.addBigGame(row(id, header, table, played, whole, end));
        } catch (IOException | RuntimeException e) {
            LOG.error("Table " + id + " has no replay or is missing in the history", e);
        } finally {
            marker(id).delete();
        }
    }

    private BigGameDAO.Game row(String id, GameSaveHeader header, FullTable table, List<FullTable.Standing> played, boolean whole, Date end) {
        List<BigGameDAO.Seat> seats = new ArrayList<>();
        for (FullTable.Standing one : played) {
            int place = whole ? 1 + (int) played.stream().filter(other -> other.net() > one.net()).count() : 0;
            seats.add(new BigGameDAO.Seat(seats.size(), one.name(), one.house() ? null : _account.apply(one.name()), seats.size(), place, null,
                    one.deck(), one.house(), whole ? null : "Cancelled", id));
        }
        String event = Boolean.TRUE.equals(header.isPrivate) ? "Casual (Private)" : "Casual";
        return new BigGameDAO.Game(id, MODE, table.house().getVariant().getName() + " Sabacc", whole ? event : event + " (cancelled)",
                new Date(header.createdAt), end, null, seats);
    }

    private static void write(File file, byte[] replay) throws IOException {
        File tmp = new File(file.getParentFile(), file.getName() + ".tmp");
        file.getParentFile().mkdirs();
        try (OutputStream out = new GZIPOutputStream(new FileOutputStream(tmp))) {
            out.write(replay);
        }
        Files.move(tmp.toPath(), file.toPath(), StandardCopyOption.REPLACE_EXISTING);
    }

    // ---- watching it

    /**
     * The replay of a table that is over, as one of its players saw it, or with {@link #PUBLIC_VIEW} or any other name as
     * anybody may. Each frame has only what is new in it: {@code set} the changed parts of the view, {@code seats} the
     * changed seats by their number (null: free now).
     * @return null when there is no such replay
     */
    public JSONObject replay(String id, String viewer) {
        if (id == null || !id.matches(ID + "[A-Z0-9]+-[a-z0-9]+") || !file(id).isFile())
            return null;
        JSONObject kept;
        try {
            kept = read(file(id));
        } catch (IOException | RuntimeException e) {
            LOG.error("The replay " + id + " can't be read", e);
            return null;
        }
        JSONArray frames = new JSONArray();
        Map<String, Object> before = Map.of(), seatsBefore = Map.of();
        for (Object each : kept.getJSONArray("frames")) {
            JSONObject frame = (JSONObject) each, view = frame.getJSONObject("view");
            Map<String, Object> seats = new LinkedHashMap<>();
            Object me = null;
            for (Object one : view.getJSONArray("seats")) {
                JSONObject seat = (JSONObject) one;
                if (viewer != null && viewer.equals(seat.getString("name"))) {
                    me = seat.get("seat");
                    seat.putAll(frame.getJSONObject("own").getJSONObject(seat.getString("seat")));
                }
                seats.put(seat.getString("seat"), seat);
            }
            view.remove("seats");
            view.put("me", me);
            JSONObject shown = new JSONObject(true);
            shown.put("at", frame.getLongValue("at") - kept.getLongValue("start"));
            shown.put("set", changes(before, view));
            shown.put("seats", changes(seatsBefore, seats));
            frames.add(shown);
            before = view;
            seatsBefore = seats;
        }
        kept.put("frames", frames);
        kept.put("view", kept.getJSONArray("views").contains(viewer) ? viewer : PUBLIC_VIEW);
        return kept;
    }

    /** A player is called something else now, or has closed their account ({@code KeptGameNames}). */
    public static void rename(File replay, String oldName, String newName) throws IOException {
        if (!replay.isFile())
            return;
        JSONObject kept = read(replay);
        List<Object> views = new ArrayList<>(kept.getJSONArray("views"));
        views.replaceAll(name -> oldName.equals(name) ? newName : name);
        kept.put("views", views);
        for (Object frame : kept.getJSONArray("frames")) {
            JSONObject view = ((JSONObject) frame).getJSONObject("view");
            rename(view, "host", oldName, newName);
            if (view.getString("result") != null)
                view.put("result", view.getString("result").replaceAll("(?<![\\p{L}\\p{N}_])" + Pattern.quote(oldName) + "(?![\\p{L}\\p{N}_])", Matcher.quoteReplacement(newName)));
            for (Object seat : view.getJSONArray("seats"))
                rename((JSONObject) seat, "name", oldName, newName);
            if (view.getJSONObject("last") != null)
                for (Object seat : view.getJSONObject("last").getJSONArray("seats"))
                    rename((JSONObject) seat, "name", oldName, newName);
        }
        write(replay, JSON.toJSONBytes(kept, SerializerFeature.WriteMapNullValue, SerializerFeature.DisableCircularReferenceDetect));
    }

    private static void rename(JSONObject part, String key, String oldName, String newName) {
        if (oldName.equals(part.getString(key)))
            part.put(key, newName);
    }

    private static JSONObject read(File replay) throws IOException {
        try (InputStream in = new GZIPInputStream(new FileInputStream(replay))) {
            return JSON.parseObject(new String(in.readAllBytes(), StandardCharsets.UTF_8), Feature.OrderedField);
        }
    }

    private static Map<String, Object> changes(Map<String, Object> before, Map<String, Object> now) {
        Map<String, Object> changes = new LinkedHashMap<>();
        Set<String> keys = new LinkedHashSet<>(before.keySet());
        keys.addAll(now.keySet());
        for (String key : keys)
            if (!Objects.equals(before.get(key), now.get(key)) || !before.containsKey(key))
                changes.put(key, now.get(key));
        return changes;
    }

    private File folder() {
        return new File(_root.get(), "~sabacc");
    }

    private File file(String id) {
        return new File(folder(), id + ".json.gz");
    }

    private File marker(String id) {
        return new File(new File(folder(), "open"), id);
    }
}
