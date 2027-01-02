package com.gempukku.swccgo.game;

import com.gempukku.swccgo.db.EraseRewriter;
import com.gempukku.swccgo.freetable.FreeTables;
import com.gempukku.swccgo.podrace.eight.RaceRecords;
import com.gempukku.swccgo.sabacc.full.FullTableRecords;
import com.google.gson.Gson;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.List;

/**
 * A closed or merged account (tickets 524 and 247): the player's name in what is kept of a game beside each seat's own replay
 * (#1902). That is the public view and the view of all hands, the list of views, the decision records and the replays of
 * the sabacc tables for up to eight, and the seats at the free tables. Safe to do again.
 */
public final class KeptGameNames {
    private KeptGameNames() {
    }

    /**
     * @param root    the replays folder
     * @param from    the account
     * @param to      the account its replays move to, or the same one
     * @param replays folder and recording of the replays of this player's games ({@code PlayerDAO.replaysOf})
     */
    public static void rewrite(File root, int from, String oldName, int to, String newName, List<String[]> replays) throws Exception {
        for (File file : files(new File(root, "~games"), ".json"))
            views(root, file, String.valueOf(from), oldName, String.valueOf(to), newName);
        // A record has names and no accounts
        for (File file : files(new File(root, "records"), ".header.json"))
            record(file, oldName, newName);
        FreeTables.rename(new File(root, FreeTables.FOLDER), oldName, newName);
        for (String[] replay : replays)
            if (replay[1].startsWith(FullTableRecords.ID))
                FullTableRecords.rename(new File(new File(root, "~sabacc"), replay[1] + ".json.gz"), oldName, newName);
            else if (replay[1].startsWith(RaceRecords.ID))
                RaceRecords.rename(new File(new File(root, "~podrace"), replay[1] + ".json.gz"), oldName, newName);
    }

    private static File[] files(File folder, String end) {
        File[] files = folder.listFiles((dir, name) -> name.endsWith(end));
        return files == null ? new File[0] : files;
    }

    private static void views(File root, File file, String from, String oldName, String to, String newName) throws Exception {
        String json = Files.readString(file.toPath(), StandardCharsets.UTF_8);
        if (!json.contains("\"" + from + "\""))
            return;
        GameRecorder.GameViews views = new Gson().fromJson(json, GameRecorder.GameViews.class);
        boolean mine = false;
        for (GameRecorder.View view : views.views)
            if (from.equals(view.folder)) {
                mine = true;
                view.folder = to;
                if (oldName.equals(view.name))
                    view.name = newName;
            }
        if (!mine)
            return;
        for (GameRecorder.View view : views.views)
            if (GameRecorder.PUBLIC_VIEW.equals(view.folder) || GameRecorder.ALL_VIEW.equals(view.folder))
                ReplayNameRewriter.rewrite(new File(new File(root, view.folder), view.recording + ".xml.gz"), oldName, newName);
        replace(file, new Gson().toJson(views).getBytes(StandardCharsets.UTF_8));
    }

    private static void record(File header, String oldName, String newName) throws IOException {
        File log = new File(header.getParentFile(), header.getName().replaceAll("\\.header\\.json$", ".log.gz"));
        if (!log.isFile())
            return;
        EraseRewriter.Save save = EraseRewriter.save(Files.readString(header.toPath(), StandardCharsets.UTF_8), Files.readAllBytes(log.toPath()), oldName, newName);
        if (save == null)
            return;
        // the log first: with the old header it is looked at again
        replace(log, save.log());
        replace(header, save.header().getBytes(StandardCharsets.UTF_8));
    }

    private static void replace(File file, byte[] bytes) throws IOException {
        File tmp = new File(file.getParentFile(), file.getName() + ".erase-tmp");
        Files.write(tmp.toPath(), bytes);
        Files.move(tmp.toPath(), file.toPath(), StandardCopyOption.REPLACE_EXISTING);
    }
}
