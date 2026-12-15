package com.gempukku.swccgo.achievements.game;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.achievements.MemoryAchievementAwardDAO;
import com.gempukku.swccgo.game.GameRecorder;
import com.gempukku.swccgo.lrevent.LeagueKind;
import com.gempukku.swccgo.lrevent.LongRunningEventService;
import com.gempukku.swccgo.lrevent.MemoryLongRunningEventRepository;
import com.gempukku.swccgo.lrevent.PairingState;
import com.gempukku.swccgo.lrevent.PlayWindow;
import com.gempukku.swccgo.lrevent.RecordedBy;
import com.gempukku.swccgo.lrevent.SeasonGames;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Ten Games (ten-games), Game group, 3 points.
 * Catalog wording: "You finish 10 or more games in a season."
 * <p>
 * A finished game is a PLAYED pairing. A forfeit is not a finished game. The award is the season count in
 * GameRecorder, not a moment inside one game.
 */
public class Achievement_ten_games_Tests {
    private static final String ID = "ten-games";
    private static final int ACCOUNT = 501;

    @Test
    public void TenGamesCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Ten Games", row.name());
        assertEquals("You finish 10 or more games in a season.", row.description());
        assertEquals(3, row.points());
        assertEquals("Game", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void TenPlayedPairingsEarnTenGames() {
        Season season = seasonWith(9, 0);
        AssertNotEarned(season.dao, ACCOUNT);

        season.add(PairingState.PLAYED);
        season.award();

        assertEquals(10, SeasonGames.played(season.seat, season.service.pairings(season.eventId)));
        assertEquals(10, season.service.playedGames(season.lastPairing, ACCOUNT));
        AssertEarned(season.dao, ACCOUNT);
    }

    @Test
    public void NinePlayedPairingsDoNotEarnTenGames() {
        Season season = seasonWith(9, 0);

        assertEquals(9, SeasonGames.played(season.seat, season.service.pairings(season.eventId)));
        AssertNotEarned(season.dao, ACCOUNT);
    }

    @Test
    public void NinePlayedAndOneForfeitDoNotEarnTenGames() {
        Season season = seasonWith(9, 1);

        assertEquals(9, SeasonGames.played(season.seat, season.service.pairings(season.eventId)));
        assertEquals(9, season.service.playedGames(season.lastPairing, ACCOUNT));
        AssertNotEarned(season.dao, ACCOUNT);
    }

    private static void AssertEarned(MemoryAchievementAwardDAO dao, int account) {
        assertEquals(1, count(dao, account));
    }

    private static void AssertNotEarned(MemoryAchievementAwardDAO dao, int account) {
        assertEquals(0, count(dao, account));
    }

    private static int count(MemoryAchievementAwardDAO dao, int account) {
        int found = 0;
        for (var earn : dao.listForPlayer(account)) {
            if (ID.equals(earn.achievementId()))
                found++;
        }
        return found;
    }

    private static Season seasonWith(int played, int forfeits) {
        Season season = Season.open();
        for (int i = 0; i < played; i++)
            season.add(PairingState.PLAYED);
        for (int i = 0; i < forfeits; i++)
            season.add(PairingState.FORFEIT);
        season.award();
        return season;
    }

    private static final class Season {
        final LongRunningEventService service;
        final MemoryAchievementAwardDAO dao;
        final GameRecorder recorder;
        final int eventId;
        final int legId;
        final int seat;
        int lastPairing;
        int nextAccount = ACCOUNT + 1;
        int gameId = 1;

        Season(LongRunningEventService service, MemoryAchievementAwardDAO dao, GameRecorder recorder, int eventId, int legId, int seat) {
            this.service = service;
            this.dao = dao;
            this.recorder = recorder;
            this.eventId = eventId;
            this.legId = legId;
            this.seat = seat;
        }

        static Season open() {
            LongRunningEventService service = new LongRunningEventService(new MemoryLongRunningEventRepository());
            int eventId = service.createEvent("Season", "", "[]", LeagueKind.CHAMPIONSHIP);
            int legId = service.addLeg(eventId, 1, "premiere_cc_m", "{}", 0L, 4 * PlayWindow.WEEK_MS - 1);
            int seat = service.addParticipant(eventId, ACCOUNT, null);
            MemoryAchievementAwardDAO dao = new MemoryAchievementAwardDAO();
            GameRecorder recorder = new GameRecorder(null, null);
            recorder.setLeagueEvents(service);
            recorder.setAchievementAwardDAO(dao);
            return new Season(service, dao, recorder, eventId, legId, seat);
        }

        void add(PairingState state) {
            int opponent = service.addParticipant(eventId, nextAccount, null);
            nextAccount++;
            lastPairing = service.addPublishedPairing(eventId, legId, seat, opponent, 0L, PlayWindow.WEEK_MS - 1);
            service.recordResult(lastPairing, seat, state, RecordedBy.AUTO, "season");
        }

        void award() {
            recorder.awardTenGames(lastPairing, gameId, ACCOUNT);
            gameId++;
        }
    }
}
