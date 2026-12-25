package com.gempukku.swccgo.bugreport;

import com.gempukku.swccgo.db.BugReportDAO;

import java.util.ArrayList;
import java.util.List;

/** The table bug_report, in memory. */
public class InMemoryBugReportDAO implements BugReportDAO {
    public final List<Report> reports = new ArrayList<>();
    public boolean available = true;
    public boolean takesPlayers = true;

    @Override
    public boolean takesPlayerReports() {
        return takesPlayers;
    }

    @Override
    public int countPlayerReports(int reporterId, java.util.Date since) {
        return (int) reports.stream().filter(r -> r.reportedId() != null && r.reporterId() == reporterId && r.created().after(since)).count();
    }

    @Override
    public boolean isAvailable() {
        return available;
    }

    @Override
    public long add(Report r) {
        reports.add(new Report(reports.size() + 1, r.created(), r.open(), r.reporterId(), r.reporter(), r.gameId(), r.formatName(), r.note(),
                r.log(), r.decks(), r.replays(), r.accounts(), r.reportedId(), r.reported(), r.reason()));
        return reports.size();
    }

    @Override
    public void setReplays(String gameId, List<String> replays) {
        reports.replaceAll(r -> !r.gameId().equals(gameId) ? r : new Report(r.id(), r.created(), r.open(), r.reporterId(), r.reporter(), r.gameId(),
                r.formatName(), r.note(), r.log(), r.decks(), replays, r.accounts()));
    }

    @Override
    public List<Report> list(boolean open, int start, int count, int reader) {
        return reports.stream().filter(r -> r.open() == open && (r.reportedId() == null || r.reportedId() != reader)).skip(start).limit(count).toList();
    }

    @Override
    public int count(boolean open, int reader) {
        return list(open, 0, Integer.MAX_VALUE, reader).size();
    }

    @Override
    public boolean setOpen(long id, boolean open, int reader) {
        return reports.stream().anyMatch(r -> r.id() == id);
    }
}
