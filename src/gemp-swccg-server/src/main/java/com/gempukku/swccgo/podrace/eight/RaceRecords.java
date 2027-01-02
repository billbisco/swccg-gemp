package com.gempukku.swccgo.podrace.eight;

import com.gempukku.swccgo.crowd.CrowdRecords;
import com.gempukku.swccgo.game.GameHistoryService;
import com.gempukku.swccgo.game.save.DecisionLog;
import com.gempukku.swccgo.game.save.GameSaveHeader;
import com.gempukku.swccgo.game.save.KeptDecisions;
import com.gempukku.swccgo.game.save.SaveBuild;
import com.gempukku.swccgo.logic.podrace.PodraceTable;
import com.gempukku.swccgo.logic.vo.SwccgDeck;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Supplier;

/** What is kept of the Podraces for up to eight (#2021): each race is a game of its own, with a record, a replay and a row in the history. */
public final class RaceRecords extends CrowdRecords<RaceTable> {
    /** How the ids of these games start; the pages know them by it. */
    public static final String ID = "podrace-";
    /** The mode in the history. */
    public static final String MODE = "podrace-eight";

    public RaceRecords(KeptDecisions decisions, Supplier<File> root, GameHistoryService history, Function<String, Integer> account) {
        super(ID, "~podrace", decisions, root, history, account);
    }

    static GameSaveHeader header(String code, String host, String racer, boolean longRace, boolean open, int house, long seed, long now) {
        GameSaveHeader header = new GameSaveHeader();
        header.gameId = id(ID, code, now);
        header.formatCode = MODE;
        header.seed = seed;
        header.buildCommit = SaveBuild.current().getBuildCommit();
        header.createdAt = now;
        header.isPrivate = !open;
        header.seats.add(GameSaveHeader.seat(host, host, null, new SwccgDeck("")));
        header.table = new GameSaveHeader.MiniGame();
        header.table.kind = GameSaveHeader.MiniGame.PODRACE_EIGHT;
        header.table.piece = racer;
        header.table.opponent = String.valueOf(house);
        header.table.target = longRace ? PodraceTable.LONG_RACE : PodraceTable.BOONTA_EVE;
        return header;
    }

    static RaceTable table(GameSaveHeader header) {
        return new RaceTable(code(ID, header.gameId), !Boolean.TRUE.equals(header.isPrivate), header.seats.get(0).playerId, header.table.piece,
                Integer.parseInt(header.table.opponent), header.table.target, new Random(header.seed), header.createdAt);
    }

    static void replay(RaceTable table, List<DecisionLog.Entry> steps, Runnable each) {
        repeat(table, steps, each);
    }

    @Override
    protected RaceTable make(GameSaveHeader header) {
        return table(header);
    }

    @Override
    protected List<Played> played(RaceTable table, boolean whole) {
        return table.played();
    }

    @Override
    protected boolean isComplete(RaceTable table) {
        return table.isOver();
    }

    @Override
    protected String nameOf(RaceTable table) {
        return table.target() == PodraceTable.LONG_RACE ? "Podrace, over " + PodraceTable.LONG_RACE : "Boonta Eve Podrace";
    }

    @Override
    protected String mode() {
        return MODE;
    }

    /** A player is called something else now, or has closed their account ({@code KeptGameNames}). */
    public static void rename(File replay, String oldName, String newName) throws IOException {
        rename(replay, oldName, newName, Set.of("host", "name"), Set.of("text"));
    }
}
