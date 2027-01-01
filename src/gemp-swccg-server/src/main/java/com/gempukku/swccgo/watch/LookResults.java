package com.gempukku.swccgo.watch;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONException;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** What people said about the look checks: one JSON line per answer, so nothing is ever overwritten. */
public final class LookResults {
    private static final int LONGEST_NOTE = 4000;
    private final Path _file;

    public LookResults(Path file) {
        _file = file;
    }

    public synchronized void add(String checkId, String user, String gameId, boolean looksRight, String note, String when) throws IOException {
        Map<String, Object> line = new LinkedHashMap<>();
        line.put("time", when);
        line.put("check", checkId);
        line.put("user", user);
        line.put("game", gameId);
        line.put("looksRight", looksRight);
        String text = note == null ? "" : note.trim();
        line.put("note", text.length() > LONGEST_NOTE ? text.substring(0, LONGEST_NOTE) : text);
        if (_file.getParent() != null)
            Files.createDirectories(_file.getParent());
        Files.write(_file, List.of(JSON.toJSONString(line)), StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
    }

    /** Every answer, oldest first. */
    public synchronized List<Map<String, Object>> all() throws IOException {
        List<Map<String, Object>> results = new ArrayList<>();
        if (!Files.exists(_file))
            return results;
        for (String line : Files.readAllLines(_file, StandardCharsets.UTF_8)) {
            try {
                Map<String, Object> result = JSON.parseObject(line);
                if (result != null)
                    results.add(result);
            } catch (JSONException ex) {
                // A line cut off by a crash; the others still count
            }
        }
        return results;
    }

    /** The latest answer for each look check. */
    public Map<String, Map<String, Object>> latest() throws IOException {
        Map<String, Map<String, Object>> latest = new LinkedHashMap<>();
        for (Map<String, Object> result : all())
            latest.put(String.valueOf(result.get("check")), result);
        return latest;
    }
}
