package com.gempukku.swccgo.sabacc.full;

import com.gempukku.swccgo.crowd.CrowdRecords;
import com.gempukku.swccgo.game.GameHistoryService;
import com.gempukku.swccgo.game.save.DecisionLog;
import com.gempukku.swccgo.game.save.GameSaveHeader;
import com.gempukku.swccgo.game.save.KeptDecisions;
import com.gempukku.swccgo.game.save.SaveBuild;
import com.gempukku.swccgo.logic.vo.SwccgDeck;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Supplier;

/** What is kept of the sabacc tables for up to eight (#1902): their record, and when they are over the replay and the row in the history. */
public final class FullTableRecords extends CrowdRecords<FullTable> {
    /** How the ids of these games start; the pages know them by it. */
    public static final String ID = "sabacc-";
    /** The mode in the history. */
    public static final String MODE = "sabacc-full";

    /**
     * @param history null keeps no history
     * @param account the account of a person's name, or null
     */
    public FullTableRecords(KeptDecisions decisions, Supplier<File> root, GameHistoryService history, Function<String, Integer> account) {
        super(ID, "~sabacc", decisions, root, history, account);
    }

    static GameSaveHeader header(String code, String host, String house, boolean open, int gamblers, long seed, long now) {
        GameSaveHeader header = new GameSaveHeader();
        header.gameId = id(ID, code, now);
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
        SabaccValues values = SabaccValues.of(header.table.opponent);
        if (values == null)
            throw new IllegalStateException("There is no house " + header.table.opponent);
        return new FullTable(code(ID, header.gameId), values, header.seats.get(0).playerId, !Boolean.TRUE.equals(header.isPrivate), header.table.target,
                new Random(header.seed), header.createdAt);
    }

    /** Repeats the steps on a table. @throws IllegalStateException when it goes another way than it did */
    static void replay(FullTable table, List<DecisionLog.Entry> steps, Runnable each) {
        repeat(table, steps, each);
    }

    @Override
    protected FullTable make(GameSaveHeader header) {
        return table(header);
    }

    /** Who played a hand, placed by points won. */
    @Override
    protected List<Played> played(FullTable table, boolean whole) {
        List<FullTable.Standing> played = table.standings().stream().filter(one -> one.hands() > 0).toList();
        return played.stream().map(one -> new Played(one.name(), one.house(), one.deck(),
                1 + (int) played.stream().filter(other -> other.net() > one.net()).count(), null)).toList();
    }

    @Override
    protected String nameOf(FullTable table) {
        return table.house().getVariant().getName() + " Sabacc";
    }

    @Override
    protected String mode() {
        return MODE;
    }

    /** A player is called something else now, or has closed their account ({@code KeptGameNames}). */
    public static void rename(File replay, String oldName, String newName) throws IOException {
        rename(replay, oldName, newName, Set.of("host", "name"), Set.of("result"));
    }
}
