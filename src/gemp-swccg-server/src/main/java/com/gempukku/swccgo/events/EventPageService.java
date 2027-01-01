package com.gempukku.swccgo.events;

import com.gempukku.swccgo.cache.Cached;
import com.gempukku.swccgo.competitive.PlayerStanding;
import com.gempukku.swccgo.competitive.StandingsProducer;
import com.gempukku.swccgo.db.LeagueMatchDAO;
import com.gempukku.swccgo.db.PlayerDAO;
import com.gempukku.swccgo.db.PlayerTournamentDAO;
import com.gempukku.swccgo.db.vo.League;
import com.gempukku.swccgo.db.vo.LeagueMatchResult;
import com.gempukku.swccgo.draft2.SoloDraftDefinitions;
import com.gempukku.swccgo.events.EventPageDAO.Entrant;
import com.gempukku.swccgo.events.EventPageDAO.Game;
import com.gempukku.swccgo.events.EventPageDAO.Match;
import com.gempukku.swccgo.game.Player;
import com.gempukku.swccgo.game.SwccgFormat;
import com.gempukku.swccgo.game.formats.SwccgoFormatLibrary;
import com.gempukku.swccgo.league.LeagueSeriesData;
import com.gempukku.swccgo.league.LeagueService;
import com.gempukku.swccgo.service.PlayerNames;
import com.gempukku.swccgo.tournament.MadeEventResult;
import com.gempukku.swccgo.tournament.PlayerConstructedTournament;
import com.gempukku.swccgo.tournament.Tournament;
import com.gempukku.swccgo.tournament.TournamentDAO;
import com.gempukku.swccgo.tournament.TournamentInfo;
import com.gempukku.swccgo.tournament.TournamentMatch;
import com.gempukku.swccgo.tournament.TournamentService;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeSet;

/**
 * One tournament or league as anybody may see it: its standings and all of its games (docs/event-page.md). The Players Championship and the Challenger League
 * have pages of their own.
 * <p>
 * Decks are only named when the tournament is over, as everywhere else, and only those that are public then. Nothing of a private tournament is told.
 */
public class EventPageService implements Cached {
    public static final String LEAGUE = "league-";
    private static final int KEPT = 200;
    static final long LIVE_MILLIS = 10_000, OVER_MILLIS = 5 * 60_000;
    private static final long DAY = 24 * 60 * 60_000L;
    /** No tournament takes longer: a later game under the same name is of another one. */
    private static final long LONGEST = 60 * DAY;

    private record Answer(Map<String, Object> page, long until) {
    }

