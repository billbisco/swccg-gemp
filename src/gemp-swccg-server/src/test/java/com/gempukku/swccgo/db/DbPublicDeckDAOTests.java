package com.gempukku.swccgo.db;

import org.apache.commons.dbcp2.BasicDataSource;
import org.junit.Assume;
import org.junit.Test;

import java.sql.Connection;
import java.sql.Statement;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

/** Which decks are public, in a real MariaDB. Only with -Dgemp.test.dbUrl, as DbGameSaveDAOTests. */
public class DbPublicDeckDAOTests {
    private static final int BILL = 1900000041, LEIA = 1900000042, EVENT = 1900000043;

    private static void run(BasicDataSource source, String... all) throws Exception {
        try (Connection connection = source.getConnection(); Statement statement = connection.createStatement()) {
            for (String sql : all)
                statement.execute(sql);
        }
    }

    private static String game(int id, String winnerSide, String dark, String light, int start) {
        return "INSERT INTO game_history (id, winner, loser, win_reason, lose_reason, start_date, end_date, winner_deck_name, loser_deck_name, winner_side, dark_deck_string, light_deck_string,"
                + " league_type, sealed_league_type, winner_id, loser_id) VALUES (" + id + ", 'PdOldName', 'PdLeia', 'x', 'pd-test', " + start + ", " + start + ", 'Won with', 'Lost with', '"
                + winnerSide + "', '" + dark + "', '" + light + "', '', '', " + BILL + ", " + LEIA + ")";
    }

    @Test
    public void OnlyDecksOfFinishedEventsAreThere() throws Exception {
        String url = System.getProperty("gemp.test.dbUrl");
        Assume.assumeTrue("no database given", url != null && !url.isEmpty());
        try (BasicDataSource source = new BasicDataSource()) {
            source.setUrl(url);
            source.setUsername(System.getProperty("gemp.test.dbUser", "root"));
            source.setPassword(System.getProperty("gemp.test.dbPassword", ""));
            String[] clean = {"DELETE FROM tournament WHERE tournament_id LIKE 'pd-%'", "DELETE FROM tournament_player WHERE tournament_id LIKE 'pd-%'",
                    "DELETE FROM tournament_match WHERE tournament_id LIKE 'pd-%'", "DELETE FROM game_history WHERE lose_reason = 'pd-test'", "DELETE FROM lr_pairing WHERE event_id = " + EVENT,
                    "DELETE FROM lr_event WHERE id = " + EVENT, "DELETE FROM lr_leg WHERE event_id = " + EVENT, "DELETE FROM player WHERE id IN (" + BILL + "," + LEIA + ")"};
            run(source, clean);
            try {
                run(source, "INSERT INTO player (id, name, password, type) VALUES (" + BILL + ",'PdBill','x','u'),(" + LEIA + ",'PdLeia','x','u')",
                        "INSERT INTO tournament (tournament_id, start, name, format, stage) VALUES ('pd-1', 9000000000001, 'Cup', 'open', 'FINISHED'), ('pd-2', 9000000000002, 'Now', 'open', 'PLAYING_GAMES')",
                        "INSERT INTO tournament_player (tournament_id, player, deck_name, deck) VALUES ('pd-1', 'PdBill', 'One', '1_2|1_3'), ('pd-1', 'PdLeia', 'Two', '1_4|'), ('pd-1', 'PdHan', '', ''),"
                                + " ('pd-2', 'PdBill', 'Secret', '1_5|')",
                        "INSERT INTO tournament_match (tournament_id, round, player_one, player_two, winner) VALUES ('pd-1', 1, 'PdBill', 'PdLeia', 'PdBill'), ('pd-1', 2, 'PdBill', 'PdLeia', 'PdBill'),"
                                + " ('pd-1', 3, 'PdBill', 'PdLeia', NULL)",
                        "INSERT INTO lr_event (id, name, status) VALUES (" + EVENT + ", 'Season', 'RUNNING')",
                        "INSERT INTO lr_leg (id, event_id, leg_order, format_code, window_start, window_end) VALUES (" + EVENT + ", " + EVENT + ", 1, 'open', 1, 2)",
                        game(1900000051, "Light", "1_2|", "1_3|", 9), game(1900000052, "None", "1_6|", "1_7|", 10), game(1900000053, "Dark", "1_8|", "1_9|", 11),
                        "INSERT INTO lr_pairing (event_id, leg_id, player_a, player_b, window_start, window_end, state, game_id) VALUES (" + EVENT + "," + EVENT + ",1,2,1,2,'PLAYED','1900000051'), ("
                                + EVENT + "," + EVENT + ",1,2,1,2,'PLAYED','1900000052'), (" + EVENT + "," + EVENT + ",1,2,1,2,'PUBLISHED',NULL), (" + EVENT + "," + EVENT + ",1,2,1,2,'PLAYED','')");
                DbPublicDeckDAO dao = new DbPublicDeckDAO(new DbAccess(source));
                //test1: a tournament that goes on keeps its decks to itself; won matches
                List<PublicDeckDAO.PublicDeck> cup = dao.tournamentDecks(100).stream().filter(deck -> deck.eventId().startsWith("pd-")).toList();
                assertEquals(List.of("PdBill One 1_2|1_3 2", "PdLeia Two 1_4| 0"), cup.stream().map(deck -> deck.player() + " " + deck.name() + " " + deck.contents() + " " + deck.wins()).toList());
                assertEquals("Cup open 9000000000001", cup.get(0).event() + " " + cup.get(0).format() + " " + cup.get(0).time());
                assertEquals(1, dao.tournamentDecks(1).size());
                //test2: of the leagues only their own finished games; each deck with who played it, by the name of today
                List<PublicDeckDAO.PublicDeck> season = dao.leagueDecks(100).stream().filter(deck -> deck.eventId().equals("lr" + EVENT)).toList();
                assertEquals(List.of("g1900000051d PdLeia Lost with 1_2|", "g1900000051l PdBill Won with 1_3|"),
                        season.stream().map(deck -> deck.id() + " " + deck.player() + " " + deck.name() + " " + deck.contents()).toList());
                assertEquals("Season open 9", season.get(0).event() + " " + season.get(0).format() + " " + season.get(0).time());
                assertNull(season.get(0).wins());
            } finally {
                run(source, clean);
            }
        }
    }
}
