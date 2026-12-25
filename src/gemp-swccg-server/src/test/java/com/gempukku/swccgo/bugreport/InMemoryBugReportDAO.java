package com.gempukku.swccgo.bugreport;

import com.gempukku.swccgo.db.BugReportDAO;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;

/** The table bug_report, in memory. What only the admin's page asks for is tested with the database (DbBugReportDAOTests). */
public class InMemoryBugReportDAO implements BugReportDAO {
    public final List<Report> reports = new ArrayList<>();
    public final Set<Integer> blocked = new HashSet<>();
    public boolean available = true;
    public boolean takesPlayers = true;
    public boolean takesFeedback = true;
    private long _lastId;

    @Override
    public boolean isAvailable() {
        return available;
    }

    @Override
    public boolean takesPlayerReports() {
        return takesPlayers;
    }

    @Override
    public boolean takesFeedback() {
        return takesFeedback;
    }

    private static Report with(Report r, long id, boolean open, String note, List<String> replays, List<String> reasons, List<String> games) {
        return new Report(id, r.created(), open, r.reporterId(), r.reporter(), r.gameId(), r.formatName(), note, r.log(), r.decks(), replays, r.accounts(),
                r.reportedId(), r.reported(), reasons, games, r.kind(), r.mayQuote(), r.moment(), r.cardId());
    }

    @Override
    public long add(Report r) {
        reports.add(with(r, ++_lastId, r.open(), r.note(), r.replays(), r.reasons(), r.games()));
        return _lastId;
    }

    @Override
    public void setReplays(String gameId, List<String> replays) {
        reports.replaceAll(r -> {
            if (r.reportedId() == null)
                return r.gameId().equals(gameId) ? with(r, r.id(), r.open(), r.note(), replays, r.reasons(), r.games()) : r;
            if (!r.games().contains(gameId) || r.replays().containsAll(replays))
                return r;
            List<String> all = new ArrayList<>(r.replays());
            all.addAll(replays);
            return with(r, r.id(), r.open(), r.note(), all, r.reasons(), r.games());
        });
    }

    @Override
    public List<String> replaysOf(String gameId) {
        return reports.stream().filter(r -> gameId.equals(r.gameId()) && !r.replays().isEmpty()).map(Report::replays).findFirst().orElse(List.of());
    }

    @Override
    public boolean hasReplay(String replay) {
        return reports.stream().anyMatch(r -> r.replays().contains(replay));
    }

    private List<Report> found(Predicate<Report> which) {
        return reports.stream().filter(which).toList();
    }

    @Override
    public int countPlayerReports(int reporterId, Date since) {
        return found(r -> r.reportedId() != null && r.reporterId() == reporterId && r.created().after(since)).size();
    }

    @Override
    public Report findPlayerReport(int reporterId, int reportedId, Date since) {
        List<Report> found = found(r -> r.reportedId() != null && r.reportedId() == reportedId && r.reporterId() == reporterId && r.created().after(since));
        return found.isEmpty() ? null : found.get(found.size() - 1);
    }

    @Override
    public boolean changePlayerReport(long id, String note, List<String> reasons, List<String> games) {
        reports.replaceAll(r -> r.id() == id ? with(r, id, true, note, r.replays(), reasons, games) : r);
        return !found(r -> r.id() == id).isEmpty();
    }

    @Override
    public List<Report> ofKind(String kind, boolean open, String sender, int start, int count) {
        return found(r -> r.reportedId() == null && r.kind().equals(kind) && r.open() == open).stream().skip(start).limit(count).toList();
    }

    @Override
    public int countOfKind(String kind, boolean open, String sender) {
        return ofKind(kind, open, sender, 0, Integer.MAX_VALUE).size();
    }

    @Override
    public boolean isCardReported(String cardId) {
        return !found(r -> r.open() && cardId.equals(r.cardId())).isEmpty();
    }

    @Override
    public List<Report> find(Collection<Long> ids, int reader) {
        return found(r -> ids.contains(r.id()));
    }

    @Override
    public List<Report> all(String kind, int most, int reader) {
        throw new UnsupportedOperationException();
    }

    @Override
    public List<Integer> reportedPlayers(boolean open, Filter filter, int start, int count, int reader) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int countReportedPlayers(boolean open, Filter filter, int reader) {
        throw new UnsupportedOperationException();
    }

    @Override
    public List<Report> aboutPlayer(int reportedId, boolean open, Filter filter, int most, int reader) {
        throw new UnsupportedOperationException();
    }

    @Override
    public List<Long> sentBy(int reporterId, int reader) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int setOpen(Collection<Long> ids, boolean open, int reader) {
        reports.replaceAll(r -> ids.contains(r.id()) ? with(r, r.id(), open, r.note(), r.replays(), r.reasons(), r.games()) : r);
        return ids.size();
    }

    @Override
    public List<Long> delete(Collection<Long> ids, int reader) {
        reports.removeIf(r -> ids.contains(r.id()));
        return List.copyOf(ids);
    }

    @Override
    public boolean isBlocked(int account) {
        return blocked.contains(account);
    }

    @Override
    public void setBlocked(int account, boolean block, Date now) {
        if (block)
            blocked.add(account);
        else
            blocked.remove(account);
    }

    @Override
    public List<Blocked> blocked() {
        return blocked.stream().map(id -> new Blocked(id, null, null)).toList();
    }
}