    private final TournamentDAO _tournaments;
    private final TournamentService _running;
    private final LeagueService _leagues;
    private final LeagueMatchDAO _leagueMatches;
    private final SoloDraftDefinitions _drafts;
    private final SwccgoFormatLibrary _formats;
    private final EventPageDAO _dao;
    private final PlayerTournamentDAO _made;
    private final PlayerDAO _players;
    private final Map<String, Answer> _answers = new LinkedHashMap<>(16, 0.75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, Answer> eldest) {
            return size() > KEPT;
        }
    };

    public EventPageService(TournamentDAO tournaments, TournamentService running, LeagueService leagues, LeagueMatchDAO leagueMatches, SoloDraftDefinitions drafts,
                            SwccgoFormatLibrary formats, EventPageDAO dao, PlayerTournamentDAO made, PlayerDAO players) {
        _tournaments = tournaments;
        _running = running;
        _leagues = leagues;
        _leagueMatches = leagueMatches;
        _drafts = drafts;
        _formats = formats;
        _dao = dao;
        _made = made;
        _players = players;
    }

    @Override
    public void clearCache() {
        synchronized (_answers) {
            _answers.clear();
        }
    }

    @Override
    public int getItemCount() {
        synchronized (_answers) {
            return _answers.size();
        }
    }

    /**
     * @param id the id of a tournament, or "league-" and the type code of a league
     * @return {@code null} when there is no such event, or a private one
     */
    public Map<String, Object> page(String id) {
        if (id == null || id.isBlank() || id.length() > 200)
            return null;
        synchronized (_answers) {
            Answer known = _answers.get(id);
            if (known != null && known.until() > System.currentTimeMillis())
                return known.page();
        }
        Map<String, Object> page = id.startsWith(LEAGUE) ? league(id.substring(LEAGUE.length())) : tournament(id);
        if (page != null)
            synchronized (_answers) {
                _answers.put(id, new Answer(page, System.currentTimeMillis() + (Boolean.TRUE.equals(page.get("over")) ? OVER_MILLIS : LIVE_MILLIS)));
            }
        return page;
    }

    /** What a player has made, as it is now or as it ended; {@code null} when it is none, or a private one. */
    public MadeEventResult made(String id) {
        if (_running.getTournamentInMemory(id) instanceof PlayerConstructedTournament made)
            return made.isPrivateEvent() ? null : made.getResult(_formats);
        String kept = _made.result(id);
        return kept == null ? null : MadeEventResult.fromJson(kept, this::name);
    }

    private String name(int account) {
        Player player = _players.getPlayer(account);
        return player == null ? null : player.getName();
    }

    private static Map<String, Object> event(String id, String kind, String name, String format, String options, boolean over, long start) {
        Map<String, Object> page = new LinkedHashMap<>();
        page.put("id", id);
        page.put("kind", kind);
        page.put("name", name);
        page.put("format", format);
        page.put("options", options == null ? "" : options);
        page.put("over", over);
        page.put("start", start > 0 ? start : null);
        return page;
    }

    private String formatName(String code) {
        SwccgFormat format = _formats.getFormat(code);
        return format == null ? code == null ? "" : code : format.getName();
    }

    private static Map<String, Object> standing(String player, int standing, int points, int played, int won, Float opponentWin, boolean dropped) {
        Map<String, Object> row = new LinkedHashMap<>();
        row.put("player", PlayerNames.forDisplay(player));
        row.put("standing", standing);
        row.put("points", points);
        row.put("played", played);
        row.put("won", won);
        row.put("lost", played - won);
        if (opponentWin != null)
            row.put("opponentWin", String.format(Locale.ROOT, "%.0f%%", opponentWin * 100));
        if (dropped)
            row.put("dropped", true);
        return row;
    }

    /**
     * @param dark  the players; when it is not known who was Dark, "sides" is false and they are only two players
     * @param state "played", "now" (it is played now), "none" (it has no result) or "bye"
     */
    private static Map<String, Object> game(String id, Object round, String dark, String light, boolean sides, String winner, String why, Long at, String state) {
        Map<String, Object> row = new LinkedHashMap<>();
        row.put("id", id);
        row.put("round", round);
        row.put("dark", PlayerNames.forDisplay(dark));
        row.put("light", light == null ? null : PlayerNames.forDisplay(light));
        row.put("sides", sides);
        row.put("winner", winner == null ? null : PlayerNames.forDisplay(winner));
        row.put("why", why == null || winner == null || light == null ? null : why(PlayerNames.forDisplay(winner.equals(dark) ? light : dark), why));
        row.put("at", at == null || at <= 0 ? null : at);
        row.put("state", state);
        return row;
    }

    /** How a game was won, in words about the one who lost; {@code null} when it is not known. */
    public static String why(String loser, String winReason) {
        return winReason == null ? null : switch (winReason) {
            case "Opponent conceded" -> loser + " conceded.";
            case "Opponent decision timeout" -> loser + " took too long over one decision.";
            case "Opponent ran out of time" -> loser + " ran out of time.";
            case "Depleted opponent's Life Force" -> loser + " had no Life Force left.";
            case "", "Unknown" -> null;
            default -> winReason + (winReason.endsWith(".") ? "" : ".");
        };
    }

    private static boolean darkWon(Game game) {
        return "Dark".equalsIgnoreCase(game.winnerSide());
    }

    private static boolean sides(Game game) {
        return darkWon(game) || "Light".equalsIgnoreCase(game.winnerSide());
    }

    private static Map<String, Object> played(String id, Object round, Game game) {
        // Without the sides the winner stands first
        boolean first = darkWon(game) || !sides(game);
        return game(id, round, first ? game.winner() : game.loser(), first ? game.loser() : game.winner(), sides(game), game.winner(), game.winReason(), game.end(), "played");
    }

    private static String pair(String one, String two) {
        return one.compareTo(two) < 0 ? one + "\n" + two : two + "\n" + one;
    }

    private Map<String, Object> tournament(String id) {
        TournamentInfo info = _tournaments.getTournamentById(id);
        if (info == null) {
            MadeEventResult made = made(id);
            return made == null ? null : made(made);
        }
        boolean over = info.getTournamentStage() == Tournament.Stage.FINISHED;
        List<Entrant> entrants = _dao.entrants(id);
        Map<String, Deque<Game>> byPair = new HashMap<>();
        for (Game game : _dao.tournamentGames(info.getTournamentName(), info.getStartTime(), info.getStartTime() + LONGEST))
            byPair.computeIfAbsent(pair(game.winner(), game.loser()), key -> new ArrayDeque<>()).add(game);
        List<TournamentMatch> results = new ArrayList<>();
        Map<String, Integer> byes = new HashMap<>();
        List<Map<String, Object>> games = new ArrayList<>();
        for (Match match : _dao.matches(id)) {
            String key = "m" + match.id();
            if (match.playerTwo() == null) {
                byes.merge(match.playerOne(), 1, Integer::sum);
                games.add(game(key, match.round(), match.playerOne(), null, false, null, null, null, "bye"));
                continue;
            }
            Deque<Game> between = byPair.get(pair(match.playerOne(), match.playerTwo()));
            Game game = match.winner() == null || between == null ? null : between.poll();
            // The game itself knows best who has won it
            String winner = game != null ? game.winner() : match.winner();
            if (winner != null)
                results.add(new TournamentMatch(match.playerOne(), match.playerTwo(), winner, match.round()));
            games.add(game != null ? played(key, match.round(), game)
                    : game(key, match.round(), match.playerOne(), match.playerTwo(), false, winner, null, null, winner != null ? "played" : over ? "none" : "now"));
        }
        Map<String, Object> page = event(id, "tournament", info.getTournamentName(), formatName(info.getTournamentFormat()), options(info.getTournamentFormat()), over, info.getStartTime());
        page.put("round", info.getTournamentRound());
        Map<String, Entrant> byName = new LinkedHashMap<>();
        entrants.forEach(one -> byName.put(one.player(), one));
        // A deck that was public a day ago is in the deck finder by now; before that it has only its plain list
        boolean found = info.getStartTime() < System.currentTimeMillis() - DAY;
        boolean elimination = "singleElimination".equals(info.getPairingMechanism()), decks = false;
        List<Map<String, Object>> standings = new ArrayList<>();
        for (PlayerStanding row : StandingsProducer.produceStandings(byName.keySet(), results, 1, 0, byes)) {
            Entrant entrant = byName.get(row.getPlayerName());
            Map<String, Object> standing = standing(row.getPlayerName(), row.getStanding(), row.getPoints(), row.getGamesPlayed(), row.getPoints(), row.getOpponentWin(),
                    entrant != null && entrant.dropped() && !elimination);
            if (over && entrant != null && entrant.deck()) {
                standing.put(found ? "deck" : "plainDeck", found ? "t" + entrant.id() : entrant.player());
                decks |= found;
            }
            standings.add(standing);
        }
        page.put("decks", decks);
        page.put("standings", standings);
        page.put("games", games);
        return page;
    }

    private String options(String format) {
        return _formats.getFormat(format) == null ? "" : _formats.storedSetup(format, null).chipsText();
    }

    private Map<String, Object> made(MadeEventResult made) {
        Map<String, Object> page = event(made.id, "made", made.name, formatName(made.format), made.options, made.over, made.started);
        page.put("round", made.round);
        page.put("decks", false);
        Map<String, Integer> won = new HashMap<>();
        List<Map<String, Object>> games = new ArrayList<>();
        int number = 0;
        for (MadeEventResult.Game game : made.games) {
            if (game.winner != null)
                won.merge(game.winner, 1, Integer::sum);
            boolean bye = game.light == null;
            if (bye)
                won.merge(game.dark, made.elimination ? 2 : 1, Integer::sum);
            games.add(game(String.valueOf(++number), game.round, game.dark, game.light, !bye, game.winner, game.winReason, game.finished,
                    bye ? "bye" : game.winner != null ? "played" : made.over ? "none" : "now"));
        }
        List<Map<String, Object>> standings = new ArrayList<>();
        for (MadeEventResult.Standing row : made.standings) {
            Map<String, Object> standing = standing(row.player, row.standing, row.points, row.gamesPlayed, Math.min(row.gamesPlayed, won.getOrDefault(row.player, 0)), null, row.dropped);
            standing.put("differential", row.differential);
            standings.add(standing);
        }
        page.put("standings", standings);
        page.put("games", games);
        return page;
    }

    private Map<String, Object> league(String type) {
        League league = _leagues.getLeagueByTypeIncludingFinished(type);
        if (league == null)
            return null;
        List<LeagueSeriesData> series = league.getLeagueData(_drafts).getSeries();
        int end = series.get(series.size() - 1).getEnd();
        TreeSet<String> formats = new TreeSet<>();
        series.forEach(serie -> formats.add(formatName(serie.getFormat())));
        Map<String, Object> page = event(LEAGUE + type, "league", league.getName(), String.join(", ", formats), "", end < EventDates.today(),
                EventDates.startOfDayMillis(EventDates.fromDateInt(series.get(0).getStart())));
        page.put("end", EventDates.startOfDayMillis(EventDates.fromDateInt(end)));
        // Decks of a league are not public
        page.put("decks", false);
        List<Map<String, Object>> standings = new ArrayList<>();
        // Three points for a win and one for a loss
        for (PlayerStanding row : _leagues.getLeagueStandings(league))
            standings.add(standing(row.getPlayerName(), row.getStanding(), row.getPoints(), row.getGamesPlayed(), (row.getPoints() - row.getGamesPlayed()) / 2, row.getOpponentWin(), false));
        page.put("standings", standings);

        Map<String, Integer> stored = new HashMap<>();
        List<Map<String, Object>> games = new ArrayList<>();
        for (Game game : _dao.leagueGames(type)) {
            int day = EventDates.toDateInt(EventDates.dayOfMillis(game.start()));
            String serie = series.stream().filter(one -> one.getStart() <= day && day <= one.getEnd()).map(LeagueSeriesData::getName).findFirst().orElse("Other games");
            games.add(played("g" + game.id(), serie, game));
            stored.merge(game.winner() + "\n" + game.loser(), 1, Integer::sum);
        }
        // What counts in the standings and has no game in the history, as in a very old league
        int number = 0;
        for (LeagueMatchResult match : _leagueMatches.getLeagueMatches(type)) {
            number++;
            if (stored.merge(match.getWinner() + "\n" + match.getLoser(), -1, Integer::sum) >= 0)
                continue;
            boolean dark = "Dark".equalsIgnoreCase(match.getWinnerSide()), sides = dark || "Light".equalsIgnoreCase(match.getWinnerSide());
            games.add(game("r" + number, match.getSerieName(), dark || !sides ? match.getWinner() : match.getLoser(), dark || !sides ? match.getLoser() : match.getWinner(), sides,
                    match.getWinner(), null, null, "played"));
        }
        page.put("games", games);
        return page;
    }
}
